package com.vutheanh.baseandroid.core.network

import okhttp3.Authenticator
import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

private fun HttpUrl.sameOrigin(other: HttpUrl) =
    scheme == other.scheme && host == other.host && port == other.port

class AuthInterceptor(
    environment: ApiEnvironment,
    private val tokenStore: TokenStore
) : Interceptor {
    private val origin = environment.requireBaseUrl()

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.isPublicEndpoint()) {
            return chain.proceed(request.newBuilder().removeHeader("Authorization").build())
        }
        if (!request.url.sameOrigin(origin)) return chain.proceed(request)
        val token = tokenStore.accessToken
        if (token.isNullOrBlank()) return chain.proceed(request)
        return chain.proceed(request.newBuilder().header("Authorization", "Bearer $token").build())
    }
}

class AuthAuthenticator(
    environment: ApiEnvironment,
    private val coordinator: AuthRefreshCoordinator
) : Authenticator {
    private val origin = environment.requireBaseUrl()

    override fun authenticate(route: Route?, response: Response): Request? {
        val request = response.request
        if (!request.url.sameOrigin(origin) || request.isPublicEndpoint()) return null
        if (response.priorResponse != null || request.body?.isOneShot() == true) return null
        val header = request.header(AUTHORIZATION) ?: return null
        if (!header.startsWith(BEARER_PREFIX)) return null
        val token = try {
            coordinator.refresh(header.removePrefix(BEARER_PREFIX)).accessToken
        } catch (_: AuthRefreshError) {
            return null
        } catch (_: NetworkError) {
            return null
        }
        return request.newBuilder()
            .header(AUTHORIZATION, "$BEARER_PREFIX$token")
            .build()
    }

    private companion object {
        const val AUTHORIZATION = "Authorization"
        const val BEARER_PREFIX = "Bearer "
    }
}
