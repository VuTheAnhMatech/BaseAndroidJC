package com.vutheanh.baseandroid.core.network

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRefreshCoordinator @Inject constructor(
    private val refreshApi: TokenRefreshApi,
    private val tokenStore: TokenStore
) {
    private val mutex = Mutex()

    suspend fun refresh(): TokenPair = mutex.withLock {
        val refreshToken = tokenStore.refreshToken
            ?: throw AuthRefreshError.InvalidGrant
        try {
            val tokens = refreshApi.refresh(RefreshRequest(refreshToken)).toTokenPair()
            tokenStore.save(tokens.accessToken, tokens.refreshToken)
            tokens
        } catch (error: Throwable) {
            when (error) {
                is AuthRefreshError -> {
                    tokenStore.clear()
                    throw error
                }
                is retrofit2.HttpException -> when (error.code()) {
                    400, 401, 403 -> {
                        tokenStore.clear()
                        throw AuthRefreshError.InvalidGrant
                    }
                    else -> throw NetworkError.from(error)
                }
                else -> throw NetworkError.from(error)
            }
        }
    }
}
