package com.example.categories.di

import com.example.categories.ui.CategoryProductsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val categoriesModule = module {
    viewModel { (categoryName: String) -> CategoryProductsViewModel(categoryName, get()) }
}
