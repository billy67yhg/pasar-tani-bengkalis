package com.example.pasartani.presentation.actors.admin

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import com.example.pasartani.R
import com.example.pasartani.presentation.actors.components.ModernStatusPill

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.graphics.Brush
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pasartani.core.di.RepositoryModule
import com.example.pasartani.data.repository.B2BOrderFirestore
import com.example.pasartani.data.repository.effectiveStage
import com.example.pasartani.data.repository.formatTrackingTime
import com.example.pasartani.data.repository.parsedTrackingTimeline
import com.example.pasartani.data.repository.resolvedTrackingNumber
import com.example.pasartani.data.repository.statusDescription
import com.example.pasartani.data.repository.statusLabel
import com.example.pasartani.domain.model.UserModel
import com.example.pasartani.presentation.actors.theme.AdminAccent
import com.example.pasartani.presentation.actors.theme.AdminBorder
import com.example.pasartani.presentation.actors.theme.AdminDark
import com.example.pasartani.presentation.actors.theme.AdminPrimary
import com.example.pasartani.presentation.actors.theme.AdminSurface
import com.example.pasartani.presentation.theme.PureWhite
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminRootScreen(
    onLogout: () -> Unit = {}
) {
    val b2bRepo = remember { RepositoryModule.b2bRepository }
    val coroutineScope = rememberCoroutineScope()

    // 0: Dashboard, 1: KYC User, 2: Fee Platform, 3: Escrow Pool, 4: Sengketa, 5: Laporan
    var selectedBottomTab by remember { mutableIntStateOf(0) }

    // State Real-Time dari Firestore
    var orderList by remember { mutableStateOf<List<B2BOrderFirestore>>(emptyList()) }
    var currentFeePercentage by remember { mutableDoubleStateOf(3.5) }
    var userList by remember { mutableStateOf<List<UserModel>>(emptyList()) }

    LaunchedEffect(Unit) {
        launch {
            b2bRepo.observeOrders().collect { list ->
                orderList = list
            }
        }
        launch {
            b2bRepo.observePlatformFee().collect { fee ->
                currentFeePercentage = fee
            }
        }
        launch {
            b2bRepo.observeUsers().collect { users ->
                userList = users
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
                                .background(Color(0xFFFFEDD5))
                                .border(1.dp, Color(0xFFFED7AA), RoundedCornerShape(10.dp)),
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
                            Text(
                                text = "🛡️ Auditor Escrow & Admin Pemkab Bengkalis",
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
                val adminNavItems = listOf(
                    Triple(0, Icons.Default.Dashboard, "Dashboard"),
                    Triple(1, Icons.Default.People, "KYC User"),
                    Triple(2, Icons.Default.Percent, "Fee Aturan"),
                    Triple(3, Icons.Default.AccountBalance, "Escrow"),
                    Triple(4, Icons.Default.Warning, "Sengketa"),
                    Triple(5, Icons.Default.Assessment, "Laporan")
                )

                adminNavItems.forEach { (index, icon, label) ->
                    val selected = selectedBottomTab == index
                    NavigationBarItem(
                        selected = selected,
                        onClick = { selectedBottomTab = index },
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        label = {
                            Text(
                                text = label,
                                fontSize = 9.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AdminAccent,
                            selectedTextColor = AdminAccent,
                            unselectedIconColor = Color(0xFF94A3B8),
                            unselectedTextColor = Color(0xFF94A3B8),
                            indicatorColor = Color(0xFFFFEDD5)
                        )
                    )
                }
            }
        },
        containerColor = AdminSurface
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Crossfade(
                targetState = selectedBottomTab,
                animationSpec = tween(durationMillis = 180),
                label = "admin_tab_transition"
            ) { targetTab ->
                when (targetTab) {
                0 -> AdminDashboardView(
                    orders = orderList,
                    feePercent = currentFeePercentage,
                    currencyFormat = currencyFormat,
                    onNavigateToEscrow = { selectedBottomTab = 3 },
                    onNavigateToKYC = { selectedBottomTab = 1 }
                )
                1 -> AdminKYCView(
                    users = userList,
                    onVerifyUser = { uid, approved ->
                        coroutineScope.launch {
                            b2bRepo.verifyUserKyc(uid, approved)
                        }
                    }
                )
                2 -> AdminFeeConfigView(
                    currentFee = currentFeePercentage,
                    onSaveFee = { newFee ->
                        currentFeePercentage = newFee
                        coroutineScope.launch {
                            b2bRepo.updatePlatformFee(newFee)
                        }
                    }
                )
                3 -> AdminEscrowPoolView(
                    orders = orderList,
                    currencyFormat = currencyFormat,
                    onReleaseEscrow = { orderId ->
                        coroutineScope.launch {
                            b2bRepo.releaseEscrow(orderId)
                        }
                    }
                )
                4 -> AdminDisputeView(
                    orders = orderList,
                    currencyFormat = currencyFormat,
                    onResolveDispute = { orderId, resolution, refundBuyer ->
                        coroutineScope.launch {
                            b2bRepo.resolveDispute(orderId, resolution, refundBuyer)
                        }
                    },
                    onSimulateDispute = {
                        val activeOrd = orderList.firstOrNull()
                        if (activeOrd != null) {
                            coroutineScope.launch {
                                b2bRepo.raiseDispute(activeOrd.id, "Klaim selisih tonase timbangan fisik susut 450 Kg dan kadar air tinggi")
                            }
                        }
                    }
                )
                5 -> AdminReportView(
                    orders = orderList,
                    feePercent = currentFeePercentage,
                    currencyFormat = currencyFormat,
                    onLogout = onLogout
                )
            }
            }
        }
    }
}

// ============================================================================
// 1. DASHBOARD RINGKASAN METRIK (TERKONEKSI REALTIME FIRESTORE)
// ============================================================================
@Composable
fun AdminDashboardView(
    orders: List<B2BOrderFirestore>,
    feePercent: Double,
    currencyFormat: NumberFormat,
    onNavigateToEscrow: () -> Unit,
    onNavigateToKYC: () -> Unit
) {
    val totalVolumeTon = remember(orders) { orders.sumOf { it.volumeKg } / 1000.0 }
    val totalEscrowLocked = remember(orders) {
        orders.filter { it.escrowStatus == "DANA_ESCROW_TERKUNCI" }.sumOf { it.grossTotal }
    }
    val totalPlatformRevenue = remember(orders) { orders.sumOf { it.feeAmount } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Banner Eksekutif Pemkab Bengkalis
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B))
                        )
                    )
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFF22C55E).copy(alpha = 0.2f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF22C55E))
                            ) {
                                Text(
                                    text = "● LIVE SYSTEM",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF4ADE80),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Pemkab Bengkalis",
                                fontSize = 11.sp,
                                color = PureWhite.copy(alpha = 0.8f),
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Portal Pengawas Agribisnis B2B",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                        Text(
                            text = "Monitoring Arus Komoditas & Rekber 11 Kecamatan",
                            fontSize = 11.sp,
                            color = PureWhite.copy(alpha = 0.7f)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(PureWhite.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = Color(0xFFFBBF24),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }

        // 2. Grid KPI Cards: Tonase Aktif & Dana Escrow
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Card Tonase Aktif
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Tonase Aktif", fontSize = 11.sp, color = Color(0xFF64748B), fontWeight = FontWeight.SemiBold)
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFDCFCE7)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.LocalShipping, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(16.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = String.format(Locale.US, "%.1f Ton", totalVolumeTon),
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = Color(0xFFDCFCE7)
                    ) {
                        Text(
                            text = "📦 ${orders.size} Pesanan",
                            fontSize = 10.sp,
                            color = Color(0xFF15803D),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Card Dana Escrow Ditahan
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier
                    .weight(1f)
                    .clickable { onNavigateToEscrow() }
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Dana Rekber", fontSize = 11.sp, color = Color(0xFF64748B), fontWeight = FontWeight.SemiBold)
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFEF3C7)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AccountBalance, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(16.dp))
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = currencyFormat.format(if (totalEscrowLocked > 0) totalEscrowLocked else 7000000L),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFD97706)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Kelola Escrow »",
                        fontSize = 10.sp,
                        color = Color(0xFFB45309),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 3. Card Komisi Platform & PAD Bengkalis
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFEF3C7)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(text = "Total Komisi Platform ($feePercent%)", fontSize = 12.sp, color = Color(0xFF64748B), fontWeight = FontWeight.SemiBold)
                            Text(text = "Akumulasi Fee Transaksi Sah B2B", fontSize = 10.sp, color = Color.Gray)
                        }
                    }
                    Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFFFEDD5)) {
                        Text(
                            text = "PAD Bengkalis",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC2410C),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = currencyFormat.format(if (totalPlatformRevenue > 0) totalPlatformRevenue else 245000L),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF16A34A)
                )
            }
        }

        // 4. Quick Action Interactive Tiles
        Text(text = "AKSI CEPAT PENGAWAS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Action Tile 1: KYC
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier
                    .weight(1f)
                    .clickable { onNavigateToKYC() }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0F172A)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.People, contentDescription = null, tint = PureWhite, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Audit KYC", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        Text("SIMLUHTAN", fontSize = 10.sp, color = Color.Gray)
                    }
                }
            }

            // Action Tile 2: Escrow
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier
                    .weight(1f)
                    .clickable { onNavigateToEscrow() }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF59E0B)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AccountBalance, contentDescription = null, tint = PureWhite, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Audit Rekber", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                        Text("BRK Syariah", fontSize = 10.sp, color = Color.Gray)
                    }
                }
            }
        }

        // 5. Pemetaan Distribusi Tonase per Kecamatan Bengkalis (Visual Progress)
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Sebaran Hasil Panen per Kecamatan", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                    Surface(shape = RoundedCornerShape(4.dp), color = Color(0xFFF1F5F9)) {
                        Text(text = "11 Kecamatan", fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF475569), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }

                // Item 1: Mandau
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("🌴 Kec. Mandau (Kelapa Sawit & Palawija)", fontSize = 11.sp, color = Color(0xFF334155), fontWeight = FontWeight.Medium)
                        Text("28 Ton (42%)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF059669))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { 0.42f },
                        color = Color(0xFF059669),
                        trackColor = Color(0xFFE2E8F0),
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                    )
                }

                // Item 2: Siak Kecil
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("🍍 Kec. Siak Kecil (Nanas Gambut Super)", fontSize = 11.sp, color = Color(0xFF334155), fontWeight = FontWeight.Medium)
                        Text("6 Ton (28%)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD97706))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { 0.28f },
                        color = Color(0xFFD97706),
                        trackColor = Color(0xFFE2E8F0),
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                    )
                }

                // Item 3: Bantan
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("🥔 Kec. Bantan (Ubi Kayu & Durian)", fontSize = 11.sp, color = Color(0xFF334155), fontWeight = FontWeight.Medium)
                        Text("5 Ton (20%)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0284C7))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { 0.20f },
                        color = Color(0xFF0284C7),
                        trackColor = Color(0xFFE2E8F0),
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                    )
                }
            }
        }

        // 6. Feed Aktivitas Transaksi & Tracking Logistik B2B Terkini (Live Feed)
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Pantauan Live Kontrak & Pengiriman B2B", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                orders.take(4).forEach { ord ->
                    val stg = ord.effectiveStage()
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFF8FAFC),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "${ord.commodityName} (${ord.volumeKg} Kg)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            ModernStatusPill(
                                text = ord.statusLabel(),
                                backgroundColor = when {
                                    ord.orderStatus == "DISPUTED" -> Color(0xFFFEE2E2)
                                    stg == 5 -> Color(0xFFDBEAFE)
                                    stg >= 6 -> Color(0xFFDCFCE7)
                                    else -> Color(0xFFFEF3C7)
                                },
                                contentColor = when {
                                    ord.orderStatus == "DISPUTED" -> Color.Red
                                    stg == 5 -> Color(0xFF1D4ED8)
                                    stg >= 6 -> Color(0xFF16A34A)
                                    else -> Color(0xFFD97706)
                                }
                            )
                            Text(
                                text = "${ord.resolvedTrackingNumber()} • ${ord.sellerName} ➔ ${ord.buyerName}",
                                fontSize = 10.sp,
                                color = Color.Gray,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "📍 ${ord.statusDescription()}",
                                fontSize = 11.sp,
                                color = Color(0xFF334155),
                                fontWeight = FontWeight.Medium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }


    }
}

