package com.example.pasartani.presentation.actors.distributor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale

// ============================================================================
// DATA MODELS & MOCK COMMODITY DATA
// ============================================================================
data class B2BCommodityItem(
    val id: String,
    val title: String,
    val category: String,
    val district: String,
    val poktanName: String,
    val stockKg: Int,
    val priceMarketPerKg: Long,
    val moqKg: Int,
    val grade: String,
    val readyStatus: String,
    val isVerifiedPoktan: Boolean = true
)

val MOCK_DISTRIBUTOR_COMMODITIES = listOf(
    B2BCommodityItem(
        id = "COMM-01",
        title = "Nanas Madu Gambut Super",
        category = "Hortikultura Buah",
        district = "Bantan",
        poktanName = "Poktan Gambut Makmur",
        stockKg = 8500,
        priceMarketPerKg = 3400,
        moqKg = 1000,
        grade = "Grade Super A",
        readyStatus = "Siap Angkut Hari Ini"
    ),
    B2BCommodityItem(
        id = "COMM-02",
        title = "Talas Pratama Unggul",
        category = "Umbi Pangan",
        district = "Mandau",
        poktanName = "Koperasi Tani Duri Mandiri",
        stockKg = 12000,
        priceMarketPerKg = 4800,
        moqKg = 2000,
        grade = "Grade Ekspor",
        readyStatus = "Pra-Panen 2 Hari"
    ),
    B2BCommodityItem(
        id = "COMM-03",
        title = "Ubi Kayu Singkong Gajah",
        category = "Bahan Baku Pati",
        district = "Bukit Batu",
        poktanName = "Poktan Sukajadi Lestari",
        stockKg = 35000,
        priceMarketPerKg = 1450,
        moqKg = 5000,
        grade = "Kadar Pati 32%",
        readyStatus = "Siap Muat Truk Tronton"
    ),
    B2BCommodityItem(
        id = "COMM-04",
        title = "Kelapa Dalam Hibrida",
        category = "Kelapa & Sawit",
        district = "Rupat",
        poktanName = "Kelompok Usaha Pulau Rupat",
        stockKg = 16000,
        priceMarketPerKg = 2800,
        moqKg = 1500,
        grade = "Kopra Putih Grade 1",
        readyStatus = "Siap Angkut Pelabuhan"
    ),
    B2BCommodityItem(
        id = "COMM-05",
        title = "Cabai Merah Keriting Gambut",
        category = "Hortikultura Sayur",
        district = "Pinggir",
        poktanName = "Poktan Harapan Bersama",
        stockKg = 3200,
        priceMarketPerKg = 42000,
        moqKg = 200,
        grade = "Segar Petik Pagi",
        readyStatus = "Siap Jemput Sore"
    ),
    B2BCommodityItem(
        id = "COMM-06",
        title = "Pisang Kepok Kuning",
        category = "Hortikultura Buah",
        district = "Bantan",
        poktanName = "Poktan Selat Baru",
        stockKg = 6400,
        priceMarketPerKg = 6200,
        moqKg = 500,
        grade = "Standar Keripik Premium",
        readyStatus = "Siap Angkut"
    )
)

val BENGKALIS_DISTRICT_FILTERS = listOf(
    "Semua Wilayah" to "81.1 Ton",
    "Bantan" to "14.9 Ton",
    "Mandau" to "12.0 Ton",
    "Pinggir" to "3.2 Ton",
    "Rupat" to "16.0 Ton",
    "Bukit Batu" to "35.0 Ton"
)

