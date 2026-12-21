package com.example.pasartani.data.repository

import com.example.pasartani.domain.model.Cart
import com.example.pasartani.domain.model.EnterpriseOrderStatus
import com.example.pasartani.domain.model.EnterpriseUser
import com.example.pasartani.domain.model.GeoPointLocation
import com.example.pasartani.domain.model.LogisticsCostCalculator
import com.example.pasartani.domain.model.MasterOrderDocument
import com.example.pasartani.domain.model.OrderItem
import com.example.pasartani.domain.model.PaymentMethod
import com.example.pasartani.domain.model.SplitOrderCheckoutResult
import com.example.pasartani.domain.model.VendorSubOrderDocument
import com.example.pasartani.domain.repository.MultiVendorCheckoutRepository
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseMultiVendorCheckoutRepositoryImpl(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : MultiVendorCheckoutRepository {

    private val masterOrdersCollection = firestore.collection("orders")
    private val subOrdersCollection = firestore.collection("sub_orders")
    private val productsCollection = firestore.collection("products")
    private val cartsCollection = firestore.collection("carts")
    private val farmersCollection = firestore.collection("farmers")

    override fun observeSubOrdersForFarmer(farmerId: String): Flow<List<VendorSubOrderDocument>> = callbackFlow {
        val listener = subOrdersCollection
            .whereEqualTo("farmerId", farmerId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val list = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(VendorSubOrderDocument::class.java)?.copy(subOrderId = doc.id)
                }?.sortedByDescending { it.createdAt } ?: emptyList()

                trySend(list)
            }

        awaitClose { listener.remove() }
    }

    override fun observeOrdersForBuyer(buyerId: String): Flow<List<MasterOrderDocument>> = callbackFlow {
        val listener = masterOrdersCollection
            .whereEqualTo("buyerId", buyerId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val list = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(MasterOrderDocument::class.java)?.copy(masterOrderId = doc.id)
                }?.sortedByDescending { it.createdAt } ?: emptyList()

                trySend(list)
            }

        awaitClose { listener.remove() }
    }

    /**
     * Logika Split Order Multi-Vendor dalam 1 Transaksi Batch Cloud Firestore
     * Menjamin atomicity: jika 1 operasi gagal, seluruh split order dibatalkan (ACID compliant).
     */
    override suspend fun executeSplitOrderCheckout(
        buyer: EnterpriseUser,
        cart: Cart,
        deliveryLocation: GeoPointLocation,
        paymentMethod: PaymentMethod
    ): Result<SplitOrderCheckoutResult> {
        return try {
            if (cart.vendorGroups.isEmpty()) {
                return Result.failure(IllegalStateException("Keranjang belanja kosong."))
            }

            val batch = firestore.batch()
            val masterOrderRef = masterOrdersCollection.document()
            val invoiceNumber = "INV-BKS-" + System.currentTimeMillis().toString().takeLast(6) + "-" + (100..999).random()

            val createdSubOrders = mutableListOf<VendorSubOrderDocument>()
            val subOrderIds = mutableListOf<String>()

            var totalCalculatedLogistics = 0L
            var totalCalculatedProducts = 0L

            // 1. ITERASI SETIAP GRUP PETANI (Contoh: 3 Petani Berbeda)
            for (group in cart.vendorGroups) {
                val subOrderRef = subOrdersCollection.document()
                subOrderIds.add(subOrderRef.id)

                // Koordinat Petani (fallback ke sentra tani terdekat jika belum terisi)
                val farmerLocation = GeoPointLocation(
                    latitude = 1.4883,
                    longitude = 102.1466,
                    kecamatan = group.farmerKecamatan.ifBlank { "Bengkalis" }
                )

                val groupWeightKg = group.totalWeightKg.coerceAtLeast(1.0)
                val distanceKm = LogisticsCostCalculator.calculateDistanceKm(farmerLocation, deliveryLocation)
                val calculatedShipping = LogisticsCostCalculator.calculateShippingCost(
                    fromLocation = farmerLocation,
                    toLocation = deliveryLocation,
                    weightKg = groupWeightKg
                )

                val subtotalItems = group.items.sumOf { (it.pricePerKg * it.quantityKg).toLong() }
                totalCalculatedProducts += subtotalItems
                totalCalculatedLogistics += calculatedShipping

                val orderItems = group.items.map { cartItem ->
                    OrderItem(
                        productId = cartItem.productId,
                        productName = cartItem.productName,
                        imageUrl = cartItem.imageUrl,
                        variantName = cartItem.variantName,
                        pricePerKg = cartItem.pricePerKg,
                        quantityKg = cartItem.quantityKg,
                        subtotal = (cartItem.pricePerKg * cartItem.quantityKg).toLong()
                    )
                }

                // Buat Dokumen Sub-Order Terpisah untuk Petani Ini
                val subOrderDoc = VendorSubOrderDocument(
                    subOrderId = subOrderRef.id,
                    masterOrderId = masterOrderRef.id,
                    masterInvoiceNumber = invoiceNumber,
                    buyerId = buyer.uid,
                    buyerName = buyer.displayName.ifBlank { "Pembeli Terdaftar" },
                    buyerPhoneNumber = buyer.phoneNumber.ifBlank { "081270001122" },
                    farmerId = group.farmerId,
                    farmerName = group.farmerName,
                    farmerKecamatan = group.farmerKecamatan,
                    farmerLocation = farmerLocation,
                    deliveryLocation = deliveryLocation,
                    items = orderItems,
                    totalWeightKg = groupWeightKg,
                    distanceKm = distanceKm,
                    requiresRoRoFerry = LogisticsCostCalculator.isCrossingRoRoFerry(farmerLocation.kecamatan, deliveryLocation.kecamatan),
                    subtotalProducts = subtotalItems,
                    logisticsCost = calculatedShipping,
                    subTotalPayable = subtotalItems + calculatedShipping,
                    status = EnterpriseOrderStatus.WAITING_PAYMENT,
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )

                // Daftarkan sub-order ke dalam Batch Write
                batch.set(subOrderRef, subOrderDoc)
                createdSubOrders.add(subOrderDoc)

                // Potong Stok Produk Masing-Masing Petani Secara Atomik
                for (item in group.items) {
                    if (item.productId.isNotBlank()) {
                        val productRef = productsCollection.document(item.productId)
                        batch.update(productRef, "stockKgAvailable", FieldValue.increment(-item.quantityKg))
                    }
                }
            }

            // 2. BUAT DOKUMEN MASTER ORDER (Induk Seluruh Sub-Order)
            val masterOrderDoc = MasterOrderDocument(
                masterOrderId = masterOrderRef.id,
                orderInvoiceNumber = invoiceNumber,
                buyerId = buyer.uid,
                buyerName = buyer.displayName.ifBlank { "Pembeli Terdaftar" },
                buyerPhoneNumber = buyer.phoneNumber.ifBlank { "081270001122" },
                deliveryLocation = deliveryLocation,
                subOrderIds = subOrderIds,
                totalVendorsCount = cart.vendorGroups.size,
                totalProductAmount = totalCalculatedProducts,
                totalLogisticsCost = totalCalculatedLogistics,
                platformServiceFee = 2000L,
                grandTotalPayable = totalCalculatedProducts + totalCalculatedLogistics + 2000L,
                paymentMethod = paymentMethod,
                overallStatus = EnterpriseOrderStatus.WAITING_PAYMENT,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            batch.set(masterOrderRef, masterOrderDoc)

            // 3. KOSONGKAN KERANJANG PEMBELI DI FIRESTORE
            if (buyer.uid.isNotBlank()) {
                val cartRef = cartsCollection.document(buyer.uid)
                batch.delete(cartRef)
            }

            // 4. COMMIT BATCH WRITE SECARA ATOMIK
            batch.commit().await()

            Result.success(
                SplitOrderCheckoutResult(
                    masterOrder = masterOrderDoc,
                    subOrders = createdSubOrders
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
