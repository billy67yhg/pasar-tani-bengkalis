package com.example.pasartani.presentation.order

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pasartani.domain.model.HarvestListing
import com.example.pasartani.domain.model.OrderStatus
import com.example.pasartani.domain.model.PurchaseOrder
import com.example.pasartani.domain.model.UserRole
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderBreakdownCheckoutScreen(
    viewModel: PurchaseOrderViewModel,
    onNavigateBack: () -> Unit = {},
    onSignOut: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Rincian Transaksi PO Borongan",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                        Text(
                            text = "Sistem Terhubung • Kab. Bengkalis",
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
                actions = {
                    IconButton(onClick = onSignOut) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Keluar Akun",
                            tint = PureWhite
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AgriGreenPrimary
                )
            )
        },
        bottomBar = {
            BottomCheckoutBar(
                uiState = uiState,
                onSubmitOrder = { viewModel.submitPurchaseOrder() },
                onResetSubmission = { viewModel.resetSubmission() }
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
            // Header Status Firebase & Notifikasi
            FirebaseStatusNotificationHeader(
                uiState = uiState,
                onDismissSuccess = { viewModel.dismissSuccessMessage() },
                onDismissError = { viewModel.dismissErrorMessage() }
            )

            // 1. Selector Simulasi Perspektif Aktor (Petani, Distributor, Admin)
            ActorRoleSelectorBar(
                selectedRole = uiState.currentViewerRole,
                onRoleSelected = { viewModel.onViewerRoleChanged(it) }
            )

            // Pilihan Komoditas Panen dari Cloud Firestore
            if (uiState.availableListings.isNotEmpty()) {
                FirestoreCommoditySelector(
                    listings = uiState.availableListings,
                    selectedListing = uiState.harvestListing,
                    onListingSelected = { viewModel.onListingSelected(it) }
                )
            }

            // Kartu Interaktif Alur PO Aktif di Cloud Firestore (Jika Ada)
            if (uiState.selectedOrder != null) {
                ActiveOrderFirestoreCard(
                    order = uiState.selectedOrder!!,
                    viewerRole = uiState.currentViewerRole,
                    isLoading = uiState.isLoading,
                    onAcceptOrder = { viewModel.acceptOrderByFarmer(it) },
                    onSubmitPayment = { viewModel.submitEscrowTransferProof(it) },
                    onVerifyEscrow = { viewModel.verifyAndHoldEscrowByAdmin(it) },
                    onDispatchLogistics = { viewModel.dispatchLogistics(it) },
                    onConfirmDelivery = { viewModel.confirmDeliveryReceived(it) },
                    onReleasePayout = { viewModel.releaseEscrowPayoutByAdmin(it) }
                )
            }

            // Riwayat PO dari Cloud Firestore untuk Role Aktif
            if (uiState.activeOrders.isNotEmpty()) {
                OrdersHistorySelectorCard(
                    orders = uiState.activeOrders,
                    selectedOrderId = uiState.selectedOrder?.orderId,
                    onOrderSelected = { viewModel.onOrderSelected(it) }
                )
            }

            // 2. Banner Transparansi Rekening Escrow Pemkab
            EscrowSecurityBanner()

            // 3. Info Komoditas & Kelompok Tani (Bengkalis)
            CommoditySummaryCard(uiState = uiState)

            // 4. Kalkulator Penyesuaian Tonase Borongan
            TonnageAdjustmentCard(
                uiState = uiState,
                onTonnageChange = { viewModel.onTonnageChanged(it) },
                onCommissionRateChange = { viewModel.onCommissionRateChanged(it) }
            )

            // 5. Transparansi Finansial & Pemotongan Komisi 3% - 5%
            FinancialBreakdownCard(
                uiState = uiState
            )

            // 6. Alur Transaksi Escrow 3 Aktor
            EscrowProcessStepperCard()

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/**
 * Status Real-Time Cloud Firestore
 */
@Composable
fun FirebaseStatusNotificationHeader(
    uiState: OrderCalculationUiState,
    onDismissSuccess: () -> Unit,
    onDismissError: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Status Sinkronisasi Real-time
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CloudDone,
                    contentDescription = "Firebase Connected",
                    tint = AgriGreenPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Sinkronisasi Real-time",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AgriGreenDark
                )
            }

            if (uiState.isFirebaseSyncing) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(12.dp),
                        strokeWidth = 2.dp,
                        color = AgriGreenPrimary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Menyinkronkan...", fontSize = 11.sp, color = TextMuted)
                }
            } else {
                Text(
                    text = "Live (${uiState.availableListings.size} Listing)",
                    fontSize = 11.sp,
                    color = TextMuted
                )
            }
        }

        // Pesan Sukses
        if (uiState.statusSuccessMessage != null) {
            Surface(
                color = AgriGreenContainer,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = AgriGreenDark,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = uiState.statusSuccessMessage ?: "",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = AgriGreenDark,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismissSuccess, modifier = Modifier.size(24.dp)) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = AgriGreenDark,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Pesan Error
        if (uiState.errorMessage != null) {
            Surface(
                color = DangerRedContainer,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = DangerRed,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = uiState.errorMessage ?: "",
                        fontSize = 12.sp,
                        color = DangerRed,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismissError, modifier = Modifier.size(24.dp)) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup",
                            tint = DangerRed,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Pemilihan Komoditas Panen dari Firestore
 */
@Composable
fun FirestoreCommoditySelector(
    listings: List<HarvestListing>,
    selectedListing: HarvestListing,
    onListingSelected: (HarvestListing) -> Unit
) {
    val scrollState = rememberScrollState()

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "Pilih Komoditas Panen Tersedia:",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextSecondary
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listings.forEach { listing ->
                val isSelected = listing.listingId == selectedListing.listingId
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onListingSelected(listing) }
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) AgriGreenPrimary else CardBorder,
                            shape = RoundedCornerShape(8.dp)
                        ),
                    color = if (isSelected) AgriGreenContainer else PureWhite,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Text(
                            text = listing.commodityName,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) AgriGreenDark else TextPrimary
                        )
                        Text(
                            text = "${PurchaseOrderViewModel.formatRupiah(listing.pricePerTon)}/Ton • ${listing.kecamatan}",
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                    }
                }
            }
        }
    }
}

