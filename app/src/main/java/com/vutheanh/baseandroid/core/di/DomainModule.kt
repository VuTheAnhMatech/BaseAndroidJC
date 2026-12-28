package com.vutheanh.baseandroid.core.di

import com.vutheanh.baseandroid.domain.repository.HomePostRepository
import com.vutheanh.baseandroid.domain.usecase.GetHomePostUseCase
import com.vutheanh.baseandroid.domain.usecase.LoadHomePostsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object DomainModule {
    @Provides
    fun provideLoadHomePostsUseCase(repository: HomePostRepository) =
        LoadHomePostsUseCase(repository)

    @Provides
    fun provideGetHomePostUseCase(repository: HomePostRepository) =
        GetHomePostUseCase(repository)
}