// ============================================================================
// MAIN SCREEN: DISTRIBUTOR CATALOG SCREEN
// ============================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DistributorCatalogScreen(
    distributorName: String = "PT Riau Pangan Nusantara",
    onLogoutClick: () -> Unit = {}
) {
    // Distributor Palette Tokens
    val obsidianDark = Color(0xFF0F172A)
    val cyberTeal = Color(0xFF0D9488)
    val tealLight = Color(0xFF14B8A6)
    val iceBlue = Color(0xFFE0F2FE)
    val surfaceBg = Color(0xFFF8FAFC)
    val textDark = Color(0xFF0F172A)
    val textMuted = Color(0xFF64748B)

    // Interactive States
    var searchQuery by remember { mutableStateOf("") }
    var selectedDistrict by remember { mutableStateOf("Semua Wilayah") }
    var selectedCommodityForNego by remember { mutableStateOf<B2BCommodityItem?>(null) }
    var selectedCommodityForEscrow by remember { mutableStateOf<B2BCommodityItem?>(null) }
    var agreedVolumeKg by remember { mutableIntStateOf(5000) }
    var agreedPricePerKg by remember { mutableStateOf(3200L) }

    var showToastNotification by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf("") }

    val currencyFormat = remember {
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
            maximumFractionDigits = 0
        }
    }

    LaunchedEffect(showToastNotification) {
        if (showToastNotification) {
            delay(3200)
            showToastNotification = false
        }
    }

    // Filter Logic
    val filteredCommodities = remember(searchQuery, selectedDistrict) {
        MOCK_DISTRIBUTOR_COMMODITIES.filter { item ->
            val matchDistrict = if (selectedDistrict == "Semua Wilayah") true else item.district == selectedDistrict
            val matchSearch = item.title.contains(searchQuery, ignoreCase = true) ||
                    item.poktanName.contains(searchQuery, ignoreCase = true) ||
                    item.category.contains(searchQuery, ignoreCase = true)
            matchDistrict && matchSearch
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(surfaceBg)
    ) {
        // GRID CATALOG CONTENT
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 40.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // HEADER & SEARCH BAR (SPAN FULL WIDTH)
            item(span = { GridItemSpan(2) }) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(top = 12.dp, bottom = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "B2B COMMODITY HUB",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = cyberTeal,
                                    letterSpacing = 1.2.sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = iceBlue
                                ) {
                                    Text(
                                        text = "KAB. BENGKALIS",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0369A1),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Katalog Grosir Pasokan",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = textDark
                            )
                            Text(
                                text = "Akses langsung tangan pertama ke kelompok tani terverifikasi",
                                fontSize = 11.sp,
                                color = textMuted
                            )
                        }

                        // Escrow Protected Badge
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = obsidianDark
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = null,
                                    tint = tealLight,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Escrow B2B",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // MODERN SEARCH FIELD
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                text = "Cari komoditas (misal: Nanas, Talas, Singkong...)",
                                fontSize = 12.sp,
                                color = Color(0xFF94A3B8)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = cyberTeal,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = cyberTeal,
                            unfocusedBorderColor = Color(0xFFE2E8F0)
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // BENGKALIS DISTRICT FILTER CHIPS (HORIZONTAL SCROLL)
                    Text(
                        text = "Filter Wilayah & Ketersediaan Stok Real-time",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = textDark
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BENGKALIS_DISTRICT_FILTERS.forEach { (district, stock) ->
                            val isSelected = selectedDistrict == district
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) cyberTeal else Color.White,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) cyberTeal else Color(0xFFE2E8F0)
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { selectedDistrict = district }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = district,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) Color.White else textDark
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isSelected) Color.White.copy(alpha = 0.25f) else Color(0xFFF1F5F9)
                                    ) {
                                        Text(
                                            text = stock,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else cyberTeal,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            // COMMODITY CARDS (2 COLUMNS)
            items(filteredCommodities) { item ->
                DistributorCommodityCard(
                    item = item,
                    currencyFormat = currencyFormat,
                    onNegotiateClick = {
                        selectedCommodityForNego = item
                        agreedVolumeKg = item.moqKg * 2
                        agreedPricePerKg = item.priceMarketPerKg - 200
                    },
                    onQuickBuyClick = {
                        selectedCommodityForEscrow = item
                        agreedVolumeKg = item.moqKg * 2
                        agreedPricePerKg = item.priceMarketPerKg
                    }
                )
            }
        }

        // FLOATING TOAST NOTIFICATION
        AnimatedVisibility(
            visible = showToastNotification,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 16.dp, start = 20.dp, end = 20.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = obsidianDark,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, Color(0xFF334155))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = tealLight,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = toastMessage,
                        fontSize = 12.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // MODAL BOTTOM SHEET 1: INTERACTIVE PRICE NEGOTIATION (DUAL SLIDER & REAL-TIME SAVINGS)
        if (selectedCommodityForNego != null) {
            NegotiationModalBottomSheet(
                commodity = selectedCommodityForNego!!,
                initialVolumeKg = agreedVolumeKg,
                initialPricePerKg = agreedPricePerKg,
                currencyFormat = currencyFormat,
                onDismiss = { selectedCommodityForNego = null },
                onSubmitOffer = { volume, price ->
                    agreedVolumeKg = volume
                    agreedPricePerKg = price
                    val item = selectedCommodityForNego!!
                    selectedCommodityForNego = null
                    selectedCommodityForEscrow = item
                    toastMessage = "Penawaran negosiasi disetujui! Membuka panel pembayaran escrow."
                    showToastNotification = true
                }
            )
        }

        // MODAL BOTTOM SHEET 2: ESCROW PAYMENT SUMMARY (STRIPE/SHOPIFY INVOICE STYLE)
        if (selectedCommodityForEscrow != null) {
            EscrowPaymentBottomSheet(
                commodity = selectedCommodityForEscrow!!,
                volumeKg = agreedVolumeKg,
                pricePerKg = agreedPricePerKg,
                currencyFormat = currencyFormat,
                onDismiss = { selectedCommodityForEscrow = null },
                onPaymentSuccess = {
                    selectedCommodityForEscrow = null
                    toastMessage = "Escrow terkunci! Surat Perintah Muat Truk diterbitkan ke Petani."
                    showToastNotification = true
                }
            )
        }
    }
}

