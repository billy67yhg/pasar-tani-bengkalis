package com.example.pasartani.data

import java.util.UUID

data class PreOrderRecord(
    val id: String,
    val farmerId: String,
    val buyerId: String,
    val commodityId: String,
    val quantity: Int,
    val unitPrice: Long,
    val depositAmount: Long,
    val harvestDateEpochDay: Long,
    val status: String = "PENDING"
)

class FakePreOrderRepository(
    private val stockByCommodity: MutableMap<String, Int> = mutableMapOf(),
    var shouldFailOnSave: Boolean = false
) {
    val savedOrders = mutableListOf<PreOrderRecord>()

    fun getAvailableStock(commodityId: String): Int = stockByCommodity[commodityId] ?: 0

    fun createPreOrder(record: PreOrderRecord): Result<PreOrderRecord> {
        if (shouldFailOnSave) {
            return Result.failure(IllegalStateException("Gagal menyimpan pre-order"))
        }
        val stored = record.copy(id = record.id.ifBlank { UUID.randomUUID().toString() })
        savedOrders.add(stored)
        return Result.success(stored)
    }

    fun reserveStockAtomic(commodityId: String, quantity: Int): Result<Int> {
        val current = stockByCommodity[commodityId] ?: 0
        if (quantity <= 0) return Result.failure(IllegalArgumentException("Kuantitas <= 0"))
        if (current < quantity) return Result.failure(IllegalStateException("Stok kurang"))
        val remaining = current - quantity
        stockByCommodity[commodityId] = remaining
        return Result.success(remaining)
    }
}
