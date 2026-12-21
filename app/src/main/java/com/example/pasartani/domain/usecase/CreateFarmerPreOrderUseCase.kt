package com.example.pasartani.domain.usecase

import com.example.pasartani.domain.model.PreOrderCommodity
import com.example.pasartani.domain.model.PreOrderStatus
import com.example.pasartani.domain.repository.PreOrderRepository

/**
 * UseCase untuk Validasi & Pembuatan Tawaran Pre-Order Panen oleh Petani
 */
class CreateFarmerPreOrderUseCase(
    private val preOrderRepository: PreOrderRepository
) {
    suspend operator fun invoke(preOrder: PreOrderCommodity): Result<String> {
        // 1. Validasi Nama Komoditas
        if (preOrder.commodityName.trim().length < 3) {
            return Result.failure(IllegalArgumentException("Nama komoditas panen minimal 3 karakter."))
        }

        // 2. Validasi Kuota Maksimal
        if (preOrder.maxQuotaKg <= 0.0) {
            return Result.failure(IllegalArgumentException("Kuota maksimal panen harus lebih dari 0 Kg."))
        }

        if (preOrder.minimumOrderKg > preOrder.maxQuotaKg) {
            return Result.failure(IllegalArgumentException("Minimal pesanan tidak boleh melebihi kuota maksimal."))
        }

        // 3. Validasi Harga
        if (preOrder.pricePerKg <= 0L) {
            return Result.failure(IllegalArgumentException("Harga per Kg harus lebih dari Rp 0."))
        }

        // 4. Validasi Estimasi Tanggal Panen (Harus di masa depan)
        val now = System.currentTimeMillis()
        if (preOrder.estimatedHarvestDate <= now) {
            return Result.failure(IllegalArgumentException("Estimasi tanggal panen harus di waktu mendatang."))
        }

        // 5. Validasi Persentase Pembayaran di Awal (DP)
        if (preOrder.isDownPaymentRequired && (preOrder.downPaymentPercentage < 0.10 || preOrder.downPaymentPercentage > 1.0)) {
            return Result.failure(IllegalArgumentException("Persentase DP pembayaran di awal harus antara 10% s.d. 100%."))
        }

        val sanitized = preOrder.copy(
            status = PreOrderStatus.OPEN_FOR_BOOKING,
            availableQuotaKg = (preOrder.maxQuotaKg - preOrder.reservedQuotaKg).coerceAtLeast(0.0)
        )

        return preOrderRepository.createPreOrder(sanitized)
    }
}
