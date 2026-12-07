package com.example.nutrisport.di

import com.example.nutrisport.navigation.AppViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val navigationModule = module {
    viewModel { AppViewModel(get(), get(), get()) }
}
