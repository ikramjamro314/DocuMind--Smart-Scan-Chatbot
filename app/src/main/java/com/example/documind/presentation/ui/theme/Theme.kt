package com.example.documind.presentation.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

val AppGradient = Brush.linearGradient(
    listOf(
        Color(0xFF4A6CF7),
        Color(0xFF6B5FF7)
    )
)

val LocalAppGradients = staticCompositionLocalOf {
    AppGradients(
        primaryGradient = AppGradient
    )
}

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xff4A6CF7),
    secondary = Color(0xffF5F7FF),
//    tertiary = Pink40,
    background = Color(0xFFffffff),
    surface = Color(0xFF5A65F7),
    onPrimary = Color(0xFFffffff),
    onSecondary = Color(0xff1E1E2F),
//    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),

)


private val LightColorScheme = lightColorScheme(
    primary = Color(0xff4A6CF7),
    secondary = Color(0xffF5F7FF),
//    tertiary = Pink40,
    background = Color(0xFFffffff),
    surface = Color(0xFF5A65F7),
    onPrimary = Color(0xFFffffff),
    onSecondary = Color(0xff1E1E2F),
//    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
//    onSurface = Color(0xFF1C1B1F),

)

@Composable
fun DocuMindTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    CompositionLocalProvider(
        LocalAppGradients provides AppGradients(
            primaryGradient = AppGradient
        )
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

data class AppGradients(
    val primaryGradient: Brush
)