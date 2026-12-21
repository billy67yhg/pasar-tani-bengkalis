package com.example.pasartani.domain.repository

import com.example.pasartani.domain.model.PreOrderBooking
import com.example.pasartani.domain.model.PreOrderCommodity
import kotlinx.coroutines.flow.Flow

/**
 * Interface Repository Manajemen Pre-Order & Estimasi Panen
 * Clean Architecture Domain Layer
 */
interface PreOrderRepository {
    /**
     * Memantau daftar pre-order milik petani secara real-time dari Firestore
     */
    fun observeFarmerPreOrders(farmerId: String): Flow<List<PreOrderCommodity>>

    /**
     * Memantau satu komoditas pre-order secara real-time (termasuk sisa kuota kg terkini)
     */
    fun observePreOrderRealtime(preOrderId: String): Flow<PreOrderCommodity?>

    /**
     * Memublikasikan tawaran pre-order panen baru oleh Petani
     */
    suspend fun createPreOrder(preOrder: PreOrderCommodity): Result<String>

    /**
     * Memperbarui kuota maksimal atau estimasi tanggal panen oleh Petani
     */
    suspend fun updatePreOrderQuota(preOrderId: String, newMaxQuotaKg: Double, newHarvestDate: Long): Result<Unit>

    /**
     * Memvalidasi stok realtime dan memesan kuota dengan Firestore Transaction (Atomic concurrency protection)
     */
    suspend fun reservePreOrderStock(booking: PreOrderBooking): Result<String>

    /**
     * Seeding data demo jika koleksi kosong
     */
    suspend fun seedDemoPreOrdersIfEmpty(): Result<Unit>
}
