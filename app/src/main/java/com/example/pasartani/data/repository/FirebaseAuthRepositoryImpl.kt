package com.example.pasartani.data.repository

import com.example.pasartani.domain.model.UserModel
import com.example.pasartani.domain.model.UserRole
import com.example.pasartani.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestore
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
            val docSnap = try {
                userDocRef.get().await()
            } catch (_: Exception) {
                null
            }

            val userModel: UserModel = if (docSnap != null && docSnap.exists()) {
                val model = docSnap.toObject(UserModel::class.java)
                model?.copy(uid = uid) ?: UserModel(
                    uid = uid,
                    email = trimmedEmail,
                    fullName = authResult.user?.displayName ?: trimmedEmail.substringBefore("@")
                )
            } else {
                // Jika dokumen pengguna belum ada di Firestore, buat dokumen baru
                val defaultModel = UserModel(
                    uid = uid,
                    email = trimmedEmail,
                    fullName = authResult.user?.displayName ?: trimmedEmail.substringBefore("@"),
                    role = UserRole.PETANI
                )
                try {
                    userDocRef.set(defaultModel).await()
                } catch (_: Exception) {}
                defaultModel
            }

            _currentUserState.value = userModel
            Result.success(userModel)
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
