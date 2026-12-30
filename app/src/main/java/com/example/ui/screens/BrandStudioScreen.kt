package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.TabletAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.R
import com.example.data.theme.AppThemeConfig
import com.example.data.theme.ThemeColorUtils
import com.example.ui.theme.Crimson600
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Navy900
import com.example.ui.theme.Rose100
import com.example.ui.theme.Rose600
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import java.util.Locale

private enum class PreviewDevice { HP, TABLET, DESKTOP }

private val PRIMARY_SWATCHES = listOf("#DC2626", "#B91C1C", "#2563EB", "#059669", "#7C3AED", "#D97706")
private val SECONDARY_SWATCHES = listOf("#0F172A", "#1E293B", "#111827", "#172554", "#064E3B", "#3B0764")
private val SURFACE_SWATCHES = listOf("#F8FAFC", "#FFFFFF", "#F1F5F9", "#FEF2F2", "#EFF6FF", "#ECFDF5")

@Composable
fun BrandStudioModalContent(
    currentConfig: AppThemeConfig,
    isPublishing: Boolean,
    onDismiss: () -> Unit,
    onPublish: (AppThemeConfig) -> Unit,
    onResetDefault: () -> Unit
) {
    var draft by remember(currentConfig) { mutableStateOf(currentConfig) }
    var previewDevice by remember { mutableStateOf(PreviewDevice.HP) }
    var activeAssetKey by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val value = uri.toString()
            draft = when (activeAssetKey) {
                "logo_light" -> draft.copy(logoLightUrl = value)
                "logo_dark" -> draft.copy(logoDarkUrl = value)
                "hero_banner" -> draft.copy(heroBannerUrl = value)
                "login_bg" -> draft.copy(loginBgUrl = value)
                "announcement" -> draft.copy(announcementBannerUrl = value)
                "job_placeholder" -> draft.copy(cardPlaceholderJobUrl = value)
                else -> draft
            }
        }
    }

    val primaryColor = ThemeColorUtils.parseColor(draft.primaryColor, Crimson600)
    val secondaryColor = ThemeColorUtils.parseColor(draft.secondaryColor, Navy900)
    val surfaceColor = ThemeColorUtils.parseColor(draft.surfaceColor, Slate50)
    val primaryContrast = ThemeColorUtils.contrastRatio(Color.White, primaryColor)
    val secondaryContrast = ThemeColorUtils.contrastRatio(Color.White, secondaryColor)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate50)
            .navigationBarsPadding()
    ) {
        // Header
        Surface(color = Color.White, shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(primaryColor.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Palette, contentDescription = null, tint = primaryColor)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Brand & Appearance Studio",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Navy900
                        )
                        Text(
                            text = "Konfigurasi real-time app_theme_config • Aturan 60-30-10",
                            style = MaterialTheme.typography.labelSmall,
                            color = Slate500,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Tutup Brand Studio")
                }
            }
        }

        // Scrollable Body (Responsive Split on Tablets!)
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val isWide = maxWidth >= 720.dp
            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        BrandIdentityAndPaletteSection(
                            draft = draft,
                            primaryContrast = primaryContrast,
                            secondaryContrast = secondaryContrast,
                            onUpdate = { draft = it }
                        )
                        AssetManagerSection(
                            draft = draft,
                            onUpdate = { draft = it },
                            onPickImage = { key ->
                                activeAssetKey = key
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }
                        )
                    }
                    Column(
                        modifier = Modifier
                            .weight(0.9f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LiveMultiDevicePreviewCard(
                            draft = draft,
                            previewDevice = previewDevice,
                            primaryColor = primaryColor,
                            secondaryColor = secondaryColor,
                            surfaceColor = surfaceColor,
                            onSelectDevice = { previewDevice = it }
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    LiveMultiDevicePreviewCard(
                        draft = draft,
                        previewDevice = previewDevice,
                        primaryColor = primaryColor,
                        secondaryColor = secondaryColor,
                        surfaceColor = surfaceColor,
                        onSelectDevice = { previewDevice = it }
                    )
                    BrandIdentityAndPaletteSection(
                        draft = draft,
                        primaryContrast = primaryContrast,
                        secondaryContrast = secondaryContrast,
                        onUpdate = { draft = it }
                    )
                    AssetManagerSection(
                        draft = draft,
                        onUpdate = { draft = it },
                        onPickImage = { key ->
                            activeAssetKey = key
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    )
                    Spacer(Modifier.height(12.dp))
                }
            }
        }

        // Sticky Action Bar
        Surface(
            color = Color.White,
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, Slate200),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        draft = AppThemeConfig.default()
                        onResetDefault()
                    },
                    enabled = !isPublishing,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp).testTag("brand_reset_button")
                ) {
                    Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Reset IJEF", maxLines = 1)
                }
                Button(
                    onClick = { onPublish(draft) },
                    enabled = !isPublishing,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("brand_publish_button")
                ) {
                    if (isPublishing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = ThemeColorUtils.bestOnColor(primaryColor),
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Menyimpan...")
                    } else {
                        Icon(Icons.Default.Publish, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Publish Changes", fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun BrandIdentityAndPaletteSection(
    draft: AppThemeConfig,
    primaryContrast: Double,
    secondaryContrast: Double,
    onUpdate: (AppThemeConfig) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Slate200)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Identitas & Palet Warna (60-30-10)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Navy900)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = draft.brandName,
                    onValueChange = { onUpdate(draft.copy(brandName = it.take(60))) },
                    label = { Text("Nama Brand") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = draft.tagline,
                    onValueChange = { onUpdate(draft.copy(tagline = it.take(80))) },
                    label = { Text("Tagline") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = Slate200)

            ColorEditorField(
                label = "10% Primary Accent (primary_color)",
                hexValue = draft.primaryColor,
                swatches = PRIMARY_SWATCHES,
                contrastRatio = primaryContrast,
                onHexChange = { onUpdate(draft.copy(primaryColor = it)) }
            )
            ColorEditorField(
                label = "30% Secondary Slate (secondary_color)",
                hexValue = draft.secondaryColor,
                swatches = SECONDARY_SWATCHES,
                contrastRatio = secondaryContrast,
                onHexChange = { onUpdate(draft.copy(secondaryColor = it)) }
            )
            ColorEditorField(
                label = "60% Surface Dominant (surface_color)",
                hexValue = draft.surfaceColor,
                swatches = SURFACE_SWATCHES,
                contrastRatio = null,
                onHexChange = { onUpdate(draft.copy(surfaceColor = it)) }
            )
        }
    }
}

