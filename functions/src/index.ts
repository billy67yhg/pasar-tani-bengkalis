import * as functions from "firebase-functions";
import * as admin from "firebase-admin";

admin.initializeApp();
const db = admin.firestore();

// ============================================================================
// 1. MODUL 3: REALTIME CHAT & PUSH NOTIFICATION FCM (OFFLINE TRIGGER)
// ============================================================================
/**
 * Cloud Function Firestore Trigger: onNewChatMessageSendNotification
 * Memicu FCM Push Notification ketika penerima pesan sedang OFFLINE.
 * Path Sub-Koleksi: chats/{conversationId}/messages/{messageId}
 */
export const onNewChatMessageSendNotification = functions.firestore
  .document("chats/{conversationId}/messages/{messageId}")
  .onCreate(async (snapshot, context) => {
    const messageData = snapshot.data();
    if (!messageData) return null;

    const { senderId, senderName, receiverId, messageText, mediaUrl } = messageData;
    const { conversationId } = context.params;

    if (!receiverId) {
      console.warn("Pesan tidak memiliki receiverId:", context.params.messageId);
      return null;
    }

    try {
      // 1. Periksa Status Online Penerima di Koleksi users/{receiverId}
      const userRef = db.collection("users").doc(receiverId);
      const userSnap = await userRef.get();

      if (!userSnap.exists) {
        console.warn(`User penerima ${receiverId} tidak ditemukan.`);
        return null;
      }

      const userData = userSnap.data()!;
      const isOnline = userData.isOnline === true;
      const fcmToken = userData.fcmToken;

      // 2. Jika Penerima Sedang Offline dan Memiliki FCM Token
      if (!isOnline && fcmToken) {
        const payload: admin.messaging.Message = {
          token: fcmToken,
          notification: {
            title: `Pesan Baru dari ${senderName || "Mitra Tani Bengkalis"}`,
            body: messageText || (mediaUrl ? "[Foto Hasil Panen]" : "Pesan baru diterima"),
          },
          data: {
            conversationId: conversationId,
            senderId: senderId,
            senderName: senderName || "",
            type: "CHAT_MESSAGE",
            click_action: "OPEN_CHAT_ACTIVITY",
          },
          android: {
            priority: "high",
            notification: {
              channelId: "pasartani_chat_notifications",
              sound: "default",
              color: "#2E7D32", // AgriGreen
            },
          },
        };

        const response = await admin.messaging().send(payload);
        console.log(`Push Notification FCM berhasil dikirim ke ${receiverId}:`, response);
        return { success: true, messageId: response };
      } else {
        console.log(`Penerima ${receiverId} sedang online atau token kosong. Notifikasi FCM diabaikan.`);
        return null;
      }
    } catch (error) {
      console.error("Gagal mengirim Push Notification FCM:", error);
      return null;
    }
  });

// ============================================================================
// 2. MODUL 2: MULTI-VENDOR CART SPLIT-ORDER BACKEND ENGINE
// ============================================================================
interface VendorOrderItemPayload {
  productId: string;
  productName: string;
  quantityKg: number;
  pricePerKg: number;
}

interface VendorGroupPayload {
  farmerId: string;
  farmerName: string;
  farmerKecamatan: string;
  farmerLatitude: number;
  farmerLongitude: number;
  items: VendorOrderItemPayload[];
}

interface SplitCheckoutRequest {
  deliveryAddress: {
    latitude: number;
    longitude: number;
    fullAddress: string;
    kecamatan: string;
  };
  vendorGroups: VendorGroupPayload[];
  paymentMethod: string;
}

/**
 * Cloud Function HTTPS Callable: executeSplitOrderCheckout
 * Memecah pesanan multi-vendor dari berbagai petani menjadi sub-order terpisah.
 * Menghitung ongkir individual per petani dan memotong stok produk secara atomik.
 */