/**
 * Kartu Interaksi Multi-Aktor untuk PO Aktif di Cloud Firestore
 */
@Composable
fun ActiveOrderFirestoreCard(
    order: PurchaseOrder,
    viewerRole: UserRole,
    isLoading: Boolean,
    onAcceptOrder: (String) -> Unit,
    onSubmitPayment: (String) -> Unit,
    onVerifyEscrow: (String) -> Unit,
    onDispatchLogistics: (String) -> Unit,
    onConfirmDelivery: (String) -> Unit,
    onReleasePayout: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        shape = RoundedCornerShape(12.dp),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Kontrak Purchase Order (PO) Aktif",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = order.poNumber,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AgriGreenDark
                    )
                }

                Surface(
                    color = when (order.orderStatus) {
                        OrderStatus.PO_SUBMITTED -> AgriGreenContainer
                        OrderStatus.PO_ACCEPTED_BY_FARMER -> EscrowGoldContainer
                        OrderStatus.ESCROW_PAYMENT_PENDING -> EscrowGoldContainer
                        OrderStatus.ESCROW_PAYMENT_HELD -> AgriGreenContainer
                        OrderStatus.IN_TRANSIT -> AgriGreenContainer
                        OrderStatus.DELIVERED_CONFIRMED -> AgriGreenContainer
                        OrderStatus.PAYMENT_RELEASED_TO_FARMER -> AgriGreenContainer
                        else -> AgriGreenContainer
                    },
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = order.orderStatus.name.replace("_", " "),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (order.orderStatus) {
                            OrderStatus.PO_ACCEPTED_BY_FARMER, OrderStatus.ESCROW_PAYMENT_PENDING -> EscrowGoldText
                            else -> AgriGreenDark
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = CardBorder)
            Spacer(modifier = Modifier.height(10.dp))

            // Rincian Pihak Terlibat
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text(text = "Pembeli / Distributor:", fontSize = 10.sp, color = TextMuted)
                    Text(text = order.buyerCompanyName.ifBlank { "Distributor Agro" }, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "Kelompok Tani:", fontSize = 10.sp, color = TextMuted)
                    Text(text = order.farmerPoktanName.ifBlank { "Poktan Bengkalis" }, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Aksi Sesuai Role Aktor
            when (viewerRole) {
                UserRole.PETANI -> {
                    when (order.orderStatus) {
                        OrderStatus.PO_SUBMITTED -> {
                            Button(
                                onClick = { onAcceptOrder(order.orderId) },
                                enabled = !isLoading,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = AgriGreenPrimary)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Petani: Setujui & Konfirmasi Kuota Panen")
                            }
                        }
                        OrderStatus.ESCROW_PAYMENT_HELD -> {
                            Button(
                                onClick = { onDispatchLogistics(order.orderId) },
                                enabled = !isLoading,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = AgriGreenPrimary)
                            ) {
                                Icon(Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Petani: Muat Hasil Panen ke Ro-Ro Bengkalis")
                            }
                        }
                        else -> {
                            Text(
                                text = "Menunggu tahap berikutnya dari Distributor / Admin Escrow.",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }
                    }
                }
                UserRole.DISTRIBUTOR -> {
                    when (order.orderStatus) {
                        OrderStatus.PO_ACCEPTED_BY_FARMER -> {
                            Button(
                                onClick = { onSubmitPayment(order.orderId) },
                                enabled = !isLoading,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = AgriGreenPrimary)
                            ) {
                                Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Distributor: Setor & Upload Bukti Escrow BRKS")
                            }
                        }
                        OrderStatus.IN_TRANSIT -> {
                            Button(
                                onClick = { onConfirmDelivery(order.orderId) },
                                enabled = !isLoading,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = AgriGreenPrimary)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Distributor: Konfirmasi Muatan & Timbangan Diterima")
                            }
                        }
                        else -> {
                            Text(
                                text = "Status saat ini: ${order.orderStatus.name.replace("_", " ")}",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }
                    }
                }
                UserRole.ADMIN -> {
                    when (order.orderStatus) {
                        OrderStatus.ESCROW_PAYMENT_PENDING -> {
                            Button(
                                onClick = { onVerifyEscrow(order.orderId) },
                                enabled = !isLoading,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = AgriGreenPrimary)
                            ) {
                                Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Admin: Verifikasi & Kunci Rekening Escrow")
                            }
                        }
                        OrderStatus.DELIVERED_CONFIRMED -> {
                            Button(
                                onClick = { onReleasePayout(order.orderId) },
                                enabled = !isLoading,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = AgriGreenPrimary)
                            ) {
                                Icon(Icons.Default.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Admin: Potong Komisi & Cairkan Dana ke Petani")
                            }
                        }
                        else -> {
                            Text(
                                text = "Admin Escrow memantau transaksi secara real-time.",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Daftar Riwayat PO dari Firestore
 */
@Composable
fun OrdersHistorySelectorCard(
    orders: List<PurchaseOrder>,
    selectedOrderId: String?,
    onOrderSelected: (PurchaseOrder) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        shape = RoundedCornerShape(12.dp),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "Daftar PO Tersimpan (${orders.size}):",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            orders.take(5).forEach { ord ->
                val isSelected = ord.orderId == selectedOrderId
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onOrderSelected(ord) },
                    color = if (isSelected) AgriGreenContainer else SurfaceBackground,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = ord.poNumber,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) AgriGreenDark else TextPrimary
                            )
                            Text(
                                text = "${ord.commodityName} (${ord.financialBreakdown.orderedTonnage} Ton)",
                                fontSize = 10.sp,
                                color = TextMuted
                            )
                        }
                        Text(
                            text = ord.orderStatus.name.replace("_", " "),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AgriGreenDark
                        )
                    }
                }
            }
        }
    }
}

