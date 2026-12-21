package com.example.pasartani.domain.model

enum class EnterpriseOrderStatus {
    WAITING_PAYMENT,            // Menunggu pembayaran ke Escrow / Payment Gateway
    PAYMENT_ESCROW_VERIFIED,    // Pembayaran aman tersimpan di Rekening Bersama (BRK Syariah / Midtrans)
    ORDER_ACCEPTED_BY_FARMER,   // Petani menyetujui jadwal panen / stok
    HARVESTING_PACKING,         // Proses petik panen & sortir grade kebun
    READY_FOR_PICKUP,           // Siap dijemput kurir lokal / ekspedisi Ro-Ro
    IN_DELIVERY_RORO,           // Dalam perjalanan logistik
    DELIVERED,                  // Diterima oleh pembeli
    COMPLETED,                  // Dana dirilis ke dompet petani
    CANCELLED
}

enum class PaymentMethod {
    ESCROW_BANK_RIAU_KEPRI,
    MIDTRANS_VIRTUAL_ACCOUNT,
    QRIS_DINAS_BENGKALIS,
    CASH_ON_DELIVERY
}

data class OrderItem(
    val productId: String = "",
    val productName: String = "",
    val imageUrl: String = "",
    val variantName: String = "",
    val pricePerKg: Long = 0L,
    val quantityKg: Double = 0.0,
    val subtotal: Long = 0L
)

data class VendorSubOrder(
    val subOrderId: String = "",
    val farmerId: String = "",
    val farmerName: String = "",
    val items: List<OrderItem> = emptyList(),
    val subtotalProducts: Long = 0L,
    val logisticsCost: Long = 0L,
    val driverId: String = "",
    val driverName: String = "",
    val status: EnterpriseOrderStatus = EnterpriseOrderStatus.WAITING_PAYMENT,
    val trackingAirwayBill: String = "",
    val estimatedHarvestDate: Long? = null
)

data class EnterpriseOrder(
    val orderId: String = "",
    val orderInvoiceNumber: String = "",
    val buyerId: String = "",
    val buyerName: String = "",
    val buyerPhoneNumber: String = "",
    val deliveryAddress: GeoPointLocation = GeoPointLocation(),
    val vendorSubOrders: List<VendorSubOrder> = emptyList(),
    val paymentMethod: PaymentMethod = PaymentMethod.ESCROW_BANK_RIAU_KEPRI,
    val paymentGatewayToken: String = "",
    val totalProductAmount: Long = 0L,
    val totalLogisticsCost: Long = 0L,
    val platformServiceFee: Long = 2000L,
    val grandTotalPayable: Long = 0L,
    val overallStatus: EnterpriseOrderStatus = EnterpriseOrderStatus.WAITING_PAYMENT,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
