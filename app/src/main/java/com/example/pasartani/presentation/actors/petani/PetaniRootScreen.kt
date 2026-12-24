package com.example.pasartani.presentation.actors.petani

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Phone
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pasartani.core.di.RepositoryModule
import com.example.pasartani.core.qr.LiveQrScannerDialog
import com.example.pasartani.core.qr.PasarTaniQrCodec
import com.example.pasartani.core.qr.QrParseResult
import com.example.pasartani.data.repository.B2BCommodityFirestore
import com.example.pasartani.data.repository.B2BOrderFirestore
import com.example.pasartani.data.repository.effectiveStage
import com.example.pasartani.data.repository.formatTrackingTime
import com.example.pasartani.data.repository.parsedTrackingTimeline
import com.example.pasartani.data.repository.resolvedTrackingNumber
import com.example.pasartani.data.repository.statusDescription
import com.example.pasartani.data.repository.statusLabel
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TrendingUp
import com.example.pasartani.presentation.actors.components.ModernConnectedStepper
import com.example.pasartani.presentation.actors.components.ModernMetricCard
import com.example.pasartani.presentation.actors.components.ModernQuickActionIcon
import com.example.pasartani.presentation.actors.components.ModernSearchBar
import com.example.pasartani.presentation.actors.components.ModernStatusPill
import com.example.pasartani.presentation.actors.components.ModernTrackingTimelineCard
import com.example.pasartani.presentation.actors.theme.EmeraldHeroGradient
import com.example.pasartani.presentation.actors.theme.EmeraldShimmerGradient
import com.example.pasartani.presentation.actors.theme.PetaniBorder
import com.example.pasartani.presentation.actors.theme.PetaniContainer
import com.example.pasartani.presentation.actors.theme.PetaniDark
import com.example.pasartani.presentation.actors.theme.PetaniLight
import com.example.pasartani.presentation.actors.theme.PetaniPrimary
import com.example.pasartani.presentation.actors.theme.PetaniSurface
import com.example.pasartani.presentation.theme.PureWhite
import kotlinx.coroutines.launch
import java.text.NumberFormat
import com.example.pasartani.domain.model.UserModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetaniRootScreen(
    currentUser: UserModel? = null,
    onLogout: () -> Unit = {}
) {
    val b2bRepo = remember { RepositoryModule.b2bRepository }
    val coroutineScope = rememberCoroutineScope()

    // 0: Beranda/Dashboard, 1: Kelola Komoditas, 2: Pesanan & Nego, 3: Dompet, 4: Profil, 5: Lacak & Pengiriman
    var currentSubScreen by remember { mutableIntStateOf(0) }
    var selectedTrackingOrderId by remember { mutableStateOf("") }

    // State Real-Time Firestore
    var commodityList by remember { mutableStateOf<List<B2BCommodityFirestore>>(emptyList()) }
    var orderList by remember { mutableStateOf<List<B2BOrderFirestore>>(emptyList()) }
    var isLoadingData by remember { mutableStateOf(true) }

    // Sinkronisasi Real-Time dengan Cloud Firestore
    LaunchedEffect(Unit) {
        launch {
            b2bRepo.observeCommodities().collect { list ->
                commodityList = list
                isLoadingData = false
            }
        }
        launch {
            b2bRepo.observeOrders().collect { list ->
                orderList = list
                if (selectedTrackingOrderId.isBlank()) {
                    val defaultOrd = list.firstOrNull { it.orderStatus != "RELEASED" && it.orderStatus != "REJECTED" }
                        ?: list.firstOrNull()
                    if (defaultOrd != null) {
                        selectedTrackingOrderId = defaultOrd.id
                    }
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
            // Taskbar / App Bar Modern Sederhana (Clean White Surface)
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFDCFCE7))
                                .border(1.dp, Color(0xFFBBF7D0), RoundedCornerShape(10.dp)),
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
                            val displayName = currentUser?.fullName?.ifBlank { null } ?: "Mitra Tani Bengkalis"
                            val displayKecamatan = currentUser?.poktanProfile?.kecamatan?.ifBlank { null } ?: "Bengkalis"
                            Text(
                                text = "🌾 Mitra Tani • $displayName ($displayKecamatan)",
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
                    Triple(1, Icons.Default.Agriculture, "Komoditas"),
                    Triple(2, Icons.Default.Receipt, "Pesanan"),
                    Triple(3, Icons.Default.Wallet, "Dompet"),
                    Triple(4, Icons.Default.Person, "Profil")
                )

                navItems.forEach { (index, icon, label) ->
                    val selected = currentSubScreen == index
                    NavigationBarItem(
                        selected = selected,
                        onClick = { currentSubScreen = index },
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
                            selectedIconColor = PetaniPrimary,
                            selectedTextColor = PetaniPrimary,
                            unselectedIconColor = Color(0xFF94A3B8),
                            unselectedTextColor = Color(0xFF94A3B8),
                            indicatorColor = Color(0xFFDCFCE7)
                        )
                    )
                }
            }
        },
        containerColor = PetaniSurface
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Crossfade(
                targetState = currentSubScreen,
                animationSpec = tween(durationMillis = 180),
                label = "petani_tab_transition"
            ) { targetScreen ->
                when (targetScreen) {
                0 -> PetaniDashboardView(
                    orders = orderList,
                    currencyFormat = currencyFormat,
                    onNavigateToTambah = { currentSubScreen = 1 },
                    onNavigateToPenjemputan = { ordId ->
                        if (ordId.isNotBlank()) selectedTrackingOrderId = ordId
                        currentSubScreen = 5
                    },
                    onNavigateToDompet = { currentSubScreen = 3 },
                    onNavigateToPesanan = { currentSubScreen = 2 }
                )
                1 -> PetaniKomoditasKategoriView(
                    commodities = commodityList,
                    currentUser = currentUser,
                    currencyFormat = currencyFormat,
                    onAddCommodity = { newProd -> b2bRepo.addCommodity(newProd).getOrThrow(); Unit },
                    onUpdateCommodity = { updatedProd -> b2bRepo.updateCommodity(updatedProd).getOrThrow() },
                    onUploadPhoto = { uri -> b2bRepo.uploadCommodityPhoto(uri) },
                    onDeleteCommodity = { prodId ->
                        coroutineScope.launch {
                            b2bRepo.deleteCommodity(prodId)
                        }
                    }
                )
                2 -> PetaniPesananView(
                    orders = orderList,
                    currencyFormat = currencyFormat,
                    onAcceptOrder = { ordId ->
                        selectedTrackingOrderId = ordId
                        coroutineScope.launch {
                            b2bRepo.acceptOrder(ordId)
                            currentSubScreen = 5
                        }
                    },
                    onRejectOrder = { ordId ->
                        coroutineScope.launch {
                            b2bRepo.rejectOrder(ordId)
                        }
                    },
                    onNavigateToPenjemputan = { ordId ->
                        if (ordId.isNotBlank()) selectedTrackingOrderId = ordId
                        currentSubScreen = 5
                    }
                )
                3 -> PetaniDompetView(
                    orders = orderList,
                    currentUser = currentUser,
                    currencyFormat = currencyFormat,
                    onRequestWithdrawal = { amount, bankInfo ->
                        coroutineScope.launch {
                            b2bRepo.requestWithdrawal(
                                farmerId = currentUser?.uid ?: "usr_poktan_bantan_01",
                                farmerName = currentUser?.fullName ?: "Mitra Tani Bengkalis",
                                amount = amount,
                                bankInfo = bankInfo
                            )
                        }
                    }
                )
                4 -> PetaniProfileView(currentUser = currentUser, onLogout = onLogout)
                5 -> {
                    val activeTrackOrd = orderList.firstOrNull { it.id == selectedTrackingOrderId }
                        ?: orderList.firstOrNull { it.orderStatus != "RELEASED" && it.orderStatus != "REJECTED" }
                        ?: orderList.firstOrNull()

                    PetaniPenjemputanStepperView(
                        orders = orderList,
                        activeOrder = activeTrackOrd,
                        onSelectOrder = { ordId -> selectedTrackingOrderId = ordId },
                        onAcceptOrder = { ordId ->
                            coroutineScope.launch { b2bRepo.acceptOrder(ordId) }
                        },
                        onMarkReadyForPickup = { ordId, note ->
                            coroutineScope.launch { b2bRepo.markOrderReadyForPickup(ordId, note) }
                        },
                        onVerifyPin = { ordId, pin, driverName, vehiclePlate, onResult ->
                            coroutineScope.launch {
                                val result = b2bRepo.verifyPickupPin(ordId, pin, driverName, vehiclePlate)
                                onResult(result.getOrDefault(false))
                            }
                        },
                        onUpdateDeliveryCheckpoint = { ordId, title, detail, driverName, vehiclePlate ->
                            coroutineScope.launch {
                                b2bRepo.updateDeliveryCheckpoint(ordId, title, detail, driverName, vehiclePlate)
                            }
                        },
                        onNavigateToDompet = { currentSubScreen = 3 },
                        onBack = { currentSubScreen = 0 }
                    )
                }
            }
            }
        }
    }
}

