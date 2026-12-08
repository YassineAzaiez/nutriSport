package com.example.nutrisport

import androidx.compose.ui.window.ComposeUIViewController
import com.example.nutrisport.ui.App
import com.example.nutrisport.di.startKoin


fun MainViewController() = ComposeUIViewController({ startKoin(null) }) { App() }