package com.example.pasartani.presentation.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pasartani.core.di.RepositoryModule
import com.example.pasartani.core.result.Resource
import com.example.pasartani.domain.model.CultivationType
import com.example.pasartani.domain.model.HarvestStockType
import com.example.pasartani.domain.model.Product
import com.example.pasartani.domain.model.ProductFilter
import com.example.pasartani.domain.model.ProductSortOption
import com.example.pasartani.domain.repository.EnterpriseProductRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CatalogUiState(
    val products: List<Product> = emptyList(),
    val filter: ProductFilter = ProductFilter(),
    val isFilterSheetVisible: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

sealed interface CatalogUiEvent {
    data class OnSearchQueryChanged(val query: String) : CatalogUiEvent
    data class OnCategorySelected(val categoryId: String?) : CatalogUiEvent
    data class OnCultivationTypeChanged(val type: CultivationType?) : CatalogUiEvent
    data class OnStockTypeChanged(val type: HarvestStockType?) : CatalogUiEvent
    data class OnPriceRangeChanged(val min: Long?, val max: Long?) : CatalogUiEvent
    data class OnSortOptionChanged(val sort: ProductSortOption) : CatalogUiEvent
    data class OnRadiusChanged(val radiusKm: Double?) : CatalogUiEvent
    data class ToggleFilterSheet(val isVisible: Boolean) : CatalogUiEvent
    data object ResetFilter : CatalogUiEvent
    data object Refresh : CatalogUiEvent
}

class CatalogViewModel(
    private val productRepository: EnterpriseProductRepository = RepositoryModule.productRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CatalogUiState())
    val uiState: StateFlow<CatalogUiState> = _uiState.asStateFlow()

    private var queryJob: Job? = null

    init {
        fetchProducts()
    }

    fun onEvent(event: CatalogUiEvent) {
        when (event) {
            is CatalogUiEvent.OnSearchQueryChanged -> {
                _uiState.update { it.copy(filter = it.filter.copy(searchQuery = event.query)) }
                fetchProducts()
            }
            is CatalogUiEvent.OnCategorySelected -> {
                _uiState.update { it.copy(filter = it.filter.copy(categoryId = event.categoryId)) }
                fetchProducts()
            }
            is CatalogUiEvent.OnCultivationTypeChanged -> {
                _uiState.update { it.copy(filter = it.filter.copy(cultivationType = event.type)) }
                fetchProducts()
            }
            is CatalogUiEvent.OnStockTypeChanged -> {
                _uiState.update { it.copy(filter = it.filter.copy(stockType = event.type)) }
                fetchProducts()
            }
            is CatalogUiEvent.OnPriceRangeChanged -> {
                _uiState.update { it.copy(filter = it.filter.copy(minPrice = event.min, maxPrice = event.max)) }
                fetchProducts()
            }
            is CatalogUiEvent.OnSortOptionChanged -> {
                _uiState.update { it.copy(filter = it.filter.copy(sortOption = event.sort)) }
                fetchProducts()
            }
            is CatalogUiEvent.OnRadiusChanged -> {
                _uiState.update { it.copy(filter = it.filter.copy(maxRadiusKm = event.radiusKm)) }
                fetchProducts()
            }
            is CatalogUiEvent.ToggleFilterSheet -> {
                _uiState.update { it.copy(isFilterSheetVisible = event.isVisible) }
            }
            is CatalogUiEvent.ResetFilter -> {
                _uiState.update { it.copy(filter = ProductFilter()) }
                fetchProducts()
            }
            is CatalogUiEvent.Refresh -> {
                fetchProducts()
            }
        }
    }

    private fun fetchProducts() {
        queryJob?.cancel()
        queryJob = viewModelScope.launch {
            productRepository.getProducts(_uiState.value.filter).collect { res ->
                when (res) {
                    is Resource.Success -> _uiState.update { it.copy(products = res.data, isLoading = false, errorMessage = null) }
                    is Resource.Error -> _uiState.update { it.copy(errorMessage = res.message, isLoading = false) }
                    is Resource.Loading -> _uiState.update { it.copy(isLoading = true) }
                }
            }
        }
    }
}
