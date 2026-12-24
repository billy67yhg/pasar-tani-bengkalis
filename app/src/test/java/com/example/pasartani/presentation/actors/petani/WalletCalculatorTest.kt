package com.example.pasartani.presentation.actors.petani

import com.example.pasartani.data.repository.B2BOrderFirestore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class WalletCalculatorTest {
    @Test
    fun hanyaPesananReleasedYangDihitung() {
        val orders = listOf(
            B2BOrderFirestore(orderStatus = "RELEASED", netFarmerAmount = 100L),
            B2BOrderFirestore(orderStatus = "PENDING", netFarmerAmount = 200L),
            B2BOrderFirestore(orderStatus = "REJECTED", netFarmerAmount = 300L)
        )
        assertEquals(100L, calculateWithdrawableBalance(orders))
    }

    @Test
    fun saldoKosongTidakBisaDitarik() {
        assertEquals(0L, calculateWithdrawableBalance(emptyList()))
        assertFalse(canWithdraw(0L))
    }
}
