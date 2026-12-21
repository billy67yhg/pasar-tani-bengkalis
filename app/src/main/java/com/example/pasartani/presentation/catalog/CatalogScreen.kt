package com.example.pasartani.presentation.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pasartani.domain.model.CultivationType
import com.example.pasartani.domain.model.HarvestStockType
import com.example.pasartani.domain.model.Product
import com.example.pasartani.domain.model.ProductSortOption
import com.example.pasartani.presentation.home.EnterpriseProductCard
import com.example.pasartani.presentation.order.PurchaseOrderViewModel
import com.example.pasartani.presentation.theme.AgriGreenContainer
import com.example.pasartani.presentation.theme.AgriGreenDark
import com.example.pasartani.presentation.theme.AgriGreenPrimary
import com.example.pasartani.presentation.theme.CardBorder
import com.example.pasartani.presentation.theme.PureWhite
import com.example.pasartani.presentation.theme.SurfaceBackground
import com.example.pasartani.presentation.theme.TextMuted
import com.example.pasartani.presentation.theme.TextPrimary
import com.example.pasartani.presentation.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    viewModel: CatalogViewModel,
    onNavigateBack: () -> Unit,
    onProductClick: (Product) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Katalog Pasar Tani", fontWeight = FontWeight.Bold, color = PureWhite) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = PureWhite)
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.onEvent(CatalogUiEvent.ToggleFilterSheet(true)) }) {
                        Icon(Icons.Default.Tune, contentDescription = "Filter", tint = PureWhite)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AgriGreenPrimary)
            )
        },
        containerColor = SurfaceBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Search Input
            OutlinedTextField(
                value = uiState.filter.searchQuery,
                onValueChange = { viewModel.onEvent(CatalogUiEvent.OnSearchQueryChanged(it)) },
                placeholder = { Text("Cari komoditas pertanian...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = PureWhite,
                    unfocusedContainerColor = PureWhite,
                    focusedBorderColor = AgriGreenPrimary,
                    unfocusedBorderColor = CardBorder
                ),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )

            // Horizontal Filter Chips
            CatalogQuickFilterChips(
                currentSort = uiState.filter.sortOption,
                selectedCultivation = uiState.filter.cultivationType,
                selectedStock = uiState.filter.stockType,
                onSortChange = { viewModel.onEvent(CatalogUiEvent.OnSortOptionChanged(it)) },
                onCultivationChange = { viewModel.onEvent(CatalogUiEvent.OnCultivationTypeChanged(it)) },
                onStockChange = { viewModel.onEvent(CatalogUiEvent.OnStockTypeChanged(it)) },
                onOpenFilterSheet = { viewModel.onEvent(CatalogUiEvent.ToggleFilterSheet(true)) }
            )

            // Result count & active filter summary
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Menampilkan ${uiState.products.size} komoditas",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
                if (uiState.filter != com.example.pasartani.domain.model.ProductFilter()) {
                    Text(
                        text = "Reset Filter",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = AgriGreenPrimary,
                        modifier = Modifier.clickable { viewModel.onEvent(CatalogUiEvent.ResetFilter) }
                    )
                }
            }

            // Products Grid
            if (uiState.isLoading && uiState.products.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AgriGreenPrimary)
                }
            } else if (uiState.products.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Komoditas tidak ditemukan dengan filter ini.", color = TextMuted)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.products, key = { it.productId }) { prod ->
                        EnterpriseProductCard(
                            product = prod,
                            onClick = { onProductClick(prod) },
                            onAddToCart = {}
                        )
                    }
                }
            }
        }

        // Filter Modal BottomSheet
        if (uiState.isFilterSheetVisible) {
            ModalBottomSheet(
                onDismissRequest = { viewModel.onEvent(CatalogUiEvent.ToggleFilterSheet(false)) },
                sheetState = sheetState,
                containerColor = PureWhite
            ) {
                FilterBottomSheetContent(
                    initialFilter = uiState.filter,
                    onApplyFilter = { newFilter ->
                        viewModel.onEvent(CatalogUiEvent.OnCultivationTypeChanged(newFilter.cultivationType))
                        viewModel.onEvent(CatalogUiEvent.OnStockTypeChanged(newFilter.stockType))
                        viewModel.onEvent(CatalogUiEvent.OnPriceRangeChanged(newFilter.minPrice, newFilter.maxPrice))
                        viewModel.onEvent(CatalogUiEvent.OnSortOptionChanged(newFilter.sortOption))
                        viewModel.onEvent(CatalogUiEvent.OnRadiusChanged(newFilter.maxRadiusKm))
                        viewModel.onEvent(CatalogUiEvent.ToggleFilterSheet(false))
                    },
                    onReset = {
                        viewModel.onEvent(CatalogUiEvent.ResetFilter)
                        viewModel.onEvent(CatalogUiEvent.ToggleFilterSheet(false))
                    }
                )
            }
        }
    }
}

