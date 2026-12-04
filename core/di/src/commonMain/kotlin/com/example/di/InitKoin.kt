package com.example.di

import com.example.data.di.coreDataModule
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.Module

fun startKoin(config: (KoinApplication.() -> Unit)? = null, featureModules: List<Module>) {

    startKoin {

        config?.invoke(this)
        modules(featureModules + coreDataModule)
    }

}