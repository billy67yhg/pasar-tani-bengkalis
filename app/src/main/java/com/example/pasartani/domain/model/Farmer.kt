package com.example.pasartani.domain.model

data class Farmer(
    val farmerId: String = "",               // UID dari collection `users`
    val farmName: String = "",               // Misal: Poktan Berkah Tani Makmur
    val ownerName: String = "",              // Nama Ketua Poktan / Petani
    val simluhtanId: String = "",            // Registrasi SIMLUHTAN Kementan
    val location: GeoPointLocation = GeoPointLocation(),
    val totalLandAreaHectares: Double = 0.0,
    val primaryCommodities: List<String> = emptyList(),
    val isGapCertified: Boolean = false,     // Good Agricultural Practices
    val ratingAverage: Double = 5.0,
    val totalReviewsCount: Int = 0,
    val totalCompletedOrders: Int = 0,
    val avatarUrl: String = "",
    val bannerImageUrl: String = "",
    val isOpen: Boolean = true,
    val distanceKm: Double = 0.0             // Calculated runtime relative to buyer
)
