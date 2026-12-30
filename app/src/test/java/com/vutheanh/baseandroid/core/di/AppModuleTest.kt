package com.vutheanh.baseandroid.core.di

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import com.vutheanh.baseandroid.core.network.AuthAuthenticator
import com.vutheanh.baseandroid.core.network.AuthInterceptor
import com.vutheanh.baseandroid.core.network.SessionEvents
import com.vutheanh.baseandroid.core.network.TokenStore
import com.vutheanh.baseandroid.data.remote.HomePostApi
import okhttp3.Authenticator
import okhttp3.OkHttpClient
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.core.qualifier.named
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.koin.test.verify.verify
import retrofit2.Retrofit

class AppModuleTest {
    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun constructorDependenciesAreRegistered() {
        appModule.verify(extraTypes = listOf(Context::class, SavedStateHandle::class))
    }

    @Test
    fun refreshClientDoesNotReenterAuthentication() {
        val testStorage = module {
            single<TokenStore> {
                object : TokenStore {
                    override val accessToken: String? = null
                    override val refreshToken: String? = null
                    override fun save(accessToken: String?, refreshToken: String?) = Unit
                    override fun clear() = Unit
                }
            }
        }
        val application = koinApplication { modules(appModule, testStorage) }
        try {
            val koin = application.koin
            koin.get<HomePostApi>()
            val api = koin.get<OkHttpClient>()
            val refresh = koin.get<Retrofit>(named("refreshRetrofit")).callFactory() as OkHttpClient
            assertTrue(api.interceptors.any { it is AuthInterceptor })
            assertSame(koin.get<AuthAuthenticator>(), api.authenticator)
            assertFalse(refresh.interceptors.any { it is AuthInterceptor })
            assertFalse(refresh.followRedirects)
            assertSame(Authenticator.NONE, refresh.authenticator)
            assertSame(koin.get<SessionEvents>(), koin.get<SessionEvents>())
        } finally {
            application.close()
        }
    }
}
