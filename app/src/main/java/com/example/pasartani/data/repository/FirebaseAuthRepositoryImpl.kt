package com.example.pasartani.data.repository

import com.example.pasartani.domain.model.UserModel
import com.example.pasartani.domain.model.UserRole
import com.example.pasartani.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

class FirebaseAuthRepositoryImpl(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : AuthRepository {

    private val _currentUserState = MutableStateFlow<UserModel?>(null)
    override val currentUserState: StateFlow<UserModel?> = _currentUserState.asStateFlow()

    init {
        // Cek sesi login aktif dari Firebase Auth
        val currentFirebaseUser = auth.currentUser
        if (currentFirebaseUser != null) {
            val uid = currentFirebaseUser.uid
            _currentUserState.value = UserModel(
                uid = uid,
                email = currentFirebaseUser.email ?: "",
                fullName = currentFirebaseUser.displayName ?: currentFirebaseUser.email?.substringBefore("@") ?: "Pengguna Pasar Tani"
            )
            // Sinkronkan profil lengkap secara asynchronous dari Firestore
            firestore.collection("users").document(uid).get()
                .addOnSuccessListener { doc ->
                    if (doc != null && doc.exists()) {
                        val model = doc.toObject(UserModel::class.java)
                        if (model != null) {
                            _currentUserState.value = model.copy(uid = uid)
                        }
                    }
                }
        }
    }

    override suspend fun signIn(email: String, password: String): Result<UserModel> {
        val trimmedEmail = email.trim()
        val trimmedPassword = password.trim()

        // Login selalu memerlukan autentikasi Firebase dan profil server.

        return try {
            val authResult = auth.signInWithEmailAndPassword(trimmedEmail, trimmedPassword).await()
            val uid = authResult.user?.uid ?: throw IllegalStateException("Firebase UID tidak ditemukan")

            // Ambil data profil dari Firestore koleksi 'users'
            val userDocRef = firestore.collection("users").document(uid)
            val profileResult = resolveUserProfileOnSignIn(
                uid = uid,
                email = trimmedEmail,
                displayName = authResult.user?.displayName,
                fetchProfile = {
                    val docSnap = userDocRef.get().await()
                    if (docSnap.exists()) {
                        UserProfileFetchResult.Found(docSnap.toObject(UserModel::class.java))
                    } else {
                        UserProfileFetchResult.NotFound
                    }
                },
                createDefaultProfile = { defaultModel ->
                    userDocRef.set(defaultModel).await()
                }
            )

            profileResult.onSuccess { userModel ->
                _currentUserState.value = userModel
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val friendlyMessage = when (e) {
                is FirebaseAuthInvalidCredentialsException -> "Email atau kata sandi tidak cocok. Silakan periksa kembali."
                is FirebaseAuthUserCollisionException -> "Email ini sudah terdaftar di sistem Firebase."
                is FirebaseAuthWeakPasswordException -> "Kata sandi terlalu pendek. Minimal 6 karakter."
                else -> e.localizedMessage ?: "Gagal masuk ke akun Firebase Auth."
            }
            Result.failure(Exception(friendlyMessage, e))
        }
    }

    override suspend fun register(userModel: UserModel, password: String): Result<UserModel> {
        val trimmedEmail = userModel.email.trim()
        val trimmedPassword = password.trim()

        return try {
            val authResult = auth.createUserWithEmailAndPassword(trimmedEmail, trimmedPassword).await()
            val uid = authResult.user?.uid ?: throw IllegalStateException("UID Firebase tidak ditemukan")
            val finalizedModel = userModel.copy(
                uid = uid,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            // Simpan profil lengkap ke Cloud Firestore (users/{uid})
            firestore.collection("users").document(uid).set(finalizedModel).await()

            _currentUserState.value = finalizedModel
            Result.success(finalizedModel)
        } catch (e: Exception) {
            val friendlyMessage = when (e) {
                is FirebaseAuthUserCollisionException -> "Email '${userModel.email}' sudah terdaftar. Silakan masuk atau gunakan email lain."
                is FirebaseAuthWeakPasswordException -> "Kata sandi terlalu lemah. Minimal 6 karakter."
                is FirebaseAuthInvalidCredentialsException -> "Format email tidak valid."
                else -> e.localizedMessage ?: "Pendaftaran akun ke Firebase gagal."
            }
            Result.failure(Exception(friendlyMessage, e))
        }
    }

    override fun signOut() {
        try {
            auth.signOut()
        } catch (_: Exception) {}
        _currentUserState.value = null
    }
}

internal sealed interface UserProfileFetchResult {
    data class Found(val user: UserModel?) : UserProfileFetchResult
    data object NotFound : UserProfileFetchResult
}

internal suspend fun resolveUserProfileOnSignIn(
    uid: String,
    email: String,
    displayName: String?,
    fetchProfile: suspend () -> UserProfileFetchResult,
    createDefaultProfile: suspend (UserModel) -> Unit
): Result<UserModel> {
    val fetchResult = try {
        fetchProfile()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        return Result.failure(
            Exception(
                "Gagal memuat profil pengguna dari server. Periksa koneksi internet Anda lalu coba lagi.",
                e
            )
        )
    }

    return when (fetchResult) {
        is UserProfileFetchResult.Found -> {
            val existingUser = fetchResult.user
                ?: return Result.failure(
                    IllegalStateException("Data profil akun tidak dapat dibaca. Silakan coba lagi atau hubungi admin.")
                )
            Result.success(existingUser.copy(uid = uid))
        }

        UserProfileFetchResult.NotFound -> {
            val defaultModel = UserModel(
                uid = uid,
                email = email,
                fullName = displayName?.takeIf { it.isNotBlank() } ?: email.substringBefore("@"),
                role = UserRole.PETANI
            )
            try {
                createDefaultProfile(defaultModel)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                return Result.failure(
                    Exception("Gagal membuat profil awal pengguna di server. Silakan coba lagi.", e)
                )
            }
            Result.success(defaultModel)
        }
    }
}