// ============================================================================
// 1. BERANDA / DASHBOARD PETANI (ULTRA-MODERN EMERALD & ESCROW REDESIGN)
// ============================================================================
@Composable
fun PetaniDashboardView(
    orders: List<B2BOrderFirestore>,
    currencyFormat: NumberFormat,
    onNavigateToTambah: () -> Unit,
    onNavigateToPenjemputan: (String) -> Unit,
    onNavigateToDompet: () -> Unit,
    onNavigateToPesanan: () -> Unit
) {
    val totalGrossSales = remember(orders) { orders.sumOf { it.grossTotal } }
    val readyToWithdraw = remember(orders) { calculateWithdrawableBalance(orders) }
    val distributedKg = remember(orders) { orders.filter { it.orderStatus == "RELEASED" }.sumOf { it.volumeKg } }
    val pendingProcessingCount = remember(orders) { orders.count { it.orderStatus != "RELEASED" && it.orderStatus != "REJECTED" } }
    val activeEscrowOrder = remember(orders) {
        orders.firstOrNull {
            it.orderStatus in listOf("IN_DELIVERY", "READY_FOR_PICKUP", "PROCESSING", "ESCROW_PAID", "ACCEPTED", "PENDING")
        } ?: orders.firstOrNull()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // HERO CARD: SALDO NETTO & PENJUALAN DENGAN EMERALD SHIMMER GRADIENT
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(brush = EmeraldShimmerGradient)
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Top Row: Shield Badge & Bank Riau Kepri Syariah
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = PureWhite.copy(alpha = 0.15f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = Color(0xFFFCD34D), // Amber 300
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Rekening Bersama Resmi",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFD1FAE5)
                            )
                        }
                    }

                    Text(
                        text = "BRK Syariah • 9981",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFA7F3D0)
                    )
                }

                // Balance Info
                Column {
                    Text(
                        text = "SALDO SIAP DICAIRKAN (NET)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = Color(0xFFD1FAE5).copy(alpha = 0.85f)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = currencyFormat.format(readyToWithdraw),
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Black,
                            color = PureWhite
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFF064E3B).copy(alpha = 0.7f),
                            modifier = Modifier.padding(bottom = 3.dp)
                        ) {
                            Text(
                                text = "Fee 3.5% Cleared",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFA7F3D0),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = PureWhite.copy(alpha = 0.15f), thickness = 1.dp)

                // Bottom Row Metrics
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Penjualan Bulan Ini",
                            fontSize = 11.sp,
                            color = Color(0xFFD1FAE5).copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = currencyFormat.format(totalGrossSales),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = PureWhite
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                                contentDescription = null,
                                tint = Color(0xFF6EE7B7),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Tonase Terdistribusi",
                            fontSize = 11.sp,
                            color = Color(0xFFD1FAE5).copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${distributedKg / 1000.0} Ton (Grosir)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFDE68A)
                        )
                    }
                }
            }
        }

        // QUICK ACTION MENU STRIP (4 AKSI CEPAT PROPORSIONAL)
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, PetaniBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ModernQuickActionIcon(
                    icon = Icons.Default.Add,
                    label = "Panen Baru",
                    iconTint = PetaniPrimary,
                    containerColor = Color(0xFFDCFCE7),
                    onClick = onNavigateToTambah,
                    modifier = Modifier.weight(1f)
                )
                ModernQuickActionIcon(
                    icon = Icons.Default.Receipt,
                    label = "Pesanan",
                    iconTint = Color(0xFFD97706),
                    containerColor = Color(0xFFFEF3C7),
                    badgeCount = pendingProcessingCount,
                    onClick = onNavigateToPesanan,
                    modifier = Modifier.weight(1f)
                )
                ModernQuickActionIcon(
                    icon = Icons.Default.QrCodeScanner,
                    label = "Scan & Lacak",
                    iconTint = Color(0xFF0284C7),
                    containerColor = Color(0xFFE0F2FE),
                    onClick = { onNavigateToPenjemputan(activeEscrowOrder?.id ?: "") },
                    modifier = Modifier.weight(1f)
                )
                ModernQuickActionIcon(
                    icon = Icons.Default.Wallet,
                    label = "Dompet",
                    iconTint = Color(0xFF7C3AED),
                    containerColor = Color(0xFFF3E8FF),
                    onClick = onNavigateToDompet,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // STATUS TRACKING LOGISTIK & PENGANTARAN REAL-TIME
        val activeStage = activeEscrowOrder?.effectiveStage() ?: 1
        val activeStatusText = activeEscrowOrder?.statusLabel() ?: "BELUM ADA PESANAN"
        val isInDelivery = activeStage == 5

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, PetaniBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Proporsional (Judul & Resi di Atas, Badge Status 1 Baris di Bawah — Anti-Tabrakan!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isInDelivery) Color(0xFFDBEAFE) else Color(0xFFFEF3C7)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalShipping,
                            contentDescription = null,
                            tint = if (isInDelivery) Color(0xFF1D4ED8) else Color(0xFFD97706),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Lacak Pengiriman & Logistik",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "No. Resi: ${activeEscrowOrder?.resolvedTrackingNumber() ?: "RESI-BKS-0001"}",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B),
                            maxLines = 1
                        )
                    }
                }

                ModernStatusPill(
                    text = activeStatusText,
                    backgroundColor = when {
                        activeEscrowOrder?.orderStatus == "DISPUTED" -> Color(0xFFFEE2E2)
                        isInDelivery -> Color(0xFFDBEAFE)
                        activeStage >= 6 -> Color(0xFFD1FAE5)
                        else -> Color(0xFFFEF3C7)
                    },
                    contentColor = when {
                        activeEscrowOrder?.orderStatus == "DISPUTED" -> Color.Red
                        isInDelivery -> Color(0xFF1D4ED8)
                        activeStage >= 6 -> Color(0xFF065F46)
                        else -> Color(0xFFB45309)
                    }
                )

                // Brief Info Barang & Posisi Terkini
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF8FAFC),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = "${activeEscrowOrder?.commodityName ?: "Belum Ada Muatan"} (${activeEscrowOrder?.volumeKg ?: 0} Kg)",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Pembeli: ${activeEscrowOrder?.buyerName ?: "-"}",
                                    fontSize = 11.sp,
                                    color = Color(0xFF64748B),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = currencyFormat.format(activeEscrowOrder?.grossTotal ?: 0L),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = PetaniDark
                            )
                        }
                        Text(
                            text = "📍 ${activeEscrowOrder?.statusDescription() ?: "Menunggu transaksi masuk."}",
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF334155)
                        )
                    }
                }

                // 5-Step Connected Live Stepper (Garis Progres Terhubung + Halo Aktif!)
                ModernConnectedStepper(
                    milestones = listOf(
                        3 to "Diproses",
                        4 to "Siap Muat",
                        5 to "Diantar",
                        6 to "Diterima",
                        7 to "Cair"
                    ),
                    currentStage = activeStage,
                    activeColor = if (isInDelivery) Color(0xFF2563EB) else Color(0xFFF59E0B),
                    completedColor = PetaniPrimary
                )

                // Tombol Buka Detail Tracking & Kontrol Pengiriman
                Button(
                    onClick = { onNavigateToPenjemputan(activeEscrowOrder?.id ?: "") },
                    colors = ButtonDefaults.buttonColors(containerColor = PetaniPrimary),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = if (activeStage == 4) Icons.Default.QrCodeScanner else Icons.Default.LocalShipping,
                        contentDescription = null,
                        tint = PureWhite,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (activeStage) {
                            3 -> "Update Status Panen & Siap Dijemput"
                            4 -> "Pindai QR / PIN & Berangkatkan Armada"
                            5 -> "Lacak & Update Posisi Pengantaran"
                            else -> "Buka Detail Tracking Pengiriman"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                }
            }
        }

        // 2 CARD METRIK OPERASIONAL CEPAT (PROPORSIONAL DENGAN IKON)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ModernMetricCard(
                icon = Icons.Default.Receipt,
                iconTint = Color(0xFFD97706),
                iconBg = Color(0xFFFEF3C7),
                label = "Pesanan Aktif",
                value = "$pendingProcessingCount Transaksi",
                ctaText = "Kelola Pesanan ➔",
                ctaColor = Color(0xFFD97706),
                onClick = onNavigateToPesanan,
                modifier = Modifier.weight(1f)
            )

            ModernMetricCard(
                icon = Icons.Default.Wallet,
                iconTint = PetaniPrimary,
                iconBg = Color(0xFFDCFCE7),
                label = "Dompet Escrow",
                value = "BRK Syariah",
                ctaText = "Tarik Saldo ➔",
                ctaColor = PetaniPrimary,
                onClick = onNavigateToDompet,
                modifier = Modifier.weight(1f)
            )
        }

        // TOMBOL UTAMA: + TAMBAH KOMODITAS BARU
        Button(
            onClick = onNavigateToTambah,
            colors = ButtonDefaults.buttonColors(containerColor = PetaniPrimary),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = PureWhite)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "+ Tambah Hasil Panen Baru",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = PureWhite
            )
        }
    }
}

