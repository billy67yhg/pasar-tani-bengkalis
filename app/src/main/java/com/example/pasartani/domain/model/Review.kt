package com.example.pasartani.domain.model

data class ProductReview(
    val reviewId: String = "",
    val productId: String = "",
    val farmerId: String = "",
    val buyerId: String = "",
    val buyerName: String = "",
    val buyerAvatarUrl: String = "",
    val rating: Int = 5,
    val reviewText: String = "",
    val harvestPhotoUrls: List<String> = emptyList(),
    val isVerifiedPurchase: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
