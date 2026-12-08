package com.example.nutrisport

import android.app.Application
import com.example.nutrisport.di.initializeAuth
import com.example.nutrisport.di.startKoin
import org.koin.android.ext.koin.androidContext

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        initializeAuth()
        startKoin {
            androidContext(this@MyApplication)
        }
    }
}
