package com.example.pasartani.presentation.actors.petani

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale

// ============================================================================
// DATA MODELS & MOCK DATA (KHAS BENGKALIS B2B)
// ============================================================================
data class FarmerCropItem(
    val id: String,
    val name: String,
    val variety: String,
    val location: String,
    val stockKg: Int,
    val pricePerKg: Long,
    val status: CropStatus,
    val harvestDate: String
)

enum class CropStatus(val label: String, val color: Color, val containerColor: Color) {
    SIAP_ANGKUT("Siap Angkut", Color(0xFF059669), Color(0xFFD1FAE5)),
    PRA_PANEN("Pra-Panen (3 Hari)", Color(0xFFD97706), Color(0xFFFEF3C7)),
    TERKONTRAK("Terkontrak B2B", Color(0xFF2563EB), Color(0xFFDBEAFE))
}

val MOCK_FARMER_CROPS = listOf(
    FarmerCropItem(
        id = "CR-01",
        name = "Nanas Madu Gambut Super",
        variety = "Klon Madu Bengkalis Grade A",
        location = "Kec. Bantan (Lahan Gambut Lestari)",
        stockKg = 8500,
        pricePerKg = 3400,
        status = CropStatus.SIAP_ANGKUT,
        harvestDate = "Panen Raya: Hari Ini"
    ),
    FarmerCropItem(
        id = "CR-02",
        name = "Talas Pratama Unggul",
        variety = "Umbi Super B2B Export Quality",
        location = "Kec. Mandau (Kelompok Tani Sejahtera)",
        stockKg = 12000,
        pricePerKg = 4800,
        status = CropStatus.PRA_PANEN,
        harvestDate = "Est. Panen: 3 Hari Lagi"
    ),
    FarmerCropItem(
        id = "CR-03",
        name = "Ubi Kayu Singkong Gajah",
        variety = "Kadar Pati Tinggi 32%",
        location = "Kec. Bukit Batu (Sentra Industri Tapioka)",
        stockKg = 25000,
        pricePerKg = 1350,
        status = CropStatus.TERKONTRAK,
        harvestDate = "Terkontrak PT Riau Pangan"
    )
)

