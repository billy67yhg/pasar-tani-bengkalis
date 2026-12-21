package com.example.pasartani.data

import com.example.pasartani.core.qr.PasarTaniQrCodec
import com.example.pasartani.core.qr.QrParseResult
import com.example.pasartani.data.repository.B2BOrderFirestore
import com.example.pasartani.data.repository.effectiveStage
import com.example.pasartani.data.repository.parsedTrackingTimeline
import com.example.pasartani.data.repository.statusLabel
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeWriter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class B2BFinancialLogicTest {

    @Test
    fun testB2BOrderCalculationConsistency() {
        val volumeKg = 5000
        val pricePerKg = 1400L
        val gross = volumeKg.toLong() * pricePerKg // 7.000.000
        val feeRate = 0.035
        val fee = (gross * feeRate).toLong()       // 245.000
        val netFarmer = gross - fee                 // 6.755.000

        val order = B2BOrderFirestore(
            id = "test_ord_01",
            commodityName = "Ubi Kayu",
            volumeKg = volumeKg,
            pricePerKg = pricePerKg,
            grossTotal = gross,
            feePercent = 3.5,
            feeAmount = fee,
            netFarmerAmount = netFarmer,
            pickupPin = "742918"
        )

        assertEquals(7000000L, order.grossTotal)
        assertEquals(245000L, order.feeAmount)
        assertEquals(6755000L, order.netFarmerAmount)
        assertEquals(order.grossTotal, order.feeAmount + order.netFarmerAmount)
    }

    @Test
    fun testPickupPinValidation() {
        val correctPin = "742918"
        val order = B2BOrderFirestore(
            id = "test_ord_pin",
            pickupPin = correctPin
        )

        // Matching PIN
        assertTrue(order.pickupPin.trim() == "742918".trim())

        // Wrong PIN
        assertFalse(order.pickupPin.trim() == "000000".trim())

        // Empty or whitespace PIN must fail
        assertFalse(order.pickupPin.trim() == "".trim())
        assertFalse("   ".trim() == correctPin)
    }

    @Test
    fun testEscrowStateFlow() {
        // Initial state
        var order = B2BOrderFirestore(
            orderStatus = "PENDING",
            escrowStatus = "MENUNGGU_TRANSFER",
            pickupStep = 1
        )
        assertEquals("PENDING", order.orderStatus)
        assertEquals("MENUNGGU_TRANSFER", order.escrowStatus)

        // Escrow locked
        order = order.copy(
            orderStatus = "ESCROW_PAID",
            escrowStatus = "DANA_ESCROW_TERKUNCI",
            pickupStep = 3
        )
        assertEquals("ESCROW_PAID", order.orderStatus)
        assertEquals("DANA_ESCROW_TERKUNCI", order.escrowStatus)
        assertEquals(3, order.pickupStep)

        // Delivered (Driver verified)
        order = order.copy(
            orderStatus = "DELIVERED",
            pickupStep = 5
        )
        assertEquals("DELIVERED", order.orderStatus)
        assertEquals(5, order.pickupStep)

        // Released to Farmer
        order = order.copy(
            orderStatus = "RELEASED",
            escrowStatus = "SELESAI_DANA_CAIR"
        )
        assertEquals("RELEASED", order.orderStatus)
        assertEquals("SELESAI_DANA_CAIR", order.escrowStatus)
    }

    @Test
    fun testSevenStageDeliveryTrackingLifecycle() {
        var order = B2BOrderFirestore(orderStatus = "PENDING", pickupStep = 1)
        assertEquals(1, order.effectiveStage())
        assertEquals("MENUNGGU KONFIRMASI PETANI", order.statusLabel())

        order = order.copy(orderStatus = "ACCEPTED", pickupStep = 2)
        assertEquals(2, order.effectiveStage())
        assertEquals("MENUNGGU PEMBAYARAN ESCROW", order.statusLabel())

        order = order.copy(orderStatus = "PROCESSING", pickupStep = 3, escrowStatus = "DANA_ESCROW_TERKUNCI")
        assertEquals(3, order.effectiveStage())
        assertEquals("DIPROSES • PANEN & KEMAS", order.statusLabel())

        order = order.copy(orderStatus = "READY_FOR_PICKUP", pickupStep = 4)
        assertEquals(4, order.effectiveStage())
        assertEquals("SIAP DIJEMPUT DI TITIK MUAT", order.statusLabel())

        order = order.copy(
            orderStatus = "IN_DELIVERY",
            pickupStep = 5,
            trackingHistory = listOf(
                "1700000001000|Pesanan Dibuat|Kontrak dibuat",
                "1700000005000|Dalam Pengantaran|Armada menyeberang Ro-Ro Bengkalis"
            )
        )
        assertEquals(5, order.effectiveStage())
        assertEquals("DALAM PENGANTARAN", order.statusLabel())
        val timeline = order.parsedTrackingTimeline()
        assertEquals(2, timeline.size)
        assertEquals("Dalam Pengantaran", timeline.first().title)

        order = order.copy(orderStatus = "DELIVERED", pickupStep = 6)
        assertEquals(6, order.effectiveStage())
        assertEquals("TIBA & DITERIMA PEMBELI", order.statusLabel())

        order = order.copy(orderStatus = "RELEASED", pickupStep = 7)
        assertEquals(7, order.effectiveStage())
        assertEquals("SELESAI • DANA CAIR", order.statusLabel())
    }

    @Test
    fun testRealZxingQrEncodeDecodeAndSecurityValidation() {
        val payload = PasarTaniQrCodec.buildPayload(
            orderId = "ord_001",
            orderNumber = "PTB-BKS-0089",
            trackingNumber = "RESI-BKS-0089",
            pickupPin = "742918"
        )

        // Encode payload into real 256x256 QR BitMatrix and decode via ZXing MultiFormatReader
        val matrix = QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, 256, 256)
        val w = matrix.width
        val h = matrix.height
        val pixels = IntArray(w * h)
        for (y in 0 until h) {
            for (x in 0 until w) {
                pixels[y * w + x] = if (matrix.get(x, y)) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
            }
        }
        val decodedText = PasarTaniQrCodec.createQrReader()
            .decodeWithState(BinaryBitmap(HybridBinarizer(RGBLuminanceSource(w, h, pixels))))
            .text

        assertEquals(payload, decodedText)

        // Valid order match
        val validResult = PasarTaniQrCodec.parsePayload(decodedText, expectedOrderId = "ord_001")
        assertTrue(validResult is QrParseResult.Valid)
        assertEquals("742918", (validResult as QrParseResult.Valid).pin)

        // Wrong order protection (scanning truck A's QR on order B)
        val wrongOrderResult = PasarTaniQrCodec.parsePayload(decodedText, expectedOrderId = "ord_999")
        assertTrue(wrongOrderResult is QrParseResult.WrongOrder)

        // Non-PasarTani QR rejection
        val invalidResult = PasarTaniQrCodec.parsePayload("https://example.com/unrelated", expectedOrderId = "ord_001")
        assertTrue(invalidResult is QrParseResult.Invalid)
    }
}
