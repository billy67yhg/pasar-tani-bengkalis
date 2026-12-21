package com.example.pasartani.presentation.order

import com.example.pasartani.domain.model.HarvestListing
import com.example.pasartani.domain.model.LogisticsMode
import com.example.pasartani.domain.model.OrderFinancialBreakdown
import com.example.pasartani.domain.model.OrderStatus
import com.example.pasartani.domain.model.PurchaseOrder
import com.example.pasartani.domain.model.UserModel
import com.example.pasartani.domain.model.UserRole

data class OrderCalculationUiState(
    val harvestListing: HarvestListing = HarvestListing(),
    val availableListings: List<HarvestListing> = emptyList(),
    val orderedTonnage: Double = 10.0,
    val commissionRate: Double = 0.05,            // 0.03 (3%) atau 0.05 (5%)
    val logisticsMode: LogisticsMode = LogisticsMode.FOB_FARM_GATE,
    val logisticsCost: Long = 0L,
    val destinationAddress: String = "Kawasan Industri Tenayan, Kota Pekanbaru",
    val buyerNotes: String = "Truk fuso siap muat langsung di kebun kelompok tani.",
    val financialBreakdown: OrderFinancialBreakdown = OrderFinancialBreakdown(),
    val currentViewerRole: UserRole = UserRole.DISTRIBUTOR, // Untuk preview perspektif 3 aktor
    val currentOrderStatus: OrderStatus = OrderStatus.DRAFT,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val statusSuccessMessage: String? = null,
    val poSubmissionSuccess: Boolean = false,
    val createdPoId: String? = null,
    val activeOrders: List<PurchaseOrder> = emptyList(),
    val selectedOrder: PurchaseOrder? = null,
    val currentLoggedInUser: UserModel? = null,
    val isFirebaseSyncing: Boolean = false
)