private fun isPinterestPage(value: String): Boolean = try {
    val host = java.net.URI(value.trim()).host?.lowercase(java.util.Locale.ROOT).orEmpty()
    host == "pin.it" || host.endsWith(".pin.it") || host == "pinterest.com" ||
        host.endsWith(".pinterest.com") || host.matches(Regex("(^|.*\\.)pinterest\\.[a-z.]+"))
} catch (_: Exception) { false }

@Composable
private fun ImageLinkPreview(value: String, fromGallery: Boolean) {
    val url = value.trim()
    var ready by remember(url) { mutableStateOf(false) }
    var error by remember(url) { mutableStateOf<String?>(null) }
    var retry by remember(url) { mutableIntStateOf(0) }
    LaunchedEffect(url) {
        ready = false
        kotlinx.coroutines.delay(600)
        ready = true
    }
    if (!fromGallery && isPinterestPage(url)) {
        Text("Ini link halaman Pinterest, bukan gambar langsung. Salin alamat gambar langsung atau pilih foto dari galeri.", color = Color.Red, fontSize = 11.sp)
    } else if (ready) {
        androidx.compose.runtime.key(retry) {
            AsyncImage(
                model = url,
                contentDescription = "Pratinjau foto produk",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(100.dp).clip(RoundedCornerShape(8.dp)),
                onLoading = { error = null },
                onSuccess = { error = null },
                onError = { state ->
                    val cause = state.result.throwable
                    error = when (cause) {
                        is coil.network.HttpException -> "Server gambar menolak permintaan atau gambar tidak ditemukan (HTTP ${cause.response.code}). Coba link lain atau galeri."
                        is java.io.IOException -> "Koneksi gagal. Periksa internet dan coba lagi."
                        else -> "Respons tidak dapat dibaca sebagai gambar. Gunakan link gambar langsung atau pilih galeri."
                    }
                }
            )
        }
        error?.let {
            Text(it, color = Color.Red, fontSize = 11.sp)
            androidx.compose.material3.TextButton(onClick = { error = null; retry++ }) { Text("Coba lagi") }
        }
    }
}

