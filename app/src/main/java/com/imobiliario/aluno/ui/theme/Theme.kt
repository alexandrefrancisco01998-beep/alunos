package com.imobiliario.aluno.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = CapulanaGreen,
    onPrimary = Color.White,
    primaryContainer = CapulanaGreenContainer,
    onPrimaryContainer = CapulanaGreen,
    secondary = CapulanaAmber,
    onSecondary = Color.White,
    secondaryContainer = CapulanaAmberContainer,
    onSecondaryContainer = CapulanaAmber,
    error = CapulanaRed,
    onError = SurfaceLight,
    errorContainer = CapulanaRedContainer,
    onErrorContainer = CapulanaRed,
    background = SurfaceLight,
    onBackground = Neutral10,
    surface = SurfaceLight,
    onSurface = Neutral10,
    surfaceVariant = Neutral95,
    onSurfaceVariant = Neutral20,
    outline = Neutral90,
)

// Cores pedidas: estilo da referência enviada (fundo azul-escuro)
private val DarkColors = darkColorScheme(
    primary = Color(0xFF49C0F8),
    onPrimary = Color(0xFF131F24),
    primaryContainer = Color(0xFF202F36),
    onPrimaryContainer = Color(0xFF49C0F8),
    secondary = Color(0xFF58CC02),
    onSecondary = Color(0xFF131F24),
    secondaryContainer = Color(0xFF202F36),
    onSecondaryContainer = Color(0xFFF1F7FB),
    error = Color(0xFFFF4B4B),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFF3A2326),
    onErrorContainer = Color(0xFFFF4B4B),
    background = Color(0xFF131F24),
    onBackground = Color(0xFFF1F7FB),
    surface = Color(0xFF131F24),
    onSurface = Color(0xFFF1F7FB),
    surfaceVariant = Color(0xFF202F36),
    onSurfaceVariant = Color(0xFFAFBFC7),
    surfaceContainerLowest = Color(0xFF131F24),
    surfaceContainerLow = Color(0xFF131F24),
    surfaceContainer = Color(0xFF131F24),
    surfaceContainerHigh = Color(0xFF202F36),
    surfaceContainerHighest = Color(0xFF202F36),
    outline = Color(0xFF37464F),
    outlineVariant = Color(0xFF37464F),
)

@Composable
fun MeuFilhoTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> DarkColors
        else -> LightColors
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MeuFilhoTypography,
        shapes = MeuFilhoShapes,
        content = content
    )
}