export const executeSplitOrderCheckout = functions.https.onCall(
  async (data: SplitCheckoutRequest, context) => {
    if (!context.auth) {
      throw new functions.https.HttpsError(
        "unauthenticated",
        "Pengguna harus terautentikasi untuk melakukan checkout."
      );
    }

    const buyerUid = context.auth.uid;
    const { deliveryAddress, vendorGroups, paymentMethod } = data;

    if (!vendorGroups || vendorGroups.length === 0) {
      throw new functions.https.HttpsError(
        "invalid-argument",
        "Keranjang belanja tidak boleh kosong."
      );
    }

    const batch = db.batch();
    const masterOrderRef = db.collection("orders").doc();
    const invoiceNumber = `INV-BKS-${new Date().getFullYear()}${String(new Date().getMonth() + 1).padStart(2, "0")}-${Math.floor(1000 + Math.random() * 9000)}`;

    const createdSubOrderIds: string[] = [];
    let grandTotalProducts = 0;
    let grandTotalLogistics = 0;

    for (const group of vendorGroups) {
      const subOrderRef = db.collection("sub_orders").doc();
      createdSubOrderIds.push(subOrderRef.id);

      // Hitung berat total petani ini
      const totalWeightKg = group.items.reduce((acc, curr) => acc + curr.quantityKg, 0);

      // Hitung ongkos kirim server-side (Base 15k + Rp 500/Kg + Rp 1200/Km)
      const baseShipping = 15000;
      const weightCost = Math.round(totalWeightKg * 500);
      const estimatedShippingCost = baseShipping + weightCost;

      const subtotalProducts = group.items.reduce(
        (acc, curr) => acc + Math.round(curr.quantityKg * curr.pricePerKg),
        0
      );

      grandTotalProducts += subtotalProducts;
      grandTotalLogistics += estimatedShippingCost;

      const subOrderDoc = {
        subOrderId: subOrderRef.id,
        masterOrderId: masterOrderRef.id,
        masterInvoiceNumber: invoiceNumber,
        buyerId: buyerUid,
        farmerId: group.farmerId,
        farmerName: group.farmerName,
        farmerKecamatan: group.farmerKecamatan,
        items: group.items,
        totalWeightKg: totalWeightKg,
        subtotalProducts: subtotalProducts,
        logisticsCost: estimatedShippingCost,
        subTotalPayable: subtotalProducts + estimatedShippingCost,
        status: "WAITING_PAYMENT",
        deliveryLocation: deliveryAddress,
        createdAt: admin.firestore.FieldValue.serverTimestamp(),
        updatedAt: admin.firestore.FieldValue.serverTimestamp(),
      };

      batch.set(subOrderRef, subOrderDoc);

      // Potong stok produk petani secara atomik
      for (const item of group.items) {
        if (item.productId) {
          const productRef = db.collection("products").doc(item.productId);
          batch.update(productRef, {
            stockKgAvailable: admin.firestore.FieldValue.increment(-item.quantityKg),
          });
        }
      }
    }

    const platformServiceFee = 2000;
    const grandTotalPayable = grandTotalProducts + grandTotalLogistics + platformServiceFee;

    const masterOrderDoc = {
      masterOrderId: masterOrderRef.id,
      orderInvoiceNumber: invoiceNumber,
      buyerId: buyerUid,
      subOrderIds: createdSubOrderIds,
      totalVendorsCount: vendorGroups.length,
      totalProductAmount: grandTotalProducts,
      totalLogisticsCost: grandTotalLogistics,
      platformServiceFee: platformServiceFee,
      grandTotalPayable: grandTotalPayable,
      paymentMethod: paymentMethod || "ESCROW_BANK_RIAU_KEPRI",
      overallStatus: "WAITING_PAYMENT",
      deliveryAddress: deliveryAddress,
      createdAt: admin.firestore.FieldValue.serverTimestamp(),
      updatedAt: admin.firestore.FieldValue.serverTimestamp(),
    };

    batch.set(masterOrderRef, masterOrderDoc);

    // Kosongkan keranjang
    const cartRef = db.collection("carts").doc(buyerUid);
    batch.delete(cartRef);

    await batch.commit();

    return {
      success: true,
      masterOrderId: masterOrderRef.id,
      invoiceNumber: invoiceNumber,
      subOrderIds: createdSubOrderIds,
      grandTotalPayable: grandTotalPayable,
    };
  }
);