// ============================================================================
// 2. KELOLA KOMODITAS DENGAN FILTER KATEGORI (TERHUBUNG LANGSUNG KE FIRESTORE)
// ============================================================================
@Composable
fun PetaniKomoditasKategoriView(
    commodities: List<B2BCommodityFirestore>,
    currentUser: UserModel? = null,
    currencyFormat: NumberFormat,
    onAddCommodity: suspend (B2BCommodityFirestore) -> Unit,
    onUpdateCommodity: suspend (B2BCommodityFirestore) -> Unit = {},
    onUploadPhoto: suspend (Uri) -> String,
    onDeleteCommodity: (String) -> Unit = {}
) {
    var selectedCategory by remember { mutableStateOf("Semua") }
    var showAddFormDialog by remember { mutableStateOf(false) }
    var showEditFormDialog by remember { mutableStateOf(false) }
    var editingCommodity by remember { mutableStateOf<B2BCommodityFirestore?>(null) }
    val saveScope = rememberCoroutineScope()
    var saving by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<String?>(null) }
    fun validImageUrl(value: String): Boolean = try {
        val uri = java.net.URI(value.trim())
        uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank() && uri.userInfo == null && !isPinterestPage(value)
    } catch (_: Exception) { false }
    suspend fun cloudImage(value: String, fromGallery: Boolean): String =
        if (fromGallery && value.isNotBlank()) onUploadPhoto(Uri.parse(value)) else value

    // Form inputs
    var newName by remember { mutableStateOf("") }
    var newCategory by remember { mutableStateOf("Buah-Buahan") }
    var newPrice by remember { mutableStateOf("") }
    var newStock by remember { mutableStateOf("") }
    var newMinOrder by remember { mutableStateOf("500") }
    var newGrade by remember { mutableStateOf("Grade A (Super)") }
    var newPickupPoint by remember { mutableStateOf("Dermaga Ro-Ro Air Putih, Bengkalis") }
    var newDistrict by remember { mutableStateOf("Bantan") }
    var newImageUrl by remember { mutableStateOf("") }
    var newImageFromGallery by remember { mutableStateOf(false) }

    val addPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            newImageUrl = uri.toString()
            newImageFromGallery = true
        }
    }

    var searchQuery by remember { mutableStateOf("") }
    val categories = listOf("Semua", "Buah-Buahan", "Umbi & Palawija", "Perkebunan", "Sayuran", "Hasil Hutan & Madu")
    val totalStockTons = remember(commodities) { commodities.sumOf { it.stockKg } / 1000.0 }

    // Filter daftar sesuai kategori & pencarian
    val filteredList = remember(commodities, selectedCategory, searchQuery) {
        commodities.filter { item ->
            val matchCat = selectedCategory == "Semua" || item.category == selectedCategory
            val matchQuery = searchQuery.isBlank() ||
                item.name.contains(searchQuery, ignoreCase = true) ||
                item.district.contains(searchQuery, ignoreCase = true) ||
                item.category.contains(searchQuery, ignoreCase = true)
            matchCat && matchQuery
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp)
    ) {
        item(key = "header_title") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = "Katalog Hasil Panen",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${commodities.size} komoditas • Total %.1f Ton siap grosir".format(totalStockTons),
                        fontSize = 11.sp,
                        color = Color(0xFF64748B)
                    )
                }
                Button(
                    onClick = { showAddFormDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = PetaniPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Tambah", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        item(key = "search_bar") {
            ModernSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Cari komoditas atau kecamatan...",
                accentColor = PetaniPrimary
            )
        }

        item(key = "category_filters") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { categoryName ->
                    val isSelected = selectedCategory == categoryName
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) PetaniPrimary else PureWhite,
                        shadowElevation = if (isSelected) 2.dp else 0.dp,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) PetaniPrimary else PetaniBorder
                        ),
                        modifier = Modifier.clickable { selectedCategory = categoryName }
                    ) {
                        Text(
                            text = categoryName,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) PureWhite else Color(0xFF475569),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        if (filteredList.isEmpty()) {
            item(key = "empty_state") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PetaniBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Tidak ada komoditas yang cocok dengan filter '$selectedCategory'.",
                            color = Color.Gray,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(items = filteredList, key = { it.id }) { item ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PetaniBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFF1F5F9))
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp)),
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
                                    fontSize = 30.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFFDCFCE7)
                                ) {
                                    Text(
                                        text = item.category,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PetaniDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (item.harvestStatus.contains("Siap")) Color(0xFFE0F2FE) else Color(0xFFFEF3C7)
                                ) {
                                    Text(
                                        text = item.harvestStatus,
                                        fontSize = 9.sp,
                                        color = if (item.harvestStatus.contains("Siap")) Color(0xFF0369A1) else Color(0xFFB45309),
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = item.name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${currencyFormat.format(item.pricePerKg)} / Kg",
                                fontSize = 14.sp,
                                color = PetaniPrimary,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Stok ${item.stockKg} Kg • MOQ ${item.minOrderKg} Kg • ${item.district}",
                                fontSize = 10.sp,
                                color = Color(0xFF64748B),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFECFDF5),
                                modifier = Modifier
                                    .size(32.dp)
                                    .clickable {
                                        editingCommodity = item
                                        showEditFormDialog = true
                                    }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit Komoditas",
                                        tint = PetaniPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFEF2F2),
                                modifier = Modifier
                                    .size(32.dp)
                                    .clickable { onDeleteCommodity(item.id) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Hapus",
                                        tint = Color(0xFFDC2626),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Dialog Form Tambah Komoditas ke Cloud Firestore
    if (showAddFormDialog) {
        AlertDialog(
            onDismissRequest = { if (!saving) { showAddFormDialog = false; saveError = null } },
            title = { Text(text = "Tambah Komoditas Baru", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Nama Komoditas (e.g. Nanas Madu Bantan)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Pilihan Kategori Dropdown / Chips
                    Text(text = "Pilih Kategori:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Buah-Buahan", "Umbi & Palawija", "Perkebunan", "Sayuran", "Hasil Hutan & Madu").forEach { c ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (newCategory == c) PetaniPrimary else Color.LightGray.copy(alpha = 0.3f),
                                modifier = Modifier.clickable { newCategory = c }
                            ) {
                                Text(
                                    text = c,
                                    fontSize = 11.sp,
                                    color = if (newCategory == c) PureWhite else Color.Black,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    // Foto / Logo Produk Usaha Sendiri
                    Text(text = "Foto / Logo Produk:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = if (newImageFromGallery) "" else newImageUrl,
                        onValueChange = { newImageUrl = it; newImageFromGallery = false },
                        label = { Text("Link gambar HTTPS (opsional)") },
                        supportingText = { Text("Link menggantikan foto galeri. Foto galeri memerlukan Firebase Storage.") },
                        enabled = !saving, singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                    if (newImageUrl.isNotBlank()) {
                        ImageLinkPreview(newImageUrl, newImageFromGallery)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFE2E8F0))
                            ) {
                                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.align(Alignment.Center))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Foto produk terpilih", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = PetaniPrimary)
                                Text("Tampil di katalog Pasar Tani", fontSize = 10.sp, color = Color.Gray)
                            }
                            IconButton(onClick = { newImageUrl = "" }, enabled = !saving) {
                                Icon(Icons.Default.Close, contentDescription = "Hapus Foto", tint = Color.Red)
                            }
                        }
                    }
                    Button(
                        onClick = { addPhotoLauncher.launch("image/*") },
                        enabled = !saving,
                        colors = ButtonDefaults.buttonColors(containerColor = if (newImageUrl.isBlank()) PetaniPrimary else Color(0xFFE2E8F0)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = null,
                            tint = if (newImageUrl.isBlank()) PureWhite else Color.DarkGray,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (newImageUrl.isBlank()) "Pilih Foto / Logo dari Galeri" else "Ganti Foto / Logo dari Galeri",
                            color = if (newImageUrl.isBlank()) PureWhite else Color.DarkGray,
                            fontSize = 12.sp
                        )
                    }

                    OutlinedTextField(
                        value = newPrice,
                        onValueChange = { newPrice = it },
                        label = { Text("Harga per Kg (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newStock,
                        onValueChange = { newStock = it },
                        label = { Text("Estimasi Tonase (Kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newMinOrder,
                        onValueChange = { newMinOrder = it },
                        label = { Text("Batas Minimal Pesanan / MOQ (Kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(text = "Standar Mutu (Grading):", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Grade A (Super)", "Grade B (Standar)", "Grade C (Industri)").forEach { g ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (newGrade == g) PetaniPrimary else Color.LightGray.copy(alpha = 0.3f),
                                modifier = Modifier.clickable { newGrade = g }
                            ) {
                                Text(
                                    text = g,
                                    fontSize = 11.sp,
                                    color = if (newGrade == g) PureWhite else Color.Black,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = newPickupPoint,
                        onValueChange = { newPickupPoint = it },
                        label = { Text("Titik Kumpul (Kebun / Dermaga Ro-Ro)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newDistrict,
                        onValueChange = { newDistrict = it },
                        label = { Text("Kecamatan Asal (e.g. Bantan / Mandau)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Column {
                saveError?.let { Text(it, color = Color.Red) }
                Button(
                    onClick = {
                        if (newName.isNotBlank() && (newImageUrl.isBlank() || newImageFromGallery || validImageUrl(newImageUrl))) {
                            saving = true
                            saveError = null
                            saveScope.launch {
                              try {
                                val uploadedImage = cloudImage(newImageUrl.trim(), newImageFromGallery)
                                newImageUrl = uploadedImage
                                newImageFromGallery = false
                            onAddCommodity(
                                B2BCommodityFirestore(
                                    id = "",
                                    name = newName.trim(),
                                    category = newCategory,
                                    pricePerKg = newPrice.toLongOrNull() ?: 5000L,
                                    stockKg = newStock.toIntOrNull() ?: 2000,
                                    minOrderKg = newMinOrder.toIntOrNull() ?: 500,
                                    grade = newGrade,
                                    harvestStatus = "Siap Angkut",
                                    pickupPoint = newPickupPoint.trim(),
                                    district = newDistrict.trim().ifBlank { currentUser?.poktanProfile?.kecamatan ?: "Bantan" },
                                    farmerName = currentUser?.fullName?.ifBlank { null } ?: (currentUser?.poktanProfile?.poktanName?.ifBlank { null } ?: "Mitra Tani Bengkalis"),
                                    farmerPhone = currentUser?.phoneNumber ?: "081268892110",
                                    imageUrl = newImageUrl.trim()
                                )
                            )
                            newName = ""
                            newPrice = ""
                            newStock = ""
                            newImageUrl = ""
                            showAddFormDialog = false
                              } catch (e: kotlinx.coroutines.CancellationException) {
                                  throw e
                              } catch (e: Exception) {
                                  saveError = e.localizedMessage ?: "Gagal menyimpan komoditas. Coba lagi."
                              } finally { saving = false }
                            }
                        } else { saveError = if (newName.isBlank()) "Nama komoditas wajib diisi." else "Masukkan link gambar HTTPS yang valid." }
                    },
                    enabled = !saving,
                    colors = ButtonDefaults.buttonColors(containerColor = PetaniPrimary)
                ) {
                    Text(if (saving) "Menyimpan..." else "Simpan ke Cloud", color = PureWhite)
                }
                }
            },
            dismissButton = {
                Button(
                    onClick = { showAddFormDialog = false; saveError = null },
                    enabled = !saving,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray)
                ) {
                    Text("Batal", color = Color.Black)
                }
            }
        )
    }

    // Modal Dialog Form EDIT Komoditas
    if (showEditFormDialog && editingCommodity != null) {
        val target = editingCommodity!!
        var editName by remember(target.id) { mutableStateOf(target.name) }
        var editCategory by remember(target.id) { mutableStateOf(target.category) }
        var editPrice by remember(target.id) { mutableStateOf(target.pricePerKg.toString()) }
        var editStock by remember(target.id) { mutableStateOf(target.stockKg.toString()) }
        var editMinOrder by remember(target.id) { mutableStateOf(target.minOrderKg.toString()) }
        var editGrade by remember(target.id) { mutableStateOf(target.grade) }
        var editPickupPoint by remember(target.id) { mutableStateOf(target.pickupPoint) }
        var editDistrict by remember(target.id) { mutableStateOf(target.district) }
        var editStatus by remember(target.id) { mutableStateOf(target.harvestStatus) }
        var editImageUrl by remember(target.id) { mutableStateOf(target.imageUrl) }
        var editImageFromGallery by remember(target.id) { mutableStateOf(false) }

        val editPhotoLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent()
        ) { uri: Uri? ->
            if (uri != null) {
                editImageUrl = uri.toString()
                editImageFromGallery = true
            }
        }

        AlertDialog(
            onDismissRequest = { if (!saving) { showEditFormDialog = false; saveError = null } },
            title = { Text(text = "Edit Komoditas Hasil Panen", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Nama Komoditas") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(text = "Kategori:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Buah-Buahan", "Umbi & Palawija", "Perkebunan", "Sayuran", "Hasil Hutan & Madu").forEach { c ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (editCategory == c) PetaniPrimary else Color.LightGray.copy(alpha = 0.3f),
                                modifier = Modifier.clickable { editCategory = c }
                            ) {
                                Text(
                                    text = c,
                                    fontSize = 11.sp,
                                    color = if (editCategory == c) PureWhite else Color.Black,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    // Foto / Logo Produk Usaha Sendiri
                    Text(text = "Foto / Logo Produk:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = if (editImageFromGallery) "" else editImageUrl,
                        onValueChange = { editImageUrl = it; editImageFromGallery = false },
                        label = { Text("Link gambar HTTPS (opsional)") },
                        supportingText = { Text("Link menggantikan foto galeri. Foto galeri memerlukan Firebase Storage.") },
                        enabled = !saving, singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                    if (editImageUrl.isNotBlank()) {
                        ImageLinkPreview(editImageUrl, editImageFromGallery)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFE2E8F0))
                            ) {
                                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.align(Alignment.Center))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Foto produk aktif", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = PetaniPrimary)
                                Text("Dapat diganti dengan foto usaha Anda", fontSize = 10.sp, color = Color.Gray)
                            }
                            IconButton(onClick = { editImageUrl = "" }, enabled = !saving) {
                                Icon(Icons.Default.Close, contentDescription = "Hapus Foto", tint = Color.Red)
                            }
                        }
                    }
                    Button(
                        onClick = { editPhotoLauncher.launch("image/*") },
                        enabled = !saving,
                        colors = ButtonDefaults.buttonColors(containerColor = if (editImageUrl.isBlank()) PetaniPrimary else Color(0xFFE2E8F0)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = null,
                            tint = if (editImageUrl.isBlank()) PureWhite else Color.DarkGray,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (editImageUrl.isBlank()) "Pilih Foto / Logo dari Galeri" else "Ganti Foto / Logo dari Galeri",
                            color = if (editImageUrl.isBlank()) PureWhite else Color.DarkGray,
                            fontSize = 12.sp
                        )
                    }

                    OutlinedTextField(
                        value = editPrice,
                        onValueChange = { editPrice = it },
                        label = { Text("Harga per Kg (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editStock,
                        onValueChange = { editStock = it },
                        label = { Text("Estimasi Tonase (Kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editMinOrder,
                        onValueChange = { editMinOrder = it },
                        label = { Text("Batas Minimal Pesanan / MOQ (Kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(text = "Standar Mutu (Grading):", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Grade A (Super)", "Grade B (Standar)", "Grade C (Industri)").forEach { gr ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (editGrade == gr) PetaniPrimary else Color.LightGray.copy(alpha = 0.3f),
                                modifier = Modifier.clickable { editGrade = gr }
                            ) {
                                Text(
                                    text = gr,
                                    fontSize = 11.sp,
                                    color = if (editGrade == gr) PureWhite else Color.Black,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = editPickupPoint,
                        onValueChange = { editPickupPoint = it },
                        label = { Text("Titik Kumpul") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editDistrict,
                        onValueChange = { editDistrict = it },
                        label = { Text("Kecamatan Asal") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(text = "Status Ketersediaan Panen:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Siap Angkut", "Pra-Panen (3 Hari)").forEach { st ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (editStatus == st) PetaniPrimary else Color.LightGray.copy(alpha = 0.3f),
                                modifier = Modifier.clickable { editStatus = st }
                            ) {
                                Text(
                                    text = st,
                                    fontSize = 11.sp,
                                    color = if (editStatus == st) PureWhite else Color.Black,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Column {
                saveError?.let { Text(it, color = Color.Red) }
                Button(
                    onClick = {
                        if (editImageUrl.isNotBlank() && !editImageFromGallery && editImageUrl.trim() != target.imageUrl.trim() && !validImageUrl(editImageUrl)) {
                            saveError = "Masukkan link gambar HTTPS yang valid."
                        } else {
                        saving = true
                        saveError = null
                        saveScope.launch {
                          try {
                            val imageToSave = if (!editImageFromGallery && editImageUrl == target.imageUrl) editImageUrl else editImageUrl.trim()
                            val uploadedImage = cloudImage(imageToSave, editImageFromGallery)
                            editImageUrl = uploadedImage
                            editImageFromGallery = false
                        onUpdateCommodity(
                            target.copy(
                                name = editName.trim(),
                                category = editCategory,
                                pricePerKg = editPrice.toLongOrNull() ?: target.pricePerKg,
                                stockKg = editStock.toIntOrNull() ?: target.stockKg,
                                minOrderKg = editMinOrder.toIntOrNull() ?: target.minOrderKg,
                                grade = editGrade,
                                pickupPoint = editPickupPoint.trim(),
                                district = editDistrict.trim(),
                                harvestStatus = editStatus,
                                imageUrl = editImageUrl
                            )
                        )
                        showEditFormDialog = false
                          } catch (e: kotlinx.coroutines.CancellationException) {
                              throw e
                          } catch (e: Exception) {
                              saveError = e.localizedMessage ?: "Gagal menyimpan komoditas. Coba lagi."
                          } finally { saving = false }
                        }
                        }
                    },
                    enabled = !saving,
                    colors = ButtonDefaults.buttonColors(containerColor = PetaniPrimary)
                ) {
                    Text(if (saving) "Menyimpan..." else "Simpan Perubahan", color = PureWhite)
                }
                }
            },
            dismissButton = {
                Button(
                    onClick = { showEditFormDialog = false; saveError = null },
                    enabled = !saving,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray)
                ) {
                    Text("Batal", color = Color.Black)
                }
            }
        )
    }
}

// ============================================================================
// 3. PESANAN MASUK & TRACKING PENGIRIMAN (TERHUBUNG KE FIRESTORE)
// ============================================================================
@Composable
fun PetaniPesananView(
    orders: List<B2BOrderFirestore>,
    currencyFormat: NumberFormat,
    onAcceptOrder: (String) -> Unit,
    onRejectOrder: (String) -> Unit,
    onNavigateToPenjemputan: (String) -> Unit = {}
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }

    fun openWhatsApp(phone: String, text: String) {
        val clean = phone.replace(Regex("[^0-9]"), "")
        val targetPhone = if (clean.startsWith("0")) "62" + clean.substring(1) else clean
        val url = "https://api.whatsapp.com/send?phone=$targetPhone&text=${Uri.encode(text)}"
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    val filteredOrders = remember(orders, selectedTab) {
        when (selectedTab) {
            0 -> orders.filter { it.orderStatus in listOf("PENDING", "ACCEPTED", "PROCESSING", "READY_FOR_PICKUP", "ESCROW_PAID") }
            1 -> orders.filter { it.orderStatus == "IN_DELIVERY" }
            2 -> orders.filter { it.orderStatus == "DELIVERED" || it.orderStatus == "RELEASED" }
            else -> orders.filter { it.orderStatus == "REJECTED" || it.orderStatus == "DISPUTED" }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp)
    ) {
        item(key = "pesanan_header") {
            Column {
                Text(text = "Pesanan & Lacak Pengiriman", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(text = "Kelola persetujuan kontrak, pengemasan, hingga pengantaran", fontSize = 11.sp, color = Color.Gray)
            }
        }

        item(key = "pesanan_tabs") {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = PureWhite,
                contentColor = PetaniPrimary
            ) {
                listOf("Diproses", "Pengantaran", "Selesai", "Sengketa/Batal").forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, fontSize = 10.sp, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal) }
                    )
                }
            }
        }

        if (filteredOrders.isEmpty()) {
            item(key = "pesanan_empty") {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text("Belum ada pesanan pada tab status ini.", color = Color.Gray, fontSize = 12.sp)
                }
            }
        } else {
            items(items = filteredOrders, key = { it.id }) { ord ->
                val stage = ord.effectiveStage()
                val badgeBg = when {
                    ord.orderStatus == "REJECTED" || ord.orderStatus == "DISPUTED" -> Color(0xFFFEE2E2)
                    stage == 5 -> Color(0xFFDBEAFE)
                    stage >= 6 -> Color(0xFFDCFCE7)
                    stage in 3..4 -> Color(0xFFE0F2FE)
                    else -> Color(0xFFFEF3C7)
                }
                val badgeFg = when {
                    ord.orderStatus == "REJECTED" || ord.orderStatus == "DISPUTED" -> Color.Red
                    stage == 5 -> Color(0xFF1D4ED8)
                    stage >= 6 -> Color(0xFF15803D)
                    stage in 3..4 -> Color(0xFF0369A1)
                    else -> Color(0xFFB45309)
                }

                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PetaniBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = RoundedCornerShape(6.dp), color = badgeBg) {
                                Text(
                                    text = ord.statusLabel(),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = badgeFg,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Text(text = ord.resolvedTrackingNumber(), fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        }

                        Text(text = "${ord.commodityName} (${ord.volumeKg} Kg)", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Pembeli: ${ord.buyerName} • PO: ${ord.orderNumber}", fontSize = 11.sp, color = Color.Gray)

                        // Ringkasan Posisi Tracking Terkini
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFF8FAFC),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "🚚 Status Pengiriman: ${ord.statusDescription()}",
                                    fontSize = 11.sp,
                                    color = Color(0xFF1E293B),
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Rute: ${ord.pickupPoint} ➔ ${ord.deliveryDestination}",
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        Card(
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDE7)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(text = "Harga Kesepakatan:", fontSize = 11.sp, color = Color.Gray)
                                    Text(text = "${currencyFormat.format(ord.pricePerKg)} / Kg", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(text = "Total Kontrak:", fontSize = 11.sp, color = Color.Gray)
                                    Text(text = currencyFormat.format(ord.grossTotal), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PetaniDark)
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(text = "Estimasi Cair Bersih:", fontSize = 11.sp, color = PetaniDark, fontWeight = FontWeight.SemiBold)
                                    Text(text = currencyFormat.format(ord.netFarmerAmount), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF15803D))
                                }
                            }
                        }

                        // Tombol Hubungi WhatsApp & Lacak Pengiriman
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    openWhatsApp(
                                        ord.buyerPhone,
                                        "Halo ${ord.buyerName}, saya petani Mitra Tani Bengkalis mengenai pesanan ${ord.orderNumber} (${ord.resolvedTrackingNumber()}) untuk ${ord.commodityName} (${ord.volumeKg} Kg)."
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(imageVector = Icons.Default.Phone, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Chat WA", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PureWhite)
                            }

                            if (ord.orderStatus != "REJECTED") {
                                Button(
                                    onClick = { onNavigateToPenjemputan(ord.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = if (stage == 5) Color(0xFF1D4ED8) else PetaniPrimary),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = if (stage == 4) Icons.Default.QrCodeScanner else Icons.Default.LocalShipping,
                                        contentDescription = null,
                                        tint = PureWhite,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = when (stage) {
                                            3 -> "Siapkan Muat"
                                            4 -> "Scan QR/PIN"
                                            5 -> "Update Kirim"
                                            else -> "Lacak Status"
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = PureWhite
                                    )
                                }
                            }
                        }

                        if (ord.orderStatus == "PENDING") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onRejectOrder(ord.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = Color.Red),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.Red),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(text = "Tolak", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = { onAcceptOrder(ord.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = PetaniPrimary),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(text = "Terima Pesanan", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PureWhite)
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
// 4. LACAK PENGIRIMAN, UPDATE STATUS & TIMELINE LOGISTIK (LIVE FIRESTORE)
// ============================================================================
@Composable
fun PetaniPenjemputanStepperView(
    orders: List<B2BOrderFirestore> = emptyList(),
    activeOrder: B2BOrderFirestore?,
    onSelectOrder: (String) -> Unit = {},
    onAcceptOrder: (String) -> Unit = {},
    onMarkReadyForPickup: (orderId: String, pickupNote: String) -> Unit = { _, _ -> },
    onVerifyPin: (orderId: String, pin: String, driverName: String, vehiclePlate: String, (Boolean) -> Unit) -> Unit,
    onUpdateDeliveryCheckpoint: (orderId: String, title: String, detail: String, driverName: String, vehiclePlate: String) -> Unit = { _, _, _, _, _ -> },
    onNavigateToDompet: () -> Unit,
    onBack: () -> Unit
) {
    val currentStage = activeOrder?.effectiveStage() ?: 1
    var pinManual by remember(activeOrder?.id) { mutableStateOf("") }
    var driverNameInput by remember(activeOrder?.id, activeOrder?.driverName) {
        mutableStateOf(activeOrder?.driverName ?: "Budi Santoso (Ekspedisi Lintas Riau)")
    }
    var vehiclePlateInput by remember(activeOrder?.id, activeOrder?.vehiclePlate) {
        mutableStateOf(activeOrder?.vehiclePlate ?: "BM 8492 AD (Colt Diesel 8T)")
    }
    var readyNoteInput by remember(activeOrder?.id) {
        mutableStateOf("Komoditas telah selesai dipanen & dikemas, siap dimuat di ${activeOrder?.pickupPoint ?: "Titik Muat"}.")
    }
    var customCheckpointNote by remember(activeOrder?.id) { mutableStateOf("") }
    var checkpointToast by remember { mutableStateOf<String?>(null) }

    var showDialogDispatchSuccess by remember { mutableStateOf(false) }
    var showLiveCameraScanner by remember { mutableStateOf(false) }
    var pinErrorText by remember { mutableStateOf<String?>(null) }
    var isVerifying by remember { mutableStateOf(false) }

    val timeline = remember(activeOrder) {
        activeOrder?.parsedTrackingTimeline() ?: emptyList()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Kembali",
                modifier = Modifier
                    .size(24.dp)
                    .clickable { onBack() }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(text = "Tracking & Kontrol Pengiriman", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(text = "Pembaruan status logistik real-time ke Pembeli & Admin", fontSize = 11.sp, color = Color.Gray)
            }
        }

        // Pemilih Pesanan Aktif (Jika terdapat > 1 pesanan)
        val selectableOrders = orders.filter { it.orderStatus != "REJECTED" }
        if (selectableOrders.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                selectableOrders.forEach { item ->
                    val isSel = item.id == activeOrder?.id
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSel) PetaniPrimary else PureWhite,
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (isSel) PetaniPrimary else PetaniBorder),
                        modifier = Modifier.clickable { onSelectOrder(item.id) }
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = "${item.orderNumber} • ${item.commodityName}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) PureWhite else Color(0xFF0F172A)
                            )
                            Text(
                                text = item.statusLabel(),
                                fontSize = 9.sp,
                                color = if (isSel) Color(0xFFD1FAE5) else Color.Gray
                            )
                        }
                    }
                }
            }
        }

        if (activeOrder == null) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text("Belum ada pesanan aktif untuk dilacak.", fontSize = 12.sp, color = Color.Gray)
                }
            }
        } else {
            // 1. KARTU RINGKASAN RESI & STEPPER 6 TAHAP PENGIRIMAN
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = androidx.compose.foundation.BorderStroke(1.dp, PetaniBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "No. Resi: ${activeOrder.resolvedTrackingNumber()}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "${activeOrder.commodityName} (${activeOrder.volumeKg} Kg)",
                                fontSize = 12.sp,
                                color = Color.DarkGray
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (currentStage == 5) Color(0xFFDBEAFE) else Color(0xFFDCFCE7)
                        ) {
                            Text(
                                text = activeOrder.statusLabel(),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (currentStage == 5) Color(0xFF1D4ED8) else PetaniDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // Stepper 6 Milestone Terkoneksi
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
                        completedColor = PetaniPrimary
                    )

                    HorizontalDivider()

                    // Info Rute & Armada
                    Text(text = "📍 Titik Muat: ${activeOrder.pickupPoint}", fontSize = 11.sp, color = Color.DarkGray)
                    Text(text = "🏁 Tujuan Kirim: ${activeOrder.deliveryDestination}", fontSize = 11.sp, color = Color.DarkGray)
                    Text(text = "🚛 Armada & Sopir: ${activeOrder.vehiclePlate} • ${activeOrder.driverName}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = PetaniDark)
                }
            }

            // 2. KARTU KONTROL TINDAKAN SESUAI TAHAP SAAT INI
            when {
                activeOrder.orderStatus == "DISPUTED" -> {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.Red),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("⚠️ Pesanan Dalam Mediasi Sengketa", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Red)
                            Text("Alasan Klaim: ${activeOrder.disputeReason.ifBlank { "Sedang diperiksa oleh Auditor Escrow Admin Bengkalis." }}", fontSize = 12.sp, color = Color.DarkGray)
                        }
                    }
                }

                currentStage == 1 -> {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = androidx.compose.foundation.BorderStroke(1.dp, PetaniPrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Tahap 1: Konfirmasi Ketersediaan Panen", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Setujui pesanan ini agar Distributor dapat menyetorkan dana ke Rekening Bersama Escrow.", fontSize = 12.sp, color = Color.Gray)
                            Button(
                                onClick = { onAcceptOrder(activeOrder.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = PetaniPrimary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Terima Pesanan & Lanjut ke Escrow", fontWeight = FontWeight.Bold, color = PureWhite)
                            }
                        }
                    }
                }

                currentStage == 2 -> {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDE68A)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("⏳ Menunggu Pembayaran Escrow Pembeli", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB45309))
                            Text("Anda telah menyetujui pesanan ini. Proses panen & pengemasan dimulai otomatis setelah dana Distributor terkunci aman di Rekening Bersama BRK Syariah.", fontSize = 12.sp, color = Color.DarkGray)
                        }
                    }
                }

                currentStage == 3 -> {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, PetaniPrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("📦 Tahap 3: Panen, Sortir Grade & Pengemasan", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Dana telah aman di Escrow! Setelah komoditas siap di titik kumpul, klik tombol di bawah untuk mengundang armada penjemput.", fontSize = 12.sp, color = Color.Gray)

                            OutlinedTextField(
                                value = readyNoteInput,
                                onValueChange = { readyNoteInput = it },
                                label = { Text("Catatan Kesiapan di Titik Muat") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Button(
                                onClick = { onMarkReadyForPickup(activeOrder.id, readyNoteInput.trim()) },
                                colors = ButtonDefaults.buttonColors(containerColor = PetaniPrimary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("✓ Selesai Kemas ➔ Siap Dijemput Armada", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PureWhite)
                            }
                        }
                    }
                }

                currentStage == 4 -> {
                    // Box Scanner QR & Input PIN untuk Memberangkatkan Pengantaran!
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, PetaniPrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(text = "🚛 Tahap 4: Validasi Muat & Berangkatkan Armada", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = "Verifikasi Tiket QR / 6-Digit PIN sopir di ${activeOrder.pickupPoint} untuk mengubah status menjadi DALAM PENGANTARAN.",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )

                            OutlinedTextField(
                                value = driverNameInput,
                                onValueChange = { driverNameInput = it },
                                label = { Text("Nama Sopir / Ekspedisi Pengantar") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = vehiclePlateInput,
                                onValueChange = { vehiclePlateInput = it },
                                label = { Text("Plat Nomor & Jenis Armada Truk") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFF0F172A))
                                    .border(1.5.dp, PetaniPrimary, RoundedCornerShape(14.dp))
                                    .clickable {
                                        pinErrorText = null
                                        showLiveCameraScanner = true
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.QrCodeScanner,
                                        contentDescription = null,
                                        tint = Color(0xFF4ADE80),
                                        modifier = Modifier.size(46.dp)
                                    )
                                    Text(
                                        text = "Buka Kamera Pemindai QR Sopir",
                                        color = PureWhite,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Mendukung kamera langsung & scan screenshot QR",
                                        color = Color(0xFF94A3B8),
                                        fontSize = 10.sp
                                    )
                                }
                            }

                            Text(text = "Atau Input Cadangan PIN 6-Digit dari Pengemudi:", fontSize = 11.sp, color = Color.Gray)

                            OutlinedTextField(
                                value = pinManual,
                                onValueChange = {
                                    if (it.length <= 6 && it.all { ch -> ch.isDigit() }) {
                                        pinManual = it
                                        pinErrorText = null
                                    }
                                },
                                label = { Text("6-Digit PIN Serah Terima") },
                                placeholder = { Text("Masukkan 6 angka PIN tiket sopir") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                isError = pinErrorText != null,
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (pinErrorText != null) {
                                Text(text = pinErrorText ?: "", fontSize = 11.sp, color = Color.Red, fontWeight = FontWeight.Medium)
                            }

                            Button(
                                onClick = {
                                    val entered = pinManual.trim()
                                    if (entered.length < 6) {
                                        pinErrorText = "Harap masukkan 6-digit PIN lengkap dari pengemudi."
                                        return@Button
                                    }
                                    isVerifying = true
                                    onVerifyPin(activeOrder.id, entered, driverNameInput, vehiclePlateInput) { success ->
                                        isVerifying = false
                                        if (success) {
                                            pinErrorText = null
                                            showDialogDispatchSuccess = true
                                        } else {
                                            pinErrorText = "PIN salah! Pastikan sesuai dengan tiket QR pengemudi."
                                        }
                                    }
                                },
                                enabled = !isVerifying,
                                colors = ButtonDefaults.buttonColors(containerColor = PetaniPrimary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (isVerifying) "Memverifikasi..." else "Validasi PIN & Mulai Pengantaran ➔",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                currentStage == 5 -> {
                    // TAHAP 5: DALAM PENGANTARAN — Update Posisi / Checkpoint Perjalanan!
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFF2563EB)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "🚚 Status Aktif: DALAM PENGANTARAN",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF1D4ED8)
                            )
                            Text(
                                text = "Posisi Terakhir: ${activeOrder.statusDescription()}",
                                fontSize = 12.sp,
                                color = Color(0xFF1E293B),
                                fontWeight = FontWeight.Medium
                            )

                            HorizontalDivider(color = Color(0xFFBFDBFE))

                            Text(
                                text = "Update Posisi Perjalanan Cepat (1-Klik Live Tracking):",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E3A8A)
                            )

                            val quickCheckpoints = listOf(
                                "⛴️ Menyeberang Ro-Ro" to ("Menyeberang Kapal Ro-Ro" to "Armada ${activeOrder.vehiclePlate} sedang menyeberang Kapal Ro-Ro Bengkalis menuju daratan Riau."),
                                "🛣️ Jalur Lintas Darat" to ("Perjalanan Jalur Darat" to "Armada melintasi jalan lintas utama menuju ${activeOrder.deliveryDestination} dalam kondisi aman."),
                                "📍 Tiba di Gudang Pembeli" to ("Armada Tiba di Tujuan" to "Armada telah tiba di ${activeOrder.deliveryDestination}. Menunggu bongkar muat & cek mutu oleh Distributor.")
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                quickCheckpoints.forEach { (btnLabel, payload) ->
                                    Button(
                                        onClick = {
                                            onUpdateDeliveryCheckpoint(
                                                activeOrder.id,
                                                payload.first,
                                                payload.second,
                                                driverNameInput,
                                                vehiclePlateInput
                                            )
                                            checkpointToast = "Status diperbarui: ${payload.first}"
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = Color(0xFF1D4ED8)),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF93C5FD)),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(btnLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = customCheckpointNote,
                                onValueChange = { customCheckpointNote = it },
                                label = { Text("Atau Tulis Update Lokasi Pengiriman Kustom") },
                                placeholder = { Text("Misal: Sedang istirahat timbang di Pos Duri KM 8") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (customCheckpointNote.isNotBlank()) {
                                Button(
                                    onClick = {
                                        onUpdateDeliveryCheckpoint(
                                            activeOrder.id,
                                            "Update Posisi Armada",
                                            customCheckpointNote.trim(),
                                            driverNameInput,
                                            vehiclePlateInput
                                        )
                                        checkpointToast = "Lokasi pengiriman berhasil dikirim!"
                                        customCheckpointNote = ""
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Kirim Update Posisi ke Pembeli", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PureWhite)
                                }
                            }

                            if (checkpointToast != null) {
                                Text(
                                    text = "✓ $checkpointToast",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF15803D)
                                )
                            }
                        }
                    }
                }

                currentStage == 6 -> {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF86EFAC)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("✅ Barang Telah Tiba & Diterima Pembeli", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                            Text("Distributor telah mengonfirmasi penerimaan fisik (${activeOrder.actualTonnageKg} Kg • ${activeOrder.qualityGrade}). Menunggu otorisasi rilis dana oleh Admin Escrow.", fontSize = 12.sp, color = Color.DarkGray)
                        }
                    }
                }

                currentStage >= 7 -> {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFDCFCE7)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, PetaniPrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("🎉 Transaksi Selesai & Dana Escrow Cair!", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PetaniDark)
                            Text("Pembayaran bersih pesanan ini telah dicairkan ke saldo Dompet Petani Anda.", fontSize = 12.sp, color = Color.DarkGray)
                            Button(
                                onClick = onNavigateToDompet,
                                colors = ButtonDefaults.buttonColors(containerColor = PetaniPrimary),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Lihat Saldo di Dompet Petani", fontWeight = FontWeight.Bold, color = PureWhite)
                            }
                        }
                    }
                }
            }

            // 3. TIMELINE RIWAYAT PELACAKAN PENGIRIMAN (MODERN TIMELINE CARD)
            ModernTrackingTimelineCard(
                title = "Riwayat Status & Lacak Perjalanan",
                timeline = timeline,
                accentColor = PetaniPrimary,
                accentDarkColor = PetaniDark,
                borderColor = PetaniBorder
            )
        }
    }

    if (showLiveCameraScanner && activeOrder != null) {
        LiveQrScannerDialog(
            orderTitle = "${activeOrder.orderNumber} • ${activeOrder.commodityName}",
            accentColor = PetaniPrimary,
            onQrDecoded = { scannedRaw ->
                showLiveCameraScanner = false
                when (val parsed = PasarTaniQrCodec.parsePayload(scannedRaw, expectedOrderId = activeOrder.id)) {
                    is QrParseResult.Valid -> {
                        pinManual = parsed.pin
                        isVerifying = true
                        onVerifyPin(activeOrder.id, parsed.pin, driverNameInput, vehiclePlateInput) { success ->
                            isVerifying = false
                            if (success) {
                                pinErrorText = null
                                showDialogDispatchSuccess = true
                            } else {
                                pinErrorText = "Kode PIN pada QR tidak cocok dengan data pesanan di Cloud."
                            }
                        }
                    }
                    is QrParseResult.WrongOrder -> {
                        pinErrorText = "Tiket QR salah pesanan! QR tersebut milik ${parsed.scannedOrderNumber}, bukan ${activeOrder.orderNumber}."
                    }
                    is QrParseResult.Invalid -> {
                        pinErrorText = parsed.message
                    }
                }
            },
            onDismiss = { showLiveCameraScanner = false }
        )
    }

    if (showDialogDispatchSuccess) {
        AlertDialog(
            onDismissRequest = { showDialogDispatchSuccess = false },
            icon = { Icon(Icons.Default.LocalShipping, contentDescription = null, tint = PetaniPrimary, modifier = Modifier.size(48.dp)) },
            title = { Text(text = "Muatan Berangkat (Dalam Pengantaran)!", fontWeight = FontWeight.Bold) },
            text = {
                Text(text = "Verifikasi QR/PIN sopir berhasil! Status pesanan kini berubah menjadi DALAM PENGANTARAN. Anda dan Distributor dapat memantau serta memperbarui posisi perjalanan secara real-time.")
            },
            confirmButton = {
                Button(
                    onClick = { showDialogDispatchSuccess = false },
                    colors = ButtonDefaults.buttonColors(containerColor = PetaniPrimary)
                ) {
                    Text("Lanjut Pantau Pengiriman", color = PureWhite)
                }
            }
        )
    }
}

