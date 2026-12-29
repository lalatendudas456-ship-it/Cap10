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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class Cap10ExtendedColors(
    val online: Color,
    val onlineContainer: Color,
    val onOnlineContainer: Color,
    val gold: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    val sos: Color,
    val sosContainer: Color,
    val onSosContainer: Color,
    val medical: Color,
    val medicalContainer: Color,
    val outstation: Color,
    val outstationContainer: Color,
    val rental: Color,
    val rentalContainer: Color,
    val multiDay: Color,
    val multiDayContainer: Color,
    val cardBorder: Color,
    val cockpitSurface: Color,
    val onCockpitSurface: Color,
    val mutedText: Color,
)

private val LightExtendedColors = Cap10ExtendedColors(
    online = Emerald600,
    onlineContainer = Emerald100,
    onOnlineContainer = Emerald700,
    gold = Amber600,
    goldContainer = Amber100,
    onGoldContainer = Obsidian900,
    sos = Crimson600,
    sosContainer = Crimson100,
    onSosContainer = Crimson700,
    medical = MedicalBlue600,
    medicalContainer = MedicalBlue100,
    outstation = OutstationIndigo600,
    outstationContainer = OutstationIndigo100,
    rental = RentalViolet600,
    rentalContainer = RentalViolet100,
    multiDay = MultiDayTeal600,
    multiDayContainer = MultiDayTeal100,
    cardBorder = Slate200,
    cockpitSurface = Obsidian900,
    onCockpitSurface = PureWhite,
    mutedText = Slate500,
)

private val DarkExtendedColors = Cap10ExtendedColors(
    online = Emerald500,
    onlineContainer = Color(0xFF064E3B),
    onOnlineContainer = Emerald100,
    gold = Amber400,
    goldContainer = Color(0xFF451A03),
    onGoldContainer = Amber100,
    sos = Crimson500,
    sosContainer = Color(0xFF450A0A),
    onSosContainer = Crimson100,
    medical = Color(0xFF38BDF8),
    medicalContainer = Color(0xFF082F49),
    outstation = Color(0xFF818CF8),
    outstationContainer = Color(0xFF1E1B4B),
    rental = Color(0xFFA78BFA),
    rentalContainer = Color(0xFF2E1065),
    multiDay = Color(0xFF2DD4BF),
    multiDayContainer = Color(0xFF042F2E),
    cardBorder = Obsidian700,
    cockpitSurface = SoftInk,
    onCockpitSurface = PureWhite,
    mutedText = Slate400,
)

val LocalCap10Colors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = Obsidian900,
    onPrimary = PureWhite,
    primaryContainer = Slate200,
    onPrimaryContainer = Obsidian900,
    secondary = Amber500,
    onSecondary = Obsidian900,
    secondaryContainer = Amber100,
    onSecondaryContainer = Obsidian900,
    tertiary = Emerald600,
    onTertiary = PureWhite,
    tertiaryContainer = Emerald100,
    onTertiaryContainer = Emerald700,
    error = Crimson600,
    onError = PureWhite,
    errorContainer = Crimson100,
    onErrorContainer = Crimson700,
    background = Slate50,
    onBackground = Obsidian900,
    surface = PureWhite,
    onSurface = Obsidian900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate600,
    outline = Slate300,
    outlineVariant = Slate200,
)

private val DarkColorScheme = darkColorScheme(
    primary = Amber400,
    onPrimary = Obsidian900,
    primaryContainer = Color(0xFF451A03),
    onPrimaryContainer = Amber100,
    secondary = Emerald500,
    onSecondary = Obsidian900,
    secondaryContainer = Color(0xFF064E3B),
    onSecondaryContainer = Emerald100,
    tertiary = Color(0xFF38BDF8),
    onTertiary = Obsidian900,
    tertiaryContainer = Color(0xFF082F49),
    onTertiaryContainer = MedicalBlue100,
    error = Crimson500,
    onError = PureWhite,
    errorContainer = Color(0xFF450A0A),
    onErrorContainer = Crimson100,
    background = SoftInk,
    onBackground = Slate50,
    surface = Obsidian900,
    onSurface = Slate50,
    surfaceVariant = Obsidian800,
    onSurfaceVariant = Slate300,
    outline = Obsidian700,
    outlineVariant = Obsidian800,
)

val Cap10Shapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object Cap10Theme {
    val colors: Cap10ExtendedColors
        @Composable get() = LocalCap10Colors.current
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalCap10Colors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = Cap10Shapes,
            content = content
        )
    }
}
