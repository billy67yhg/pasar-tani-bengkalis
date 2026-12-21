package com.example.pasartani.presentation.preorder

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pasartani.domain.model.PreOrderCommodity
import com.example.pasartani.domain.model.PreOrderStatus
import com.example.pasartani.presentation.theme.AgriGreenContainer
import com.example.pasartani.presentation.theme.AgriGreenDark
import com.example.pasartani.presentation.theme.AgriGreenOnContainer
import com.example.pasartani.presentation.theme.AgriGreenPrimary
import com.example.pasartani.presentation.theme.CardBorder
import com.example.pasartani.presentation.theme.DangerRed
import com.example.pasartani.presentation.theme.DangerRedContainer
import com.example.pasartani.presentation.theme.EscrowGold
import com.example.pasartani.presentation.theme.EscrowGoldContainer
import com.example.pasartani.presentation.theme.EscrowGoldText
import com.example.pasartani.presentation.theme.PureWhite
import com.example.pasartani.presentation.theme.SurfaceBackground
import com.example.pasartani.presentation.theme.TextMuted
import com.example.pasartani.presentation.theme.TextPrimary
import com.example.pasartani.presentation.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmerPreOrderScreen(
    viewModel: FarmerPreOrderViewModel,
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Manajemen Pre-Order Panen",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                        Text(
                            text = "Petani: ${uiState.poktanName}",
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
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AgriGreenPrimary
                )
            )
        },
        containerColor = SurfaceBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Banner Real-Time Sync Firestore
            Surface(
                color = AgriGreenContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudDone,
                        contentDescription = null,
                        tint = AgriGreenDark,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Sinkronisasi Stok Real-time",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = AgriGreenDark
                        )
                        Text(
                            text = "Kuota panen terkunci secara otomatis guna mencegah over-booking.",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Pesan Feedback
            AnimatedVisibility(visible = uiState.successMessage != null) {
                Surface(
                    color = AgriGreenContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = AgriGreenDark)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = uiState.successMessage.orEmpty(), fontSize = 13.sp, color = AgriGreenDark)
                    }
                }
            }

            AnimatedVisibility(visible = uiState.errorMessage != null) {
                Surface(
                    color = DangerRedContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = DangerRed)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = uiState.errorMessage.orEmpty(), fontSize = 13.sp, color = DangerRed)
                    }
                }
            }

            // 2. Daftar Pre-Order Aktif Milik Petani
            Text(
                text = "Komoditas Pre-Order Terdaftar (${uiState.preOrders.size})",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = TextPrimary
            )

            if (uiState.preOrders.isEmpty() && uiState.isLoading) {
                Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AgriGreenPrimary)
                }
            } else if (uiState.preOrders.isEmpty()) {
                Text(
                    text = "Belum ada komoditas pre-order panen terdaftar. Buat di formulir bawah.",
                    fontSize = 13.sp,
                    color = TextMuted
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    uiState.preOrders.forEach { item ->
                        PreOrderFarmerCard(
                            item = item,
                            isSelected = uiState.selectedPreOrder?.preOrderId == item.preOrderId,
                            onSelect = { viewModel.onSelectPreOrder(item) }
                        )
                    }
                }
            }

            // 3. Simulasi & Validasi Stok Real-Time untuk Pembeli
            if (uiState.selectedPreOrder != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(CardBorder)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Inventory, contentDescription = null, tint = AgriGreenPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Validasi Stok Real-time",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = TextPrimary
                            )
                        }

                        Text(
                            text = "Komoditas Dipilih: ${uiState.selectedPreOrder?.commodityName}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = AgriGreenDark
                        )

                        Text(
                            text = "Sisa Kuota Tersedia Saat Ini: ${uiState.selectedPreOrder?.availableQuotaKg?.toInt()} Kg (dari total ${uiState.selectedPreOrder?.maxQuotaKg?.toInt()} Kg)",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )

                        OutlinedTextField(
                            value = uiState.simulatedBookingKgInput,
                            onValueChange = { viewModel.onSimulatedBookingKgChanged(it) },
                            label = { Text("Jumlah Tonase Pesanan (Kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AgriGreenPrimary,
                                focusedLabelColor = AgriGreenPrimary
                            )
                        )

                        if (uiState.bookingCalculationSummary != null) {
                            Surface(
                                color = EscrowGoldContainer,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = uiState.bookingCalculationSummary!!,
                                    fontSize = 12.sp,
                                    color = EscrowGoldText,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        Button(
                            onClick = { viewModel.testRealtimeBookingStockValidation() },
                            enabled = !uiState.isSubmitting,
                            colors = ButtonDefaults.buttonColors(containerColor = AgriGreenPrimary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (uiState.isSubmitting) {
                                CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(16.dp))
                            } else {
                                Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Kunci Kuota & Konfirmasi Pesanan")
                            }
                        }
                    }
                }
            }

            // 4. Form Registrasi Pre-Order Panen Baru
            Card(
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(CardBorder)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Agriculture, contentDescription = null, tint = AgriGreenPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Buka Tawaran Pre-Order Panen Baru",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = TextPrimary
                        )
                    }

                    OutlinedTextField(
                        value = uiState.commodityNameInput,
                        onValueChange = { viewModel.onCommodityNameChanged(it) },
                        label = { Text("Nama Komoditas Panen") },
                        placeholder = { Text("Misal: Nenas Madu Siak Kecil (Grade A)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AgriGreenPrimary,
                            focusedLabelColor = AgriGreenPrimary
                        )
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = uiState.maxQuotaKgInput,
                            onValueChange = { viewModel.onMaxQuotaKgChanged(it) },
                            label = { Text("Maks Kuota Panen (Kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AgriGreenPrimary,
                                focusedLabelColor = AgriGreenPrimary
                            )
                        )
                        OutlinedTextField(
                            value = uiState.minOrderKgInput,
                            onValueChange = { viewModel.onMinOrderKgChanged(it) },
                            label = { Text("Min Order (Kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AgriGreenPrimary,
                                focusedLabelColor = AgriGreenPrimary
                            )
                        )
                    }

                    OutlinedTextField(
                        value = uiState.pricePerKgInput,
                        onValueChange = { viewModel.onPricePerKgChanged(it) },
                        label = { Text("Harga per Kg (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AgriGreenPrimary,
                            focusedLabelColor = AgriGreenPrimary
                        )
                    )

                    // Estimasi Waktu Panen
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Estimasi Hari Menuju Panen Raya: ${uiState.daysUntilHarvestInput} Hari",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                            val targetDate = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID"))
                                .format(Date(System.currentTimeMillis() + (uiState.daysUntilHarvestInput * 86400000L)))
                            Text(text = "($targetDate)", fontSize = 12.sp, color = AgriGreenPrimary)
                        }

                        Slider(
                            value = uiState.daysUntilHarvestInput.toFloat(),
                            onValueChange = { viewModel.onDaysUntilHarvestChanged(it.toInt()) },
                            valueRange = 3f..60f,
                            steps = 19,
                            colors = SliderDefaults.colors(
                                thumbColor = AgriGreenPrimary,
                                activeTrackColor = AgriGreenPrimary
                            )
                        )
                    }

                    HorizontalDivider(color = CardBorder)

                    // Skema Pembayaran di Awal (DP)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Payments, contentDescription = null, tint = EscrowGold, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Skema Pembayaran di Awal (Uang Muka / DP)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = "Pembeli mentransfer DP ke Rekening Escrow saat pre-order disetujui, sebagai garansi modal operasional panen.",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(0.20 to "DP 20%", 0.30 to "DP 30%", 0.50 to "DP 50%", 1.0 to "Penuh 100%").forEach { (rate, label) ->
                                FilterChip(
                                    selected = uiState.downPaymentPercentageInput == rate,
                                    onClick = { viewModel.onDownPaymentPercentageChanged(rate) },
                                    label = { Text(label, fontSize = 12.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AgriGreenPrimary,
                                        selectedLabelColor = PureWhite
                                    )
                                )
                            }
                        }
                    }

                    // Status Validasi Real-Time
                    if (!uiState.isRealtimeStockValid && uiState.realtimeStockErrorMessage != null) {
                        Surface(
                            color = DangerRedContainer,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = uiState.realtimeStockErrorMessage!!,
                                color = DangerRed,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }

                    Button(
                        onClick = { viewModel.submitNewPreOrder() },
                        enabled = !uiState.isSubmitting && uiState.isRealtimeStockValid && uiState.commodityNameInput.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = AgriGreenPrimary),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        if (uiState.isSubmitting) {
                            CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(20.dp))
                        } else {
                            Text("Publikasikan Pre-Order Panen", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PreOrderFarmerCard(
    item: PreOrderCommodity,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val progress = if (item.maxQuotaKg > 0) {
        (item.reservedQuotaKg / item.maxQuotaKg).toFloat().coerceIn(0f, 1f)
    } else 0f

    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.forLanguageTag("id-ID"))
    val harvestDateStr = dateFormat.format(Date(item.estimatedHarvestDate))

    Card(
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(if (isSelected) AgriGreenPrimary else CardBorder),
            width = if (isSelected) 2.dp else 1.dp
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.commodityName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    color = if (item.availableQuotaKg > 0) AgriGreenContainer else DangerRedContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (item.availableQuotaKg > 0) "BUKA PRE-ORDER" else "KUOTA PENUH",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (item.availableQuotaKg > 0) AgriGreenDark else DangerRed,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "Estimasi Panen: $harvestDateStr", fontSize = 12.sp, color = TextSecondary)
                Text(
                    text = "Rp ${item.pricePerKg} / Kg",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = AgriGreenPrimary
                )
            }

            // Realtime Stock Progress Bar
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Terpesan: ${item.reservedQuotaKg.toInt()} Kg / ${item.maxQuotaKg.toInt()} Kg",
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                    Text(
                        text = "Sisa Kuota: ${item.availableQuotaKg.toInt()} Kg",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (item.availableQuotaKg > 0) AgriGreenDark else DangerRed
                    )
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = if (progress >= 1f) DangerRed else AgriGreenPrimary,
                    trackColor = AgriGreenContainer
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = EscrowGoldContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "Wajib DP di Awal: ${(item.downPaymentPercentage * 100).toInt()}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = EscrowGoldText,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Text(
                    text = "Min Order: ${item.minimumOrderKg.toInt()} Kg",
                    fontSize = 11.sp,
                    color = TextMuted
                )
            }
        }
    }
}