/**
 * Switcher untuk melihat perspektif masing-masing aktor
 */
@Composable
fun ActorRoleSelectorBar(
    selectedRole: UserRole,
    onRoleSelected: (UserRole) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        shape = RoundedCornerShape(12.dp),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "Mode Tinjauan Perspektif Aktor:",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ActorChip(
                    title = "Distributor",
                    icon = Icons.Default.Storefront,
                    isSelected = selectedRole == UserRole.DISTRIBUTOR,
                    onClick = { onRoleSelected(UserRole.DISTRIBUTOR) },
                    modifier = Modifier.weight(1f)
                )
                ActorChip(
                    title = "Petani / Poktan",
                    icon = Icons.Default.Agriculture,
                    isSelected = selectedRole == UserRole.PETANI,
                    onClick = { onRoleSelected(UserRole.PETANI) },
                    modifier = Modifier.weight(1f)
                )
                ActorChip(
                    title = "Admin B2G",
                    icon = Icons.Default.Shield,
                    isSelected = selectedRole == UserRole.ADMIN,
                    onClick = { onRoleSelected(UserRole.ADMIN) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun ActorChip(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() },
        color = if (isSelected) AgriGreenPrimary else AgriGreenContainer,
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) PureWhite else AgriGreenDark,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) PureWhite else AgriGreenDark
            )
        }
    }
}

