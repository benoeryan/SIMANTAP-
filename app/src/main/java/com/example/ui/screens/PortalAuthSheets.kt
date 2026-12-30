package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.CVRirekisho
import com.example.data.model.PortalMode
import com.example.ui.components.InfoKeyValueRow
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.StatusPill
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber600
import com.example.ui.theme.Crimson100
import com.example.ui.theme.Crimson600
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Indigo100
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Navy900
import com.example.ui.theme.Obsidian950
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Teal100
import com.example.ui.theme.Teal600
import com.example.ui.theme.Violet100
import com.example.ui.theme.Violet600

@Composable
fun PortalPickerSheetContent(
    language: AppLanguage,
    onSelectPortal: (PortalMode) -> Unit,
    onDismiss: () -> Unit
) {
    val ja = language == AppLanguage.JA
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (ja) "ログインポータルを選択" else "Pilih Portal Masuk",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Navy900
                )
                Text(
                    text = if (ja) "役割に応じてアクセス先を選んでください" else "Sesuaikan akses login dengan masing-masing portal SIMANTAP",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate500
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Tutup")
            }
        }

        PortalPickItem(
            title = "Admin Siswa (SIM-SB)",
            subtitle = "hokageijefcorp@gmail.com • Master Siswa, MCU, DISC & Dana",
            icon = Icons.Default.School,
            accent = Crimson600,
            accentBg = Crimson100,
            tag = "pick_portal_admin_siswa",
            onClick = { onSelectPortal(PortalMode.ADMIN_SISWA) }
        )
        PortalPickItem(
            title = "Admin Doc (CV JIS & Matching)",
            subtitle = "hokageijefcorp@gmail.com • Rirekisho JIS & Approval Mitra",
            icon = Icons.Default.Badge,
            accent = Emerald600,
            accentBg = Emerald100,
            tag = "pick_portal_admin_doc",
            onClick = { onSelectPortal(PortalMode.ADMIN_DOC) }
        )
        PortalPickItem(
            title = "Marketing & CRM Akuisisi",
            subtitle = "beno.marketing@ijefcorp.com • Pipeline Leads & Kampanye",
            icon = Icons.Default.Campaign,
            accent = Amber600,
            accentBg = Amber100,
            tag = "pick_portal_marketing",
            onClick = { onSelectPortal(PortalMode.MARKETING_CRM) }
        )
        PortalPickItem(
            title = "Portal Mitra LPK",
            subtitle = "aqnesia.solo@gmail.com • 13 Mitra Terdaftar & Job Order",
            icon = Icons.Default.Handshake,
            accent = Violet600,
            accentBg = Violet100,
            tag = "pick_portal_mitra",
            onClick = { onSelectPortal(PortalMode.MITRA_PORTAL) }
        )
        PortalPickItem(
            title = "Portal Calon Siswa",
            subtitle = "adisaputrabagus35@gmail.com • Berkas, Asesmen & Lamar Job",
            icon = Icons.Default.BusinessCenter,
            accent = Teal600,
            accentBg = Teal100,
            tag = "pick_portal_siswa",
            onClick = { onSelectPortal(PortalMode.SISWA_PORTAL) }
        )
    }
}

@Composable
private fun PortalPickItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    accentBg: Color,
    tag: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Slate200),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Navy900)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Slate600)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Slate500, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun PortalAuthSheetContent(
    portal: PortalMode,
    language: AppLanguage,
    isSigningIn: Boolean,
    authError: String?,
    onBack: (() -> Unit)?,
    onDismiss: () -> Unit,
    onGoogleSignIn: () -> Unit
) {
    val ja = language == AppLanguage.JA
    val officialEmail = when (portal) {
        PortalMode.ADMIN_SISWA -> "hokageijefcorp@gmail.com"
        PortalMode.ADMIN_DOC -> "hokageijefcorp@gmail.com"
        PortalMode.MARKETING_CRM -> "beno.marketing@ijefcorp.com"
        PortalMode.MITRA_PORTAL -> "aqnesia.solo@gmail.com"
        PortalMode.SISWA_PORTAL -> "adisaputrabagus35@gmail.com"
    }

    val portalName = when (portal) {
        PortalMode.ADMIN_SISWA -> "Admin Siswa (SIM-SB)"
        PortalMode.ADMIN_DOC -> "Admin Doc (CV JIS)"
        PortalMode.MARKETING_CRM -> "Marketing & CRM"
        PortalMode.MITRA_PORTAL -> "Portal Mitra LPK"
        PortalMode.SISWA_PORTAL -> "Portal Calon Siswa"
    }

    val portalDescription = when (portal) {
        PortalMode.ADMIN_SISWA -> "Master siswa, pemeriksaan MCU, asesmen DISC/Psikotes, dukungan dana, dan koleksi cloud candidates."
        PortalMode.ADMIN_DOC -> "Verifikasi Rirekisho JIS, matching job Jepang, dan approval pengajuan mitra LPK."
        PortalMode.MARKETING_CRM -> "Pipeline leads akuisisi calon siswa, log follow-up, dan performa kampanye marketing."
        PortalMode.MITRA_PORTAL -> "Registrasi siswa binaan, pengajuan job order Jepang, dan pelacakan status approval."
        PortalMode.SISWA_PORTAL -> "Profil pribadi, asesmen, status pembiayaan, serta lamaran lowongan kerja Jepang."
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
                Column {
                    Text(text = portalName, style = MaterialTheme.typography.titleLarge, color = Navy900)
                    Text(
                        text = if (ja) "Firebase Firestore に直接接続" else "Terhubung langsung ke Firebase Firestore",
                        style = MaterialTheme.typography.bodySmall,
                        color = Emerald600,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Close")
            }
        }

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Obsidian950.copy(alpha = 0.03f),
            border = BorderStroke(1.dp, Slate200),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = portalDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate600
                )
                Text(
                    text = "Akun referensi portal: $officialEmail",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Navy900
                )
            }
        }

        if (!authError.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Crimson100,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = authError,
                    style = MaterialTheme.typography.bodySmall,
                    color = Crimson600,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Button(
            onClick = onGoogleSignIn,
            enabled = !isSigningIn,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("google_sign_in_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Crimson600)
        ) {
            if (isSigningIn) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Menghubungkan Firebase...",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Masuk dengan Google • Firestore",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }

        Text(
            text = "Seluruh data disinkronkan langsung ke Firebase Firestore melalui akun Google terautentikasi (tanpa mode lokal). Login Email/Password tidak diaktifkan otomatis oleh backend — aktifkan manual di Firebase Console jika diperlukan.",
            style = MaterialTheme.typography.labelSmall,
            color = Slate500
        )
    }
}

