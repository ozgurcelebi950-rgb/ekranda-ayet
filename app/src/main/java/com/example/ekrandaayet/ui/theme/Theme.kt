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
    primary = LanternGold,
    secondary = MosqueTeal,
    tertiary = MosqueMist,
    background = Color(0xFF111714),
    surface = Color(0xFF18211D),
    surfaceVariant = Color(0xFF26352F),
    onPrimary = Color(0xFF23180B),
    onSecondary = Color.White,
    onTertiary = Color(0xFF15211D),
    onBackground = Color(0xFFF7F0E4),
    onSurface = Color(0xFFF7F0E4),
    onSurfaceVariant = Color(0xFFD8CDBE)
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
    onBackground = InkBrown,
    onSurface = InkBrown,
    onSurfaceVariant = SoftTaupe,
    onPrimaryContainer = MosqueDeepTeal,
    onSecondaryContainer = InkBrown,
    onTertiaryContainer = InkBrown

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
