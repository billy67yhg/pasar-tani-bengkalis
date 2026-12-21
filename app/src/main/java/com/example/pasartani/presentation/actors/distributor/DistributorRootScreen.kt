package com.example.pasartani.presentation.actors.distributor

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.pasartani.R

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pasartani.core.di.RepositoryModule
import com.example.pasartani.core.qr.PasarTaniQrCodec
import com.example.pasartani.core.qr.RealQrCodeView
import com.example.pasartani.data.repository.B2BCommodityFirestore
import com.example.pasartani.data.repository.B2BOrderFirestore
import com.example.pasartani.data.repository.effectiveStage
import com.example.pasartani.data.repository.formatTrackingTime
import com.example.pasartani.data.repository.parsedTrackingTimeline
import com.example.pasartani.data.repository.resolvedTrackingNumber
import com.example.pasartani.data.repository.statusDescription
import com.example.pasartani.data.repository.statusLabel
import com.example.pasartani.presentation.actors.components.ModernConnectedStepper
import com.example.pasartani.presentation.actors.components.ModernSearchBar
import com.example.pasartani.presentation.actors.components.ModernStatusPill
import com.example.pasartani.presentation.actors.components.ModernTrackingTimelineCard
import com.example.pasartani.presentation.actors.theme.DistributorBorder
import com.example.pasartani.presentation.actors.theme.DistributorContainer
import com.example.pasartani.presentation.actors.theme.DistributorDark
import com.example.pasartani.presentation.actors.theme.DistributorPrimary
import com.example.pasartani.presentation.actors.theme.DistributorSurface
import com.example.pasartani.presentation.actors.theme.OceanTealGradient
import com.example.pasartani.presentation.theme.PureWhite
import com.example.pasartani.domain.model.UserModel
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DistributorRootScreen(
    currentUser: UserModel? = null,
    onLogout: () -> Unit = {}
) {
    val b2bRepo = remember { RepositoryModule.b2bRepository }
    val coroutineScope = rememberCoroutineScope()

    // 0: Beranda/Katalog, 1: Negosiasi, 2: Escrow, 3: Tiket QR, 4: Profil
    var selectedBottomTab by remember { mutableIntStateOf(0) }

    // State Real-Time Firestore
    var commodityList by remember { mutableStateOf<List<B2BCommodityFirestore>>(emptyList()) }
    var orderList by remember { mutableStateOf<List<B2BOrderFirestore>>(emptyList()) }

    // State transaksi aktif yang sedang dinego
    var activeCommodityName by remember { mutableStateOf("Ubi Kayu / Singkong Gajah") }
    var activePricePerKg by remember { mutableStateOf(1400L) }
    var activeVolumeKg by remember { mutableStateOf(5000) }
    var activePaymentTerm by remember { mutableStateOf("ESCROW_INSTANT") }
    var activeFarmerName by remember { mutableStateOf("Pak H. Mahmud Syukri (Poktan Bantan)") }
    var activePickupPoint by remember { mutableStateOf("Dermaga Ro-Ro Air Putih, Bengkalis") }
    var activeOrderId by remember { mutableStateOf("") }
    var isEscrowPaid by remember { mutableStateOf(false) }
    var currentPlatformFeePercent by remember { androidx.compose.runtime.mutableDoubleStateOf(3.5) }

    // Sinkronisasi Real-Time dengan Cloud Firestore
    LaunchedEffect(Unit) {
        launch {
            b2bRepo.observeCommodities().collect { list ->
                commodityList = list
            }
        }
        launch {
            b2bRepo.observePlatformFee().collect { fee ->
                currentPlatformFeePercent = fee
            }
        }
        launch {
            b2bRepo.observeOrders().collect { list ->
                orderList = list
                val activeOrd = list.firstOrNull()
                if (activeOrd != null && activeOrderId.isBlank()) {
                    activeOrderId = activeOrd.id
                    activeCommodityName = activeOrd.commodityName
                    activePricePerKg = activeOrd.pricePerKg
                    activeVolumeKg = activeOrd.volumeKg
                    activeFarmerName = activeOrd.sellerName
                    activePickupPoint = activeOrd.pickupPoint
                    isEscrowPaid = activeOrd.escrowStatus == "DANA_ESCROW_TERKUNCI"
                }
            }
        }
    }

    val currencyFormat = remember {
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
            maximumFractionDigits = 0
        }
    }

    Scaffold(
        topBar = {
            // Taskbar / App Bar Modern Sederhana (Clean Minimalist Surface)
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFCCFBF1))
                                .border(1.dp, Color(0xFF99F6E4), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_app_logo),
                                contentDescription = "Logo",
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Pasar Tani Bengkalis",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1E293B)
                                )
                            }
                            val companyName = currentUser?.distributorProfile?.companyName?.ifBlank { null }
                                ?: currentUser?.fullName?.ifBlank { null }
                                ?: "Distributor Grosir"
                            Text(
                                text = "🏢 Distributor Grosir • $companyName",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhite),
                modifier = Modifier.border(1.dp, Color(0xFFF1F5F9))
            )
        },
        bottomBar = {
            // Taskbar Bawah Modern Sederhana (Material 3 Minimalist)
            NavigationBar(
                containerColor = PureWhite,
                tonalElevation = 0.dp,
                modifier = Modifier.border(1.dp, Color(0xFFF1F5F9))
            ) {
                val navItems = listOf(
                    Triple(0, Icons.Default.Home, "Beranda"),
                    Triple(1, Icons.Default.Handshake, "Negosiasi"),
                    Triple(2, Icons.Default.AccountBalance, "Escrow"),
                    Triple(3, Icons.Default.LocalShipping, "Lacak & QR"),
                    Triple(4, Icons.Default.Business, "Profil")
                )

                navItems.forEach { (index, icon, label) ->
                    val selected = selectedBottomTab == index
                    NavigationBarItem(
                        selected = selected,
                        onClick = { selectedBottomTab = index },
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                modifier = Modifier.size(22.dp)
                            )
                        },
                        label = {
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = DistributorPrimary,
                            selectedTextColor = DistributorPrimary,
                            unselectedIconColor = Color(0xFF94A3B8),
                            unselectedTextColor = Color(0xFF94A3B8),
                            indicatorColor = Color(0xFFCCFBF1)
                        )
                    )
                }
            }
        },
        containerColor = DistributorSurface
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            val activeSelectedOrder = orderList.firstOrNull { it.id == activeOrderId } ?: orderList.firstOrNull()

            Crossfade(
                targetState = selectedBottomTab,
                animationSpec = tween(durationMillis = 180),
                label = "distributor_tab_transition"
            ) { targetTab ->
                when (targetTab) {
                0 -> DistributorKatalogView(
                    products = commodityList,
                    currencyFormat = currencyFormat,
                    onSelectProductForNego = { product ->
                        activeCommodityName = product.name
                        activePricePerKg = product.pricePerKg
                        activeVolumeKg = product.stockKg.coerceAtLeast(1000)
                        activeFarmerName = product.farmerName
                        activePickupPoint = product.pickupPoint
                        selectedBottomTab = 1
                    }
                )
                1 -> DistributorNegoView(
                    commodityName = activeCommodityName,
                    pricePerKg = activePricePerKg,
                    volumeKg = activeVolumeKg,
                    farmerName = activeFarmerName,
                    pickupPoint = activePickupPoint,
                    selectedPaymentTerm = activePaymentTerm,
                    onPaymentTermChange = { activePaymentTerm = it },
                    currencyFormat = currencyFormat,
                    onVolumeChange = { activeVolumeKg = it },
                    onPriceChange = { activePricePerKg = it },
                    onSubmitNego = {
                        val gross = activeVolumeKg.toLong() * activePricePerKg
                        val feeRate = currentPlatformFeePercent / 100.0
                        val fee = (gross * feeRate).toLong()
                        val net = gross - fee
                        val defaultDest = currentUser?.distributorProfile?.officeAddress?.ifBlank { null }
                            ?: "Gudang Distribusi Utama (Duri / Pekanbaru)"

                        coroutineScope.launch {
                            val result = b2bRepo.createOrder(
                                B2BOrderFirestore(
                                    commodityName = activeCommodityName,
                                    buyerName = currentUser?.distributorProfile?.companyName?.ifBlank { null }
                                        ?: currentUser?.fullName?.ifBlank { null }
                                        ?: "Distributor Grosir",
                                    buyerPhone = currentUser?.phoneNumber ?: "081276543210",
                                    sellerName = activeFarmerName,
                                    volumeKg = activeVolumeKg,
                                    pricePerKg = activePricePerKg,
                                    grossTotal = gross,
                                    feePercent = currentPlatformFeePercent,
                                    feeAmount = fee,
                                    netFarmerAmount = net,
                                    pickupPoint = activePickupPoint,
                                    deliveryDestination = defaultDest,
                                    orderStatus = "PENDING",
                                    escrowStatus = "MENUNGGU_TRANSFER",
                                    paymentTerm = activePaymentTerm
                                )
                            )
                            result.onSuccess { newId ->
                                activeOrderId = newId
                                selectedBottomTab = 3
                            }
                        }
                    }
                )
                2 -> DistributorEscrowView(
                    orders = orderList,
                    activeOrder = activeSelectedOrder,
                    onSelectOrder = { ordId -> activeOrderId = ordId },
                    currencyFormat = currencyFormat,
                    onPayEscrow = { ordId, dest, driver, plate ->
                        isEscrowPaid = true
                        if (ordId.isNotBlank()) {
                            coroutineScope.launch {
                                b2bRepo.payEscrow(
                                    orderId = ordId,
                                    deliveryDestination = dest,
                                    driverName = driver,
                                    vehiclePlate = plate
                                )
                            }
                        }
                        selectedBottomTab = 3
                    },
                    onOpenTracking = { selectedBottomTab = 3 }
                )
                3 -> DistributorTiketQRView(
                    orders = orderList,
                    order = activeSelectedOrder,
                    onSelectOrder = { ordId -> activeOrderId = ordId },
                    onOpenEscrow = { selectedBottomTab = 2 },
                    onConfirmQualityReceived = { ordId, actualTonnage, grade, rating, notes ->
                        if (ordId.isNotBlank()) {
                            coroutineScope.launch {
                                b2bRepo.confirmOrderQuality(ordId, actualTonnage, grade, rating, notes)
                            }
                        }
                    },
                    onRaiseDispute = { ordId, reason ->
                        if (ordId.isNotBlank()) {
                            coroutineScope.launch {
                                b2bRepo.raiseDispute(ordId, reason)
                            }
                        }
                    }
                )
                4 -> DistributorProfileView(currentUser = currentUser, onLogout = onLogout)
            }
            }
        }
    }
}

