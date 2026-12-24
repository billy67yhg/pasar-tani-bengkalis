package com.example.pasartani.data.repository

import com.example.pasartani.core.di.FirebaseModule
import com.example.pasartani.domain.model.UserModel
import com.example.pasartani.domain.model.UserRole
import com.example.pasartani.domain.model.VerificationStatus
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Model Data Komoditas B2B Terkoneksi Firestore
 */
data class B2BCommodityFirestore(
    val id: String = "",
    val name: String = "",
    val category: String = "Buah-Buahan",
    val pricePerKg: Long = 0L,
    val stockKg: Int = 0,
    val minOrderKg: Int = 500, // MOQ (Minimum Order Quantity)
    val grade: String = "Grade A (Super)", // Standard Grading (Grade A, B, C)
    val harvestStatus: String = "Siap Angkut",
    val pickupPoint: String = "Dermaga Ro-Ro Air Putih",
    val district: String = "Bantan",
    val farmerName: String = "Pak H. Mahmud Syukri",
    val farmerPhone: String = "081268892110",
    val imageUrl: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Model Data Transaksi, Escrow & Sistem Tracking Pengiriman B2B Terkoneksi Firestore
 *
 * Siklus Tahapan Tracking (1 s/d 7):
 * 1: PENDING          -> Menunggu Konfirmasi Petani
 * 2: ACCEPTED         -> Disetujui Petani (Menunggu Pembayaran Escrow)
 * 3: PROCESSING       -> Dana Aman di Escrow (Sedang Dipanen & Dikemas)
 * 4: READY_FOR_PICKUP -> Siap Dijemput di Titik Muat (Menunggu Verifikasi QR/PIN Sopir)
 * 5: IN_DELIVERY      -> Dalam Pengantaran (Perjalanan Darat / Penyeberangan Ro-Ro)
 * 6: DELIVERED        -> Tiba di Tujuan & Mutu Fisik Dikonfirmasi Pembeli
 * 7: RELEASED         -> Transaksi Selesai & Dana Escrow Cair ke Dompet Petani
 */
data class B2BOrderFirestore(
    val id: String = "",
    val orderNumber: String = "PTB-BKS-001",
    val trackingNumber: String = "",
    val commodityName: String = "",
    val buyerName: String = "CV. Riau Pangan Lestari",
    val buyerPhone: String = "081176543210",
    val sellerName: String = "Pak H. Mahmud (Poktan Bantan)",
    val sellerPhone: String = "081268892110",
    val volumeKg: Int = 5000,
    val pricePerKg: Long = 1400L,
    val grossTotal: Long = 7000000L,
    val feePercent: Double = 3.5,
    val feeAmount: Long = 245000L,
    val netFarmerAmount: Long = 6755000L,
    val pickupPoint: String = "Dermaga Ro-Ro Air Putih, Bengkalis",
    val deliveryDestination: String = "Gudang Utama Distributor (Duri / Pekanbaru)",
    val driverName: String = "Budi Santoso (Ekspedisi Lintas Riau)",
    val driverPhone: String = "081371229900",
    val vehiclePlate: String = "BM 8492 AD (Colt Diesel 8T)",
    val pickupPin: String = "742918",
    val pickupStep: Int = 1,
    val orderStatus: String = "PENDING", // PENDING, ACCEPTED, PROCESSING, READY_FOR_PICKUP, ESCROW_PAID, IN_DELIVERY, DELIVERED, RELEASED, REJECTED, DISPUTED
    val escrowStatus: String = "MENUNGGU_TRANSFER", // MENUNGGU_TRANSFER, DANA_ESCROW_TERKUNCI, SELESAI_DANA_CAIR, DIKEMBALIKAN
    val paymentTerm: String = "ESCROW_INSTANT", // ESCROW_INSTANT (Rekber BRK Syariah), TOP_14_DAYS (Term of Payment Invoice)
    val currentLocationNote: String = "",
    val trackingHistory: List<String> = emptyList(),
    val actualTonnageKg: Int = 5000,
    val qualityGrade: String = "Grade A (Super)",
    val qualityRating: Int = 5,
    val notes: String = "",
    val disputeReason: String = "",
    val disputeResolution: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class TrackingTimelineEntry(
    val timestamp: Long,
    val title: String,
    val detail: String
)

fun B2BOrderFirestore.effectiveStage(): Int {
    return when (orderStatus) {
        "PENDING" -> 1
        "ACCEPTED" -> 2
        "PROCESSING" -> 3
        "READY_FOR_PICKUP" -> 4
        "ESCROW_PAID" -> when {
            pickupStep <= 2 -> 3
            pickupStep in 3..4 -> 4
            else -> 5
        }
        "IN_DELIVERY" -> 5
        "DELIVERED" -> 6
        "RELEASED" -> 7
        "DISPUTED" -> if (pickupStep in 1..7) pickupStep.coerceAtLeast(5) else 5
        "REJECTED" -> 1
        else -> pickupStep.coerceIn(1, 7)
    }
}

fun B2BOrderFirestore.statusLabel(): String {
    return when (orderStatus) {
        "REJECTED" -> "DITOLAK / DIBATALKAN"
        "DISPUTED" -> "DALAM MEDIASI SENGKETA"
        else -> when (effectiveStage()) {
            1 -> "MENUNGGU KONFIRMASI PETANI"
            2 -> "MENUNGGU PEMBAYARAN ESCROW"
            3 -> "DIPROSES • PANEN & KEMAS"
            4 -> "SIAP DIJEMPUT DI TITIK MUAT"
            5 -> "DALAM PENGANTARAN"
            6 -> "TIBA & DITERIMA PEMBELI"
            7 -> "SELESAI • DANA CAIR"
            else -> "DIPROSES"
        }
    }
}

fun B2BOrderFirestore.statusDescription(): String {
    if (currentLocationNote.isNotBlank() && orderStatus != "REJECTED" && orderStatus != "DISPUTED") {
        return currentLocationNote
    }
    return when (orderStatus) {
        "REJECTED" -> disputeResolution.ifBlank { "Pesanan tidak disetujui atau dibatalkan." }
        "DISPUTED" -> "Sengketa aktif: ${disputeReason.ifBlank { "Menunggu putusan mediasi Auditor Admin Bengkalis." }}"
        else -> when (effectiveStage()) {
            1 -> "Penawaran telah dikirim ke Petani. Menunggu konfirmasi ketersediaan stok & harga."
            2 -> "Petani telah menyetujui pesanan. Silakan selesaikan pembayaran ke Rekening Bersama Escrow."
            3 -> "Dana aman terkunci di Escrow BRK Syariah. Petani sedang memanen, menyortir grade & mengemas muatan."
            4 -> "Komoditas siap di $pickupPoint. Menunggu serah terima armada & verifikasi QR/PIN sopir."
            5 -> "Muatan sedang dalam pengantaran oleh armada $vehiclePlate menuju $deliveryDestination."
            6 -> "Barang telah tiba dan dikonfirmasi sesuai mutu oleh Distributor. Menunggu pencairan dana Escrow."
            7 -> "Transaksi selesai 100%. Dana bersih telah dicairkan ke Dompet Petani."
            else -> "Memproses pesanan logistik B2B."
        }
    }
}

fun B2BOrderFirestore.resolvedTrackingNumber(): String {
    if (trackingNumber.isNotBlank()) return trackingNumber
    val suffix = orderNumber.takeLast(4).ifBlank { id.takeLast(4).uppercase() }
    return "RESI-BKS-$suffix"
}

fun formatTrackingTime(millis: Long): String {
    return try {
        val sdf = SimpleDateFormat("dd MMM, HH:mm 'WIB'", Locale.forLanguageTag("id-ID"))
        sdf.format(Date(millis))
    } catch (_: Exception) {
        "Baru saja"
    }
}

fun B2BOrderFirestore.parsedTrackingTimeline(): List<TrackingTimelineEntry> {
    val parsed = trackingHistory.mapNotNull { raw ->
        val parts = raw.split("|", limit = 3)
        if (parts.size == 3) {
            val ts = parts[0].toLongOrNull() ?: updatedAt
            TrackingTimelineEntry(timestamp = ts, title = parts[1], detail = parts[2])
        } else null
    }
    if (parsed.isNotEmpty()) {
        return parsed.sortedByDescending { it.timestamp }
    }

    // Fallback timeline otomatis untuk dokumen pesanan lama di Firestore
    val stage = effectiveStage()
    val synthetic = mutableListOf<TrackingTimelineEntry>()
    val baseTime = if (createdAt > 0) createdAt else (updatedAt - 7200_000L)

    synthetic.add(
        TrackingTimelineEntry(
            timestamp = baseTime,
            title = "Pesanan & Kontrak Dibuat",
            detail = "Pengajuan pembelian $volumeKg Kg $commodityName oleh $buyerName."
        )
    )
    if (orderStatus == "REJECTED") {
        synthetic.add(
            TrackingTimelineEntry(
                timestamp = updatedAt,
                title = "Pesanan Ditolak / Dibatalkan",
                detail = disputeResolution.ifBlank { "Kontrak dibatalkan atau tidak disetujui." }
            )
        )
        return synthetic.sortedByDescending { it.timestamp }
    }
    if (stage >= 2) {
        synthetic.add(
            TrackingTimelineEntry(
                timestamp = baseTime + 600_000L,
                title = "Disetujui Petani",
                detail = "$sellerName menyetujui kesepakatan tonase & harga grosir."
            )
        )
    }
    if (stage >= 3) {
        synthetic.add(
            TrackingTimelineEntry(
                timestamp = baseTime + 1200_000L,
                title = "Dana Diamankan di Escrow & Diproses",
                detail = "Pembayaran terkunci di Rekber BRK Syariah. Petani memanen & menyortir komoditas."
            )
        )
    }
    if (stage >= 4) {
        synthetic.add(
            TrackingTimelineEntry(
                timestamp = baseTime + 2400_000L,
                title = "Siap Dijemput di Titik Muat",
                detail = "Komoditas siap dimuat di $pickupPoint. Menunggu verifikasi tiket QR/PIN sopir."
            )
        )
    }
    if (stage >= 5) {
        synthetic.add(
            TrackingTimelineEntry(
                timestamp = baseTime + 3600_000L,
                title = "Dalam Pengantaran",
                detail = currentLocationNote.ifBlank { "Muatan terverifikasi & berangkat menggunakan armada $vehiclePlate menuju $deliveryDestination." }
            )
        )
    }
    if (orderStatus == "DISPUTED") {
        synthetic.add(
            TrackingTimelineEntry(
                timestamp = updatedAt,
                title = "Dalam Mediasi Sengketa",
                detail = disputeReason.ifBlank { "Klaim ketidaksesuaian mutu/tonase sedang dimediasi Admin Bengkalis." }
            )
        )
    }
    if (stage >= 6) {
        synthetic.add(
            TrackingTimelineEntry(
                timestamp = if (stage == 6) updatedAt else baseTime + 5400_000L,
                title = "Tiba di Tujuan & Cek Mutu Selesai",
                detail = "Diterima oleh $buyerName ($actualTonnageKg Kg • $qualityGrade)."
            )
        )
    }
    if (stage >= 7) {
        synthetic.add(
            TrackingTimelineEntry(
                timestamp = updatedAt,
                title = "Transaksi Selesai & Dana Escrow Cair",
                detail = "Dana bersih telah dirilis dari Rekening Bersama ke Dompet Petani."
            )
        )
    }
    return synthetic.sortedByDescending { it.timestamp }
}

/**
 * Model Data Penarikan Saldo Dompet Petani
 */
data class B2BWithdrawalFirestore(
    val id: String = "",
    val farmerId: String = "",
    val farmerName: String = "",
    val amount: Long = 0L,
    val bankAccount: String = "",
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    val createdAt: Long = System.currentTimeMillis()
)

/**
 * Repository Pusat Integrasi Firebase Firestore
 * Menghubungkan seluruh fitur Petani, Distributor, dan Admin secara Live Real-time
 */
class B2BFirestoreRepository(
    private val firestore: FirebaseFirestore = FirebaseModule.firestore
) {
    private val commoditiesCollection = firestore.collection("b2b_commodities")
    private val ordersCollection = firestore.collection("b2b_orders")
    private val settingsDoc = firestore.collection("platform_settings").document("global_fee")
    private val usersCollection = firestore.collection("users")
    private val withdrawalsCollection = firestore.collection("b2b_withdrawals")

    // ========================================================================
    // 1. FITUR KOMODITAS (PETANI & DISTRIBUTOR)
    // ========================================================================

    /**
     * Mengamati seluruh komoditas secara Real-Time dari Firestore
     * Jika koleksi masih kosong, otomatis melakukan seeding komoditas awal Bengkalis
     */
    fun observeCommodities(): Flow<List<B2BCommodityFirestore>> = callbackFlow {
        val listener = commoditiesCollection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(fallbackCommodities())
                    return@addSnapshotListener
                }

                if (snapshot == null || snapshot.isEmpty) {
                    // Seed data awal ke Firestore secara asynchronous
                    seedInitialCommoditiesIfEmpty()
                    trySend(fallbackCommodities())
                } else {
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(B2BCommodityFirestore::class.java)?.copy(id = doc.id)
                    }
                    trySend(if (list.isEmpty()) fallbackCommodities() else list)
                }
            }

        awaitClose { listener.remove() }
    }

    /**
     * Tambah Komoditas Baru Langsung ke Cloud Firestore
     */
    suspend fun uploadCommodityPhoto(uri: Uri): String {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
            ?: throw IllegalStateException("Silakan masuk untuk mengunggah foto")
        val ref = FirebaseStorage.getInstance().reference
            .child("commodity_photos/$uid/${UUID.randomUUID()}")
        ref.putFile(uri).await()
        return ref.downloadUrl.await().toString()
    }

    suspend fun addCommodity(commodity: B2BCommodityFirestore): Result<String> {
        return try {
            val docRef = commoditiesCollection.document()
            val payload = commodity.copy(id = docRef.id, createdAt = System.currentTimeMillis())
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Perbarui Komoditas Hasil Panen yang Sudah Ada
     */
    suspend fun updateCommodity(commodity: B2BCommodityFirestore): Result<Unit> {
        return try {
            if (commodity.id.isBlank()) return Result.failure(IllegalArgumentException("ID Komoditas tidak valid"))
            commoditiesCollection.document(commodity.id).set(commodity).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Hapus Komoditas dari Katalog
     */
    suspend fun deleteCommodity(commodityId: String): Result<Unit> {
        return try {
            commoditiesCollection.document(commodityId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) { throw e }
    catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun seedInitialCommoditiesIfEmpty() {
        try {
            val initialList = fallbackCommodities()
            val batch = firestore.batch()
            for (item in initialList) {
                val docRef = commoditiesCollection.document(item.id)
                batch.set(docRef, item)
            }
            batch.commit()
        } catch (_: Exception) {}
    }

    private fun fallbackCommodities(): List<B2BCommodityFirestore> = listOf(
        B2BCommodityFirestore(
            id = "b2b_1",
            name = "Durian Tembaga Selat Baru",
            category = "Buah-Buahan",
            pricePerKg = 38000L,
            stockKg = 2500,
            minOrderKg = 200,
            grade = "Grade A (Super)",
            harvestStatus = "Siap Angkut",
            pickupPoint = "Dermaga Ro-Ro Air Putih",
            district = "Bantan",
            imageUrl = "https://images.unsplash.com/photo-1587132137056-bfbf0166836e?w=500"
        ),
        B2BCommodityFirestore(
            id = "b2b_2",
            name = "Nanas Madu Gambut Super",
            category = "Buah-Buahan",
            pricePerKg = 6500L,
            stockKg = 6000,
            minOrderKg = 1000,
            grade = "Grade A (Super)",
            harvestStatus = "Pra-Panen (3 Hari)",
            pickupPoint = "Kebun Siak Kecil",
            district = "Siak Kecil",
            imageUrl = "https://images.unsplash.com/photo-1550258987-190a2d41a8ba?w=500"
        ),
        B2BCommodityFirestore(
            id = "b2b_3",
            name = "Pisang Nipah Bengkalis",
            category = "Buah-Buahan",
            pricePerKg = 5000L,
            stockKg = 3000,
            minOrderKg = 500,
            grade = "Grade B (Standar)",
            harvestStatus = "Siap Angkut",
            pickupPoint = "Kebun Bantan Sari",
            district = "Bantan",
            imageUrl = "https://images.unsplash.com/photo-1571771894821-ce9b6c11b08e?w=500"
        ),
        B2BCommodityFirestore(
            id = "b2b_4",
            name = "Ubi Kayu / Singkong Gajah",
            category = "Umbi & Palawija",
            pricePerKg = 1500L,
            stockKg = 15000,
            minOrderKg = 3000,
            grade = "Grade A (Industri)",
            harvestStatus = "Siap Angkut",
            pickupPoint = "Kebun Bantan Sari",
            district = "Bantan",
            imageUrl = "https://images.unsplash.com/photo-1598170845058-32b9d6a5c317?w=500"
        ),
        B2BCommodityFirestore(
            id = "b2b_5",
            name = "Kelapa Sawit TBS (Marihat)",
            category = "Perkebunan",
            pricePerKg = 2450L,
            stockKg = 28000,
            minOrderKg = 5000,
            grade = "Grade A (Pabrik)",
            harvestStatus = "Siap Angkut",
            pickupPoint = "Simpang Sebanga Mandau",
            district = "Mandau",
            imageUrl = "https://images.unsplash.com/photo-1592417817098-8f3d69104a47?w=500"
        ),
        B2BCommodityFirestore(
            id = "b2b_6",
            name = "Cabai Merah Keriting",
            category = "Sayuran",
            pricePerKg = 32000L,
            stockKg = 1800,
            minOrderKg = 100,
            grade = "Grade A (Super)",
            harvestStatus = "Siap Angkut",
            pickupPoint = "Kebun Pinggir KM 8",
            district = "Pinggir",
            imageUrl = "https://images.unsplash.com/photo-1588252303782-cb80119abd6d?w=500"
        ),
        B2BCommodityFirestore(
            id = "b2b_7",
            name = "Madu Hutan Hitam Riau (Akasia)",
            category = "Hasil Hutan & Madu",
            pricePerKg = 120000L,
            stockKg = 800,
            minOrderKg = 20,
            grade = "Murni 100% Super",
            harvestStatus = "Siap Kirim",
            pickupPoint = "Gudang Hutan Bukit Batu",
            district = "Bukit Batu",
            farmerName = "Kelompok Tani Lebah Akasia",
            farmerPhone = "081268892110",
            imageUrl = "https://images.unsplash.com/photo-1587049352846-4a222e784d38?w=500"
        )
    )

    // ========================================================================
    // 2. FITUR PESANAN, NEGOSIASI & ESCROW
    // ========================================================================

    /**
     * Mengamati pesanan secara Real-Time dari Firestore
     */
    fun observeOrders(): Flow<List<B2BOrderFirestore>> = callbackFlow {
        val listener = ordersCollection
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(fallbackOrders())
                    return@addSnapshotListener
                }

                if (snapshot == null || snapshot.isEmpty) {
                    seedInitialOrdersIfEmpty()
                    trySend(fallbackOrders())
                } else {
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(B2BOrderFirestore::class.java)?.copy(id = doc.id)
                    }
                    trySend(if (list.isEmpty()) fallbackOrders() else list)
                }
            }

        awaitClose { listener.remove() }
    }

    /**
     * Distributor membuat tawaran / pesanan baru ke Firestore (Tahap 1: PENDING)
     */
    suspend fun createOrder(order: B2BOrderFirestore): Result<String> {
        return try {
            val now = System.currentTimeMillis()
            val suffix = now.toString().takeLast(6)
            val generatedPin = (100000..999999).random().toString()
            val docRef = ordersCollection.document()
            val initialLog = "$now|Pesanan & Nego Dibuat|Pengajuan pembelian grosir ${order.volumeKg} Kg ${order.commodityName} dikirim oleh ${order.buyerName}."
            val payload = order.copy(
                id = docRef.id,
                orderNumber = "PTB-BKS-$suffix",
                trackingNumber = "RESI-BKS-$suffix",
                pickupPin = if (order.pickupPin.isBlank() || order.pickupPin == "742918") generatedPin else order.pickupPin,
                pickupStep = 1,
                orderStatus = "PENDING",
                escrowStatus = "MENUNGGU_TRANSFER",
                currentLocationNote = "Menunggu persetujuan stok & jadwal panen dari Petani.",
                trackingHistory = listOf(initialLog),
                createdAt = now,
                updatedAt = now
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) { throw e }
    catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Petani menerima pesanan masuk (Tahap 2: ACCEPTED -> Menunggu Pembayaran Escrow)
     */
    suspend fun acceptOrder(orderId: String): Result<Unit> {
        return try {
            val now = System.currentTimeMillis()
            val logEntry = "$now|Disetujui Petani|Petani menyetujui ketersediaan stok & kontrak harga. Menunggu pembayaran Rekening Bersama Escrow."
            ordersCollection.document(orderId).update(
                mapOf(
                    "orderStatus" to "ACCEPTED",
                    "pickupStep" to 2,
                    "escrowStatus" to "MENUNGGU_TRANSFER",
                    "currentLocationNote" to "Disetujui Petani. Menunggu Distributor melakukan transfer ke Escrow BRK Syariah.",
                    "trackingHistory" to FieldValue.arrayUnion(logEntry),
                    "updatedAt" to now
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) { throw e }
    catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Petani menolak penawaran
     */
    suspend fun rejectOrder(orderId: String): Result<Unit> {
        return try {
            val now = System.currentTimeMillis()
            val logEntry = "$now|Pesanan Ditolak|Penawaran pembelian belum disetujui oleh pihak petani."
            ordersCollection.document(orderId).update(
                mapOf(
                    "orderStatus" to "REJECTED",
                    "currentLocationNote" to "Penawaran ditolak oleh Petani.",
                    "trackingHistory" to FieldValue.arrayUnion(logEntry),
                    "updatedAt" to now
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) { throw e }
    catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Distributor melakukan pembayaran ke Rekening Bersama Escrow (Tahap 3: PROCESSING - Panen & Kemas)
     */
    suspend fun payEscrow(
        orderId: String,
        deliveryDestination: String = "",
        driverName: String = "",
        vehiclePlate: String = ""
    ): Result<Unit> {
        return try {
            val now = System.currentTimeMillis()
            val logEntry = "$now|Pembayaran Escrow Terverifikasi|Dana terkunci aman di Rekber BRK Syariah. Petani memulai proses panen, sortir mutu & pengemasan."
            val updates = mutableMapOf<String, Any>(
                "orderStatus" to "PROCESSING",
                "escrowStatus" to "DANA_ESCROW_TERKUNCI",
                "pickupStep" to 3,
                "currentLocationNote" to "Dana aman di Escrow. Petani sedang memanen, menyortir mutu grade & mengemas komoditas.",
                "trackingHistory" to FieldValue.arrayUnion(logEntry),
                "updatedAt" to now
            )
            if (deliveryDestination.isNotBlank()) updates["deliveryDestination"] = deliveryDestination.trim()
            if (driverName.isNotBlank()) updates["driverName"] = driverName.trim()
            if (vehiclePlate.isNotBlank()) updates["vehiclePlate"] = vehiclePlate.trim()

            ordersCollection.document(orderId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) { throw e }
    catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Petani menandai panen/kemas selesai & barang siap dijemput di titik muat (Tahap 4: READY_FOR_PICKUP)
     */
    suspend fun markOrderReadyForPickup(
        orderId: String,
        pickupLocationDetail: String = ""
    ): Result<Unit> {
        return try {
            val now = System.currentTimeMillis()
            val detail = pickupLocationDetail.ifBlank { "Komoditas telah selesai dikemas & siap dimuat ke armada truk di titik kumpul." }
            val logEntry = "$now|Siap Dijemput di Titik Muat|$detail"
            ordersCollection.document(orderId).update(
                mapOf(
                    "orderStatus" to "READY_FOR_PICKUP",
                    "pickupStep" to 4,
                    "currentLocationNote" to detail,
                    "trackingHistory" to FieldValue.arrayUnion(logEntry),
                    "updatedAt" to now
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) { throw e }
    catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Pembaruan Status Stepper Penjemputan / Pengantaran secara manual
     */
    suspend fun updatePickupStep(orderId: String, newStep: Int): Result<Unit> {
        return try {
            val now = System.currentTimeMillis()
            val status = when (newStep) {
                1 -> "PENDING"
                2 -> "ACCEPTED"
                3 -> "PROCESSING"
                4 -> "READY_FOR_PICKUP"
                5 -> "IN_DELIVERY"
                6 -> "DELIVERED"
                7 -> "RELEASED"
                else -> "PROCESSING"
            }
            ordersCollection.document(orderId).update(
                mapOf(
                    "pickupStep" to newStep,
                    "orderStatus" to status,
                    "updatedAt" to now
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) { throw e }
    catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Verifikasi PIN / QR Serah Terima Muat oleh Petani -> Mengubah status ke Tahap 5: DALAM PENGANTARAN (IN_DELIVERY)
     */
    suspend fun verifyPickupPin(
        orderId: String,
        enteredPin: String,
        driverNameInput: String = "",
        vehiclePlateInput: String = ""
    ): Result<Boolean> {
        return try {
            val doc = ordersCollection.document(orderId).get().await()
            val realPin = doc.getString("pickupPin") ?: "742918"
            if (enteredPin.trim() == realPin.trim()) {
                val now = System.currentTimeMillis()
                val resolvedPlate = vehiclePlateInput.ifBlank { doc.getString("vehiclePlate") ?: "Armada Truk B2B" }
                val resolvedDest = doc.getString("deliveryDestination") ?: "Gudang Tujuan Distributor"
                val detail = "Serah terima muat terverifikasi (QR/PIN cocok). Armada $resolvedPlate berangkat dalam pengantaran menuju $resolvedDest."
                val logEntry = "$now|Dalam Pengantaran (Armada Berangkat)|$detail"
                val updates = mutableMapOf<String, Any>(
                    "pickupStep" to 5,
                    "orderStatus" to "IN_DELIVERY",
                    "currentLocationNote" to detail,
                    "trackingHistory" to FieldValue.arrayUnion(logEntry),
                    "updatedAt" to now
                )
                if (driverNameInput.isNotBlank()) updates["driverName"] = driverNameInput.trim()
                if (vehiclePlateInput.isNotBlank()) updates["vehiclePlate"] = vehiclePlateInput.trim()

                ordersCollection.document(orderId).update(updates).await()
                Result.success(true)
            } else {
                Result.success(false)
            }
        } catch (e: CancellationException) { throw e }
    catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Update posisi / checkpoint perjalanan selama status DALAM PENGANTARAN (Tahap 5)
     */
    suspend fun updateDeliveryCheckpoint(
        orderId: String,
        checkpointTitle: String,
        locationDetail: String,
        driverNameInput: String = "",
        vehiclePlateInput: String = ""
    ): Result<Unit> {
        return try {
            val now = System.currentTimeMillis()
            val logEntry = "$now|$checkpointTitle|$locationDetail"
            val updates = mutableMapOf<String, Any>(
                "pickupStep" to 5,
                "orderStatus" to "IN_DELIVERY",
                "currentLocationNote" to locationDetail,
                "trackingHistory" to FieldValue.arrayUnion(logEntry),
                "updatedAt" to now
            )
            if (driverNameInput.isNotBlank()) updates["driverName"] = driverNameInput.trim()
            if (vehiclePlateInput.isNotBlank()) updates["vehiclePlate"] = vehiclePlateInput.trim()

            ordersCollection.document(orderId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) { throw e }
    catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Admin merilis dana Escrow ke Rekening Petani (Tahap 7: RELEASED)
     */
    suspend fun releaseEscrow(orderId: String): Result<Unit> {
        return try {
            val now = System.currentTimeMillis()
            val logEntry = "$now|Transaksi Selesai & Dana Cair|Auditor Escrow telah mengotorisasi pencairan dana bersih ke Dompet Petani."
            ordersCollection.document(orderId).update(
                mapOf(
                    "pickupStep" to 7,
                    "orderStatus" to "RELEASED",
                    "escrowStatus" to "SELESAI_DANA_CAIR",
                    "currentLocationNote" to "Transaksi selesai. Dana bersih telah cair ke saldo dompet petani.",
                    "trackingHistory" to FieldValue.arrayUnion(logEntry),
                    "updatedAt" to now
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) { throw e }
    catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Distributor konfirmasi penerimaan muatan di gudang tujuan beserta cek mutu & timbangan fisik (Tahap 6: DELIVERED)
     */
    suspend fun confirmOrderQuality(
        orderId: String,
        actualTonnage: Int,
        grade: String,
        rating: Int,
        notes: String
    ): Result<Unit> {
        return try {
            val now = System.currentTimeMillis()
            val detail = "Barang diterima di tujuan ($actualTonnage Kg • $grade • Rating $rating/5). Menunggu rilis dana Escrow."
            val logEntry = "$now|Tiba di Tujuan & Diterima Pembeli|$detail"
            ordersCollection.document(orderId).update(
                mapOf(
                    "pickupStep" to 6,
                    "orderStatus" to "DELIVERED",
                    "actualTonnageKg" to actualTonnage,
                    "qualityGrade" to grade,
                    "qualityRating" to rating,
                    "notes" to notes,
                    "currentLocationNote" to detail,
                    "trackingHistory" to FieldValue.arrayUnion(logEntry),
                    "updatedAt" to now
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) { throw e }
    catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Mengajukan klaim sengketa (Dispute) oleh Distributor atau Petani
     */
    suspend fun raiseDispute(orderId: String, reason: String): Result<Unit> {
        return try {
            val now = System.currentTimeMillis()
            val logEntry = "$now|Klaim Sengketa Diajukan|Alasan: $reason (Dana Escrow dibekukan sementara untuk mediasi Admin)."
            ordersCollection.document(orderId).update(
                mapOf(
                    "orderStatus" to "DISPUTED",
                    "disputeReason" to reason,
                    "currentLocationNote" to "Dalam mediasi sengketa: $reason",
                    "trackingHistory" to FieldValue.arrayUnion(logEntry),
                    "updatedAt" to now
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) { throw e }
    catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Admin menyelesaikan sengketa (Resolusi Sengketa)
     */
    suspend fun resolveDispute(orderId: String, resolution: String, refundBuyer: Boolean): Result<Unit> {
        return try {
            val now = System.currentTimeMillis()
            val status = if (refundBuyer) "REJECTED" else "RELEASED"
            val step = if (refundBuyer) 1 else 7
            val escrowStatus = if (refundBuyer) "DIKEMBALIKAN" else "SELESAI_DANA_CAIR"
            val title = if (refundBuyer) "Sengketa Selesai (Refund Pembeli)" else "Sengketa Selesai (Dana Rilis ke Petani)"
            val logEntry = "$now|$title|$resolution"
            ordersCollection.document(orderId).update(
                mapOf(
                    "pickupStep" to step,
                    "orderStatus" to status,
                    "escrowStatus" to escrowStatus,
                    "disputeResolution" to resolution,
                    "currentLocationNote" to resolution,
                    "trackingHistory" to FieldValue.arrayUnion(logEntry),
                    "updatedAt" to now
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) { throw e }
    catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ========================================================================
    // 3. FITUR DOMPET & PENARIKAN DANA (WITHDRAWAL)
    // ========================================================================

    /**
     * Petani mengajukan penarikan dana ke rekening bank
     */
    suspend fun requestWithdrawal(
        farmerId: String,
        farmerName: String,
        amount: Long,
        bankInfo: String
    ): Result<String> {
        return try {
            val docRef = withdrawalsCollection.document()
            val withdrawal = B2BWithdrawalFirestore(
                id = docRef.id,
                farmerId = farmerId,
                farmerName = farmerName,
                amount = amount,
                bankAccount = bankInfo,
                status = "PENDING",
                createdAt = System.currentTimeMillis()
            )
            docRef.set(withdrawal).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) { throw e }
    catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Memantau daftar penarikan dana secara Realtime
     */
    fun observeWithdrawals(): Flow<List<B2BWithdrawalFirestore>> = callbackFlow {
        val listener = withdrawalsCollection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(B2BWithdrawalFirestore::class.java)?.copy(id = doc.id)
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { listener.remove() }
    }

    private fun seedInitialOrdersIfEmpty() {
        try {
            val batch = firestore.batch()
            for (ord in fallbackOrders()) {
                val docRef = ordersCollection.document(ord.id)
                batch.set(docRef, ord)
            }
            batch.commit()
        } catch (_: Exception) {}
    }

    private fun fallbackOrders(): List<B2BOrderFirestore> {
        val now = System.currentTimeMillis()
        return listOf(
            B2BOrderFirestore(
                id = "ord_001",
                orderNumber = "PTB-BKS-0089",
                trackingNumber = "RESI-BKS-0089",
                commodityName = "Ubi Kayu / Singkong Gajah",
                buyerName = "CV. Riau Pangan Lestari",
                buyerPhone = "081176543210",
                sellerName = "Pak H. Mahmud Syukri (Poktan Bantan)",
                sellerPhone = "081268892110",
                volumeKg = 5000,
                pricePerKg = 1400L,
                grossTotal = 7000000L,
                feePercent = 3.5,
                feeAmount = 245000L,
                netFarmerAmount = 6755000L,
                pickupPoint = "Dermaga Ro-Ro Air Putih, Bengkalis",
                deliveryDestination = "Gudang Distribusi Duri, Kec. Mandau",
                driverName = "Budi Santoso (Ekspedisi Lintas Riau)",
                driverPhone = "081371229900",
                vehiclePlate = "BM 8492 AD (Colt Diesel 8T)",
                pickupPin = "742918",
                pickupStep = 5,
                orderStatus = "IN_DELIVERY",
                escrowStatus = "DANA_ESCROW_TERKUNCI",
                currentLocationNote = "Menyeberang Kapal Ro-Ro Air Putih (Pulau Bengkalis) menuju Sei Selari Pakning.",
                trackingHistory = listOf(
                    "${now - 10800_000L}|Pesanan & Nego Dibuat|Pengajuan pembelian 5.000 Kg Ubi Kayu / Singkong Gajah oleh CV. Riau Pangan Lestari.",
                    "${now - 9000_000L}|Disetujui Petani|Pak H. Mahmud Syukri menyetujui stok & kontrak harga grosir.",
                    "${now - 7200_000L}|Pembayaran Escrow Terverifikasi|Dana Rp7.000.000 diamankan di Rekber BRK Syariah. Komoditas dipanen & dikemas.",
                    "${now - 5400_000L}|Siap Dijemput di Titik Muat|Muatan tiba di Dermaga Ro-Ro Air Putih, Bengkalis.",
                    "${now - 3600_000L}|Dalam Pengantaran (Armada Berangkat)|Tiket QR/PIN sopir terverifikasi. Armada BM 8492 AD berangkat membawa 5.000 Kg muatan.",
                    "${now - 1800_000L}|Menyeberang Kapal Ro-Ro|Menyeberang Kapal Ro-Ro Air Putih (Pulau Bengkalis) menuju Sei Selari Pakning."
                ),
                createdAt = now - 10800_000L,
                updatedAt = now - 1800_000L
            ),
            B2BOrderFirestore(
                id = "ord_002",
                orderNumber = "PTB-BKS-0090",
                trackingNumber = "RESI-BKS-0090",
                commodityName = "Nanas Madu Gambut Super",
                buyerName = "PT. Agro Selat Malaka Mandiri",
                buyerPhone = "081276543210",
                sellerName = "Poktan Berkah Gambut (Siak Kecil)",
                sellerPhone = "081399887711",
                volumeKg = 6000,
                pricePerKg = 6200L,
                grossTotal = 37200000L,
                feePercent = 3.5,
                feeAmount = 1302000L,
                netFarmerAmount = 35898000L,
                pickupPoint = "Kebun Siak Kecil, Bengkalis",
                deliveryDestination = "Gudang Sentral Pekanbaru",
                driverName = "Rudi Hartono (Kargo Agro Riau)",
                driverPhone = "081265448899",
                vehiclePlate = "BM 9104 TU (Fuso Box 10T)",
                pickupPin = "319402",
                pickupStep = 4,
                orderStatus = "READY_FOR_PICKUP",
                escrowStatus = "DANA_ESCROW_TERKUNCI",
                currentLocationNote = "Panen & sortir selesai. Komoditas siap dimuat ke armada di Kebun Siak Kecil.",
                trackingHistory = listOf(
                    "${now - 7200_000L}|Pesanan & Nego Dibuat|Pengajuan pembelian 6.000 Kg Nanas Madu Gambut Super oleh PT. Agro Selat Malaka Mandiri.",
                    "${now - 5400_000L}|Disetujui Petani|Poktan Berkah Gambut menyetujui kontrak.",
                    "${now - 3600_000L}|Pembayaran Escrow Terverifikasi|Dana Rp37.200.000 diamankan di Rekber BRK Syariah. Proses petik & sortir Grade A.",
                    "${now - 900_000L}|Siap Dijemput di Titik Muat|Panen & sortir selesai. Komoditas siap dimuat ke armada di Kebun Siak Kecil."
                ),
                createdAt = now - 7200_000L,
                updatedAt = now - 900_000L
            )
        )
    }

    // ========================================================================
    // 3. FITUR PENGATURAN FEE PLATFORM (ADMIN)
    // ========================================================================

    fun observePlatformFee(): Flow<Double> = callbackFlow {
        val listener = settingsDoc.addSnapshotListener { snapshot, _ ->
            val fee = snapshot?.getDouble("feePercentage") ?: 3.5
            trySend(fee)
        }
        awaitClose { listener.remove() }
    }

    suspend fun updatePlatformFee(feePercent: Double): Result<Unit> {
        return try {
            settingsDoc.set(mapOf("feePercentage" to feePercent, "updatedAt" to System.currentTimeMillis())).await()
            Result.success(Unit)
        } catch (e: CancellationException) { throw e }
    catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ========================================================================
    // 4. VERIFIKASI KYC & AKUN PENGGUNA (ADMIN)
    // ========================================================================

    fun observeUsers(): Flow<List<UserModel>> = callbackFlow {
        val listener = usersCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            val list = snapshot?.documents?.mapNotNull { doc ->
                doc.toObject(UserModel::class.java)?.copy(uid = doc.id)
            } ?: emptyList()
            trySend(list)
        }
        awaitClose { listener.remove() }
    }

    suspend fun verifyUserKyc(uid: String, isApproved: Boolean): Result<Unit> {
        return try {
            val status = if (isApproved) VerificationStatus.VERIFIED.name else VerificationStatus.REJECTED.name
            usersCollection.document(uid).update(
                mapOf(
                    "verificationStatus" to status,
                    "updatedAt" to System.currentTimeMillis()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) { throw e }
    catch (e: Exception) {
            Result.failure(e)
        }
    }
}
