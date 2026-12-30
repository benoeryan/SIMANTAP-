package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.CalonSiswa
import com.example.data.model.SimantapSnapshot
import com.example.ui.SimantapViewModel
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.InfoKeyValueRow
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.ProgressMetricBar
import com.example.ui.components.SectionHeading
import com.example.ui.components.StatusPill
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber600
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Indigo100
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Navy900
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600

@Composable
fun StudentProfileTab(
    snapshot: SimantapSnapshot,
    studentId: String,
    viewModel: SimantapViewModel
) {
    val student = snapshot.students.firstOrNull { it.id == studentId } ?: snapshot.students.first()
    val mcu = snapshot.healthRecords[student.id]
    val cv = snapshot.rirekishoList.firstOrNull { it.siswaId == student.id }
    val docs = student.dokumen

    val docEntries = listOf(
        Triple("Pas Foto 3x4 / 4x6", docs.pasFoto) { v: Boolean -> student.copy(dokumen = docs.copy(pasFoto = v)) },
        Triple("KTP Calon Siswa", docs.ktpSiswa) { v: Boolean -> student.copy(dokumen = docs.copy(ktpSiswa = v)) },
        Triple("Kartu Keluarga (KK)", docs.kartuKeluarga) { v: Boolean -> student.copy(dokumen = docs.copy(kartuKeluarga = v)) },
        Triple("Ijazah Terakhir", docs.ijazah) { v: Boolean -> student.copy(dokumen = docs.copy(ijazah = v)) },
        Triple("SKCK Kepolisian", docs.skck) { v: Boolean -> student.copy(dokumen = docs.copy(skck = v)) },
        Triple("CV Rirekisho JIS", docs.cv) { v: Boolean -> student.copy(dokumen = docs.copy(cv = v)) },
        Triple("Paspor Republik Indonesia", docs.paspor) { v: Boolean -> student.copy(dokumen = docs.copy(paspor = v)) },
        Triple("Sertifikat Bahasa (JLPT/JFT)", docs.sertifikatBahasa) { v: Boolean -> student.copy(dokumen = docs.copy(sertifikatBahasa = v)) },
        Triple("Sertifikat Keahlian SSW", docs.sertifikatSsw) { v: Boolean -> student.copy(dokumen = docs.copy(sertifikatSsw = v)) }
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Slate200)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(student.namaLengkap, style = MaterialTheme.typography.headlineSmall, color = Navy900)
                            Text(student.email, style = MaterialTheme.typography.bodySmall, color = Slate500)
                        }
                        StatusPill(student.statusPendaftaran)
                    }
                    InfoKeyValueRow("Kategori", student.kategoriKandidat)
                    InfoKeyValueRow("WhatsApp", student.noHp)
                    InfoKeyValueRow("Domisili", student.alamatDomisili)
                    Spacer(Modifier.height(4.dp))
                    ProgressMetricBar(
                        label = "Kelengkapan Berkas",
                        valueText = "${docs.completedCount()}/${docs.totalCount()}",
                        fraction = docs.completedCount().toFloat() / docs.totalCount(),
                        color = if (docs.completedCount() >= 7) Emerald600 else Amber600
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricCard(
                    title = "Status MCU",
                    value = mcu?.statusFit ?: "PENDING",
                    subtitle = mcu?.let { "BMI ${it.bmiIndex}" } ?: "Belum tes",
                    icon = Icons.Default.HealthAndSafety,
                    accent = if (mcu?.statusFit == "FIT") Emerald600 else Amber600,
                    accentBg = if (mcu?.statusFit == "FIT") Emerald100 else Amber100,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricCard(
                    title = "CV Rirekisho",
                    value = cv?.statusCV ?: "Belum Ada",
                    subtitle = cv?.levelBahasaJepang ?: "-",
                    icon = Icons.Default.CheckCircle,
                    accent = Indigo600,
                    accentBg = Indigo100,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Slate200)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    SectionHeading("Checklist Dokumen Kandidat")
                    docEntries.forEach { (label, checked, updater) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { viewModel.saveStudent(updater(!checked)) }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { viewModel.saveStudent(updater(it)) }
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (checked) Navy900 else Slate600
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudentJobsTab(
    snapshot: SimantapSnapshot,
    studentId: String,
    viewModel: SimantapViewModel
) {
    val student: CalonSiswa = snapshot.students.firstOrNull { it.id == studentId } ?: snapshot.students.first()
    var mode by remember { mutableStateOf("CATALOG") }
    val myApps = remember(snapshot.applications, student.id) {
        snapshot.applications.filter { it.siswaId == student.id }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = mode == "CATALOG",
                onClick = { mode = "CATALOG" },
                label = { Text("Lowongan Aktif (${snapshot.jobs.size})") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Navy900, selectedLabelColor = Color.White)
            )
            FilterChip(
                selected = mode == "MY_APPS",
                onClick = { mode = "MY_APPS" },
                label = { Text("Lamaran Saya (${myApps.size})") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Navy900, selectedLabelColor = Color.White)
            )
        }

        if (mode == "CATALOG") {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(snapshot.jobs, key = { it.id }) { job ->
                    val alreadyApplied = myApps.any { it.jobId == job.id }
                    JobPostingCard(
                        job = job,
                        actionLabel = if (alreadyApplied) "Sudah Dilamar (Kirim Ulang)" else "Lamar Pekerjaan Ini",
                        onAction = { viewModel.applyJob(job, student) }
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (myApps.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Default.WorkOutline,
                            title = "Belum ada lamaran",
                            subtitle = "Pilih lowongan Jepang yang sesuai dari tab Lowongan Aktif."
                        )
                    }
                } else {
                    items(myApps, key = { it.id }) { app ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Slate200)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(app.jobJudul, style = MaterialTheme.typography.titleSmall, color = Navy900, modifier = Modifier.weight(1f))
                                    StatusPill(app.statusLamaran)
                                }
                                Text(app.perusahaanJepang, style = MaterialTheme.typography.bodySmall, color = Slate600)
                                Text("Tanggal lamar: ${app.tanggalLamar}", style = MaterialTheme.typography.labelSmall, color = Slate500)
                                if (app.jadwalInterview.isNotBlank()) {
                                    Text("Jadwal Interview: ${app.jadwalInterview}", style = MaterialTheme.typography.labelSmall, color = Indigo600)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
