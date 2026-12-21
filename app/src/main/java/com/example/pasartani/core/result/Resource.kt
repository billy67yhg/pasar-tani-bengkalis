package com.example.pasartani.core.result

/**
 * Standard Resource Wrapper untuk Reactive Stream (Kotlin Coroutines & Flow)
 * Digunakan di Domain & Presentation Layer untuk merepresentasikan State UI.
 */
sealed class Resource<out T> {
    data class Success<out T>(val data: T) : Resource<T>()
    data class Error(val message: String, val cause: Throwable? = null) : Resource<Nothing>()
    data class Loading(val message: String? = null) : Resource<Nothing>()

    val isSuccess: Boolean get() = this is Success
    val isError: Boolean get() = this is Error
    val isLoading: Boolean get() = this is Loading

    fun getOrNull(): T? = when (this) {
        is Success -> data
        else -> null
    }
}