/**
 * Banner Keamanan Escrow Pemkab Bengkalis
 */
@Composable
fun EscrowSecurityBanner() {
    Card(
        colors = CardDefaults.cardColors(containerColor = EscrowGoldContainer),
        shape = RoundedCornerShape(12.dp),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = EscrowGold,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Sistem Rekening Bersama (Escrow) Pemkab",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = EscrowGoldText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Dana distributor disimpan aman di rekening penampung resmi. Petani tenang panen tidak gagal bayar, distributor terlindungi dari selisih tonase.",
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = TextPrimary
                )
            }
        }
    }
}

/**
 * Ringkasan Komoditas & Poktan
 */
@Composable
fun CommoditySummaryCard(uiState: OrderCalculationUiState) {
    val listing = uiState.harvestListing

    Card(
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        shape = RoundedCornerShape(12.dp),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = AgriGreenContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = listing.commodityCategory.ifBlank { "Komoditas Bengkalis" },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AgriGreenDark,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                if (listing.isVerifiedByPPL) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            tint = AgriGreenPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Terverifikasi PPL",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AgriGreenPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = listing.commodityName,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Agriculture,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "${listing.poktanName} • Kec. ${listing.kecamatan}, Desa ${listing.desa}",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = CardBorder)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Harga Grosir per Ton", fontSize = 11.sp, color = TextMuted)
                    Text(
                        text = PurchaseOrderViewModel.formatRupiah(listing.pricePerTon),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = AgriGreenDark
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "Kapasitas Tersedia", fontSize = 11.sp, color = TextMuted)
                    Text(
                        text = "${listing.estimatedTonnageAvailable} Ton",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}

/**
 * Card Pengaturan Tonase Borongan
 */
@Composable
fun TonnageAdjustmentCard(
    uiState: OrderCalculationUiState,
    onTonnageChange: (Double) -> Unit,
    onCommissionRateChange: (Double) -> Unit
) {
    val min = uiState.harvestListing.minimumOrderTonnage.toFloat()
    val max = uiState.harvestListing.estimatedTonnageAvailable.toFloat().coerceAtLeast(min + 1f)
    val current = uiState.orderedTonnage.toFloat().coerceIn(min, max)

    Card(
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        shape = RoundedCornerShape(12.dp),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kuantitas Borongan (Tonase)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Surface(
                    color = AgriGreenPrimary,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "%.1f Ton".format(uiState.orderedTonnage),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Slider(
                value = current,
                onValueChange = { onTonnageChange(it.toDouble()) },
                valueRange = min..max,
                steps = if ((max - min).toInt() > 1) (max - min).toInt() - 1 else 0,
                colors = SliderDefaults.colors(
                    thumbColor = AgriGreenPrimary,
                    activeTrackColor = AgriGreenPrimary,
                    inactiveTrackColor = AgriGreenContainer
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Min: %.0f Ton".format(min), fontSize = 11.sp, color = TextMuted)
                Text(text = "Maks: %.0f Ton".format(max), fontSize = 11.sp, color = TextMuted)
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = CardBorder)
            Spacer(modifier = Modifier.height(12.dp))

            // Pengaturan Tarif Komisi Admin (3% vs 5%)
            Text(
                text = "Kebijakan Tarif Komisi Admin Platform:",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CommissionOptionBadge(
                    label = "5% Standar",
                    description = "Fasilitas Umum & Escrow",
                    isSelected = uiState.commissionRate == 0.05,
                    onClick = { onCommissionRateChange(0.05) },
                    modifier = Modifier.weight(1f)
                )
                CommissionOptionBadge(
                    label = "3% B2G Khusus",
                    description = "Poktan Binaan GAP/Pemkab",
                    isSelected = uiState.commissionRate == 0.03,
                    onClick = { onCommissionRateChange(0.03) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun CommissionOptionBadge(
    label: String,
    description: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) AgriGreenPrimary else CardBorder,
                shape = RoundedCornerShape(8.dp)
            ),
        color = if (isSelected) AgriGreenContainer else PureWhite,
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) AgriGreenDark else TextPrimary
            )
            Text(
                text = description,
                fontSize = 10.sp,
                color = TextSecondary,
                lineHeight = 12.sp
            )
        }
    }
}

/**
 * Card Breakdown Finansial Transparan
 */
@Composable
fun FinancialBreakdownCard(
    uiState: OrderCalculationUiState
) {
    val b = uiState.financialBreakdown
    val role = uiState.currentViewerRole

    Card(
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        shape = RoundedCornerShape(12.dp),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ReceiptLong,
                        contentDescription = null,
                        tint = AgriGreenPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Breakdown Finansial Transparan",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
                Surface(
                    color = AgriGreenContainer,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "Escrow Transparan",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = AgriGreenDark,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Baris 1: Subtotal Nilai Bruto
            FinancialRowItem(
                label = "Subtotal Bruto (${b.orderedTonnage} Ton × ${PurchaseOrderViewModel.formatRupiah(b.pricePerTon)})",
                value = PurchaseOrderViewModel.formatRupiah(b.grossTotalAmount),
                isBold = false
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Baris 2: Komisi Admin Platform (3% - 5%)
            val ratePercent = (b.adminCommissionRate * 100).toInt()
            FinancialRowItem(
                label = "Komisi Admin Platform ($ratePercent%)",
                value = "- " + PurchaseOrderViewModel.formatRupiah(b.adminCommissionAmount),
                valueColor = if (role == UserRole.ADMIN) AgriGreenPrimary else TextSecondary,
                isBold = role == UserRole.ADMIN
            )

            // Catatan transparan mengenai komisi
            Text(
                text = "Digunakan untuk operasional rekening escrow, verifikasi mutu timbang, dan asuransi gagal bayar B2G.",
                fontSize = 10.sp,
                color = TextMuted,
                lineHeight = 14.sp,
                modifier = Modifier.padding(start = 4.dp, top = 2.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Baris 3: Biaya Logistik (bila ada)
            if (b.logisticsCost > 0L) {
                FinancialRowItem(
                    label = "Biaya Logistik & Armada Ro-Ro Bengkalis",
                    value = PurchaseOrderViewModel.formatRupiah(b.logisticsCost),
                    isBold = false
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            HorizontalDivider(color = CardBorder, modifier = Modifier.padding(vertical = 6.dp))

            // Tampilan Khusus Berdasarkan Role Aktor
            when (role) {
                UserRole.PETANI -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(AgriGreenContainer, RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Estimasi Dana Bersih Diterima Poktan (95% - 97%):",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = AgriGreenDark
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = PurchaseOrderViewModel.formatRupiah(b.farmerNetAmount),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = AgriGreenDark
                        )
                        Text(
                            text = "✓ Otomatis cair ke rekening setelah distributor konfirmasi timbangan & surat jalan.",
                            fontSize = 10.sp,
                            color = AgriGreenDark.copy(alpha = 0.8f)
                        )
                    }
                }
                UserRole.ADMIN -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(AgriGreenContainer, RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Pendapatan Komisi Platform (Kas Admin/BAPENDA):",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = AgriGreenDark
                        )
                        Text(
                            text = PurchaseOrderViewModel.formatRupiah(b.adminCommissionAmount),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = AgriGreenDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Total Dana Ditampung Escrow: ${PurchaseOrderViewModel.formatRupiah(b.totalBuyerPayable)}",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }
                UserRole.DISTRIBUTOR -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(AgriGreenContainer, RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Total Transfer ke Rekening Escrow:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = AgriGreenDark
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = PurchaseOrderViewModel.formatRupiah(b.totalBuyerPayable),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = AgriGreenDark
                        )
                        Text(
                            text = "✓ Termasuk komoditas ${b.orderedTonnage} Ton. Dana ditahan sampai muatan sampai.",
                            fontSize = 10.sp,
                            color = AgriGreenDark.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FinancialRowItem(
    label: String,
    value: String,
    valueColor: Color = TextPrimary,
    isBold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = TextSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium,
            color = valueColor,
            textAlign = TextAlign.End
        )
    }
}

/**
 * Visual Alur Transaksi Escrow 3 Aktor
 */
@Composable
fun EscrowProcessStepperCard() {
    Card(
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        shape = RoundedCornerShape(12.dp),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Alur Keamanan Transaksi 3 Aktor",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))

            StepItem(
                step = 1,
                title = "Distributor Ajukan PO & Setor Escrow",
                desc = "Dana bruto masuk ke rekening penampung resmi Pemkab Bengkalis."
            )
            StepItem(
                step = 2,
                title = "Admin Verifikasi & Kunci Rekening",
                desc = "Status terverifikasi, petani mendapat notifikasi jaminan bayar 100%."
            )
            StepItem(
                step = 3,
                title = "Poktan Panen, Timbang & Muat Logistik",
                desc = "Muatan diseberangkan lewat armada Ro-Ro / Lintas Timur Sumatera."
            )
            StepItem(
                step = 4,
                title = "Rilis Komisi (3-5%) & Dana Bersih Petani",
                desc = "Komisi dipotong platform, 95%-97% langsung cair ke rekening bank Poktan.",
                isLast = true
            )
        }
    }
}

@Composable
fun StepItem(
    step: Int,
    title: String,
    desc: String,
    isLast: Boolean = false
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(AgriGreenPrimary, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$step",
                    color = PureWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(30.dp)
                        .background(AgriGreenContainer)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.padding(bottom = if (isLast) 0.dp else 12.dp)) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Text(
                text = desc,
                fontSize = 11.sp,
                color = TextSecondary,
                lineHeight = 15.sp
            )
        }
    }
}

/**
 * Bottom Action Bar dengan Contextual CTA sesuai Aktor
 */
@Composable
fun BottomCheckoutBar(
    uiState: OrderCalculationUiState,
    onSubmitOrder: () -> Unit,
    onResetSubmission: () -> Unit
) {
    val b = uiState.financialBreakdown
    val role = uiState.currentViewerRole

    Surface(
        color = PureWhite,
        shadowElevation = 8.dp,
        border = CardDefaults.outlinedCardBorder()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = when (role) {
                        UserRole.PETANI -> "Penerimaan Bersih Poktan:"
                        UserRole.ADMIN -> "Total Escrow Dikunci:"
                        UserRole.DISTRIBUTOR -> "Total Bayar ke Escrow:"
                    },
                    fontSize = 11.sp,
                    color = TextSecondary
                )
                Text(
                    text = when (role) {
                        UserRole.PETANI -> PurchaseOrderViewModel.formatRupiah(b.farmerNetAmount)
                        UserRole.ADMIN -> PurchaseOrderViewModel.formatRupiah(b.totalBuyerPayable)
                        UserRole.DISTRIBUTOR -> PurchaseOrderViewModel.formatRupiah(b.totalBuyerPayable)
                    },
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = AgriGreenDark
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (uiState.poSubmissionSuccess) {
                    OutlinedButton(
                        onClick = onResetSubmission,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(46.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Buat Baru", fontSize = 12.sp)
                    }
                }

                Button(
                    onClick = onSubmitOrder,
                    enabled = !uiState.isLoading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AgriGreenPrimary,
                        contentColor = PureWhite
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(46.dp)
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            color = PureWhite,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else if (uiState.poSubmissionSuccess) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "PO Tersimpan", fontWeight = FontWeight.Bold)
                    } else {
                        Text(
                            text = when (role) {
                                UserRole.DISTRIBUTOR -> "Ajukan PO ke Firebase"
                                UserRole.PETANI -> "Simpan PO Panen"
                                UserRole.ADMIN -> "Catat PO B2G"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}
