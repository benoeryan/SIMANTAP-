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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.firebase.CandidateFirestoreRepository
import com.example.data.firebase.FsCandidate
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.InfoKeyValueRow
import com.example.ui.components.InitialsAvatar
import com.example.ui.components.StatusPill
import com.example.ui.theme.Crimson600
import com.example.ui.theme.Emerald100
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Indigo100
import com.example.ui.theme.Indigo600
import com.example.ui.theme.Navy900
import com.example.ui.theme.Rose600
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private sealed interface CandidateListState {
    data object Loading : CandidateListState
    data class Success(val items: List<FsCandidate>) : CandidateListState
    data class Error(val message: String) : CandidateListState
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CandidatesCloudTab(
    currentUserId: String,
    onMessage: (String) -> Unit
) {
    if (currentUserId.isBlank()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            EmptyStatePanel(
                icon = Icons.Default.CloudDone,
                title = "Sinkronisasi Cloud Memerlukan Login Google",
                subtitle = "Masuk dengan akun Google terautentikasi untuk membaca dan mengelola koleksi candidates di Firebase Firestore secara real-time."
            )
        }
        return
    }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember(context) { CandidateFirestoreRepository(context) }

    val listFlow = remember(repo, currentUserId) {
        repo.observeCandidates(currentUserId)
            .map<List<FsCandidate>, CandidateListState> { CandidateListState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                emit(CandidateListState.Error((firestoreError ?: error).message ?: "Gagal membaca koleksi candidates"))
            }
    }
    val state by listFlow.collectAsStateWithLifecycle(initialValue = CandidateListState.Loading)

    var searchQuery by remember { mutableStateOf("") }
    var editingCandidate by remember { mutableStateOf<FsCandidate?>(null) }
    var showFormSheet by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<FsCandidate?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header banner
        Surface(
            color = Color.White,
            border = BorderStroke(1.dp, Slate200),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Emerald100
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudDone,
                            contentDescription = "Firestore Connected",
                            tint = Emerald700,
                            modifier = Modifier.padding(8.dp).size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Koleksi Firestore: candidates",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Navy900
                        )
                        Text(
                            text = "CRUD real-time • agama, alamat, bidang, buta warna, Rirekisho",
                            style = MaterialTheme.typography.labelSmall,
                            color = Slate500,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        editingCandidate = null
                        showFormSheet = true
                    },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Crimson600),
                    modifier = Modifier.height(48.dp).testTag("add_candidate_cloud_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Tambah", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
        }

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Cari nama, bidang kerja, agama, alamat...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Slate500) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Close, contentDescription = "Hapus pencarian", tint = Slate500)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("candidates_search_input")
        )

        Spacer(Modifier.height(10.dp))

        when (val current = state) {
            is CandidateListState.Loading -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = Crimson600)
                    Spacer(Modifier.height(12.dp))
                    Text("Memuat koleksi candidates dari Firestore...", color = Slate600)
                }
            }

            is CandidateListState.Error -> {
                Column(modifier = Modifier.padding(16.dp)) {
                    EmptyStatePanel(
                        icon = Icons.Default.Description,
                        title = "Gagal Memuat Data",
                        subtitle = current.message
                    )
                }
            }

            is CandidateListState.Success -> {
                val filtered = remember(current.items, searchQuery) {
                    val q = searchQuery.trim()
                    if (q.isEmpty()) current.items
                    else current.items.filter { c ->
                        c.namaLengkap.contains(q, true) ||
                            c.bidangKerja.contains(q, true) ||
                            c.bidangKerjaLainnya.contains(q, true) ||
                            c.agama.contains(q, true) ||
                            c.alamatLengkap.contains(q, true)
                    }
                }

                if (filtered.isEmpty()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        EmptyStatePanel(
                            icon = Icons.Default.Description,
                            title = if (current.items.isEmpty()) "Belum Ada Kandidat di Firestore" else "Tidak Ditemukan",
                            subtitle = if (current.items.isEmpty()) {
                                "Tekan tombol Tambah untuk menyimpan dokumen kandidat baru ke koleksi candidates."
                            } else {
                                "Coba ubah kata kunci pencarian Anda."
                            }
                        )
                    }
                } else {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val isTablet = maxWidth >= 600.dp
                        val rows = remember(filtered, isTablet) {
                            if (isTablet) filtered.chunked(2) else filtered.map { listOf(it) }
                        }
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = if (isTablet) 24.dp else 16.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(rows, key = { row -> row.joinToString("-") { it.id } }) { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowItems.forEach { candidate ->
                                        Box(modifier = Modifier.weight(1f)) {
                                            CandidateCloudCard(
                                                candidate = candidate,
                                                onEdit = {
                                                    editingCandidate = candidate
                                                    showFormSheet = true
                                                },
                                                onDelete = { deleteTarget = candidate }
                                            )
                                        }
                                    }
                                    if (isTablet && rowItems.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                            item { Spacer(Modifier.height(18.dp)) }
                        }
                    }
                }
            }
        }
    }

    if (showFormSheet) {
        ModalBottomSheet(
            onDismissRequest = { if (!isSaving) showFormSheet = false },
            containerColor = Color.White
        ) {
            CandidateFormSheet(
                initial = editingCandidate,
                isSaving = isSaving,
                onDismiss = { showFormSheet = false },
                onSave = { candidate ->
                    isSaving = true
                    scope.launch {
                        val res = if (editingCandidate == null) {
                            repo.createCandidate(candidate)
                        } else {
                            repo.updateCandidate(candidate)
                        }
                        isSaving = false
                        res.onSuccess {
                            showFormSheet = false
                            onMessage(
                                if (editingCandidate == null) "Kandidat ditambahkan ke Firestore."
                                else "Data kandidat berhasil diperbarui."
                            )
                        }.onFailure { err ->
                            onMessage("Gagal menyimpan: ${err.localizedMessage}")
                        }
                    }
                }
            )
        }
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Hapus Kandidat?") },
            text = { Text("Dokumen '${target.namaLengkap}' akan dihapus permanen dari koleksi Firestore candidates.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        val id = target.id
                        deleteTarget = null
                        scope.launch {
                            repo.deleteCandidate(id)
                                .onSuccess { onMessage("Kandidat dihapus dari Firestore.") }
                                .onFailure { err -> onMessage("Gagal menghapus: ${err.localizedMessage}") }
                        }
                    }
                ) {
                    Text("Hapus", color = Rose600)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun CandidateCloudCard(
    candidate: FsCandidate,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        onClick = { expanded = !expanded },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Slate200),
        modifier = Modifier.fillMaxWidth().testTag("candidate_cloud_card_${candidate.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InitialsAvatar(
                    name = candidate.namaLengkap.ifBlank { "K" },
                    sizeDp = 42,
                    containerColor = Indigo100,
                    contentColor = Indigo600
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = candidate.namaLengkap.ifBlank { "Tanpa Nama" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Navy900
                    )
                    Text(
                        text = buildString {
                            append(candidate.bidangKerja.ifBlank { "Bidang belum diisi" })
                            if (candidate.bidangKerjaLainnya.isNotBlank()) append(" • ${candidate.bidangKerjaLainnya}")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onEdit, modifier = Modifier.testTag("edit_candidate_${candidate.id}")) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit kandidat", tint = Indigo600)
                }
                IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_candidate_${candidate.id}")) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus kandidat", tint = Rose600)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (candidate.agama.isNotBlank()) StatusPill(candidate.agama)
                if (candidate.beratBadan > 0) StatusPill("${candidate.beratBadan} kg")
                if (candidate.butaWarna.isNotBlank()) StatusPill("Buta Warna: ${candidate.butaWarna}")
            }

            if (expanded) {
                HorizontalDivider(color = Slate200)
                InfoKeyValueRow("Alamat Lengkap", candidate.alamatLengkap)
                InfoKeyValueRow("Alergi", candidate.alergi)
                InfoKeyValueRow("Alasan ke Jepang", candidate.alasanKeJepang)
                InfoKeyValueRow("Alasan Melamar Bidang", candidate.alasanMelamarBidang)
                InfoKeyValueRow("Alasan Kaigofukushishi", candidate.alasanKaigofukushishi)
                InfoKeyValueRow("CV Rirekisho", candidate.cvRirekisho)
            } else {
                Text(
                    text = "Ketuk kartu untuk melihat semua 11 field kandidat",
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate500
                )
            }
        }
    }
}

