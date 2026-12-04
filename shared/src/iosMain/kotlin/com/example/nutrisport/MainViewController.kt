package com.example.nutrisport

import androidx.compose.ui.window.ComposeUIViewController
import com.example.di.startKoin


fun MainViewController() = ComposeUIViewController({ startKoin(null) }) { App() }