// ============================================================================
// MAIN COMPONENT: FARMER DASHBOARD SCREEN
// ============================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmerDashboardScreen(
    farmerName: String = "Pak H. Mahmud Syukri",
    poktanName: String = "Poktan Bantan Berseri",
    onLogoutClick: () -> Unit = {}
) {
    // Theme Tokens
    val emeraldPrimary = Color(0xFF10B981)
    val deepForest = Color(0xFF064E3B)
    val softMint = Color(0xFFD1FAE5)
    val surfaceBg = Color(0xFFF8FAFC)
    val textDark = Color(0xFF0F172A)
    val textMuted = Color(0xFF64748B)

    // Interactive States
    var selectedBottomTab by remember { mutableIntStateOf(0) } // 0: Beranda, 1: Panen, 2: Pesanan, 3: Kas
    var showAddHarvestSheet by remember { mutableStateOf(false) }
    var showQrScannerModal by remember { mutableStateOf(false) }
    var showToastNotification by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf("") }

    // Shimmer transition for Hero Card
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val shimmerTranslate by infiniteTransition.animateFloat(
        initialValue = -300f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_anim"
    )

    val currencyFormat = remember {
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
            maximumFractionDigits = 0
        }
    }

    // Auto-dismiss toast
    LaunchedEffect(showToastNotification) {
        if (showToastNotification) {
            delay(3000)
            showToastNotification = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(surfaceBg)
    ) {
        // SCROLLABLE CONTENT
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 120.dp)
        ) {
            // HEADER BAR
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "PASAR TANI",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = deepForest,
                                letterSpacing = 1.5.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = softMint
                            ) {
                                Text(
                                    text = "B2B BENGKALIS",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = deepForest,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = farmerName,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = textDark
                        )
                        Text(
                            text = poktanName,
                            fontSize = 12.sp,
                            color = textMuted
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // QR Scanner Quick Button
                        IconButton(
                            onClick = { showQrScannerModal = true },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(BorderStroke(1.dp, Color(0xFFE2E8F0)), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.QrCodeScanner,
                                contentDescription = "Scan Serah Terima",
                                tint = deepForest,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Notification Icon
                        IconButton(
                            onClick = {
                                toastMessage = "Tidak ada penawaran tertunda saat ini"
                                showToastNotification = true
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(BorderStroke(1.dp, Color(0xFFE2E8F0)), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = "Notifikasi",
                                tint = textDark,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // TOP HERO CARD (EMERALD GRADIENT WITH SHIMMER)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(26.dp)),
                        shape = RoundedCornerShape(26.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFF064E3B), // Deep Forest
                                            Color(0xFF047857), // Emerald 700
                                            Color(0xFF0D9488)  // Teal 600
                                        ),
                                        start = Offset(0f, 0f),
                                        end = Offset(1000f, 800f)
                                    )
                                )
                                .drawBehind {
                                    // Animated shimmer sheen overlay
                                    drawRect(
                                        brush = Brush.linearGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color.White.copy(alpha = 0.12f),
                                                Color.Transparent
                                            ),
                                            start = Offset(shimmerTranslate, 0f),
                                            end = Offset(shimmerTranslate + 200f, size.height)
                                        )
                                    )
                                }
                                .padding(24.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(Color.White.copy(alpha = 0.18f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Wallet,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "Saldo Siap Cair (Escrow)",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color.White.copy(alpha = 0.85f)
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFF10B981).copy(alpha = 0.35f),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Shield,
                                                contentDescription = null,
                                                tint = Color(0xFFA7F3D0),
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Terlindungi 100%",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFA7F3D0)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = currencyFormat.format(48750000),
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    letterSpacing = (-0.5).sp
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                // Metrics Strip inside Hero Card
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.Black.copy(alpha = 0.20f))
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Penjualan Bulan Ini",
                                            fontSize = 11.sp,
                                            color = Color.White.copy(alpha = 0.75f)
                                        )
                                        Text(
                                            text = "14.2 Ton Panen",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(28.dp)
                                            .background(Color.White.copy(alpha = 0.2f))
                                    )

                                    Column {
                                        Text(
                                            text = "Harga Rata-Rata",
                                            fontSize = 11.sp,
                                            color = Color.White.copy(alpha = 0.75f)
                                        )
                                        Text(
                                            text = "Rp 3.430 / Kg",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFA7F3D0)
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(28.dp)
                                            .background(Color.White.copy(alpha = 0.2f))
                                    )

                                    Column {
                                        Text(
                                            text = "Transaksi Selesai",
                                            fontSize = 11.sp,
                                            color = Color.White.copy(alpha = 0.75f)
                                        )
                                        Text(
                                            text = "8 Kontrak",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                // Hero Action Buttons
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            toastMessage = "Pengajuan pencairan dana Rp 48.750.000 dikirim ke Bank Riau Kepri Syariah"
                                            showToastNotification = true
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(46.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.White,
                                            contentColor = deepForest
                                        ),
                                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                                    ) {
                                        Text(
                                            text = "Cairkan Saldo",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            toastMessage = "Membuka riwayat buku kas Poktan Bantan"
                                            showToastNotification = true
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(46.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.White.copy(alpha = 0.18f),
                                            contentColor = Color.White
                                        ),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                                    ) {
                                        Text(
                                            text = "Buku Kas Tani",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ACTIVE LOGISTICS TRACKING (STATUS STEPPER PENJEMPUTAN)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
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
                                        .background(Color(0xFFE0F2FE)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalShipping,
                                        contentDescription = null,
                                        tint = Color(0xFF0284C7),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Status Penjemputan Logistik",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = textDark
                                    )
                                    Text(
                                        text = "PO #B2B-9842 • 8.5 Ton Nanas Madu",
                                        fontSize = 11.sp,
                                        color = textMuted
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFECFDF5)
                            ) {
                                Text(
                                    text = "DRIVER ON THE WAY",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF059669),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Visual Stepper Component
                        PickupStepperWidget(currentStep = 2)

                        Spacer(modifier = Modifier.height(14.dp))

                        // Driver & Vehicle Card
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFF8FAFC))
                                .border(BorderStroke(1.dp, Color(0xFFE2E8F0)), RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF0F172A)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "IH",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Bang Ilham (Truk Canter BM 8412 DY)",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = textDark
                                    )
                                    Text(
                                        text = "Titik Kumpul: Kebun Bantan Sari KM 4",
                                        fontSize = 11.sp,
                                        color = textMuted
                                    )
                                }
                            }

                            Button(
                                onClick = { showQrScannerModal = true },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF064E3B),
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.QrCodeScanner,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "Scan QR", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // SECTION HEADER: HASIL PANEN TERDAFTAR
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Katalog Hasil Panen Anda",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = textDark
                        )
                        Text(
                            text = "Tersinkronisasi langsung ke Distributor Pekanbaru & Dumai",
                            fontSize = 11.sp,
                            color = textMuted
                        )
                    }

                    Text(
                        text = "Lihat Semua",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF059669),
                        modifier = Modifier.clickable {
                            toastMessage = "Membuka seluruh daftar panen"
                            showToastNotification = true
                        }
                    )
                }
            }

            // CROP CARDS LIST
            items(MOCK_FARMER_CROPS) { crop ->
                FarmerCropCard(
                    crop = crop,
                    currencyFormat = currencyFormat,
                    onEditClick = {
                        toastMessage = "Mengedit data ${crop.name}"
                        showToastNotification = true
                    }
                )
            }
        }

        // DYNAMIC TOAST NOTIFICATION BANNER (TOP)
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
                color = Color(0xFF0F172A),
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
                        tint = Color(0xFF10B981),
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

        // QUICK ACTION FLOATING BOTTOM NAVBAR
        FloatingBottomNavBar(
            selectedTab = selectedBottomTab,
            onTabSelected = { selectedBottomTab = it },
            onAddHarvestClick = { showAddHarvestSheet = true },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 16.dp, start = 20.dp, end = 20.dp)
        )

        // MODAL BOTTOM SHEET: UNGGAH HASIL PANEN
        if (showAddHarvestSheet) {
            AddHarvestBottomSheet(
                onDismiss = { showAddHarvestSheet = false },
                onSuccessSubmit = { newCropName ->
                    showAddHarvestSheet = false
                    toastMessage = "Berhasil menerbitkan komoditas '$newCropName' ke pasar grosir!"
                    showToastNotification = true
                }
            )
        }

        // MODAL FULLSCREEN: QR SCANNER PENJEMPUTAN
        if (showQrScannerModal) {
            QrScannerDialog(
                onDismiss = { showQrScannerModal = false },
                onVerified = {
                    showQrScannerModal = false
                    toastMessage = "Serah terima muatan berhasil diverifikasi! Dana escrow siap dicairkan."
                    showToastNotification = true
                }
            )
        }
    }
}

