package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.logic.Calculators
import com.example.data.model.AppLanguage
import com.example.data.model.CVRirekisho
import com.example.data.model.JobPosting
import com.example.data.model.PortalMode
import com.example.data.model.SimantapSnapshot
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.WindowTier
import com.example.ui.components.resolveWindowTier
import com.example.ui.theme.Amber500
import com.example.ui.theme.Crimson100
import com.example.ui.theme.Crimson50
import com.example.ui.theme.Crimson500
import com.example.ui.theme.Crimson600
import com.example.ui.theme.Crimson700
import com.example.ui.theme.Crimson800
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Indigo500
import com.example.ui.theme.Obsidian900
import com.example.ui.theme.Obsidian950
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import coil3.compose.AsyncImage
import com.example.data.theme.ThemeColorUtils
import com.example.ui.theme.LocalAppThemeConfig
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600

private data class SectorTile(
    val key: String,
    val jpLabel: String,
    val title: String,
    val countLabel: String,
    val imageRes: Int
)

private val SECTOR_TILES = listOf(
    SectorTile("Kaigo", "介護 (Nursing Care)", "KAIGO (Perawat Lansia)", "42 Job", R.drawable.sector_kaigo),
    SectorTile("Makanan", "食品製造 (Food Processing)", "Pengolahan Makanan", "38 Job", R.drawable.sector_food),
    SectorTile("Konstruksi", "建設・溶接 (Welding)", "Konstruksi & Welder", "29 Job", R.drawable.sector_construction),
    SectorTile("Pertanian", "農業・畜産 (Agriculture)", "Pertanian & Peternakan", "25 Job", R.drawable.sector_agriculture),
    SectorTile("Manufaktur", "製造業 (Manufacturing)", "Manufaktur & Otomotif", "31 Job", R.drawable.sector_manufacturing),
    SectorTile("Hotel", "宿泊・ホテル (Hotel)", "Perhotelan & Hospitality", "18 Job", R.drawable.sector_hospitality)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LandingAuthScreen(
    snapshot: SimantapSnapshot,
    language: AppLanguage,
    isSigningIn: Boolean,
    authError: String?,
    onToggleLanguage: () -> Unit,
    onRequestGoogleSignIn: (PortalMode) -> Unit,
    onClearAuthError: () -> Unit
) {
    val ja = language == AppLanguage.JA
    val themeConfig = LocalAppThemeConfig.current
    val brandPrimary = ThemeColorUtils.parseColor(themeConfig.primaryColor, Crimson600)
    val brandSecondary = ThemeColorUtils.parseColor(themeConfig.secondaryColor, Obsidian950)
    var searchQuery by remember { mutableStateOf("") }
    var selectedSector by remember { mutableStateOf("ALL") }
    var selectedPref by remember { mutableStateOf("ALL") }

    var showPortalPicker by remember { mutableStateOf(false) }
    var selectedPortalForAuth by remember { mutableStateOf<PortalMode?>(null) }
    var previewCv by remember { mutableStateOf<CVRirekisho?>(null) }
    var showCoeGuide by remember { mutableStateOf(false) }

    val prefectures = remember(snapshot.jobs) {
        listOf("ALL") + snapshot.jobs.map { it.lokasiPrefektur.substringBefore(" ").substringBefore("(") }.distinct().take(6)
    }

    val filteredJobs = remember(snapshot.jobs, searchQuery, selectedSector, selectedPref) {
        val q = searchQuery.trim()
        snapshot.jobs.filter { job ->
            val matchQ = q.isEmpty() ||
                job.judulPekerjaan.contains(q, true) ||
                job.lokasiPrefektur.contains(q, true) ||
                job.kategoriTarget.contains(q, true) ||
                job.perusahaanJepang.contains(q, true)
            val matchSector = selectedSector == "ALL" ||
                job.judulPekerjaan.contains(selectedSector, true) ||
                job.kategoriTarget.contains(selectedSector, true) ||
                (selectedSector == "Manufaktur" && (job.judulPekerjaan.contains("SEIBI", true) || job.judulPekerjaan.contains("CAD", true))) ||
                (selectedSector == "Konstruksi" && (job.judulPekerjaan.contains("TOSOU", true) || job.judulPekerjaan.contains("WELD", true)))
            val matchPref = selectedPref == "ALL" || job.lokasiPrefektur.contains(selectedPref, true)
            matchQ && matchSector && matchPref
        }
    }

    // Prioritize screenshot candidates first, followed by other verified candidates
    val featuredCandidates = remember(snapshot.rirekishoList) {
        val preferredOrder = listOf(
            "Pia", "YOGI", "putra", "RIZKI", "EGI", "Tri", "VIANA", "LISA", "Bagus", "SITI"
        )
        snapshot.rirekishoList.sortedBy { cv ->
            val idx = preferredOrder.indexOfFirst { cv.namaLengkap.contains(it, ignoreCase = true) }
            if (idx >= 0) idx else 99
        }.take(8)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Obsidian950)
    ) {
        val tier = resolveWindowTier(maxWidth)
        val isWide = tier != WindowTier.COMPACT
        val contentMax = if (tier == WindowTier.EXPANDED) 1140.dp else 920.dp
        val hPad = if (isWide) 24.dp else 16.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Obsidian950)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. TOP BRAND BAR (Obsidian #090B0E)
            Surface(
                color = Obsidian950,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = contentMax)
                            .padding(horizontal = hPad, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(brandPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        if (themeConfig.logoDarkUrl.isNotBlank()) {
                            AsyncImage(
                                model = themeConfig.logoDarkUrl,
                                contentDescription = themeConfig.brandName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                text = themeConfig.brandName.take(4).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = ThemeColorUtils.bestOnColor(brandPrimary)
                            )
                        }
                    }
                    Spacer(Modifier.width(9.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = themeConfig.brandName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Spacer(Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = brandPrimary.copy(alpha = 0.25f),
                                border = BorderStroke(1.dp, brandPrimary.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = themeConfig.tagline,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = Crimson100,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = if (ja) "生徒管理・日本求人マッチング" else "Sistem Terpadu Siswa & Job Matching",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color.White.copy(alpha = 0.6f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        onClick = { selectedPortalForAuth = PortalMode.MITRA_PORTAL },
                        shape = RoundedCornerShape(10.dp),
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier.testTag("top_portal_mitra_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Apartment, contentDescription = null, tint = Amber500, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Mitra", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Button(
                        onClick = { showPortalPicker = true },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 11.dp, vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Crimson600),
                        modifier = Modifier
                            .height(36.dp)
                            .testTag("top_login_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (ja) "ログイン" else "Masuk", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
                }
        }

        // 2. DARK OBSIDIAN HERO SECTION (Dynamic Branding Banner Support)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(brandSecondary, brandSecondary.copy(alpha = 0.94f), Obsidian950)
                    )
                )
        ) {
            if (themeConfig.heroBannerUrl.isNotBlank()) {
                AsyncImage(
                    model = themeConfig.heroBannerUrl,
                    contentDescription = "Hero Banner",
                    contentScale = ContentScale.Crop,
                    alpha = 0.24f,
                    modifier = Modifier.matchParentSize()
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = if (isWide) 820.dp else 600.dp)
                    .align(Alignment.Center)
                    .padding(horizontal = hPad, vertical = if (isWide) 34.dp else 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Crimson800.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, Crimson600.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Crimson500, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (ja) "日本企業・組合・TSK・提携LPKを直結" else "Menghubungkan Perusahaan Jepang, Kumiai, TSK & LPK Mitra",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Crimson100,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    text = if (ja) "候補者管理 & 日本求人マッチングセンター" else "PUSAT MANAJEMEN KANDIDAT & JOB MATCHING JEPANG",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 24.sp,
                        lineHeight = 30.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = if (ja) {
                        "書類確認・JIS履歴書作成・求人マッチングを統合管理 — LPK IJEF CORP"
                    } else {
                        "Sistem Terpadu Verifikasi Berkas, Otomatisasi Terjemahan Rirekisho JIS, dan Pengawasan LPK IJEF CORP"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { selectedPortalForAuth = PortalMode.MITRA_PORTAL },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = brandPrimary,
                            contentColor = ThemeColorUtils.bestOnColor(brandPrimary)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("hero_portal_mitra_button")
                    ) {
                        Icon(Icons.Default.Apartment, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Portal Mitra", maxLines = 1, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                    }
                    Surface(
                        onClick = { selectedPortalForAuth = PortalMode.SISWA_PORTAL },
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, ObsidianBorder),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("hero_portal_siswa_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(Icons.Default.School, contentDescription = null, tint = Crimson500, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Portal Siswa", maxLines = 1, fontWeight = FontWeight.Bold, color = Color.White, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TrustPill(
                        icon = Icons.Default.Handshake,
                        text = "50+ Lembaga Mitra LPK & Kumiai",
                        tint = Emerald500
                    )
                    TrustPill(
                        icon = Icons.Default.Groups,
                        text = "170 Kandidat Terverifikasi",
                        tint = Amber500
                    )
                }

                Spacer(Modifier.height(18.dp))
                // Floating White Search Card
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    "Cari Pekerjaan (Kaigo, Welder, Tokyo, Osaka)...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate500
                                )
                            },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Slate500) },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = "Hapus", tint = Slate500)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedBorderColor = Slate200,
                                focusedBorderColor = Crimson600,
                                unfocusedContainerColor = Slate50,
                                focusedContainerColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("showcase_search_input")
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            prefectures.forEach { pref ->
                                FilterChip(
                                    selected = selectedPref == pref,
                                    onClick = { selectedPref = pref },
                                    label = {
                                        Text(
                                            if (pref == "ALL") "Semua Prefektur" else pref,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Crimson600,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. WHITE SECTION: SEKTOR UNGGULAN & LOWONGAN AKTIF JEPANG
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(vertical = if (isWide) 28.dp else 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = contentMax)
                    .padding(horizontal = hPad)
            ) {
                Surface(shape = RoundedCornerShape(6.dp), color = Crimson50) {
                    Text(
                        text = "SEKTOR UNGGULAN",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Crimson600,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (ja) "注目の日本産業分野" else "Industri Pilihanmu di Jepang",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Obsidian950
                )
                Text(
                    text = "Tersedia lowongan Tokutei Ginou (SSW), Magang Terampil (TITP), dan Gijinkoku Engineer.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate600
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(SECTOR_TILES, key = { it.key }) { tile ->
                    val isSelected = selectedSector == tile.key
                    Card(
                        onClick = {
                            selectedSector = if (isSelected) "ALL" else tile.key
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = if (isSelected) BorderStroke(2.dp, Crimson600) else null,
                        modifier = Modifier
                            .width(205.dp)
                            .height(126.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(tile.imageRes),
                                contentDescription = tile.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, Obsidian950.copy(alpha = 0.85f))
                                        )
                                    )
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Crimson600,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = tile.countLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = tile.jpLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = Color.White.copy(alpha = 0.82f)
                                )
                                Text(
                                    text = tile.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // LOWONGAN AKTIF JEPANG
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = contentMax)
                    .padding(horizontal = hPad),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(shape = RoundedCornerShape(6.dp), color = Emerald100) {
                        Text(
                            text = "● LOWONGAN AKTIF JEPANG",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Emerald700,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Lowongan Terkini Siap Matching",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Obsidian950
                    )
                }
                TextButton(onClick = {
                    selectedSector = "ALL"
                    selectedPref = "ALL"
                    searchQuery = ""
                    showPortalPicker = true
                }) {
                    Text(
                        text = "Semua (${snapshot.jobs.size}) >",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Crimson600
                    )
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredJobs, key = { it.id }) { job ->
                    ShowcaseJobCard(
                        job = job,
                        onApply = { selectedPortalForAuth = PortalMode.SISWA_PORTAL }
                    )
                }
            }
        }

        // 4. DARK OBSIDIAN SECTION: KANDIDAT TERVERIFIKASI
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Obsidian950)
                .padding(vertical = if (isWide) 30.dp else 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = contentMax)
                    .padding(horizontal = hPad),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Crimson800.copy(alpha = 0.45f)
                    ) {
                        Text(
                            text = "KANDIDAT TERVERIFIKASI",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Crimson100,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Kandidat Terbaik Siap Interview",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
                TextButton(onClick = { selectedPortalForAuth = PortalMode.ADMIN_DOC }) {
                    Text(
                        text = "Semua >",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Crimson500
                    )
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(featuredCandidates, key = { it.id }) { cv ->
                    ShowcaseCandidateCard(
                        cv = cv,
                        onViewCv = { previewCv = cv }
                    )
                }
            }
        }

        // 5. DUAL PROMO & COE GUIDE BANNERS (White Background)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = contentMax)
                        .padding(horizontal = hPad, vertical = 26.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        PromoBannerCard(
                            badge = "PROMO PELATIHAN",
                            title = "Program Intensif JFT-Basic A2 & JLPT N4",
                            subtitle = "Simulasi ujian online berbasis komputer + Kunci Kosakata Khusus Kaigo & Industri.",
                            cta = "Daftar Kelas Baru",
                            imageRes = R.drawable.promo_classroom,
                            overlayStart = Crimson800.copy(alpha = 0.96f),
                            overlayEnd = Crimson600.copy(alpha = 0.65f),
                            onClick = { selectedPortalForAuth = PortalMode.SISWA_PORTAL }
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        PromoBannerCard(
                            badge = "ALUR DOKUMEN",
                            title = "Panduan Pengurusan COE & Visa SSW 2026",
                            subtitle = "Prosedur penerbitan dokumen Naitei dari Kumiai & TSK hingga terbang ke Jepang.",
                            cta = "Pelajari Panduan",
                            imageRes = R.drawable.promo_airplane,
                            overlayStart = Obsidian950.copy(alpha = 0.96f),
                            overlayEnd = Obsidian900.copy(alpha = 0.55f),
                            onClick = { showCoeGuide = true }
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = hPad, vertical = 22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    PromoBannerCard(
                        badge = "PROMO PELATIHAN",
                        title = "Program Intensif JFT-Basic A2 & JLPT N4",
                        subtitle = "Simulasi ujian online berbasis komputer + Kunci Kosakata Khusus Kaigo & Industri.",
                        cta = "Daftar Kelas Baru",
                        imageRes = R.drawable.promo_classroom,
                        overlayStart = Crimson800.copy(alpha = 0.96f),
                        overlayEnd = Crimson600.copy(alpha = 0.65f),
                        onClick = { selectedPortalForAuth = PortalMode.SISWA_PORTAL }
                    )
                    PromoBannerCard(
                        badge = "ALUR DOKUMEN",
                        title = "Panduan Pengurusan COE & Visa SSW 2026",
                        subtitle = "Prosedur penerbitan dokumen Naitei dari Kumiai & TSK hingga terbang ke Jepang.",
                        cta = "Pelajari Panduan",
                        imageRes = R.drawable.promo_airplane,
                        overlayStart = Obsidian950.copy(alpha = 0.96f),
                        overlayEnd = Obsidian900.copy(alpha = 0.55f),
                        onClick = { showCoeGuide = true }
                    )
                }
            }
        }

        // 6. FOOTER (Obsidian #090B0E)
        Surface(
            color = Obsidian950,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = contentMax)
                        .padding(horizontal = hPad, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(Crimson600),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("IJEF", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp), color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "SIMANTAP IJEF CORP © 2026",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    TextButton(onClick = onToggleLanguage) {
                        Text(
                            text = if (ja) "ID / 日本語" else "JA / Indonesia",
                            style = MaterialTheme.typography.labelSmall,
                            color = Amber500
                        )
                    }
                }
            }
        }
        }
    }

    // MODALS
    if (showPortalPicker) {
        ModalBottomSheet(
            onDismissRequest = { showPortalPicker = false },
            containerColor = Color.White
        ) {
            PortalPickerSheetContent(
                language = language,
                onSelectPortal = { portal ->
                    showPortalPicker = false
                    selectedPortalForAuth = portal
                },
                onDismiss = { showPortalPicker = false }
            )
        }
    }

    selectedPortalForAuth?.let { portal ->
        ModalBottomSheet(
            onDismissRequest = {
                onClearAuthError()
                selectedPortalForAuth = null
            },
            containerColor = Color.White
        ) {
            PortalAuthSheetContent(
                portal = portal,
                language = language,
                isSigningIn = isSigningIn,
                authError = authError,
                onBack = {
                    onClearAuthError()
                    selectedPortalForAuth = null
                    showPortalPicker = true
                },
                onDismiss = {
                    onClearAuthError()
                    selectedPortalForAuth = null
                },
                onGoogleSignIn = {
                    onRequestGoogleSignIn(portal)
                }
            )
        }
    }

    previewCv?.let { cv ->
        ModalBottomSheet(
            onDismissRequest = { previewCv = null },
            containerColor = Color.White
        ) {
            RirekishoPreviewSheetContent(
                cv = cv,
                onDismiss = { previewCv = null },
                onOpenAdminDoc = {
                    previewCv = null
                    selectedPortalForAuth = PortalMode.ADMIN_DOC
                }
            )
        }
    }

    if (showCoeGuide) {
        ModalBottomSheet(
            onDismissRequest = { showCoeGuide = false },
            containerColor = Color.White
        ) {
            CoeGuideSheetContent(onDismiss = { showCoeGuide = false })
        }
    }
}

@Composable
private fun TrustPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    tint: Color
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, ObsidianBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(6.dp))
            Text(text, style = MaterialTheme.typography.labelSmall, color = tint, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun ShowcaseJobCard(job: JobPosting, onApply: () -> Unit) {
    val imageRes = remember(job.judulPekerjaan, job.kategoriTarget) {
        val text = "${job.judulPekerjaan} ${job.kategoriTarget}"
        when {
            text.contains("Kaigo", true) -> R.drawable.sector_kaigo
            text.contains("Makanan", true) || text.contains("Food", true) -> R.drawable.sector_food
            text.contains("Konstruksi", true) || text.contains("Tosou", true) || text.contains("Weld", true) -> R.drawable.sector_construction
            text.contains("Pertanian", true) || text.contains("Tani", true) -> R.drawable.sector_agriculture
            text.contains("Hotel", true) || text.contains("Hospitality", true) -> R.drawable.sector_hospitality
            else -> R.drawable.sector_manufacturing
        }
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Slate200),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.width(262.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
            ) {
                Image(
                    painter = painterResource(imageRes),
                    contentDescription = job.judulPekerjaan,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(listOf(Obsidian950.copy(alpha = 0.25f), Obsidian950.copy(alpha = 0.8f)))
                        )
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Emerald600,
                    modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
                ) {
                    Text(
                        text = "● BUKA",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Obsidian950.copy(alpha = 0.72f),
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                ) {
                    Text(
                        text = job.kategoriTarget.take(18).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Row(
                    modifier = Modifier.align(Alignment.BottomStart).padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = Crimson500, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = job.lokasiPrefektur,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = job.judulPekerjaan,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Obsidian950,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = job.perusahaanJepang,
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate500,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("GAJI BULANAN", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = Slate500)
                        Text(
                            text = "${Calculators.formatYen(job.gajiBulananYen.toLong())} / Bln",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Emerald700
                        )
                    }
                    Button(
                        onClick = onApply,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Crimson700),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Text("Apply", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ShowcaseCandidateCard(cv: CVRirekisho, onViewCv: () -> Unit) {
    val progressColor = when {
        cv.statusProgres.contains("Belum", true) -> Amber500
        cv.statusProgres.contains("Lolos", true) || cv.statusProgres.contains("Siap", true) -> Emerald500
        else -> Amber500
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianCard),
        border = BorderStroke(1.dp, ObsidianBorder),
        modifier = Modifier.width(268.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InitialsAvatar(
                    name = cv.namaLengkap,
                    sizeDp = 46,
                    containerColor = Crimson800.copy(alpha = 0.35f),
                    contentColor = Color.White
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Indigo500.copy(alpha = 0.25f)
                    ) {
                        Text(
                            text = cv.levelBahasaJepang.ifBlank { "N4" },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = cv.namaLengkap,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${if (cv.jenisKelamin.contains("Perempuan", true)) "Siswi (Wanita)" else "Siswa (Pria)"} • ${if (cv.umur > 0) "${cv.umur} Thn" else "Siap"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.65f)
                    )
                }
            }
            CandidateKeyVal("Bidang Pilihan:", cv.bidangKerja.ifBlank { cv.kategoriKandidat }, Crimson500)
            CandidateKeyVal("Medical MCU:", "Fit (Lolos) ✅", Emerald500)
            CandidateKeyVal("Status Progres:", cv.statusProgres.ifBlank { "Belum Ada" }, progressColor)
            Spacer(Modifier.height(2.dp))
            Button(
                onClick = onViewCv,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Crimson700),
                modifier = Modifier.fillMaxWidth().height(42.dp)
            ) {
                Text("Lihat Rirekisho JIS", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CandidateKeyVal(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.62f))
        Text(
            value,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PromoBannerCard(
    badge: String,
    title: String,
    subtitle: String,
    cta: String,
    imageRes: Int,
    overlayStart: Color,
    overlayEnd: Color,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth().height(166.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(imageRes),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.horizontalGradient(listOf(overlayStart, overlayEnd)))
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color.White.copy(alpha = 0.2f)
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 2
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(cta, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Obsidian950)
                        Spacer(Modifier.width(5.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Obsidian950, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}
