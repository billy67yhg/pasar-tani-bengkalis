package com.example.pasartani.domain.model

data class SubCategory(
    val id: String = "",
    val name: String = "",
    val iconUrl: String = "",
    val productCount: Int = 0
)

data class Category(
    val categoryId: String = "",
    val name: String = "",                    // Misal: Hortikultura, Perkebunan, Pangan Pokok
    val iconUrl: String = "",
    val bannerUrl: String = "",
    val orderPriority: Int = 0,
    val subCategories: List<SubCategory> = emptyList()
)
