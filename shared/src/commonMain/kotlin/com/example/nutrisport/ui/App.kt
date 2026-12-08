package com.example.nutrisport.ui

import NutriSport.shared.BuildConfig
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.tooling.preview.Preview
import com.example.nutrisport.navigation.AppNavigation
import com.mmk.kmpauth.core.KMPAuth
import com.mmk.kmpauth.google.google
import theme.NutriSportTheme

@Composable
@Preview
fun App() {
    val isPreview = LocalInspectionMode.current

    remember {
        if (!isPreview) {
            KMPAuth.initialize {
                google(serverId = BuildConfig.AUTH_WEB_CLIENT_ID)
            }
        }
    }

    NutriSportTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            AppNavigation(modifier = Modifier)
        }
    }
}