// ============================================================================
// 1. KATALOG & PENCARIAN PER KECAMATAN (TERHUBUNG FIRESTORE)
// ============================================================================
@Composable
fun DistributorKatalogView(
    products: List<B2BCommodityFirestore>,
    currencyFormat: NumberFormat,
    onSelectProductForNego: (B2BCommodityFirestore) -> Unit
) {
    var selectedKecamatan by remember { mutableStateOf("Semua") }
    var selectedCategory by remember { mutableStateOf("Semua") }
    var searchQuery by remember { mutableStateOf("") }

    val kecamatanList = remember { listOf("Semua", "Bantan", "Mandau", "Pinggir", "Siak Kecil", "Rupat") }
    val categoryList = remember { listOf("Semua", "Buah-Buahan", "Umbi & Palawija", "Perkebunan", "Sayuran", "Hasil Hutan & Madu") }
    val totalAvailableTons = remember(products) { products.sumOf { it.stockKg } / 1000.0 }

    val filteredProducts = remember(products, selectedKecamatan, selectedCategory, searchQuery) {
        products.filter { item ->
            val matchesKec = selectedKecamatan == "Semua" || item.district.contains(selectedKecamatan, ignoreCase = true) || item.pickupPoint.contains(selectedKecamatan, ignoreCase = true)
            val matchesCat = selectedCategory == "Semua" || item.category == selectedCategory
            val matchesQuery = searchQuery.isBlank() ||
                item.name.contains(searchQuery, ignoreCase = true) ||
                item.farmerName.contains(searchQuery, ignoreCase = true) ||
                item.district.contains(searchQuery, ignoreCase = true) ||
                item.category.contains(searchQuery, ignoreCase = true)
            matchesKec && matchesCat && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp)
    ) {
        // Hero Banner Pasar Grosir Bengkalis (Ocean Teal Gradient)
        item(key = "katalog_hero_banner") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(brush = OceanTealGradient)
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PureWhite.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = "🌾 PASAR GROSIR LANGSUNG PETANI",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "Katalog Komoditas Bengkalis",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PureWhite
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = PureWhite.copy(alpha = 0.16f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                Text("Komoditas Aktif", fontSize = 10.sp, color = Color(0xFFCCFBF1))
                                Text("${products.size} Produk", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = PureWhite)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = PureWhite.copy(alpha = 0.16f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                Text("Total Pasokan", fontSize = 10.sp, color = Color(0xFFCCFBF1))
                                Text("%.1f Ton".format(totalAvailableTons), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFFDE68A))
                            }
                        }
                    }
                }
            }
        }

        // Search Bar Modern
        item(key = "katalog_search") {
            ModernSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Cari komoditas, petani, atau kecamatan...",
                accentColor = DistributorPrimary
            )
        }

        // Filter Bar 1: Kategori Produk
        item(key = "katalog_categories") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(text = "KATEGORI HASIL BUMI", fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp, color = Color(0xFF64748B))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categoryList.forEach { cat ->
                        val isSelected = selectedCategory == cat
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) DistributorPrimary else PureWhite,
                            shadowElevation = if (isSelected) 2.dp else 0.dp,
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) DistributorPrimary else DistributorBorder),
                            modifier = Modifier.clickable { selectedCategory = cat }
                        ) {
                            Text(
                                text = cat,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) PureWhite else Color(0xFF475569),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        // Filter Bar 2: Kecamatan di Bengkalis
        item(key = "katalog_kecamatan") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(text = "WILAYAH KECAMATAN", fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp, color = Color(0xFF64748B))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    kecamatanList.forEach { kec ->
                        val isSelected = selectedKecamatan == kec
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) DistributorDark else PureWhite,
                            shadowElevation = if (isSelected) 2.dp else 0.dp,
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) DistributorDark else DistributorBorder),
                            modifier = Modifier.clickable { selectedKecamatan = kec }
                        ) {
                            Text(
                                text = "📍 $kec",
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) PureWhite else Color(0xFF475569),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // List Produk Cards (Modern Marketplace Style)
        if (filteredProducts.isEmpty()) {
            item(key = "katalog_empty") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DistributorBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text("Tidak ditemukan komoditas untuk filter yang dipilih.", color = Color.Gray, fontSize = 12.sp)
                    }
                }
            }
        } else {
            items(items = filteredProducts, key = { it.id }) { item ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DistributorBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Top Row: Foto Produk 84dp + Judul, Petani, Badges
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFF1F5F9))
                                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (item.imageUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = ImageRequest.Builder(LocalContext.current)
                                            .data(item.imageUrl)
                                            .crossfade(true)
                                            .build(),
                                        contentDescription = item.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text(
                                        text = when (item.category) {
                                            "Buah-Buahan" -> "🍍"
                                            "Umbi & Palawija" -> "🥔"
                                            "Perkebunan" -> "🌴"
                                            "Sayuran" -> "🌶️"
                                            "Hasil Hutan & Madu" -> "🍯"
                                            else -> "🌾"
                                        },
                                        fontSize = 32.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFCCFBF1)) {
                                        Text(
                                            text = item.category,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DistributorPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                    Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFFEF3C7)) {
                                        Text(
                                            text = item.grade,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFB45309),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = item.name,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF0F172A),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "🌾 ${item.farmerName}",
                                    fontSize = 11.sp,
                                    color = Color(0xFF475569),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "📍 ${item.pickupPoint} • Kec. ${item.district}",
                                    fontSize = 10.sp,
                                    color = Color(0xFF64748B),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Mid Strip: Harga Grosir + Stok & MOQ Proporsional
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF0FDFA),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCCFBF1)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(text = "Harga Grosir", fontSize = 9.sp, color = Color(0xFF0F766E), fontWeight = FontWeight.Medium)
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text(
                                            text = currencyFormat.format(item.pricePerKg),
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = DistributorDark
                                        )
                                        Text(
                                            text = " / Kg",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF64748B),
                                            modifier = Modifier.padding(bottom = 1.dp)
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Stok: ${item.stockKg} Kg",
                                        fontSize = 12.sp,
                                        color = Color(0xFF0F172A),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Min. Order: ${item.minOrderKg} Kg",
                                        fontSize = 10.sp,
                                        color = Color(0xFFD97706),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Bottom Actions: Nego + Beli Grosir + WA Icon Button (Anti-Sempit!)
                        val context = LocalContext.current
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onSelectProductForNego(item) },
                                colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = DistributorPrimary),
                                border = androidx.compose.foundation.BorderStroke(1.dp, DistributorPrimary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).height(42.dp)
                            ) {
                                Text("Nego", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { onSelectProductForNego(item) },
                                colors = ButtonDefaults.buttonColors(containerColor = DistributorPrimary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1.3f).height(42.dp)
                            ) {
                                Text("Beli Grosir", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PureWhite)
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF16A34A),
                                modifier = Modifier
                                    .size(42.dp)
                                    .clickable {
                                        val clean = item.farmerPhone.replace(Regex("[^0-9]"), "")
                                        val targetPhone = if (clean.startsWith("0")) "62" + clean.substring(1) else clean
                                        val url = "https://api.whatsapp.com/send?phone=$targetPhone&text=${Uri.encode("Halo Pak ${item.farmerName}, saya distributor tertarik dengan komoditas ${item.name} (${item.stockKg} Kg) di Pasar Tani Bengkalis.")}"
                                        try {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                        } catch (_: Exception) {}
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Phone,
                                        contentDescription = "Hubungi WhatsApp",
                                        tint = PureWhite,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// 2. FORM NEGOSIASI PARTAI BESAR (SIMPAN KE FIRESTORE)
// ============================================================================
@Composable
fun DistributorNegoView(
    commodityName: String,
    pricePerKg: Long,
    volumeKg: Int,
    farmerName: String,
    pickupPoint: String,
    selectedPaymentTerm: String = "ESCROW_INSTANT",
    onPaymentTermChange: (String) -> Unit = {},
    currencyFormat: NumberFormat,
    onVolumeChange: (Int) -> Unit,
    onPriceChange: (Long) -> Unit,
    onSubmitNego: () -> Unit
) {
    var volumeInput by remember(volumeKg) { mutableStateOf(volumeKg.toString()) }
    var priceInput by remember(pricePerKg) { mutableStateOf(pricePerKg.toString()) }

    val currentGross = (volumeInput.toIntOrNull() ?: 0).toLong() * (priceInput.toLongOrNull() ?: 0L)
    val feeEst = (currentGross * 0.035).toLong()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(text = "Pengajuan Tawar-Menawar Partai Besar (B2B)", fontSize = 16.sp, fontWeight = FontWeight.Bold)

        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = androidx.compose.foundation.BorderStroke(1.dp, DistributorBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(text = "Komoditas: $commodityName", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(text = "Penjual: $farmerName", fontSize = 12.sp, color = Color.Gray)
                Text(text = "Titik Muat: $pickupPoint", fontSize = 12.sp, color = Color.Gray)

                OutlinedTextField(
                    value = volumeInput,
                    onValueChange = {
                        volumeInput = it
                        onVolumeChange(it.toIntOrNull() ?: 0)
                    },
                    label = { Text("Volume yang Dibeli (Kg)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = priceInput,
                    onValueChange = {
                        priceInput = it
                        onPriceChange(it.toLongOrNull() ?: 0L)
                    },
                    label = { Text("Tawaran Harga per Kg (Rp)") },
                    modifier = Modifier.fillMaxWidth()
                )

                // Skema Pembayaran B2B (Slide 5 & 7 Studi Kelayakan)
                Text(text = "Skema Pembayaran Transaksi:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isEscrow = selectedPaymentTerm == "ESCROW_INSTANT"
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isEscrow) Color(0xFFCCFBF1) else Color(0xFFF1F5F9),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isEscrow) DistributorPrimary else Color.Transparent),
                        modifier = Modifier.weight(1f).clickable { onPaymentTermChange("ESCROW_INSTANT") }
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("🏦 Escrow Rekber", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isEscrow) DistributorPrimary else Color.DarkGray)
                            Text("BRK Syariah Terkunci", fontSize = 9.sp, color = Color.Gray)
                        }
                    }

                    val isTop = selectedPaymentTerm == "TOP_14_DAYS"
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isTop) Color(0xFFFEF3C7) else Color(0xFFF1F5F9),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isTop) Color(0xFFD97706) else Color.Transparent),
                        modifier = Modifier.weight(1f).clickable { onPaymentTermChange("TOP_14_DAYS") }
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("📄 TOP 14 Hari", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isTop) Color(0xFFD97706) else Color.DarkGray)
                            Text("Invoice Korporasi", fontSize = 9.sp, color = Color.Gray)
                        }
                    }
                }

                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF86EFAC)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "Total Kontrak:", fontSize = 12.sp, color = Color.Gray)
                            Text(text = currencyFormat.format(currentGross), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "Fee Platform (3.5%):", fontSize = 11.sp, color = Color.Gray)
                            Text(text = currencyFormat.format(feeEst), fontSize = 11.sp, color = Color(0xFF15803D))
                        }
                    }
                }

                Button(
                    onClick = onSubmitNego,
                    colors = ButtonDefaults.buttonColors(containerColor = DistributorPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text(text = "Kirim Penawaran Nego ke Petani", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PureWhite)
                }
            }
        }
    }
}

