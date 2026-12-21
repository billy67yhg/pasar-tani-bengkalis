package com.example.pasartani.core.di

import com.example.pasartani.data.repository.EnterpriseProductRepositoryImpl
import com.example.pasartani.data.repository.FirebaseAuthRepositoryImpl
import com.example.pasartani.data.repository.FirebaseOrderRepositoryImpl
import com.example.pasartani.domain.repository.AuthRepository
import com.example.pasartani.domain.repository.EnterpriseProductRepository
import com.example.pasartani.domain.repository.OrderRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.storage.FirebaseStorage

/**
 * Dependency Injection Architecture Blueprint (Hilt & ServiceLocator Pattern)
 *
 * Pada konfigurasi Hilt Enterprise:
 * @Module
 * @InstallIn(SingletonComponent::class)
 * object FirebaseModule { ... }
 */
object FirebaseModule {

    val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    val firestore: FirebaseFirestore by lazy {
        val instance = FirebaseFirestore.getInstance()
        try {
            val settings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(
                    PersistentCacheSettings.newBuilder()
                        .setSizeBytes(100 * 1024 * 1024L) // 100MB Offline Cache
                        .build()
                )
                .build()
            instance.firestoreSettings = settings
        } catch (_: Exception) {}
        instance
    }

    val storage: FirebaseStorage by lazy { FirebaseStorage.getInstance() }

    val messaging: FirebaseMessaging by lazy { FirebaseMessaging.getInstance() }
}

/**
 * Repository Module Binder:
 *
 * @Module
 * @InstallIn(SingletonComponent::class)
 * abstract class RepositoryModule {
 *     @Binds
 *     @Singleton
 *     abstract fun bindProductRepository(impl: EnterpriseProductRepositoryImpl): EnterpriseProductRepository
 * }
 */
object RepositoryModule {

    val productRepository: EnterpriseProductRepository by lazy {
        EnterpriseProductRepositoryImpl(firestore = FirebaseModule.firestore)
    }

    val authRepository: AuthRepository by lazy {
        FirebaseAuthRepositoryImpl(auth = FirebaseModule.auth, firestore = FirebaseModule.firestore)
    }

    val orderRepository: OrderRepository by lazy {
        FirebaseOrderRepositoryImpl(firestore = FirebaseModule.firestore, storage = FirebaseModule.storage)
    }

    val preOrderRepository: com.example.pasartani.domain.repository.PreOrderRepository by lazy {
        com.example.pasartani.data.repository.FirebasePreOrderRepositoryImpl(firestore = FirebaseModule.firestore)
    }

    val multiVendorCheckoutRepository: com.example.pasartani.domain.repository.MultiVendorCheckoutRepository by lazy {
        com.example.pasartani.data.repository.FirebaseMultiVendorCheckoutRepositoryImpl(firestore = FirebaseModule.firestore)
    }

    val chatRepository: com.example.pasartani.domain.repository.ChatRepository by lazy {
        com.example.pasartani.data.repository.FirebaseChatRepositoryImpl(firestore = FirebaseModule.firestore)
    }

    val b2bRepository: com.example.pasartani.data.repository.B2BFirestoreRepository by lazy {
        com.example.pasartani.data.repository.B2BFirestoreRepository(firestore = FirebaseModule.firestore)
    }
}
