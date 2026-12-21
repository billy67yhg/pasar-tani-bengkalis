package com.example.pasartani.domain.model

data class CartItem(
    val cartItemId: String = "",
    val productId: String = "",
    val productName: String = "",
    val imageUrl: String = "",
    val farmerId: String = "",
    val farmerName: String = "",
    val variantId: String = "",
    val variantName: String = "",
    val pricePerKg: Long = 0L,
    val quantityKg: Double = 1.0,
    val stockType: HarvestStockType = HarvestStockType.READY_STOCK,
    val subtotal: Long = (pricePerKg * quantityKg).toLong()
)

data class VendorCartGroup(
    val farmerId: String = "",
    val farmerName: String = "",
    val farmerKecamatan: String = "",
    val items: List<CartItem> = emptyList(),
    val totalWeightKg: Double = items.sumOf { it.quantityKg },
    val subtotalProducts: Long = items.sumOf { (it.pricePerKg * it.quantityKg).toLong() },
    val estimatedLogisticsCost: Long = 0L
)

data class Cart(
    val buyerId: String = "",
    val vendorGroups: List<VendorCartGroup> = emptyList(),
    val platformServiceFee: Long = 2000L,
    val grandTotalProducts: Long = vendorGroups.sumOf { it.subtotalProducts },
    val grandTotalLogistics: Long = vendorGroups.sumOf { it.estimatedLogisticsCost },
    val totalPayable: Long = grandTotalProducts + grandTotalLogistics + platformServiceFee
)
