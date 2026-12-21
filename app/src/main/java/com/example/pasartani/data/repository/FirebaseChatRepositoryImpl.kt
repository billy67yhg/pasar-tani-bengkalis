package com.example.pasartani.data.repository

import com.example.pasartani.domain.model.ChatConversation
import com.example.pasartani.domain.model.ChatMessage
import com.example.pasartani.domain.repository.ChatRepository
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseChatRepositoryImpl(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : ChatRepository {

    private val chatsCollection = firestore.collection("chats")
    private val usersCollection = firestore.collection("users")

    override fun observeConversations(userId: String): Flow<List<ChatConversation>> = callbackFlow {
        // Query percakapan di mana pengguna bertindak sebagai buyerId atau farmerId
        val listener = chatsCollection
            .whereIn("buyerId", listOf(userId))
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val list = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(ChatConversation::class.java)?.copy(conversationId = doc.id)
                }?.sortedByDescending { it.lastMessageTimestamp } ?: emptyList()

                trySend(list)
            }

        awaitClose { listener.remove() }
    }

    /**
     * Memantau Pesan Real-time dari Sub-Koleksi: `chats/{conversationId}/messages`
     * Terurut berdasarkan timestamp ascending.
     */
    override fun observeMessages(conversationId: String): Flow<List<ChatMessage>> = callbackFlow {
        val messagesSubCollection = chatsCollection.document(conversationId).collection("messages")

        val listener = messagesSubCollection
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                val messages = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject(ChatMessage::class.java)?.copy(messageId = doc.id)
                } ?: emptyList()

                trySend(messages)
            }

        awaitClose { listener.remove() }
    }

    /**
     * Mengirim pesan baru ke sub-collection `chats/{conversationId}/messages`
     * Dan mengupdate dokumen induk `chats/{conversationId}` dalam Firestore Batch Write.
     */
    override suspend fun sendMessage(conversationId: String, message: ChatMessage): Result<String> {
        return try {
            val conversationRef = chatsCollection.document(conversationId)
            val messageDocRef = conversationRef.collection("messages").document()

            val messagePayload = message.copy(
                messageId = messageDocRef.id,
                conversationId = conversationId,
                timestamp = if (message.timestamp > 0) message.timestamp else System.currentTimeMillis(),
                isRead = false,
                readAt = null
            )

            val batch = firestore.batch()
            batch.set(messageDocRef, messagePayload)

            // Update Metadata Percakapan Utama
            val conversationUpdates = hashMapOf<String, Any>(
                "lastMessage" to message.messageText,
                "lastMessageSenderId" to message.senderId,
                "lastMessageTimestamp" to messagePayload.timestamp
            )

            // Increment unread count untuk penerima
            if (message.receiverId.isNotBlank()) {
                conversationUpdates["unreadCountReceiver"] = FieldValue.increment(1)
            }

            batch.update(conversationRef, conversationUpdates)
            batch.commit().await()

            Result.success(messageDocRef.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Memperbarui status isRead = true dan readAt pada semua pesan masuk yang belum dibaca
     */
    override suspend fun markMessagesAsRead(conversationId: String, currentUserId: String): Result<Unit> {
        return try {
            val messagesRef = chatsCollection.document(conversationId).collection("messages")

            // Ambil semua pesan di mana penerima adalah currentUserId dan isRead == false
            val unreadSnapshot = messagesRef
                .whereEqualTo("receiverId", currentUserId)
                .whereEqualTo("isRead", false)
                .get()
                .await()

            if (!unreadSnapshot.isEmpty) {
                val batch = firestore.batch()
                val now = System.currentTimeMillis()

                for (doc in unreadSnapshot.documents) {
                    batch.update(
                        doc.reference,
                        mapOf(
                            "isRead" to true,
                            "readAt" to now
                        )
                    )
                }

                // Reset unread counter pada metadata percakapan
                batch.update(
                    chatsCollection.document(conversationId),
                    mapOf("unreadCountReceiver" to 0)
                )

                batch.commit().await()
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Memperbarui status kehadiran / online presence pengguna
     * Digunakan oleh Cloud Functions untuk menentukan apakah perlu memicu FCM push notification
     */
    override suspend fun updateUserOnlinePresence(userId: String, isOnline: Boolean): Result<Unit> {
        return try {
            if (userId.isNotBlank()) {
                usersCollection.document(userId).update(
                    mapOf(
                        "isOnline" to isOnline,
                        "lastActiveTimestamp" to System.currentTimeMillis()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getOrCreateConversation(
        buyerId: String,
        buyerName: String,
        farmerId: String,
        farmerName: String
    ): Result<String> {
        return try {
            val convId = "${buyerId}_${farmerId}"
            val docRef = chatsCollection.document(convId)
            val snap = docRef.get().await()

            if (!snap.exists()) {
                val newConversation = ChatConversation(
                    conversationId = convId,
                    buyerId = buyerId,
                    buyerName = buyerName,
                    farmerId = farmerId,
                    farmerName = farmerName,
                    lastMessage = "Percakapan baru dimulai",
                    lastMessageTimestamp = System.currentTimeMillis()
                )
                docRef.set(newConversation).await()
            }

            Result.success(convId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
