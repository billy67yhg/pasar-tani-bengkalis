package com.example.pasartani.presentation.checkout

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.CallSplit
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBoat
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pasartani.domain.model.PaymentMethod
import com.example.pasartani.domain.model.VendorCartGroup
import com.example.pasartani.presentation.theme.AgriGreenContainer
import com.example.pasartani.presentation.theme.AgriGreenDark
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultiVendorCartCheckoutScreen(
    viewModel: MultiVendorCartViewModel,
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
                            text = "Keranjang Multi-Vendor",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                        Text(
                            text = "Split-Order Engine (${uiState.cart.vendorGroups.size} Petani Terpisah)",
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
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Banner Penjelasan Split-Order Engine
            Surface(
                color = AgriGreenContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.CallSplit,
                        contentDescription = null,
                        tint = AgriGreenDark,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Sistem Pemecah Order (Split-Order Batch)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = AgriGreenDark
                        )
                        Text(
                            text = "Pesanan dari beberapa petani berbeda dipecah menjadi sub-order terpisah. Ongkir dihitung mandiri per lokasi kebun.",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Pesan Status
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

            // Hasil Split Order (Jika Sukses)
            if (uiState.checkoutResult != null) {
                val res = uiState.checkoutResult!!
                Card(
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(AgriGreenPrimary), width = 2.dp),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, tint = AgriGreenPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Hasil Pemisahan Pesanan (Split-Order)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = TextPrimary
                            )
                        }

                        Text(
                            text = "Master Invoice: ${res.masterOrder.orderInvoiceNumber}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = AgriGreenDark
                        )
                        Text(
                            text = "Total Pembayaran: ${MultiVendorCartViewModel.formatRupiah(res.masterOrder.grandTotalPayable)}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        HorizontalDivider(color = CardBorder)

                        Text(
                            text = "Rincian ${res.subOrders.size} Sub-Order Terpisah:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = TextPrimary
                        )

                        res.subOrders.forEachIndexed { idx, sub ->
                            Surface(
                                color = SurfaceBackground,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Sub-Order #${idx + 1} • ${sub.farmerName} (${sub.farmerKecamatan})",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = AgriGreenPrimary
                                    )
                                    Text(
                                        text = "ID Dokumen: ${sub.subOrderId}",
                                        fontSize = 11.sp,
                                        color = TextMuted
                                    )
                                    Text(
                                        text = "Items: ${sub.items.joinToString { "${it.productName} (${it.quantityKg.toInt()} Kg)" }}",
                                        fontSize = 12.sp,
                                        color = TextSecondary
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Ongkir (${sub.distanceKm} Km): ${MultiVendorCartViewModel.formatRupiah(sub.logisticsCost)}",
                                            fontSize = 12.sp,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = "Subtotal: ${MultiVendorCartViewModel.formatRupiah(sub.subTotalPayable)}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Alamat Pengiriman Pembeli
            Card(
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(CardBorder)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = AgriGreenPrimary, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(text = "Alamat Pengiriman Pembeli", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextPrimary)
                        Text(text = uiState.deliveryLocation.fullAddress, fontSize = 12.sp, color = TextSecondary)
                        Text(
                            text = "Kecamatan: ${uiState.deliveryLocation.kecamatan}, Kab. Bengkalis",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                }
            }

            // Grup Keranjang Per Petani (3 Petani Berbeda)
            uiState.cart.vendorGroups.forEachIndexed { index, group ->
                VendorCartCard(vendorIndex = index + 1, group = group)
            }

            // Rincian Pembayaran Keseluruhan
            Card(
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(CardBorder)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Ringkasan Biaya Transaksi Multi-Vendor",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextPrimary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Total Produk (${uiState.cart.vendorGroups.size} Petani)", fontSize = 13.sp, color = TextSecondary)
                        Text(
                            text = MultiVendorCartViewModel.formatRupiah(uiState.cart.grandTotalProducts),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Total Ongkir (3 Rute Terpisah)", fontSize = 13.sp, color = TextSecondary)
                        Text(
                            text = MultiVendorCartViewModel.formatRupiah(uiState.cart.grandTotalLogistics),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Biaya Layanan Platform", fontSize = 13.sp, color = TextSecondary)
                        Text(
                            text = MultiVendorCartViewModel.formatRupiah(uiState.cart.platformServiceFee),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    HorizontalDivider(color = CardBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Grand Total Pembayaran", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Text(
                            text = MultiVendorCartViewModel.formatRupiah(uiState.cart.totalPayable),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = AgriGreenDark
                        )
                    }
                }
            }

            // Tombol Eksekusi Split Order
            Button(
                onClick = { viewModel.checkoutMultiVendorOrder() },
                enabled = !uiState.isCheckingOut && uiState.cart.vendorGroups.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = AgriGreenPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                if (uiState.isCheckingOut) {
                    CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(22.dp))
                } else {
                    Icon(Icons.AutoMirrored.Filled.CallSplit, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Eksekusi Split Checkout (3 Sub-Order Batch)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
fun VendorCartCard(
    vendorIndex: Int,
    group: VendorCartGroup
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(CardBorder)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Header Petani
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Storefront, contentDescription = null, tint = AgriGreenPrimary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "Petani #$vendorIndex • ${group.farmerName}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = "Kecamatan ${group.farmerKecamatan}, Bengkalis",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                }

                Surface(color = AgriGreenContainer, shape = RoundedCornerShape(4.dp)) {
                    Text(
                        text = "SUB-ORDER",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = AgriGreenDark,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            HorizontalDivider(color = CardBorder)

            // Daftar Item Petani Ini
            group.items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = item.productName, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextPrimary)
                        Text(
                            text = "${item.quantityKg.toInt()} Kg x ${MultiVendorCartViewModel.formatRupiah(item.pricePerKg)}",
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }
                    Text(
                        text = MultiVendorCartViewModel.formatRupiah(item.subtotal),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = TextPrimary
                    )
                }
            }

            HorizontalDivider(color = CardBorder)

            // Penghitungan Ongkir Petani Ini
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocalShipping, contentDescription = null, tint = EscrowGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Ongkir dari Kec. ${group.farmerKecamatan} (${group.totalWeightKg.toInt()} Kg)",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
                Text(
                    text = MultiVendorCartViewModel.formatRupiah(group.estimatedLogisticsCost),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = EscrowGoldText
                )
            }
        }
    }
}
