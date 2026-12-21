package com.example.pasartani.presentation.order

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pasartani.data.repository.FirebaseListingRepositoryImpl
import com.example.pasartani.data.repository.FirebaseOrderRepositoryImpl
import com.example.pasartani.domain.model.EscrowDetails
import com.example.pasartani.domain.model.HarvestListing
import com.example.pasartani.domain.model.LogisticsMode
import com.example.pasartani.domain.model.OrderLogistics
import com.example.pasartani.domain.model.OrderStatus
import com.example.pasartani.domain.model.PurchaseOrder
import com.example.pasartani.domain.model.UserModel
import com.example.pasartani.domain.model.UserRole
import com.example.pasartani.domain.repository.ListingRepository
import com.example.pasartani.domain.repository.OrderRepository
import com.example.pasartani.domain.usecase.CalculateOrderCommissionUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

class PurchaseOrderViewModel(
    private val calculateCommissionUseCase: CalculateOrderCommissionUseCase = CalculateOrderCommissionUseCase(),
    private val orderRepository: OrderRepository = FirebaseOrderRepositoryImpl(),
    private val listingRepository: ListingRepository = FirebaseListingRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(OrderCalculationUiState())
    val uiState: StateFlow<OrderCalculationUiState> = _uiState.asStateFlow()

    private var ordersJob: Job? = null
    private var singleOrderJob: Job? = null

    init {
        // Fallback komoditas lokal Bengkalis
        val defaultListing = HarvestListing(
            listingId = "LIST-BKS-0929",
            farmerId = "usr_poktan_bantan_01",
            farmerName = "H. Ahmad Fauzi",
            poktanName = "Poktan Berkah Tani Makmur",
            commodityName = "Kelapa Bulat Kupas Kering (Kualitas Ekspor)",
            commodityCategory = "Perkebunan Rakyat",
            estimatedTonnageAvailable = 25.0,
            minimumOrderTonnage = 5.0,
            pricePerTon = 3500000L,
            harvestDateEstimate = System.currentTimeMillis() + 86400000L * 7,
            kecamatan = "Bantan",
            desa = "Resam Lapis",
            isVerifiedByPPL = true
        )
        loadListingData(defaultListing)

        // Hubungkan ke Firebase Firestore: Seed data awal dan dengarkan listing aktif
        syncListingsFromFirestore()
    }

    private fun syncListingsFromFirestore() {
        viewModelScope.launch {
            _uiState.update { it.copy(isFirebaseSyncing = true) }
            // 1. Seed koleksi jika kosong
            try {
                listingRepository.seedInitialListingsIfEmpty()
            } catch (_: Exception) {}

            // 2. Amati listing aktif secara real-time dari Firestore
            listingRepository.observeActiveListings()
                .catch { e ->
                    _uiState.update { it.copy(isFirebaseSyncing = false) }
                }
                .collect { listings ->
                    _uiState.update { state ->
                        val currentSelectedId = state.harvestListing.listingId
                        val matchedListing = listings.find { it.listingId == currentSelectedId }
                            ?: listings.firstOrNull()
                            ?: state.harvestListing

                        state.copy(
                            availableListings = listings,
                            harvestListing = matchedListing,
                            isFirebaseSyncing = false
                        )
                    }
                    if (listings.isNotEmpty() && _uiState.value.financialBreakdown.grossTotalAmount == 0L) {
                        loadListingData(listings.first())
                    }
                }
        }
    }

    fun setLoggedInUser(user: UserModel) {
        _uiState.update {
            it.copy(
                currentLoggedInUser = user,
                currentViewerRole = user.role
            )
        }
        observeOrdersForCurrentRole()
    }

    private fun observeOrdersForCurrentRole() {
        ordersJob?.cancel()
        val user = _uiState.value.currentLoggedInUser
        val role = _uiState.value.currentViewerRole
        val userId = user?.uid ?: ""

        ordersJob = viewModelScope.launch {
            orderRepository.observeOrdersForUser(userId, role)
                .catch { e ->
                    // Fallback aman bila ada kendala permissions
                }
                .collect { orders ->
                    _uiState.update { state ->
                        val currentSelected = state.selectedOrder
                        val updatedSelected = if (currentSelected != null) {
                            orders.find { it.orderId == currentSelected.orderId } ?: currentSelected
                        } else {
                            orders.firstOrNull()
                        }

                        state.copy(
                            activeOrders = orders,
                            selectedOrder = updatedSelected,
                            currentOrderStatus = updatedSelected?.orderStatus ?: state.currentOrderStatus
                        )
                    }
                }
        }
    }

    fun onListingSelected(listing: HarvestListing) {
        loadListingData(listing)
    }

    fun loadListingData(listing: HarvestListing) {
        val initialTonnage = listing.minimumOrderTonnage.coerceAtLeast(10.0)
            .coerceAtMost(listing.estimatedTonnageAvailable.takeIf { it > 0 } ?: 10.0)
        val initialBreakdown = calculateCommissionUseCase(
            tonnage = initialTonnage,
            pricePerTon = listing.pricePerTon,
            commissionRate = _uiState.value.commissionRate,
            logisticsCost = _uiState.value.logisticsCost
        )

        _uiState.update {
            it.copy(
                harvestListing = listing,
                orderedTonnage = initialTonnage,
                financialBreakdown = initialBreakdown
            )
        }
    }

    fun onTonnageChanged(newTonnage: Double) {
        val min = _uiState.value.harvestListing.minimumOrderTonnage
        val max = _uiState.value.harvestListing.estimatedTonnageAvailable.coerceAtLeast(min)
        val clampedTonnage = newTonnage.coerceIn(min, max)

        val updatedBreakdown = calculateCommissionUseCase(
            tonnage = clampedTonnage,
            pricePerTon = _uiState.value.harvestListing.pricePerTon,
            commissionRate = _uiState.value.commissionRate,
            logisticsCost = _uiState.value.logisticsCost
        )

        _uiState.update {
            it.copy(
                orderedTonnage = clampedTonnage,
                financialBreakdown = updatedBreakdown
            )
        }
    }

    fun onCommissionRateChanged(newRate: Double) {
        val updatedBreakdown = calculateCommissionUseCase(
            tonnage = _uiState.value.orderedTonnage,
            pricePerTon = _uiState.value.harvestListing.pricePerTon,
            commissionRate = newRate,
            logisticsCost = _uiState.value.logisticsCost
        )

        _uiState.update {
            it.copy(
                commissionRate = newRate,
                financialBreakdown = updatedBreakdown
            )
        }
    }

    fun onLogisticsModeChanged(mode: LogisticsMode, estimatedCost: Long = 0L) {
        val updatedBreakdown = calculateCommissionUseCase(
            tonnage = _uiState.value.orderedTonnage,
            pricePerTon = _uiState.value.harvestListing.pricePerTon,
            commissionRate = _uiState.value.commissionRate,
            logisticsCost = estimatedCost
        )

        _uiState.update {
            it.copy(
                logisticsMode = mode,
                logisticsCost = estimatedCost,
                financialBreakdown = updatedBreakdown
            )
        }
    }

    fun onViewerRoleChanged(role: UserRole) {
        _uiState.update { it.copy(currentViewerRole = role) }
        observeOrdersForCurrentRole()
    }

    fun onOrderStatusChanged(status: OrderStatus) {
        _uiState.update { it.copy(currentOrderStatus = status) }
    }

    fun onOrderSelected(order: PurchaseOrder) {
        _uiState.update {
            it.copy(
                selectedOrder = order,
                currentOrderStatus = order.orderStatus
            )
        }
    }

    /**
     * Pengajuan Purchase Order Resmi ke Cloud Firestore
     */
    fun submitPurchaseOrder() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val state = _uiState.value
            val user = state.currentLoggedInUser

            val generatedPoNumber = "PO-BKS-" + (1000..9999).random()

            val buyerId = user?.uid?.takeIf { it.isNotBlank() } ?: "usr_dist_pku_09"
            val buyerCompany = user?.distributorProfile?.companyName?.takeIf { it.isNotBlank() }
                ?: user?.fullName?.takeIf { it.isNotBlank() }
                ?: "PT. Agro Selat Malaka Mandiri"
            val buyerContact = user?.phoneNumber?.takeIf { it.isNotBlank() } ?: "081276543210"

            val newPo = PurchaseOrder(
                orderId = "",
                poNumber = generatedPoNumber,
                listingId = state.harvestListing.listingId,
                commodityName = state.harvestListing.commodityName,
                buyerId = buyerId,
                buyerCompanyName = buyerCompany,
                buyerContact = buyerContact,
                farmerId = state.harvestListing.farmerId.ifBlank { "usr_poktan_bantan_01" },
                farmerPoktanName = state.harvestListing.poktanName.ifBlank { "Poktan Berkah Tani Makmur" },
                farmerContact = "085271882233",
                financialBreakdown = state.financialBreakdown,
                logistics = OrderLogistics(
                    logisticsMode = state.logisticsMode,
                    originAddress = "Desa ${state.harvestListing.desa}, Kec. ${state.harvestListing.kecamatan}, Kab. Bengkalis",
                    destinationAddress = state.destinationAddress
                ),
                escrow = EscrowDetails(),
                orderStatus = OrderStatus.PO_SUBMITTED,
                notes = state.buyerNotes,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            val result = orderRepository.createPurchaseOrder(newPo)
            result.onSuccess { docId ->
                val savedPo = newPo.copy(orderId = docId)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        poSubmissionSuccess = true,
                        createdPoId = docId,
                        selectedOrder = savedPo,
                        currentOrderStatus = OrderStatus.PO_SUBMITTED,
                        statusSuccessMessage = "Purchase Order berhasil diterbitkan ($generatedPoNumber)"
                    )
                }
                listenToSingleOrder(docId)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Gagal memproses PO: ${err.localizedMessage}"
                    )
                }
            }
        }
    }

    private fun listenToSingleOrder(orderId: String) {
        singleOrderJob?.cancel()
        singleOrderJob = viewModelScope.launch {
            orderRepository.observePurchaseOrder(orderId)
                .catch { e -> }
                .collect { updatedOrder ->
                    if (updatedOrder != null) {
                        _uiState.update {
                            it.copy(
                                selectedOrder = updatedOrder,
                                currentOrderStatus = updatedOrder.orderStatus
                            )
                        }
                    }
                }
        }
    }

    /**
     * Interaksi Firebase Aktor 1 (Petani): Menerima PO
     */
    fun acceptOrderByFarmer(orderId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val res = orderRepository.updateOrderStatus(orderId, OrderStatus.PO_ACCEPTED_BY_FARMER.name)
            res.onSuccess {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        currentOrderStatus = OrderStatus.PO_ACCEPTED_BY_FARMER,
                        statusSuccessMessage = "Poktan menyetujui kuota panen PO. Menunggu penyetoran escrow oleh distributor."
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Gagal memperbarui status: ${err.localizedMessage}")
                }
            }
        }
    }

    /**
     * Interaksi Firebase Aktor 2 (Distributor): Menyetor dan mengunggah bukti bayar Escrow
     */
    fun submitEscrowTransferProof(orderId: String, transferRef: String = "BRKS-BKS-${System.currentTimeMillis() % 100000}") {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val bucket = com.example.pasartani.core.di.FirebaseModule.storage.app.options.storageBucket
                ?.takeIf { it.isNotBlank() } ?: "firebase-storage-bucket"
            val proofUrl = "https://firebasestorage.googleapis.com/v0/b/$bucket/o/escrow_proofs%2F$orderId.jpg"
            val res = orderRepository.uploadEscrowPaymentProof(orderId, proofUrl)
            res.onSuccess {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        currentOrderStatus = OrderStatus.ESCROW_PAYMENT_PENDING,
                        statusSuccessMessage = "Bukti transfer rekening escrow Bank Riau Kepri Syariah terkirim (Ref: $transferRef)."
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Gagal mengirim bukti bayar: ${err.localizedMessage}")
                }
            }
        }
    }

    /**
     * Interaksi Firebase Aktor 3 (Admin): Verifikasi dana masuk & kunci rekening escrow
     */
    fun verifyAndHoldEscrowByAdmin(orderId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val res = orderRepository.updateOrderStatus(orderId, OrderStatus.ESCROW_PAYMENT_HELD.name)
            res.onSuccess {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        currentOrderStatus = OrderStatus.ESCROW_PAYMENT_HELD,
                        statusSuccessMessage = "Dana Escrow diverifikasi Admin BAPENDA & dikunci aman di Bank Riau Kepri Syariah."
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Gagal memverifikasi status: ${err.localizedMessage}")
                }
            }
        }
    }

    /**
     * Interaksi Pengiriman Logistik Ro-Ro Bengkalis
     */
    fun dispatchLogistics(orderId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val res = orderRepository.updateOrderStatus(orderId, OrderStatus.IN_TRANSIT.name)
            res.onSuccess {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        currentOrderStatus = OrderStatus.IN_TRANSIT,
                        statusSuccessMessage = "Komoditas sedang dikirim via Armada Ro-Ro Bengkalis (Lintas Air Putih - Sungai Selari)."
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, errorMessage = err.localizedMessage) }
            }
        }
    }

    /**
     * Konfirmasi Penerimaan oleh Distributor
     */
    fun confirmDeliveryReceived(orderId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val res = orderRepository.updateOrderStatus(orderId, OrderStatus.DELIVERED_CONFIRMED.name)
            res.onSuccess {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        currentOrderStatus = OrderStatus.DELIVERED_CONFIRMED,
                        statusSuccessMessage = "Muatan diterima dan timbangan sesuai. Menunggu rilis dana oleh Admin."
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, errorMessage = err.localizedMessage) }
            }
        }
    }

    /**
     * Interaksi Firebase Aktor 3 (Admin): Rilis komisi 3-5% & cairkan dana bersih ke rekening Poktan
     */
    fun releaseEscrowPayoutByAdmin(orderId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val res = orderRepository.releaseEscrowPayout(
                orderId,
                "Komisi Admin platform berhasil dipotong otomatis. Sisa 95%-97% ditransfer ke rekening Poktan."
            )
            res.onSuccess {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        currentOrderStatus = OrderStatus.PAYMENT_RELEASED_TO_FARMER,
                        statusSuccessMessage = "Dana bersih telah dicairkan ke rekening Poktan di Bank Riau Kepri Syariah!"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Gagal mencairkan escrow: ${err.localizedMessage}")
                }
            }
        }
    }

    fun dismissSuccessMessage() {
        _uiState.update { it.copy(statusSuccessMessage = null) }
    }

    fun dismissErrorMessage() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun resetSubmission() {
        _uiState.update {
            it.copy(
                poSubmissionSuccess = false,
                createdPoId = null,
                currentOrderStatus = OrderStatus.DRAFT
            )
        }
    }

    companion object {
        fun formatRupiah(amount: Long): String {
            val format = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
            format.maximumFractionDigits = 0
            return format.format(amount)
        }
    }
}