@Composable
private fun ColorEditorField(
    label: String,
    hexValue: String,
    swatches: List<String>,
    contrastRatio: Double?,
    onHexChange: (String) -> Unit
) {
    val parsed = ThemeColorUtils.parseColor(hexValue, Color.Gray)
    val isValid = ThemeColorUtils.isValidHex(hexValue)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = Navy900)
            if (contrastRatio != null) {
                val grade = ThemeColorUtils.contrastGrade(contrastRatio)
                val good = contrastRatio >= 4.5
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (good) Emerald100 else Rose100
                ) {
                    Text(
                        text = String.format(Locale.US, "Kontras %.1f:1 • %s", contrastRatio, grade),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = if (good) Emerald700 else Rose600,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(parsed)
                    .border(1.dp, Slate200, RoundedCornerShape(10.dp))
            )
            OutlinedTextField(
                value = hexValue,
                onValueChange = { onHexChange(it.take(7)) },
                singleLine = true,
                isError = !isValid,
                supportingText = if (!isValid) ({ Text("Format Hex: #DC2626") }) else null,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            swatches.forEach { hex ->
                val swColor = ThemeColorUtils.parseColor(hex, Color.Gray)
                val selected = hex.equals(hexValue, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(swColor)
                        .border(
                            width = if (selected) 3.dp else 1.dp,
                            color = if (selected) Navy900 else Slate200,
                            shape = CircleShape
                        )
                        .clickable { onHexChange(hex) }
                )
            }
        }
    }
}

