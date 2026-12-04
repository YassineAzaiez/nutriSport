package theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color


val Yellowish = Color(0xFFEEFF00)
val YellowishMuted = Color(0xFFD4E600)
val Orange = Color(0xFFF24C00)
val OrangeLight = Color(0xFFFF6A2B)
val YellowishDarkContainer = Color(0xFF333500)

val White = Color(0xFFFFFFFF)
val Black = Color(0xFF000000)
val Red = Color(0xFFDD0000)
val RedLight = Color(0xFFFF6B6B)

val GrayLighter = Color(0xFFFAFAFA)
val Gray = Color(0xFFF1F1F1)
val GrayDarker = Color(0xFFEBEBEB)
val GrayMedium = Color(0xFF444444)
val GrayDark = Color(0xFF222222)
val GraySurfaceVariant = Color(0xFF2A2A2A)
val GrayDarkest = Color(0xFF121212)


val CategoryYellow = Color(0xFFFFC738)
val CategoryBlue = Color(0xFF38B3FF)
val CategoryGreen = Color(0xFF19D109)
val CategoryPurple = Color(0xFF8E5EFF)
val CategoryRed = Color(0xFFFF5E60)

@Immutable
data class NutriSportCategoriesColors(
    val categoryYellow: Color = CategoryYellow,
    val categoryBlue: Color = CategoryBlue,
    val categoryGreen: Color = CategoryGreen,
    val categoryPurple: Color = CategoryPurple,
    val categoryRed: Color = CategoryRed,
    val brandYellow: Color = Yellowish,
    val brandOrange: Color = Orange
)

val LocalNutriSportCategoriesColors = staticCompositionLocalOf { NutriSportCategoriesColors() }



val LightColorScheme = lightColorScheme(
    primary = Orange,
    onPrimary = White,
    primaryContainer = Yellowish,
    onPrimaryContainer = Black,

    secondary = Black,
    onSecondary = White,
    secondaryContainer = Gray,
    onSecondaryContainer = Black,

    background = GrayLighter,
    onBackground = Black,
    surface = White,
    onSurface = Black,
    surfaceVariant = Gray,
    onSurfaceVariant = Black,
    surfaceTint = Color.Transparent,
    outline = GrayDarker,
    error = Red,
    onError = White
)

val DarkColorScheme = darkColorScheme(
    primary = YellowishMuted,
    onPrimary = Black,
    primaryContainer = YellowishDarkContainer,
    onPrimaryContainer = Yellowish,

    secondary = OrangeLight,
    onSecondary = Black,
    secondaryContainer = GrayDark,
    onSecondaryContainer = White,

    background = GrayDarkest,
    onBackground = White,

    surface = GrayDark,
    onSurface = White,
    surfaceVariant = GraySurfaceVariant,
    onSurfaceVariant = White,
    surfaceTint = Color.Transparent,
    outline = GrayMedium,
    error = RedLight,
    onError = Black
)