package com.example.nutrisport

import androidx.compose.ui.window.ComposeUIViewController
import com.example.nutrisport.di.startKoin
import com.example.nutrisport.ui.App

// Swift calls this by name (MainViewControllerKt.MainViewController), so it keeps the PascalCase.
@Suppress("ktlint:standard:function-naming")
fun MainViewController() = ComposeUIViewController({ startKoin(null) }) { App() }
