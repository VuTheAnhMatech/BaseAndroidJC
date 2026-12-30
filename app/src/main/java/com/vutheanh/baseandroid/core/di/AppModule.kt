package com.vutheanh.baseandroid.core.di

import org.koin.dsl.module

internal val appModule = module {
    includes(networkModule, storageModule, domainModule, featureModules)
}
