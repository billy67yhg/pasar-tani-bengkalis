package com.example.pasartani

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.pasartani.core.di.RepositoryModule
import com.example.pasartani.domain.model.UserRole
import com.example.pasartani.presentation.actors.ActorAppContainer
import com.example.pasartani.presentation.actors.B2BActorRole
import com.example.pasartani.presentation.auth.B2BMultiActorLoginScreen
import com.example.pasartani.presentation.theme.PasarTaniTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PasarTaniTheme {
                // Observasi Profil Akun Pengguna Realtime dari Firebase Auth & Firestore
                val currentUser by RepositoryModule.authRepository.currentUserState.collectAsState()

                // State Peran Aktor yang Sedang Aktif
                var loggedInActorRole by remember { mutableStateOf<B2BActorRole?>(null) }

                // Sinkronkan peran secara reaktif saat profil Firestore termutakhirkan
                androidx.compose.runtime.LaunchedEffect(currentUser?.role) {
                    val role = currentUser?.role
                    if (role != null) {
                        loggedInActorRole = when (role) {
                            UserRole.PETANI -> B2BActorRole.PETANI
                            UserRole.DISTRIBUTOR -> B2BActorRole.DISTRIBUTOR
                            UserRole.ADMIN -> B2BActorRole.ADMIN
                        }
                    }
                }

                if (loggedInActorRole == null) {
                    // 1. GERBANG MASUK & PENDAFTARAN REAL-TIME FIREBASE (PETANI & DISTRIBUTOR)
                    B2BMultiActorLoginScreen(
                        onLoginSuccess = { role ->
                            loggedInActorRole = role
                        }
                    )
                } else {
                    // 2. TAMPILAN DASHBOARD AKTOR TERISOLASI (PETANI / DISTRIBUTOR / ADMIN)
                    ActorAppContainer(
                        initialRole = loggedInActorRole ?: B2BActorRole.PETANI,
                        currentUser = currentUser,
                        onLogoutToLoginScreen = {
                            RepositoryModule.authRepository.signOut()
                            loggedInActorRole = null
                        }
                    )
                }
            }
        }
    }
}