package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// --- Pure AMOLED Black Palette (Dark) ---
val AmoledBackground = Color(0xFF000000)
val AmoledSurface = Color(0xFF0A0A0A)
val AmoledSurfaceVariant = Color(0xFF141414)
val AmoledSurfaceHigh = Color(0xFF1F1F1F)
val AmoledBorder = Color(0xFF262626)

val PureWhite = Color(0xFFFFFFFF)
val ZincLight = Color(0xFFD4D4D8)
val ZincMutedDark = Color(0xFF8E8E93)
val EmeraldPositiveDark = Color(0xFF4ADE80)
val RoseDangerDark = Color(0xFFF87171)
val RoseContainerDark = Color(0xFF2A1215)

// --- Simple Pure White Palette (Light) ---
val WhiteBackground = Color(0xFFFFFFFF)
val WhiteSurface = Color(0xFFFFFFFF)
val WhiteSurfaceVariant = Color(0xFFF4F4F5)
val WhiteSurfaceHigh = Color(0xFFE4E4E7)
val WhiteBorder = Color(0xFFE4E4E7)

val PureBlack = Color(0xFF000000)
val ZincDark = Color(0xFF3F3F46)
val ZincMutedLight = Color(0xFF71717A)
val EmeraldPositiveLight = Color(0xFF16A34A)
val RoseDangerLight = Color(0xFFDC2626)
val RoseContainerLight = Color(0xFFFEE2E2)

@Immutable
data class CalcColors(
    val displayBackground: Color,
    val displayBorder: Color,
    val displayGlowPrimary: Color,
    val displayGlowSecondary: Color,
    val numKeyContainer: Color,
    val numKeyContent: Color,
    val numKeyBorder: Color,
    val opKeyContainer: Color,
    val opKeyContent: Color,
    val sciKeyContainer: Color,
    val sciKeyContent: Color,
    val sciKeyActiveContainer: Color,
    val sciKeyActiveContent: Color,
    val clearKeyContainer: Color,
    val clearKeyContent: Color,
    val equalsKeyContainer: Color,
    val equalsKeyContent: Color,
    val memChipContainer: Color,
    val memChipContent: Color,
    val positiveAccent: Color,
    val subtleDivider: Color
)

val DarkCalcColors = CalcColors(
    displayBackground = Color(0xFF000000),
    displayBorder = Color(0xFF242424),
    displayGlowPrimary = Color.Transparent,
    displayGlowSecondary = Color.Transparent,
    numKeyContainer = Color(0xFF0E0E0E),
    numKeyContent = PureWhite,
    numKeyBorder = Color(0xFF222222),
    opKeyContainer = Color(0xFF1A1A1A),
    opKeyContent = PureWhite,
    sciKeyContainer = Color(0xFF0B0B0B),
    sciKeyContent = ZincLight,
    sciKeyActiveContainer = PureWhite,
    sciKeyActiveContent = PureBlack,
    clearKeyContainer = Color(0xFF1A1214),
    clearKeyContent = RoseDangerDark,
    equalsKeyContainer = PureWhite,
    equalsKeyContent = PureBlack,
    memChipContainer = Color(0xFF0C0C0C),
    memChipContent = ZincMutedDark,
    positiveAccent = EmeraldPositiveDark,
    subtleDivider = Color(0xFF1E1E1E)
)

val LightCalcColors = CalcColors(
    displayBackground = PureWhite,
    displayBorder = Color(0xFFE4E4E7),
    displayGlowPrimary = Color.Transparent,
    displayGlowSecondary = Color.Transparent,
    numKeyContainer = PureWhite,
    numKeyContent = PureBlack,
    numKeyBorder = Color(0xFFE4E4E7),
    opKeyContainer = Color(0xFFF4F4F5),
    opKeyContent = PureBlack,
    sciKeyContainer = Color(0xFFFAFAFA),
    sciKeyContent = Color(0xFF27272A),
    sciKeyActiveContainer = PureBlack,
    sciKeyActiveContent = PureWhite,
    clearKeyContainer = Color(0xFFFEF2F2),
    clearKeyContent = RoseDangerLight,
    equalsKeyContainer = PureBlack,
    equalsKeyContent = PureWhite,
    memChipContainer = Color(0xFFFAFAFA),
    memChipContent = ZincMutedLight,
    positiveAccent = EmeraldPositiveLight,
    subtleDivider = Color(0xFFE4E4E7)
)

val LocalCalcColors = staticCompositionLocalOf { DarkCalcColors }
