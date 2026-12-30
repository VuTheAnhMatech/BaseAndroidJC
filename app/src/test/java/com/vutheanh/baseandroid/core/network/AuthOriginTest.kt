package com.vutheanh.baseandroid.core.network

import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.Invocation

class AuthOriginTest {
    private val environment = ApiEnvironment.Production("https://api.example.test/v1/")
    private val store = object : TokenStore {
        override var accessToken: String? = "old"
        override var refreshToken: String? = "refresh"
        override fun save(accessToken: String?, refreshToken: String?) {
            this.accessToken = accessToken
            this.refreshToken = refreshToken
        }
        override fun clear() = save(null, null)
    }
    private var refreshes = 0
    private val coordinator = AuthRefreshCoordinator({
        refreshes++
        TokenPairResponse("new", null)
    }, store, SessionEvents())
    private val authenticator = AuthAuthenticator(environment, coordinator)
    private val client = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(environment, store))
        .addInterceptor { chain ->
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1)
                .code(401).message("Unauthorized").body("".toResponseBody()).build()
        }.build()

    @Test fun onlyApiOriginGetsTokenAndOneRetry() {
        val request = Request.Builder().url("https://api.example.test/v1/posts").build()
        client.newCall(request).execute().use { response ->
            assertEquals("Bearer old", response.request.header("Authorization"))
            val retry = requireNotNull(authenticator.authenticate(null, response))
            assertEquals("Bearer new", retry.header("Authorization"))
            val second = response.newBuilder().request(retry)
                .priorResponse(response.newBuilder().body(null).build()).build()
            assertNull(authenticator.authenticate(null, second))
            assertEquals(1, refreshes)
        }
    }

    @Test fun foreignOriginNeverReceivesSessionOrTriggersRefresh() {
        for (url in listOf("http://api.example.test/", "https://api.example.test:444/", "https://other.example.test/")) {
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                assertNull(response.request.header("Authorization"))
                val stale = request.newBuilder().header("Authorization", "Bearer old").build()
                assertNull(authenticator.authenticate(null, response.newBuilder().request(stale).build()))
            }
        }
        assertEquals(0, refreshes)
    }

    private interface PublicApi {
        @PublicEndpoint fun guest()
    }

    @Test fun publicRequestDropsExistingHeaderAndCannotRefresh() {
        val invocation = Invocation.of(PublicApi::class.java.getMethod("guest"), emptyList<Any>())
        val request = Request.Builder().url("https://api.example.test/v1/guest")
            .tag(Invocation::class.java, invocation).header("Authorization", "Bearer old").build()
        client.newCall(request).execute().use { response ->
            assertNull(response.request.header("Authorization"))
            assertNull(authenticator.authenticate(null, response.newBuilder().request(request).build()))
            assertEquals(0, refreshes)
        }
    }
}
