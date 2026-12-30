package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.model.CalonSiswa
import com.example.data.model.HasilKesehatan
import com.example.data.model.SimantapSnapshot
import com.example.data.model.StudentDocuments
import com.example.ui.SimantapViewModel
import com.example.ui.components.ClickableCard
import com.example.ui.components.InfoKeyValueRow
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.ProgressMetricBar
import com.example.ui.components.StatusPill
import com.example.ui.components.StudentSelectorStrip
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminSiswaMasterTab(
    snapshot: SimantapSnapshot,
    language: AppLanguage,
    onSelectStudent: (String) -> Unit,
    onSaveStudent: (CalonSiswa) -> Unit,
    showAddSheet: Boolean,
    onDismissAddSheet: () -> Unit,
    onJumpTab: ((Int) -> Unit)? = null
) {
    val ja = language == AppLanguage.JA
    var query by remember { mutableStateOf("") }
    var filterCat by remember { mutableStateOf("ALL") }
    var inspected by remember { mutableStateOf<CalonSiswa?>(null) }

    val filtered = remember(snapshot.students, query, filterCat) {
        snapshot.students.filter { s ->
            val matchQ = query.isBlank() ||
                s.namaLengkap.contains(query, ignoreCase = true) ||
                s.email.contains(query, ignoreCase = true) ||
                s.id.contains(query, ignoreCase = true)
            val matchC = when (filterCat) {
                "IJEF" -> s.kategoriKandidat.contains("IJEF") && !s.kategoriKandidat.contains("NON IJEF")
                "NON" -> s.kategoriKandidat.contains("NON IJEF")
                "MATCH" -> s.kategoriKandidat.contains("MATCHING")
                else -> true
            }
            matchQ && matchC
        }
    }

    val fitCount = snapshot.healthRecords.values.count { it.statusFit == "FIT" }
    val passPsiCount = snapshot.psikotesRecords.values.count { it.statusKelulusan == "LULUS" }
    val approvedFin = snapshot.financingRecords.count { it.statusPersetujuan == "DISETUJUI" }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isTablet = maxWidth >= 600.dp
        val isWideTablet = maxWidth >= 720.dp
        val gridPad = if (isTablet) 24.dp else 16.dp
        val chunkedStudents = remember(filtered, isTablet) {
            if (isTablet) filtered.chunked(2) else filtered.map { listOf(it) }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(gridPad),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isWideTablet) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        KpiMetricCard(
                            title = if (ja) "総生徒数" else "Total Siswa",
                            value = "${snapshot.students.size}",
                            subtitle = if (ja) "登録済" else "Database Aktif",
                            icon = Icons.Default.People,
                            accent = Indigo600,
                            accentBg = Indigo100,
                            modifier = Modifier.weight(1f)
                        )
                        KpiMetricCard(
                            title = if (ja) "健康 FIT" else "MCU FIT",
                            value = "$fitCount",
                            subtitle = "Fit To Work",
                            icon = Icons.Default.HealthAndSafety,
                            accent = Emerald600,
                            accentBg = Emerald100,
                            modifier = Modifier.weight(1f)
                        )
                        KpiMetricCard(
                            title = if (ja) "心理テスト合格" else "Lulus Psikotes",
                            value = "$passPsiCount",
                            subtitle = "Skor ≥ 30/50",
                            icon = Icons.Default.Psychology,
                            accent = Amber600,
                            accentBg = Amber100,
                            modifier = Modifier.weight(1f)
                        )
                        KpiMetricCard(
                            title = if (ja) "資金承認済" else "Dana Disetujui",
                            value = "$approvedFin",
                            subtitle = "Final GM",
                            icon = Icons.Default.Verified,
                            accent = Emerald600,
                            accentBg = Emerald100,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KpiMetricCard(
                            title = if (ja) "総生徒数" else "Total Siswa",
                            value = "${snapshot.students.size}",
                            subtitle = if (ja) "登録済" else "Database Aktif",
                            icon = Icons.Default.People,
                            accent = Indigo600,
                            accentBg = Indigo100,
                            modifier = Modifier.weight(1f)
                        )
                        KpiMetricCard(
                            title = if (ja) "健康 FIT" else "MCU FIT",
                            value = "$fitCount",
                            subtitle = "Fit To Work",
                            icon = Icons.Default.HealthAndSafety,
                            accent = Emerald600,
                            accentBg = Emerald100,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        KpiMetricCard(
                            title = if (ja) "心理テスト合格" else "Lulus Psikotes",
                            value = "$passPsiCount",
                            subtitle = "Skor ≥ 30/50",
                            icon = Icons.Default.Psychology,
                            accent = Amber600,
                            accentBg = Amber100,
                            modifier = Modifier.weight(1f)
                        )
                        KpiMetricCard(
                            title = if (ja) "資金承認済" else "Dana Disetujui",
                            value = "$approvedFin",
                            subtitle = "Final GM",
                            icon = Icons.Default.Verified,
                            accent = Emerald600,
                            accentBg = Emerald100,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(if (ja) "生徒名・ID・メールで検索" else "Cari nama, ID, atau email siswa...") },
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
                    modifier = Modifier.fillMaxWidth().testTag("student_search_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("ALL" to "Semua", "IJEF" to "IJEF", "NON" to "Non-IJEF", "MATCH" to "Matching").forEach { (k, lbl) ->
                        FilterChip(
                            selected = filterCat == k,
                            onClick = { filterCat = k },
                            label = { Text(lbl) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Navy900,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            items(chunkedStudents, key = { row -> row.joinToString("-") { it.id } }) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { student ->
                        val mcu = snapshot.healthRecords[student.id]?.statusFit ?: "BELUM"
                        val psi = snapshot.psikotesRecords[student.id]?.statusKelulusan ?: "BELUM"
                        val docFrac = student.dokumen.completedCount().toFloat() / student.dokumen.totalCount().toFloat()
                        Box(modifier = Modifier.weight(1f)) {
                            ClickableCard(onClick = {
                                onSelectStudent(student.id)
                                inspected = student
                            }) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            InitialsAvatar(name = student.namaLengkap, sizeDp = 42)
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    student.namaLengkap,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Navy900
                                                )
                                                Text(
                                                    student.email,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Indigo600
                                                )
                                                Text(
                                                    student.kategoriKandidat,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Slate500
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        StatusPill(label = mcu)
                                    }
                                    ProgressMetricBar(
                                        label = if (ja) "提出書類 (${student.dokumen.completedCount()}/${student.dokumen.totalCount()})" else "Kelengkapan Berkas (${student.dokumen.completedCount()}/${student.dokumen.totalCount()})",
                                        valueText = "${(docFrac * 100).toInt()}%",
                                        fraction = docFrac,
                                        color = if (docFrac >= 0.7f) Emerald600 else Indigo600
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusPill(label = "Psikotes: $psi")
                                        StatusPill(label = student.jenisKelamin)
                                        StatusPill(label = student.statusPendaftaran)
                                    }
                                }
                            }
                        }
                    }
                    if (isTablet && rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }

    inspected?.let { s ->
        ModalBottomSheet(onDismissRequest = { inspected = null }, containerColor = Color.White) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(s.namaLengkap, style = MaterialTheme.typography.titleLarge, color = Navy900)
                StatusPill(label = s.statusPendaftaran)
                Spacer(modifier = Modifier.height(4.dp))
                InfoKeyValueRow("ID Siswa", s.id)
                InfoKeyValueRow("Email", s.email)
                InfoKeyValueRow("No. HP", s.noHp)
                InfoKeyValueRow("Kategori", s.kategoriKandidat)
                InfoKeyValueRow("TTL", "${s.tempatLahir}, ${s.tanggalLahir}")
                InfoKeyValueRow("Alamat", s.alamatDomisili)
                InfoKeyValueRow("Ayah / Ibu", "${s.namaAyah.ifBlank { "-" }} / ${s.namaIbu.ifBlank { "-" }}")
                if (onJumpTab != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Buka Cepat:", style = MaterialTheme.typography.labelMedium, color = Slate600)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onSelectStudent(s.id); inspected = null; onJumpTab(1) },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text("MCU") }
                        OutlinedButton(
                            onClick = { onSelectStudent(s.id); inspected = null; onJumpTab(2) },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text("Asesmen") }
                        OutlinedButton(
                            onClick = { onSelectStudent(s.id); inspected = null; onJumpTab(3) },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text("Dana") }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            onSaveStudent(s.copy(statusPendaftaran = "Terverifikasi"))
                            inspected = null
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald600)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Verifikasi")
                    }
                    Button(
                        onClick = {
                            val updatedDocs = s.dokumen.copy(pasFoto = true, ktpSiswa = true, kartuKeluarga = true, ijazah = true, skck = true)
                            onSaveStudent(s.copy(dokumen = updatedDocs))
                            inspected = null
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Navy900)
                    ) {
                        Text("Lengkapi Berkas")
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        ModalBottomSheet(onDismissRequest = onDismissAddSheet, containerColor = Color.White) {
            var nama by remember { mutableStateOf("") }
            var email by remember { mutableStateOf("") }
            var hp by remember { mutableStateOf("") }
            var alamat by remember { mutableStateOf("") }
            var kategori by remember { mutableStateOf("SISWA IJEF - Offline") }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Tambah Calon Siswa Baru", style = MaterialTheme.typography.titleLarge, color = Navy900)
                OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama Lengkap") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = hp, onValueChange = { hp = it }, label = { Text("No. HP / WhatsApp") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = alamat, onValueChange = { alamat = it }, label = { Text("Kota / Alamat Domisili") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("SISWA IJEF - Offline", "SISWA IJEF - Online", "SISWA NON IJEF (New Comer)").forEach { cat ->
                        FilterChip(
                            selected = kategori == cat,
                            onClick = { kategori = cat },
                            label = { Text(cat.substringAfter("- ").removeSuffix(")"), maxLines = 1) }
                        )
                    }
                }
                Button(
                    onClick = {
                        if (nama.isNotBlank()) {
                            onSaveStudent(
                                CalonSiswa(
                                    id = "SISWA-${System.currentTimeMillis() % 100000}",
                                    namaLengkap = nama.trim(),
                                    namaPanggilan = nama.trim().substringBefore(" "),
                                    noHp = hp.ifBlank { "-" },
                                    email = email.ifBlank { "siswa@ijef.id" },
                                    alamatDomisili = alamat.ifBlank { "Bandung" },
                                    kategoriKandidat = kategori,
                                    statusPendaftaran = "Terdaftar",
                                    dokumen = StudentDocuments(ktpSiswa = true)
                                )
                            )
                            onDismissAddSheet()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Navy900)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Simpan Siswa")
                }
            }
        }
    }
}

