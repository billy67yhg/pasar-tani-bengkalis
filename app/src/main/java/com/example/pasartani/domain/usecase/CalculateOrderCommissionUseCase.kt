package com.example.pasartani.domain.usecase

import com.example.pasartani.domain.model.OrderFinancialBreakdown
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * UseCase untuk menghitung rincian finansial transaksi borongan komoditas Bengkalis.
 * Mencegah floating-point inaccuracy pada transaksi bernilai puluhan/ratusan juta rupiah.
 *
 * Rumus Resmi:
 * Total Bruto = Tonase * Harga per Ton
 * Komisi Admin = Total Bruto * (Rate 3% - 5%)
 * Pendapatan Bersih Petani = Total Bruto - Komisi Admin
 */
class CalculateOrderCommissionUseCase {

    companion object {
        const val DEFAULT_COMMISSION_RATE = 0.05 // Standar 5% komisi platform/daerah
        const val REDUCED_COMMISSION_RATE = 0.03 // Diskon 3% untuk Poktan tersertifikasi GAP/Prima-3
    }

    operator fun invoke(
        tonnage: Double,
        pricePerTon: Long,
        commissionRate: Double = DEFAULT_COMMISSION_RATE,
        logisticsCost: Long = 0L
    ): OrderFinancialBreakdown {
        // Validasi input
        if (tonnage <= 0.0 || pricePerTon <= 0L) {
            return OrderFinancialBreakdown(
                orderedTonnage = tonnage.coerceAtLeast(0.0),
                pricePerTon = pricePerTon.coerceAtLeast(0L),
                adminCommissionRate = commissionRate
            )
        }

        // Pastikan komisi berada di rentang yang diizinkan (3% sampai 5%)
        val safeRate = commissionRate.coerceIn(0.03, 0.05)

        val tonnageBigDecimal = BigDecimal.valueOf(tonnage)
        val priceBigDecimal = BigDecimal.valueOf(pricePerTon)

        // 1. Total Bruto = Tonase * Harga per Ton
        val grossBigDecimal = tonnageBigDecimal.multiply(priceBigDecimal)
            .setScale(0, RoundingMode.HALF_UP)

        // 2. Komisi Admin = Total Bruto * Commission Rate
        val rateBigDecimal = BigDecimal.valueOf(safeRate)
        val commissionBigDecimal = grossBigDecimal.multiply(rateBigDecimal)
            .setScale(0, RoundingMode.HALF_UP)

        // 3. Pendapatan Bersih Petani = Total Bruto - Komisi Admin
        val netFarmerBigDecimal = grossBigDecimal.subtract(commissionBigDecimal)

        // 4. Total Yang Ditransfer Pembeli (Distributor) ke Rekening Escrow = Total Bruto + Biaya Logistik (jika ada)
        val totalBuyerBigDecimal = grossBigDecimal.add(BigDecimal.valueOf(logisticsCost))

        return OrderFinancialBreakdown(
            orderedTonnage = tonnage,
            pricePerTon = pricePerTon,
            grossTotalAmount = grossBigDecimal.toLong(),
            adminCommissionRate = safeRate,
            adminCommissionAmount = commissionBigDecimal.toLong(),
            farmerNetAmount = netFarmerBigDecimal.toLong(),
            logisticsCost = logisticsCost,
            totalBuyerPayable = totalBuyerBigDecimal.toLong()
        )
    }
}
