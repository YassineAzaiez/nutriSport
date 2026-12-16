package com.example.adminpanel.di

import com.example.adminpanel.data.dataSource.AdminPanelDataSource
import com.example.adminpanel.data.dataSource.AdminPanelDataSourceImp
import com.example.adminpanel.data.repository.AdminPanelRepositoryImpl
import com.example.adminpanel.domain.repository.AdminPanelRepository
import com.example.adminpanel.ui.adminPanel.AdminPanelViewModel
import com.example.adminpanel.ui.manageProduct.ManageProductViewModel
import com.example.adminpanel.utils.ProductChangeBus
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.storage.FirebaseStorage
import dev.gitlive.firebase.storage.storage
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val adminPanelModule = module {
    single<FirebaseStorage> {
        Firebase.storage
    }
    single<AdminPanelDataSource> {
        AdminPanelDataSourceImp(
            get(),
            fireBaseStorage = inject()
        )
    }

    single<AdminPanelRepository> {
        AdminPanelRepositoryImpl(get())
    }

    single {
        ProductChangeBus()
    }
    viewModel {
        AdminPanelViewModel(get(), get())
    }

    viewModel { (productId: String) ->
        ManageProductViewModel(productId = productId, repository = get(), changeBus = get())
    }
}
