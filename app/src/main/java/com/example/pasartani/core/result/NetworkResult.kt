package com.example.pasartani.core.result

/**
 * NetworkResult wrapper untuk pemanggilan remote API, Firebase Tasks, dan Cloud Functions.
 */
sealed class NetworkResult<out T> {
    data class Success<out T>(val data: T) : NetworkResult<T>()
    data class Failure(val statusCode: Int = -1, val message: String, val exception: Throwable? = null) : NetworkResult<Nothing>()
    data object Loading : NetworkResult<Nothing>()
}
