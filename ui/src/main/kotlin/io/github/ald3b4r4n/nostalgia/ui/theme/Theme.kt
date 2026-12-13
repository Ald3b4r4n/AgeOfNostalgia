package io.github.ald3b4r4n.nostalgia.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Paleta da marca: ouro, carmim e azul-noite, como um estandarte medieval. */
object Brand {
    val Gold = Color(0xFFE0B054)
    val GoldLight = Color(0xFFF6D98E)
    val GoldDark = Color(0xFFA9792A)
    val Crimson = Color(0xFFB0303A)
    val CrimsonDark = Color(0xFF6E1A22)
    val Night = Color(0xFF0B1020)
    val NightBlue = Color(0xFF16223F)
    val Royal = Color(0xFF26407A)
    val Parchment = Color(0xFFF3E6C8)
    val Green = Color(0xFF4CAF7A)
    val Red = Color(0xFFE5484D)

    val hero = Brush.linearGradient(listOf(Color(0xFF1B2A55), Color(0xFF3A1D3A), CrimsonDark))
    val gold = Brush.horizontalGradient(listOf(GoldDark, Gold, GoldLight))
}

@Immutable
data class NostalgiaColors(val isDark: Boolean, val card: Color, val cardBorder: Color, val muted: Color, val track: Color)

val LocalNostalgiaColors = staticCompositionLocalOf {
    NostalgiaColors(true, Color.Black, Color.Black, Color.Gray, Color.DarkGray)
}

private val DarkScheme = darkColorScheme(
    primary = Brand.Gold,
    onPrimary = Color(0xFF2A1C00),
    primaryContainer = Color(0xFF3B2B0C),
    onPrimaryContainer = Brand.GoldLight,
    secondary = Color(0xFFE3707A),
    onSecondary = Color(0xFF3A0008),
    secondaryContainer = Color(0xFF4A1820),
    onSecondaryContainer = Color(0xFFFFD9DC),
    tertiary = Color(0xFF8FB0FF),
    background = Brand.Night,
    onBackground = Color(0xFFEDE6D6),
    surface = Color(0xFF0F152A),
    onSurface = Color(0xFFEDE6D6),
    surfaceVariant = Color(0xFF1B2440),
    onSurfaceVariant = Color(0xFFB9B2A2),
    surfaceContainer = Color(0xFF131B33),
    surfaceContainerHigh = Color(0xFF19223D),
    surfaceContainerHighest = Color(0xFF212B49),
    outline = Color(0xFF4A4636),
    outlineVariant = Color(0xFF2B2E3E),
    error = Brand.Red,
    onError = Color(0xFF2B0000),
)

private val LightScheme = lightColorScheme(
    primary = Color(0xFF8A5A12),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE6B5),
    onPrimaryContainer = Color(0xFF2C1A00),
    secondary = Brand.Crimson,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDADC),
    onSecondaryContainer = Color(0xFF40000A),
    tertiary = Brand.Royal,
    background = Color(0xFFF7F0E1),
    onBackground = Color(0xFF231C10),
    surface = Color(0xFFFFFBF2),
    onSurface = Color(0xFF231C10),
    surfaceVariant = Color(0xFFEFE4CC),
    onSurfaceVariant = Color(0xFF5B5140),
    surfaceContainer = Color(0xFFF4EBD8),
    surfaceContainerHigh = Color(0xFFEFE5CF),
    surfaceContainerHighest = Color(0xFFE9DEC5),
    outline = Color(0xFFCDBE9C),
    outlineVariant = Color(0xFFE4D8BC),
    error = Color(0xFFC62828),
    onError = Color.White,
)

private val base = Typography()
private val Serif = FontFamily.Serif
private val NostalgiaTypography = Typography(
    displaySmall = base.displaySmall.copy(fontFamily = Serif, fontWeight = FontWeight.Bold),
    headlineLarge = base.headlineLarge.copy(fontFamily = Serif, fontWeight = FontWeight.Bold),
    headlineMedium = base.headlineMedium.copy(fontFamily = Serif, fontWeight = FontWeight.Bold),
    headlineSmall = base.headlineSmall.copy(fontFamily = Serif, fontWeight = FontWeight.Bold),
    titleLarge = base.titleLarge.copy(fontFamily = Serif, fontWeight = FontWeight.Bold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    titleSmall = base.titleSmall.copy(fontWeight = FontWeight.SemiBold),
    labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.3.sp),
    labelMedium = base.labelMedium.copy(fontWeight = FontWeight.Medium),
)

@Composable
fun NostalgiaTheme(dark: Boolean, content: @Composable () -> Unit) {
    val extra = if (dark) {
        NostalgiaColors(true, Color(0xFF121A31), Color(0xFF2A3150), Color(0xFF9A937F), Color(0xFF242C47))
    } else {
        NostalgiaColors(false, Color.White, Color(0xFFE6DABD), Color(0xFF7A6F58), Color(0xFFEDE3CC))
    }
    CompositionLocalProvider(LocalNostalgiaColors provides extra) {
        MaterialTheme(colorScheme = if (dark) DarkScheme else LightScheme, typography = NostalgiaTypography, content = content)
    }
}
