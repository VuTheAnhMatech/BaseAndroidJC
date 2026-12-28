package com.vutheanh.baseandroid.core.di

import android.content.Context
import androidx.room.Room
import com.vutheanh.baseandroid.core.network.SecureTokenStore
import com.vutheanh.baseandroid.core.network.TokenStore
import com.vutheanh.baseandroid.core.storage.DataStoreSettingsStore
import com.vutheanh.baseandroid.core.storage.SettingsStore
import com.vutheanh.baseandroid.data.local.BaseDatabase
import com.vutheanh.baseandroid.data.local.HomePostDao
import com.vutheanh.baseandroid.data.repository.RoomHomePostRepository
import com.vutheanh.baseandroid.domain.repository.HomePostRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class StorageBindings {
    @Binds abstract fun bindTokenStore(store: SecureTokenStore): TokenStore
    @Binds abstract fun bindSettingsStore(store: DataStoreSettingsStore): SettingsStore
    @Binds abstract fun bindHomePostRepository(repository: RoomHomePostRepository): HomePostRepository
}

@Module
@InstallIn(SingletonComponent::class)
object StorageModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): BaseDatabase =
        Room.databaseBuilder(context, BaseDatabase::class.java, "base_android.db")
            // The database only caches server data, so dropping it on schema changes is safe.
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideHomePostDao(database: BaseDatabase): HomePostDao = database.homePostDao()
}
