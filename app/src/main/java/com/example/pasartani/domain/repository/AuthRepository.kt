package com.example.pasartani.domain.repository

import com.example.pasartani.domain.model.UserModel
import kotlinx.coroutines.flow.StateFlow

interface AuthRepository {
    val currentUserState: StateFlow<UserModel?>
    suspend fun signIn(email: String, password: String): Result<UserModel>
    suspend fun register(userModel: UserModel, password: String): Result<UserModel>
    fun signOut()
}
