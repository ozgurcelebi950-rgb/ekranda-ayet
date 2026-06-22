package com.example.ekrandaayet.ui.settings

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ekrandaayet.R
import com.example.ekrandaayet.ui.MainViewModel
import com.example.ekrandaayet.ui.components.AppBackground
import com.example.ekrandaayet.wallpaper.TurkishTextFont

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MainViewModel
) {
    val autoUpdateEnabled by viewModel.autoUpdateEnabled.collectAsState()
    val showArabic by viewModel.showArabic.collectAsState()
    val turkishTextFont by viewModel.turkishTextFont.collectAsState()
    val isApplying by viewModel.isApplyingWallpaper.collectAsState()
    var showFontPicker by remember { mutableStateOf(false) }
    var showReadyWallpapers by remember { mutableStateOf(false) }
    val settingsPrimaryTextColor = Color(0xFFFFF9F1)
    val settingsSecondaryTextColor = Color(0xFFF1E9DE)

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.setSelectedUserBackground(uri)
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Ayarlar",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = settingsPrimaryTextColor
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            
            // Section 1: Gallery Wallpaper Selection
            Text(
                text = "Kilit Ekranı Arka Plan Resmi",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // Info text explaining auto-read vs manual selection
            if (Build.VERSION.SDK_INT >= 33) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.3f),
                        contentColor = settingsPrimaryTextColor
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Android 13 ve üzeri cihazlarda mevcut duvar kâğıdınız güvenlik kısıtlamaları nedeniyle otomatik okunamaz. Ayet metninin arkasında görünmesini istediğiniz arka planı aşağıdan seçebilirsiniz.",
                            fontSize = 11.sp,
                            color = settingsSecondaryTextColor,
                            lineHeight = 16.sp
                        )
                    }
                }
            } else {
                Text(
                    text = "Mevcut kilit ekranı arka planınız otomatik olarak okunur ve ayet üzerine yazılır. İsterseniz farklı bir arka plan da seçebilirsiniz.",
                    fontSize = 12.sp,
                    color = settingsSecondaryTextColor,
                    lineHeight = 16.sp
                )
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f),
                    contentColor = settingsPrimaryTextColor
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Arka Plan Fotoğrafı Seç",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Kilit ekranında ayet metninin arkasında görünecek fotoğrafı galeriden seçin.",
                            fontSize = 12.sp,
                            color = settingsSecondaryTextColor
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !isApplying) { showReadyWallpapers = !showReadyWallpapers },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.outlinedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    contentColor = settingsPrimaryTextColor
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Wallpaper,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Hazır Kilit Ekranları",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "Uygulamanın hazır arka plan tasarımlarından birini seçin.",
                            fontSize = 12.sp,
                            color = settingsSecondaryTextColor
                        )
                    }
                    Icon(
                        imageVector = if (showReadyWallpapers) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (showReadyWallpapers) {
                MainViewModel.READY_WALLPAPER_RES_IDS.chunked(2).forEachIndexed { rowIndex, rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEachIndexed { columnIndex, drawableResId ->
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(150.dp)
                                    .clickable(enabled = !isApplying) {
                                        viewModel.setReadyUserBackground(drawableResId)
                                    },
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Box(modifier = Modifier.fillMaxSize()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    readyWallpaperPreviewColors[rowIndex * 2 + columnIndex]
                                                )
                                            )
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color.Black.copy(alpha = 0.16f))
                                    )
                                    Text(
                                        text = "Hazır Tasarım ${rowIndex * 2 + columnIndex + 1}",
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(10.dp),
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))

            // Section 2: General settings
            Text(
                text = "Uygulama Seçenekleri",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // Switch: Auto Update
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    contentColor = settingsPrimaryTextColor
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Saatte Bir Otomatik Güncelleme",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "Kilit ekranını her saat otomatik günceller (Gece 00:00 - Sabah 08:00 arası duraklar).",
                            fontSize = 12.sp,
                            color = settingsSecondaryTextColor
                        )
                    }
                    Switch(
                        checked = autoUpdateEnabled,
                        onCheckedChange = { viewModel.setAutoUpdate(it) }
                    )
                }
            }

            // Switch: Show Arabic
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    contentColor = settingsPrimaryTextColor
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Arapça Metni Göster",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = "Ayetlerin orijinal Arapça metnini kilit ekranında ve kartlarda gösterir.",
                            fontSize = 12.sp,
                            color = settingsSecondaryTextColor
                        )
                    }
                    Switch(
                        checked = showArabic,
                        onCheckedChange = { viewModel.setShowArabic(it) }
                    )
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showFontPicker = true },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    contentColor = settingsPrimaryTextColor
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Türkçe Metin Yazı Tipi",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = TurkishTextFont.fromPreference(turkishTextFont).label,
                            fontSize = 12.sp,
                            color = settingsSecondaryTextColor,
                            fontFamily = composeFontFamily(TurkishTextFont.fromPreference(turkishTextFont)),
                            fontStyle = composeFontStyle(TurkishTextFont.fromPreference(turkishTextFont))
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = "Yazı tipi seç",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Divider(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f))

            // Section 3: Manual Actions
            Text(
                text = "Hızlı İşlemler",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // Button: Change Daily Verse Now
            Button(
                onClick = { viewModel.showNextVerse() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Günün Ayetini Şimdi Değiştir", fontWeight = FontWeight.SemiBold)
            }

            // Button: Apply Current Verse to Lock Screen Now
            Button(
                onClick = { viewModel.applyCurrentVerseToLockScreen() },
                enabled = !isApplying,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            ) {
                if (isApplying) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Wallpaper,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Kilit Ekranı Duvar Kâğıdını Şimdi Güncelle", fontWeight = FontWeight.SemiBold)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showFontPicker) {
        AlertDialog(
            onDismissRequest = { showFontPicker = false },
            title = { Text("Türkçe metin yazı tipi") },
            text = {
                Column {
                    TurkishTextFont.entries.forEach { font ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setTurkishTextFont(font.preferenceValue)
                                    showFontPicker = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = turkishTextFont == font.preferenceValue,
                                onClick = {
                                    viewModel.setTurkishTextFont(font.preferenceValue)
                                    showFontPicker = false
                                }
                            )
                            Column(modifier = Modifier.padding(start = 8.dp)) {
                                Text(
                                    font.label,
                                    fontFamily = composeFontFamily(font),
                                    fontStyle = composeFontStyle(font)
                                )
                                Text(
                                    text = "İnsan, güzel sözle huzur bulur.",
                                    fontSize = 12.sp,
                                    color = settingsSecondaryTextColor,
                                    fontFamily = composeFontFamily(font),
                                    fontStyle = composeFontStyle(font)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFontPicker = false }) {
                    Text("Kapat")
                }
            }
        )
    }
}

private fun composeFontFamily(font: TurkishTextFont): FontFamily = when (font) {
    TurkishTextFont.MODERN -> FontFamily.SansSerif
    TurkishTextFont.SERIF -> FontFamily.Serif
    TurkishTextFont.ROUNDED -> FontFamily.SansSerif
    TurkishTextFont.HANDWRITTEN -> FontFamily.Cursive
    TurkishTextFont.ITALIC -> FontFamily.Serif
}

private fun composeFontStyle(font: TurkishTextFont): FontStyle? = when (font) {
    TurkishTextFont.ITALIC -> FontStyle.Italic
    else -> null
}

private val readyWallpaperPreviewColors = listOf(
    listOf(Color(0xFF030711), Color(0xFF0D2230), Color(0xFF173A46)),
    listOf(Color(0xFF07030B), Color(0xFF211229), Color(0xFF4C263E)),
    listOf(Color(0xFF050906), Color(0xFF0D2230), Color(0xFF185A50)),
    listOf(Color(0xFF08030A), Color(0xFF2E1525), Color(0xFF5A2940)),
    listOf(Color(0xFF031009), Color(0xFF0B3220), Color(0xFF1D6645)),
    listOf(Color(0xFF030616), Color(0xFF112A58), Color(0xFF315CA3)),
    listOf(Color(0xFF0A0310), Color(0xFF2B1140), Color(0xFF6F2E76)),
    listOf(Color(0xFF02080A), Color(0xFF0D3A3A), Color(0xFF1A6B62)),
    listOf(Color(0xFF090B12), Color(0xFF202A43), Color(0xFF52617C)),
    listOf(Color(0xFF080A03), Color(0xFF273717), Color(0xFF536F2A))
)
