package com.vutheanh.baseandroid.core.network

sealed class NetworkError(message: String) : RuntimeException(message) {
    data object InvalidUrl : NetworkError("Invalid URL")
    data object NoInternet : NetworkError("No internet connection")
    data object Timeout : NetworkError("The request timed out")
    data object Unauthorized : NetworkError("Unauthorized")
    data object Forbidden : NetworkError("Forbidden")
    data class Server(val statusCode: Int) : NetworkError("Server error: $statusCode")
    data class Business(val code: Int?, val detail: String?) : NetworkError(detail ?: "Business validation failed")
    data class Decoding(val causeError: Throwable) : NetworkError("Failed to decode response")
}
