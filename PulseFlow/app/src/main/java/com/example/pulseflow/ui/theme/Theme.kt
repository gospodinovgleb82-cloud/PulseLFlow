package com.example.pulseflow.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Назначаем наши цвета в систему Material 3
private val DarkColorScheme = darkColorScheme(
    primary = NeonPurple,
    secondary = ElectroLime,
    background = Graphite,
    surface = SurfaceDark,
    onPrimary = TextWhite,
    onSecondary = Graphite,
    onBackground = TextWhite,
    onSurface = TextWhite
)

@Composable
fun PulseFlowTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current

    // Этот блок красит верхнюю статус-бару телефона в цвет нашего фона (Graphite),
    // чтобы приложение смотрелось монолитно, без уродливых черных или белых полос сверху.
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = DarkColorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography, // Берет шрифты из файла Type.kt
        content = content
    )
}