@Composable
private fun AssetManagerSection(
    draft: AppThemeConfig,
    onUpdate: (AppThemeConfig) -> Unit,
    onPickImage: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Slate200)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Asset & Image Manager", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Navy900)
            Text(
                "Pilih gambar dari galeri (Photo Picker tanpa izin tambahan) atau tempel URL HTTPS.",
                style = MaterialTheme.typography.bodySmall,
                color = Slate500
            )
            AssetUrlField("Hero Banner (16:9)", draft.heroBannerUrl, { onUpdate(draft.copy(heroBannerUrl = it)) }) { onPickImage("hero_banner") }
            AssetUrlField("Logo Terang (logo_light_url)", draft.logoLightUrl, { onUpdate(draft.copy(logoLightUrl = it)) }) { onPickImage("logo_light") }
            AssetUrlField("Logo Gelap (logo_dark_url)", draft.logoDarkUrl, { onUpdate(draft.copy(logoDarkUrl = it)) }) { onPickImage("logo_dark") }
            AssetUrlField("Background Login (login_bg_url)", draft.loginBgUrl, { onUpdate(draft.copy(loginBgUrl = it)) }) { onPickImage("login_bg") }
            AssetUrlField("Banner Pengumuman", draft.announcementBannerUrl, { onUpdate(draft.copy(announcementBannerUrl = it)) }) { onPickImage("announcement") }
            AssetUrlField("Placeholder Lowongan (16:9)", draft.cardPlaceholderJobUrl, { onUpdate(draft.copy(cardPlaceholderJobUrl = it)) }) { onPickImage("job_placeholder") }
        }
    }
}

@Composable
private fun AssetUrlField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    onPickClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = Navy900, fontWeight = FontWeight.Medium)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text("https://... atau pilih foto") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.weight(1f)
            )
            OutlinedButton(
                onClick = onPickClick,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(52.dp)
            ) {
                Icon(Icons.Default.Image, contentDescription = "Pilih gambar", modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun LiveMultiDevicePreviewCard(
    draft: AppThemeConfig,
    previewDevice: PreviewDevice,
    primaryColor: Color,
    secondaryColor: Color,
    surfaceColor: Color,
    onSelectDevice: (PreviewDevice) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Slate200)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Live Multi-Device Preview", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Navy900)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    PreviewToggleChip(Icons.Default.PhoneAndroid, "HP", previewDevice == PreviewDevice.HP) { onSelectDevice(PreviewDevice.HP) }
                    PreviewToggleChip(Icons.Default.TabletAndroid, "Tab", previewDevice == PreviewDevice.TABLET) { onSelectDevice(PreviewDevice.TABLET) }
                    PreviewToggleChip(Icons.Default.Computer, "Web", previewDevice == PreviewDevice.DESKTOP) { onSelectDevice(PreviewDevice.DESKTOP) }
                }
            }

            val previewWidth = when (previewDevice) {
                PreviewDevice.HP -> 220.dp
                PreviewDevice.TABLET -> 340.dp
                PreviewDevice.DESKTOP -> 460.dp
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(3.dp, secondaryColor.copy(alpha = 0.85f)),
                color = surfaceColor,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = previewWidth)
            ) {
                Column {
                    // Simulated Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(secondaryColor)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(primaryColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("IJ", color = ThemeColorUtils.bestOnColor(primaryColor), fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = draft.brandName.ifBlank { "SIMANTAP" },
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                        Surface(shape = RoundedCornerShape(6.dp), color = primaryColor) {
                            Text(
                                text = "Masuk",
                                color = ThemeColorUtils.bestOnColor(primaryColor),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    // Simulated Hero Banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(if (previewDevice == PreviewDevice.HP) 16f / 9f else 21f / 9f)
                            .background(secondaryColor)
                    ) {
                        if (draft.heroBannerUrl.isNotBlank()) {
                            AsyncImage(
                                model = draft.heroBannerUrl,
                                contentDescription = "Hero preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Image(
                                painter = painterResource(R.drawable.sector_kaigo),
                                contentDescription = "Default hero",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(secondaryColor.copy(alpha = 0.62f))
                                .padding(10.dp),
                            contentAlignment = Alignment.BottomStart
                        ) {
                            Column {
                                Text(draft.tagline.ifBlank { "LPK IJEF CORP" }, color = Color.White.copy(alpha = 0.85f), fontSize = 9.sp)
                                Text("Job Matching Jepang", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                            }
                        }
                    }

                    // Simulated Content Card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(surfaceColor)
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, Slate200),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("KAIGO — Kagoshima", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = secondaryColor)
                                    Text("¥225,000 / Bln", fontSize = 9.sp, color = Slate500)
                                }
                                Surface(shape = RoundedCornerShape(6.dp), color = primaryColor) {
                                    Text(
                                        "Apply",
                                        color = ThemeColorUtils.bestOnColor(primaryColor),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewToggleChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = if (selected) Navy900 else Slate100
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) Color.White else Slate600,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else Slate600
            )
        }
    }
}