// ============================================================================
// 3. REKENING BERSAMA (ESCROW PAYMENT TO FIRESTORE)
// ============================================================================
@Composable
fun DistributorEscrowView(
    orders: List<B2BOrderFirestore> = emptyList(),
    activeOrder: B2BOrderFirestore?,
    onSelectOrder: (String) -> Unit = {},
    currencyFormat: NumberFormat,
    onPayEscrow: (orderId: String, destination: String, driverName: String, vehiclePlate: String) -> Unit,
    onOpenTracking: () -> Unit = {}
) {
    val stage = activeOrder?.effectiveStage() ?: 1
    val isPaid = activeOrder?.escrowStatus == "DANA_ESCROW_TERKUNCI" || activeOrder?.escrowStatus == "SELESAI_DANA_CAIR" || stage >= 3
    val totalTagihan = activeOrder?.grossTotal ?: 0L

    var destinationInput by remember(activeOrder?.id) {
        mutableStateOf(activeOrder?.deliveryDestination ?: "Gudang Distribusi Utama (Duri / Pekanbaru)")
    }
    var driverInput by remember(activeOrder?.id) {
        mutableStateOf(activeOrder?.driverName ?: "Budi Santoso (Ekspedisi Lintas Riau)")
    }
    var plateInput by remember(activeOrder?.id) {
        mutableStateOf(activeOrder?.vehiclePlate ?: "BM 8492 AD (Colt Diesel 8T)")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column {
            Text(text = "Pembayaran Rekening Bersama (Escrow)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(text = "Dana ditahan aman oleh Bank Riau Kepri Syariah hingga barang diterima", fontSize = 11.sp, color = Color.Gray)
        }

        // Pemilih Pesanan Aktif
        if (orders.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                orders.forEach { ord ->
                    val isSel = ord.id == activeOrder?.id
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSel) DistributorPrimary else PureWhite,
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isSel) DistributorPrimary else DistributorBorder),
                        modifier = Modifier.clickable { onSelectOrder(ord.id) }
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = "${ord.orderNumber} • ${ord.commodityName}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) PureWhite else Color(0xFF0F172A)
                            )
                            Text(
                                text = ord.statusLabel(),
                                fontSize = 9.sp,
                                color = if (isSel) Color(0xFFCCFBF1) else Color.Gray
                            )
                        }
                    }
                }
            }
        }

        if (activeOrder == null) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text("Belum ada pesanan aktif. Silakan pilih komoditas di Beranda.", fontSize = 12.sp, color = Color.Gray)
                }
            }
        } else {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = androidx.compose.foundation.BorderStroke(1.dp, DistributorBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = when {
                                activeOrder.orderStatus == "REJECTED" -> Color(0xFFFEE2E2)
                                isPaid -> Color(0xFFDCFCE7)
                                stage == 1 -> Color(0xFFFEF3C7)
                                else -> Color(0xFFE0F2FE)
                            }
                        ) {
                            Text(
                                text = when {
                                    activeOrder.orderStatus == "REJECTED" -> "PESANAN DITOLAK"
                                    activeOrder.escrowStatus == "SELESAI_DANA_CAIR" -> "SELESAI & DANA DIRILIS"
                                    isPaid -> "DANA AMAN DI ESCROW"
                                    stage == 1 -> "MENUNGGU PERSETUJUAN PETANI"
                                    else -> "SIAP PEMBAYARAN ESCROW"
                                },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    activeOrder.orderStatus == "REJECTED" -> Color.Red
                                    isPaid -> Color(0xFF15803D)
                                    stage == 1 -> Color(0xFFB45309)
                                    else -> Color(0xFF0369A1)
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(text = activeOrder.orderNumber, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    }

                    Text(text = "${activeOrder.commodityName} (${activeOrder.volumeKg} Kg)", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Penjual: ${activeOrder.sellerName}", fontSize = 12.sp, color = Color.Gray)

                    Text(text = "Total Tagihan Kontrak", fontSize = 12.sp, color = Color.Gray)
                    Text(text = currencyFormat.format(totalTagihan), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = DistributorDark)

                    HorizontalDivider()

                    Text(text = "Virtual Account Bank Riau Kepri Syariah", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF1F5F9),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "8214 0812 7654 3210",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    if (!isPaid && stage == 2) {
                        HorizontalDivider()
                        Text(text = "Data Pengantaran & Armada Penjemput:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = destinationInput,
                            onValueChange = { destinationInput = it },
                            label = { Text("Alamat Gudang Tujuan Pengantaran") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = driverInput,
                            onValueChange = { driverInput = it },
                            label = { Text("Nama Sopir / Ekspedisi") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = plateInput,
                            onValueChange = { plateInput = it },
                            label = { Text("Plat Nomor & Tipe Truk") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (stage == 1 && activeOrder.orderStatus == "PENDING") {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFFFFBEB),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDE68A)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "⏳ Menunggu konfirmasi dari Petani. Tombol bayar Escrow akan aktif otomatis begitu Petani menyetujui pesanan Anda.",
                                fontSize = 11.sp,
                                color = Color(0xFFB45309),
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (isPaid || stage == 1) {
                                onOpenTracking()
                            } else {
                                onPayEscrow(activeOrder.id, destinationInput, driverInput, plateInput)
                            }
                        },
                        enabled = activeOrder.orderStatus != "REJECTED",
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isPaid) Color(0xFF15803D) else if (stage == 1) Color(0xFF0369A1) else DistributorPrimary
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(
                            text = when {
                                isPaid -> "✓ Dana Terkunci Aman • Lacak Pengiriman ➔"
                                stage == 1 -> "Pantau Status Konfirmasi Petani ➔"
                                else -> "Konfirmasi Bayar ke Escrow BRK Syariah"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = PureWhite
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================
// 4. LACAK PENGIRIMAN REAL-TIME, TIKET QR & KONFIRMASI TERIMA BARANG
// ============================================================================
@Composable
fun DistributorTiketQRView(
    orders: List<B2BOrderFirestore> = emptyList(),
    order: B2BOrderFirestore?,
    onSelectOrder: (String) -> Unit = {},
    onOpenEscrow: () -> Unit = {},
    onConfirmQualityReceived: (orderId: String, actualTonnage: Int, grade: String, rating: Int, notes: String) -> Unit,
    onRaiseDispute: (orderId: String, reason: String) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val currentStage = order?.effectiveStage() ?: 1
    var isConfirmed by remember(order?.id, order?.orderStatus) {
        mutableStateOf(order?.orderStatus == "DELIVERED" || order?.orderStatus == "RELEASED")
    }
    var actualTonnageInput by remember(order?.id, order?.volumeKg) {
        mutableStateOf((order?.actualTonnageKg ?: order?.volumeKg ?: 5000).toString())
    }
    var selectedGrade by remember(order?.id) {
        mutableStateOf(order?.qualityGrade?.ifBlank { null } ?: "Grade A (Super / Ekspor)")
    }
    var ratingStars by remember(order?.id) {
        mutableIntStateOf(if (order?.qualityRating != null && order.qualityRating > 0) order.qualityRating else 5)
    }
    var inspectionNotes by remember(order?.id) {
        mutableStateOf(order?.notes?.ifBlank { null } ?: "Muatan diterima lengkap di gudang sesuai standar mutu.")
    }
    var isChecklistAccepted by remember(order?.id) { mutableStateOf(true) }

    var showDisputeDialog by remember { mutableStateOf(false) }
    var disputeReasonInput by remember { mutableStateOf("") }
    var disputeSuccessAlert by remember { mutableStateOf(false) }

    val timeline = remember(order) {
        order?.parsedTrackingTimeline() ?: emptyList()
    }

    fun openWhatsApp(phone: String, text: String) {
        val clean = phone.replace(Regex("[^0-9]"), "")
        val target = if (clean.startsWith("0")) "62" + clean.substring(1) else clean
        val url = "https://api.whatsapp.com/send?phone=$target&text=${Uri.encode(text)}"
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
            try {
                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")))
            } catch (_: Exception) {}
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column {
            Text(text = "Lacak Pengiriman, Tiket QR & Cek Mutu", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(text = "Pantau posisi armada pengantaran & konfirmasi penerimaan barang", fontSize = 11.sp, color = Color.Gray)
        }

        // Pemilih Pesanan Aktif
        if (orders.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                orders.forEach { item ->
                    val isSel = item.id == order?.id
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSel) DistributorPrimary else PureWhite,
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isSel) DistributorPrimary else DistributorBorder),
                        modifier = Modifier.clickable { onSelectOrder(item.id) }
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = "${item.resolvedTrackingNumber()} • ${item.commodityName}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) PureWhite else Color(0xFF0F172A)
                            )
                            Text(
                                text = item.statusLabel(),
                                fontSize = 9.sp,
                                color = if (isSel) Color(0xFFCCFBF1) else Color.Gray
                            )
                        }
                    }
                }
            }
        }

        if (order == null) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text("Belum ada pengiriman aktif untuk dilacak.", fontSize = 12.sp, color = Color.Gray)
                }
            }
        } else {
            // 1. KARTU UTAMA STATUS PENGIRIMAN & STEPPER 6 TAHAP
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, if (currentStage == 5) Color(0xFF2563EB) else DistributorPrimary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Resi: ${order.resolvedTrackingNumber()}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "PO: ${order.orderNumber} • ${order.volumeKg} Kg",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = when {
                                order.orderStatus == "DISPUTED" || order.orderStatus == "REJECTED" -> Color(0xFFFEE2E2)
                                currentStage == 5 -> Color(0xFFDBEAFE)
                                currentStage >= 6 -> Color(0xFFDCFCE7)
                                else -> Color(0xFFFEF3C7)
                            }
                        ) {
                            Text(
                                text = order.statusLabel(),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    order.orderStatus == "DISPUTED" || order.orderStatus == "REJECTED" -> Color.Red
                                    currentStage == 5 -> Color(0xFF1D4ED8)
                                    currentStage >= 6 -> Color(0xFF15803D)
                                    else -> Color(0xFFB45309)
                                },
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(text = order.commodityName, fontSize = 16.sp, fontWeight = FontWeight.Bold)

                    // 6-Step Connected Stepper (Garis Progres Terhubung!)
                    ModernConnectedStepper(
                        milestones = listOf(
                            1 to "Nego",
                            2 to "Escrow",
                            3 to "Kemas",
                            4 to "Muat",
                            5 to "Diantar",
                            6 to "Sampai"
                        ),
                        currentStage = currentStage,
                        activeColor = if (currentStage == 5) Color(0xFF2563EB) else Color(0xFFF59E0B),
                        completedColor = DistributorPrimary
                    )

                    // Box Posisi Terkini & Armada
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (currentStage == 5) Color(0xFFEFF6FF) else Color(0xFFF8FAFC),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (currentStage == 5) Color(0xFFBFDBFE) else Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "🚚 Status Terkini: ${order.statusDescription()}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (currentStage == 5) Color(0xFF1E3A8A) else Color(0xFF0F172A)
                            )
                            Text(text = "📍 Asal Muat: ${order.pickupPoint}", fontSize = 11.sp, color = Color.DarkGray)
                            Text(text = "🏁 Tujuan Kirim: ${order.deliveryDestination}", fontSize = 11.sp, color = Color.DarkGray)
                            Text(text = "🚛 Armada: ${order.vehiclePlate} • Sopir: ${order.driverName}", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = DistributorDark)
                        }
                    }

                    if (currentStage == 2) {
                        Button(
                            onClick = onOpenEscrow,
                            colors = ButtonDefaults.buttonColors(containerColor = DistributorPrimary),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Lanjut Bayar Rekening Bersama Escrow ➔", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PureWhite)
                        }
                    }

                    // Tombol Hubungi Petani via WA
                    Button(
                        onClick = {
                            openWhatsApp(
                                order.sellerPhone,
                                "Halo Bapak/Ibu ${order.sellerName}, saya dari ${order.buyerName} memantau pengiriman pesanan ${order.orderNumber} (${order.resolvedTrackingNumber()})."
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.Phone, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Hubungi Petani / Koordinasi Pengiriman (WA)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PureWhite)
                    }
                }
            }

            // 2. KARTU TIKET QR & PIN PENJEMPUTAN (AKTIF SAAT TAHAP 3 & 4 SEBELUM BERANGKAT)
            if (currentStage in 3..4) {
                val qrPayload = remember(order.id, order.orderNumber, order.pickupPin) {
                    PasarTaniQrCodec.buildPayload(
                        orderId = order.id,
                        orderNumber = order.orderNumber,
                        trackingNumber = order.resolvedTrackingNumber(),
                        pickupPin = order.pickupPin
                    )
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DistributorBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFFCCFBF1)
                        ) {
                            Text(
                                text = "TIKET QR RESMI • ${order.orderNumber}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = DistributorDark,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }

                        Text(text = "Tiket QR & PIN Serah Terima Armada", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Arahkan kamera pemindai di aplikasi Petani ke QR Code asli ini (atau screenshot untuk dikirim ke sopir truk) saat muatan naik di ${order.pickupPoint}.",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )

                        RealQrCodeView(
                            payload = qrPayload,
                            size = 185.dp,
                            borderColor = DistributorPrimary
                        )

                        Text(
                            text = "PIN CADANGAN: ${order.pickupPin}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            color = DistributorPrimary
                        )
                        Text(
                            text = "Gunakan PIN 6-digit di atas apabila kamera pengemudi/petani terkendala cahaya di lapangan.",
                            fontSize = 10.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // 3. KARTU KONFIRMASI BARANG TIBA & CEK MUTU (AKTIF SAAT DALAM PENGANTARAN / TIBA)
            if (currentStage >= 5 && order.orderStatus != "REJECTED") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = androidx.compose.foundation.BorderStroke(1.dp, DistributorPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (currentStage >= 6) "✓ Berita Acara Penerimaan & Cek Mutu" else "📦 Konfirmasi Barang Tiba & Cek Mutu Gudang",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DistributorDark
                        )
                        Text(
                            text = if (currentStage >= 6)
                                "Muatan telah dikonfirmasi tiba di gudang penerima."
                            else
                                "Setelah armada pengantaran tiba di ${order.deliveryDestination}, periksa timbangan fisik & mutu sebelum menyelesaikan pengiriman.",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )

                        OutlinedTextField(
                            value = actualTonnageInput,
                            onValueChange = { actualTonnageInput = it },
                            enabled = !isConfirmed,
                            label = { Text("Tonase Aktual Timbangan Gudang (Kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(text = "Hasil Pengecekan Grade Mutu:", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("Grade A (Super / Ekspor)", "Grade B (Standar Pasar)", "Grade C (Olahan/Campuran)").forEach { gr ->
                                    val isSel = selectedGrade == gr
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSel) DistributorPrimary else Color.LightGray.copy(alpha = 0.3f),
                                        modifier = Modifier.clickable(enabled = !isConfirmed) { selectedGrade = gr }
                                    ) {
                                        Text(
                                            text = gr,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSel) PureWhite else Color.Black,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Rating Mutu Panen:", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            Row {
                                (1..5).forEach { star ->
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "$star Bintang",
                                        tint = if (star <= ratingStars) Color(0xFFF59E0B) else Color.LightGray,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clickable(enabled = !isConfirmed) { ratingStars = star }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = inspectionNotes,
                            onValueChange = { inspectionNotes = it },
                            enabled = !isConfirmed,
                            label = { Text("Catatan Penerimaan Gudang") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (!isConfirmed) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isChecklistAccepted = !isChecklistAccepted },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isChecklistAccepted,
                                    onCheckedChange = { isChecklistAccepted = it },
                                    colors = CheckboxDefaults.colors(checkedColor = DistributorPrimary)
                                )
                                Text(
                                    text = "Barang telah tiba di tujuan, ditimbang, dan sesuai kesepakatan",
                                    fontSize = 11.sp,
                                    color = Color.DarkGray
                                )
                            }
                        }

                        Button(
                            onClick = {
                                isConfirmed = true
                                val ton = actualTonnageInput.toIntOrNull() ?: order.volumeKg
                                onConfirmQualityReceived(order.id, ton, selectedGrade, ratingStars, inspectionNotes)
                            },
                            enabled = isChecklistAccepted && !isConfirmed && order.orderStatus != "DISPUTED",
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D47A1)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (isConfirmed) "✓ Barang Telah Diterima & Mutu Terkonfirmasi" else "Konfirmasi Barang Sampai & Selesaikan Pengiriman",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )
                        }

                        if (!isConfirmed && order.orderStatus != "DISPUTED") {
                            Button(
                                onClick = { showDisputeDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = Color.Red),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.Red),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = Color.Red, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "Ajukan Sengketa Mutu / Selisih Pengiriman", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 4. TIMELINE RIWAYAT PELACAKAN PENGIRIMAN (MODERN TIMELINE CARD)
            ModernTrackingTimelineCard(
                title = "Timeline Riwayat Pelacakan Pengiriman",
                timeline = timeline,
                accentColor = DistributorPrimary,
                accentDarkColor = DistributorDark,
                borderColor = DistributorBorder
            )
        }
    }

    // Modal Dialog Ajukan Sengketa
    if (showDisputeDialog && order != null) {
        AlertDialog(
            onDismissRequest = { showDisputeDialog = false },
            icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = Color.Red, modifier = Modifier.size(36.dp)) },
            title = { Text(text = "Pengajuan Sengketa (Dispute)", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Jelaskan permasalahan pengiriman, mutu, atau selisih tonase muatan. Admin Pemkab Bengkalis akan memediasi transaksi ini dan menahan dana escrow.",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    OutlinedTextField(
                        value = disputeReasonInput,
                        onValueChange = { disputeReasonInput = it },
                        label = { Text("Alasan Sengketa") },
                        placeholder = { Text("Contoh: Timbangan susut 800 Kg saat tiba di gudang") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (disputeReasonInput.isNotBlank()) {
                            onRaiseDispute(order.id, disputeReasonInput.trim())
                            showDisputeDialog = false
                            disputeSuccessAlert = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Kirim Klaim Sengketa", color = PureWhite)
                }
            },
            dismissButton = {
                Button(onClick = { showDisputeDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray)) {
                    Text("Batal", color = Color.Black)
                }
            }
        )
    }

    if (disputeSuccessAlert) {
        AlertDialog(
            onDismissRequest = { disputeSuccessAlert = false },
            icon = { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF15803D)) },
            title = { Text(text = "Klaim Sengketa Diterima", fontWeight = FontWeight.Bold) },
            text = { Text("Klaim sengketa telah diteruskan ke Auditor Escrow Admin Bengkalis untuk proses mediasi bersama.") },
            confirmButton = {
                Button(onClick = { disputeSuccessAlert = false }, colors = ButtonDefaults.buttonColors(containerColor = DistributorPrimary)) {
                    Text("Mengerti", color = PureWhite)
                }
            }
        )
    }
}

