package com.example.nutrisport

import androidx.compose.ui.window.ComposeUIViewController
import com.example.nutrisport.di.startKoin
import com.example.nutrisport.ui.App

fun MainViewController() = ComposeUIViewController({ startKoin(null) }) { App() }
