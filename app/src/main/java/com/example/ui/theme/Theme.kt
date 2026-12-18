package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CalcForgeDarkColorScheme = darkColorScheme(
    primary = PureWhite,
    onPrimary = PureBlack,
    primaryContainer = Color(0xFF1E1E1E),
    onPrimaryContainer = PureWhite,
    secondary = ZincLight,
    onSecondary = PureBlack,
    secondaryContainer = Color(0xFF1A1A1A),
    onSecondaryContainer = PureWhite,
    tertiary = EmeraldPositiveDark,
    onTertiary = PureBlack,
    background = AmoledBackground,
    onBackground = PureWhite,
    surface = AmoledSurface,
    onSurface = PureWhite,
    surfaceVariant = AmoledSurfaceVariant,
    onSurfaceVariant = ZincMutedDark,
    surfaceContainerLowest = AmoledBackground,
    surfaceContainerLow = AmoledSurface,
    surfaceContainer = AmoledSurfaceVariant,
    surfaceContainerHigh = AmoledSurfaceHigh,
    outline = AmoledBorder,
    outlineVariant = Color(0xFF1A1A1A),
    error = RoseDangerDark,
    onError = PureBlack,
    errorContainer = RoseContainerDark,
    onErrorContainer = RoseDangerDark
)

private val CalcForgeLightColorScheme = lightColorScheme(
    primary = PureBlack,
    onPrimary = PureWhite,
    primaryContainer = Color(0xFFEFEFF1),
    onPrimaryContainer = PureBlack,
    secondary = ZincDark,
    onSecondary = PureWhite,
    secondaryContainer = WhiteSurfaceVariant,
    onSecondaryContainer = PureBlack,
    tertiary = EmeraldPositiveLight,
    onTertiary = PureWhite,
    background = WhiteBackground,
    onBackground = PureBlack,
    surface = WhiteSurface,
    onSurface = PureBlack,
    surfaceVariant = WhiteSurfaceVariant,
    onSurfaceVariant = ZincMutedLight,
    surfaceContainerLowest = WhiteSurface,
    surfaceContainerLow = WhiteBackground,
    surfaceContainer = WhiteSurfaceVariant,
    surfaceContainerHigh = WhiteSurfaceHigh,
    outline = WhiteBorder,
    outlineVariant = Color(0xFFEFEFF1),
    error = RoseDangerLight,
    onError = PureWhite,
    errorContainer = RoseContainerLight,
    onErrorContainer = RoseDangerLight
)

val CalcForgeShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CalcForgeTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) CalcForgeDarkColorScheme else CalcForgeLightColorScheme
    val calcColors = if (darkTheme) DarkCalcColors else LightCalcColors

    CompositionLocalProvider(LocalCalcColors provides calcColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CalcForgeTypography,
            shapes = CalcForgeShapes,
            content = content
        )
    }
}