@Composable
fun MedicalCheckupTab(
    snapshot: SimantapSnapshot,
    selectedStudentId: String,
    viewModel: SimantapViewModel
) {
    val student = snapshot.students.firstOrNull { it.id == selectedStudentId } ?: snapshot.students.first()
    val existing = snapshot.healthRecords[student.id]

    var heightStr by remember(student.id) { mutableStateOf((existing?.tinggiBadan ?: 170).toString()) }
    var weightStr by remember(student.id) { mutableStateOf((existing?.beratBadan ?: 62).toString()) }
    var bp by remember(student.id) { mutableStateOf(existing?.tekananDarah ?: "120/80") }
    var pulseStr by remember(student.id) { mutableStateOf((existing?.denyutNadi ?: 75).toString()) }
    var pushUpStr by remember(student.id) { mutableStateOf((existing?.tesPushUp ?: 30).toString()) }
    var sitUpStr by remember(student.id) { mutableStateOf((existing?.tesSitUp ?: 30).toString()) }
    var statusFit by remember(student.id) { mutableStateOf(existing?.statusFit ?: "PENDING") }
    var catatan by remember(student.id) { mutableStateOf(existing?.catatanDokter ?: "") }

    val h = heightStr.toIntOrNull() ?: 0
    val w = weightStr.toIntOrNull() ?: 0
    val bmi = Calculators.calculateBmi(h, w)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            StudentSelectorStrip(
                students = snapshot.students,
                selectedStudentId = student.id,
                onSelect = viewModel::selectStudent
            )
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Slate200)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Skrining MCU", style = MaterialTheme.typography.titleMedium, color = Navy900)
                            Text(student.namaLengkap, style = MaterialTheme.typography.bodySmall, color = Slate600)
                        }
                        StatusPill(label = statusFit)
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Indigo100.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Indeks BMI Otomatis", style = MaterialTheme.typography.labelMedium, color = Navy900)
                            Text(
                                text = "$bmi (${when { bmi in 18.5..24.9 -> "Ideal"; bmi < 18.5 -> "Kurang"; else -> "Berlebih" }})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Indigo600
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = heightStr, onValueChange = { heightStr = it }, label = { Text("Tinggi (cm)") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = weightStr, onValueChange = { weightStr = it }, label = { Text("Berat (kg)") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = bp, onValueChange = { bp = it }, label = { Text("Tekanan Darah") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = pulseStr, onValueChange = { pulseStr = it }, label = { Text("Nadi (bpm)") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = pushUpStr, onValueChange = { pushUpStr = it }, label = { Text("Push-Up/mnt") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = sitUpStr, onValueChange = { sitUpStr = it }, label = { Text("Sit-Up/mnt") }, singleLine = true, modifier = Modifier.weight(1f))
                    }

                    Text("Keputusan Klinis Dokter", style = MaterialTheme.typography.labelMedium, color = Navy900)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("FIT", "PENDING", "UNFIT").forEach { st ->
                            FilterChip(
                                selected = statusFit == st,
                                onClick = { statusFit = st },
                                label = { Text(st) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = when (st) {
                                        "FIT" -> Emerald600
                                        "UNFIT" -> Color(0xFFE11D48)
                                        else -> Amber600
                                    },
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = catatan,
                        onValueChange = { catatan = it },
                        label = { Text("Catatan Dokter & Lab (Rontgen/HBsAg/Urine)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            viewModel.saveHealth(
                                HasilKesehatan(
                                    id = existing?.id ?: "KES-${System.currentTimeMillis() % 10000}",
                                    siswaId = student.id,
                                    namaSiswa = student.namaLengkap,
                                    tinggiBadan = h,
                                    beratBadan = w,
                                    tekananDarah = bp,
                                    denyutNadi = pulseStr.toIntOrNull() ?: 74,
                                    tesPushUp = pushUpStr.toIntOrNull() ?: 0,
                                    tesSitUp = sitUpStr.toIntOrNull() ?: 0,
                                    statusFit = statusFit,
                                    catatanDokter = catatan
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_mcu_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Navy900)
                    ) {
                        Text("Simpan Hasil MCU")
                    }
                }
            }
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Slate200)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Indikator Lab & Anamnesis Standar Jepang", style = MaterialTheme.typography.titleSmall, color = Navy900)
                    InfoKeyValueRow("Rontgen Paru", existing?.hasilRontgenParu ?: "Normal / Jernih")
                    InfoKeyValueRow("HBsAg (Hep B)", existing?.hasilHbsAg ?: "Non-Reaktif (Bebas Hep B)")
                    InfoKeyValueRow("Tes Urine", existing?.hasilTesUrine ?: "Bebas Narkoba (Negatif)")
                    InfoKeyValueRow("Buta Warna", existing?.butaWarna ?: "Normal")
                    InfoKeyValueRow("Tato / Riwayat TBC", "${existing?.kepemilikanTato ?: "Tidak Ada"} • ${existing?.riwayatTbc ?: "Tidak Ada"}")
                    InfoKeyValueRow("Dokter Pemeriksa", existing?.evaluatorName ?: "dr. Hendra Kurniawan, Sp.Ok")
                }
            }
        }
    }
}
