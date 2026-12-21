package com.example.pasartani.presentation.b2b

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pasartani.core.qr.PasarTaniQrCodec
import com.example.pasartani.core.qr.RealQrCodeView
import com.example.pasartani.domain.model.B2BEscrowLifecycleStatus
import com.example.pasartani.domain.model.PickupVerificationTicket
import com.example.pasartani.presentation.theme.AgriGreenContainer
import com.example.pasartani.presentation.theme.AgriGreenDark
import com.example.pasartani.presentation.theme.AgriGreenPrimary
import com.example.pasartani.presentation.theme.CardBorder
import com.example.pasartani.presentation.theme.EscrowGold
import com.example.pasartani.presentation.theme.EscrowGoldContainer
import com.example.pasartani.presentation.theme.EscrowGoldText
import com.example.pasartani.presentation.theme.PureWhite
import com.example.pasartani.presentation.theme.SurfaceBackground
import com.example.pasartani.presentation.theme.TextMuted
import com.example.pasartani.presentation.theme.TextPrimary
import com.example.pasartani.presentation.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PickupVerificationScreen(
    ticket: PickupVerificationTicket = PickupVerificationTicket(
        orderId = "ORD-BKS-9081",
        orderNumber = "PTB-202610-0089",
        qrToken = "BKS-ESCROW-SECURE-99882211",
        pinCode = "742918",
        commodityName = "Ubi Kayu / Singkong Gajah",
        totalVolumeKg = 5000,
        agreedPricePerKg = 1500L,
        pickupPointName = "Dermaga Ro-Ro Air Putih (Pos Muat Truk)",
        pickupAddress = "Pelabuhan Penyeberangan Ro-Ro Air Putih, Kec. Bengkalis",
        farmerName = "Pak H. Mahmud Syukri",
        farmerPhone = "081268892110",
        distributorName = "CV. Riau Pangan Lestari (Pekanbaru)",
        vehiclePlateNumber = "BM 8421 DU (Canter Kuning)"
    ),
    onNavigateBack: () -> Unit = {},
    onEscrowReleased: () -> Unit = {}
) {
    // 0 = Mode Distributor (Tunjukkan QR / PIN), 1 = Mode Petani (Scan QR / Masukkan PIN & Validasi Mutu)
    var selectedActorTab by remember { mutableIntStateOf(0) }
    var inputPinManual by remember { mutableStateOf("") }
    var isTonnageConfirmed by remember { mutableStateOf(false) }
    var isQualityConfirmed by remember { mutableStateOf(false) }
    var isScanSuccessful by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Verifikasi Penjemputan Lapangan",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                        Text(
                            text = "${ticket.orderNumber} • ${ticket.commodityName}",
                            fontSize = 12.sp,
                            color = PureWhite.copy(alpha = 0.85f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = PureWhite
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AgriGreenPrimary)
            )
        },
        containerColor = SurfaceBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Tab Switcher Aktor (Distributor vs Petani)
            TabRow(
                selectedTabIndex = selectedActorTab,
                containerColor = PureWhite,
                contentColor = AgriGreenPrimary,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedActorTab]),
                        color = AgriGreenPrimary
                    )
                }
            ) {
                Tab(
                    selected = selectedActorTab == 0,
                    onClick = { selectedActorTab = 0 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocalShipping,
                                contentDescription = "Distributor",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Distributor (Kode QR/PIN)",
                                fontSize = 12.sp,
                                fontWeight = if (selectedActorTab == 0) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                )
                Tab(
                    selected = selectedActorTab == 1,
                    onClick = { selectedActorTab = 1 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Agriculture,
                                contentDescription = "Petani",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Petani (Scanner & Mutu)",
                                fontSize = 12.sp,
                                fontWeight = if (selectedActorTab == 1) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (selectedActorTab == 0) {
                    // ==========================================
                    // VIEW DISTRIBUTOR: TAMPILKAN QR & KODE PIN
                    // ==========================================
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = EscrowGoldContainer
                            ) {
                                Text(
                                    text = "DANA TELAH AMAN DI REKENING BERSAMA (ESCROW)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EscrowGoldText,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "Tunjukkan Kode Ini Saat Truk Tiba di Lokasi",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Petani akan memindai QR atau mencocokkan PIN sebelum muat barang",
                                fontSize = 12.sp,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Real QR Code (ZXing ISO/IEC 18004)
                            RealQrCodeView(
                                payload = PasarTaniQrCodec.buildPayload(
                                    orderId = ticket.orderId,
                                    orderNumber = ticket.orderNumber,
                                    trackingNumber = ticket.qrToken,
                                    pickupPin = ticket.pinCode
                                ),
                                size = 200.dp,
                                borderColor = AgriGreenPrimary
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // 6-Digit PIN Alternatif
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SurfaceBackground)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "KODE PIN ALTERNATIF (OFFLINE / SINYAL LEMAH):",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${ticket.pinCode.substring(0, 3)} - ${ticket.pinCode.substring(3, 6)}",
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace,
                                    letterSpacing = 4.sp,
                                    color = AgriGreenDark
                                )
                            }
                        }
                    }

                    // Card Info Titik Kumpul & Armada
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Detail Logistik & Titik Penjemputan",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(text = "Lokasi Serah Terima:", fontSize = 12.sp, color = TextSecondary)
                                Text(text = ticket.pickupPointName, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(text = "Volume Borongan:", fontSize = 12.sp, color = TextSecondary)
                                Text(text = "${ticket.totalVolumeKg} Kg (5 Ton)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(text = "Armada Distributor:", fontSize = 12.sp, color = TextSecondary)
                                Text(text = ticket.vehiclePlateNumber, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(text = "Kontak Petani (WA):", fontSize = 12.sp, color = TextSecondary)
                                Text(text = ticket.farmerPhone, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AgriGreenPrimary)
                            }
                        }
                    }

                } else {
                    // ==========================================
                    // VIEW PETANI: SCANNER QR, INPUT PIN & MUTU
                    // ==========================================
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Pemindai QR Kode Pengemudi Truk",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Arahkan kamera ke layar ponsel distributor / supir",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Kamera Viewfinder Scanner Simulasi
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(190.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black)
                                    .clickable {
                                        // Simulasi Scan Berhasil
                                        isScanSuccessful = true
                                        inputPinManual = ticket.pinCode
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = if (isScanSuccessful) Icons.Default.CheckCircle else Icons.Default.QrCodeScanner,
                                        contentDescription = "Scanner",
                                        tint = if (isScanSuccessful) AgriGreenPrimary else PureWhite,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = if (isScanSuccessful) "QR VALID! [${ticket.orderNumber}]" else "Ketuk untuk Simulasi Scan QR Truk",
                                        color = if (isScanSuccessful) AgriGreenPrimary else PureWhite,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Alternatif PIN Manual 6 Digit
                            Text(
                                text = "Atau Masukkan PIN 6-Digit (Jika Scanner Gelap / Sinyal Padam):",
                                fontSize = 12.sp,
                                color = TextSecondary,
                                modifier = Modifier.align(Alignment.Start)
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            OutlinedTextField(
                                value = inputPinManual,
                                onValueChange = {
                                    if (it.length <= 6) {
                                        inputPinManual = it.filter { c -> c.isDigit() }
                                        if (inputPinManual == ticket.pinCode) {
                                            isScanSuccessful = true
                                        }
                                    }
                                },
                                label = { Text("6 Digit PIN Penjemputan") },
                                placeholder = { Text("Contoh: 742918") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                leadingIcon = {
                                    Icon(imageVector = Icons.Default.Key, contentDescription = "PIN", tint = AgriGreenPrimary)
                                },
                                trailingIcon = {
                                    if (inputPinManual == ticket.pinCode) {
                                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Cocok", tint = AgriGreenPrimary)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = AgriGreenPrimary,
                                    unfocusedBorderColor = CardBorder
                                )
                            )
                        }
                    }

                    // Checklist Timbang Muat & Kualitas Mutu (Syarat Rilis Dana Escrow)
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Scale,
                                    contentDescription = "Timbang & Mutu",
                                    tint = AgriGreenDark,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Verifikasi Lapangan Sebelum Muat",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Checkbox 1: Timbangan Tonase
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isTonnageConfirmed = !isTonnageConfirmed },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isTonnageConfirmed,
                                    onCheckedChange = { isTonnageConfirmed = it },
                                    colors = CheckboxDefaults.colors(checkedColor = AgriGreenPrimary)
                                )
                                Text(
                                    text = "Tonase timbangan fisik telah sesuai (${ticket.totalVolumeKg} Kg) dengan surat jalan",
                                    fontSize = 12.sp,
                                    color = TextPrimary
                                )
                            }

                            // Checkbox 2: Mutu Komoditas
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isQualityConfirmed = !isQualityConfirmed },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isQualityConfirmed,
                                    onCheckedChange = { isQualityConfirmed = it },
                                    colors = CheckboxDefaults.colors(checkedColor = AgriGreenPrimary)
                                )
                                Text(
                                    text = "Kualitas komoditas (kadar air / grade fisik) disepakati kedua belah pihak",
                                    fontSize = 12.sp,
                                    color = TextPrimary
                                )
                            }
                        }
                    }

                    // Tombol Konfirmasi Selesai & Rilis Dana Escrow
                    val isFormValid = (isScanSuccessful || inputPinManual == ticket.pinCode) && isTonnageConfirmed && isQualityConfirmed

                    Button(
                        onClick = { showSuccessDialog = true },
                        enabled = isFormValid,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AgriGreenPrimary,
                            disabledContainerColor = CardBorder
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Rilis Dana",
                            tint = if (isFormValid) PureWhite else TextMuted
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Konfirmasi Muat & Rilis Dana Escrow",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isFormValid) PureWhite else TextMuted
                        )
                    }
                }
            }
        }
    }

    // Modal Sukses Pencairan Dana ke Petani
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Sukses",
                    tint = AgriGreenPrimary,
                    modifier = Modifier.size(48.dp)
                )
            },
            title = {
                Text(
                    text = "Penjemputan Selesai & Dana Berhasil Cair!",
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column {
                    Text(
                        text = "Verifikasi QR Code & Timbangan ${ticket.totalVolumeKg} Kg telah terverifikasi.",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• Potongan Fee Platform (4%): Rp 300.000\n• Dana Bersih Petani: Rp 7.200.000 langsung ditransfer ke Rekening Bank Petani.",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AgriGreenDark
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Notifikasi WhatsApp otomatis telah dikirim ke nomor Petani dan Distributor.",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSuccessDialog = false
                        onEscrowReleased()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AgriGreenPrimary)
                ) {
                    Text("Kembali ke Beranda", color = PureWhite)
                }
            }
        )
    }
}