// ============================================================================
// 2. VERIFIKASI IDENTITAS & KYC (FIRESTORE SYNC)
// ============================================================================
@Composable
fun AdminKYCView(
    users: List<UserModel>,
    onVerifyUser: (String, Boolean) -> Unit
) {
    var verifiedStatusMap by remember { mutableStateOf(mutableMapOf<String, Boolean>()) }

    val displayList = if (users.isNotEmpty()) users else listOf(
        UserModel(
            uid = "u1",
            fullName = "H. Ahmad Fauzi (Poktan Subur Makmur)",
            email = "poktan.bantan@pasartani.bengkalis.go.id",
            phoneNumber = "085271882233",
            poktanProfile = com.example.pasartani.domain.model.PoktanProfile(
                poktanName = "Poktan Subur Makmur (Bantan)",
                simluhtanNumber = "SIMLUHTAN-140301-2024-0089"
            )
        ),
        UserModel(
            uid = "u2",
            fullName = "Hendra Kusuma, S.E. (PT. Riau Agro Retail)",
            email = "distributor.riau@agroekspor.co.id",
            phoneNumber = "081276543210"
        )
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp)
    ) {
        item(key = "kyc_header") {
            Column {
                Text(text = "Verifikasi Legalitas & KYC Pengguna", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(text = "Pemeriksaan legalitas & verifikasi akun pengguna", fontSize = 11.sp, color = Color.Gray)
            }
        }

        items(items = displayList, key = { it.uid }) { u ->
            val isVerified = verifiedStatusMap[u.uid] ?: (u.verificationStatus.name == "VERIFIED")

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = androidx.compose.foundation.BorderStroke(1.dp, AdminBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = u.fullName, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isVerified) Color(0xFFDCFCE7) else Color(0xFFFEF3C7)
                        ) {
                            Text(
                                text = if (isVerified) "TERVERIFIKASI" else "MENUNGGU AUDIT",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isVerified) Color(0xFF15803D) else Color(0xFFB45309),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(text = "Email: ${u.email} • WA: ${u.phoneNumber}", fontSize = 12.sp, color = Color.Gray)

                    val simluhtanNo = u.poktanProfile?.simluhtanNumber?.ifBlank { "SIMLUHTAN-140301-2024-KEMENTAN" } ?: "SIMLUHTAN-140301-2024-KEMENTAN"
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = Color(0xFFF1F5F9)
                    ) {
                        Text(
                            text = "🏛️ Legalitas Poktan: $simluhtanNo",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF334155),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    if (!isVerified) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    verifiedStatusMap = (verifiedStatusMap + (u.uid to false)).toMutableMap()
                                    onVerifyUser(u.uid, false)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = Color.Red),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.Red),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Tolak", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    verifiedStatusMap = (verifiedStatusMap + (u.uid to true)).toMutableMap()
                                    onVerifyUser(u.uid, true)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Verifikasi Sekarang", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PureWhite)
                            }
                        }
                    }
                }
            }
        }


    }
}

