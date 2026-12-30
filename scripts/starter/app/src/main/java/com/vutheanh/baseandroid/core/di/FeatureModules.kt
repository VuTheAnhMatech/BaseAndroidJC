package com.vutheanh.baseandroid.core.di

import com.vutheanh.baseandroid.presentation.splash.SplashViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val featureModules = module {
    viewModelOf(::SplashViewModel)
}
