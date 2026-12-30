package com.vutheanh.baseandroid.core.di

import androidx.room.Room
import com.vutheanh.baseandroid.core.locale.LanguageSettings
import com.vutheanh.baseandroid.core.network.SecureTokenStore
import com.vutheanh.baseandroid.core.network.TokenStore
import com.vutheanh.baseandroid.data.local.BaseDatabase
import com.vutheanh.baseandroid.data.repository.RoomHomePostRepository
import com.vutheanh.baseandroid.domain.repository.HomePostRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

internal val storageModule = module {
    singleOf(::LanguageSettings)
    single<TokenStore> { SecureTokenStore(androidContext()) }
    single {
        Room.databaseBuilder(androidContext(), BaseDatabase::class.java, "base_android.db")
            // The database only caches server data, so dropping it on schema changes is safe.
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }
    factory { get<BaseDatabase>().homePostDao() }
    factory<HomePostRepository> { RoomHomePostRepository(get(), get()) }
}
