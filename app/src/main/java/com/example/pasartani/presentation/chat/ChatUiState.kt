package com.example.pasartani.presentation.chat

import com.example.pasartani.domain.model.ChatMessage
import com.example.pasartani.domain.model.EnterpriseUserRole

data class ChatUiState(
    val conversationId: String = "conv_buyer01_farmer03",
    val currentUserId: String = "usr_buyer_bengkalis_01",
    val currentUserName: String = "Ahmad Dani (Pembeli)",
    val currentUserRole: EnterpriseUserRole = EnterpriseUserRole.PEMBELI,
    val partnerId: String = "usr_poktan_siakkecil_03",
    val partnerName: String = "Suparman (Gapoktan Buah Lestari)",
    val isPartnerOnline: Boolean = true,
    val messages: List<ChatMessage> = emptyList(),
    val messageInput: String = "",
    val isLoading: Boolean = false,
    val isSending: Boolean = false,
    val errorMessage: String? = null
)
