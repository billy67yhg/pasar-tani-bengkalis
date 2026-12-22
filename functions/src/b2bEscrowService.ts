import * as crypto from "crypto";
import * as functions from "firebase-functions";
import * as admin from "firebase-admin";

const db = admin.firestore();

// ============================================================================
// 1. TIPE DATA & ENUMS B2B ESCROW
// ============================================================================

export type B2BEscrowStatus =
  | "WAITING_ESCROW_PAYMENT"
  | "ESCROW_FUNDS_LOCKED"
  | "PICKUP_IN_PROGRESS"
  | "QUALITY_VERIFIED"
  | "FUNDS_RELEASED_TO_FARMER"
  | "DISPUTED"
  | "CANCELLED";

export interface B2BOrderCreationPayload {
  productId: string;
  commodityName: string;
  sellerId: string;
  sellerName: string;
  sellerPhone: string;
  requestedVolumeKg: number;
  agreedPricePerKg: number;
  pickupPointId: string;
  pickupPointName: string;
  pickupAddress: string;
  kecamatan: string;
  fleetVehiclePlate: string;
  platformFeePercent?: number; // 3.0 s.d 5.0
}

export interface PickupVerificationPayload {
  orderId: string;
  qrToken?: string;
  pinCode?: string;
  actualTonnageKg: number;
  isQualityGradeAccepted: boolean;
  notes?: string;
}

// ============================================================================
// 2. HELPER KALKULASI FEE PLATFORM (3% - 5%) & FORMATTER
// ============================================================================

export function calculatePlatformFee(grossAmount: number, feePercent: number = 4.0): {
  feePercent: number;
  feeAmount: number;
  netFarmerAmount: number;
} {
  // Batasi rentang fee persentase antara 3.0% hingga 5.0%
  const clampedPercent = Math.min(5.0, Math.max(3.0, feePercent));
  const feeAmount = Math.round(grossAmount * (clampedPercent / 100.0));
  const netFarmerAmount = grossAmount - feeAmount;

  return {
    feePercent: clampedPercent,
    feeAmount,
    netFarmerAmount,
  };
}

export function formatRupiah(amount: number): string {
  return new Intl.NumberFormat("id-ID", {
    style: "currency",
    currency: "IDR",
    maximumFractionDigits: 0,
  }).format(amount);
}

// ============================================================================
// 3. INTEGRASI WHATSAPP GATEWAY NOTIFIKASI OTOMATIS (FONNTE / WABLAS / META)
// ============================================================================

export async function sendWhatsAppNotification(
  targetPhone: string,
  message: string
): Promise<boolean> {
  // Format nomor HP ke 628xxx
  let formattedPhone = targetPhone.replace(/[^0-9]/g, "");
  if (formattedPhone.startsWith("0")) {
    formattedPhone = "62" + formattedPhone.slice(1);
  }

  const apiKey = process.env.WHATSAPP_GATEWAY_API_KEY || "";
  const gatewayUrl = process.env.WHATSAPP_GATEWAY_URL || "https://api.fonnte.com/send";

  console.log(`[WhatsApp Gateway Dispatch] Target: ${formattedPhone}`);
  console.log(`[WhatsApp Message Preview]:\n${message}`);

  try {
    // Node.js 18 global fetch API
    if (process.env.NODE_ENV === "production" && apiKey.length > 0) {
      const response = await fetch(gatewayUrl, {
        method: "POST",
        headers: {
          "Authorization": apiKey,
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          target: formattedPhone,
          message: message,
          countryCode: "62",
        }),
      });
      const resJson = await response.json();
      console.log("[WhatsApp Dispatch Result]:", resJson);
    }
    return true;
  } catch (err) {
    console.error("[WhatsApp Dispatch Error]:", err);
    return false;
  }
}

export function generateSecureOrderNumber(now: Date = new Date()): string {
  const year = now.getFullYear();
  const month = String(now.getMonth() + 1).padStart(2, "0");
  const randomSuffix = crypto.randomInt(1000, 10000);
  return `PTB-${year}${month}-${randomSuffix}`;
}

export function generateSecurePinCode(): string {
  return crypto.randomInt(100000, 1000000).toString();
}

export function generateSecureQrToken(orderId: string): string {
  const randomSuffix = crypto.randomBytes(6).toString("hex").toUpperCase();
  return `BKS-QR-${orderId}-${randomSuffix}`;
}

export function generateSecureVirtualAccount(): string {
  return `8214${crypto.randomInt(1000000000, 10000000000)}`;
}

