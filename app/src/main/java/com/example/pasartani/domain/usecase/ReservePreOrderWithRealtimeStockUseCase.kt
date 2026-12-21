package com.example.pasartani.domain.usecase

import com.example.pasartani.domain.model.PreOrderBooking
import com.example.pasartani.domain.model.PreOrderCommodity
import com.example.pasartani.domain.model.PreOrderEscrowStatus
import com.example.pasartani.domain.repository.PreOrderRepository

/**
 * UseCase untuk Memvalidasi Stok Realtime Firestore & Memesan Kuota Pre-Order dengan Skema DP di Awal
 */
class ReservePreOrderWithRealtimeStockUseCase(
    private val preOrderRepository: PreOrderRepository
) {
    suspend operator fun invoke(
        commodity: PreOrderCommodity,
        buyerId: String,
        buyerName: String,
        buyerPhone: String,
        requestedKg: Double
    ): Result<String> {
        if (requestedKg <= 0.0) {
            return Result.failure(IllegalArgumentException("Kuantitas pesanan harus lebih dari 0 Kg."))
        }

        if (requestedKg < commodity.minimumOrderKg) {
            return Result.failure(
                IllegalArgumentException("Kuantitas minimal pemesanan adalah ${commodity.minimumOrderKg} Kg.")
            )
        }

        // Kalkulasi Finansial Kontrak & DP di Awal
        val totalContractAmount = (requestedKg * commodity.pricePerKg).toLong()
        val downPaymentPercentage = commodity.downPaymentPercentage.coerceIn(0.10, 1.0)
        val downPaymentAmount = (totalContractAmount * downPaymentPercentage).toLong()
        val remainingBalanceAmount = totalContractAmount - downPaymentAmount

        val booking = PreOrderBooking(
            preOrderId = commodity.preOrderId,
            buyerId = buyerId,
            buyerName = buyerName,
            buyerPhoneNumber = buyerPhone,
            bookedQuantityKg = requestedKg,
            pricePerKg = commodity.pricePerKg,
            totalContractAmount = totalContractAmount,
            downPaymentPercentage = downPaymentPercentage,
            downPaymentAmount = downPaymentAmount,
            remainingBalanceAmount = remainingBalanceAmount,
            escrowStatus = PreOrderEscrowStatus.WAITING_DOWN_PAYMENT
        )

        // Eksekusi atomik dengan validasi kuota Firestore
        return preOrderRepository.reservePreOrderStock(booking)
    }
}