// ============================================================================
// COMMODITY CARD (2-COLUMN GRID TILE)
// ============================================================================
@Composable
fun DistributorCommodityCard(
    item: B2BCommodityItem,
    currencyFormat: NumberFormat,
    onNegotiateClick: () -> Unit,
    onQuickBuyClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1.0f,
        animationSpec = spring(dampingRatio = 0.5f),
        label = "card_scale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // STATUS BADGE & DISTRICT
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFFE0F2FE)
                ) {
                    Text(
                        text = "Kec. ${item.district}",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0369A1),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFFECFDF5)
                ) {
                    Text(
                        text = item.grade,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF059669),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // TITLE & CATEGORY
            Text(
                text = item.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.poktanName,
                fontSize = 10.sp,
                color = Color(0xFF64748B),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(10.dp))

            // STOCK & PRICE PILL
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFF8FAFC))
                    .padding(8.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Tersedia:", fontSize = 9.sp, color = Color(0xFF64748B))
                        Text(
                            text = "${NumberFormat.getNumberInstance().format(item.stockKg)} Kg",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Harga Patokan:", fontSize = 9.sp, color = Color(0xFF64748B))
                        Text(
                            text = currencyFormat.format(item.priceMarketPerKg),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0D9488)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ACTION BUTTONS (NEGO & BELI)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = onNegotiateClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFF0D9488)),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Handshake,
                        contentDescription = null,
                        tint = Color(0xFF0D9488),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "Nego",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0D9488)
                    )
                }

                Button(
                    onClick = onQuickBuyClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0F172A),
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                ) {
                    Text(
                        text = "Ambil Lot",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ============================================================================
// MODAL BOTTOM SHEET: INTERACTIVE PRICE & VOLUME NEGOTIATION
// ============================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NegotiationModalBottomSheet(
    commodity: B2BCommodityItem,
    initialVolumeKg: Int,
    initialPricePerKg: Long,
    currencyFormat: NumberFormat,
    onDismiss: () -> Unit,
    onSubmitOffer: (Int, Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    // Interactive Sliders State
    var proposedVolumeKg by remember { mutableFloatStateOf(initialVolumeKg.coerceAtLeast(commodity.moqKg).toFloat()) }
    var proposedPricePerKg by remember { mutableFloatStateOf(initialPricePerKg.toFloat()) }

    val minVolume = commodity.moqKg.toFloat()
    val maxVolume = commodity.stockKg.toFloat()
    val minPrice = (commodity.priceMarketPerKg * 0.70f)
    val maxPrice = commodity.priceMarketPerKg.toFloat()

    val totalPayment = (proposedVolumeKg.toLong() * proposedPricePerKg.toLong())
    val normalPayment = (proposedVolumeKg.toLong() * commodity.priceMarketPerKg)
    val estimatedSavings = (normalPayment - totalPayment).coerceAtLeast(0)
    val discountPercent = if (normalPayment > 0) ((estimatedSavings.toFloat() / normalPayment) * 100).toInt() else 0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 36.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Negosiasi Harga Partai Besar",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = "${commodity.title} • ${commodity.poktanName}",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Tutup",
                        tint = Color(0xFF64748B)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // LIVE CALCULATION HERO CARD
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Estimasi Total Pembayaran",
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.75f)
                        )

                        if (discountPercent > 0) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF10B981)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.TrendingDown,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "Hemat $discountPercent%",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = currencyFormat.format(totalPayment),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    HorizontalDivider(color = Color.White.copy(alpha = 0.15f))

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Potensi Penghematan Grosir:",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.75f)
                        )
                        Text(
                            text = "+ ${currencyFormat.format(estimatedSavings)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF34D399)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // SLIDER 1: VOLUME PEMBELIAN (KG)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Volume Pesanan (Kg)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = "${NumberFormat.getNumberInstance().format(proposedVolumeKg.toInt())} Kg",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0D9488)
                )
            }

            Slider(
                value = proposedVolumeKg,
                onValueChange = { proposedVolumeKg = it },
                valueRange = minVolume..maxVolume,
                steps = 20,
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFF0D9488),
                    activeTrackColor = Color(0xFF0D9488),
                    inactiveTrackColor = Color(0xFFE2E8F0)
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "MOQ: ${commodity.moqKg} Kg", fontSize = 10.sp, color = Color(0xFF64748B))
                Text(text = "Maks: ${commodity.stockKg} Kg", fontSize = 10.sp, color = Color(0xFF64748B))
            }

            Spacer(modifier = Modifier.height(18.dp))

            // SLIDER 2: HARGA PENAWARAN (RP/KG)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ajukan Harga Target (Rp/Kg)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = "${currencyFormat.format(proposedPricePerKg.toLong())} / Kg",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF0D9488)
                )
            }

            Slider(
                value = proposedPricePerKg,
                onValueChange = { proposedPricePerKg = it },
                valueRange = minPrice..maxPrice,
                steps = 15,
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFF0D9488),
                    activeTrackColor = Color(0xFF0D9488),
                    inactiveTrackColor = Color(0xFFE2E8F0)
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Batas Nego Bawah", fontSize = 10.sp, color = Color(0xFF64748B))
                Text(text = "Harga Pasar: ${currencyFormat.format(commodity.priceMarketPerKg)}", fontSize = 10.sp, color = Color(0xFF64748B))
            }

            Spacer(modifier = Modifier.height(24.dp))

            // SUBMIT OFFER BUTTON
            Button(
                onClick = {
                    onSubmitOffer(proposedVolumeKg.toInt(), proposedPricePerKg.toLong())
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF0D9488),
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Ajukan Penawaran Sekarang",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ============================================================================
// MODAL BOTTOM SHEET: ESCROW PAYMENT SUMMARY (STRIPE/SHOPIFY INVOICE STYLE)
// ============================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EscrowPaymentBottomSheet(
    commodity: B2BCommodityItem,
    volumeKg: Int,
    pricePerKg: Long,
    currencyFormat: NumberFormat,
    onDismiss: () -> Unit,
    onPaymentSuccess: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val subtotal = volumeKg * pricePerKg
    val marineLogisticsFee = 450000L // Penyeberangan Ro-Ro Selat Bengkalis
    val inspectionFee = 150000L      // Surveyor Mutu Poktan
    val escrowFee = 0L               // Subsidi Pemkab Bengkalis (0%)
    val grandTotal = subtotal + marineLogisticsFee + inspectionFee + escrowFee

    var isCopied by remember { mutableStateOf(false) }
    var selectedBank by remember { mutableStateOf("Bank Riau Kepri Syariah") }
    val virtualAccountNumber = "8809 2314 9921 0048"

    LaunchedEffect(isCopied) {
        if (isCopied) {
            delay(2000)
            isCopied = false
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 36.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Ringkasan Pembayaran Escrow",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = "PO #B2B-${commodity.id} • Rekening Bersama Aman",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Tutup",
                        tint = Color(0xFF64748B)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // TRUST GUARANTEE BANNER
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFECFDF5),
                border = BorderStroke(1.dp, Color(0xFFA7F3D0))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = Color(0xFF059669),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Dana Anda aman di rekening penampung escrow dan HANYA dicairkan ke Petani setelah barang ditimbang & lolos QC di lokasi.",
                        fontSize = 11.sp,
                        color = Color(0xFF064E3B),
                        lineHeight = 15.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // INVOICE BREAKDOWN
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    InvoiceRow(
                        label = "Subtotal Komoditas (${NumberFormat.getNumberInstance().format(volumeKg)} Kg)",
                        value = currencyFormat.format(subtotal)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    InvoiceRow(
                        label = "Asuransi Penyeberangan Ro-Ro",
                        value = currencyFormat.format(marineLogisticsFee)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    InvoiceRow(
                        label = "Uji Mutu Fisik Komoditas",
                        value = currencyFormat.format(inspectionFee)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    InvoiceRow(
                        label = "Biaya Transaksi Escrow",
                        value = "GRATIS (0%)",
                        valueColor = Color(0xFF059669)
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = Color(0xFFCBD5E1))
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total Tagihan:",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        Text(
                            text = currencyFormat.format(grandTotal),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF0D9488)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // VIRTUAL ACCOUNT CARD WITH ONE-CLICK COPY
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.5.dp, Color(0xFF0D9488))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedBank,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )

                        // Countdown Timer Pill
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFFEF2F2)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = null,
                                    tint = Color(0xFFDC2626),
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "23:59:40",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFDC2626)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF1F5F9))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = virtualAccountNumber,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A),
                            letterSpacing = 1.sp
                        )

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isCopied) Color(0xFF10B981) else Color(0xFF0F172A),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { isCopied = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isCopied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isCopied) "Tersalin!" else "Salin",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // SIMULATE PAYMENT BUTTON
            Button(
                onClick = onPaymentSuccess,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF0F172A),
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Konfirmasi Pembayaran Escrow (Simulasi)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun InvoiceRow(
    label: String,
    value: String,
    valueColor: Color = Color(0xFF0F172A)
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 12.sp, color = Color(0xFF64748B))
        Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = valueColor)
    }
}

// ============================================================================
// PREVIEW
// ============================================================================
@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun DistributorCatalogScreenPreview() {
    DistributorCatalogScreen()
}
