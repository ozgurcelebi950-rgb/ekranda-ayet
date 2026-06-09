package com.example.ekrandaayet.ui.onboarding

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ekrandaayet.R
import com.example.ekrandaayet.ui.MainViewModel

private data class ReadyWallpaperOption(
    val drawableResId: Int,
    val previewColors: List<Color>
)

private val readyWallpaperOptions = listOf(
    ReadyWallpaperOption(R.drawable.ready_wallpaper_01, listOf(Color(0xFF030711), Color(0xFF0D2230), Color(0xFF173A46))),
    ReadyWallpaperOption(R.drawable.ready_wallpaper_02, listOf(Color(0xFF07030B), Color(0xFF211229), Color(0xFF4C263E))),
    ReadyWallpaperOption(R.drawable.ready_wallpaper_03, listOf(Color(0xFF02080A), Color(0xFF0B2B2E), Color(0xFF185A50))),
    ReadyWallpaperOption(R.drawable.ready_wallpaper_04, listOf(Color(0xFF050906), Color(0xFF14261D), Color(0xFF405A32))),
    ReadyWallpaperOption(R.drawable.ready_wallpaper_05, listOf(Color(0xFF080604), Color(0xFF2A1E15), Color(0xFF5B4630))),
    ReadyWallpaperOption(R.drawable.ready_wallpaper_06, listOf(Color(0xFF030616), Color(0xFF10224C), Color(0xFF244B74))),
    ReadyWallpaperOption(R.drawable.ready_wallpaper_07, listOf(Color(0xFF0A0310), Color(0xFF2A102A), Color(0xFF6F2E43))),
    ReadyWallpaperOption(R.drawable.ready_wallpaper_08, listOf(Color(0xFF020D0F), Color(0xFF0D3A3A), Color(0xFF1A6B62))),
    ReadyWallpaperOption(R.drawable.ready_wallpaper_09, listOf(Color(0xFF05070B), Color(0xFF1B2430), Color(0xFF485462))),
    ReadyWallpaperOption(R.drawable.ready_wallpaper_10, listOf(Color(0xFF040A07), Color(0xFF173024), Color(0xFF4C6330)))
)

private fun requiredGalleryPermission(): String {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }
}

private fun hasGalleryPermission(context: Context): Boolean {
    val hasMainPermission = ContextCompat.checkSelfPermission(
        context,
        requiredGalleryPermission()
    ) == PackageManager.PERMISSION_GRANTED

    val hasPartialPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
        ) == PackageManager.PERMISSION_GRANTED

    return hasMainPermission || hasPartialPermission
}

@Composable
fun OnboardingScreen(
    viewModel: MainViewModel,
    onStartClick: () -> Unit
) {
    val context = LocalContext.current
    val isApplying by viewModel.isApplyingWallpaper.collectAsState()
    val onboardingCompleted by viewModel.onboardingCompleted.collectAsState()
    var galleryPermissionGranted by remember { mutableStateOf(hasGalleryPermission(context)) }
    var galleryPermissionDenied by remember { mutableStateOf(false) }
    var showReadyWallpapers by remember { mutableStateOf(false) }
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.startApplicationWithSelectedBackground(uri)
        }
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        galleryPermissionGranted = granted || hasGalleryPermission(context)
        galleryPermissionDenied = !galleryPermissionGranted
        if (galleryPermissionGranted) {
            galleryLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
    }

    LaunchedEffect(onboardingCompleted) {
        if (onboardingCompleted) {
            onStartClick()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        // A premium background gradient
        val gradientBrush = Brush.verticalGradient(
            colors = listOf(
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                MaterialTheme.colorScheme.background,
                MaterialTheme.colorScheme.surface
            )
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradientBrush)
                .safeDrawingPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Modern icon/badge
                Card(
                    modifier = Modifier.padding(bottom = 18.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Box(
                        modifier = Modifier.padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }

                // Title
                Text(
                    text = "Kilit ekranı arka planını seç",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    lineHeight = 30.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                // Description
                Text(
                    text = "Galerinden fotoğraf seçebilir veya hazır koyu kilit ekranlarından biriyle başlayabilirsin.",
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 16.dp, start = 8.dp, end = 8.dp)
                )

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = if (galleryPermissionDenied) 10.dp else 14.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "Seçtiğin arka plan uygulama içinde saklanır ve ayetler bu görselin üzerine yazılır.",
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (galleryPermissionDenied) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.72f)
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Galeriden fotoğraf seçmek için izin gerekli. İzin vermek istemezsen hazır kilit ekranlarından birini seçebilirsin.",
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedCard(
                        modifier = Modifier
                            .weight(1f)
                            .height(92.dp)
                            .clickable(enabled = !isApplying) {
                                galleryPermissionGranted = hasGalleryPermission(context)
                                if (galleryPermissionGranted) {
                                    galleryLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                } else {
                                    permissionLauncher.launch(requiredGalleryPermission())
                                }
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.outlinedCardColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (galleryPermissionGranted) "Galeriden Seç" else "Galeri İzni Ver",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    OutlinedCard(
                        modifier = Modifier
                            .weight(1f)
                            .height(92.dp)
                            .clickable(enabled = !isApplying) {
                                showReadyWallpapers = !showReadyWallpapers
                            },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.outlinedCardColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Wallpaper,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Hazır Kilit Ekranları",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                if (showReadyWallpapers) {
                    Text(
                        text = "Hazır kilit ekranlarından birini seç",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                    )

                    readyWallpaperOptions.chunked(2).forEach { rowItems ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { option ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(124.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Brush.verticalGradient(option.previewColors))
                                        .border(
                                            width = 1.dp,
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clickable(enabled = !isApplying) {
                                            viewModel.startApplicationWithReadyBackground(option.drawableResId)
                                        }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(92.dp)
                                            .align(Alignment.TopEnd)
                                            .offset(x = 28.dp, y = (-24).dp)
                                            .background(
                                                Color.White.copy(alpha = 0.10f),
                                                RoundedCornerShape(46.dp)
                                            )
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(108.dp)
                                            .align(Alignment.BottomStart)
                                            .offset(x = (-34).dp, y = 30.dp)
                                            .background(
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                                                RoundedCornerShape(54.dp)
                                            )
                                    )
                                    if (isApplying) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color.Black.copy(alpha = 0.32f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            CircularProgressIndicator(
                                                color = Color.White,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            if (rowItems.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}
