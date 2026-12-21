package com.example.pasartani.domain.model

/**
 * Pesan Obrolan Realtime di Sub-Koleksi: `chats/{conversationId}/messages/{messageId}`
 */
data class ChatMessage(
    val messageId: String = "",
    val conversationId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderRole: EnterpriseUserRole = EnterpriseUserRole.PEMBELI,
    val receiverId: String = "",
    val messageText: String = "",
    val mediaUrl: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val readAt: Long? = null
)

/**
 * Metadata Percakapan Utama di Koleksi: `chats/{conversationId}`
 */
data class ChatConversation(
    val conversationId: String = "",
    val buyerId: String = "",
    val buyerName: String = "",
    val buyerAvatarUrl: String = "",
    val farmerId: String = "",
    val farmerName: String = "",
    val farmerAvatarUrl: String = "",
    val lastMessage: String = "",
    val lastMessageSenderId: String = "",
    val lastMessageTimestamp: Long = System.currentTimeMillis(),
    val unreadCountBuyer: Int = 0,
    val unreadCountFarmer: Int = 0,
    val isFarmerOnline: Boolean = false,
    val isBuyerOnline: Boolean = false
)