// ============================================================================
// SUB-COMPONENTS: CROP CARD
// ============================================================================
@Composable
fun FarmerCropCard(
    crop: FarmerCropItem,
    currencyFormat: NumberFormat,
    onEditClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 7.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = crop.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = crop.variety,
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = crop.status.containerColor
                ) {
                    Text(
                        text = crop.status.label,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = crop.status.color,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF8FAFC))
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Estimasi Stok", fontSize = 10.sp, color = Color(0xFF64748B))
                    Text(
                        text = "${NumberFormat.getNumberInstance().format(crop.stockKg)} Kg",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                }

                Column {
                    Text(text = "Harga Patokan", fontSize = 10.sp, color = Color(0xFF64748B))
                    Text(
                        text = "${currencyFormat.format(crop.pricePerKg)} / Kg",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF059669)
                    )
                }

                Column {
                    Text(text = "Status Panen", fontSize = 10.sp, color = Color(0xFF64748B))
                    Text(
                        text = crop.harvestDate,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF0F172A)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = Color(0xFF94A3B8),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = crop.location,
                        fontSize = 11.sp,
                        color = Color(0xFF64748B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = "Kelola Lot",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF059669),
                    modifier = Modifier.clickable { onEditClick() }
                )
            }
        }
    }
}

// ============================================================================
// SUB-COMPONENTS: PICKUP STEPPER WIDGET
// ============================================================================
@Composable
fun PickupStepperWidget(currentStep: Int) {
    val steps = listOf("Pra-Panen", "Siap Angkut", "Driver Tiba")

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, stepName ->
            val stepNumber = index + 1
            val isCompleted = stepNumber < currentStep
            val isActive = stepNumber == currentStep

            val circleColor = when {
                isCompleted -> Color(0xFF10B981)
                isActive -> Color(0xFF0284C7)
                else -> Color(0xFFE2E8F0)
            }

            val textColor = when {
                isCompleted || isActive -> Color(0xFF0F172A)
                else -> Color(0xFF94A3B8)
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(circleColor),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Text(
                            text = "$stepNumber",
                            color = if (isActive) Color.White else Color(0xFF64748B),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = stepName,
                    fontSize = 10.sp,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                    color = textColor,
                    textAlign = TextAlign.Center
                )
            }

            // Connector Line between steps
            if (index < steps.size - 1) {
                Box(
                    modifier = Modifier
                        .height(3.dp)
                        .weight(0.8f)
                        .offset(y = (-10).dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            if (stepNumber < currentStep) Color(0xFF10B981) else Color(0xFFE2E8F0)
                        )
                )
            }
        }
    }
}