@Composable
fun CatalogQuickFilterChips(
    currentSort: ProductSortOption,
    selectedCultivation: CultivationType?,
    selectedStock: HarvestStockType?,
    onSortChange: (ProductSortOption) -> Unit,
    onCultivationChange: (CultivationType?) -> Unit,
    onStockChange: (HarvestStockType?) -> Unit,
    onOpenFilterSheet: () -> Unit
) {
    val scrollState = rememberScrollState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Tombol Semua Filter
        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { onOpenFilterSheet() }
                .border(1.dp, AgriGreenPrimary, RoundedCornerShape(8.dp)),
            color = AgriGreenContainer,
            shape = RoundedCornerShape(8.dp)
        ) {
            Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.FilterList, contentDescription = null, tint = AgriGreenDark, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Filter", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AgriGreenDark)
            }
        }

        // Chip Organik
        QuickFilterPill(
            text = "🌱 Organik",
            isSelected = selectedCultivation == CultivationType.ORGANIK,
            onClick = {
                onCultivationChange(if (selectedCultivation == CultivationType.ORGANIK) null else CultivationType.ORGANIK)
            }
        )

        // Chip Pre-Order Panen
        QuickFilterPill(
            text = "⚡ Pre-Order Panen",
            isSelected = selectedStock == HarvestStockType.PRE_ORDER_HARVEST,
            onClick = {
                onStockChange(if (selectedStock == HarvestStockType.PRE_ORDER_HARVEST) null else HarvestStockType.PRE_ORDER_HARVEST)
            }
        )

        // Chip Termurah
        QuickFilterPill(
            text = "💰 Termurah",
            isSelected = currentSort == ProductSortOption.TERMURAH,
            onClick = {
                onSortChange(if (currentSort == ProductSortOption.TERMURAH) ProductSortOption.TERPOPULER else ProductSortOption.TERMURAH)
            }
        )

        // Chip Terdekat
        QuickFilterPill(
            text = "📍 Terdekat",
            isSelected = currentSort == ProductSortOption.TERDEKAT,
            onClick = {
                onSortChange(if (currentSort == ProductSortOption.TERDEKAT) ProductSortOption.TERPOPULER else ProductSortOption.TERDEKAT)
            }
        )
    }
}

@Composable
fun QuickFilterPill(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .border(
                1.dp,
                if (isSelected) AgriGreenPrimary else CardBorder,
                RoundedCornerShape(8.dp)
            ),
        color = if (isSelected) AgriGreenContainer else PureWhite,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) AgriGreenDark else TextPrimary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun FilterBottomSheetContent(
    initialFilter: com.example.pasartani.domain.model.ProductFilter,
    onApplyFilter: (com.example.pasartani.domain.model.ProductFilter) -> Unit,
    onReset: () -> Unit
) {
    var selectedCultivation by remember { mutableStateOf(initialFilter.cultivationType) }
    var selectedStock by remember { mutableStateOf(initialFilter.stockType) }
    var selectedSort by remember { mutableStateOf(initialFilter.sortOption) }
    var radiusKm by remember { mutableFloatStateOf((initialFilter.maxRadiusKm ?: 50.0).toFloat()) }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "Filter Komoditas Lanjutan", fontSize = 16.sp, fontWeight = FontWeight.Bold)

        // 1. Jenis Budidaya
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "Metode Budidaya:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CultivationType.entries.forEach { type ->
                    QuickFilterPill(
                        text = type.name,
                        isSelected = selectedCultivation == type,
                        onClick = { selectedCultivation = if (selectedCultivation == type) null else type }
                    )
                }
            }
        }

        HorizontalDivider(color = CardBorder)

        // 2. Ketersediaan Stok
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "Status Ketersediaan:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickFilterPill(
                    text = "Siap Kirim",
                    isSelected = selectedStock == HarvestStockType.READY_STOCK,
                    onClick = { selectedStock = if (selectedStock == HarvestStockType.READY_STOCK) null else HarvestStockType.READY_STOCK }
                )
                QuickFilterPill(
                    text = "Pre-Order Panen",
                    isSelected = selectedStock == HarvestStockType.PRE_ORDER_HARVEST,
                    onClick = { selectedStock = if (selectedStock == HarvestStockType.PRE_ORDER_HARVEST) null else HarvestStockType.PRE_ORDER_HARVEST }
                )
            }
        }

        HorizontalDivider(color = CardBorder)

        // 3. Radius Lokasi Petani
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "Maksimal Radius Jarak:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(text = "${radiusKm.toInt()} Km", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AgriGreenPrimary)
            }
            Slider(
                value = radiusKm,
                onValueChange = { radiusKm = it },
                valueRange = 5f..100f,
                colors = SliderDefaults.colors(thumbColor = AgriGreenPrimary, activeTrackColor = AgriGreenPrimary)
            )
        }

        HorizontalDivider(color = CardBorder)

        // 4. Urutkan Berdasarkan
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "Urutkan Berdasarkan:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            ProductSortOption.entries.forEach { sort ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { selectedSort = sort }
                        .background(if (selectedSort == sort) AgriGreenContainer else PureWhite)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = sort.name.replace("_", " "),
                        fontSize = 12.sp,
                        fontWeight = if (selectedSort == sort) FontWeight.Bold else FontWeight.Normal,
                        color = if (selectedSort == sort) AgriGreenDark else TextPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Action Buttons
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onReset, modifier = Modifier.weight(1f)) {
                Text("Reset")
            }
            Button(
                onClick = {
                    onApplyFilter(
                        initialFilter.copy(
                            cultivationType = selectedCultivation,
                            stockType = selectedStock,
                            sortOption = selectedSort,
                            maxRadiusKm = radiusKm.toDouble()
                        )
                    )
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = AgriGreenPrimary)
            ) {
                Text("Terapkan")
            }
        }
    }
}
