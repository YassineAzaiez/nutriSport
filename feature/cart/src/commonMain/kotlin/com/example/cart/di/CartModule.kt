package com.example.cart.di

import com.example.cart.data.dataSource.CartDataSource
import com.example.cart.data.dataSource.CartDataSourceImp
import com.example.cart.data.repository.CartRepositoryImpl
import com.example.cart.domain.repository.CartRepository
import com.example.cart.domain.usecase.CalculateTotalPriceUseCase
import com.example.cart.domain.usecase.ClearCartUseCase
import com.example.cart.domain.usecase.GetCartItemsUseCase
import com.example.cart.domain.usecase.PlaceOrderUseCase
import com.example.cart.domain.usecase.RemoveFromCartUseCase
import com.example.cart.domain.usecase.UpdateCartItemQuantityUseCase
import com.example.cart.ui.CartStateHolder
import com.example.cart.ui.CartViewModel
import com.example.cart.ui.checkout.CheckoutViewModel
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.FirebaseAuth
import dev.gitlive.firebase.auth.auth
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val cartModule = module {
    single<FirebaseAuth> {
        Firebase.auth
    }
    single<CartDataSource> {
        CartDataSourceImp(get())
    }
    single<CartRepository> {
        CartRepositoryImpl(get(), get())
    }

    factory { GetCartItemsUseCase(get()) }
    factory { RemoveFromCartUseCase(get()) }
    factory { UpdateCartItemQuantityUseCase(get()) }
    factory { ClearCartUseCase(get()) }
    factory { CalculateTotalPriceUseCase(get()) }
    factory { PlaceOrderUseCase(get()) }

    single { CartStateHolder() }
    viewModel { CartViewModel(get(), get(), get(), get(), get()) }
    viewModel { (totalPrice: Double) -> CheckoutViewModel(totalPrice, get(), get(), get()) }
}
