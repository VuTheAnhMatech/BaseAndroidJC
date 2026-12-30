package com.vutheanh.baseandroid.core.network

import com.squareup.moshi.JsonClass
import retrofit2.Call
import retrofit2.HttpException
import retrofit2.http.Body
import retrofit2.http.POST

interface TokenRefreshApi {
    @POST("auth/refresh")
    fun refresh(@Body request: RefreshRequest): Call<TokenPairResponse>
}

fun interface RefreshExchange {
    fun refresh(request: RefreshRequest): TokenPairResponse
}

internal fun TokenRefreshApi.exchange(request: RefreshRequest): TokenPairResponse {
    val response = refresh(request).execute()
    if (!response.isSuccessful) {
        response.errorBody()?.close()
        throw HttpException(response)
    }
    return response.body() ?: throw NetworkError.Decoding(IllegalStateException("Empty refresh response"))
}

@JsonClass(generateAdapter = true)
data class RefreshRequest(val refreshToken: String)

@JsonClass(generateAdapter = true)
data class TokenPairResponse(
    val accessToken: String,
    val refreshToken: String?
) {
    /** Servers that do not rotate refresh tokens omit it; keep the current one in that case. */
    fun toTokenPair(currentRefreshToken: String) =
        TokenPair(accessToken, refreshToken ?: currentRefreshToken)
}
