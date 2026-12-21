package com.example.pasartani.domain.model

/**
 * Breakdown Kalkulasi Finansial Transaksi Borongan
 * Rumus:
 * Total Bruto = Tonase * Harga per Ton
 * Komisi Admin = Total Bruto * Commission Rate (3% - 5%)
 * Pendapatan Bersih Petani = Total Bruto - Komisi Admin
 */
data class OrderFinancialBreakdown(
    val orderedTonnage: Double = 0.0,
    val pricePerTon: Long = 0L,
    val grossTotalAmount: Long = 0L,
    val adminCommissionRate: Double = 0.05,     // 0.03 (3%) atau 0.05 (5%)
    val adminCommissionAmount: Long = 0L,
    val farmerNetAmount: Long = 0L,
    val logisticsCost: Long = 0L,
    val totalBuyerPayable: Long = 0L
)

/**
 * Logistik & Pengiriman Hasil Tani
 */
data class OrderLogistics(
    val logisticsMode: LogisticsMode = LogisticsMode.FOB_FARM_GATE,
    val originAddress: String = "",             // Desa & Kecamatan di Bengkalis
    val destinationAddress: String = "",        // Alamat Gudang Distributor
    val vehiclePlateNumber: String = "",        // Plat Truk Ekspedisi
    val driverName: String = "",
    val driverPhone: String = "",
    val shippingNoteUrl: String = "",           // Surat Jalan / Surat Keterangan Asal Komoditas
    val transitFerryRoute: String = "Ro-Ro Air Putih - Sungai Selari" // Penyeberangan Bengkalis
)

/**
 * Informasi Rekening Bersama (Escrow) Resmi
 */
data class EscrowDetails(
    val escrowBankName: String = "Bank Riau Kepri Syariah (Escrow Resmi Pasar Tani)",
    val escrowAccountNumber: String = "101-02-00999-0",
    val escrowAccountHolder: String = "BAPENDA / Pemkab Pasar Tani Bengkalis",
    val paymentProofUrl: String = "",
    val paymentTransferredAt: Long? = null,
    val verifiedByAdminId: String = "",
    val verifiedAt: Long? = null,
    val payoutToFarmerProofUrl: String = "",
    val payoutReleasedAt: Long? = null
)

/**
 * Entitas Purchase Order / Kontrak Borongan (Firestore Collection: `purchase_orders`)
 */
data class PurchaseOrder(
    val orderId: String = "",
    val poNumber: String = "",                  // Contoh: "PO-BKS-2026-0901"
    val listingId: String = "",
    val commodityName: String = "",
    val buyerId: String = "",                   // UID Distributor
    val buyerCompanyName: String = "",
    val buyerContact: String = "",
    val farmerId: String = "",                  // UID Poktan
    val farmerPoktanName: String = "",
    val farmerContact: String = "",
    val financialBreakdown: OrderFinancialBreakdown = OrderFinancialBreakdown(),
    val logistics: OrderLogistics = OrderLogistics(),
    val escrow: EscrowDetails = EscrowDetails(),
    val orderStatus: OrderStatus = OrderStatus.DRAFT,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
