package com.example.data.di

import com.example.data.appPreferences.DATA_STORE_FILE_NAME
import com.example.data.appPreferences.createDataStore
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
actual val platformModule = module {
    single {
        createDataStore(
            producePath = {
                androidContext().filesDir.resolve(DATA_STORE_FILE_NAME).absolutePath
            }
        )
    }
}
