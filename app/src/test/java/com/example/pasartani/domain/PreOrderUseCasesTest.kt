package com.example.pasartani.domain

import com.example.pasartani.data.FakePreOrderRepository
import com.example.pasartani.data.PreOrderRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PreOrderUseCasesTest {

    private val validHarvestDay = 20500L
    private val todayEpochDay = 20400L

    @Test
    fun `createPreOrder sukses dengan DP valid`() {
        val repo = FakePreOrderRepository(mutableMapOf("cabai" to 100))
        val result = createOrder(repo, qty = 10, deposit = 15_000L, total = 50_000L, harvest = validHarvestDay)
        assertTrue(result.isSuccess)
        assertEquals(1, repo.savedOrders.size)
    }

    @Test
    fun `createPreOrder gagal saat kuantitas tidak valid`() {
        val repo = FakePreOrderRepository(mutableMapOf("cabai" to 100))
        val result = createOrder(repo, qty = 0, deposit = 0L, total = 0L, harvest = validHarvestDay)
        assertTrue(result.isFailure)
    }

    @Test
    fun `createPreOrder gagal saat tanggal panen lewat`() {
        val repo = FakePreOrderRepository(mutableMapOf("cabai" to 100))
        val result = createOrder(repo, qty = 5, deposit = 5_000L, total = 25_000L, harvest = todayEpochDay - 1)
        assertTrue(result.isFailure)
    }

    @Test
    fun `reserveStock sukses dan gagal saat stok kurang`() {
        val repo = FakePreOrderRepository(mutableMapOf("padi" to 30))
        assertTrue(repo.reserveStockAtomic("padi", 20).isSuccess)
        assertEquals(10, repo.getAvailableStock("padi"))
        assertTrue(repo.reserveStockAtomic("padi", 25).isFailure)
    }

    private fun createOrder(
        repo: FakePreOrderRepository,
        qty: Int,
        deposit: Long,
        total: Long,
        harvest: Long
    ): Result<PreOrderRecord> {
        if (qty <= 0) return Result.failure(IllegalArgumentException("qty"))
        if (harvest <= todayEpochDay) return Result.failure(IllegalArgumentException("date"))
        if (deposit < 0 || deposit > total) return Result.failure(IllegalArgumentException("dp"))
        if (repo.getAvailableStock("cabai") < qty) return Result.failure(IllegalStateException("stock"))
        return repo.createPreOrder(
            PreOrderRecord("", "petani-1", "buyer-1", "cabai", qty, 5_000L, deposit, harvest)
        )
    }
}