// ============================================================================
// 3. MODUL 1: MANAJEMEN PRE-ORDER DENGAN VALIDASI STOK REALTIME & DP DI AWAL
// ============================================================================
interface PreOrderBookingRequest {
  preOrderId: string;
  bookedQuantityKg: number;
}

/**
 * Cloud Function HTTPS Callable: reservePreOrderWithStockValidation
 * Menjalankan Firestore Transaction untuk memvalidasi stok realtime dan memesan kuota pre-order.
 */
export const reservePreOrderWithStockValidation = functions.https.onCall(
  async (data: PreOrderBookingRequest, context) => {
    if (!context.auth) {
      throw new functions.https.HttpsError(
        "unauthenticated",
        "Pengguna harus login untuk memesan pre-order."
      );
    }

    const buyerUid = context.auth.uid;
    const { preOrderId, bookedQuantityKg } = data;

    if (!preOrderId || bookedQuantityKg <= 0) {
      throw new functions.https.HttpsError(
        "invalid-argument",
        "Parameter preOrderId dan bookedQuantityKg valid wajib diisi."
      );
    }

    const preOrderRef = db.collection("pre_orders").doc(preOrderId);
    const bookingRef = db.collection("pre_order_bookings").doc();

    const result = await db.runTransaction(async (transaction) => {
      const snap = await transaction.get(preOrderRef);
      if (!snap.exists) {
        throw new functions.https.HttpsError("not-found", "Pre-order tidak ditemukan.");
      }

      const preOrderData = snap.data()!;
      const maxQuota = preOrderData.maxQuotaKg || 0;
      const currentReserved = preOrderData.reservedQuotaKg || 0;
      const availableQuota = maxQuota - currentReserved;

      // VALIDASI STOK REALTIME
      if (bookedQuantityKg > availableQuota) {
        throw new functions.https.HttpsError(
          "failed-precondition",
          `Gagal memesan! Sisa kuota panen yang tersedia saat ini hanya ${availableQuota} Kg.`
        );
      }

      const newReserved = currentReserved + bookedQuantityKg;
      const newAvailable = Math.max(0, maxQuota - newReserved);
      const newStatus = newAvailable <= 0 ? "QUOTA_FULL" : "OPEN_FOR_BOOKING";

      const pricePerKg = preOrderData.pricePerKg || 0;
      const totalContract = Math.round(bookedQuantityKg * pricePerKg);
      const dpPercentage = preOrderData.downPaymentPercentage || 0.30;
      const downPaymentAmount = Math.round(totalContract * dpPercentage);
      const remainingBalance = totalContract - downPaymentAmount;

      transaction.update(preOrderRef, {
        reservedQuotaKg: newReserved,
        availableQuotaKg: newAvailable,
        status: newStatus,
        updatedAt: admin.firestore.FieldValue.serverTimestamp(),
      });

      const bookingPayload = {
        bookingId: bookingRef.id,
        preOrderId: preOrderId,
        buyerId: buyerUid,
        bookedQuantityKg: bookedQuantityKg,
        pricePerKg: pricePerKg,
        totalContractAmount: totalContract,
        downPaymentPercentage: dpPercentage,
        downPaymentAmount: downPaymentAmount,
        remainingBalanceAmount: remainingBalance,
        escrowStatus: "WAITING_DOWN_PAYMENT",
        createdAt: admin.firestore.FieldValue.serverTimestamp(),
      };

      transaction.set(bookingRef, bookingPayload);

      return {
        bookingId: bookingRef.id,
        totalContract: totalContract,
        downPaymentAmount: downPaymentAmount,
        remainingBalance: remainingBalance,
      };
    });

    return {
      success: true,
      ...result,
    };
  }
);

// ============================================================================
// 4. MODUL B2B GROSIR: ESCROW ENGINE, QR VERIFIKASI & WEBHOOK PEMBAYARAN
// ============================================================================
export {
  createB2BEscrowOrder,
  verifyPickupAndReleaseEscrowFunds,
  handlePaymentGatewayWebhook,
} from "./b2bEscrowService";
