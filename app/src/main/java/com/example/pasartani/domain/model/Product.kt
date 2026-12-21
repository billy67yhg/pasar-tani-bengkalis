package com.example.pasartani.domain.model

enum class CultivationType {
    ORGANIK,
    HIDROPONIK,
    KONVENSIONAL
}

enum class HarvestStockType {
    READY_STOCK,          // Stok siap kirim dari gudang/kebun
    PRE_ORDER_HARVEST     // Pre-order komitmen panen masa depan
}

enum class ProductGrade {
    GRADE_A, // Super / Ekspor
    GRADE_B, // Standar Pasar
    GRADE_C  // Olahan / Industri
}

data class WholesaleTier(
    val minQuantityKg: Double = 0.0,
    val pricePerKg: Long = 0L
)

data class ProductVariant(
    val variantId: String = "",
    val name: String = "",                  // e.g. "Kemasan 5 Kg", "Grade A Super"
    val grade: ProductGrade = ProductGrade.GRADE_A,
    val price: Long = 0L,
    val stockKg: Double = 0.0,
    val weightKg: Double = 1.0
)

data class Product(
    val productId: String = "",
    val farmerId: String = "",
    val farmerName: String = "",
    val farmerAvatarUrl: String = "",
    val farmerKecamatan: String = "",
    val name: String = "",
    val description: String = "",
    val imageUrls: List<String> = emptyList(),
    val categoryId: String = "",
    val categoryName: String = "",
    val subCategoryName: String = "",
    val cultivationType: CultivationType = CultivationType.KONVENSIONAL,
    val stockType: HarvestStockType = HarvestStockType.READY_STOCK,
    val grade: ProductGrade = ProductGrade.GRADE_A,
    val basePricePerKg: Long = 0L,
    val wholesaleTiers: List<WholesaleTier> = emptyList(),
    val variants: List<ProductVariant> = emptyList(),
    val stockKgAvailable: Double = 0.0,
    val preOrderHarvestDate: Long? = null,  // Timestamp estimasi panen raya
    val minimumOrderKg: Double = 1.0,
    val ratingAverage: Double = 4.8,
    val reviewCount: Int = 0,
    val soldCountKg: Double = 0.0,
    val location: GeoPointLocation = GeoPointLocation(),
    val distanceKm: Double = 0.0,           // Kalkulasi relatif dari pembeli
    val isVerifiedPoktan: Boolean = true,
    val isFeatured: Boolean = false,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

enum class ProductSortOption {
    TERPOPULER,
    TERMURAH,
    TERDEKAT,
    PRE_ORDER_TERCEPAT,
    RATING_TERTINGGI
}

data class ProductFilter(
    val searchQuery: String = "",
    val categoryId: String? = null,
    val cultivationType: CultivationType? = null,
    val stockType: HarvestStockType? = null,
    val minPrice: Long? = null,
    val maxPrice: Long? = null,
    val minRating: Double? = null,
    val maxRadiusKm: Double? = null,
    val harvestDateBefore: Long? = null,
    val sortOption: ProductSortOption = ProductSortOption.TERPOPULER
)
