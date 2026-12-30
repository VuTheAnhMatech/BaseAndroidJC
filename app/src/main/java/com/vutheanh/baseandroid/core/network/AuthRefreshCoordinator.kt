package com.vutheanh.baseandroid.core.network

import kotlinx.coroutines.CancellationException

class AuthRefreshCoordinator(
    private val refreshApi: RefreshExchange,
    private val tokenStore: TokenStore,
    private val sessionEvents: SessionEvents
) {
    /**
     * Refreshes credentials unless another caller already replaced [staleAccessToken]
     * while this one was waiting, so concurrent 401s share a single refresh call.
     */
    @Synchronized
    fun refresh(staleAccessToken: String?): TokenPair {
        val refreshToken = tokenStore.refreshToken
            ?: throw AuthRefreshError.InvalidGrant
        val currentAccessToken = tokenStore.accessToken
        if (currentAccessToken != null && currentAccessToken != staleAccessToken) {
            return TokenPair(currentAccessToken, refreshToken)
        }
        return try {
            val tokens = refreshApi.refresh(RefreshRequest(refreshToken)).toTokenPair(refreshToken)
            tokenStore.save(tokens.accessToken, tokens.refreshToken)
            tokens
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            when (error) {
                is AuthRefreshError -> {
                    expireSession()
                    throw error
                }
                is retrofit2.HttpException -> when (error.code()) {
                    400, 401, 403 -> {
                        expireSession()
                        throw AuthRefreshError.InvalidGrant
                    }
                    else -> throw NetworkError.from(error)
                }
                else -> throw NetworkError.from(error)
            }
        }
    }

    private fun expireSession() {
        tokenStore.clear()
        sessionEvents.emit(SessionEvent.Expired)
    }
}
