package com.example.ekrandaayet.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.ekrandaayet.R

@Composable
fun AppBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val isLightTheme = colorScheme.background.luminance() > 0.5f
    val imageAlpha = if (isLightTheme) 0.16f else 0.85f
    val overlayColors = if (isLightTheme) {
        listOf(
            colorScheme.background.copy(alpha = 0.92f),
            colorScheme.surface.copy(alpha = 0.88f),
            colorScheme.background.copy(alpha = 0.94f)
        )
    } else {
        listOf(
            colorScheme.background.copy(alpha = 0.35f),
            Color(0xFFEAF3EB).copy(alpha = 0.25f),
            colorScheme.background.copy(alpha = 0.40f)
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.app_page_background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
            alpha = imageAlpha
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = overlayColors
                    )
                )
        )
        content()
    }
}
