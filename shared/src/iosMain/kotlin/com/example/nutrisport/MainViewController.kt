package com.example.nutrisport

import androidx.compose.ui.window.ComposeUIViewController
import com.example.nutrisport.di.initializeAuth
import com.example.nutrisport.di.startKoin
import com.example.nutrisport.ui.App

// Swift calls this by name (MainViewControllerKt.MainViewController), so it keeps the PascalCase.
@Suppress("ktlint:standard:function-naming", "FunctionNaming")
fun MainViewController() = ComposeUIViewController(
    configure = {
        initializeAuth()
        startKoin(null)
    }
) { App() }
