// Named after what a theme folder usually holds; typography belongs here next to FontSize.
@file:Suppress("MatchingDeclarationName")

package theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import nutrisport.core.systemdesign.generated.resources.Res
import nutrisport.core.systemdesign.generated.resources.bebas_neue_regular
import nutrisport.core.systemdesign.generated.resources.roboto_condensed_medium
import org.jetbrains.compose.resources.Font

object FontSize {
    val EXTRA_SMALL = 10.sp
    val SMALL = 12.sp
    val REGULAR = 14.sp
    val EXTRA_REGULAR = 16.sp
    val MEDIUM = 18.sp
    val EXTRA_MEDIUM = 20.sp
    val LARGE = 30.sp
    val EXTRA_LARGE = 40.sp
}

@Composable
fun getBebasNeueFontFamily() = FontFamily(
    Font(Res.font.bebas_neue_regular, weight = FontWeight.Normal)
)

@Composable
fun getRobotoCondensedFontFamily() = FontFamily(
    Font(Res.font.roboto_condensed_medium, weight = FontWeight.Medium)
)

@Composable
fun appTypography(): Typography {
    val displayFont = getBebasNeueFontFamily()
    val bodyFont = getRobotoCondensedFontFamily()

    return Typography(
        displayLarge = TextStyle(
            fontFamily = displayFont,
            fontWeight = FontWeight.Normal,
            fontSize = FontSize.EXTRA_LARGE
        ),
        displayMedium = TextStyle(
            fontFamily = displayFont,
            fontWeight = FontWeight.Normal,
            fontSize = FontSize.LARGE
        ),
        titleLarge = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Medium,
            fontSize = FontSize.EXTRA_MEDIUM
        ),
        titleMedium = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Medium,
            fontSize = FontSize.MEDIUM
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = FontSize.EXTRA_REGULAR
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = FontSize.REGULAR
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = FontSize.SMALL
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = FontSize.EXTRA_SMALL
        )
    )
}
