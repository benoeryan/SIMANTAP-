package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.theme.AppThemeConfig
import com.example.data.theme.ThemeColorUtils

val LocalAppThemeConfig = staticCompositionLocalOf { AppThemeConfig.default() }

val SimantapShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun SimantapTheme(
    themeConfig: AppThemeConfig = AppThemeConfig.default(),
    content: @Composable () -> Unit
) {
    val colorScheme = remember(themeConfig.primaryColor, themeConfig.secondaryColor, themeConfig.surfaceColor) {
        val primary = ThemeColorUtils.parseColor(themeConfig.primaryColor, Crimson600)
        val secondary = ThemeColorUtils.parseColor(themeConfig.secondaryColor, Navy900)
        val surfaceBg = ThemeColorUtils.parseColor(themeConfig.surfaceColor, Slate50)
        val onPrimary = ThemeColorUtils.bestOnColor(primary)
        val onSecondary = ThemeColorUtils.bestOnColor(secondary)
        val primaryContainer = primary.copy(alpha = 0.12f)
        val secondaryContainer = secondary.copy(alpha = 0.08f)

        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = primary,
            secondary = secondary,
            onSecondary = onSecondary,
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = secondary,
            tertiary = Amber600,
            onTertiary = Color.White,
            tertiaryContainer = Amber100,
            onTertiaryContainer = Navy900,
            background = surfaceBg,
            onBackground = secondary,
            surface = Color.White,
            onSurface = secondary,
            surfaceVariant = Slate100,
            onSurfaceVariant = Slate600,
            outline = Slate300,
            outlineVariant = Slate200,
            error = Rose600,
            onError = Color.White,
            errorContainer = Rose100,
            onErrorContainer = Rose600
        )
    }

    CompositionLocalProvider(LocalAppThemeConfig provides themeConfig) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SimantapTypography,
            shapes = SimantapShapes,
            content = content
        )
    }
}
