package com.bibble.app

import android.app.Application
import com.bibble.app.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class BibbleApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        startKoin {
            androidContext(this@BibbleApplication)
            modules(appModule)
        }
    }
}