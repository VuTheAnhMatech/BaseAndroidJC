package com.vutheanh.baseandroid

import android.app.Application
import com.vutheanh.baseandroid.core.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import timber.log.Timber

class BaseAndroidApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@BaseAndroidApplication)
            modules(appModule)
        }
        // Plant a release tree that forwards to the product's crash reporter here.
        if (BuildConfig.DEBUG) Timber.plant(Timber.DebugTree())
    }
}
