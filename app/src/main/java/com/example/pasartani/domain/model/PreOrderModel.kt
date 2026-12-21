package com.example.pasartani.domain.model

/**
 * Status Alur Pre-Order Hasil Panen
 */
enum class PreOrderStatus {
    OPEN_FOR_BOOKING,    // Kuota tersedia untuk dipesan
    QUOTA_FULL,          // Kuota terpesan 100%
    HARVESTING,          // Sedang dalam proses pemetikan / panen raya
    COMPLETED,           // Panen selesai & siap dikirim / diserahterimakan
    CANCELLED            // Dibatalkan (misal gagal panen / force majeure)
}

/**
 * Status Pembayaran Escrow untuk Pre-Order
 */
enum class PreOrderEscrowStatus {
    WAITING_DOWN_PAYMENT,   // Menunggu transfer DP di awal
    DOWN_PAYMENT_HELD,      // DP tersimpan aman di Rekening Escrow resmi (modal kerja terkunci)
    FINAL_PAYMENT_PENDING,  // Menunggu pelunasan pasca timbang panen
    FULLY_SETTLED,          // Pelunasan selesai & dana dirilis ke petani
    REFUNDED                // Dana DP dikembalikan jika terjadi force majeure
}

/**
 * Data Model Komoditas Pre-Order Panen (Koleksi Firestore: `pre_orders`)
 * Memungkinkan Petani menjual hasil bumi sebelum panen dengan jaminan DP di awal.
 */
data class PreOrderCommodity(
    val preOrderId: String = "",
    val farmerId: String = "",
    val farmerName: String = "",
    val poktanName: String = "",
    val farmerPhoneNumber: String = "",
    val farmerKecamatan: String = "Bantan",
    val farmerDesa: String = "Resam Lapis",
    val commodityName: String = "",
    val categoryName: String = "Hortikultura",
    val description: String = "",
    val imageUrl: String = "",
    val pricePerKg: Long = 0L,
    val minimumOrderKg: Double = 10.0,
    val maxQuotaKg: Double = 1000.0,          // Batas maksimal kapasitas panen yang dibuka
    val reservedQuotaKg: Double = 0.0,        // Kuota yang sudah terbooking
    val availableQuotaKg: Double = (maxQuotaKg - reservedQuotaKg).coerceAtLeast(0.0), // Sisa realtime
    val estimatedHarvestDate: Long = System.currentTimeMillis() + (86400000L * 14), // Estimasi tanggal panen raya
    val downPaymentPercentage: Double = 0.30, // Default DP 30% di awal (modal operasional petani)
    val isDownPaymentRequired: Boolean = true,
    val termsAndConditions: String = "Garansi kualitas Grade A. Jika tonase panen berkurang akibat cuaca, DP dikembalikan prorata melalui Escrow.",
    val status: PreOrderStatus = PreOrderStatus.OPEN_FOR_BOOKING,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Catatan Pemesanan / Booking Pre-Order oleh Pembeli (Koleksi Firestore: `pre_order_bookings`)
 */
data class PreOrderBooking(
    val bookingId: String = "",
    val preOrderId: String = "",
    val buyerId: String = "",
    val buyerName: String = "",
    val buyerPhoneNumber: String = "",
    val bookedQuantityKg: Double = 0.0,
    val pricePerKg: Long = 0L,
    val totalContractAmount: Long = (bookedQuantityKg * pricePerKg).toLong(),
    val downPaymentPercentage: Double = 0.30,
    val downPaymentAmount: Long = (totalContractAmount * downPaymentPercentage).toLong(),
    val remainingBalanceAmount: Long = totalContractAmount - downPaymentAmount,
    val escrowStatus: PreOrderEscrowStatus = PreOrderEscrowStatus.WAITING_DOWN_PAYMENT,
    val paymentProofUrl: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
