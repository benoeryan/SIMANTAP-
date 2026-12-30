package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.logic.Calculators
import com.example.data.model.AppLanguage
import com.example.data.model.CVRirekisho
import com.example.data.model.JobPosting
import com.example.data.model.SimantapSnapshot
import com.example.ui.SimantapViewModel
import com.example.ui.components.ClickableCard
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.InfoKeyValueRow
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.SectionHeading
import com.example.ui.components.StatusPill
import com.example.ui.components.StudentSelectorStrip
import com.example.ui.theme.Amber100
import com.example.ui.theme.Amber600
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Indigo100
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Navy900
import com.example.ui.theme.Rose600
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDocRirekishoTab(
    snapshot: SimantapSnapshot,
    language: AppLanguage,
    viewModel: SimantapViewModel
) {
    var query by remember { mutableStateOf("") }
    var selectedCv by remember { mutableStateOf<CVRirekisho?>(null) }

    val filtered = remember(snapshot.rirekishoList, query) {
        val q = query.trim()
        if (q.isEmpty()) snapshot.rirekishoList
        else snapshot.rirekishoList.filter {
            it.namaLengkap.contains(q, true) ||
                it.namaKatakana.contains(q, true) ||
                it.bidangKerja.contains(q, true) ||
                it.levelBahasaJepang.contains(q, true)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricCard(
                    title = if (language == AppLanguage.JA) "履歴書総数" else "Total CV JIS",
                    value = snapshot.rirekishoList.size.toString(),
                    subtitle = "Standar Jepang",
                    icon = Icons.Default.Description,
                    accent = Indigo600,
                    accentBg = Indigo100,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricCard(
                    title = if (language == AppLanguage.JA) "承認済" else "Siap Matching",
                    value = snapshot.rirekishoList.count {
                        it.statusCV.contains("Siap", true) || it.statusCV.contains("Disetujui", true)
                    }.toString(),
                    subtitle = "Verifikasi Admin Doc",
                    icon = Icons.Default.Badge,
                    accent = Emerald600,
                    accentBg = Emerald100,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Cari nama, katakana, bidang, JLPT...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("rirekisho_search_input")
            )
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Default.Description,
                    title = "CV tidak ditemukan",
                    subtitle = "Coba kata kunci pencarian lain."
                )
            }
        } else {
            items(filtered, key = { it.id }) { cv ->
                ClickableCard(onClick = { selectedCv = cv }) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                InitialsAvatar(name = cv.namaLengkap, sizeDp = 40)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = cv.namaLengkap,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Navy900
                                    )
                                    if (cv.namaKatakana.isNotBlank()) {
                                        Text(
                                            text = cv.namaKatakana,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Indigo600
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            StatusPill(cv.statusCV)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "${cv.bidangKerja.ifBlank { cv.kategoriKandidat }} • ${cv.levelBahasaJepang} • ${cv.umur} th",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate600
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "TSK: ${cv.namaTSK}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Slate500
                            )
                            Text(
                                text = cv.statusProgres,
                                style = MaterialTheme.typography.labelSmall,
                                color = Navy900,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }

    selectedCv?.let { cv ->
        RirekishoDetailSheet(
            cv = cv,
            onDismiss = { selectedCv = null },
            onSave = { updated ->
                viewModel.saveRirekisho(updated)
                selectedCv = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RirekishoDetailSheet(
    cv: CVRirekisho,
    onDismiss: () -> Unit,
    onSave: (CVRirekisho) -> Unit
) {
    var statusCv by remember(cv.id) { mutableStateOf(cv.statusCV) }
    var statusProgres by remember(cv.id) { mutableStateOf(cv.statusProgres) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = cv.namaLengkap, style = MaterialTheme.typography.headlineSmall, color = Navy900)
            if (cv.namaKatakana.isNotBlank()) {
                Text(text = "フリガナ: ${cv.namaKatakana}", style = MaterialTheme.typography.bodyMedium, color = Indigo600)
            }
            HorizontalDivider(color = Slate200)
            InfoKeyValueRow("Kategori", cv.kategoriKandidat)
            InfoKeyValueRow("Bidang Kerja", cv.bidangKerja)
            InfoKeyValueRow("JLPT / JFT", "${cv.levelBahasaJepang} ${cv.skorJftAtauJlpt}".trim())
            InfoKeyValueRow("Sertifikat SSW", cv.sertifikatSsw.joinToString(", ").ifBlank { "-" })
            InfoKeyValueRow("Fisik", "${cv.tinggiBadan} cm / ${cv.beratBadan} kg")
            InfoKeyValueRow("Paspor / SIM", "${cv.memilikiPaspor} / ${cv.memilikiSim}")
            InfoKeyValueRow("TSK / Kumiai", cv.namaTSK)

            if (cv.riwayatPendidikan.isNotEmpty()) {
                SectionHeading("Riwayat Pendidikan (学歴)")
                cv.riwayatPendidikan.forEach { edu ->
                    Text(
                        text = "• ${edu.namaSekolah} (${edu.jurusan}) ${edu.tahunMasuk}–${edu.tahunLulus}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600
                    )
                }
            }
            if (cv.riwayatPekerjaan.isNotEmpty()) {
                SectionHeading("Riwayat Kerja (職歴)")
                cv.riwayatPekerjaan.forEach { work ->
                    Text(
                        text = "• ${work.namaPerusahaan} — ${work.posisiJabatan} (${work.tahunMasuk}–${work.tahunKeluar})",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600
                    )
                }
            }
            if (cv.alasanJepangId.isNotBlank() || cv.alasanJepangJp.isNotBlank()) {
                SectionHeading("Motivasi (志望動機)")
                if (cv.alasanJepangId.isNotBlank()) {
                    Text(text = cv.alasanJepangId, style = MaterialTheme.typography.bodySmall, color = Slate600)
                }
                if (cv.alasanJepangJp.isNotBlank()) {
                    Text(text = cv.alasanJepangJp, style = MaterialTheme.typography.bodySmall, color = Indigo600)
                }
            }

            SectionHeading("Status Verifikasi CV")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Draft", "Review Sensei", "Siap Matching", "Disetujui").forEach { opt ->
                    FilterChip(
                        selected = statusCv == opt,
                        onClick = { statusCv = opt },
                        label = { Text(opt) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Navy900,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            OutlinedTextField(
                value = statusProgres,
                onValueChange = { statusProgres = it },
                label = { Text("Status Progres Penyaluran") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { onSave(cv.copy(statusCV = statusCv, statusProgres = statusProgres)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_rirekisho_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Navy900)
            ) {
                Text("Simpan Perubahan CV")
            }
        }
    }
}

@Composable
fun AdminDocJobMatchingTab(
    snapshot: SimantapSnapshot,
    selectedStudentId: String,
    viewModel: SimantapViewModel
) {
    var mode by remember { mutableStateOf("JOBS") } // JOBS | APPS
    var query by remember { mutableStateOf("") }
    val selectedStudent = snapshot.students.firstOrNull { it.id == selectedStudentId } ?: snapshot.students.first()

    val filteredJobs = remember(snapshot.jobs, query) {
        val q = query.trim()
        if (q.isEmpty()) snapshot.jobs
        else snapshot.jobs.filter {
            it.judulPekerjaan.contains(q, true) ||
                it.perusahaanJepang.contains(q, true) ||
                it.lokasiPrefektur.contains(q, true) ||
                it.kodeJob.contains(q, true)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        StudentSelectorStrip(
            students = snapshot.students,
            selectedStudentId = selectedStudent.id,
            onSelect = viewModel::selectStudent
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = mode == "JOBS",
                onClick = { mode = "JOBS" },
                label = { Text("Lowongan (${snapshot.jobs.size})") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Navy900, selectedLabelColor = Color.White)
            )
            FilterChip(
                selected = mode == "APPS",
                onClick = { mode = "APPS" },
                label = { Text("Lamaran (${snapshot.applications.size})") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Navy900, selectedLabelColor = Color.White)
            )
        }

        if (mode == "JOBS") {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Cari kode job, prefektur, perusahaan...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                items(filteredJobs, key = { it.id }) { job ->
                    JobPostingCard(
                        job = job,
                        actionLabel = "Lamar: ${selectedStudent.namaPanggilan.ifBlank { selectedStudent.namaLengkap.substringBefore(" ") }}",
                        onAction = { viewModel.applyJob(job, selectedStudent) }
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (snapshot.applications.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Default.WorkOutline,
                            title = "Belum ada lamaran",
                            subtitle = "Pilih siswa dan kirim lamaran dari tab Lowongan."
                        )
                    }
                } else {
                    items(snapshot.applications, key = { it.id }) { app ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Slate200)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = app.namaSiswa,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Navy900,
                                        modifier = Modifier.weight(1f)
                                    )
                                    StatusPill(app.statusLamaran)
                                }
                                Text(
                                    text = "${app.jobJudul} • ${app.perusahaanJepang}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate600
                                )
                                Text(
                                    text = "Tanggal: ${app.tanggalLamar}" + if (app.namaMitra.isNotBlank()) " • Mitra: ${app.namaMitra}" else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate500
                                )
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(
                                        "Terjadwal Interview",
                                        "Lolos Interview (Naitei)",
                                        "Proses Visa / COE",
                                        "Ditolak"
                                    ).forEach { next ->
                                        OutlinedButton(
                                            onClick = { viewModel.updateAppStatus(app.id, next) },
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Text(next, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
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
fun JobPostingCard(
    job: JobPosting,
    actionLabel: String,
    onAction: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Slate200)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = job.kodeJob,
                    style = MaterialTheme.typography.labelSmall,
                    color = Indigo600,
                    fontWeight = FontWeight.Bold
                )
                StatusPill(job.statusJob)
            }
            Text(text = job.judulPekerjaan, style = MaterialTheme.typography.titleMedium, color = Navy900)
            Text(
                text = "${job.perusahaanJepang} • ${job.lokasiPrefektur}",
                style = MaterialTheme.typography.bodySmall,
                color = Slate600
            )
            InfoKeyValueRow("Gaji Bulanan", "${Calculators.formatYen(job.gajiBulananYen.toLong())} (± ${Calculators.formatRupiah(job.gajiEstimasiIdr)})")
            InfoKeyValueRow("Bahasa & Kuota", "${job.persyaratanJLPT} • Kuota ${job.kuotaSiswa}")
            InfoKeyValueRow("Biaya Proses", job.biayaProses)
            Text(text = job.deskripsiPekerjaan, style = MaterialTheme.typography.bodySmall, color = Slate500)
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onAction,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("apply_job_${job.kodeJob}"),
                colors = ButtonDefaults.buttonColors(containerColor = Navy900)
            ) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
fun DepartureFinancingTab(snapshot: SimantapSnapshot) {
    var selectedJobId by remember { mutableStateOf(snapshot.jobs.firstOrNull()?.id ?: "") }
    var skema by remember { mutableStateOf("DANA_TALANG_100") }
    var tenor by remember { mutableIntStateOf(12) }

    val selectedJob = snapshot.jobs.firstOrNull { it.id == selectedJobId } ?: snapshot.jobs.firstOrNull()
    val biayaProsesLong = remember(selectedJob) {
        val digits = selectedJob?.biayaProses?.replace(Regex("[^0-9]"), "")?.toLongOrNull() ?: 25_000_000L
        if (digits > 1_000_000L) digits else 25_000_000L
    }
    val gajiYen = selectedJob?.gajiBulananYen?.toLong() ?: 205_000L
    val sim = remember(skema, biayaProsesLong, tenor, gajiYen) {
        Calculators.calculateDepartureFinancing(skema, biayaProsesLong, tenor, gajiYen)
    }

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
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeading("Simulasi Biaya Keberangkatan")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = skema == "DANA_TALANG_100",
                            onClick = { skema = "DANA_TALANG_100" },
                            label = { Text("Dana Talang 100%") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Navy900, selectedLabelColor = Color.White)
                        )
                        FilterChip(
                            selected = skema == "DANA_MANDIRI",
                            onClick = { skema = "DANA_MANDIRI" },
                            label = { Text("Dana Mandiri") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Navy900, selectedLabelColor = Color.White)
                        )
                    }
                    if (snapshot.jobs.isNotEmpty()) {
                        Text("Pilih Rujukan Job:", style = MaterialTheme.typography.labelMedium, color = Slate600)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            snapshot.jobs.take(6).forEach { job ->
                                FilterChip(
                                    selected = job.id == selectedJob?.id,
                                    onClick = { selectedJobId = job.id },
                                    label = { Text(job.kodeJob) }
                                )
                            }
                        }
                    }
                    if (skema == "DANA_TALANG_100") {
                        Text("Tenor Potong Gaji (bulan):", style = MaterialTheme.typography.labelMedium, color = Slate600)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(6, 12, 18, 24).forEach { t ->
                                FilterChip(
                                    selected = tenor == t,
                                    onClick = { tenor = t },
                                    label = { Text("$t bln") }
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = Slate200)
                    InfoKeyValueRow("Skema", sim.skemaLabel)
                    InfoKeyValueRow("Total Biaya Proses", Calculators.formatRupiah(sim.biayaTotal))
                    InfoKeyValueRow("Uang Muka (DP)", Calculators.formatRupiah(sim.uangMukaDp))
                    InfoKeyValueRow("Plafond Talangan", Calculators.formatRupiah(sim.plafondDanaTalang))
                    InfoKeyValueRow("Potongan / Bulan", "${Calculators.formatRupiah(sim.angsuranPerBulanIdr)} (${Calculators.formatYen(sim.angsuranPerBulanYen)})")
                    InfoKeyValueRow("Estimasi Gaji Bersih", "${Calculators.formatYen(sim.sisaGajiBersihYen)} / bln")
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Slate200)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SectionHeading("Komponen Biaya (Kurs ¥1 = Rp ${sim.kursJpyIdr})")
                    sim.komponenBilling.forEach { item ->
                        InfoKeyValueRow(item.label, Calculators.formatRupiah(item.nominal))
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Slate200)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SectionHeading(if (skema == "DANA_MANDIRI") "Jadwal Termin Mandiri" else "Jadwal Potong Gaji di Jepang")
                    if (skema == "DANA_MANDIRI") {
                        sim.jadwalTermin.forEach { row ->
                            InfoKeyValueRow("${row.labelTermin} (${row.persentase}%)", Calculators.formatRupiah(row.nominal))
                        }
                    } else {
                        sim.rincianCicilanJepang.forEach { row ->
                            InfoKeyValueRow(
                                "Bulan ke-${row.bulanKe}",
                                "${Calculators.formatRupiah(row.angsuranIdr)} • Sisa ${Calculators.formatRupiah(row.sisaTalanganIdr)}"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminDocMitraTab(
    snapshot: SimantapSnapshot,
    viewModel: SimantapViewModel
) {
    var mode by remember { mutableStateOf("QUEUE") } // QUEUE | DIR
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = mode == "QUEUE",
                onClick = { mode = "QUEUE" },
                label = { Text("Antrean Approval (${snapshot.mitraSubmissions.size})") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Navy900, selectedLabelColor = Color.White)
            )
            FilterChip(
                selected = mode == "DIR",
                onClick = { mode = "DIR" },
                label = { Text("Mitra Terdaftar (${snapshot.mitraOrgs.size})") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Navy900, selectedLabelColor = Color.White)
            )
        }

        if (mode == "QUEUE") {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(snapshot.mitraSubmissions, key = { it.id }) { sub ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Slate200)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(sub.submissionType.replace('_', ' '), style = MaterialTheme.typography.labelSmall, color = Indigo600)
                                StatusPill(sub.status.replace('_', ' '))
                            }
                            Text(sub.targetTitle, style = MaterialTheme.typography.titleMedium, color = Navy900)
                            Text("${sub.mitraName} • ${sub.submittedAt}", style = MaterialTheme.typography.bodySmall, color = Slate600)
                            if (sub.detailRingkas.isNotBlank()) {
                                Text(sub.detailRingkas, style = MaterialTheme.typography.bodySmall, color = Slate500)
                            }
                            if (sub.catatanApproval.isNotBlank()) {
                                Text("Catatan: ${sub.catatanApproval}", style = MaterialTheme.typography.labelSmall, color = Amber600)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { viewModel.reviewSubmission(sub.id, "DISETUJUI", "Diverifikasi & disetujui Admin Doc.") },
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Emerald600)
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = null)
                                    Spacer(Modifier.width(4.dp))
                                    Text("Setujui")
                                }
                                OutlinedButton(
                                    onClick = { viewModel.reviewSubmission(sub.id, "PERLU_REVISI", "Mohon lengkapi berkas pendukung.") },
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text("Revisi")
                                }
                                OutlinedButton(
                                    onClick = { viewModel.reviewSubmission(sub.id, "DITOLAK", "Belum memenuhi kriteria job.") },
                                    modifier = Modifier.height(48.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Rose600)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Tolak")
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(snapshot.mitraOrgs, key = { it.id }) { org ->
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
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Default.Apartment, contentDescription = null, tint = Indigo600)
                                    Spacer(Modifier.width(8.dp))
                                    Text(org.name, style = MaterialTheme.typography.titleSmall, color = Navy900)
                                }
                                StatusPill(org.status)
                            }
                            InfoKeyValueRow("PIC / Kota", "${org.picName.ifBlank { "-" }} • ${org.kota.ifBlank { "-" }}")
                            InfoKeyValueRow("Email / Telp", "${org.email} • ${org.phone}")
                            InfoKeyValueRow("Kuota / Binaan", "${org.totalSiswaBinaan} / ${org.kuotaSiswa} siswa")
                        }
                    }
                }
            }
        }
    }
}
