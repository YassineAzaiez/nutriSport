package com.example.nutrisport.di

import com.example.di.startKoin
import org.koin.core.KoinApplication

fun startKoin(config: (KoinApplication.() -> Unit)? = null) {
    startKoin(config)
}