package theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

@Composable
fun NutriSportTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = NutriSportCategoriesColors()

    CompositionLocalProvider(
        LocalNutriSportCategoriesColors provides extraColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = appTypography(),
            content = content
        )
    }
}

object NutriSportTheme {
    val extraColors: NutriSportCategoriesColors
        @Composable
        @ReadOnlyComposable
        get() = LocalNutriSportCategoriesColors.current
}