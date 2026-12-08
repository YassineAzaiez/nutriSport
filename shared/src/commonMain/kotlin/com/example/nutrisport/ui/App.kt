package com.example.nutrisport.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.nutrisport.navigation.AppNavigation
import theme.NutriSportTheme

@Composable
fun App(modifier: Modifier = Modifier) {
    NutriSportTheme {
        Surface(modifier = modifier, color = MaterialTheme.colorScheme.background) {
            AppNavigation(modifier = Modifier)
        }
    }
}
