package com.example.pasartani.domain.repository

import com.example.pasartani.domain.model.Cart
import com.example.pasartani.domain.model.EnterpriseUser
import com.example.pasartani.domain.model.GeoPointLocation
import com.example.pasartani.domain.model.MasterOrderDocument
import com.example.pasartani.domain.model.PaymentMethod
import com.example.pasartani.domain.model.SplitOrderCheckoutResult
import com.example.pasartani.domain.model.VendorSubOrderDocument
import kotlinx.coroutines.flow.Flow

/**
 * Interface Repository untuk Transaksi Multi-Vendor Cart & Atomic Split Order
 */
interface MultiVendorCheckoutRepository {
    /**
     * Memantau sub-order untuk petani tertentu secara real-time
     */
    fun observeSubOrdersForFarmer(farmerId: String): Flow<List<VendorSubOrderDocument>>

    /**
     * Memantau riwayat pesanan master pembeli
     */
    fun observeOrdersForBuyer(buyerId: String): Flow<List<MasterOrderDocument>>

    /**
     * Melakukan Checkout Multi-Vendor dengan memecah transaksi menjadi sub-order terpisah per petani
     * Menggunakan Firestore Atomic Batch Write:
     * 1. Simpan Master Order
     * 2. Simpan Sub-Orders per Petani
     * 3. Potong stok produk petani secara atomik
     * 4. Kosongkan keranjang pembeli
     */
    suspend fun executeSplitOrderCheckout(
        buyer: EnterpriseUser,
        cart: Cart,
        deliveryLocation: GeoPointLocation,
        paymentMethod: PaymentMethod
    ): Result<SplitOrderCheckoutResult>
}