/**
 * Canvas Simulasi Pola QR Code B2B Bersih & Tajam
 */
@Composable
fun SimulatedQrCodeCanvas(token: String) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val sizePx = size.width
        val blockSize = sizePx / 15f

        // Draw 3 Corner Position Markers
        fun drawPositionMarker(topLeft: Offset) {
            drawRoundRect(
                color = Color.Black,
                topLeft = topLeft,
                size = Size(blockSize * 4, blockSize * 4),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(topLeft.x + blockSize * 0.7f, topLeft.y + blockSize * 0.7f),
                size = Size(blockSize * 2.6f, blockSize * 2.6f),
                cornerRadius = CornerRadius(2f, 2f)
            )
            drawRoundRect(
                color = Color.Black,
                topLeft = Offset(topLeft.x + blockSize * 1.3f, topLeft.y + blockSize * 1.3f),
                size = Size(blockSize * 1.4f, blockSize * 1.4f),
                cornerRadius = CornerRadius(2f, 2f)
            )
        }

        // Top-Left, Top-Right, Bottom-Left Markers
        drawPositionMarker(Offset(0f, 0f))
        drawPositionMarker(Offset(sizePx - blockSize * 4, 0f))
        drawPositionMarker(Offset(0f, sizePx - blockSize * 4))

        // Center simulated data dots
        for (i in 5..10) {
            for (j in 5..10) {
                if ((i + j) % 2 == 0) {
                    drawRect(
                        color = Color.Black,
                        topLeft = Offset(i * blockSize, j * blockSize),
                        size = Size(blockSize * 0.9f, blockSize * 0.9f)
                    )
                }
            }
        }
    }
}