@Composable
fun RirekishoPreviewSheetContent(
    cv: CVRirekisho,
    onDismiss: () -> Unit,
    onOpenAdminDoc: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                InitialsAvatar(name = cv.namaLengkap, sizeDp = 46, containerColor = Indigo100, contentColor = Indigo600)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(cv.namaLengkap, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Navy900)
                    if (cv.namaKatakana.isNotBlank()) {
                        Text(cv.namaKatakana, style = MaterialTheme.typography.bodySmall, color = Crimson600)
                    }
                }
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Tutup")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            StatusPill(cv.levelBahasaJepang)
            StatusPill(cv.statusCV)
            StatusPill(cv.statusProgres)
        }
        HorizontalDivider(color = Slate200)
        InfoKeyValueRow("Bidang Pilihan", cv.bidangKerja.ifBlank { cv.kategoriKandidat })
        InfoKeyValueRow("Usia / Gender", "${if (cv.umur > 0) "${cv.umur} Thn" else "-"} • ${cv.jenisKelamin}")
        InfoKeyValueRow("Medical MCU", "Fit (Lolos)")
        InfoKeyValueRow("JLPT / JFT", "${cv.levelBahasaJepang} ${cv.skorJftAtauJlpt}".trim())
        InfoKeyValueRow("TSK / Kumiai", cv.namaTSK)
        if (cv.alasanJepangId.isNotBlank()) {
            InfoKeyValueRow("Motivasi", cv.alasanJepangId)
        }
        Spacer(Modifier.height(4.dp))
        Button(
            onClick = onOpenAdminDoc,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Crimson600)
        ) {
            Text("Masuk Admin Doc untuk Kelola Rirekisho", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun CoeGuideSheetContent(onDismiss: () -> Unit) {
    val steps = listOf(
        "1. Lulus Interview & Naitei" to "Perusahaan Jepang & TSK menerbitkan surat penerimaan resmi (Naitei).",
        "2. Verifikasi Dokumen & Kontrak" to "Admin Doc memvalidasi Rirekisho JIS, paspor, MCU final, & kontrak kerja.",
        "3. Pengajuan COE ke Imigrasi Jepang" to "TSK/Kumiai mengajukan Certificate of Eligibility (estimasi 4–8 minggu).",
        "4. Penerbitan Visa Kerja SSW / TITP" to "Setelah COE terbit, pengajuan visa di Kedubes Jepang & registrasi e-PMI.",
        "5. Pembekalan & Keberangkatan" to "Orientasi pra-keberangkatan, tiket penerbangan, dan penjemputan di Jepang."
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Panduan COE & Visa SSW 2026", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Navy900)
                Text("Alur resmi penerbitan dokumen hingga terbang ke Jepang", style = MaterialTheme.typography.bodySmall, color = Slate500)
            }
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Tutup")
            }
        }
        steps.forEach { (title, desc) ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Obsidian950.copy(alpha = 0.04f),
                border = BorderStroke(1.dp, Slate200),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Emerald600, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Navy900)
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = Slate600)
                    }
                }
            }
        }
        Button(
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Obsidian950)
        ) {
            Text("Mengerti", fontWeight = FontWeight.Bold)
        }
    }
}
