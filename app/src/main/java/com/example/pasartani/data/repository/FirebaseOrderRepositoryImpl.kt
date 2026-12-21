package com.example.pasartani.data.repository

import com.example.pasartani.domain.model.OrderStatus
import com.example.pasartani.domain.model.PurchaseOrder
import com.example.pasartani.domain.model.UserRole
import com.example.pasartani.domain.repository.OrderRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseOrderRepositoryImpl(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) : OrderRepository {

    private val ordersCollection = firestore.collection("purchase_orders")

    override suspend fun createPurchaseOrder(order: PurchaseOrder): Result<String> {
        return try {
            val docRef = if (order.orderId.isNotBlank()) {
                ordersCollection.document(order.orderId)
            } else {
                ordersCollection.document()
            }

            val finalOrder = order.copy(
                orderId = docRef.id,
                createdAt = if (order.createdAt > 0L) order.createdAt else System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            docRef.set(finalOrder).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPurchaseOrderById(orderId: String): Result<PurchaseOrder> {
        return try {
            val doc = ordersCollection.document(orderId).get().await()
            val order = doc.toObject(PurchaseOrder::class.java)?.copy(orderId = doc.id)
            if (order != null) {
                Result.success(order)
            } else {
                Result.failure(NoSuchElementException("Purchase Order dengan ID $orderId tidak ditemukan"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observePurchaseOrder(orderId: String): Flow<PurchaseOrder?> = callbackFlow {
        val listenerRegistration = ordersCollection.document(orderId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val order = snapshot?.toObject(PurchaseOrder::class.java)?.copy(orderId = snapshot.id)
                trySend(order)
            }

        awaitClose {
            listenerRegistration.remove()
        }
    }

    override fun observeOrdersForUser(userId: String, role: UserRole): Flow<List<PurchaseOrder>> = callbackFlow {
        val query: Query = when (role) {
            UserRole.PETANI -> {
                if (userId.isNotBlank()) ordersCollection.whereEqualTo("farmerId", userId)
                else ordersCollection
            }
            UserRole.DISTRIBUTOR -> {
                if (userId.isNotBlank()) ordersCollection.whereEqualTo("buyerId", userId)
                else ordersCollection
            }
            UserRole.ADMIN -> {
                ordersCollection
            }
        }

        val listenerRegistration = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }
            val orders = snapshot?.documents?.mapNotNull { doc ->
                doc.toObject(PurchaseOrder::class.java)?.copy(orderId = doc.id)
            }?.sortedByDescending { it.createdAt } ?: emptyList()

            trySend(orders)
        }

        awaitClose {
            listenerRegistration.remove()
        }
    }

    override suspend fun updateOrderStatus(orderId: String, newStatus: String): Result<Unit> {
        return try {
            val validStatus = try {
                OrderStatus.valueOf(newStatus)
            } catch (_: Exception) {
                OrderStatus.PO_SUBMITTED
            }

            ordersCollection.document(orderId).update(
                mapOf(
                    "orderStatus" to validStatus.name,
                    "updatedAt" to System.currentTimeMillis()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun uploadEscrowPaymentProof(orderId: String, proofUrl: String): Result<Unit> {
        return try {
            ordersCollection.document(orderId).update(
                mapOf(
                    "escrow.paymentProofUrl" to proofUrl,
                    "escrow.paymentTransferredAt" to System.currentTimeMillis(),
                    "orderStatus" to OrderStatus.ESCROW_PAYMENT_PENDING.name,
                    "updatedAt" to System.currentTimeMillis()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun releaseEscrowPayout(orderId: String, adminNotes: String): Result<Unit> {
        return try {
            ordersCollection.document(orderId).update(
                mapOf(
                    "escrow.payoutReleasedAt" to System.currentTimeMillis(),
                    "orderStatus" to OrderStatus.PAYMENT_RELEASED_TO_FARMER.name,
                    "notes" to adminNotes,
                    "updatedAt" to System.currentTimeMillis()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun uploadProofImage(
        orderId: String,
        imageBytes: ByteArray,
        fileName: String
    ): Result<String> {
        return try {
            val storageRef = storage.reference.child("escrow_proofs/$orderId/$fileName")
            storageRef.putBytes(imageBytes).await()
            val downloadUrl = storageRef.downloadUrl.await().toString()
            Result.success(downloadUrl)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
