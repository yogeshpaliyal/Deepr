package com.yogeshpaliyal.deepr.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Composable
fun DeeprTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeMode: String = "system",
    colorTheme: String = "dynamic",
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val useDarkTheme =
        when (themeMode) {
            "light" -> false
            "dark" -> true
            else -> darkTheme // "system" or any other value defaults to system
        }

    val colorScheme =
        when {
            colorTheme == "dynamic" && dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (useDarkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            colorTheme == "red" -> if (useDarkTheme) RedDarkColorScheme else RedLightColorScheme
            colorTheme == "orange" -> if (useDarkTheme) OrangeDarkColorScheme else OrangeLightColorScheme
            colorTheme == "blue" -> if (useDarkTheme) BlueDarkColorScheme else BlueLightColorScheme
            colorTheme == "green" -> if (useDarkTheme) GreenDarkColorScheme else GreenLightColorScheme
            colorTheme == "teal" -> if (useDarkTheme) TealDarkColorScheme else TealLightColorScheme
            colorTheme == "pink" -> if (useDarkTheme) PinkDarkColorScheme else PinkLightColorScheme
            colorTheme == "purple" -> if (useDarkTheme) DarkColorScheme else LightColorScheme
            useDarkTheme -> DarkColorScheme
            else -> LightColorScheme
        }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !useDarkTheme
        }
    }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        shapes = DeeprShapes,
        typography = Typography,
        content = content,
    )
}
