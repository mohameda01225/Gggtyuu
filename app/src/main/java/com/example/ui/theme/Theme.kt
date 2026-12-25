package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SonaDarkColorScheme = darkColorScheme(
    primary = VioletPrimaryDark,
    onPrimary = VioletOnPrimaryDark,
    primaryContainer = VioletPrimaryContainerDark,
    onPrimaryContainer = Color(0xFFF0E4FF),
    secondary = VioletSecondaryDark,
    onSecondary = Color(0xFF3F0021),
    secondaryContainer = Color(0xFF5C153B),
    onSecondaryContainer = Color(0xFFFFD8E8),
    tertiary = VioletTertiaryDark,
    onTertiary = Color(0xFF00363A),
    background = VioletDeepNight,
    onBackground = Color(0xFFF5EEFF),
    surface = VioletMidnight,
    onSurface = Color(0xFFF5EEFF),
    surfaceVariant = VioletSurfaceDark,
    onSurfaceVariant = Color(0xFFCBBBE8),
    surfaceContainerLowest = Color(0xFF0A0514),
    surfaceContainerLow = Color(0xFF130B26),
    surfaceContainer = VioletSurfaceDark,
    surfaceContainerHigh = VioletSurfaceHighDark,
    surfaceContainerHighest = Color(0xFF392768),
    outline = VioletOutlineDark,
    outlineVariant = Color(0xFF342457),
    error = Color(0xFFFF6B81),
    onError = Color(0xFF3D000D),
)

private val SonaLightColorScheme = lightColorScheme(
    primary = VioletPrimaryLight,
    onPrimary = VioletOnPrimaryLight,
    primaryContainer = VioletPrimaryContainerLight,
    onPrimaryContainer = Color(0xFF280066),
    secondary = VioletSecondaryLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFD9EC),
    onSecondaryContainer = Color(0xFF4D002A),
    tertiary = VioletTertiaryLight,
    onTertiary = Color.White,
    background = VioletCloudLight,
    onBackground = VioletInkLight,
    surface = VioletSurfaceLight,
    onSurface = VioletInkLight,
    surfaceVariant = VioletSurfaceVariantLight,
    onSurfaceVariant = VioletMutedLight,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF9F6FF),
    surfaceContainer = Color(0xFFF2ECFF),
    surfaceContainerHigh = Color(0xFFEAE0FF),
    surfaceContainerHighest = Color(0xFFE0D2FF),
    outline = VioletOutlineLight,
    outlineVariant = Color(0xFFDED0F7),
    error = Color(0xFFD12945),
    onError = Color.White,
)

@Immutable
data class SonaExtendedColors(
    val isDark: Boolean,
    val bgTop: Color,
    val bgMiddle: Color,
    val bgBottom: Color,
    val glassCard: Color,
    val glassBorder: Color,
    val navBarBg: Color,
    val accentGlow: Color,
    val gold: Color = RoyalGold,
    val amber: Color = RoyalAmber,
    val flame: Color = FlameOrange,
    val diamond: Color = DiamondCyan,
    val online: Color = EmeraldOnline,
    val pkRed: Color = PkRed,
    val pkBlue: Color = PkBlue,
    val cpPink: Color = CpPink,
) {
    val backgroundBrush: Brush
        get() = Brush.verticalGradient(listOf(bgTop, bgMiddle, bgBottom))

    val heroGradient: Brush
        get() = if (isDark) {
            Brush.linearGradient(listOf(Color(0xFF7B2FF7), Color(0xFFC43EDB), Color(0xFFFF5E8E)))
        } else {
            Brush.linearGradient(listOf(Color(0xFF6B2ED9), Color(0xFFA738D6), Color(0xFFE04892)))
        }

    val goldGradient: Brush
        get() = Brush.linearGradient(listOf(Color(0xFFFFDF73), RoyalGold, RoyalAmber))
}

private val DarkExtended = SonaExtendedColors(
    isDark = true,
    bgTop = Color(0xFF1A0D38),
    bgMiddle = Color(0xFF120926),
    bgBottom = Color(0xFF0A0516),
    glassCard = Color(0xCC241645),
    glassBorder = Color(0x55A77BFF),
    navBarBg = Color(0xEB180E30),
    accentGlow = Color(0x44A855F7),
)

private val LightExtended = SonaExtendedColors(
    isDark = false,
    bgTop = Color(0xFFEDE2FF),
    bgMiddle = Color(0xFFF6F1FF),
    bgBottom = Color(0xFFFDFBFF),
    glassCard = Color(0xEBFFFFFF),
    glassBorder = Color(0x559B6EFF),
    navBarBg = Color(0xF5FFFFFF),
    accentGlow = Color(0x287C3AED),
)

val LocalSonaColors = staticCompositionLocalOf { DarkExtended }

val SonaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun SonaMatchTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) SonaDarkColorScheme else SonaLightColorScheme
    val extended = if (darkTheme) DarkExtended else LightExtended

    CompositionLocalProvider(LocalSonaColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SonaTypography,
            shapes = SonaShapes,
            content = content,
        )
    }
}
