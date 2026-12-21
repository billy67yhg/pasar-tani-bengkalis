package com.example.pasartani.presentation.b2b

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.DirectionsBoat
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pasartani.domain.model.B2BHarvestStatus
import com.example.pasartani.domain.model.B2BPickupPoint
import com.example.pasartani.domain.model.B2BPickupPointType
import com.example.pasartani.domain.model.B2BWholesaleCommodity
import com.example.pasartani.domain.model.BengkalisKecamatan
import com.example.pasartani.presentation.theme.AgriGreenContainer
import com.example.pasartani.presentation.theme.AgriGreenDark
import com.example.pasartani.presentation.theme.AgriGreenOnContainer
import com.example.pasartani.presentation.theme.AgriGreenPrimary
import com.example.pasartani.presentation.theme.CardBorder
import com.example.pasartani.presentation.theme.EscrowGold
import com.example.pasartani.presentation.theme.EscrowGoldContainer
import com.example.pasartani.presentation.theme.PureWhite
import com.example.pasartani.presentation.theme.SurfaceBackground
import com.example.pasartani.presentation.theme.TextMuted
import com.example.pasartani.presentation.theme.TextPrimary
import com.example.pasartani.presentation.theme.TextSecondary
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun B2BWholesaleCatalogScreen(
    onNavigateToNegotiate: (B2BWholesaleCommodity) -> Unit = {},
    onOpenPickupVerification: () -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedKecamatan by remember { mutableStateOf<BengkalisKecamatan?>(null) }
    var selectedStatus by remember { mutableStateOf<B2BHarvestStatus?>(null) }

    val indonesianCurrencyFormat = remember {
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID")).apply {
            maximumFractionDigits = 0
        }
    }

    // Data Simulasi Komoditas Grosir Lokal Bengkalis
    val sampleCommodities = remember {
        listOf(
            B2BWholesaleCommodity(
                id = "B2B-001",
                farmerId = "F-01",
                farmerName = "Pak H. Mahmud Syukri",
                poktanName = "Kelompok Tani Berkah Gambut Mandiri",
                farmerPhone = "081268892110",
                commodityName = "Ubi Kayu / Singkong Gajah",
                variety = "Gajah Super (Pati Tinggi)",
                description = "Cocok untuk industri tepung tapioka dan olahan keripik. Kadar pati 28%, baru panen.",
                pricePerKg = 1500L,
                minOrderKg = 2000,
                availableStockKg = 15000,
                harvestStatus = B2BHarvestStatus.SIAP_ANGKUT,
                estimatedHarvestDate = "Siap Muat Hari Ini",
                pickupPoint = B2BPickupPoint(
                    id = "PKP-01",
                    name = "Kebun Bantan Sari (Blok A)",
                    type = B2BPickupPointType.KEBUN,
                    kecamatan = BengkalisKecamatan.BANTAN,
                    addressDetail = "Jl. Poros Bantan Sari km 12, Kec. Bantan",
                    truckAccessNote = "Muat Truk Colt Diesel Canter (Maks 8 Ton)"
                )
            ),
            B2BWholesaleCommodity(
                id = "B2B-002",
                farmerId = "F-02",
                farmerName = "H. Zulkifli Rahman",
                poktanName = "Gapoktan Harapan Mandau Sejahtera",
                farmerPhone = "081377889922",
                commodityName = "Kelapa Sawit TBS (Tandan Buah Segar)",
                variety = "Marihat Unggul Grade A",
                description = "Buah masak merah segar, berat janjang rata-rata 18-25 kg. Siap angkut langsung ke PKS.",
                pricePerKg = 2450L,
                minOrderKg = 5000,
                availableStockKg = 28000,
                harvestStatus = B2BHarvestStatus.SIAP_ANGKUT,
                estimatedHarvestDate = "Panen Pagi Tadi",
                pickupPoint = B2BPickupPoint(
                    id = "PKP-02",
                    name = "Titik Kumpul Simpang Sebanga",
                    type = B2BPickupPointType.PINGGIR_JALAN_UTAMA,
                    kecamatan = BengkalisKecamatan.MANDAU,
                    addressDetail = "Jl. Lintas Duri - Dumai KM 12, Mandau",
                    truckAccessNote = "Akses Tronton & Fuso 20 Ton Bebas Hambatan"
                )
            ),
            B2BWholesaleCommodity(
                id = "B2B-003",
                farmerId = "F-03",
                farmerName = "Koperasi Tani Gambut Jaya",
                poktanName = "Poktan Siak Jaya",
                farmerPhone = "085299112233",
                commodityName = "Nanas Madu Gambut Riau",
                variety = "Nanas Madu Queen Bengkalis",
                description = "Manis legit tanpa gatal lidah. Pasokan grosir langsung dari kebun gambut Siak Kecil.",
                pricePerKg = 6500L,
                minOrderKg = 1000,
                availableStockKg = 6000,
                harvestStatus = B2BHarvestStatus.PRA_PANEN,
                estimatedHarvestDate = "Estimasi Panen: 3 Hari Lagi",
                pickupPoint = B2BPickupPoint(
                    id = "PKP-03",
                    name = "Gudang Koperasi Lubuk Muda",
                    type = B2BPickupPointType.GUDANG_POKTAN,
                    kecamatan = BengkalisKecamatan.SIAK_KECIL,
                    addressDetail = "Desa Lubuk Muda, Kec. Siak Kecil",
                    truckAccessNote = "Akses Truk Canter & Engkel Muat Lancar"
                )
            ),
            B2BWholesaleCommodity(
                id = "B2B-004",
                farmerId = "F-04",
                farmerName = "Kelompok Tani Durian Bantan",
                poktanName = "Poktan Selat Baru Mandiri",
                farmerPhone = "081276543210",
                commodityName = "Durian Tembaga Selat Baru",
                variety = "Durian Kampung Tembaga Asli",
                description = "Daging tebal kuning tembaga, rasa legit manis berlemak. Grosir borongan partai keranjang.",
                pricePerKg = 38000L,
                minOrderKg = 500,
                availableStockKg = 2500,
                harvestStatus = B2BHarvestStatus.SIAP_ANGKUT,
                estimatedHarvestDate = "Jatuhan Subuh Tadi",
                pickupPoint = B2BPickupPoint(
                    id = "PKP-04",
                    name = "Dermaga Ro-Ro Air Putih (Pos Muat)",
                    type = B2BPickupPointType.DERMAGA_RORO,
                    kecamatan = BengkalisKecamatan.BENGKALIS,
                    addressDetail = "Pelabuhan Penyeberangan Ro-Ro Air Putih, Bengkalis",
                    truckAccessNote = "Siap Seberang ke Sungai Selari Pakning"
                )
            ),
            B2BWholesaleCommodity(
                id = "B2B-005",
                farmerId = "F-05",
                farmerName = "Pak Ridwan Siregar",
                poktanName = "Poktan Pinggir Bersatu",
                farmerPhone = "082166554433",
                commodityName = "Cabai Merah Keriting",
                variety = "Lokal Sumatera Pedas Segar",
                description = "Cabai petik merah cerah, tangkai segar. Siap supply ke pasar grosir Dumai & Pekanbaru.",
                pricePerKg = 32000L,
                minOrderKg = 300,
                availableStockKg = 1800,
                harvestStatus = B2BHarvestStatus.SIAP_ANGKUT,
                estimatedHarvestDate = "Siap Angkut Hari Ini",
                pickupPoint = B2BPickupPoint(
                    id = "PKP-05",
                    name = "Kebun Pinggir km 8",
                    type = B2BPickupPointType.KEBUN,
                    kecamatan = BengkalisKecamatan.PINGGIR,
                    addressDetail = "Desa Pinggir, Kec. Pinggir",
                    truckAccessNote = "Akses Pickup L300 & Truk Engkel"
                )
            )
        )
    }

    // Filter Logic
    val filteredCommodities = sampleCommodities.filter { item ->
        val matchesSearch = searchQuery.isBlank() ||
                item.commodityName.contains(searchQuery, ignoreCase = true) ||
                item.variety.contains(searchQuery, ignoreCase = true) ||
                item.poktanName.contains(searchQuery, ignoreCase = true)

        val matchesKecamatan = selectedKecamatan == null || item.pickupPoint.kecamatan == selectedKecamatan
        val matchesStatus = selectedStatus == null || item.harvestStatus == selectedStatus

        matchesSearch && matchesKecamatan && matchesStatus
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Katalog Grosir B2B Bengkalis",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PureWhite
                        )
                        Text(
                            text = "Perdagangan Tonase & Rekening Bersama (Escrow)",
                            fontSize = 12.sp,
                            color = PureWhite.copy(alpha = 0.85f)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AgriGreenPrimary
                ),
                actions = {
                    // Tombol cepat ke verifikasi penjemputan
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = EscrowGold,
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .clickable { onOpenPickupVerification() }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalShipping,
                                contentDescription = "Verifikasi Penjemputan",
                                tint = PureWhite,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Scan QR",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = PureWhite
                            )
                        }
                    }
                }
            )
        },
        containerColor = SurfaceBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // 1. Search Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureWhite)
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Cari komoditas grosir (Sawit, Ubi, Nanas)...", fontSize = 14.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Cari",
                            tint = AgriGreenDark
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AgriGreenPrimary,
                        unfocusedBorderColor = CardBorder,
                        focusedContainerColor = PureWhite,
                        unfocusedContainerColor = PureWhite
                    )
                )
            }

            // 2. Filter Kecamatan Horizontal Chips
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureWhite)
                    .padding(bottom = 12.dp)
            ) {
                Text(
                    text = "Filter Wilayah Kecamatan Bengkalis:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Chip "Semua Kecamatan"
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (selectedKecamatan == null) AgriGreenPrimary else PureWhite,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (selectedKecamatan == null) AgriGreenPrimary else CardBorder
                        ),
                        modifier = Modifier.clickable { selectedKecamatan = null }
                    ) {
                        Text(
                            text = "Semua Wilayah",
                            fontSize = 12.sp,
                            fontWeight = if (selectedKecamatan == null) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedKecamatan == null) PureWhite else TextPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }

                    // Chips per Kecamatan
                    BengkalisKecamatan.entries.forEach { kec ->
                        val isSelected = selectedKecamatan == kec
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) AgriGreenPrimary else PureWhite,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) AgriGreenPrimary else CardBorder
                            ),
                            modifier = Modifier.clickable {
                                selectedKecamatan = if (isSelected) null else kec
                            }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                if (kec.isIslandArea) {
                                    Icon(
                                        imageVector = Icons.Default.DirectionsBoat,
                                        contentDescription = "Area Pulau (Perlu Ro-Ro)",
                                        tint = if (isSelected) PureWhite else EscrowGold,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                }
                                Text(
                                    text = kec.displayName,
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) PureWhite else TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Info Bar Total Temuan
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ditemukan ${filteredCommodities.size} Komoditas Partai Besar",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Text(
                    text = "Fee Platform: 3% - 5%",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = AgriGreenDark
                )
            }

            // 3. List Komoditas Grosir
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(filteredCommodities, key = { it.id }) { item ->
                    B2BCommodityWholesaleCard(
                        commodity = item,
                        currencyFormat = indonesianCurrencyFormat,
                        onNegotiateClick = { onNavigateToNegotiate(item) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun B2BCommodityWholesaleCard(
    commodity: B2BWholesaleCommodity,
    currencyFormat: NumberFormat,
    onNegotiateClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header: Nama Petani & Badge Wilayah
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
                            .background(AgriGreenContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Agriculture,
                            contentDescription = "Petani",
                            tint = AgriGreenDark,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = commodity.farmerName,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = "Terverifikasi",
                                tint = AgriGreenPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = commodity.poktanName,
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                    }
                }

                // Badge Status Panen
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (commodity.harvestStatus == B2BHarvestStatus.SIAP_ANGKUT) AgriGreenContainer else EscrowGoldContainer
                ) {
                    Text(
                        text = commodity.harvestStatus.label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (commodity.harvestStatus == B2BHarvestStatus.SIAP_ANGKUT) AgriGreenDark else EscrowGold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Nama Komoditas & Varietas
            Text(
                text = commodity.commodityName,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = "Varietas: ${commodity.variety}",
                fontSize = 13.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Tonase & Harga Box Info
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceBackground)
                    .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Harga Grosir / Kg", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        text = "${currencyFormat.format(commodity.pricePerKg)} / kg",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = AgriGreenDark
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "Stok Tersedia & Min. Order", fontSize = 11.sp, color = TextSecondary)
                    Text(
                        text = "${commodity.availableStockKg} Kg (Min. ${commodity.minOrderKg} Kg)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Titik Kumpul Penjemputan & Akses Armada
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = "Titik Kumpul",
                    tint = AgriGreenPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = "${commodity.pickupPoint.name} (Kec. ${commodity.pickupPoint.kecamatan.name})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Akses Armada: ${commodity.pickupPoint.truckAccessNote}",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action: Tombol Tawar-Menawar B2B (Negotiation)
            Button(
                onClick = onNegotiateClick,
                colors = ButtonDefaults.buttonColors(containerColor = AgriGreenPrimary),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.Handshake,
                    contentDescription = "Tawar Harga",
                    tint = PureWhite,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Ajukan Penawaran Grosir (Tawar B2B)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite
                )
            }
        }
    }
}
