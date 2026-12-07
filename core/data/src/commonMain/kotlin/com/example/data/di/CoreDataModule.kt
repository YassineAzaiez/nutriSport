package com.example.data.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.example.data.appPreferences.NutriSportAppPreference
import com.example.data.dataSource.SharedDataSource
import com.example.data.dataSource.SharedDataSourceImp
import com.example.data.helpers.fireBaseService.FireBaseServiceApi
import com.example.data.helpers.fireBaseService.FireBaseApiServiceImp
import com.example.data.repository.DataStoreCustomerRepository
import com.example.data.repository.SharedRepositoryImpl
import com.example.domain.cart.CartStateHolder
import com.example.domain.repository.CustomerRepository
import com.example.domain.repository.SharedRepository
import com.example.domain.usecase.AddToCartUseCase
import com.example.domain.usecase.GetProductByIdUseCase
import com.example.domain.usecase.GetProductsUseCase
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.FirebaseAuth
import dev.gitlive.firebase.auth.auth
import dev.gitlive.firebase.firestore.firestore
import org.koin.core.module.Module
import org.koin.dsl.module

expect val platformModule: Module

val coreDataModule = module {

    includes(platformModule)
    single {
        Firebase.firestore
    }
    single<FirebaseAuth> {
        Firebase.auth
    }
    single { NutriSportAppPreference(get<DataStore<Preferences>>()) }
    single<CustomerRepository> { DataStoreCustomerRepository(get()) }
    single { CartStateHolder() }

    single<FireBaseServiceApi> {
        FireBaseApiServiceImp(
            firestoreDBInstance = get(),
        )
    }

    single<SharedDataSource> {
        SharedDataSourceImp(get())
    }
    single<SharedRepository> {
        SharedRepositoryImpl(get(), get())
    }

    factory { GetProductByIdUseCase(get()) }
    factory { GetProductsUseCase(get()) }
    factory { AddToCartUseCase(get()) }

}
