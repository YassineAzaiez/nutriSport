package com.example.auth.di

import com.example.auth.data.dataSource.AuthentificationDataSource
import com.example.auth.data.dataSource.AuthentificationDataSourceImp
import com.example.auth.data.repository.AuthentificationRepositoryImp
import com.example.auth.domain.repository.AuthentificationRepository
import com.example.auth.ui.AuthViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val authModule = module {

    single<AuthentificationDataSource> {
        AuthentificationDataSourceImp(get(), fireBaseAuth = get())
    }

    single<AuthentificationRepository> {
        AuthentificationRepositoryImp(get(), get())
    }
    viewModel {
        AuthViewModel(get())
    }
}