// ============================================================================
// SUB-COMPONENTS: FLOATING BOTTOM NAVBAR
// ============================================================================
@Composable
fun FloatingBottomNavBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onAddHarvestClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            // Tab 0: Beranda
            NavBarItem(
                icon = Icons.Rounded.Agriculture,
                label = "Beranda",
                isSelected = selectedTab == 0,
                onClick = { onTabSelected(0) }
            )

            // Tab 1: Hasil Panen
            NavBarItem(
                icon = Icons.Rounded.Inventory2,
                label = "Panen",
                isSelected = selectedTab == 1,
                onClick = { onTabSelected(1) }
            )

            // HERO BUTTON: TAMBAH PANEN
            val interactionSource = remember { MutableInteractionSource() }
            val isPressed by interactionSource.collectIsPressedAsState()
            val scale by animateFloatAsState(
                targetValue = if (isPressed) 0.90f else 1.0f,
                animationSpec = spring(dampingRatio = 0.4f),
                label = "button_scale"
            )

            Box(
                modifier = Modifier
                    .offset(y = (-14).dp)
                    .scale(scale)
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF10B981),
                                Color(0xFF047857)
                            )
                        )
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) { onAddHarvestClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Tambah Panen",
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }

            // Tab 2: Pesanan & Nego
            NavBarItem(
                icon = Icons.Rounded.LocalShipping,
                label = "Pesanan",
                isSelected = selectedTab == 2,
                onClick = { onTabSelected(2) }
            )

            // Tab 3: Kas / Dompet
            NavBarItem(
                icon = Icons.Rounded.Wallet,
                label = "Buku Kas",
                isSelected = selectedTab == 3,
                onClick = { onTabSelected(3) }
            )
        }
    }
}

@Composable
fun NavBarItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val tintColor = if (isSelected) Color(0xFF064E3B) else Color(0xFF94A3B8)
    val fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tintColor,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = fontWeight,
            color = tintColor
        )
    }
}

