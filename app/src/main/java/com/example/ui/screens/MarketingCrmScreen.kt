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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.SyncAlt
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import com.example.data.logic.Calculators
import com.example.data.model.CampaignItem
import com.example.data.model.MarketingLead
import com.example.data.model.SimantapSnapshot
import com.example.ui.SimantapViewModel
import com.example.ui.components.ClickableCard
import com.example.ui.components.InfoKeyValueRow
import com.example.ui.components.InitialsAvatar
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
import com.example.ui.theme.Violet100
import com.example.ui.theme.Violet600

@Composable
fun MarketingDashboardTab(snapshot: SimantapSnapshot) {
    val totalLeads = snapshot.leads.size
    val deals = snapshot.leads.count { it.statusLead == "DEAL_TERDAFTAR" }
    val integrated = snapshot.leads.count { it.integratedToAdmin1 }
    val closingRate = if (totalLeads > 0) (deals * 100) / totalLeads else 0
    val totalBooking = snapshot.leads.sumOf { it.nominalBookingFee }

    val stages = listOf(
        "LEAD_BARU" to "Lead Baru",
        "DIHUBUNGI" to "Dihubungi",
        "KONSULTASI_VISIT" to "Konsultasi / Visit",
        "DEAL_TERDAFTAR" to "Deal Terdaftar",
        "BATAL_REJECT" to "Batal / Reject"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricCard(
                    title = "Total Leads",
                    value = totalLeads.toString(),
                    subtitle = "${snapshot.campaigns.size} kampanye aktif",
                    icon = Icons.Default.People,
                    accent = Indigo600,
                    accentBg = Indigo100,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricCard(
                    title = "Closing Rate",
                    value = "$closingRate%",
                    subtitle = "$deals deal terdaftar",
                    icon = Icons.Default.TrendingUp,
                    accent = Emerald600,
                    accentBg = Emerald100,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricCard(
                    title = "Terintegrasi",
                    value = integrated.toString(),
                    subtitle = "Masuk Master Siswa",
                    icon = Icons.Default.SyncAlt,
                    accent = Violet600,
                    accentBg = Violet100,
                    modifier = Modifier.weight(1f)
                )
                KpiMetricCard(
                    title = "Booking Fee",
                    value = Calculators.formatRupiah(totalBooking).replace("Rp ", ""),
                    subtitle = "Akumulasi IDR",
                    icon = Icons.Default.Payments,
                    accent = Amber600,
                    accentBg = Amber100,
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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionHeading("Funnel Akuisisi Siswa")
                    stages.forEach { (key, label) ->
                        val count = snapshot.leads.count { it.statusLead == key }
                        val frac = if (totalLeads > 0) count.toFloat() / totalLeads else 0f
                        ProgressMetricBar(
                            label = label,
                            valueText = "$count lead",
                            fraction = frac,
                            color = when (key) {
                                "DEAL_TERDAFTAR" -> Emerald600
                                "KONSULTASI_VISIT" -> Violet600
                                "DIHUBUNGI" -> Amber600
                                "BATAL_REJECT" -> Slate500
                                else -> Indigo600
                            }
                        )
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
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeading("Ringkasan Tim Marketing")
                    snapshot.marketingStaff.forEach { staff ->
                        val pct = if (staff.targetBulanan > 0) staff.totalClosing.toFloat() / staff.targetBulanan else 0f
                        ProgressMetricBar(
                            label = "${staff.nama} (${staff.roleMarketing})",
                            valueText = "${staff.totalClosing}/${staff.targetBulanan}",
                            fraction = pct,
                            color = if (pct >= 0.8f) Emerald600 else Indigo600
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketingLeadsTab(
    snapshot: SimantapSnapshot,
    viewModel: SimantapViewModel
) {
    var statusFilter by remember { mutableStateOf("ALL") }
    var selectedLead by remember { mutableStateOf<MarketingLead?>(null) }
    var showAddLead by remember { mutableStateOf(false) }

    val filters = listOf("ALL", "LEAD_BARU", "DIHUBUNGI", "KONSULTASI_VISIT", "DEAL_TERDAFTAR", "BATAL_REJECT")
    val filtered = remember(snapshot.leads, statusFilter) {
        if (statusFilter == "ALL") snapshot.leads
        else snapshot.leads.filter { it.statusLead == statusFilter }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filters.forEach { f ->
                FilterChip(
                    selected = statusFilter == f,
                    onClick = { statusFilter = f },
                    label = { Text(if (f == "ALL") "Semua (${snapshot.leads.size})" else f.replace('_', ' ')) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Navy900, selectedLabelColor = Color.White)
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                OutlinedButton(
                    onClick = { showAddLead = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("add_lead_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Tambah Lead Baru")
                }
            }
            items(filtered, key = { it.id }) { lead ->
                ClickableCard(onClick = { selectedLead = lead }) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                InitialsAvatar(name = lead.namaLengkap, sizeDp = 38)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(lead.namaLengkap, style = MaterialTheme.typography.titleSmall, color = Navy900)
                                    Text(lead.email, style = MaterialTheme.typography.labelSmall, color = Indigo600)
                                }
                            }
                            Spacer(Modifier.width(6.dp))
                            StatusPill(lead.statusLead.replace('_', ' '))
                        }
                        Text("${lead.bidangMinat} • ${lead.kotaDomisili}", style = MaterialTheme.typography.bodySmall, color = Slate600)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Sumber: ${lead.sumberLead} • ${lead.assignedStaff}", style = MaterialTheme.typography.labelSmall, color = Slate500)
                            if (lead.integratedToAdmin1) {
                                Text("Terintegrasi ✓", style = MaterialTheme.typography.labelSmall, color = Emerald600)
                            }
                        }
                    }
                }
            }
        }
    }

    selectedLead?.let { lead ->
        val fresh = snapshot.leads.firstOrNull { it.id == lead.id } ?: lead
        LeadDetailSheet(
            lead = fresh,
            viewModel = viewModel,
            onDismiss = { selectedLead = null }
        )
    }

    if (showAddLead) {
        AddLeadSheet(
            onDismiss = { showAddLead = false },
            onSave = { lead ->
                viewModel.addLead(lead)
                showAddLead = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LeadDetailSheet(
    lead: MarketingLead,
    viewModel: SimantapViewModel,
    onDismiss: () -> Unit
) {
    var hasil by remember(lead.id) { mutableStateOf("") }
    var nextAction by remember(lead.id) { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(lead.namaLengkap, style = MaterialTheme.typography.headlineSmall, color = Navy900, modifier = Modifier.weight(1f))
                StatusPill(lead.statusLead.replace('_', ' '))
            }
            InfoKeyValueRow("WhatsApp / Email", "${lead.noWhatsapp} • ${lead.email}")
            InfoKeyValueRow("Minat / Kategori", "${lead.bidangMinat} • ${lead.kategoriKandidat}")
            InfoKeyValueRow("Kota / Pendidikan", "${lead.kotaDomisili} • ${lead.pendidikanTerakhir}")
            InfoKeyValueRow("Booking Fee", Calculators.formatRupiah(lead.nominalBookingFee))

            SectionHeading("Ubah Tahap Pipeline")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("LEAD_BARU", "DIHUBUNGI", "KONSULTASI_VISIT", "DEAL_TERDAFTAR", "BATAL_REJECT").forEach { st ->
                    FilterChip(
                        selected = lead.statusLead == st,
                        onClick = { viewModel.moveLeadStatus(lead.id, st) },
                        label = { Text(st.replace('_', ' ')) }
                    )
                }
            }

            if (!lead.integratedToAdmin1) {
                Button(
                    onClick = {
                        viewModel.convertLeadToStudent(lead.id)
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("integrate_lead_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald600)
                ) {
                    Icon(Icons.Default.SyncAlt, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Integrasi ke Master Siswa")
                }
            } else {
                Text(
                    "Sudah terintegrasi sebagai siswa (${lead.integratedStudentId ?: "-"}).",
                    style = MaterialTheme.typography.bodySmall,
                    color = Emerald600
                )
            }

            HorizontalDivider(color = Slate200)
            SectionHeading("Catat Follow-Up WhatsApp")
            OutlinedTextField(value = hasil, onValueChange = { hasil = it }, label = { Text("Hasil Komunikasi") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = nextAction, onValueChange = { nextAction = it }, label = { Text("Tindak Lanjut Berikutnya") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    if (hasil.isNotBlank()) {
                        viewModel.logLeadFollowUp(lead.id, "WhatsApp", hasil, nextAction)
                        hasil = ""; nextAction = ""
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Navy900)
            ) {
                Text("Simpan Log Follow-Up")
            }

            if (lead.riwayatFollowUp.isNotEmpty()) {
                SectionHeading("Riwayat Follow-Up (${lead.riwayatFollowUp.size})")
                lead.riwayatFollowUp.reversed().forEach { log ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Slate200)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("${log.tanggal} • ${log.metode} • ${log.petugas}", style = MaterialTheme.typography.labelSmall, color = Indigo600)
                            Text(log.hasil, style = MaterialTheme.typography.bodySmall, color = Navy900)
                            if (log.tindakLanjut.isNotBlank()) {
                                Text("Next: ${log.tindakLanjut}", style = MaterialTheme.typography.labelSmall, color = Slate500)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddLeadSheet(
    onDismiss: () -> Unit,
    onSave: (MarketingLead) -> Unit
) {
    var nama by remember { mutableStateOf("") }
    var wa by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var kota by remember { mutableStateOf("Bekasi") }
    var bidang by remember { mutableStateOf("Kaigo (Perawat Lansia)") }
    var sumber by remember { mutableStateOf("Instagram Ads") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Tambah Lead Baru", style = MaterialTheme.typography.headlineSmall, color = Navy900)
            OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama Lengkap") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = wa, onValueChange = { wa = it }, label = { Text("No. WhatsApp") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = kota, onValueChange = { kota = it }, label = { Text("Kota Domisili") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = bidang, onValueChange = { bidang = it }, label = { Text("Bidang Minat") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = sumber, onValueChange = { sumber = it }, label = { Text("Sumber Lead") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    if (nama.isNotBlank() && wa.isNotBlank()) {
                        onSave(
                            MarketingLead(
                                id = "LEAD-${System.currentTimeMillis() % 100000}",
                                namaLengkap = nama.trim(),
                                namaPanggilan = nama.trim().substringBefore(" "),
                                noWhatsapp = wa.trim(),
                                email = email.trim(),
                                kotaDomisili = kota.trim(),
                                kategoriKandidat = "SISWA REGULER IJEF",
                                bidangMinat = bidang.trim(),
                                sumberLead = sumber.trim(),
                                createdAt = "2026-12-30"
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Navy900)
            ) {
                Text("Simpan Lead")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketingTeamCampaignsTab(
    snapshot: SimantapSnapshot,
    viewModel: SimantapViewModel
) {
    var mode by remember { mutableStateOf("LEADERBOARD") }
    var showAddCampaign by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = mode == "LEADERBOARD",
                onClick = { mode = "LEADERBOARD" },
                label = { Text("Leaderboard Tim") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Navy900, selectedLabelColor = Color.White)
            )
            FilterChip(
                selected = mode == "CAMPAIGNS",
                onClick = { mode = "CAMPAIGNS" },
                label = { Text("Kampanye (${snapshot.campaigns.size})") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Navy900, selectedLabelColor = Color.White)
            )
        }

        if (mode == "LEADERBOARD") {
            val ranked = remember(snapshot.marketingStaff) {
                snapshot.marketingStaff.sortedByDescending { it.totalClosing }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(ranked, key = { it.id }) { staff ->
                    val pct = if (staff.targetBulanan > 0) staff.totalClosing.toFloat() / staff.targetBulanan else 0f
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Slate200)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Leaderboard, contentDescription = null, tint = Indigo600)
                                    Spacer(Modifier.width(8.dp))
                                    Text(staff.nama, style = MaterialTheme.typography.titleSmall, color = Navy900)
                                }
                                StatusPill(staff.status)
                            }
                            Text("${staff.roleMarketing} • ${staff.totalLeadsHandled} leads ditangani", style = MaterialTheme.typography.bodySmall, color = Slate500)
                            ProgressMetricBar(
                                label = "Target Closing Bulanan",
                                valueText = "${staff.totalClosing} / ${staff.targetBulanan} (${(pct * 100).toInt()}%)",
                                fraction = pct,
                                color = if (pct >= 0.8f) Emerald600 else Amber600
                            )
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
                item {
                    OutlinedButton(
                        onClick = { showAddCampaign = true },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.Campaign, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Tambah Kampanye Baru")
                    }
                }
                items(snapshot.campaigns, key = { it.id }) { cmp ->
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
                                Text(cmp.namaKampanye, style = MaterialTheme.typography.titleSmall, color = Navy900, modifier = Modifier.weight(1f))
                                StatusPill(cmp.status)
                            }
                            Text("${cmp.kategoriKegiatan} • ${cmp.kanal}", style = MaterialTheme.typography.bodySmall, color = Slate600)
                            InfoKeyValueRow("Periode", "${cmp.tanggalMulai} s/d ${cmp.tanggalSelesai}")
                            InfoKeyValueRow("Anggaran", Calculators.formatRupiah(cmp.anggaranBiaya))
                            InfoKeyValueRow("Leads / Closing", "${cmp.totalLeads} leads • ${cmp.totalClosing} deal")
                        }
                    }
                }
            }
        }
    }

    if (showAddCampaign) {
        var nama by remember { mutableStateOf("") }
        var kanal by remember { mutableStateOf("Meta Ads / TikTok") }
        var target by remember { mutableStateOf("Lulusan SMK Jawa Barat") }
        var budget by remember { mutableStateOf("3500000") }

        ModalBottomSheet(onDismissRequest = { showAddCampaign = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Tambah Kampanye Marketing", style = MaterialTheme.typography.headlineSmall, color = Navy900)
                OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama Kampanye") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = kanal, onValueChange = { kanal = it }, label = { Text("Kanal") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = target, onValueChange = { target = it }, label = { Text("Target Audiens") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = budget, onValueChange = { budget = it }, label = { Text("Anggaran (IDR)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Button(
                    onClick = {
                        if (nama.isNotBlank()) {
                            viewModel.addCampaign(
                                CampaignItem(
                                    id = "CMP-${System.currentTimeMillis() % 10000}",
                                    namaKampanye = nama.trim(),
                                    kategoriKegiatan = "Digital Marketing",
                                    kanal = kanal.trim(),
                                    targetAudience = target.trim(),
                                    anggaranBiaya = budget.toLongOrNull() ?: 0L,
                                    totalLeads = 0,
                                    totalClosing = 0,
                                    status = "AKTIF",
                                    tanggalMulai = "2026-12-30",
                                    tanggalSelesai = "2027-01-30"
                                )
                            )
                            showAddCampaign = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Navy900)
                ) {
                    Text("Simpan Kampanye")
                }
            }
        }
    }
}
