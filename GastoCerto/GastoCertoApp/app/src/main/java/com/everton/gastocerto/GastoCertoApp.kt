package com.everton.gastocerto

import android.app.Application
import com.everton.gastocerto.di.appModule
import com.everton.gastocerto.di.networkModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class GastoCertoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@GastoCertoApp)
            modules(networkModule, appModule)
        }
    }
}