// ============================================================================
// 5. PROFIL DISTRIBUTOR
// ============================================================================
@Composable
fun DistributorProfileView(
    currentUser: UserModel? = null,
    onLogout: () -> Unit
) {
    val company = currentUser?.distributorProfile?.companyName?.ifBlank { null } ?: "Perusahaan Distributor"
    val pic = currentUser?.fullName?.ifBlank { null } ?: "Penanggung Jawab"
    val phone = currentUser?.phoneNumber?.ifBlank { null } ?: "-"
    val email = currentUser?.email?.ifBlank { null } ?: "-"
    val city = currentUser?.distributorProfile?.cityOrigin?.ifBlank { null } ?: "Pekanbaru / Dumai"
    val address = currentUser?.distributorProfile?.officeAddress?.ifBlank { null } ?: "Pergudangan / Kantor Distribusi"
    val nib = currentUser?.distributorProfile?.nib?.ifBlank { null } ?: "NIB Terdaftar (BAPENDA)"
    val status = currentUser?.verificationStatus?.name ?: "VERIFIED"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = androidx.compose.foundation.BorderStroke(1.dp, DistributorBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFCCFBF1)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Business, contentDescription = null, tint = DistributorPrimary, modifier = Modifier.size(38.dp))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = company, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(text = "Eksportir & Distributor Pangan ($city)", fontSize = 12.sp, color = DistributorPrimary, fontWeight = FontWeight.SemiBold)

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFDCFCE7),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text(text = "Status: $status (Terverifikasi)", fontSize = 11.sp, color = Color(0xFF15803D), fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
            }
        }

        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "PIC: $pic ($phone)", fontSize = 13.sp)
                Text(text = "Email Akun: $email", fontSize = 13.sp)
                Text(text = "Gudang / Kantor: $address", fontSize = 13.sp)
                Text(text = "Legalitas / NIB: $nib", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Button(
            onClick = onLogout,
            colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = Color.Red),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.Red),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Keluar / Logout Akun Distributor", fontWeight = FontWeight.Bold)
        }
    }
}
