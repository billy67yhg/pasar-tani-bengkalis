package com.example.pasartani.domain.model

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Model Data untuk Sub-Order Petani Hasil Pemecahan Transaksi (Split Order)
 * Disimpan di koleksi Firestore: `sub_orders`
 */
data class VendorSubOrderDocument(
    val subOrderId: String = "",
    val masterOrderId: String = "",
    val masterInvoiceNumber: String = "",
    val buyerId: String = "",
    val buyerName: String = "",
    val buyerPhoneNumber: String = "",
    val farmerId: String = "",
    val farmerName: String = "",
    val farmerKecamatan: String = "",
    val farmerLocation: GeoPointLocation = GeoPointLocation(),
    val deliveryLocation: GeoPointLocation = GeoPointLocation(),
    val items: List<OrderItem> = emptyList(),
    val totalWeightKg: Double = 0.0,
    val distanceKm: Double = 0.0,
    val requiresRoRoFerry: Boolean = false,
    val subtotalProducts: Long = 0L,
    val logisticsCost: Long = 0L,
    val subTotalPayable: Long = subtotalProducts + logisticsCost,
    val status: EnterpriseOrderStatus = EnterpriseOrderStatus.WAITING_PAYMENT,
    val driverId: String = "",
    val driverName: String = "",
    val trackingAirwayBill: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Master Order yang Merangkum Seluruh Transaksi Multi-Vendor Pembeli
 * Disimpan di koleksi Firestore: `orders`
 */
data class MasterOrderDocument(
    val masterOrderId: String = "",
    val orderInvoiceNumber: String = "",
    val buyerId: String = "",
    val buyerName: String = "",
    val buyerPhoneNumber: String = "",
    val deliveryLocation: GeoPointLocation = GeoPointLocation(),
    val subOrderIds: List<String> = emptyList(),
    val totalVendorsCount: Int = 0,
    val totalProductAmount: Long = 0L,
    val totalLogisticsCost: Long = 0L,
    val platformServiceFee: Long = 2000L,
    val grandTotalPayable: Long = totalProductAmount + totalLogisticsCost + platformServiceFee,
    val paymentMethod: PaymentMethod = PaymentMethod.ESCROW_BANK_RIAU_KEPRI,
    val paymentGatewayToken: String = "",
    val overallStatus: EnterpriseOrderStatus = EnterpriseOrderStatus.WAITING_PAYMENT,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class SplitOrderCheckoutResult(
    val masterOrder: MasterOrderDocument,
    val subOrders: List<VendorSubOrderDocument>
)

/**
 * Utilitas Penghitungan Jarak Geografis (Haversine Formula) & Tarif Logistik Riau / Bengkalis
 */
object LogisticsCostCalculator {
    private const val EARTH_RADIUS_KM = 6371.0
    private const val BASE_FLAT_RATE = 15000L      // Tarif dasar penanganan per pickup petani
    private const val RATE_PER_KM = 1200L          // Rp 1.200 per KM
    private const val RATE_PER_KG = 500L           // Rp 500 per Kg
    private const val RORO_FERRY_SURCHARGE = 45000L // Biaya penyeberangan Ro-Ro Air Putih - Sungai Selari

    /**
     * Menghitung jarak geodesic dalam kilometer antara koordinat Petani dan Pembeli
     */
    fun calculateDistanceKm(from: GeoPointLocation, to: GeoPointLocation): Double {
        if (from.latitude == 0.0 && from.longitude == 0.0) return 15.0 // Fallback jarak lokal
        if (to.latitude == 0.0 && to.longitude == 0.0) return 15.0

        val dLat = Math.toRadians(to.latitude - from.latitude)
        val dLon = Math.toRadians(to.longitude - from.longitude)
        val lat1 = Math.toRadians(from.latitude)
        val lat2 = Math.toRadians(to.latitude)

        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(lat1) * cos(lat2) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        val distance = EARTH_RADIUS_KM * c

        return (String.format(java.util.Locale.US, "%.1f", distance.coerceAtLeast(1.0))).toDouble()
    }

    /**
     * Mengecek apakah rute melewati Selat Bengkalis (Butuh Kapal Ro-Ro)
     * Contoh: Dari Pulau Bengkalis / Bantan menuju daratan Sumatera (Siak Kecil, Bukit Batu, Pekanbaru, Dumai)
     */
    fun isCrossingRoRoFerry(fromKecamatan: String, toKabupaten: String): Boolean {
        val islandKecamatan = listOf("Bengkalis", "Bantan", "Rupat", "Rupat Utara")
        val isOriginIsland = islandKecamatan.any { fromKecamatan.contains(it, ignoreCase = true) }
        val isDestMainland = !islandKecamatan.any { toKabupaten.contains(it, ignoreCase = true) }
        return isOriginIsland && isDestMainland
    }

    /**
     * Kalkulasi Total Ongkir untuk 1 Petani ke Lokasi Pembeli
     */
    fun calculateShippingCost(
        fromLocation: GeoPointLocation,
        toLocation: GeoPointLocation,
        weightKg: Double
    ): Long {
        val distanceKm = calculateDistanceKm(fromLocation, toLocation)
        val requiresRoRo = isCrossingRoRoFerry(fromLocation.kecamatan, toLocation.kecamatan)

        val distanceCost = (distanceKm * RATE_PER_KM).toLong()
        val weightCost = (weightKg * RATE_PER_KG).toLong()
        val roroCost = if (requiresRoRo) RORO_FERRY_SURCHARGE else 0L

        return BASE_FLAT_RATE + distanceCost + weightCost + roroCost
    }
}
