package com.example.home.di

import com.example.home.data.dataSource.HomeDataSource
import com.example.home.data.dataSource.HomeDataSourceImp
import com.example.home.data.repository.HomeRepositoryImpl
import com.example.home.domain.repository.HomeRepository
import com.example.home.ui.home.HomeViewModel
import com.example.home.ui.productDetails.ProductDetailsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val homeModule = module {
    single<HomeDataSource> {
        HomeDataSourceImp(get())
    }
    single<HomeRepository> {
        HomeRepositoryImpl(get())
    }
    viewModel {
        HomeViewModel(get())
    }
    viewModel { params ->
        ProductDetailsViewModel(
            productId = params.get(),
            getProductByIdUseCase = get(),
            addToCartUseCase = get(),
            cartStateHolder = get()
        )
    }
}
