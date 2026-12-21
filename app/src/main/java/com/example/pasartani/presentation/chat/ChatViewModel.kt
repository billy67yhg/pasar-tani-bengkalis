package com.example.pasartani.presentation.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pasartani.data.repository.FirebaseChatRepositoryImpl
import com.example.pasartani.domain.model.ChatMessage
import com.example.pasartani.domain.model.EnterpriseUserRole
import com.example.pasartani.domain.repository.ChatRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ChatViewModel(
    private val chatRepository: ChatRepository = FirebaseChatRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var messagesJob: Job? = null

    init {
        initChatSession(
            conversationId = "conv_buyer01_farmer03",
            currentUserId = "usr_buyer_bengkalis_01",
            partnerId = "usr_poktan_siakkecil_03",
            partnerName = "Suparman (Gapoktan Nenas Siak Kecil)"
        )
    }

    fun initChatSession(
        conversationId: String,
        currentUserId: String,
        partnerId: String,
        partnerName: String
    ) {
        _uiState.update {
            it.copy(
                conversationId = conversationId,
                currentUserId = currentUserId,
                partnerId = partnerId,
                partnerName = partnerName
            )
        }

        // Set online status
        viewModelScope.launch {
            chatRepository.updateUserOnlinePresence(currentUserId, true)
        }

        listenToMessages(conversationId, currentUserId)
    }

    private fun listenToMessages(conversationId: String, currentUserId: String) {
        messagesJob?.cancel()
        messagesJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            chatRepository.observeMessages(conversationId)
                .catch { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.localizedMessage) }
                }
                .collect { messageList ->
                    _uiState.update {
                        it.copy(
                            messages = messageList,
                            isLoading = false
                        )
                    }

                    // Otomatis tandai pesan dari partner sebagai isRead = true
                    chatRepository.markMessagesAsRead(conversationId, currentUserId)
                }
        }
    }

    fun onMessageInputChanged(text: String) {
        _uiState.update { it.copy(messageInput = text) }
    }

    fun sendMessage() {
        val state = _uiState.value
        val text = state.messageInput.trim()
        if (text.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSending = true, messageInput = "") }

            val newMsg = ChatMessage(
                messageId = "",
                conversationId = state.conversationId,
                senderId = state.currentUserId,
                senderName = state.currentUserName,
                senderRole = state.currentUserRole,
                receiverId = state.partnerId,
                messageText = text,
                timestamp = System.currentTimeMillis(),
                isRead = false
            )

            val result = chatRepository.sendMessage(state.conversationId, newMsg)
            result.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSending = false,
                        errorMessage = "Gagal mengirim pesan: ${err.localizedMessage}"
                    )
                }
            }.onSuccess {
                _uiState.update { it.copy(isSending = false) }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        // Set offline status saat keluar dari chat
        val userId = _uiState.value.currentUserId
        viewModelScope.launch {
            chatRepository.updateUserOnlinePresence(userId, false)
        }
    }
}
