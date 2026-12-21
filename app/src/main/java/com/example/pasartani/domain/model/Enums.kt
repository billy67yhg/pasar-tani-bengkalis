package com.example.pasartani.domain.model

/**
 * Representasi Aktor Utama dalam Ekosistem Pasar Tani Bengkalis
 */
enum class UserRole {
    PETANI,       // Kelompok Tani (Poktan) / Gabungan Kelompok Tani (Gapoktan) di Kab. Bengkalis
    DISTRIBUTOR,  // Pembeli Borongan / Eksportir Luar Daerah (Pekanbaru, Medan, Batam, Malaysia, dll)
    ADMIN         // Pemkab Bengkalis / Dinas Perdagangan & Pertanian / Tim Escrow Platform
}

/**
 * Status Verifikasi Legalitas & KYC Aktor
 */
enum class VerificationStatus {
    PENDING,
    VERIFIED,
    REJECTED
}

/**
 * Status Alur Hidup Purchase Order (PO) & Escrow
 */
enum class OrderStatus {
    DRAFT,                      // PO baru dirancang distributor
    PO_SUBMITTED,               // PO diajukan ke Petani/Poktan
    PO_ACCEPTED_BY_FARMER,      // Petani menyetujui komitmen volume panen
    ESCROW_PAYMENT_PENDING,     // Menunggu distributor transfer ke rekening penampung resmi
    ESCROW_PAYMENT_HELD,        // Dana masuk di Escrow Admin & diverifikasi (dana dikunci aman)
    HARVEST_WEIGHING_IN_PROGRESS,// Proses panen & penimbangan tara/netto di kebun
    IN_TRANSIT,                 // Muatan dalam perjalanan (Truk darat / Kapal Ro-Ro Bengkalis)
    DELIVERED_CONFIRMED,        // Distributor konfirmasi komoditas diterima sesuai tonase & grade
    PAYMENT_RELEASED_TO_FARMER, // Admin merilis 95%-97% dana bersih ke rekening Poktan
    COMPLETED,                  // Transaksi selesai & masuk statistik B2G daerah
    CANCELLED,                  // Dibatalkan sebelum pembayaran escrow
    DISPUTED                    // Terdapat selisih tonase/kualitas, ditengahi Admin
}

/**
 * Tipe Logistik Pengiriman Hasil Tani dari Bengkalis
 */
enum class LogisticsMode {
    FOB_FARM_GATE,              // Distributor ambil langsung di lahan/kebun poktan
    FOB_PORT_BENGKALIS,         // Diantar ke Pelabuhan Roro Air Putih / Sungai Selari / Sri Laksamana
    CIF_BUYER_DESTINATION       // Diantar langsung sampai gudang distributor luar kota
}
