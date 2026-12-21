package com.example.pasartani.presentation.b2b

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pasartani.domain.model.B2BNegotiationStatus
import com.example.pasartani.domain.model.B2BWholesaleCommodity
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
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun B2BNegotiationEscrowScreen(
    commodity: B2BWholesaleCommodity,
    onNavigateBack: () -> Unit = {},
    onProceedToEscrowPayment: (grossTotal: Long, feeAmount: Long, netFarmer: Long) -> Unit = { _, _, _ -> }
) {
    var requestedVolumeText by remember { mutableStateOf(commodity.minOrderKg.toString()) }
    var offeredPriceText by remember { mutableStateOf(commodity.pricePerKg.toString()) }
    var logisticsNotes by remember { mutableStateOf("Armada Colt Diesel 6 Roda, estimasi angkut via Ro-Ro Air Putih") }
    var feePercent by remember { mutableDoubleStateOf(4.0) } // Default platform fee 4% (3% - 5%)
    var negotiationStatus by remember { mutableStateOf(B2BNegotiationStatus.PENDING) }
    var showSuccessSentAlert by remember { mutableStateOf(false) }

    val currencyFormat = remember {
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
            maximumFractionDigits = 0
        }
    }

    // Kalkulasi Realtime Transparan
    val requestedVolumeKg = requestedVolumeText.toLongOrNull() ?: commodity.minOrderKg.toLong()
    val offeredPricePerKg = offeredPriceText.toLongOrNull() ?: commodity.pricePerKg
    val grossTotalAmount = requestedVolumeKg * offeredPricePerKg
    val platformFeeAmount = (grossTotalAmount * (feePercent / 100.0)).toLong()
    val netFarmerAmount = grossTotalAmount - platformFeeAmount

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Pengajuan Tawar-Menawar B2B",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                        Text(
                            text = commodity.commodityName,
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Info Komoditas & Mitra Tani
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Mitra Penjual: ${commodity.farmerName} (${commodity.poktanName})",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = commodity.commodityName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Harga Buka Petani: ${currencyFormat.format(commodity.pricePerKg)} / Kg (Min. ${commodity.minOrderKg} Kg)",
                        fontSize = 13.sp,
                        color = AgriGreenDark,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Titik Kumpul: ${commodity.pickupPoint.name}, Kec. ${commodity.pickupPoint.kecamatan.name}",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                }
            }

            // 2. Form Penawaran Harga & Volume
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Ajukan Parameter Grosir Baru",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    // Input Volume
                    OutlinedTextField(
                        value = requestedVolumeText,
                        onValueChange = { requestedVolumeText = it.filter { char -> char.isDigit() } },
                        label = { Text("Volume Pembelian (Kg)") },
                        supportingText = { Text("Minimal pemesanan partai besar: ${commodity.minOrderKg} Kg") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AgriGreenPrimary,
                            unfocusedBorderColor = CardBorder
                        )
                    )

                    // Input Harga Penawaran per Kg
                    OutlinedTextField(
                        value = offeredPriceText,
                        onValueChange = { offeredPriceText = it.filter { char -> char.isDigit() } },
                        label = { Text("Penawaran Harga per Kg (Rp)") },
                        supportingText = { Text("Harga awal petani: ${currencyFormat.format(commodity.pricePerKg)}") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AgriGreenPrimary,
                            unfocusedBorderColor = CardBorder
                        )
                    )

                    // Catatan Armada & Logistik
                    OutlinedTextField(
                        value = logisticsNotes,
                        onValueChange = { logisticsNotes = it },
                        label = { Text("Catatan Armada Truk & Penjemputan") },
                        supportingText = { Text("Informasikan jenis truk (Canter/Fuso) dan koordinasi dermaga Ro-Ro") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AgriGreenPrimary,
                            unfocusedBorderColor = CardBorder
                        )
                    )
                }
            }

            // 3. Slider Skema Potongan Fee Platform (3% - 5%)
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Skema Pemotongan Fee Platform",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = AgriGreenContainer
                        ) {
                            Text(
                                text = "%.1f%%".format(feePercent),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = AgriGreenDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = "Sesuai regulasi perdagangan grosir komoditas Bengkalis (rentang 3.0% - 5.0%)",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 2.dp, bottom = 8.dp)
                    )

                    Slider(
                        value = feePercent.toFloat(),
                        onValueChange = { feePercent = (Math.round(it * 10.0) / 10.0) },
                        valueRange = 3.0f..5.0f,
                        steps = 3, // 3.0, 3.5, 4.0, 4.5, 5.0
                        colors = SliderDefaults.colors(
                            thumbColor = AgriGreenPrimary,
                            activeTrackColor = AgriGreenPrimary,
                            inactiveTrackColor = CardBorder
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Min: 3.0%", fontSize = 11.sp, color = TextMuted)
                        Text(text = "Standar: 4.0%", fontSize = 11.sp, color = TextMuted)
                        Text(text = "Maks: 5.0%", fontSize = 11.sp, color = TextMuted)
                    }
                }
            }

            // 4. Live Kalkulasi Rekening Bersama (Escrow Breakdown Card)
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = EscrowGoldContainer),
                border = androidx.compose.foundation.BorderStroke(1.dp, EscrowGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Escrow Aman",
                            tint = EscrowGoldText,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Rincian Transaksi Rekening Bersama (Escrow)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = EscrowGoldText
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Baris 1: Total Bruto
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Total Nilai Transaksi Bruto (${requestedVolumeKg} Kg)",
                            fontSize = 13.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = currencyFormat.format(grossTotalAmount),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }

                    // Baris 2: Komisi Platform (3% - 5%)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Potongan Fee Platform (%.1f%%)".format(feePercent),
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = "- ${currencyFormat.format(platformFeeAmount)}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFFC62828)
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = EscrowGold.copy(alpha = 0.3f)
                    )

                    // Baris 3: Net Bersih Petani
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Dana Bersih Petani (Net Payout)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = AgriGreenDark
                            )
                            Text(
                                text = "Dicairkan setelah QR scan & verifikasi mutu",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                        Text(
                            text = currencyFormat.format(netFarmerAmount),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = AgriGreenDark
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Info Rekening Penampung Resmi
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(PureWhite)
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalance,
                            contentDescription = "Bank Riau Kepri Syariah",
                            tint = AgriGreenDark,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Rekening Escrow: Bank Riau Kepri Syariah",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "VA: 8214 0812 9982 1010 (A/N Pasar Tani Bengkalis)",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // 5. Tombol Aksi
            if (showSuccessSentAlert) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AgriGreenContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Terkirim",
                            tint = AgriGreenDark
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Penawaran berhasil dikirim ke Petani melalui notifikasi WhatsApp & Dashboard!",
                            fontSize = 12.sp,
                            color = AgriGreenDark,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Tombol Ajukan Tawar (Negosiasi ke Petani)
                Button(
                    onClick = {
                        showSuccessSentAlert = true
                        negotiationStatus = B2BNegotiationStatus.ACCEPTED // Simulasi deal
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PureWhite,
                        contentColor = AgriGreenPrimary
                    ),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, AgriGreenPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Kirim",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Kirim Tawar", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                // Tombol Bayar ke Escrow (Jika sudah disetujui / langsung ambil kuota)
                Button(
                    onClick = {
                        onProceedToEscrowPayment(grossTotalAmount, platformFeeAmount, netFarmerAmount)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AgriGreenPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1.2f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Bayar Escrow",
                        tint = PureWhite,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Bayar Escrow",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
