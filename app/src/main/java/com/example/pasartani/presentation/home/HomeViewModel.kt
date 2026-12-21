package com.example.pasartani.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pasartani.core.di.RepositoryModule
import com.example.pasartani.core.result.Resource
import com.example.pasartani.domain.model.BannerCampaign
import com.example.pasartani.domain.model.Category
import com.example.pasartani.domain.model.Farmer
import com.example.pasartani.domain.model.Product
import com.example.pasartani.domain.model.ProductFilter
import com.example.pasartani.domain.repository.EnterpriseProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val banners: List<BannerCampaign> = emptyList(),
    val categories: List<Category> = emptyList(),
    val selectedCategory: Category? = null,
    val flashPreOrderDeals: List<Product> = emptyList(),
    val nearbyFarmers: List<Farmer> = emptyList(),
    val recommendedProducts: List<Product> = emptyList(),
    val currentDeliveryAddress: String = "Jl. Antara No. 45, Bengkalis Kota",
    val searchQuery: String = "",
    val cartItemCount: Int = 3,
    val errorMessage: String? = null
)

sealed interface HomeUiEvent {
    data class OnSearchQueryChanged(val query: String) : HomeUiEvent
    data class OnCategorySelected(val category: Category?) : HomeUiEvent
    data class OnAddToCart(val product: Product) : HomeUiEvent
    data object OnRefresh : HomeUiEvent
    data object OnDismissError : HomeUiEvent
}

class HomeViewModel(
    private val productRepository: EnterpriseProductRepository = RepositoryModule.productRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadHomeData()
    }

    fun onEvent(event: HomeUiEvent) {
        when (event) {
            is HomeUiEvent.OnSearchQueryChanged -> {
                _uiState.update { it.copy(searchQuery = event.query) }
                filterProducts(event.query, _uiState.value.selectedCategory?.categoryId)
            }
            is HomeUiEvent.OnCategorySelected -> {
                val newCategory = if (_uiState.value.selectedCategory?.categoryId == event.category?.categoryId) null else event.category
                _uiState.update { it.copy(selectedCategory = newCategory) }
                filterProducts(_uiState.value.searchQuery, newCategory?.categoryId)
            }
            is HomeUiEvent.OnAddToCart -> {
                _uiState.update { it.copy(cartItemCount = it.cartItemCount + 1) }
            }
            is HomeUiEvent.OnRefresh -> {
                loadHomeData(isRefresh = true)
            }
            is HomeUiEvent.OnDismissError -> {
                _uiState.update { it.copy(errorMessage = null) }
            }
        }
    }

    private fun loadHomeData(isRefresh: Boolean = false) {
        viewModelScope.launch {
            if (isRefresh) {
                _uiState.update { it.copy(isRefreshing = true) }
            } else {
                _uiState.update { it.copy(isLoading = true) }
            }

            // Seed demo data jika database baru
            try {
                productRepository.seedEnterpriseDemoDataIfEmpty()
            } catch (_: Exception) {}

            // 1. Load Banners
            launch {
                productRepository.getBanners().collect { res ->
                    when (res) {
                        is Resource.Success -> _uiState.update { it.copy(banners = res.data) }
                        is Resource.Error -> _uiState.update { it.copy(errorMessage = res.message) }
                        is Resource.Loading -> {}
                    }
                }
            }

            // 2. Load Categories
            launch {
                productRepository.getCategories().collect { res ->
                    when (res) {
                        is Resource.Success -> _uiState.update { it.copy(categories = res.data) }
                        is Resource.Error -> {}
                        is Resource.Loading -> {}
                    }
                }
            }

            // 3. Load Flash Pre-Order Deals
            launch {
                productRepository.getFlashPreOrderDeals().collect { res ->
                    when (res) {
                        is Resource.Success -> _uiState.update { it.copy(flashPreOrderDeals = res.data) }
                        is Resource.Error -> {}
                        is Resource.Loading -> {}
                    }
                }
            }

            // 4. Load Nearby Farmers (Bengkalis Coordinate: Lat 1.48, Lon 102.13)
            launch {
                productRepository.getNearbyFarmers(latitude = 1.4821, longitude = 102.1328, radiusKm = 50.0).collect { res ->
                    when (res) {
                        is Resource.Success -> _uiState.update { it.copy(nearbyFarmers = res.data) }
                        is Resource.Error -> {}
                        is Resource.Loading -> {}
                    }
                }
            }

            // 5. Load Recommended Products Feed
            filterProducts("", null)

            _uiState.update { it.copy(isLoading = false, isRefreshing = false) }
        }
    }

    private fun filterProducts(query: String, categoryId: String?) {
        viewModelScope.launch {
            val filter = ProductFilter(
                searchQuery = query,
                categoryId = categoryId
            )
            productRepository.getProducts(filter).collect { res ->
                when (res) {
                    is Resource.Success -> _uiState.update { it.copy(recommendedProducts = res.data, isLoading = false) }
                    is Resource.Error -> _uiState.update { it.copy(errorMessage = res.message, isLoading = false) }
                    is Resource.Loading -> _uiState.update { it.copy(isLoading = true) }
                }
            }
        }
    }
}
