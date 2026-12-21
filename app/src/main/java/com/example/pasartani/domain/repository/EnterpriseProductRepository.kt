package com.example.pasartani.domain.repository

import com.example.pasartani.core.result.Resource
import com.example.pasartani.domain.model.BannerCampaign
import com.example.pasartani.domain.model.Category
import com.example.pasartani.domain.model.Farmer
import com.example.pasartani.domain.model.Product
import com.example.pasartani.domain.model.ProductFilter
import kotlinx.coroutines.flow.Flow

/**
 * Enterprise Product & Discovery Repository
 * Menghubungkan Firebase Firestore + Offline Local Cache
 */
interface EnterpriseProductRepository {
    fun getProducts(filter: ProductFilter): Flow<Resource<List<Product>>>
    fun getProductById(productId: String): Flow<Resource<Product>>
    fun getFlashPreOrderDeals(): Flow<Resource<List<Product>>>
    fun getNearbyFarmers(latitude: Double, longitude: Double, radiusKm: Double): Flow<Resource<List<Farmer>>>
    fun getCategories(): Flow<Resource<List<Category>>>
    fun getBanners(): Flow<Resource<List<BannerCampaign>>>
    suspend fun createProduct(product: Product): Result<String>
    suspend fun updateProductStock(productId: String, newStockKg: Double): Result<Unit>
    suspend fun seedEnterpriseDemoDataIfEmpty(): Result<Unit>
}
