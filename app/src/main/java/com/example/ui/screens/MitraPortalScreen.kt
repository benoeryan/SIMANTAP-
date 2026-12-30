package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import com.example.data.model.SimantapSnapshot
import com.example.data.model.UserProfile
import com.example.ui.SimantapViewModel
import com.example.ui.components.EmptyStatePanel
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
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600

@Composable
fun MitraDashboardTab(
    snapshot: SimantapSnapshot,
    user: UserProfile,
    selectedStudentId: String,
    viewModel: SimantapViewModel
) {
    val mySubs = remember(snapshot.mitraSubmissions, user) {
        if (user.isSuperAdmin) snapshot.mitraSubmissions
        else snapshot.mitraSubmissions.filter {
            it.mitraId == user.mitraId || it.mitraName.equals(user.namaMitra, true)
        }
    }
    val student = snapshot.students.firstOrNull { it.id == selectedStudentId } ?: snapshot.students.first()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricCard(
                    title = "Total Pengajuan",
                    value = mySubs.size.toString(),
                    subtitle = user.namaMitra ?: "Mitra LPK",
                    icon = Icons.Default.AssignmentTurnedIn,
                    accent = Indigo600,
                    accentBg = Indigo100,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricCard(
                    title = "Menunggu",
                    value = mySubs.count { it.status == "MENUNGGU_APPROVAL" }.toString(),
                    subtitle = "Review Admin Doc",
                    icon = Icons.Default.HourglassTop,
                    accent = Amber600,
                    accentBg = Amber100,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricCard(
                    title = "Disetujui",
                    value = mySubs.count { it.status == "DISETUJUI" }.toString(),
                    subtitle = "Siap berangkat",
                    icon = Icons.Default.GroupAdd,
                    accent = Emerald600,
                    accentBg = Emerald100,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricCard(
                    title = "Job Aktif",
                    value = snapshot.jobs.size.toString(),
                    subtitle = "Siap nominasi",
                    icon = Icons.Default.WorkOutline,
                    accent = Indigo600,
                    accentBg = Indigo100,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            SectionHeading("Nominasikan Siswa ke Job Jepang")
            StudentSelectorStrip(
                students = snapshot.students,
                selectedStudentId = student.id,
                onSelect = viewModel::selectStudent
            )
        }

        items(snapshot.jobs.take(5), key = { it.id }) { job ->
            JobPostingCard(
                job = job,
                actionLabel = "Nominasikan ${student.namaPanggilan.ifBlank { student.namaLengkap.substringBefore(" ") }}",
                onAction = {
                    viewModel.applyJob(job, student, viaMitra = true, note = "Rekomendasi resmi dari ${user.namaMitra ?: "Mitra LPK"}")
                }
            )
        }
    }
}

@Composable
fun MitraSubmitStudentTab(viewModel: SimantapViewModel) {
    var nama by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var bidang by remember { mutableStateOf("Kaigo (Perawat Lansia)") }
    var level by remember { mutableStateOf("JLPT N4 / JFT-A2") }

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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeading("Daftarkan Kandidat Siswa Mitra")
                    Text(
                        text = "Data akan masuk ke antrean approval Admin Doc LPK IJEF CORP.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500
                    )
                    OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama Lengkap") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email Kandidat") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("No. WhatsApp") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = bidang, onValueChange = { bidang = it }, label = { Text("Bidang Kerja Minat") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = level, onValueChange = { level = it }, label = { Text("Level Bahasa Jepang") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = {
                            if (nama.isNotBlank() && email.isNotBlank()) {
                                viewModel.submitMitraStudent(nama, email, phone, bidang, level)
                                nama = ""; email = ""; phone = ""
                            } else {
                                viewModel.showMessage("Nama lengkap dan email wajib diisi.")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("mitra_submit_student_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Navy900)
                    ) {
                        Text("Kirim ke Admin Doc")
                    }
                }
            }
        }
    }
}

@Composable
fun MitraSubmitJobTab(viewModel: SimantapViewModel) {
    var kode by remember { mutableStateOf("") }
    var judul by remember { mutableStateOf("") }
    var perusahaan by remember { mutableStateOf("") }
    var prefektur by remember { mutableStateOf("Tokyo") }
    var gajiStr by remember { mutableStateOf("205000") }
    var kuotaStr by remember { mutableStateOf("4") }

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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeading("Kirim Job Order Jepang")
                    OutlinedTextField(value = kode, onValueChange = { kode = it }, label = { Text("Kode Job (opsional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = judul, onValueChange = { judul = it }, label = { Text("Judul Pekerjaan") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = perusahaan, onValueChange = { perusahaan = it }, label = { Text("Nama Perusahaan Jepang") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = prefektur, onValueChange = { prefektur = it }, label = { Text("Lokasi Prefektur") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = gajiStr, onValueChange = { gajiStr = it }, label = { Text("Gaji (JPY/bln)") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = kuotaStr, onValueChange = { kuotaStr = it }, label = { Text("Kuota") }, singleLine = true, modifier = Modifier.weight(0.6f))
                    }
                    Button(
                        onClick = {
                            if (judul.isNotBlank() && perusahaan.isNotBlank()) {
                                viewModel.submitMitraJob(
                                    kode,
                                    judul,
                                    perusahaan,
                                    prefektur,
                                    gajiStr.toIntOrNull() ?: 200000,
                                    kuotaStr.toIntOrNull() ?: 2
                                )
                                kode = ""; judul = ""; perusahaan = ""
                            } else {
                                viewModel.showMessage("Judul pekerjaan dan perusahaan wajib diisi.")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("mitra_submit_job_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Navy900)
                    ) {
                        Text("Ajukan Job Order")
                    }
                }
            }
        }
    }
}

@Composable
fun MitraTrackerTab(
    snapshot: SimantapSnapshot,
    user: UserProfile
) {
    val items = remember(snapshot.mitraSubmissions, user) {
        if (user.isSuperAdmin) snapshot.mitraSubmissions
        else snapshot.mitraSubmissions.filter {
            it.mitraId == user.mitraId || it.mitraName.equals(user.namaMitra, true)
        }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (items.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Default.AssignmentTurnedIn,
                    title = "Belum ada pengajuan",
                    subtitle = "Daftarkan siswa atau job order untuk melacak approval."
                )
            }
        } else {
            items(items, key = { it.id }) { sub ->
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
                            Text(sub.submissionType.replace('_', ' '), style = MaterialTheme.typography.labelSmall, color = Indigo600)
                            StatusPill(sub.status.replace('_', ' '))
                        }
                        Text(sub.targetTitle, style = MaterialTheme.typography.titleSmall, color = Navy900)
                        Text(sub.detailRingkas, style = MaterialTheme.typography.bodySmall, color = Slate600)
                        Text("Diajukan: ${sub.submittedAt}", style = MaterialTheme.typography.labelSmall, color = Slate500)
                        if (sub.catatanApproval.isNotBlank()) {
                            Text("Admin Doc: ${sub.catatanApproval}", style = MaterialTheme.typography.labelSmall, color = Amber600)
                        }
                    }
                }
            }
        }
    }
}
