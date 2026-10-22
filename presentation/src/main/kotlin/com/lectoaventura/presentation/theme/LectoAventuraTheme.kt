package com.lectoaventura.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.lectoaventura.presentation.R

@OptIn(ExperimentalTextApi::class)
val MagicFont = FontFamily(listOf(400, 600, 700, 800, 900).map { weight ->
    Font(R.font.nunito, weight = FontWeight(weight), variationSettings = FontVariation.Settings(FontVariation.weight(weight)))
})

private val BaseType = Typography()
private val MagicTypography = Typography(
    displayLarge = BaseType.displayLarge.copy(fontFamily = MagicFont, fontWeight = FontWeight.Black),
    displayMedium = BaseType.displayMedium.copy(fontFamily = MagicFont, fontWeight = FontWeight.Black),
    displaySmall = BaseType.displaySmall.copy(fontFamily = MagicFont, fontWeight = FontWeight.Black),
    headlineLarge = BaseType.headlineLarge.copy(fontFamily = MagicFont, fontWeight = FontWeight.Black),
    headlineMedium = BaseType.headlineMedium.copy(fontFamily = MagicFont, fontWeight = FontWeight.ExtraBold),
    headlineSmall = BaseType.headlineSmall.copy(fontFamily = MagicFont, fontWeight = FontWeight.ExtraBold),
    titleLarge = BaseType.titleLarge.copy(fontFamily = MagicFont, fontWeight = FontWeight.ExtraBold),
    titleMedium = BaseType.titleMedium.copy(fontFamily = MagicFont, fontWeight = FontWeight.Bold),
    titleSmall = BaseType.titleSmall.copy(fontFamily = MagicFont, fontWeight = FontWeight.Bold),
    bodyLarge = BaseType.bodyLarge.copy(fontFamily = MagicFont),
    bodyMedium = BaseType.bodyMedium.copy(fontFamily = MagicFont),
    bodySmall = BaseType.bodySmall.copy(fontFamily = MagicFont),
    labelLarge = BaseType.labelLarge.copy(fontFamily = MagicFont, fontWeight = FontWeight.ExtraBold),
    labelMedium = BaseType.labelMedium.copy(fontFamily = MagicFont, fontWeight = FontWeight.Bold),
    labelSmall = BaseType.labelSmall.copy(fontFamily = MagicFont, fontWeight = FontWeight.Bold),
)

@Composable
fun LectoAventuraTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = lightColorScheme(
        primary = Color(0xFF6428F5), onPrimary = Color.White,
        primaryContainer = Color(0xFFE8DDFF), onPrimaryContainer = Color(0xFF260858),
        secondary = Color(0xFFFF3C98), secondaryContainer = Color(0xFFFFE0EF),
        tertiary = Color(0xFF13A75C), background = Color(0xFFF0EEFF), onBackground = Color(0xFF210951),
        surface = Color(0xFFFAF8FF), onSurface = Color(0xFF210951),
        surfaceVariant = Color(0xFFECE5FF), onSurfaceVariant = Color(0xFF7864AA), outline = Color(0xFFC5ADF6),
    ), typography = MagicTypography, content = content)
}
