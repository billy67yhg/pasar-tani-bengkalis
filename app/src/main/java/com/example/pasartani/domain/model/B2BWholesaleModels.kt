package com.example.pasartani.domain.model

/**
 * Wilayah Kecamatan di Kabupaten Bengkalis
 */
enum class BengkalisKecamatan(val displayName: String, val isIslandArea: Boolean) {
    BENGKALIS("Bengkalis (Pulau)", true),
    BANTAN("Bantan (Pulau)", true),
    MANDAU("Mandau (Daratan / Duri)", false),
    PINGGIR("Pinggir (Daratan)", false),
    BUKIT_BATU("Bukit Batu (Daratan)", false),
    SIAK_KECIL("Siak Kecil (Daratan)", false),
    RUPAT("Rupat (Kepulauan)", true),
    RUPAT_UTARA("Rupat Utara (Kepulauan)", true),
    BANDAR_LAKSAMANA("Bandar Laksamana (Daratan)", false),
    BATHIN_SOLAPAN("Bathin Solapan (Daratan)", false),
    TALANG_MUANDAU("Talang Muandau (Daratan)", false);

    companion object {
        fun fromString(name: String): BengkalisKecamatan {
            return entries.firstOrNull { 
                it.name.equals(name, ignoreCase = true) || it.displayName.contains(name, ignoreCase = true) 
            } ?: BENGKALIS
        }
    }
}

/**
 * Status Kesiapan Komoditas Panen
 */
enum class B2BHarvestStatus(val label: String) {
    PRA_PANEN("Pra-Panen (Bisa Pre-Order)"),
    SIAP_ANGKUT("Siap Angkut di Titik Kumpul"),
    SELESAI_DIAMBIL("Selesai / Terjual")
}

/**
 * Tipe Titik Kumpul Penjemputan
 */
enum class B2BPickupPointType(val label: String) {
    KEBUN("Kebun Petani / Poktan"),
    DERMAGA_RORO("Dermaga Penyeberangan Ro-Ro"),
    GUDANG_POKTAN("Gudang Sentra Tani"),
    PINGGIR_JALAN_UTAMA("Akses Jalan Lintas")
}

/**
 * Titik Kumpul Penjemputan Armada Logistik
 */
data class B2BPickupPoint(
    val id: String = "",
    val name: String = "",
    val type: B2BPickupPointType = B2BPickupPointType.KEBUN,
    val kecamatan: BengkalisKecamatan = BengkalisKecamatan.BENGKALIS,
    val addressDetail: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val truckAccessNote: String = "Muat Truk Colt Diesel Canter (Maks 8 Ton)"
)

/**
 * Komoditas Grosir / Partai Besar (B2B)
 */
data class B2BWholesaleCommodity(
    val id: String = "",
    val farmerId: String = "",
    val farmerName: String = "",
    val poktanName: String = "",
    val farmerPhone: String = "",
    val commodityName: String = "",
    val variety: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val pricePerKg: Long = 0L,
    val minOrderKg: Int = 1000,           // Default 1 Ton
    val availableStockKg: Int = 5000,     // Total tonase tersedia
    val harvestStatus: B2BHarvestStatus = B2BHarvestStatus.SIAP_ANGKUT,
    val estimatedHarvestDate: String = "Siap Sekarang",
    val pickupPoint: B2BPickupPoint = B2BPickupPoint(),
    val rating: Double = 4.9,
    val totalTransactions: Int = 12
)

/**
 * Status Negosiasi B2B
 */
enum class B2BNegotiationStatus(val label: String) {
    PENDING("Menunggu Persetujuan Petani"),
    COUNTER_OFFER("Penawaran Balik dari Petani"),
    ACCEPTED("Disetujui - Siap Bayar Escrow"),
    REJECTED("Ditolak"),
    EXPIRED("Kadaluarsa")
}

/**
 * Proposal Tawar-Menawar Partai Besar
 */
data class B2BNegotiationProposal(
    val id: String = "",
    val productId: String = "",
    val commodityName: String = "",
    val buyerId: String = "",
    val buyerName: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val requestedVolumeKg: Int = 2000,
    val initialPricePerKg: Long = 0L,
    val offeredPricePerKg: Long = 0L,
    val platformFeePercent: Double = 4.0, // Default 4% (rentang 3% - 5%)
    val status: B2BNegotiationStatus = B2BNegotiationStatus.PENDING,
    val counterPricePerKg: Long? = null,
    val notes: String = "",
    val fleetVehicleType: String = "Colt Diesel Canter (6 Roda)"
)

/**
 * Status Siklus Hidup Transaksi Escrow
 */
enum class B2BEscrowLifecycleStatus(val label: String) {
    MENUNGGU_PEMBAYARAN_ESCROW("Menunggu Transfer Rekening Bersama"),
    DANA_ESCROW_TERKUNCI("Dana Aman di Rekening Bersama"),
    MENUNGGU_PENJEMPUTAN("Menunggu Kedatangan Truk di Lokasi"),
    PROSES_TIMBANG_DAN_MUAT("Sedang Timbang & Uji Mutu di Lapangan"),
    BARANG_DITERIMA_MUTU_VALID("Barang Diterima & Mutu Tervalidasi"),
    SELESAI_DANA_CAIR("Selesai - Dana Ditransfer ke Petani"),
    DISENGKETAKAN("Dalam Mediasi Sengketa (Dispute)")
}

/**
 * Rincian Finansial & Potongan Fee Platform (3% - 5%)
 */
data class B2BEscrowSummary(
    val grossTotal: Long = 0L,             // volumeKg * agreedPricePerKg
    val platformFeePercent: Double = 4.0,  // Rentang 3.0% - 5.0%
    val platformFeeAmount: Long = 0L,      // grossTotal * (feePercent / 100)
    val netFarmerAmount: Long = 0L,        // grossTotal - platformFeeAmount
    val virtualAccountNumber: String = "8214 0812 9982 1010",
    val escrowBankName: String = "Bank Riau Kepri Syariah (Rekening Bersama Resmi)",
    val escrowStatus: B2BEscrowLifecycleStatus = B2BEscrowLifecycleStatus.MENUNGGU_PEMBAYARAN_ESCROW
)

/**
 * Tiket & Kode Verifikasi Penjemputan Komoditas (QR Code & PIN)
 */
data class PickupVerificationTicket(
    val orderId: String = "",
    val orderNumber: String = "PTB-BKS-2026-0089",
    val qrToken: String = "TOKEN-ESCROW-BKS-998822",
    val pinCode: String = "742918",
    val commodityName: String = "",
    val totalVolumeKg: Int = 0,
    val agreedPricePerKg: Long = 0L,
    val pickupPointName: String = "",
    val pickupAddress: String = "",
    val farmerName: String = "",
    val farmerPhone: String = "",
    val distributorName: String = "",
    val vehiclePlateNumber: String = "BM 8421 DU",
    val isTonnageVerified: Boolean = false,
    val isQualityGradeVerified: Boolean = false,
    val lifecycleStatus: B2BEscrowLifecycleStatus = B2BEscrowLifecycleStatus.DANA_ESCROW_TERKUNCI,
    val verifiedAt: Long? = null
)
