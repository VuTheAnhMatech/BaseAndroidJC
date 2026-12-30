package com.vutheanh.baseandroid.core.di

import com.vutheanh.baseandroid.presentation.home.HomeViewModel
import com.vutheanh.baseandroid.presentation.postdetail.PostDetailViewModel
import com.vutheanh.baseandroid.presentation.settings.SettingsViewModel
import com.vutheanh.baseandroid.presentation.splash.SplashViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal val featureModules = module {
    viewModelOf(::SplashViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::PostDetailViewModel)
    viewModelOf(::SettingsViewModel)
}
