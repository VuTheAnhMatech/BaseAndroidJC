package com.vutheanh.baseandroid.core.di

import com.vutheanh.baseandroid.domain.usecase.GetHomePostUseCase
import com.vutheanh.baseandroid.domain.usecase.LoadHomePostsUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

internal val domainModule = module {
    factoryOf(::LoadHomePostsUseCase)
    factoryOf(::GetHomePostUseCase)
}
