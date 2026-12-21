package com.example.pasartani.domain.repository

import com.example.pasartani.domain.model.PurchaseOrder
import com.example.pasartani.domain.model.UserRole
import kotlinx.coroutines.flow.Flow

/**
 * Interface Repository untuk modul Kontrak & Purchase Order B2B
 * Menghubungkan ke Cloud Firestore (`purchase_orders`) & Cloud Storage (`escrow_proofs`)
 */
interface OrderRepository {
    suspend fun createPurchaseOrder(order: PurchaseOrder): Result<String>
    suspend fun getPurchaseOrderById(orderId: String): Result<PurchaseOrder>
    fun observePurchaseOrder(orderId: String): Flow<PurchaseOrder?>
    fun observeOrdersForUser(userId: String, role: UserRole): Flow<List<PurchaseOrder>>
    suspend fun updateOrderStatus(orderId: String, newStatus: String): Result<Unit>
    suspend fun uploadEscrowPaymentProof(orderId: String, proofUrl: String): Result<Unit>
    suspend fun releaseEscrowPayout(orderId: String, adminNotes: String): Result<Unit>
    suspend fun uploadProofImage(orderId: String, imageBytes: ByteArray, fileName: String): Result<String>
}
