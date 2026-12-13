package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.model.AppThemePalette

private fun buildColorSchemeForPalette(palette: AppThemePalette): ColorScheme {
    val primary = Color(palette.primaryHex)
    val glow = Color(palette.glowHex)
    val dark = Color(palette.darkHex)
    val deep = Color(palette.deepHex)
    val onPrimary = if (palette.useDarkOnPrimary) SensiObsidian else SensiWhite

    return darkColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = deep,
        onPrimaryContainer = SensiOffWhite,
        secondary = glow,
        onSecondary = SensiObsidian,
        secondaryContainer = SensiSurfaceElevated,
        onSecondaryContainer = SensiOffWhite,
        tertiary = SensiWhite,
        onTertiary = SensiObsidian,
        background = SensiObsidian,
        onBackground = SensiWhite,
        surface = SensiCarbon,
        onSurface = SensiWhite,
        surfaceVariant = SensiSurfaceCard,
        onSurfaceVariant = SensiMutedGray,
        surfaceContainerLowest = SensiObsidian,
        surfaceContainerLow = SensiCarbon,
        surfaceContainer = SensiSurfaceCard,
        surfaceContainerHigh = SensiSurfaceElevated,
        outline = SensiBorderSubtle,
        outlineVariant = dark,
        error = SensiCrimsonGlow,
        onError = SensiObsidian
    )
}

private val SensiShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun SensiGeneratorTheme(
    themePalette: AppThemePalette = AppThemePalette.CARMESIM_GAMER,
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = buildColorSchemeForPalette(themePalette),
        typography = SensiTypography,
        shapes = SensiShapes,
        content = content
    )
}
