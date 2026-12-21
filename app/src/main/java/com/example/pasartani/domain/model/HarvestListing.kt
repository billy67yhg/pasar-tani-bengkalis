package com.example.pasartani.domain.model

/**
 * Model Data Kapasitas Panen / Komoditas Borongan (Firestore Collection: `harvest_listings`)
 */
data class HarvestListing(
    val listingId: String = "",
    val farmerId: String = "",                // UID Petani / Poktan
    val farmerName: String = "",
    val poktanName: String = "",
    val commodityName: String = "",           // Misal: Kelapa Bulat Dalam, Pinang Kering Super, Nenas Siak Kecil
    val commodityCategory: String = "",       // Perkebunan, Hortikultura, Pangan
    val estimatedTonnageAvailable: Double = 0.0, // Kapasitas panen dalam satuan Ton (misal 20.0 Ton)
    val minimumOrderTonnage: Double = 1.0,    // Minimal pesanan borongan (Ton)
    val pricePerTon: Long = 0L,               // Harga per Ton (IDR)
    val harvestDateEstimate: Long = 0L,       // Estimasi waktu panen raya
    val kecamatan: String = "",               // Lokasi di Kab. Bengkalis (contoh: "Bantan")
    val desa: String = "",                    // Contoh: "Resam Lapis"
    val farmLatitude: Double = 0.0,
    val farmLongitude: Double = 0.0,
    val photos: List<String> = emptyList(),
    val isVerifiedByPPL: Boolean = false,     // Diverifikasi Petugas Penyuluh Lapangan (PPL) Pemkab
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
