package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.CalonSiswa
import com.example.data.model.PortalMode
import com.example.data.model.UserProfile
import com.example.ui.theme.Amber500
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Indigo100
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Navy800
import com.example.ui.theme.Navy900
import com.example.ui.theme.Rose100
import com.example.ui.theme.Rose600
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Violet100
import com.example.ui.theme.Violet600
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber600

@Composable
fun PortalTopBar(
    title: String,
    subtitle: String,
    user: UserProfile,
    language: AppLanguage,
    activePortal: PortalMode,
    onToggleLanguage: () -> Unit,
    onSwitchPortal: (PortalMode) -> Unit,
    onLogout: () -> Unit,
    onResetData: (() -> Unit)? = null,
    onOpenBrandStudio: (() -> Unit)? = null,
    cloudSyncStatus: com.example.ui.CloudSyncStatus = com.example.ui.CloudSyncStatus.DISCONNECTED
) {
    var showPortalMenu by remember { mutableStateOf(false) }
    val secondaryBg = MaterialTheme.colorScheme.secondary

    Surface(
        color = secondaryBg,
        contentColor = Color.White,
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(listOf(secondaryBg, secondaryBg.copy(alpha = 0.9f)))
                )
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    InitialsAvatar(
                        name = user.displayName,
                        sizeDp = 38,
                        containerColor = Amber500.copy(alpha = 0.2f),
                        contentColor = Amber500
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val dotColor = when (cloudSyncStatus) {
                                com.example.ui.CloudSyncStatus.CONNECTED -> Emerald600
                                com.example.ui.CloudSyncStatus.SYNCING -> Amber500
                                com.example.ui.CloudSyncStatus.ERROR -> Rose600
                                com.example.ui.CloudSyncStatus.DISCONNECTED -> Amber500
                            }
                            val statusLabel = when (cloudSyncStatus) {
                                com.example.ui.CloudSyncStatus.CONNECTED -> "FIRESTORE LIVE"
                                com.example.ui.CloudSyncStatus.SYNCING -> "SYNCING..."
                                com.example.ui.CloudSyncStatus.ERROR -> "SYNC ERROR"
                                com.example.ui.CloudSyncStatus.DISCONNECTED -> "LPK IJEF CORP"
                            }
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = statusLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (cloudSyncStatus == com.example.ui.CloudSyncStatus.CONNECTED) Emerald100 else Amber500
                            )
                        }
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (user.email.isNotBlank()) "$subtitle • ${user.email}" else subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (user.isSuperAdmin && onOpenBrandStudio != null) {
                        IconButton(
                            onClick = onOpenBrandStudio,
                            modifier = Modifier.testTag("open_brand_studio_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = "Brand & Appearance Studio",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    if (user.isSuperAdmin && onResetData != null) {
                        IconButton(
                            onClick = onResetData,
                            modifier = Modifier.testTag("reset_data_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset data",
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    if (user.isSuperAdmin) {
                        Box {
                            IconButton(
                                onClick = { showPortalMenu = true },
                                modifier = Modifier.testTag("portal_switcher_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SwapHoriz,
                                    contentDescription = "Switch portal",
                                    tint = Amber500
                                )
                            }
                            DropdownMenu(
                                expanded = showPortalMenu,
                                onDismissRequest = { showPortalMenu = false }
                            ) {
                                PortalMode.entries.forEach { mode ->
                                    val label = when (mode) {
                                        PortalMode.ADMIN_SISWA -> "Admin Siswa (SIM-SB)"
                                        PortalMode.ADMIN_DOC -> "Admin Doc (CV JIS)"
                                        PortalMode.MARKETING_CRM -> "Marketing & CRM"
                                        PortalMode.MITRA_PORTAL -> "Portal Mitra LPK"
                                        PortalMode.SISWA_PORTAL -> "Portal Siswa"
                                    }
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = label,
                                                fontWeight = if (mode == activePortal) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        onClick = {
                                            showPortalMenu = false
                                            onSwitchPortal(mode)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    IconButton(
                        onClick = onToggleLanguage,
                        modifier = Modifier.testTag("language_toggle_button")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = "Toggle language",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (language == AppLanguage.ID) "ID" else "JA",
                                style = MaterialTheme.typography.labelSmall,
                                color = Amber500
                            )
                        }
                    }

                    IconButton(
                        onClick = onLogout,
                        modifier = Modifier.testTag("logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Logout",
                            tint = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun InitialsAvatar(
    name: String,
    sizeDp: Int = 42,
    containerColor: Color? = null,
    contentColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val words = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    val initials = when {
        words.size >= 2 -> "${words[0].first()}${words[1].first()}".uppercase()
        words.size == 1 -> words[0].take(2).uppercase()
        else -> "IJ"
    }
    val palettes = listOf(
        Indigo100 to Indigo600,
        Emerald100 to Emerald700,
        Amber100 to Amber600,
        Violet100 to Violet600,
        Rose100 to Rose600
    )
    val chosen = palettes[kotlin.math.abs(name.hashCode()) % palettes.size]
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(containerColor ?: chosen.first),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = contentColor ?: chosen.second
        )
    }
}

@Composable
fun KpiMetricCard(
    title: String,
    value: String,
    subtitle: String? = null,
    icon: ImageVector,
    accent: Color,
    accentBg: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Slate200),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(accent)
            )
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        color = Slate600,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(accentBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Navy900,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    modifier: Modifier = Modifier
) {
    val upper = label.uppercase()
    val (bg, fg) = when {
        upper.contains("FIT") && !upper.contains("UNFIT") -> Emerald100 to Emerald700
        upper.contains("LULUS") || upper.contains("DISETUJUI") || upper.contains("SAH") ||
            upper.contains("DEAL") || upper.contains("AKTIF") || upper.contains("NAITEI") ||
            upper.contains("SUKSES") || upper.contains("MOU") || upper.contains("LUNAS") -> Emerald100 to Emerald700
        upper.contains("UNFIT") || upper.contains("TOLAK") || upper.contains("CANCEL") ||
            upper.contains("BATAL") || upper.contains("TIDAK LULUS") -> Rose100 to Rose600
        upper.contains("REVISI") || upper.contains("PENDING") || upper.contains("MENUNGGU") ||
            upper.contains("DP") || upper.contains("TERJADWAL") || upper.contains("PENGAJUAN") -> Amber100 to Amber600
        upper.contains("VERIFIKASI") || upper.contains("PROSES") || upper.contains("SIAP") ||
            upper.contains("INTERVIEW") || upper.contains("DIHUBUNGI") -> Indigo100 to Indigo600
        upper.contains("MANAGER") || upper.contains("KONSULTASI") || upper.contains("BERJALAN") -> Violet100 to Violet600
        else -> Slate100 to Slate600
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bg
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun StudentSelectorStrip(
    students: List<CalonSiswa>,
    selectedStudentId: String,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        students.forEach { s ->
            val selected = s.id == selectedStudentId
            FilterChip(
                selected = selected,
                onClick = { onSelect(s.id) },
                label = {
                    Text(
                        text = s.namaPanggilan.ifBlank { s.namaLengkap.substringBefore(" ") },
                        maxLines = 1
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Navy900,
                    selectedLabelColor = Color.White
                )
            )
        }
    }
}

@Composable
fun SectionHeading(
    title: String,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = Navy900
        )
        trailing?.invoke()
    }
}

@Composable
fun ProgressMetricBar(
    label: String,
    valueText: String,
    fraction: Float,
    color: Color = Indigo600
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = Slate600)
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                color = Navy900
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Slate200)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0f, 1f))
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(color)
            )
        }
    }
}

@Composable
fun InfoKeyValueRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Slate500,
            modifier = Modifier.weight(0.45f)
        )
        Text(
            text = value.ifBlank { "-" },
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = Navy900,
            modifier = Modifier.weight(0.55f)
        )
    }
}

@Composable
fun EmptyStatePanel(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Slate200)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Slate500,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = Navy900)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = Slate500)
        }
    }
}

@Composable
fun ClickableCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.White,
    borderColor: Color = Slate200,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        content()
    }
}
