package com.example.bitepos.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = BurgerOrangeLight,
    secondary = BurgerOrange,
    tertiary = KitchenGreen,
    background = CharcoalDark,
    surface = CharcoalSurface,
    onPrimary = TextInverse,
    onSecondary = TextInverse,
    onBackground = TextInverse,
    onSurface = TextInverse
)

private val LightColorScheme = lightColorScheme(
    primary = BurgerOrange,
    secondary = BurgerOrangeDark,
    tertiary = KitchenGreen,
    background = GrayBackground,
    surface = TextInverse,
    onPrimary = TextInverse,
    onSecondary = TextInverse,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

@Composable
fun BitePOSTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            window?.let {
                it.statusBarColor = colorScheme.primary.toArgb()
                WindowCompat.getInsetsController(it, view).isAppearanceLightStatusBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