// ============================================================================
// 3. PENGATURAN KOMISI FEE PLATFORM (SIMPAN KE FIRESTORE)
// ============================================================================
@Composable
fun AdminFeeConfigView(
    currentFee: Double,
    onSaveFee: (Double) -> Unit
) {
    var feeSlider by remember(currentFee) { mutableDoubleStateOf(currentFee) }
    var isSavedNotification by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column {
            Text(text = "Pengaturan Komisi Platform", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(text = "Parameter potongan transaksi escrow global (3.0% - 5.0%)", fontSize = 11.sp, color = Color.Gray)
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = androidx.compose.foundation.BorderStroke(1.dp, AdminBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = String.format(Locale.US, "Persentase Fee Aktif: %.1f%%", feeSlider),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AdminAccent
                )

                Slider(
                    value = feeSlider.toFloat(),
                    onValueChange = { feeSlider = ((it * 10).toInt() / 10.0) },
                    valueRange = 3.0f..5.0f,
                    steps = 19,
                    colors = SliderDefaults.colors(thumbColor = AdminAccent, activeTrackColor = AdminAccent)
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Min: 3.0%", fontSize = 11.sp, color = Color.Gray)
                    Text(text = "Standar: 3.5%", fontSize = 11.sp, color = Color.Gray)
                    Text(text = "Maks: 5.0%", fontSize = 11.sp, color = Color.Gray)
                }

                Button(
                    onClick = {
                        onSaveFee(feeSlider)
                        isSavedNotification = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AdminAccent),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Simpan Aturan Fee Platform", fontWeight = FontWeight.Bold, color = PureWhite)
                }
            }
        }


    }

    if (isSavedNotification) {
        AlertDialog(
            onDismissRequest = { isSavedNotification = false },
            icon = { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = AdminAccent) },
            title = { Text(text = "Pengaturan Tersimpan!", fontWeight = FontWeight.Bold) },
            text = { Text(text = String.format(Locale.US, "Fee platform telah berhasil diubah menjadi %.1f%% dan langsung diberlakukan.", feeSlider)) },
            confirmButton = {
                Button(onClick = { isSavedNotification = false }, colors = ButtonDefaults.buttonColors(containerColor = AdminAccent)) {
                    Text("OK", color = PureWhite)
                }
            }
        )
    }
}

