package com.example.nutrisport.di

import NutriSport.shared.BuildConfig
import com.mmk.kmpauth.core.KMPAuth
import com.mmk.kmpauth.google.google

/** Configures sign-in. Call once at app startup, before any screen is composed. */
fun initializeAuth() {
    KMPAuth.initialize {
        google(serverId = BuildConfig.AUTH_WEB_CLIENT_ID)
    }
}