@Composable
private fun CandidateFormSheet(
    initial: FsCandidate?,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (FsCandidate) -> Unit
) {
    var namaLengkap by remember(initial) { mutableStateOf(initial?.namaLengkap.orEmpty()) }
    var agama by remember(initial) { mutableStateOf(initial?.agama.orEmpty()) }
    var alamatLengkap by remember(initial) { mutableStateOf(initial?.alamatLengkap.orEmpty()) }
    var bidangKerja by remember(initial) { mutableStateOf(initial?.bidangKerja.orEmpty()) }
    var bidangKerjaLainnya by remember(initial) { mutableStateOf(initial?.bidangKerjaLainnya.orEmpty()) }
    var beratBadan by remember(initial) { mutableStateOf(if ((initial?.beratBadan ?: 0L) > 0) initial!!.beratBadan.toString() else "") }
    var butaWarna by remember(initial) { mutableStateOf(initial?.butaWarna.orEmpty().ifBlank { "Tidak" }) }
    var alergi by remember(initial) { mutableStateOf(initial?.alergi.orEmpty().ifBlank { "Tidak ada" }) }
    var alasanKeJepang by remember(initial) { mutableStateOf(initial?.alasanKeJepang.orEmpty()) }
    var alasanMelamarBidang by remember(initial) { mutableStateOf(initial?.alasanMelamarBidang.orEmpty()) }
    var alasanKaigofukushishi by remember(initial) { mutableStateOf(initial?.alasanKaigofukushishi.orEmpty()) }
    var cvRirekisho by remember(initial) { mutableStateOf(initial?.cvRirekisho.orEmpty()) }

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
            Text(
                text = if (initial == null) "Tambah Kandidat Firestore" else "Edit Kandidat Firestore",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Navy900
            )
            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Tutup")
            }
        }

        OutlinedTextField(
            value = namaLengkap,
            onValueChange = { namaLengkap = it },
            label = { Text("Nama Lengkap") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("candidate_name_input")
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = agama,
                onValueChange = { agama = it },
                label = { Text("Agama") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = beratBadan,
                onValueChange = { beratBadan = it.filter(Char::isDigit).take(3) },
                label = { Text("Berat Badan (kg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        OutlinedTextField(
            value = alamatLengkap,
            onValueChange = { alamatLengkap = it },
            label = { Text("Alamat Lengkap") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = bidangKerja,
                onValueChange = { bidangKerja = it },
                label = { Text("Bidang Kerja") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = bidangKerjaLainnya,
                onValueChange = { bidangKerjaLainnya = it },
                label = { Text("Bidang Lainnya") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = butaWarna,
                onValueChange = { butaWarna = it },
                label = { Text("Buta Warna") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = alergi,
                onValueChange = { alergi = it },
                label = { Text("Alergi") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        OutlinedTextField(
            value = alasanKeJepang,
            onValueChange = { alasanKeJepang = it },
            label = { Text("Alasan ke Jepang") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = alasanMelamarBidang,
            onValueChange = { alasanMelamarBidang = it },
            label = { Text("Alasan Melamar Bidang") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = alasanKaigofukushishi,
            onValueChange = { alasanKaigofukushishi = it },
            label = { Text("Alasan Kaigofukushishi") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = cvRirekisho,
            onValueChange = { cvRirekisho = it },
            label = { Text("CV Rirekisho (URL / Status)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = onDismiss,
                enabled = !isSaving,
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text("Batal")
            }
            Button(
                onClick = {
                    val weight = beratBadan.toLongOrNull() ?: 0L
                    onSave(
                        FsCandidate(
                            id = initial?.id.orEmpty(),
                            namaLengkap = namaLengkap.trim().ifBlank { "Kandidat Baru" },
                            agama = agama,
                            alamatLengkap = alamatLengkap,
                            alasanKaigofukushishi = alasanKaigofukushishi,
                            alasanKeJepang = alasanKeJepang,
                            alasanMelamarBidang = alasanMelamarBidang,
                            alergi = alergi,
                            beratBadan = weight,
                            bidangKerja = bidangKerja,
                            bidangKerjaLainnya = bidangKerjaLainnya,
                            butaWarna = butaWarna,
                            cvRirekisho = cvRirekisho
                        )
                    )
                },
                enabled = !isSaving,
                colors = ButtonDefaults.buttonColors(containerColor = Crimson600),
                modifier = Modifier.weight(1f).height(48.dp).testTag("save_candidate_cloud_button")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Text(if (initial == null) "Simpan" else "Perbarui", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
