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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.SimantapSnapshot
import com.example.data.seed.DISC_QUESTIONS
import com.example.data.seed.PSIKOTES_QUESTIONS
import com.example.ui.SimantapViewModel
import com.example.ui.components.ProgressMetricBar
import com.example.ui.components.StatusPill
import com.example.ui.components.StudentSelectorStrip
import com.example.ui.theme.Amber600
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Navy900
import com.example.ui.theme.Rose600
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Violet600

@Composable
fun AssessmentModuleTab(
    snapshot: SimantapSnapshot,
    selectedStudentId: String,
    showStudentPicker: Boolean,
    viewModel: SimantapViewModel
) {
    val student = snapshot.students.firstOrNull { it.id == selectedStudentId } ?: snapshot.students.first()
    var mode by remember { mutableStateOf("DISC") } // DISC | PSIKOTES

    Column(modifier = Modifier.fillMaxSize()) {
        if (showStudentPicker) {
            StudentSelectorStrip(
                students = snapshot.students,
                selectedStudentId = student.id,
                onSelect = viewModel::selectStudent
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = mode == "DISC",
                onClick = { mode = "DISC" },
                label = { Text("Asesmen DISC (24 Set)") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Navy900, selectedLabelColor = Color.White),
                modifier = Modifier.testTag("assessment_tab_disc")
            )
            FilterChip(
                selected = mode == "PSIKOTES",
                onClick = { mode = "PSIKOTES" },
                label = { Text("Psikotes (50 Soal)") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Navy900, selectedLabelColor = Color.White),
                modifier = Modifier.testTag("assessment_tab_psikotes")
            )
        }

        if (mode == "DISC") {
            DiscSection(snapshot = snapshot, siswaId = student.id, namaSiswa = student.namaLengkap, viewModel = viewModel)
        } else {
            PsikotesSection(snapshot = snapshot, siswaId = student.id, namaSiswa = student.namaLengkap, viewModel = viewModel)
        }
    }
}

@Composable
private fun DiscSection(
    snapshot: SimantapSnapshot,
    siswaId: String,
    namaSiswa: String,
    viewModel: SimantapViewModel
) {
    val saved = snapshot.discRecords[siswaId]
    var takingQuiz by remember { mutableStateOf(false) }
    val selections = remember(siswaId) { mutableStateMapOf<Int, String>() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!takingQuiz) {
            item {
                Card(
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
                                Text("Profil Kepribadian DISC", style = MaterialTheme.typography.titleMedium, color = Navy900)
                                Text(namaSiswa, style = MaterialTheme.typography.bodySmall, color = Slate500)
                            }
                            if (saved != null) StatusPill(label = saved.dominantType)
                        }

                        if (saved != null) {
                            val total = (saved.scoreD + saved.scoreI + saved.scoreS + saved.scoreC).coerceAtLeast(1).toFloat()
                            ProgressMetricBar("D — Dominance", "${saved.scoreD}", saved.scoreD / total, Rose600)
                            ProgressMetricBar("I — Influence", "${saved.scoreI}", saved.scoreI / total, Amber600)
                            ProgressMetricBar("S — Steadiness", "${saved.scoreS}", saved.scoreS / total, Emerald600)
                            ProgressMetricBar("C — Compliance", "${saved.scoreC}", saved.scoreC / total, Indigo600)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(saved.description, style = MaterialTheme.typography.bodySmall, color = Slate600)
                            if (saved.recommendedRoles.isNotEmpty()) {
                                Text(
                                    "Rekomendasi Bidang: ${saved.recommendedRoles.joinToString(", ")}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Navy900
                                )
                            }
                        } else {
                            Text(
                                "Belum ada hasil DISC untuk siswa ini. Mulai tes 24 set pernyataan di bawah.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500
                            )
                        }

                        Button(
                            onClick = { takingQuiz = true },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("start_disc_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = Navy900)
                        ) {
                            Text(if (saved == null) "Mulai Asesmen DISC" else "Ulangi Asesmen DISC")
                        }
                    }
                }
            }
        } else {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Terjawab: ${selections.size}/${DISC_QUESTIONS.size}", style = MaterialTheme.typography.titleSmall, color = Navy900)
                    OutlinedButton(onClick = { takingQuiz = false }) { Text("Batal") }
                }
            }
            items(DISC_QUESTIONS, key = { it.setNumber }) { qSet ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Slate200)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Set #${qSet.setNumber} — Paling sesuai (Most)", style = MaterialTheme.typography.labelMedium, color = Navy900)
                        qSet.choices.forEach { ch ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selections[qSet.setNumber] = ch.id }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selections[qSet.setNumber] == ch.id,
                                    onClick = { selections[qSet.setNumber] = ch.id }
                                )
                                Text(ch.text, style = MaterialTheme.typography.bodySmall, color = Slate600)
                            }
                        }
                    }
                }
            }
            item {
                Button(
                    onClick = {
                        viewModel.submitDisc(siswaId, namaSiswa, selections.toMap())
                        takingQuiz = false
                    },
                    enabled = selections.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald600)
                ) {
                    Text("Hitung & Simpan Skor DISC")
                }
            }
        }
    }
}

