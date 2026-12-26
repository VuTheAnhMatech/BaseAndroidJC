package com.vutheanh.baseandroid.core.network

import retrofit2.http.Body
import retrofit2.http.POST

interface TokenRefreshApi {
    @POST("auth/refresh")
    suspend fun refresh(@Body request: RefreshRequest): TokenPairResponse
}

data class RefreshRequest(val refreshToken: String)
data class TokenPairResponse(
    val accessToken: String,
    val refreshToken: String?
) {
    fun toTokenPair() = TokenPair(accessToken, refreshToken)
}
