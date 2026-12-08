package com.example.nutrisport.di

import com.example.adminpanel.di.adminPanelModule
import com.example.auth.di.authModule
import com.example.cart.di.cartModule
import com.example.categories.di.categoriesModule
import com.example.data.di.coreDataModule
import com.example.home.di.homeModule
import com.example.profile.di.profileModule
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin as startKoinApplication

private val allFeatureModules = listOf(
    authModule,
    profileModule,
    adminPanelModule,
    homeModule,
    cartModule,
    categoriesModule,
    navigationModule,
)

fun startKoin(config: (KoinApplication.() -> Unit)? = null) {
    startKoinApplication {
        config?.invoke(this)
        modules(allFeatureModules + coreDataModule)
    }
}
