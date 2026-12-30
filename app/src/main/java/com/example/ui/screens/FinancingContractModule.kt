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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import com.example.data.model.SimantapSnapshot
import com.example.data.model.SuratPerjanjian
import com.example.ui.SimantapViewModel
import com.example.ui.components.InfoKeyValueRow
import com.example.ui.components.ProgressMetricBar
import com.example.ui.components.StatusPill
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Navy900
import com.example.ui.theme.Rose600
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600

@Composable
fun FinancingContractTab(
    snapshot: SimantapSnapshot,
    selectedStudentId: String,
    language: AppLanguage,
    isAdmin: Boolean,
    viewModel: SimantapViewModel
) {
    var mode by remember { mutableStateOf("DANA") } // DANA | KONTRAK
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = mode == "DANA",
                onClick = { mode = "DANA" },
                label = { Text("Dana Talang LPK") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Navy900, selectedLabelColor = Color.White)
            )
            FilterChip(
                selected = mode == "KONTRAK",
                onClick = { mode = "KONTRAK" },
                label = { Text("Surat Perjanjian") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Navy900, selectedLabelColor = Color.White)
            )
        }
        if (mode == "DANA") {
            TrainingFinancingContent(snapshot, selectedStudentId, language, isAdmin, viewModel)
        } else {
            ContractsContent(snapshot, selectedStudentId, isAdmin, viewModel)
        }
    }
}

