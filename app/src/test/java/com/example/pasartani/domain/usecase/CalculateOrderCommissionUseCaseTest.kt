package com.example.pasartani.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CalculateOrderCommissionUseCaseTest {

    private lateinit var useCase: CalculateOrderCommissionUseCase

    @Before
    fun setUp() {
        useCase = CalculateOrderCommissionUseCase()
    }

    @Test
    fun testStandardCalculation_5PercentCommission() {
        // 10 Ton * Rp 3.500.000 = Rp 35.000.000
        val breakdown = useCase(
            tonnage = 10.0,
            pricePerTon = 3500000L,
            commissionRate = 0.05,
            logisticsCost = 500000L
        )

        assertEquals(35000000L, breakdown.grossTotalAmount)
        assertEquals(1750000L, breakdown.adminCommissionAmount) // 5% of 35jt = 1.75jt
        assertEquals(33250000L, breakdown.farmerNetAmount)      // 35jt - 1.75jt = 33.25jt
        assertEquals(35500000L, breakdown.totalBuyerPayable)   // 35jt + 500rb ongkir = 35.5jt
    }

    @Test
    fun testReducedCalculation_3PercentCommission() {
        // 20 Ton * Rp 2.000.000 = Rp 40.000.000
        val breakdown = useCase(
            tonnage = 20.0,
            pricePerTon = 2000000L,
            commissionRate = 0.03,
            logisticsCost = 0L
        )

        assertEquals(40000000L, breakdown.grossTotalAmount)
        assertEquals(1200000L, breakdown.adminCommissionAmount) // 3% of 40jt = 1.2jt
        assertEquals(38800000L, breakdown.farmerNetAmount)      // 40jt - 1.2jt = 38.8jt
        assertEquals(40000000L, breakdown.totalBuyerPayable)
    }

    @Test
    fun testRateClamping_OutliersClampedBetween3And5Percent() {
        // Commission rate < 3% clamped to 3%
        val underflow = useCase(tonnage = 10.0, pricePerTon = 1000000L, commissionRate = 0.01)
        assertEquals(0.03, underflow.adminCommissionRate, 0.0001)

        // Commission rate > 5% clamped to 5%
        val overflow = useCase(tonnage = 10.0, pricePerTon = 1000000L, commissionRate = 0.10)
        assertEquals(0.05, overflow.adminCommissionRate, 0.0001)
    }

    @Test
    fun testZeroAndNegativeInputsHandledGracefully() {
        val zeroTonnage = useCase(tonnage = 0.0, pricePerTon = 1000000L)
        assertEquals(0L, zeroTonnage.grossTotalAmount)
        assertEquals(0L, zeroTonnage.farmerNetAmount)

        val negativePrice = useCase(tonnage = 5.0, pricePerTon = -5000L)
        assertEquals(0L, negativePrice.grossTotalAmount)
    }

    @Test
    fun testLargeTransaction_NoPrecisionLoss() {
        // 500 Ton * Rp 4.500.000 = Rp 2.250.000.000 (2.25 Miliar)
        val breakdown = useCase(
            tonnage = 500.0,
            pricePerTon = 4500000L,
            commissionRate = 0.035
        )

        assertEquals(2250000000L, breakdown.grossTotalAmount)
        assertEquals(78750000L, breakdown.adminCommissionAmount) // 3.5% of 2.25M
        assertEquals(2171250000L, breakdown.farmerNetAmount)
        assertTrue(breakdown.farmerNetAmount + breakdown.adminCommissionAmount == breakdown.grossTotalAmount)
    }
}
