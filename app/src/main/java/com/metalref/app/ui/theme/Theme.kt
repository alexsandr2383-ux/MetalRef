package com.metalref.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ColorOnRed = Color(0xFFFFF8E0)

@Composable
fun MetalRefTheme(content: @Composable () -> Unit) {
    val p = ThemeManager.palette
    val scheme = if (p.isDark) {
        darkColorScheme(
            primary = p.gold,
            onPrimary = p.bgDeep,
            primaryContainer = p.sectionRod,
            onPrimaryContainer = p.goldBright,
            secondary = p.steelBlue,
            onSecondary = p.bgDeep,
            secondaryContainer = p.sectionDrill,
            onSecondaryContainer = p.steelLight,
            tertiary = p.accentRed,
            onTertiary = ColorOnRed,
            tertiaryContainer = p.sectionProf,
            onTertiaryContainer = p.goldBright,
            background = p.bgDeep,
            onBackground = p.textPrimary,
            surface = p.bgCard,
            onSurface = p.textPrimary,
            surfaceVariant = p.bgCardAlt,
            onSurfaceVariant = p.textSecond,
            outline = p.goldDark,
            outlineVariant = p.goldDim,
            error = p.accentRed,
            onError = ColorOnRed,
        )
    } else {
        lightColorScheme(
            primary = p.gold,
            onPrimary = ColorOnRed,
            primaryContainer = p.sectionRod,
            onPrimaryContainer = p.textPrimary,
            secondary = p.steelBlue,
            onSecondary = ColorOnRed,
            secondaryContainer = p.sectionDrill,
            onSecondaryContainer = p.textPrimary,
            tertiary = p.accentRed,
            onTertiary = ColorOnRed,
            tertiaryContainer = p.sectionProf,
            onTertiaryContainer = p.textPrimary,
            background = p.bgDeep,
            onBackground = p.textPrimary,
            surface = p.bgCard,
            onSurface = p.textPrimary,
            surfaceVariant = p.bgCardAlt,
            onSurfaceVariant = p.textSecond,
            outline = p.goldDark,
            outlineVariant = p.goldDim,
            error = p.accentRed,
            onError = ColorOnRed,
        )
    }
    MaterialTheme(
        colorScheme = scheme,
        typography = Typography,
        content = content
    )
}
