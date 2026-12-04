package com.example.profile.di

import com.example.profile.data.dataSource.ProfileDataSource
import com.example.profile.data.dataSource.ProfileDataSourceImp
import com.example.profile.data.repository.ProfileRepositoryImpl
import com.example.profile.domain.repository.ProfileRepository
import com.example.profile.ui.ProfileViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val profileModule = module {
    single<ProfileDataSource> {
        ProfileDataSourceImp(get())
    }
    single<ProfileRepository> {
        ProfileRepositoryImpl(get(), get(), get())
    }
    viewModel {
        ProfileViewModel(get())
    }
}
