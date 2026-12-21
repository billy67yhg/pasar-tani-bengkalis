package com.example.pasartani.domain.model

/**
 * Multi-Role Sistem Pasar Tani Enterprise
 */
enum class EnterpriseUserRole {
    PEMBELI,            // Konsumen Retail / Grosir
    PETANI,             // Mitra Petani / Kelompok Tani (Poktan)
    DRIVER,             // Kurir Logistik Lokal / Armada Ro-Ro
    ADMIN               // Dinas Ketahanan Pangan & Admin Platform
}

enum class AccountVerificationStatus {
    UNVERIFIED,
    PENDING_VERIFICATION,
    VERIFIED,
    REJECTED
}

data class GeoPointLocation(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val geohash: String = "",
    val fullAddress: String = "",
    val kecamatan: String = "",
    val kabupaten: String = "Bengkalis",
    val provinsi: String = "Riau"
)

data class EnterpriseUser(
    val uid: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val role: EnterpriseUserRole = EnterpriseUserRole.PEMBELI,
    val verificationStatus: AccountVerificationStatus = AccountVerificationStatus.UNVERIFIED,
    val primaryLocation: GeoPointLocation = GeoPointLocation(),
    val fcmToken: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
