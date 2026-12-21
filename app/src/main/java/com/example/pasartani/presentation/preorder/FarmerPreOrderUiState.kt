package com.example.pasartani.presentation.preorder

import com.example.pasartani.domain.model.PreOrderCommodity

data class FarmerPreOrderUiState(
    val farmerId: String = "usr_poktan_siakkecil_03",
    val farmerName: String = "Suparman",
    val poktanName: String = "Gapoktan Buah Lestari Bengkalis",
    val preOrders: List<PreOrderCommodity> = emptyList(),
    val selectedPreOrder: PreOrderCommodity? = null,

    // Form Pembuatan Pre-Order Baru
    val commodityNameInput: String = "",
    val categoryNameInput: String = "Hortikultura",
    val maxQuotaKgInput: String = "1000",
    val minOrderKgInput: String = "50",
    val pricePerKgInput: String = "5000",
    val daysUntilHarvestInput: Int = 14,
    val downPaymentPercentageInput: Double = 0.30, // 30% DP di awal
    val descriptionInput: String = "Panen perdana bibit unggul bersertifikasi GAP Pemkab Bengkalis.",

    // Validasi Real-time Stok & Feedback
    val isRealtimeStockValid: Boolean = true,
    val realtimeStockErrorMessage: String? = null,
    val simulatedBookingKgInput: String = "100",
    val bookingCalculationSummary: String? = null,

    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)