// ============================================================================
// 4. CLOUD FUNCTION: PEMBUATAN ORDER GROSIR & ESCROW SETUP
// ============================================================================

export const createB2BEscrowOrder = functions.https.onCall(
  async (payload: B2BOrderCreationPayload, context) => {
    if (!context.auth) {
      throw new functions.https.HttpsError(
        "unauthenticated",
        "Distributor harus login terlebih dahulu."
      );
    }

    const buyerId = context.auth.uid;
    const {
      productId,
      commodityName,
      sellerId,
      sellerName,
      sellerPhone,
      requestedVolumeKg,
      agreedPricePerKg,
      pickupPointName,
      pickupAddress,
      kecamatan,
      fleetVehiclePlate,
      platformFeePercent = 4.0,
    } = payload;

    if (requestedVolumeKg <= 0 || agreedPricePerKg <= 0) {
      throw new functions.https.HttpsError(
        "invalid-argument",
        "Volume tonase dan harga per kg harus bernilai positif."
      );
    }

    const orderRef = db.collection("b2b_orders").doc();
    const orderNumber = generateSecureOrderNumber();
    const grossTotal = Math.round(requestedVolumeKg * agreedPricePerKg);
    const feeCalculation = calculatePlatformFee(grossTotal, platformFeePercent);

    // Generate 6-Digit PIN & Unique Secure QR Token (CSPRNG)
    const pinCode = generateSecurePinCode();
    const qrToken = generateSecureQrToken(orderRef.id);

    // Virtual Account Resmi Escrow (Bank Riau Kepri Syariah / BRI)
    const virtualAccountNumber = generateSecureVirtualAccount();

    const orderDoc = {
      orderId: orderRef.id,
      orderNumber,
      productId,
      commodityName,
      buyerId,
      sellerId,
      sellerName,
      sellerPhone,
      requestedVolumeKg,
      agreedPricePerKg,
      grossTotalAmount: grossTotal,
      platformFeePercent: feeCalculation.feePercent,
      platformFeeAmount: feeCalculation.feeAmount,
      netFarmerAmount: feeCalculation.netFarmerAmount,
      pickupPointName,
      pickupAddress,
      kecamatan,
      fleetVehiclePlate,
      pinCode,
      qrToken,
      virtualAccountNumber,
      escrowBankName: "Bank Riau Kepri Syariah (Rekening Bersama Pasar Tani)",
      escrowStatus: "WAITING_ESCROW_PAYMENT" as B2BEscrowStatus,
      isTonnageVerified: false,
      isQualityVerified: false,
      createdAt: admin.firestore.FieldValue.serverTimestamp(),
      updatedAt: admin.firestore.FieldValue.serverTimestamp(),
    };

    await orderRef.set(orderDoc);

    // Notifikasi WhatsApp ke Petani tentang Pesanan B2B Baru
    const farmerWhatsAppMsg = 
`🌾 *PASAR TANI BENGKALIS - PERMINTAAN GROSIR MASUK*
----------------------------------------
Halo Bapak/Ibu *${sellerName}*,
Distributor telah membuat pesanan grosir borongan:

📦 *Komoditas:* ${commodityName}
⚖️ *Volume:* ${requestedVolumeKg.toLocaleString("id-ID")} Kg
💰 *Harga Sepakat:* ${formatRupiah(agreedPricePerKg)} / Kg
💵 *Total Transaksi:* ${formatRupiah(grossTotal)}
📍 *Titik Muat:* ${pickupPointName} (${kecamatan})

Dana sedang menunggu transfer ke Rekening Bersama resmi. Anda akan menerima pesan konfirmasi saat dana telah aman di sistem Escrow.`;

    await sendWhatsAppNotification(sellerPhone, farmerWhatsAppMsg);

    return {
      success: true,
      orderId: orderRef.id,
      orderNumber,
      virtualAccountNumber,
      grossTotal,
      platformFeeAmount: feeCalculation.feeAmount,
      netFarmerAmount: feeCalculation.netFarmerAmount,
      pinCode,
      qrToken,
    };
  }
);

// ============================================================================
// 5. CLOUD FUNCTION: SCAN QR / PIN PENJEMPUTAN & RILIS DANA ESCROW ATOMIK
// ============================================================================

