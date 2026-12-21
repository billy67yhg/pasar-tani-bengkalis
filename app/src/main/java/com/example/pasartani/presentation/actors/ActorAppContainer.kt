package com.example.pasartani.presentation.actors

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.pasartani.domain.model.UserModel
import com.example.pasartani.presentation.actors.admin.AdminRootScreen
import com.example.pasartani.presentation.actors.distributor.DistributorRootScreen
import com.example.pasartani.presentation.actors.petani.PetaniRootScreen

enum class B2BActorRole {
    PETANI,
    DISTRIBUTOR,
    ADMIN
}

/**
 * Kontainer Aplikasi Multi-Aktor Pasar Tani Bengkalis (B2B)
 * Menampilkan antarmuka murni terisolasi untuk masing-masing peran pengguna
 */
@Composable
fun ActorAppContainer(
    initialRole: B2BActorRole = B2BActorRole.PETANI,
    currentUser: UserModel? = null,
    onLogoutToLoginScreen: () -> Unit = {}
) {
    Box(modifier = Modifier.fillMaxSize()) {
        when (initialRole) {
            B2BActorRole.PETANI -> PetaniRootScreen(
                currentUser = currentUser,
                onLogout = onLogoutToLoginScreen
            )
            B2BActorRole.DISTRIBUTOR -> DistributorRootScreen(
                currentUser = currentUser,
                onLogout = onLogoutToLoginScreen
            )
            B2BActorRole.ADMIN -> AdminRootScreen(
                onLogout = onLogoutToLoginScreen
            )
        }
    }
}
