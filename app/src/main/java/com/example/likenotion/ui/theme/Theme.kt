package com.example.likenotion.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = Color1,
    onPrimary = White,
    primaryContainer = Color2,

    onPrimaryContainer = White,

    secondary = Color1,
    onSecondary = Color2,
    secondaryContainer = Blue200,

    onSecondaryContainer = Gray200, //texto seleccionado

    tertiary = Color3,
    onTertiary = Black,
    tertiaryContainer = Color2,

    background = White,
    onBackground = Black,
    inverseOnSurface = SkyBlue,

    error = Red,

    scrim = White,

    surface = White,
    onSurface = Black
)

private val DarkColorScheme = darkColorScheme(
    primary = Color1,
    onPrimary = Black,
    primaryContainer = Color2,

    onPrimaryContainer = White,

    secondary = Color2,
    onSecondary = White,
    secondaryContainer = Color1,

    onSecondaryContainer = SkyBlue,

    tertiary = Color2,
    onTertiary = White,
    tertiaryContainer = White,

    background = Black,
    onBackground = White,
    inverseOnSurface = White,

    error = Red,

    scrim = Color2,

    surface = Color2,
    onSurface = White
)

@Composable
fun LikeNotionTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}