@Composable
private fun TrainingFinancingContent(
    snapshot: SimantapSnapshot,
    selectedStudentId: String,
    language: AppLanguage,
    isAdmin: Boolean,
    viewModel: SimantapViewModel
) {
    val student = snapshot.students.firstOrNull { it.id == selectedStudentId } ?: snapshot.students.first()
    var pkgId by remember { mutableStateOf(Calculators.TRAINING_PACKAGES_LPK.first().id) }
    var schemeId by remember { mutableStateOf(Calculators.PAYMENT_SCHEMES_LPK[1].id) }
    var penjamin by remember { mutableStateOf(student.namaAyah) }
    var pekerjaan by remember { mutableStateOf(student.pekerjaanAyah.ifBlank { "Wiraswasta" }) }

    val calc = remember(pkgId, schemeId) { Calculators.calculateTrainingFinancing(pkgId, schemeId) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Slate200)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Simulasi Biaya Pelatihan LPK", style = MaterialTheme.typography.titleMedium, color = Navy900)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Calculators.TRAINING_PACKAGES_LPK.forEach { p ->
                            FilterChip(
                                selected = pkgId == p.id,
                                onClick = { pkgId = p.id },
                                label = { Text(p.kategori, maxLines = 1) }
                            )
                        }
                    }
                    Text(calc.packageInfo.namaPaket, style = MaterialTheme.typography.labelMedium, color = Indigo600)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Calculators.PAYMENT_SCHEMES_LPK.forEach { sc ->
                            FilterChip(
                                selected = schemeId == sc.id,
                                onClick = { schemeId = sc.id },
                                label = { Text(sc.shortLabel, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Navy900, selectedLabelColor = Color.White)
                            )
                        }
                    }
                    HorizontalDivider(color = Slate200)
                    InfoKeyValueRow("Biaya Standar", Calculators.formatRupiah(calc.biayaTotal))
                    InfoKeyValueRow("Uang Muka (DP)", Calculators.formatRupiah(calc.uangMukaDp))
                    InfoKeyValueRow("Bunga (${calc.persentaseBunga}%)", Calculators.formatRupiah(calc.nominalBunga))
                    InfoKeyValueRow("Total Cicilan", Calculators.formatRupiah(calc.totalKewajibanCicilan))
                    InfoKeyValueRow(
                        "Angsuran / Bulan",
                        if (calc.tenorBulan > 0) "${Calculators.formatRupiah(calc.angsuranPerBulan)} (${calc.tenorBulan}x)" else "Lunas di Awal"
                    )

                    if (calc.jadwalTermin.isNotEmpty()) {
                        HorizontalDivider(color = Slate200)
                        Text("Jadwal Termin", style = MaterialTheme.typography.labelMedium, color = Navy900)
                        calc.jadwalTermin.forEach { t ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(t.labelTermin, style = MaterialTheme.typography.bodySmall, color = Slate600)
                                Text(Calculators.formatRupiah(t.nominal), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = Navy900)
                            }
                        }
                    }

                    OutlinedTextField(value = penjamin, onValueChange = { penjamin = it }, label = { Text("Nama Penjamin (Orang Tua/Wali)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = pekerjaan, onValueChange = { pekerjaan = it }, label = { Text("Pekerjaan Penjamin") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            viewModel.createFinancingApp(student, pkgId, schemeId, penjamin, pekerjaan, student.noHp)
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_financing_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Navy900)
                    ) {
                        Text("Ajukan Dukungan Dana (${student.namaPanggilan.ifBlank { student.namaLengkap }})")
                    }
                }
            }
        }

        item {
            Text("Daftar Pengajuan & Hirarki Approval (4 Tahap)", style = MaterialTheme.typography.titleMedium, color = Navy900)
        }

        items(snapshot.financingRecords, key = { it.id }) { rec ->
            val info = Calculators.getApprovalStageInfo(rec.statusPersetujuan, language)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Slate200)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(rec.namaSiswa, style = MaterialTheme.typography.titleSmall, color = Navy900)
                            Text("${rec.id} • Penjamin: ${rec.namaPenjamin}", style = MaterialTheme.typography.bodySmall, color = Slate500)
                        }
                        StatusPill(label = rec.statusPersetujuan)
                    }
                    ProgressMetricBar(info.badgeLabel, info.nextActor, info.progressFraction, if (rec.statusPersetujuan == "DISETUJUI") Emerald600 else Indigo600)
                    InfoKeyValueRow("Total / DP", "${Calculators.formatRupiah(rec.biayaTotal)} / ${Calculators.formatRupiah(rec.uangMukaDp)}")
                    InfoKeyValueRow("Angsuran", if (rec.tenorBulan > 0) "${Calculators.formatRupiah(rec.angsuranPerBulan)} x ${rec.tenorBulan} bln" else "Lunas")
                    if (isAdmin && rec.statusPersetujuan != "DISETUJUI" && rec.statusPersetujuan != "DITOLAK") {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { viewModel.advanceFinancing(rec.id, true, "Disetujui ke tahap berikutnya.") },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Emerald600)
                            ) { Text("Setujui Tahap") }
                            OutlinedButton(
                                onClick = { viewModel.advanceFinancing(rec.id, false, "Ditolak untuk revisi dokumen.") },
                                modifier = Modifier.weight(1f)
                            ) { Text("Tolak", color = Rose600) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContractsContent(
    snapshot: SimantapSnapshot,
    selectedStudentId: String,
    isAdmin: Boolean,
    viewModel: SimantapViewModel
) {
    val student = snapshot.students.firstOrNull { it.id == selectedStudentId } ?: snapshot.students.first()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedButton(
                onClick = {
                    val count = snapshot.contractRecords.size + 88
                    viewModel.saveContract(
                        SuratPerjanjian(
                            id = "KONTRAK-${System.currentTimeMillis() % 10000}",
                            siswaId = student.id,
                            nomorSurat = "$count/SPKP/IJEF-CORP/XII/2026",
                            tanggalSurat = "2026-12-30",
                            pihakKeduaNama = student.namaLengkap,
                            pihakKeduaKtp = student.noKtp,
                            pihakKeduaAlamat = student.alamatDomisili,
                            pihakKeduaNoHp = student.noHp,
                            pihakKeduaEmail = student.email,
                            penjaminNama = student.namaAyah.ifBlank { "Orang Tua / Wali" },
                            statusPersetujuan = "DRAFT"
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Buat Draft Kontrak Baru (${student.namaPanggilan.ifBlank { student.namaLengkap }})") }
        }
        items(snapshot.contractRecords, key = { it.id }) { c ->
            Card(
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
                            Text(c.nomorSurat, style = MaterialTheme.typography.titleSmall, color = Navy900)
                            Text(c.pihakKeduaNama, style = MaterialTheme.typography.bodySmall, color = Slate500)
                        }
                        StatusPill(label = c.statusPersetujuan)
                    }
                    InfoKeyValueRow("Pihak Pertama", c.pihakPertamaNama)
                    InfoKeyValueRow("Penjamin", c.penjaminNama)
                    InfoKeyValueRow("Program", c.programPelatihan)
                    InfoKeyValueRow("Durasi", "${c.durasiPelatihanBulan} Bulan")
                    HorizontalDivider(color = Slate200)
                    c.pasalList.forEach { p ->
                        Text(p.judul, style = MaterialTheme.typography.labelMedium, color = Navy900)
                        Text(p.isi, style = MaterialTheme.typography.bodySmall, color = Slate600)
                    }
                    if (c.statusPersetujuan != "SAH") {
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = {
                                val next = if (c.statusPersetujuan == "DRAFT") "DITANDATANGANI"
                                else if (isAdmin) "SAH" else "DITANDATANGANI"
                                viewModel.saveContract(c.copy(statusPersetujuan = next))
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald600)
                        ) {
                            Text(
                                if (c.statusPersetujuan == "DRAFT") "Tandatangani Kontrak"
                                else "Sahkan Kontrak (Final Legal)"
                            )
                        }
                    }
                }
            }
        }
    }
}