// ============================================================================
// MODAL BOTTOM SHEET: TAMBAH HASIL PANEN
// ============================================================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddHarvestBottomSheet(
    onDismiss: () -> Unit,
    onSuccessSubmit: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var commodityName by remember { mutableStateOf("Nanas Madu Gambut Super") }
    var stockInput by remember { mutableStateOf("5000") }
    var priceInput by remember { mutableStateOf("3200") }
    var selectedVariety by remember { mutableStateOf("Grade A Ekspor") }
    var selectedLocation by remember { mutableStateOf("Bantan Sari (Akses Truk Canter)") }

    val varieties = listOf("Grade A Ekspor", "Grade B Standar", "Industri Pengolahan")
    val locations = listOf(
        "Bantan Sari (Akses Truk Canter)",
        "Kebun Pinggir KM 12",
        "Bukit Batu Lintas Selat"
    )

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
                        text = "Unggah Hasil Panen Baru",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = "Publikasi instan ke jaringan distributor se-Riau",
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

            // PHOTO UPLOAD MOCK CARD
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFFF1F5F9))
                    .border(
                        BorderStroke(1.5.dp, Color(0xFFCBD5E1)),
                        RoundedCornerShape(18.dp)
                    )
                    .clickable { },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoCamera,
                        contentDescription = null,
                        tint = Color(0xFF059669),
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Ambil Foto Hasil Panen di Kebun",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = "Foto asli meningkatkan kepercayaan distributor hingga 94%",
                        fontSize = 10.sp,
                        color = Color(0xFF64748B)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // COMMODITY NAME INPUT
            Text(text = "Nama Komoditas", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = commodityName,
                onValueChange = { commodityName = it },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF10B981),
                    unfocusedBorderColor = Color(0xFFE2E8F0)
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            // VARIETY PILLS
            Text(text = "Pilih Kategori Mutu (Grade)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                varieties.forEach { variety ->
                    FilterChip(
                        selected = selectedVariety == variety,
                        onClick = { selectedVariety = variety },
                        label = { Text(text = variety, fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFD1FAE5),
                            selectedLabelColor = Color(0xFF064E3B)
                        ),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // STOCK & PRICE ROW
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Estimasi Tonase (Kg)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = stockInput,
                        onValueChange = { stockInput = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF10B981),
                            unfocusedBorderColor = Color(0xFFE2E8F0)
                        )
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Target Harga / Kg", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = priceInput,
                        onValueChange = { priceInput = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF10B981),
                            unfocusedBorderColor = Color(0xFFE2E8F0)
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // PICK-UP LOCATION PILLS
            Text(text = "Titik Kumpul / Pick-up Point", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                locations.forEach { loc ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedLocation = loc },
                        color = if (selectedLocation == loc) Color(0xFFECFDF5) else Color(0xFFF8FAFC),
                        border = BorderStroke(
                            1.dp,
                            if (selectedLocation == loc) Color(0xFF10B981) else Color(0xFFE2E8F0)
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = if (selectedLocation == loc) Color(0xFF059669) else Color(0xFF94A3B8),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = loc,
                                fontSize = 12.sp,
                                fontWeight = if (selectedLocation == loc) FontWeight.Bold else FontWeight.Normal,
                                color = if (selectedLocation == loc) Color(0xFF064E3B) else Color(0xFF0F172A)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // SUBMIT BUTTON
            Button(
                onClick = { onSuccessSubmit(commodityName) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF064E3B),
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Publikasikan ke Pasar Grosir Sekarang",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ============================================================================
// MODAL FULLSCREEN: QR SCANNER PENJEMPUTAN
// ============================================================================
@Composable
fun QrScannerDialog(
    onDismiss: () -> Unit,
    onVerified: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "scanner_line")
    val scanLineY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 240f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scan_line"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.90f)),
        contentAlignment = Alignment.Center
    ) {
        // TOP CLOSE BUTTON
        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(20.dp)
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f))
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Tutup",
                tint = Color.White
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = "Pindai QR Serah Terima Muatan",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Arahkan kamera ke QR Code di aplikasi driver penjemput",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.75f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // SCANNER FRAME
            Box(
                modifier = Modifier
                    .size(260.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(BorderStroke(2.dp, Color(0xFF10B981)), RoundedCornerShape(24.dp))
            ) {
                // Animated laser line
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .offset(y = scanLineY.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    Color(0xFF34D399),
                                    Color.White,
                                    Color(0xFF34D399),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // Corner decorative icons
                Icon(
                    imageVector = Icons.Rounded.QrCodeScanner,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.35f),
                    modifier = Modifier
                        .size(120.dp)
                        .align(Alignment.Center)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // SIMULATE SUCCESS SCAN BUTTON
            Button(
                onClick = onVerified,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF10B981),
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = "Simulasi QR Terpindai (Verifikasi Sukses)",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ============================================================================
// PREVIEW
// ============================================================================
@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun FarmerDashboardScreenPreview() {
    FarmerDashboardScreen()
}
