package com.example.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.model.LexaTheme

val LocalLexaColors = staticCompositionLocalOf {
    buildThemePalette(LexaTheme.MULTICOLOR, true).extended
}

private val LexaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

object LexaThemeAccess {
    val colors: LexaExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalLexaColors.current
}

@Composable
fun LexaAiTheme(
    theme: LexaTheme,
    isDarkMode: Boolean,
    content: @Composable () -> Unit
) {
    val targetPalette = remember(theme, isDarkMode) {
        buildThemePalette(theme, isDarkMode)
    }

    val spec = tween<Color>(durationMillis = 320)
    val animatedScheme = ColorScheme(
        primary = animateColorAsState(targetPalette.colorScheme.primary, spec, label = "primary").value,
        onPrimary = animateColorAsState(targetPalette.colorScheme.onPrimary, spec, label = "onPrimary").value,
        primaryContainer = animateColorAsState(targetPalette.colorScheme.primaryContainer, spec, label = "primaryContainer").value,
        onPrimaryContainer = animateColorAsState(targetPalette.colorScheme.onPrimaryContainer, spec, label = "onPrimaryContainer").value,
        inversePrimary = animateColorAsState(targetPalette.colorScheme.inversePrimary, spec, label = "inversePrimary").value,
        secondary = animateColorAsState(targetPalette.colorScheme.secondary, spec, label = "secondary").value,
        onSecondary = animateColorAsState(targetPalette.colorScheme.onSecondary, spec, label = "onSecondary").value,
        secondaryContainer = animateColorAsState(targetPalette.colorScheme.secondaryContainer, spec, label = "secondaryContainer").value,
        onSecondaryContainer = animateColorAsState(targetPalette.colorScheme.onSecondaryContainer, spec, label = "onSecondaryContainer").value,
        tertiary = animateColorAsState(targetPalette.colorScheme.tertiary, spec, label = "tertiary").value,
        onTertiary = animateColorAsState(targetPalette.colorScheme.onTertiary, spec, label = "onTertiary").value,
        tertiaryContainer = animateColorAsState(targetPalette.colorScheme.tertiaryContainer, spec, label = "tertiaryContainer").value,
        onTertiaryContainer = animateColorAsState(targetPalette.colorScheme.onTertiaryContainer, spec, label = "onTertiaryContainer").value,
        background = animateColorAsState(targetPalette.colorScheme.background, spec, label = "background").value,
        onBackground = animateColorAsState(targetPalette.colorScheme.onBackground, spec, label = "onBackground").value,
        surface = animateColorAsState(targetPalette.colorScheme.surface, spec, label = "surface").value,
        onSurface = animateColorAsState(targetPalette.colorScheme.onSurface, spec, label = "onSurface").value,
        surfaceVariant = animateColorAsState(targetPalette.colorScheme.surfaceVariant, spec, label = "surfaceVariant").value,
        onSurfaceVariant = animateColorAsState(targetPalette.colorScheme.onSurfaceVariant, spec, label = "onSurfaceVariant").value,
        surfaceTint = animateColorAsState(targetPalette.colorScheme.surfaceTint, spec, label = "surfaceTint").value,
        inverseSurface = animateColorAsState(targetPalette.colorScheme.inverseSurface, spec, label = "inverseSurface").value,
        inverseOnSurface = animateColorAsState(targetPalette.colorScheme.inverseOnSurface, spec, label = "inverseOnSurface").value,
        error = animateColorAsState(targetPalette.colorScheme.error, spec, label = "error").value,
        onError = animateColorAsState(targetPalette.colorScheme.onError, spec, label = "onError").value,
        errorContainer = animateColorAsState(targetPalette.colorScheme.errorContainer, spec, label = "errorContainer").value,
        onErrorContainer = animateColorAsState(targetPalette.colorScheme.onErrorContainer, spec, label = "onErrorContainer").value,
        outline = animateColorAsState(targetPalette.colorScheme.outline, spec, label = "outline").value,
        outlineVariant = animateColorAsState(targetPalette.colorScheme.outlineVariant, spec, label = "outlineVariant").value,
        scrim = animateColorAsState(targetPalette.colorScheme.scrim, spec, label = "scrim").value,
        surfaceBright = animateColorAsState(targetPalette.colorScheme.surfaceBright, spec, label = "surfaceBright").value,
        surfaceDim = animateColorAsState(targetPalette.colorScheme.surfaceDim, spec, label = "surfaceDim").value,
        surfaceContainer = animateColorAsState(targetPalette.colorScheme.surfaceContainer, spec, label = "surfaceContainer").value,
        surfaceContainerHigh = animateColorAsState(targetPalette.colorScheme.surfaceContainerHigh, spec, label = "surfaceContainerHigh").value,
        surfaceContainerHighest = animateColorAsState(targetPalette.colorScheme.surfaceContainerHighest, spec, label = "surfaceContainerHighest").value,
        surfaceContainerLow = animateColorAsState(targetPalette.colorScheme.surfaceContainerLow, spec, label = "surfaceContainerLow").value,
        surfaceContainerLowest = animateColorAsState(targetPalette.colorScheme.surfaceContainerLowest, spec, label = "surfaceContainerLowest").value,
        primaryFixed = animateColorAsState(targetPalette.colorScheme.primaryFixed, spec, label = "primaryFixed").value,
        primaryFixedDim = animateColorAsState(targetPalette.colorScheme.primaryFixedDim, spec, label = "primaryFixedDim").value,
        onPrimaryFixed = animateColorAsState(targetPalette.colorScheme.onPrimaryFixed, spec, label = "onPrimaryFixed").value,
        onPrimaryFixedVariant = animateColorAsState(targetPalette.colorScheme.onPrimaryFixedVariant, spec, label = "onPrimaryFixedVariant").value,
        secondaryFixed = animateColorAsState(targetPalette.colorScheme.secondaryFixed, spec, label = "secondaryFixed").value,
        secondaryFixedDim = animateColorAsState(targetPalette.colorScheme.secondaryFixedDim, spec, label = "secondaryFixedDim").value,
        onSecondaryFixed = animateColorAsState(targetPalette.colorScheme.onSecondaryFixed, spec, label = "onSecondaryFixed").value,
        onSecondaryFixedVariant = animateColorAsState(targetPalette.colorScheme.onSecondaryFixedVariant, spec, label = "onSecondaryFixedVariant").value,
        tertiaryFixed = animateColorAsState(targetPalette.colorScheme.tertiaryFixed, spec, label = "tertiaryFixed").value,
        tertiaryFixedDim = animateColorAsState(targetPalette.colorScheme.tertiaryFixedDim, spec, label = "tertiaryFixedDim").value,
        onTertiaryFixed = animateColorAsState(targetPalette.colorScheme.onTertiaryFixed, spec, label = "onTertiaryFixed").value,
        onTertiaryFixedVariant = animateColorAsState(targetPalette.colorScheme.onTertiaryFixedVariant, spec, label = "onTertiaryFixedVariant").value,
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !targetPalette.extended.isDark
            insetsController.isAppearanceLightNavigationBars = !targetPalette.extended.isDark
        }
    }

    CompositionLocalProvider(LocalLexaColors provides targetPalette.extended) {
        MaterialTheme(
            colorScheme = animatedScheme,
            typography = LexaTypography,
            shapes = LexaShapes,
            content = content
        )
    }
}