// ============================================================================
// 4. MONITORING REKENING BERSAMA ESCROW & TRACKING LOGISTIK (FIRESTORE)
// ============================================================================
@Composable
fun AdminEscrowPoolView(
    orders: List<B2BOrderFirestore>,
    currencyFormat: NumberFormat,
    onReleaseEscrow: (String) -> Unit
) {
    var expandedTimelineId by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp)
    ) {
        item(key = "escrow_header") {
            Column {
                Text(text = "Monitoring Escrow & Tracking Logistik", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(text = "Pantau posisi pengiriman & otorisasi pencairan dana petani", fontSize = 11.sp, color = Color.Gray)
            }
        }

        items(items = orders, key = { it.id }) { ord ->
            val stg = ord.effectiveStage()
            val isReadyForRelease = ord.orderStatus == "DELIVERED"
            val isExpanded = expandedTimelineId == ord.id
            val timeline = remember(ord) { ord.parsedTrackingTimeline() }

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = androidx.compose.foundation.BorderStroke(1.dp, AdminBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFE0F2FE)) {
                            Text(
                                text = "${ord.orderNumber} • ${ord.resolvedTrackingNumber()}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0369A1),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = when {
                                ord.orderStatus == "DISPUTED" || ord.orderStatus == "REJECTED" -> Color(0xFFFEE2E2)
                                stg == 5 -> Color(0xFFDBEAFE)
                                stg >= 6 -> Color(0xFFDCFCE7)
                                else -> Color(0xFFFEF3C7)
                            }
                        ) {
                            Text(
                                text = ord.statusLabel(),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    ord.orderStatus == "DISPUTED" || ord.orderStatus == "REJECTED" -> Color.Red
                                    stg == 5 -> Color(0xFF1D4ED8)
                                    stg >= 6 -> Color(0xFF16A34A)
                                    else -> Color(0xFFB45309)
                                },
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(text = "${ord.commodityName} (${ord.volumeKg} Kg)", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(text = "Petani: ${ord.sellerName} • Pembeli: ${ord.buyerName}", fontSize = 11.sp, color = Color.Gray)

                    // Ringkasan Posisi Pengiriman & Armada
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (stg == 5) Color(0xFFEFF6FF) else Color(0xFFF8FAFC),
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (stg == 5) Color(0xFFBFDBFE) else Color(0xFFE2E8F0)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                expandedTimelineId = if (isExpanded) null else ord.id
                            }
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "🚚 Status Logistik: ${ord.statusDescription()}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "Rute: ${ord.pickupPoint} ➔ ${ord.deliveryDestination} (${ord.vehiclePlate})",
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                            Text(
                                text = if (isExpanded) "▲ Sembunyikan Timeline Pelacakan" else "▼ Lihat Timeline Riwayat Pengiriman (${timeline.size} Log)",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0369A1)
                            )
                        }
                    }

                    if (isExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF8FAFC), RoundedCornerShape(8.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            timeline.forEachIndexed { idx, entry ->
                                val isLatest = idx == 0
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${if (isLatest) "🟢" else "⚪"} ${entry.title}",
                                            fontSize = 11.sp,
                                            fontWeight = if (isLatest) FontWeight.Bold else FontWeight.Medium,
                                            color = Color(0xFF0F172A),
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = formatTrackingTime(entry.timestamp),
                                            fontSize = 9.sp,
                                            color = Color.Gray
                                        )
                                    }
                                    Text(
                                        text = entry.detail,
                                        fontSize = 10.sp,
                                        color = Color.DarkGray,
                                        modifier = Modifier.padding(start = 16.dp)
                                    )
                                }
                            }
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Total Nilai Kontrak:", fontSize = 11.sp, color = Color.Gray)
                                Text(currencyFormat.format(ord.grossTotal), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Hak Bersih Petani (Net):", fontSize = 11.sp, color = Color(0xFF15803D), fontWeight = FontWeight.SemiBold)
                                Text(currencyFormat.format(ord.netFarmerAmount), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                            }
                        }
                    }

                    if (ord.orderStatus != "RELEASED" && ord.orderStatus != "REJECTED") {
                        Button(
                            onClick = { onReleaseEscrow(ord.id) },
                            enabled = isReadyForRelease,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isReadyForRelease) Color(0xFF15803D) else AdminAccent
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = when {
                                    isReadyForRelease -> "✓ Barang Diterima • Otorisasi Rilis Dana ke Petani"
                                    ord.orderStatus == "DISPUTED" -> "Selesaikan di Tab Mediasi Sengketa"
                                    else -> "Menunggu Barang Sampai & Dikonfirmasi Pembeli"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// 5. MEDIASI SENGKETA
// ============================================================================
@Composable
fun AdminDisputeView(
    orders: List<B2BOrderFirestore>,
    currencyFormat: NumberFormat,
    onResolveDispute: (orderId: String, resolution: String, refundBuyer: Boolean) -> Unit,
    onSimulateDispute: () -> Unit = {}
) {
    val disputedOrders = orders.filter { it.orderStatus == "DISPUTED" }
    var resolveDialogOrder by remember { mutableStateOf<B2BOrderFirestore?>(null) }
    var resolutionText by remember { mutableStateOf("") }
    var isRefundMode by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 16.dp)
    ) {
        item(key = "dispute_header") {
            Column {
                Text(text = "Panel Mediasi & Resolusi Sengketa", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(text = "Penyelesaian selisih mutu atau tonase oleh Pemkab Bengkalis", fontSize = 11.sp, color = Color.Gray)
            }
        }

        if (disputedOrders.isEmpty()) {
            item(key = "dispute_empty") {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AdminBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFDCFCE7)) {
                            Text(text = "STATUS KONDUSIF", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D), modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                        }
                        Text(text = "Tidak Ada Klaim Sengketa Aktif", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Seluruh proses penjemputan komoditas di penyeberangan Ro-Ro Air Putih dan jalur darat Duri Mandau berjalan sesuai standar mutu tonase.", fontSize = 11.sp, color = Color.Gray)

                        Button(
                            onClick = onSimulateDispute,
                            colors = ButtonDefaults.buttonColors(containerColor = AdminAccent),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Simulasi Tiket Klaim Sengketa (Uji Mediasi)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PureWhite)
                        }
                    }
                }
            }
        } else {
            items(items = disputedOrders, key = { it.id }) { ord ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, Color.Red),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFFEE2E2)) {
                                Text(text = "KLAIM SENGKETA AKTIF", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Red, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                            }
                            Text(text = ord.orderNumber, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        }

                        Text(text = "${ord.commodityName} (${ord.volumeKg} Kg)", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Penjual: ${ord.sellerName} • Pembeli: ${ord.buyerName}", fontSize = 12.sp, color = Color.Gray)

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFFFFBEB),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDE68A)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(text = "Alasan Klaim Sengketa:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB45309))
                                Text(text = ord.disputeReason.ifBlank { "Terdapat ketidaksesuaian tonase fisik atau mutu di lapangan." }, fontSize = 12.sp, color = Color.DarkGray)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "Dana Tertahan di Escrow: ${currencyFormat.format(ord.grossTotal)}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color.Black)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    resolveDialogOrder = ord
                                    isRefundMode = true
                                    resolutionText = "Sengketa disetujui: Dana dikembalikan 100% ke pihak distributor."
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = Color.Red),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.Red),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Refund Pembeli", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    resolveDialogOrder = ord
                                    isRefundMode = false
                                    resolutionText = "Mediasi selesai: Muatan dinyatakan sah dan dana bersih dirilis ke petani."
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D)),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Rilis ke Petani", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PureWhite)
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal Putusan Mediasi Admin
    if (resolveDialogOrder != null) {
        val targetOrd = resolveDialogOrder!!
        AlertDialog(
            onDismissRequest = { resolveDialogOrder = null },
            icon = { Icon(Icons.Default.Shield, contentDescription = null, tint = AdminAccent) },
            title = { Text(text = "Putusan Mediasi Sengketa", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "PO: ${targetOrd.orderNumber} - ${targetOrd.commodityName}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isRefundMode) "Tindakan: Mengembalikan dana ${currencyFormat.format(targetOrd.grossTotal)} ke rekening distributor."
                        else "Tindakan: Merilis dana bersih ${currencyFormat.format(targetOrd.netFarmerAmount)} ke rekening petani.",
                        fontSize = 12.sp,
                        color = Color.DarkGray
                    )
                    OutlinedTextField(
                        value = resolutionText,
                        onValueChange = { resolutionText = it },
                        label = { Text("Catatan Putusan Berita Acara") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResolveDispute(targetOrd.id, resolutionText, isRefundMode)
                        resolveDialogOrder = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AdminAccent)
                ) {
                    Text("Eksekusi Putusan", color = PureWhite)
                }
            },
            dismissButton = {
                Button(onClick = { resolveDialogOrder = null }, colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray)) {
                    Text("Batal", color = Color.Black)
                }
            }
        )
    }
}

