package com.example.pasartani.presentation.preorder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pasartani.data.repository.FirebasePreOrderRepositoryImpl
import com.example.pasartani.domain.model.PreOrderCommodity
import com.example.pasartani.domain.model.PreOrderStatus
import com.example.pasartani.domain.repository.PreOrderRepository
import com.example.pasartani.domain.usecase.CreateFarmerPreOrderUseCase
import com.example.pasartani.domain.usecase.ReservePreOrderWithRealtimeStockUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class FarmerPreOrderViewModel(
    private val preOrderRepository: PreOrderRepository = FirebasePreOrderRepositoryImpl(),
    private val createFarmerPreOrderUseCase: CreateFarmerPreOrderUseCase = CreateFarmerPreOrderUseCase(preOrderRepository),
    private val reservePreOrderUseCase: ReservePreOrderWithRealtimeStockUseCase = ReservePreOrderWithRealtimeStockUseCase(preOrderRepository)
) : ViewModel() {

    private val _uiState = MutableStateFlow(FarmerPreOrderUiState())
    val uiState: StateFlow<FarmerPreOrderUiState> = _uiState.asStateFlow()

    init {
        // Seeding data demo jika Firestore masih kosong
        viewModelScope.launch {
            try {
                preOrderRepository.seedDemoPreOrdersIfEmpty()
            } catch (_: Exception) {}
        }
        observePreOrders()
    }

    private fun observePreOrders() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val currentFarmerId = _uiState.value.farmerId

            preOrderRepository.observeFarmerPreOrders(currentFarmerId)
                .catch { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.localizedMessage) }
                }
                .collect { list ->
                    _uiState.update { state ->
                        val selected = state.selectedPreOrder?.let { sel ->
                            list.find { it.preOrderId == sel.preOrderId } ?: list.firstOrNull()
                        } ?: list.firstOrNull()

                        state.copy(
                            preOrders = list,
                            selectedPreOrder = selected,
                            isLoading = false
                        )
                    }
                    validateRealtimeStock()
                }
        }
    }

    fun onCommodityNameChanged(value: String) {
        _uiState.update { it.copy(commodityNameInput = value) }
    }

    fun onMaxQuotaKgChanged(value: String) {
        _uiState.update { it.copy(maxQuotaKgInput = value) }
        validateRealtimeStock()
    }

    fun onMinOrderKgChanged(value: String) {
        _uiState.update { it.copy(minOrderKgInput = value) }
        validateRealtimeStock()
    }

    fun onPricePerKgChanged(value: String) {
        _uiState.update { it.copy(pricePerKgInput = value) }
        recalculateBookingSummary()
    }

    fun onDaysUntilHarvestChanged(days: Int) {
        _uiState.update { it.copy(daysUntilHarvestInput = days) }
    }

    fun onDownPaymentPercentageChanged(percentage: Double) {
        _uiState.update { it.copy(downPaymentPercentageInput = percentage) }
        recalculateBookingSummary()
    }

    fun onDescriptionChanged(value: String) {
        _uiState.update { it.copy(descriptionInput = value) }
    }

    fun onSelectPreOrder(item: PreOrderCommodity) {
        _uiState.update {
            it.copy(
                selectedPreOrder = item,
                simulatedBookingKgInput = item.minimumOrderKg.toInt().toString()
            )
        }
        recalculateBookingSummary()
    }

    fun onSimulatedBookingKgChanged(value: String) {
        _uiState.update { it.copy(simulatedBookingKgInput = value) }
        recalculateBookingSummary()
    }

    private fun validateRealtimeStock() {
        val maxQuota = _uiState.value.maxQuotaKgInput.toDoubleOrNull() ?: 0.0
        val minOrder = _uiState.value.minOrderKgInput.toDoubleOrNull() ?: 0.0

        if (maxQuota <= 0) {
            _uiState.update {
                it.copy(
                    isRealtimeStockValid = false,
                    realtimeStockErrorMessage = "Kuota maksimal harus lebih besar dari 0 Kg."
                )
            }
        } else if (minOrder > maxQuota) {
            _uiState.update {
                it.copy(
                    isRealtimeStockValid = false,
                    realtimeStockErrorMessage = "Minimal pesanan ($minOrder Kg) tidak boleh melebihi kuota panen ($maxQuota Kg)."
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    isRealtimeStockValid = true,
                    realtimeStockErrorMessage = null
                )
            }
        }
    }

    private fun recalculateBookingSummary() {
        val selected = _uiState.value.selectedPreOrder ?: return
        val kg = _uiState.value.simulatedBookingKgInput.toDoubleOrNull() ?: 0.0
        val total = (kg * selected.pricePerKg).toLong()
        val dpRate = selected.downPaymentPercentage
        val dpAmount = (total * dpRate).toLong()
        val remaining = total - dpAmount

        val summary = "Simulasi Pesanan: ${kg.toInt()} Kg\n" +
                "Total Nilai Kontrak: ${formatRupiah(total)}\n" +
                "Wajib DP di Awal (${(dpRate * 100).toInt()}%): ${formatRupiah(dpAmount)} (Masuk Escrow)\n" +
                "Pelunasan Pasca Panen: ${formatRupiah(remaining)}"

        _uiState.update { it.copy(bookingCalculationSummary = summary) }
    }

    /**
     * Memublikasikan Pre-Order Baru ke Firestore
     */
    fun submitNewPreOrder() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }
            val state = _uiState.value

            val maxQuota = state.maxQuotaKgInput.toDoubleOrNull() ?: 0.0
            val minOrder = state.minOrderKgInput.toDoubleOrNull() ?: 10.0
            val pricePerKg = state.pricePerKgInput.toLongOrNull() ?: 0L
            val harvestTimestamp = System.currentTimeMillis() + (state.daysUntilHarvestInput * 86400000L)

            val newCommodity = PreOrderCommodity(
                preOrderId = "",
                farmerId = state.farmerId,
                farmerName = state.farmerName,
                poktanName = state.poktanName,
                commodityName = state.commodityNameInput.ifBlank { "Komoditas Panen Raya Bengkalis" },
                categoryName = state.categoryNameInput,
                description = state.descriptionInput,
                imageUrl = "https://images.unsplash.com/photo-1550258987-190a2d41a8ba?w=600",
                pricePerKg = pricePerKg,
                minimumOrderKg = minOrder,
                maxQuotaKg = maxQuota,
                reservedQuotaKg = 0.0,
                availableQuotaKg = maxQuota,
                estimatedHarvestDate = harvestTimestamp,
                downPaymentPercentage = state.downPaymentPercentageInput,
                isDownPaymentRequired = true,
                status = PreOrderStatus.OPEN_FOR_BOOKING
            )

            val result = createFarmerPreOrderUseCase(newCommodity)
            result.onSuccess { id ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        successMessage = "Pre-order berhasil didaftarkan! (ID: $id)",
                        commodityNameInput = ""
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = "Gagal mendaftarkan pre-order: ${err.localizedMessage}"
                    )
                }
            }
        }
    }

    /**
     * Uji Validasi Real-time Stok & Simulasi Booking
     */
    fun testRealtimeBookingStockValidation() {
        viewModelScope.launch {
            val selected = _uiState.value.selectedPreOrder ?: return@launch
            val kg = _uiState.value.simulatedBookingKgInput.toDoubleOrNull() ?: 0.0

            _uiState.update { it.copy(isSubmitting = true, errorMessage = null, successMessage = null) }

            val result = reservePreOrderUseCase(
                commodity = selected,
                buyerId = "usr_buyer_demo_test",
                buyerName = "PT. Berkah Pangan Sumatera",
                buyerPhone = "081277665544",
                requestedKg = kg
            )

            result.onSuccess { bookingId ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        successMessage = "Validasi Realtime Stok Berhasil! Kuota berhasil dikunci aman. Booking ID: $bookingId"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = "Validasi Gagal / Ditolak Sistem: ${err.localizedMessage}"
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
