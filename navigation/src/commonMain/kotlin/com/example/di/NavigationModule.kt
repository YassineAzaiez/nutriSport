package com.example.di

import com.example.adminpanel.di.adminPanelModule
import com.example.auth.di.authModule
import com.example.cart.di.cartModule
import com.example.categories.di.categoriesModule
import com.example.home.di.homeModule
import com.example.navigation.AppViewModel
import com.example.profile.di.profileModule
import org.koin.core.KoinApplication
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val navigationModule = module {
    viewModel { AppViewModel(get(), get(), get()) }
}

val allFeatureModules = listOf(
    authModule,
    profileModule,
    adminPanelModule,
    homeModule,
    cartModule,
    categoriesModule,
    navigationModule,
)

fun startKoin(config: (KoinApplication.() -> Unit)? = null) {
    startKoin(
        featureModules = allFeatureModules,
        config = config
    )
}
