package com.example.pasartani.data.repository

import com.example.pasartani.domain.model.PreOrderBooking
import com.example.pasartani.domain.model.PreOrderCommodity
import com.example.pasartani.domain.model.PreOrderStatus
import com.example.pasartani.domain.repository.PreOrderRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebasePreOrderRepositoryImpl(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : PreOrderRepository {

    private val preOrdersCollection = firestore.collection("pre_orders")
    private val bookingsCollection = firestore.collection("pre_order_bookings")

    override fun observeFarmerPreOrders(farmerId: String): Flow<List<PreOrderCommodity>> = callbackFlow {
        val query = if (farmerId.isNotBlank()) {
            preOrdersCollection.whereEqualTo("farmerId", farmerId)
        } else {
            preOrdersCollection
        }

        val listener = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }

            val items = snapshot?.documents?.mapNotNull { doc ->
                doc.toObject(PreOrderCommodity::class.java)?.copy(
                    preOrderId = doc.id,
                    availableQuotaKg = (
                        (doc.getDouble("maxQuotaKg") ?: 0.0) - (doc.getDouble("reservedQuotaKg") ?: 0.0)
                    ).coerceAtLeast(0.0)
                )
            }?.sortedByDescending { it.createdAt } ?: emptyList()

            trySend(items)
        }

        awaitClose { listener.remove() }
    }

    override fun observePreOrderRealtime(preOrderId: String): Flow<PreOrderCommodity?> = callbackFlow {
        val listener = preOrdersCollection.document(preOrderId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val item = snapshot?.toObject(PreOrderCommodity::class.java)?.copy(
                    preOrderId = snapshot.id,
                    availableQuotaKg = (
                        (snapshot.getDouble("maxQuotaKg") ?: 0.0) - (snapshot.getDouble("reservedQuotaKg") ?: 0.0)
                    ).coerceAtLeast(0.0)
                )
                trySend(item)
            }

        awaitClose { listener.remove() }
    }

    override suspend fun createPreOrder(preOrder: PreOrderCommodity): Result<String> {
        return try {
            val docRef = if (preOrder.preOrderId.isNotBlank()) {
                preOrdersCollection.document(preOrder.preOrderId)
            } else {
                preOrdersCollection.document()
            }

            val payload = preOrder.copy(
                preOrderId = docRef.id,
                availableQuotaKg = (preOrder.maxQuotaKg - preOrder.reservedQuotaKg).coerceAtLeast(0.0),
                createdAt = if (preOrder.createdAt > 0L) preOrder.createdAt else System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updatePreOrderQuota(
        preOrderId: String,
        newMaxQuotaKg: Double,
        newHarvestDate: Long
    ): Result<Unit> {
        return try {
            val docRef = preOrdersCollection.document(preOrderId)
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(docRef)
                val currentReserved = snapshot.getDouble("reservedQuotaKg") ?: 0.0

                if (newMaxQuotaKg < currentReserved) {
                    throw IllegalStateException(
                        "Kuota maksimal baru ($newMaxQuotaKg Kg) tidak boleh lebih kecil dari kuota yang sudah terpesan ($currentReserved Kg)!"
                    )
                }

                val newAvailable = (newMaxQuotaKg - currentReserved).coerceAtLeast(0.0)
                val newStatus = if (newAvailable <= 0.0) {
                    PreOrderStatus.QUOTA_FULL.name
                } else {
                    PreOrderStatus.OPEN_FOR_BOOKING.name
                }

                transaction.update(
                    docRef,
                    mapOf(
                        "maxQuotaKg" to newMaxQuotaKg,
                        "availableQuotaKg" to newAvailable,
                        "estimatedHarvestDate" to newHarvestDate,
                        "status" to newStatus,
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
            }.await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Validasi Stok Kuota Real-time Menggunakan Cloud Firestore Transaction.
     * Mencegah Race Condition saat banyak pembeli memesan komoditas panen secara serentak.
     */
    override suspend fun reservePreOrderStock(booking: PreOrderBooking): Result<String> {
        return try {
            val bookingDocRef = bookingsCollection.document()
            val preOrderDocRef = preOrdersCollection.document(booking.preOrderId)

            val bookingId = firestore.runTransaction { transaction ->
                val snapshot = transaction.get(preOrderDocRef)
                if (!snapshot.exists()) {
                    throw NoSuchElementException("Data Pre-Order tidak ditemukan di Firestore.")
                }

                val statusStr = snapshot.getString("status") ?: PreOrderStatus.OPEN_FOR_BOOKING.name
                if (statusStr != PreOrderStatus.OPEN_FOR_BOOKING.name) {
                    throw IllegalStateException("Status Pre-Order saat ini tidak menerima pemesanan ($statusStr).")
                }

                val maxQuota = snapshot.getDouble("maxQuotaKg") ?: 0.0
                val currentReserved = snapshot.getDouble("reservedQuotaKg") ?: 0.0
                val availableQuota = maxQuota - currentReserved

                // VALIDASI REALTIME STOK / KUOTA
                if (booking.bookedQuantityKg <= 0.0) {
                    throw IllegalArgumentException("Jumlah pesanan tonase harus lebih dari 0 Kg.")
                }

                val minOrder = snapshot.getDouble("minimumOrderKg") ?: 1.0
                if (booking.bookedQuantityKg < minOrder) {
                    throw IllegalArgumentException("Pesanan di bawah batas minimal kuota ($minOrder Kg).")
                }

                if (booking.bookedQuantityKg > availableQuota) {
                    throw IllegalStateException(
                        "Gagal booking! Stok kuota panen tidak mencukupi secara real-time. Tersedia saat ini hanya $availableQuota Kg."
                    )
                }

                val updatedReserved = currentReserved + booking.bookedQuantityKg
                val updatedAvailable = (maxQuota - updatedReserved).coerceAtLeast(0.0)
                val newStatus = if (updatedAvailable <= 0.0) {
                    PreOrderStatus.QUOTA_FULL.name
                } else {
                    PreOrderStatus.OPEN_FOR_BOOKING.name
                }

                // Update stok komoditas panen secara atomik
                transaction.update(
                    preOrderDocRef,
                    mapOf(
                        "reservedQuotaKg" to updatedReserved,
                        "availableQuotaKg" to updatedAvailable,
                        "status" to newStatus,
                        "updatedAt" to System.currentTimeMillis()
                    )
                )

                // Simpan transaksi booking baru dengan rincian DP di awal
                val finalBooking = booking.copy(
                    bookingId = bookingDocRef.id,
                    createdAt = System.currentTimeMillis()
                )
                transaction.set(bookingDocRef, finalBooking)

                bookingDocRef.id
            }.await()

            Result.success(bookingId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun seedDemoPreOrdersIfEmpty(): Result<Unit> {
        return try {
            val existing = preOrdersCollection.limit(1).get().await()
            if (!existing.isEmpty) return Result.success(Unit)

            val seedList = listOf(
                PreOrderCommodity(
                    preOrderId = "preorder_nenas_siakkecil_01",
                    farmerId = "usr_poktan_siakkecil_03",
                    farmerName = "Suparman (Gapoktan Buah Lestari)",
                    poktanName = "Gapoktan Buah Lestari Bengkalis",
                    farmerPhoneNumber = "081234567890",
                    farmerKecamatan = "Siak Kecil",
                    farmerDesa = "Lubuk Muda",
                    commodityName = "Nenas Madu Siak Kecil (Panen Raya Akhir Bulan)",
                    categoryName = "Hortikultura Unggulan",
                    description = "Nenas madu manis segar lahan gambut bersertifikat Prima-3. Estimasi petik 14 hari lagi.",
                    imageUrl = "https://images.unsplash.com/photo-1550258987-190a2d41a8ba?w=600",
                    pricePerKg = 4500L,
                    minimumOrderKg = 100.0,
                    maxQuotaKg = 5000.0,
                    reservedQuotaKg = 1500.0,
                    availableQuotaKg = 3500.0,
                    estimatedHarvestDate = System.currentTimeMillis() + (86400000L * 14),
                    downPaymentPercentage = 0.30, // DP 30% di awal
                    isDownPaymentRequired = true,
                    status = PreOrderStatus.OPEN_FOR_BOOKING
                ),
                PreOrderCommodity(
                    preOrderId = "preorder_pinang_sepahat_02",
                    farmerId = "usr_poktan_bukitbatu_02",
                    farmerName = "M. Syukri (Poktan Maju Bersama)",
                    poktanName = "Poktan Maju Bersama Sepahat",
                    farmerPhoneNumber = "081398765432",
                    farmerKecamatan = "Bukit Batu",
                    farmerDesa = "Sepahat",
                    commodityName = "Pinang Betara Kering Super (Kualitas Ekspor)",
                    categoryName = "Perkebunan Rakyat",
                    description = "Pinang belah kering kadar air < 12%. Dijamin standar ekspor India & Pakistan.",
                    imageUrl = "https://images.unsplash.com/photo-1540420773420-3366772f4999?w=600",
                    pricePerKg = 14000L,
                    minimumOrderKg = 250.0,
                    maxQuotaKg = 8000.0,
                    reservedQuotaKg = 2000.0,
                    availableQuotaKg = 6000.0,
                    estimatedHarvestDate = System.currentTimeMillis() + (86400000L * 21),
                    downPaymentPercentage = 0.40, // DP 40% di awal
                    isDownPaymentRequired = true,
                    status = PreOrderStatus.OPEN_FOR_BOOKING
                )
            )

            val batch = firestore.batch()
            for (item in seedList) {
                batch.set(preOrdersCollection.document(item.preOrderId), item)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
