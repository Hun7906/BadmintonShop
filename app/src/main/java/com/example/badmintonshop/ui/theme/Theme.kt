package com.example.badmintonshop.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val CustomerLightColorScheme = lightColorScheme(
    primary = MidnightNavy,
    onPrimary = Color.White,
    primaryContainer = MidnightNavyLight,
    onPrimaryContainer = Color.White,
    secondary = ElectricTeal,
    onSecondary = Color.White,
    secondaryContainer = TealContainer,
    onSecondaryContainer = MidnightNavy,
    tertiary = WarmAmber,
    error = CrimsonRed,
    background = IceWhite,
    onBackground = TextPrimary,
    surface = CardSurface,
    onSurface = TextPrimary,
    surfaceVariant = CardVariant,
    onSurfaceVariant = TextSecondary
)

private val AdminDarkColorScheme = darkColorScheme(
    primary = AdminPrimary,
    onPrimary = Color.White,
    secondary = AdminSecondary,
    onSecondary = Color.White,
    tertiary = AdminWarning,
    error = AdminError,
    background = AdminDarkBg,
    onBackground = AdminTextPrimary,
    surface = AdminCardBg,
    onSurface = AdminTextPrimary,
    surfaceVariant = Color(0xFF334155),
    onSurfaceVariant = AdminTextSecondary
)

@Composable
fun BadmintonShopTheme(
    isAdminMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (isAdminMode) AdminDarkColorScheme else CustomerLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isAdminMode
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