// ============================================================================
// 5. DOMPET & PENCAIRAN DANA (TERHITUNG DARI FIRESTORE)
// ============================================================================
@Composable
fun PetaniDompetView(
    orders: List<B2BOrderFirestore>,
    currentUser: UserModel? = null,
    currencyFormat: NumberFormat,
    onRequestWithdrawal: (Long, String) -> Unit = { _, _ -> }
) {
    var isWithdrawSuccess by remember { mutableStateOf(false) }

    val totalGross = orders.sumOf { it.grossTotal }
    val totalFee = orders.sumOf { it.feeAmount }
    val readyToWithdraw = calculateWithdrawableBalance(orders)
    val bankDisplay = currentUser?.poktanProfile?.bankAccount?.let {
        if (it.accountNumber.isNotBlank()) "${it.bankName} - ${it.accountNumber} (${it.accountHolderName.ifBlank { currentUser.fullName }})"
        else null
    } ?: "Bank Riau Kepri Syariah - Rekening Terverifikasi (${currentUser?.fullName ?: "Petani Bengkalis"})"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(text = "Dompet Digital Petani", fontSize = 16.sp, fontWeight = FontWeight.Bold)

        // Card Saldo
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PetaniDark),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Saldo Siap Ditarik ke Rekening Bank", fontSize = 11.sp, color = PetaniContainer)
                Text(
                    text = currencyFormat.format(readyToWithdraw),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PureWhite
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFF388E3C))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Total Omset Grosir:", fontSize = 11.sp, color = PetaniContainer)
                    Text(text = currencyFormat.format(totalGross), fontSize = 11.sp, color = PureWhite, fontWeight = FontWeight.Bold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Potongan Fee Platform (3.5%):", fontSize = 11.sp, color = PetaniContainer)
                    Text(text = "- ${currencyFormat.format(totalFee)}", fontSize = 11.sp, color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold)
                }
            }
        }

        // Form Penarikan
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = androidx.compose.foundation.BorderStroke(1.dp, PetaniBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = "Tarik Saldo ke Rekening Bank", fontSize = 14.sp, fontWeight = FontWeight.Bold)

                OutlinedTextField(
                    value = readyToWithdraw.toString(),
                    onValueChange = {},
                    label = { Text("Nominal Tarik Dana (Rp)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = bankDisplay,
                    onValueChange = {},
                    label = { Text("Rekening Bank Terdaftar") },
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        onRequestWithdrawal(readyToWithdraw, bankDisplay)
                        isWithdrawSuccess = true
                    },
                    enabled = canWithdraw(readyToWithdraw),
                    colors = ButtonDefaults.buttonColors(containerColor = PetaniPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = "Ajukan Pencairan Dana", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (isWithdrawSuccess) {
        AlertDialog(
            onDismissRequest = { isWithdrawSuccess = false },
            icon = { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = PetaniPrimary) },
            title = { Text(text = "Permintaan Diterima!") },
            text = { Text(text = "Pengajuan pencairan dana sebesar ${currencyFormat.format(readyToWithdraw)} sedang diproses menuju rekening terdaftar Anda.") },
            confirmButton = {
                Button(onClick = { isWithdrawSuccess = false }, colors = ButtonDefaults.buttonColors(containerColor = PetaniPrimary)) {
                    Text("OK", color = PureWhite)
                }
            }
        )
    }
}

// ============================================================================
// 6. PROFIL PETANI
// ============================================================================
@Composable
fun PetaniProfileView(
    currentUser: UserModel? = null,
    onLogout: () -> Unit
) {
    val name = currentUser?.fullName?.ifBlank { null } ?: "Mitra Tani Bengkalis"
    val poktan = currentUser?.poktanProfile?.poktanName?.ifBlank { null } ?: "Kelompok Tani Bengkalis"
    val phone = currentUser?.phoneNumber?.ifBlank { null } ?: "-"
    val email = currentUser?.email?.ifBlank { null } ?: "-"
    val kec = currentUser?.poktanProfile?.kecamatan?.ifBlank { null } ?: "Bengkalis"
    val desa = currentUser?.poktanProfile?.desaKelurahan?.ifBlank { null } ?: ""
    val address = if (desa.isNotBlank()) "Desa $desa, Kec. $kec" else "Kecamatan $kec, Kab. Bengkalis"
    val bankAccount = currentUser?.poktanProfile?.bankAccount?.let {
        if (it.accountNumber.isNotBlank()) "${it.bankName} (No. ${it.accountNumber})"
        else "${it.bankName.ifBlank { "Bank Riau Kepri Syariah" }} (Terdaftar)"
    } ?: "Bank Riau Kepri Syariah (Terverifikasi)"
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
            border = androidx.compose.foundation.BorderStroke(1.dp, PetaniBorder),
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
                        .background(Color(0xFFDCFCE7)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = PetaniPrimary, modifier = Modifier.size(40.dp))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(text = poktan, fontSize = 12.sp, color = PetaniPrimary, fontWeight = FontWeight.SemiBold)

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFDCFCE7),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text(text = "Status: $status", fontSize = 11.sp, color = PetaniDark, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
            }
        }

        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "WhatsApp Aktif: $phone", fontSize = 13.sp)
                Text(text = "Email Akun: $email", fontSize = 13.sp)
                Text(text = "Alamat Kebun: $address", fontSize = 13.sp)
                Text(text = "Rekening Bank: $bankAccount", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = PetaniDark)
            }
        }

        Button(
            onClick = onLogout,
            colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = Color.Red),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.Red),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Keluar / Logout Akun Petani", fontWeight = FontWeight.Bold)
        }
    }
}