export const verifyPickupAndReleaseEscrowFunds = functions.https.onCall(
  async (payload: PickupVerificationPayload, context) => {
    if (!context.auth) {
      throw new functions.https.HttpsError(
        "unauthenticated",
        "Pengguna harus terautentikasi."
      );
    }

    const {
      orderId,
      qrToken,
      pinCode,
      actualTonnageKg,
      isQualityGradeAccepted,
      notes,
    } = payload;

    if (!isQualityGradeAccepted) {
      throw new functions.https.HttpsError(
        "failed-precondition",
        "Mutu dan kualitas komoditas wajib diterima sebelum merilis dana escrow."
      );
    }

    const orderRef = db.collection("b2b_orders").doc(orderId);

    return await db.runTransaction(async (transaction) => {
      const orderSnap = await transaction.get(orderRef);
      if (!orderSnap.exists) {
        throw new functions.https.HttpsError("not-found", "Pesanan B2B tidak ditemukan.");
      }

      const orderData = orderSnap.data()!;
      const currentStatus = orderData.escrowStatus as B2BEscrowStatus;

      // Validasi Status: Dana harus sudah terkunci di Escrow
      if (currentStatus !== "ESCROW_FUNDS_LOCKED" && currentStatus !== "PICKUP_IN_PROGRESS") {
        throw new functions.https.HttpsError(
          "failed-precondition",
          `Status transaksi tidak valid untuk pelepasan dana: ${currentStatus}`
        );
      }

      // Validasi Kode Verifikasi (QR Token atau PIN 6-Digit)
      const isQrValid = qrToken && qrToken === orderData.qrToken;
      const isPinValid = pinCode && pinCode === orderData.pinCode;

      if (!isQrValid && !isPinValid) {
        throw new functions.https.HttpsError(
          "invalid-argument",
          "Kode QR atau PIN Penjemputan tidak cocok dengan data transaksi."
        );
      }

      // Hitung Ulang Nominal berdasarkan Tonase Aktual Timbangan Lapangan
      const agreedPricePerKg = orderData.agreedPricePerKg;
      const finalGrossTotal = Math.round(actualTonnageKg * agreedPricePerKg);
      const feeCalc = calculatePlatformFee(finalGrossTotal, orderData.platformFeePercent || 4.0);

      const farmerId = orderData.sellerId;
      const walletRef = db.collection("wallets").doc(farmerId);
      const walletSnap = await transaction.get(walletRef);

      // Mutasi Saldo Dompet Digital Petani
      if (walletSnap.exists) {
        transaction.update(walletRef, {
          activeBalance: admin.firestore.FieldValue.increment(feeCalc.netFarmerAmount),
          totalEarned: admin.firestore.FieldValue.increment(feeCalc.netFarmerAmount),
          updatedAt: admin.firestore.FieldValue.serverTimestamp(),
        });
      } else {
        transaction.set(walletRef, {
          userId: farmerId,
          activeBalance: feeCalc.netFarmerAmount,
          totalEarned: feeCalc.netFarmerAmount,
          bankName: "Bank Riau Kepri Syariah",
          accountNumber: "101-02-XXXXX",
          accountHolderName: orderData.sellerName,
          updatedAt: admin.firestore.FieldValue.serverTimestamp(),
        });
      }

      // Catat Mutasi Rekening Platform & Escrow Ledger
      const escrowLedgerRef = db.collection("escrow_ledger").doc();
      transaction.set(escrowLedgerRef, {
        orderId,
        orderNumber: orderData.orderNumber,
        farmerId,
        buyerId: orderData.buyerId,
        actualTonnageKg,
        finalGrossTotal,
        platformFeePercent: feeCalc.feePercent,
        platformFeeDeducted: feeCalc.feeAmount,
        netDisbursedToFarmer: feeCalc.netFarmerAmount,
        status: "RELEASED_TO_SELLER",
        releasedAt: admin.firestore.FieldValue.serverTimestamp(),
      });

      // Update Order Status Selesai
      transaction.update(orderRef, {
        actualTonnageKg,
        finalGrossTotal,
        finalNetFarmerAmount: feeCalc.netFarmerAmount,
        escrowStatus: "FUNDS_RELEASED_TO_FARMER" as B2BEscrowStatus,
        isTonnageVerified: true,
        isQualityVerified: true,
        verifiedAt: admin.firestore.FieldValue.serverTimestamp(),
        verificationNotes: notes || "Tuntas scan QR & checklist mutu lapangan",
        updatedAt: admin.firestore.FieldValue.serverTimestamp(),
      });

      // Kirim Notifikasi WhatsApp Pencairan Berhasil
      const successFarmerMsg = 
`✅ *DANA ESCROW BERHASIL CAIR - PASAR TANI BENGKALIS*
----------------------------------------
Yth. *${orderData.sellerName}*,
Penjemputan armada nomor ${orderData.fleetVehiclePlate || "Truk Distributor"} telah tervalidasi!

📦 *Komoditas:* ${orderData.commodityName}
⚖️ *Tonase Timbangan:* ${actualTonnageKg.toLocaleString("id-ID")} Kg
💰 *Total Bruto:* ${formatRupiah(finalGrossTotal)}
📉 *Fee Platform (${feeCalc.feePercent}%):* - ${formatRupiah(feeCalc.feeAmount)}
========================================
💵 *Saldo Bersih Diterima:* *${formatRupiah(feeCalc.netFarmerAmount)}*
========================================
Dana telah langsung masuk ke Saldo Dompet Akun Petani Anda dan siap dicairkan ke rekening bank.`;

      sendWhatsAppNotification(orderData.sellerPhone, successFarmerMsg).catch(console.error);

      return {
        success: true,
        orderNumber: orderData.orderNumber,
        actualTonnageKg,
        finalGrossTotal,
        platformFeeDeducted: feeCalc.feeAmount,
        netDisbursedToFarmer: feeCalc.netFarmerAmount,
        escrowStatus: "FUNDS_RELEASED_TO_FARMER",
      };
    });
  }
);