@Composable
private fun PsikotesSection(
    snapshot: SimantapSnapshot,
    siswaId: String,
    namaSiswa: String,
    viewModel: SimantapViewModel
) {
    val saved = snapshot.psikotesRecords[siswaId]
    var takingQuiz by remember { mutableStateOf(false) }
    var page by remember { mutableIntStateOf(0) }
    val answers = remember(siswaId) { mutableStateMapOf<Int, String>() }
    val pageSize = 10
    val totalPages = (PSIKOTES_QUESTIONS.size + pageSize - 1) / pageSize

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!takingQuiz) {
            item {
                Card(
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
                                Text("Hasil Psikotes 50 Soal", style = MaterialTheme.typography.titleMedium, color = Navy900)
                                Text(namaSiswa, style = MaterialTheme.typography.bodySmall, color = Slate500)
                            }
                            if (saved != null) StatusPill(label = saved.statusKelulusan)
                        }
                        if (saved != null) {
                            Text(
                                "${saved.totalCorrect}/${saved.totalQuestions} (${saved.scorePercentage}%)",
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (saved.statusKelulusan == "LULUS") Emerald600 else Rose600
                            )
                            ProgressMetricBar("Analogi Kata", "${saved.analogiKata}/15", saved.analogiKata / 15f, Indigo600)
                            ProgressMetricBar("Logika Matematika", "${saved.logikaMatematika}/15", saved.logikaMatematika / 15f, Violet600)
                            ProgressMetricBar("Penalaran Verbal", "${saved.penalaranVerbal}/10", saved.penalaranVerbal / 10f, Amber600)
                            ProgressMetricBar("Penalaran Spasial", "${saved.penalaranSpasial}/10", saved.penalaranSpasial / 10f, Emerald600)
                        } else {
                            Text(
                                "Ambang kelulusan ≥ 30 benar dari 50 soal. Kategori: Analogi Kata, Logika Matematika, Penalaran Verbal, Spasial.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate500
                            )
                        }
                        Button(
                            onClick = {
                                page = 0
                                takingQuiz = true
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("start_psikotes_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = Navy900)
                        ) {
                            Text(if (saved == null) "Mulai Psikotes 50 Soal" else "Ulangi Psikotes")
                        }
                    }
                }
            }
        } else {
            val slice = PSIKOTES_QUESTIONS.drop(page * pageSize).take(pageSize)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Hal ${page + 1}/$totalPages • Terjawab ${answers.size}/50", style = MaterialTheme.typography.titleSmall, color = Navy900)
                    OutlinedButton(onClick = { takingQuiz = false }) { Text("Tutup") }
                }
            }
            items(slice, key = { it.id }) { q ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Slate200)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(shape = RoundedCornerShape(6.dp), color = Indigo600.copy(alpha = 0.1f)) {
                            Text(
                                "${q.id}. ${q.category}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Indigo600,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(q.question, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = Navy900)
                        q.options.forEach { opt ->
                            val selected = answers[q.id] == opt.key
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { answers[q.id] = opt.key }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = selected, onClick = { answers[q.id] = opt.key })
                                Text("${opt.key}. ${opt.text}", style = MaterialTheme.typography.bodySmall, color = Slate600)
                            }
                        }
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { if (page > 0) page-- },
                        enabled = page > 0,
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Sebelumnya") }
                    if (page < totalPages - 1) {
                        Button(
                            onClick = { page++ },
                            modifier = Modifier.weight(1f).height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Navy900)
                        ) { Text("Berikutnya") }
                    } else {
                        Button(
                            onClick = {
                                viewModel.submitPsikotes(siswaId, namaSiswa, answers.toMap())
                                takingQuiz = false
                            },
                            modifier = Modifier.weight(1f).height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald600)
                        ) { Text("Kirim & Nilai") }
                    }
                }
            }
        }
    }
}
