package com.example.pasartani.domain.repository

import com.example.pasartani.domain.model.ChatConversation
import com.example.pasartani.domain.model.ChatMessage
import kotlinx.coroutines.flow.Flow

/**
 * Interface Repository untuk Fitur In-App Realtime Chat antara Pembeli dan Petani
 * Clean Architecture Domain Layer
 */
interface ChatRepository {
    /**
     * Memantau daftar percakapan aktif pengguna (pembeli atau petani)
     */
    fun observeConversations(userId: String): Flow<List<ChatConversation>>

    /**
     * Memantau pesan secara real-time dari Firestore Sub-collection `chats/{conversationId}/messages`
     */
    fun observeMessages(conversationId: String): Flow<List<ChatMessage>>

    /**
     * Mengirim pesan baru ke sub-collection dan memperbarui metadata percakapan
     */
    suspend fun sendMessage(conversationId: String, message: ChatMessage): Result<String>

    /**
     * Memperbarui status pesan menjadi terbaca (isRead = true, readAt = timestamp)
     */
    suspend fun markMessagesAsRead(conversationId: String, currentUserId: String): Result<Unit>

    /**
     * Mengupdate status online pengguna untuk pemicu notifikasi FCM saat offline
     */
    suspend fun updateUserOnlinePresence(userId: String, isOnline: Boolean): Result<Unit>

    /**
     * Mendapatkan atau membuat ID percakapan baru antara Pembeli dan Petani
     */
    suspend fun getOrCreateConversation(
        buyerId: String,
        buyerName: String,
        farmerId: String,
        farmerName: String
    ): Result<String>
}