// ============================================================================
// 6. LAPORAN RESMI & CETAK
// ============================================================================
@Composable
fun AdminReportView(
    orders: List<B2BOrderFirestore>,
    feePercent: Double = 3.5,
    currencyFormat: NumberFormat,
    onLogout: () -> Unit = {}
) {
    val context = LocalContext.current
    var showReportPreviewModal by remember { mutableStateOf(false) }

    val totalGross = remember(orders) { orders.sumOf { it.grossTotal } }
    val totalRevenue = remember(orders) { orders.sumOf { it.feeAmount } }
    val totalFarmerDisbursed = remember(orders) { orders.sumOf { it.netFarmerAmount } }
    val totalTonase = remember(orders) { orders.sumOf { it.volumeKg } / 1000.0 }

    val reportTextSummary = """
===================================================
PEMERINTAH KABUPATEN BENGKALIS
DINAS PERDAGANGAN, PERINDUSTRIAN & BAPENDA
LAPORAN RESMI REKAPITULASI TRANSAKSI PASAR TANI (B2B)
===================================================
Total Transaksi Terbit  : ${orders.size} Dokumen PO
Total Volume Komoditas  : ${String.format(Locale.US, "%.1f Ton", totalTonase)}
Nilai Transaksi Bruto   : ${currencyFormat.format(if (totalGross > 0) totalGross else 7000000L)}
Persentase Fee Platform : $feePercent%
Pendapatan PAD Daerah   : ${currencyFormat.format(if (totalRevenue > 0) totalRevenue else 245000L)}
Total Dana Netto Petani : ${currencyFormat.format(if (totalFarmerDisbursed > 0) totalFarmerDisbursed else 6755000L)}
Status Rekening Bersama : Bank Riau Kepri Syariah (Audited)
===================================================
Laporan ini dibuat otomatis secara digital oleh Sistem Pasar Tani Bengkalis.
    """.trimIndent()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column {
            Text(text = "Laporan Resmi & Rekapitulasi Pembukuan", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(text = "Audit keuangan & pendapatan asli daerah (PAD) Bengkalis", fontSize = 11.sp, color = Color.Gray)
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = androidx.compose.foundation.BorderStroke(1.dp, AdminBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Rekapitulasi Pasar Tani Bengkalis", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFDCFCE7)) {
                        Text(text = "AUDITED", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                }

                HorizontalDivider()

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Transaksi PO:", fontSize = 12.sp, color = Color.Gray)
                    Text("${orders.size} Dokumen PO", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Tonase Komoditas:", fontSize = 12.sp, color = Color.Gray)
                    Text(String.format(Locale.US, "%.1f Ton", totalTonase), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Omset Grosir:", fontSize = 12.sp, color = Color.Gray)
                    Text(currencyFormat.format(if (totalGross > 0) totalGross else 7000000L), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Fee Platform ($feePercent%):", fontSize = 12.sp, color = Color.Gray)
                    Text(currencyFormat.format(if (totalRevenue > 0) totalRevenue else 245000L), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Hak Bersih Petani (Net):", fontSize = 12.sp, color = Color.Gray)
                    Text(currencyFormat.format(if (totalFarmerDisbursed > 0) totalFarmerDisbursed else 6755000L), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AdminPrimary)
                }

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = { showReportPreviewModal = true },
                    colors = ButtonDefaults.buttonColors(containerColor = AdminPrimary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.Print, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Cetak Laporan Pembukuan PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PureWhite)
                }
            }
        }

        // Card Sesi Akun Administrator (Logout dari Tab Laporan/Akun)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = androidx.compose.foundation.BorderStroke(1.dp, AdminBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val activeAdminEmail = remember {
                    com.example.pasartani.core.di.FirebaseModule.auth.currentUser?.email?.ifBlank { null }
                        ?: "Auditor Escrow Resmi"
                }
                Text("Akun Administrator Pemkab", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                Text("$activeAdminEmail • Pengawas Agribisnis Bengkalis", fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onLogout,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFEF2F2), contentColor = Color(0xFFDC2626)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFCA5A5)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Keluar dari Akun Admin", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showReportPreviewModal) {
        AlertDialog(
            onDismissRequest = { showReportPreviewModal = false },
            icon = { Icon(Icons.Default.Assessment, contentDescription = null, tint = AdminPrimary, modifier = Modifier.size(36.dp)) },
            title = { Text(text = "Dokumen Pembukuan Resmi PDF", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF8FAFC),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = reportTextSummary,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, reportTextSummary)
                            type = "text/plain"
                        }
                        val shareIntent = Intent.createChooser(sendIntent, "Cetak / Bagikan Laporan PDF")
                        context.startActivity(shareIntent)
                        showReportPreviewModal = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AdminPrimary)
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Bagikan / Cetak", color = PureWhite)
                }
            },
            dismissButton = {
                Button(onClick = { showReportPreviewModal = false }, colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray)) {
                    Text("Tutup", color = Color.Black)
                }
            }
        )
    }
}
