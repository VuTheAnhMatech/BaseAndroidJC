package com.vutheanh.baseandroid.core.di

import com.squareup.moshi.Moshi
import com.vutheanh.baseandroid.BuildConfig
import com.vutheanh.baseandroid.core.network.ApiEnvironment
import com.vutheanh.baseandroid.core.network.AuthAuthenticator
import com.vutheanh.baseandroid.core.network.AuthInterceptor
import com.vutheanh.baseandroid.core.network.AuthRefreshCoordinator
import com.vutheanh.baseandroid.core.network.RefreshExchange
import com.vutheanh.baseandroid.core.network.SessionEvents
import com.vutheanh.baseandroid.core.network.TokenRefreshApi
import com.vutheanh.baseandroid.core.network.exchange
import com.vutheanh.baseandroid.data.remote.HomePostApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

private val refreshClient = named("refreshClient")
private val refreshRetrofit = named("refreshRetrofit")

internal val networkModule = module {
    singleOf(::SessionEvents)
    singleOf(::AuthRefreshCoordinator)
    singleOf(::AuthInterceptor)
    singleOf(::AuthAuthenticator)
    single { ApiEnvironment.from(BuildConfig.API_ENVIRONMENT, BuildConfig.API_BASE_URL) }
    single { Moshi.Builder().build() }
    single {
        HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        }
    }
    single(refreshClient) {
        OkHttpClient.Builder().followRedirects(false).addInterceptor(get<HttpLoggingInterceptor>()).build()
    }
    single(refreshRetrofit) { createRetrofit(get(), get(refreshClient), get()) }
    single { get<Retrofit>(refreshRetrofit).create(TokenRefreshApi::class.java) }
    single { RefreshExchange(get<TokenRefreshApi>()::exchange) }
    single {
        OkHttpClient.Builder()
            .addInterceptor(get<HttpLoggingInterceptor>())
            .addInterceptor(get<AuthInterceptor>())
            .authenticator(get<AuthAuthenticator>())
            .build()
    }
    single { createRetrofit(get(), get(), get()) }
    single { get<Retrofit>().create(HomePostApi::class.java) }
}

private fun createRetrofit(environment: ApiEnvironment, client: OkHttpClient, moshi: Moshi): Retrofit {
    return Retrofit.Builder()
        .baseUrl(environment.requireBaseUrl())
        .client(client)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
}
