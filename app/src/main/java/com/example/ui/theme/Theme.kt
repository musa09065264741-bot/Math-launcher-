package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.AccentPreset
import com.example.data.ThemeMode

private val MathsShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun MathsLauncherTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    dynamicColor: Boolean = false,
    accentPreset: AccentPreset = AccentPreset.SAPPHIRE,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val primaryAccent = Color(accentPreset.primaryHex)
    val secondaryAccent = Color(accentPreset.secondaryHex)

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (useDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        useDark -> darkColorScheme(
            primary = primaryAccent,
            onPrimary = ObsidianBg,
            primaryContainer = primaryAccent.copy(alpha = 0.22f),
            onPrimaryContainer = secondaryAccent,
            secondary = secondaryAccent,
            onSecondary = ObsidianBg,
            secondaryContainer = ObsidianSurfaceHighest,
            onSecondaryContainer = ObsidianOnSurface,
            tertiary = StatusPositive,
            background = ObsidianBg,
            onBackground = ObsidianOnSurface,
            surface = ObsidianSurface,
            onSurface = ObsidianOnSurface,
            surfaceVariant = ObsidianSurfaceElevated,
            onSurfaceVariant = ObsidianOnSurfaceVariant,
            surfaceContainerLowest = ObsidianBg,
            surfaceContainerLow = ObsidianSurface,
            surfaceContainer = ObsidianSurfaceElevated,
            surfaceContainerHigh = ObsidianSurfaceHighest,
            outline = ObsidianOutline,
            outlineVariant = ObsidianOutline.copy(alpha = 0.6f),
            error = StatusCritical,
            onError = ObsidianBg
        )
        else -> lightColorScheme(
            primary = primaryAccent.copy(red = (primaryAccent.red * 0.72f), green = (primaryAccent.green * 0.72f), blue = (primaryAccent.blue * 0.78f)),
            onPrimary = Color.White,
            primaryContainer = primaryAccent.copy(alpha = 0.16f),
            onPrimaryContainer = AlabasterOnSurface,
            secondary = AlabasterOnSurfaceVariant,
            onSecondary = Color.White,
            secondaryContainer = AlabasterSurfaceElevated,
            onSecondaryContainer = AlabasterOnSurface,
            tertiary = StatusPositive,
            background = AlabasterBg,
            onBackground = AlabasterOnSurface,
            surface = AlabasterSurface,
            onSurface = AlabasterOnSurface,
            surfaceVariant = AlabasterSurfaceElevated,
            onSurfaceVariant = AlabasterOnSurfaceVariant,
            surfaceContainerLowest = AlabasterSurface,
            surfaceContainerLow = AlabasterBg,
            surfaceContainer = AlabasterSurfaceElevated,
            surfaceContainerHigh = AlabasterSurfaceHighest,
            outline = AlabasterOutline,
            outlineVariant = AlabasterOutline.copy(alpha = 0.65f),
            error = StatusCritical,
            onError = Color.White
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MathsTypography,
        shapes = MathsShapes,
        content = content
    )
}
