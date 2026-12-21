package com.example.pasartani.presentation.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pasartani.data.repository.FirebaseMultiVendorCheckoutRepositoryImpl
import com.example.pasartani.domain.model.Cart
import com.example.pasartani.domain.model.CartItem
import com.example.pasartani.domain.model.GeoPointLocation
import com.example.pasartani.domain.model.HarvestStockType
import com.example.pasartani.domain.model.LogisticsCostCalculator
import com.example.pasartani.domain.model.PaymentMethod
import com.example.pasartani.domain.model.VendorCartGroup
import com.example.pasartani.domain.repository.MultiVendorCheckoutRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class MultiVendorCartViewModel(
    private val checkoutRepository: MultiVendorCheckoutRepository = FirebaseMultiVendorCheckoutRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(MultiVendorCartUiState())
    val uiState: StateFlow<MultiVendorCartUiState> = _uiState.asStateFlow()

    init {
        loadDemo3FarmerCart()
    }

    /**
     * Inisialisasi Keranjang Belanja Berisi 3 Petani Berbeda di Kab. Bengkalis:
     * Petani 1: Poktan Berkah Tani (Bantan) - Kelapa & Cabai
     * Petani 2: Poktan Maju Bersama (Bukit Batu) - Pinang Betara
     * Petani 3: Gapoktan Buah Lestari (Siak Kecil) - Nenas Madu
     */
    fun loadDemo3FarmerCart() {
        val buyerLoc = _uiState.value.deliveryLocation

        val farmer1Loc = GeoPointLocation(latitude = 1.5422, longitude = 102.2155, kecamatan = "Bantan")
        val farmer2Loc = GeoPointLocation(latitude = 1.3411, longitude = 101.9877, kecamatan = "Bukit Batu")
        val farmer3Loc = GeoPointLocation(latitude = 1.2500, longitude = 102.0500, kecamatan = "Siak Kecil")

        val farmer1Items = listOf(
            CartItem(
                cartItemId = "item_01",
                productId = "prod_kelapa_01",
                productName = "Kelapa Bulat Kupas Kering",
                farmerId = "usr_poktan_bantan_01",
                farmerName = "Poktan Berkah Tani Makmur",
                pricePerKg = 4000L,
                quantityKg = 50.0,
                stockType = HarvestStockType.READY_STOCK,
                subtotal = 200000L
            ),
            CartItem(
                cartItemId = "item_02",
                productId = "prod_cabai_01",
                productName = "Cabai Merah Keriting Bantan",
                farmerId = "usr_poktan_bantan_01",
                farmerName = "Poktan Berkah Tani Makmur",
                pricePerKg = 45000L,
                quantityKg = 5.0,
                stockType = HarvestStockType.READY_STOCK,
                subtotal = 225000L
            )
        )

        val farmer2Items = listOf(
            CartItem(
                cartItemId = "item_03",
                productId = "prod_pinang_02",
                productName = "Pinang Betara Kering Super",
                farmerId = "usr_poktan_bukitbatu_02",
                farmerName = "Poktan Maju Bersama",
                pricePerKg = 15000L,
                quantityKg = 20.0,
                stockType = HarvestStockType.READY_STOCK,
                subtotal = 300000L
            )
        )

        val farmer3Items = listOf(
            CartItem(
                cartItemId = "item_04",
                productId = "prod_nenas_03",
                productName = "Nenas Madu Siak Kecil Grade A",
                farmerId = "usr_poktan_siakkecil_03",
                farmerName = "Gapoktan Buah Lestari",
                pricePerKg = 6000L,
                quantityKg = 30.0,
                stockType = HarvestStockType.READY_STOCK,
                subtotal = 180000L
            )
        )

        // Hitung Ongkir Masing-Masing Petani ke Lokasi Pembeli
        val shipping1 = LogisticsCostCalculator.calculateShippingCost(farmer1Loc, buyerLoc, farmer1Items.sumOf { it.quantityKg })
        val shipping2 = LogisticsCostCalculator.calculateShippingCost(farmer2Loc, buyerLoc, farmer2Items.sumOf { it.quantityKg })
        val shipping3 = LogisticsCostCalculator.calculateShippingCost(farmer3Loc, buyerLoc, farmer3Items.sumOf { it.quantityKg })

        val group1 = VendorCartGroup(
            farmerId = "usr_poktan_bantan_01",
            farmerName = "Poktan Berkah Tani Makmur",
            farmerKecamatan = "Bantan",
            items = farmer1Items,
            estimatedLogisticsCost = shipping1
        )

        val group2 = VendorCartGroup(
            farmerId = "usr_poktan_bukitbatu_02",
            farmerName = "Poktan Maju Bersama",
            farmerKecamatan = "Bukit Batu",
            items = farmer2Items,
            estimatedLogisticsCost = shipping2
        )

        val group3 = VendorCartGroup(
            farmerId = "usr_poktan_siakkecil_03",
            farmerName = "Gapoktan Buah Lestari",
            farmerKecamatan = "Siak Kecil",
            items = farmer3Items,
            estimatedLogisticsCost = shipping3
        )

        val vendorGroups = listOf(group1, group2, group3)
        val cart = Cart(
            buyerId = _uiState.value.currentUser.uid,
            vendorGroups = vendorGroups,
            platformServiceFee = 2000L
        )

        _uiState.update { it.copy(cart = cart) }
    }

    fun onPaymentMethodSelected(method: PaymentMethod) {
        _uiState.update { it.copy(paymentMethod = method) }
    }

    /**
     * Eksekusi Split Order Multi-Vendor ke Cloud Firestore
     */
    fun checkoutMultiVendorOrder() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingOut = true, errorMessage = null, successMessage = null) }
            val state = _uiState.value

            val result = checkoutRepository.executeSplitOrderCheckout(
                buyer = state.currentUser,
                cart = state.cart,
                deliveryLocation = state.deliveryLocation,
                paymentMethod = state.paymentMethod
            )

            result.onSuccess { splitResult ->
                _uiState.update {
                    it.copy(
                        isCheckingOut = false,
                        checkoutResult = splitResult,
                        successMessage = "Split Order Berhasil! 1 Transaksi dipecah menjadi ${splitResult.subOrders.size} Sub-Order terpisah (Invoice: ${splitResult.masterOrder.orderInvoiceNumber})."
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isCheckingOut = false,
                        errorMessage = "Gagal memproses split checkout: ${err.localizedMessage}"
                    )
                }
            }
        }
    }

    fun dismissMessages() {
        _uiState.update { it.copy(successMessage = null, errorMessage = null) }
    }

    companion object {
        fun formatRupiah(amount: Long): String {
            val format = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
            format.maximumFractionDigits = 0
            return format.format(amount)
        }
    }
}