// ============================================================================
// 6. HTTP WEBHOOK: NOTIFIKASI PEMBAYARAN MIDTRANS / XENDIT (ESCROW LOCKED)
// ============================================================================

export const handlePaymentGatewayWebhook = functions.https.onRequest(
  async (req, res) => {
    try {
      if (req.method !== "POST") {
        res.status(405).send("Method Not Allowed");
        return;
      }

      const body = req.body;
      console.log("[Payment Gateway Webhook Payload]:", JSON.stringify(body));

      // Contoh format payload Midtrans (transaction_status & order_id)
      const orderId = body.order_id || body.external_id;
      const transactionStatus = body.transaction_status || body.status;

      if (!orderId) {
        res.status(400).json({ error: "Missing order_id" });
        return;
      }

      // Cari order di Firestore
      const orderQuery = await db.collection("b2b_orders")
        .where("orderId", "==", orderId)
        .limit(1)
        .get();

      const docSnap = orderQuery.empty 
        ? await db.collection("b2b_orders").doc(orderId).get() 
        : orderQuery.docs[0];

      if (!docSnap.exists) {
        console.warn(`Order ${orderId} tidak ditemukan.`);
        res.status(404).json({ error: "Order not found" });
        return;
      }

      const orderRef = docSnap.ref;
      const orderData = docSnap.data()!;

      // Jika pembayaran sukses terverifikasi (Settlement / Capture / Paid)
      if (
        transactionStatus === "settlement" ||
        transactionStatus === "capture" ||
        transactionStatus === "PAID" ||
        transactionStatus === "COMPLETED"
      ) {
        await orderRef.update({
          escrowStatus: "ESCROW_FUNDS_LOCKED" as B2BEscrowStatus,
          escrowPaidAt: admin.firestore.FieldValue.serverTimestamp(),
          paymentRef: body.transaction_id || body.id || "GATEWAY_VERIFIED",
          updatedAt: admin.firestore.FieldValue.serverTimestamp(),
        });

        // WhatsApp Notifikasi ke Petani: Dana Aman Terkunci, Silakan Siapkan Muatan
        const lockedMsgToFarmer = 
`🔒 *DANA AMAN DI ESCROW - SIAPKAN ANGKUTAN KOMODITAS*
----------------------------------------
Yth. *${orderData.sellerName}*,
Distributor telah melunasi pembayaran sebesar *${formatRupiah(orderData.grossTotalAmount)}* ke Rekening Bersama Resmi Pasar Tani Bengkalis.

📍 *Titik Muat:* ${orderData.pickupPointName}
🚚 *Armada:* ${orderData.fleetVehiclePlate || "Colt Diesel Canter"}
PIN Penjemputan telah diterbitkan. Harap siapkan timbangan dan muatan di lokasi!`;

        await sendWhatsAppNotification(orderData.sellerPhone, lockedMsgToFarmer);
      }

      res.status(200).json({ status: "success", received: true });
    } catch (err: any) {
      console.error("[Webhook Error]:", err);
      res.status(500).json({ error: err.message });
    }
  }
);
