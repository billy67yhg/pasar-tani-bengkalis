package com.example.pasartani.domain.model

data class BannerCampaign(
    val bannerId: String = "",
    val title: String = "",
    val subtitle: String = "",
    val imageUrl: String = "",
    val targetDeeplink: String = "",
    val campaignTag: String = "",
    val isActive: Boolean = true,
    val displayOrder: Int = 0
)
