package com.example.ekrandaayet.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFD48A),
    secondary = Color(0xFF73C8BC),
    tertiary = Color(0xFFEAF5E7),
    background = Color(0xFF0D1411),
    surface = Color(0xFF17221D),
    surfaceVariant = Color(0xFF2A3A32),
    onPrimary = Color(0xFF2A1A06),
    onSecondary = Color(0xFF08201C),
    onTertiary = Color(0xFF122019),
    onBackground = Color(0xFFFFF9F1),
    onSurface = Color(0xFFFFF9F1),
    onSurfaceVariant = Color(0xFFF1E9DE)
)

private val LightColorScheme = lightColorScheme(
    primary = MosqueDeepTeal,
    secondary = MosqueTeal,
    tertiary = LanternGold,
    background = MosqueCream,
    surface = Color(0xFFFFF8EA),
    surfaceVariant = Color(0xFFE9E0CE),
    primaryContainer = Color(0xFFDDEDE5),
    secondaryContainer = Color(0xFFE7DCC5),
    tertiaryContainer = Color(0xFFF3E3BE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color(0xFF2A1C08),
    onBackground = Color(0xFF2A2119),
    onSurface = Color(0xFF2A2119),
    onSurfaceVariant = Color(0xFF3E3023),
    onPrimaryContainer = Color(0xFF123F3D),
    onSecondaryContainer = Color(0xFF2A2119),
    onTertiaryContainer = Color(0xFF2A2119)

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

@Composable
fun EkrandaAyetTheme(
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
