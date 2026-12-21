package com.example.pasartani.presentation.checkout

import com.example.pasartani.domain.model.Cart
import com.example.pasartani.domain.model.EnterpriseUser
import com.example.pasartani.domain.model.GeoPointLocation
import com.example.pasartani.domain.model.PaymentMethod
import com.example.pasartani.domain.model.SplitOrderCheckoutResult

data class MultiVendorCartUiState(
    val currentUser: EnterpriseUser = EnterpriseUser(
        uid = "usr_buyer_bengkalis_01",
        displayName = "Ahmad Dani",
        phoneNumber = "081276543210"
    ),
    val deliveryLocation: GeoPointLocation = GeoPointLocation(
        latitude = 1.4883,
        longitude = 102.1466,
        fullAddress = "Jl. Antara No. 45, Wonosari",
        kecamatan = "Bengkalis",
        kabupaten = "Bengkalis"
    ),
    val cart: Cart = Cart(),
    val paymentMethod: PaymentMethod = PaymentMethod.ESCROW_BANK_RIAU_KEPRI,
    val isLoading: Boolean = false,
    val isCheckingOut: Boolean = false,
    val checkoutResult: SplitOrderCheckoutResult? = null,
    val successMessage: String? = null,
    val errorMessage: String? = null
)
