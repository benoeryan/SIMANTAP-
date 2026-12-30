package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.FirestoreSyncRepository
import com.example.data.logic.Calculators
import com.example.data.model.AplikasiDukunganDana
import com.example.data.model.AppLanguage
import com.example.data.model.ApprovalStepLog
import com.example.data.model.CVRirekisho
import com.example.data.model.CalonSiswa
import com.example.data.model.CampaignItem
import com.example.data.model.FollowUpLogItem
import com.example.data.model.HasilKesehatan
import com.example.data.model.JobApplication
import com.example.data.model.JobPosting
import com.example.data.model.MarketingLead
import com.example.data.model.MitraApprovalSubmission
import com.example.data.model.PortalMode
import com.example.data.model.SimantapSnapshot
import com.example.data.model.SuratPerjanjian
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.repository.SimantapRepository
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class CloudSyncStatus {
    DISCONNECTED,
    SYNCING,
    CONNECTED,
    ERROR
}

data class AuthUiState(
    val user: UserProfile? = null,
    val activePortal: PortalMode = PortalMode.ADMIN_SISWA,
    val language: AppLanguage = AppLanguage.ID,
    val selectedStudentId: String = "SISWA-IJEF-BAGUS-001",
    val snackbarMessage: String? = null,
    val cloudSyncStatus: CloudSyncStatus = CloudSyncStatus.DISCONNECTED,
    val cloudSyncDetail: String = ""
)

class SimantapViewModel(
    val repository: SimantapRepository,
    private val firestoreSync: FirestoreSyncRepository,
    private val currentUserId: String = ""
) : ViewModel() {

    val snapshot: StateFlow<SimantapSnapshot> = repository.snapshot

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private val listenerJobs = mutableListOf<Job>()
    private var syncedUid: String? = null

    private fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    private fun nowStamp(): String = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())

    fun showMessage(msg: String) {
        _uiState.value = _uiState.value.copy(snackbarMessage = msg)
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(snackbarMessage = null)
    }

    fun toggleLanguage() {
        val next = if (_uiState.value.language == AppLanguage.ID) AppLanguage.JA else AppLanguage.ID
        _uiState.value = _uiState.value.copy(language = next)
    }

    fun switchPortal(portal: PortalMode) {
        _uiState.value = _uiState.value.copy(activePortal = portal)
        if (syncedUid != null) {
            viewModelScope.launch {
                firestoreSync.updateActivePortal(portal)
            }
        }
    }

    fun selectStudent(studentId: String) {
        _uiState.value = _uiState.value.copy(selectedStudentId = studentId)
    }

    fun resetToSeedData() {
        repository.resetToSeedData()
        val firstId = snapshot.value.students.firstOrNull()?.id ?: "SISWA-IJEF-BAGUS-001"
        _uiState.value = _uiState.value.copy(
            selectedStudentId = firstId,
            snackbarMessage = "Data lokal dimuat ulang. Menyinkronkan ke Firestore..."
        )
        syncAllToCloudNow()
    }

    fun syncAllToCloudNow() {
        if (syncedUid == null) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cloudSyncStatus = CloudSyncStatus.SYNCING,
                cloudSyncDetail = "Menyinkronkan data ke Firestore..."
            )
            val snap = snapshot.value
            val results = buildList {
                snap.students.forEach { add(firestoreSync.upsertStudent(it)) }
                snap.jobs.forEach { add(firestoreSync.upsertJob(it)) }
                snap.applications.forEach { add(firestoreSync.createApplication(it)) }
                snap.leads.forEach { add(firestoreSync.upsertLead(it)) }
                snap.mitraSubmissions.forEach { add(firestoreSync.upsertSubmission(it)) }
                snap.healthRecords.values.forEach { add(firestoreSync.upsertHealthRecord(it)) }
            }
            val failed = results.firstOrNull { it.isFailure }?.exceptionOrNull()
            if (failed != null) {
                _uiState.value = _uiState.value.copy(
                    cloudSyncStatus = CloudSyncStatus.ERROR,
                    cloudSyncDetail = failed.localizedMessage ?: "Gagal sinkronisasi",
                    snackbarMessage = "Sebagian data gagal disinkronkan: ${failed.localizedMessage}"
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    cloudSyncStatus = CloudSyncStatus.CONNECTED,
                    cloudSyncDetail = "Cloud Firestore tersinkron",
                    snackbarMessage = "Seluruh data berhasil disinkronkan ke Firebase Firestore."
                )
            }
        }
    }

    fun bindFirebaseUser(firebaseUser: FirebaseUser, preferredPortal: PortalMode = PortalMode.ADMIN_SISWA) {
        val sync = firestoreSync
        val uid = firebaseUser.uid
        if (uid.isBlank()) return

        val email = firebaseUser.email.orEmpty()
        val displayName = firebaseUser.displayName?.takeIf { it.isNotBlank() }
            ?: email.substringBefore("@").ifBlank { "Pengguna IJEF" }
        val isSuper = true // User owns their isolated Firestore workspace & can inspect all 5 portals
        val profileRole = when (preferredPortal) {
            PortalMode.ADMIN_SISWA, PortalMode.ADMIN_DOC -> UserRole.ADMIN
            PortalMode.MARKETING_CRM -> UserRole.MARKETING
            PortalMode.MITRA_PORTAL -> UserRole.MITRA
            PortalMode.SISWA_PORTAL -> UserRole.SISWA
        }
        val adminRoleLabel = when {
            email.equals(SUPER_ADMIN_EMAIL, ignoreCase = true) -> "SuperAdmin (LPK IJEF)"
            preferredPortal == PortalMode.ADMIN_SISWA -> "Admin Siswa (Cloud Sync)"
            preferredPortal == PortalMode.ADMIN_DOC -> "Admin Doc (Cloud Sync)"
            preferredPortal == PortalMode.MARKETING_CRM -> "Marketing & CRM"
            preferredPortal == PortalMode.MITRA_PORTAL -> "Mitra LPK"
            else -> "Calon Siswa"
        }

        val currentProfile = UserProfile(
            uid = uid,
            email = email,
            displayName = displayName,
            role = profileRole,
            adminRole = adminRoleLabel,
            isSuperAdmin = isSuper,
            mitraId = if (preferredPortal == PortalMode.MITRA_PORTAL) "MTR-AQNESIA-SOLO" else null,
            namaMitra = if (preferredPortal == PortalMode.MITRA_PORTAL) "LPK AQNESIA GLOBAL SOLO" else null
        )

        val defaultStudentId = snapshot.value.students.firstOrNull {
            email.isNotBlank() && it.email.equals(email, ignoreCase = true)
        }?.id ?: _uiState.value.selectedStudentId

        _uiState.value = _uiState.value.copy(
            user = currentProfile,
            activePortal = preferredPortal,
            selectedStudentId = defaultStudentId
        )

        if (syncedUid == uid && listenerJobs.isNotEmpty()) return
        stopCloudSync()
        syncedUid = uid
        _uiState.value = _uiState.value.copy(
            cloudSyncStatus = CloudSyncStatus.SYNCING,
            cloudSyncDetail = "Menghubungkan ke Firestore..."
        )

        viewModelScope.launch {
            val profileRes = sync.ensureUserProfile(email, displayName, preferredPortal)
            if (profileRes.isFailure) {
                _uiState.value = _uiState.value.copy(
                    cloudSyncStatus = CloudSyncStatus.ERROR,
                    cloudSyncDetail = profileRes.exceptionOrNull()?.localizedMessage ?: "Gagal akses profil"
                )
                return@launch
            }
            val seedRes = sync.seedWorkspaceIfEmpty(snapshot.value)
            seedRes.onSuccess { seeded ->
                _uiState.value = _uiState.value.copy(
                    cloudSyncStatus = CloudSyncStatus.CONNECTED,
                    cloudSyncDetail = if (seeded) "Dataset awal diunggah ke Firestore" else "Cloud Firestore Aktif",
                    snackbarMessage = if (seeded) "Terhubung! Data awal diunggah ke Firebase Firestore." else "Terhubung real-time ke Firebase Firestore."
                )
            }.onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    cloudSyncStatus = CloudSyncStatus.ERROR,
                    cloudSyncDetail = err.localizedMessage ?: "Gagal inisialisasi data"
                )
            }
            startRealtimeListeners(uid, sync)
        }
    }

    private fun startRealtimeListeners(uid: String, sync: FirestoreSyncRepository) {
        fun handleStreamError(label: String, error: Throwable) {
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing $label", rootError)
            _uiState.value = _uiState.value.copy(
                cloudSyncStatus = CloudSyncStatus.ERROR,
                cloudSyncDetail = rootError.message ?: "Koneksi $label terputus"
            )
        }

        listenerJobs += viewModelScope.launch {
            sync.observeStudents(uid)
                .catch { handleStreamError("students", it) }
                .collect { items ->
                    val domain = items.map { fs ->
                        fs.toDomain(snapshot.value.students.firstOrNull { it.id == fs.id })
                    }
                    repository.applyRemoteStudents(domain)
                    markConnected()
                }
        }
        listenerJobs += viewModelScope.launch {
            sync.observeJobs(uid)
                .catch { handleStreamError("jobs", it) }
                .collect { items ->
                    val domain = items.map { fs ->
                        fs.toDomain(snapshot.value.jobs.firstOrNull { it.id == fs.id })
                    }
                    repository.applyRemoteJobs(domain)
                    markConnected()
                }
        }
        listenerJobs += viewModelScope.launch {
            sync.observeApplications(uid)
                .catch { handleStreamError("applications", it) }
                .collect { items ->
                    repository.applyRemoteApplications(items.map { it.toDomain() })
                    markConnected()
                }
        }
        listenerJobs += viewModelScope.launch {
            sync.observeLeads(uid)
                .catch { handleStreamError("leads", it) }
                .collect { items ->
                    val domain = items.map { fs ->
                        fs.toDomain(snapshot.value.leads.firstOrNull { it.id == fs.id })
                    }
                    repository.applyRemoteLeads(domain)
                    markConnected()
                }
        }
        listenerJobs += viewModelScope.launch {
            sync.observeSubmissions(uid)
                .catch { handleStreamError("submissions", it) }
                .collect { items ->
                    repository.applyRemoteSubmissions(items.map { it.toDomain() })
                    markConnected()
                }
        }
        listenerJobs += viewModelScope.launch {
            sync.observeHealthRecords(uid)
                .catch { handleStreamError("health_records", it) }
                .collect { items ->
                    val domain = items.map { fs ->
                        fs.toDomain(snapshot.value.healthRecords[fs.siswaId])
                    }
                    repository.applyRemoteHealthRecords(domain)
                    markConnected()
                }
        }
    }

    private fun markConnected() {
        if (_uiState.value.cloudSyncStatus != CloudSyncStatus.CONNECTED) {
            _uiState.value = _uiState.value.copy(
                cloudSyncStatus = CloudSyncStatus.CONNECTED,
                cloudSyncDetail = "Cloud Firestore Aktif"
            )
        }
    }

    fun stopCloudSync() {
        listenerJobs.forEach { it.cancel() }
        listenerJobs.clear()
        syncedUid = null
        _uiState.value = _uiState.value.copy(
            cloudSyncStatus = CloudSyncStatus.DISCONNECTED,
            cloudSyncDetail = ""
        )
    }

    override fun onCleared() {
        stopCloudSync()
        super.onCleared()
    }

    fun logout() {
        stopCloudSync()
        _uiState.value = _uiState.value.copy(user = null)
    }

    // ---------- Domain Actions (Local + Firestore Write-Through) ----------
    private fun launchCloudWrite(action: suspend (FirestoreSyncRepository) -> Result<Unit>) {
        if (syncedUid == null) return
        viewModelScope.launch {
            action(firestoreSync).onFailure { err ->
                _uiState.value = _uiState.value.copy(
                    cloudSyncStatus = CloudSyncStatus.ERROR,
                    cloudSyncDetail = err.localizedMessage ?: "Gagal menulis ke Firestore",
                    snackbarMessage = "Gagal menyimpan ke cloud: ${err.localizedMessage}"
                )
            }.onSuccess {
                markConnected()
            }
        }
    }

    fun saveStudent(student: CalonSiswa) {
        repository.addOrUpdateStudent(student)
        _uiState.value = _uiState.value.copy(selectedStudentId = student.id)
        launchCloudWrite { it.upsertStudent(student) }
        showMessage("Data siswa ${student.namaLengkap} disimpan & disinkronkan ke Firestore.")
    }

    fun saveHealth(record: HasilKesehatan) {
        val bmi = Calculators.calculateBmi(record.tinggiBadan, record.beratBadan)
        val stamped = record.copy(bmiIndex = bmi, updatedAt = today())
        repository.saveHealthRecord(record)
        launchCloudWrite { it.upsertHealthRecord(stamped) }
        showMessage("Hasil MCU ${stamped.namaSiswa} (${stamped.statusFit}) tersimpan.")
    }

    fun submitDisc(siswaId: String, namaSiswa: String, selections: Map<Int, String>) {
        val result = repository.saveDiscAssessment(siswaId, namaSiswa, selections)
        showMessage("Asesmen DISC selesai: ${result.dominantType}")
    }

    fun submitPsikotes(siswaId: String, namaSiswa: String, answers: Map<Int, String>) {
        val result = repository.savePsikotesAssessment(siswaId, namaSiswa, answers)
        showMessage("Psikotes selesai: ${result.totalCorrect}/${result.totalQuestions} (${result.statusKelulusan})")
    }

    fun createFinancingApp(
        student: CalonSiswa,
        packageId: String,
        schemeId: String,
        namaPenjamin: String,
        pekerjaanPenjamin: String,
        noHpPenjamin: String
    ) {
        val calc = Calculators.calculateTrainingFinancing(packageId, schemeId)
        val app = AplikasiDukunganDana(
            id = "DANA-${System.currentTimeMillis() % 10000}",
            siswaId = student.id,
            namaSiswa = student.namaLengkap,
            namaPenjamin = namaPenjamin.ifBlank { student.namaAyah.ifBlank { "Orang Tua / Wali" } },
            pekerjaanPenjamin = pekerjaanPenjamin,
            noHpPenjamin = noHpPenjamin.ifBlank { student.noHp },
            paketPelatihanId = packageId,
            programOption = schemeId,
            biayaTotal = calc.biayaTotal,
            uangMukaDp = calc.uangMukaDp,
            plafondPinjaman = calc.totalKewajibanCicilan,
            tenorBulan = calc.tenorBulan,
            angsuranPerBulan = calc.angsuranPerBulan,
            tanggalPengajuan = today(),
            statusPersetujuan = "PENGAJUAN",
            catatanApproval = "Pengajuan baru skema ${calc.scheme.shortLabel}.",
            approvalHistory = listOf(
                ApprovalStepLog("PEMOHON", student.namaLengkap, "Siswa / Pemohon", nowStamp(), "DISETUJUI", "Formulir dukungan dana diajukan.")
            )
        )
        repository.addFinancingApplication(app)
        showMessage("Pengajuan Dana Talang ${app.id} dikirim.")
    }

    fun advanceFinancing(id: String, approve: Boolean, note: String) {
        val actor = _uiState.value.user?.displayName ?: "Admin LPK"
        repository.advanceFinancingApproval(id, approve, actor, note)
        showMessage(if (approve) "Tahap approval diperbarui." else "Pengajuan ditolak.")
    }

    fun saveContract(contract: SuratPerjanjian) {
        repository.saveContract(contract)
        showMessage("Surat Perjanjian ${contract.nomorSurat} diperbarui (${contract.statusPersetujuan}).")
    }

    fun saveRirekisho(cv: CVRirekisho) {
        repository.saveRirekisho(cv)
        showMessage("Rirekisho ${cv.namaLengkap} disimpan.")
    }

    fun applyJob(job: JobPosting, student: CalonSiswa, viaMitra: Boolean = false, note: String = "") {
        val mitraName = if (viaMitra) _uiState.value.user?.namaMitra ?: "Mitra LPK" else ""
        val newApp = JobApplication(
            id = "APP-${System.currentTimeMillis()}",
            jobId = job.id,
            jobJudul = job.judulPekerjaan,
            perusahaanJepang = job.perusahaanJepang,
            siswaId = student.id,
            namaSiswa = student.namaLengkap,
            emailSiswa = student.email,
            kategoriKandidat = student.kategoriKandidat,
            tanggalLamar = today(),
            statusLamaran = if (mitraName.isNotBlank()) "Verifikasi Berkas Mitra" else "Nihongo Check Admin Doc",
            namaMitra = mitraName,
            rekomendasiMitra = note
        )
        repository.applyToJob(job, student, mitraName, note)
        launchCloudWrite { it.createApplication(newApp) }
        if (viaMitra) {
            val submission = MitraApprovalSubmission(
                id = "SUB-${System.currentTimeMillis() % 10000}",
                submissionType = "LAMAR_JOB_SISWA",
                mitraId = _uiState.value.user?.mitraId ?: "MTR-LOCAL",
                mitraName = mitraName,
                mitraEmail = _uiState.value.user?.email ?: "",
                targetId = job.id,
                targetTitle = "${student.namaLengkap} → ${job.judulPekerjaan}",
                targetCategory = job.perusahaanJepang,
                detailRingkas = note.ifBlank { "Nominasi kandidat siap matching" },
                submittedAt = nowStamp(),
                status = "MENUNGGU_APPROVAL",
                catatanApproval = "Menunggu verifikasi Admin Doc."
            )
            repository.addMitraSubmission(submission)
            launchCloudWrite { it.upsertSubmission(submission) }
        }
        showMessage("Lamaran ${student.namaLengkap} ke ${job.kodeJob} berhasil dikirim.")
    }

    fun updateAppStatus(appId: String, status: String, schedule: String = "") {
        repository.updateApplicationStatus(appId, status, schedule)
        launchCloudWrite { it.updateApplicationStatus(appId, status, schedule) }
        showMessage("Status lamaran diubah ke $status.")
    }

    fun submitMitraStudent(nama: String, email: String, phone: String, bidang: String, level: String) {
        val mitraName = _uiState.value.user?.namaMitra ?: "Mitra LPK"
        val mitraId = _uiState.value.user?.mitraId ?: "MTR-LOCAL"
        val studentId = "SISWA-MTR-${System.currentTimeMillis() % 10000}"
        val student = CalonSiswa(
            id = studentId,
            namaLengkap = nama.trim(),
            noHp = phone.trim(),
            email = email.trim(),
            kategoriKandidat = "SISWA MITRA / NON IJEF",
            statusPendaftaran = "Menunggu Verifikasi Admin Doc",
            createdAt = today()
        )
        val submission = MitraApprovalSubmission(
            id = "SUB-${System.currentTimeMillis() % 10000}",
            submissionType = "REGISTRASI_SISWA",
            mitraId = mitraId,
            mitraName = mitraName,
            mitraEmail = _uiState.value.user?.email ?: "",
            targetId = studentId,
            targetTitle = nama.trim(),
            targetCategory = "SISWA MITRA / NON IJEF",
            detailRingkas = "$bidang • $level • $phone",
            submittedAt = nowStamp(),
            status = "MENUNGGU_APPROVAL",
            catatanApproval = "Pendaftaran baru dari $mitraName."
        )
        repository.addOrUpdateStudent(student)
        repository.addMitraSubmission(submission)
        launchCloudWrite { it.upsertStudent(student) }
        launchCloudWrite { it.upsertSubmission(submission) }
        showMessage("Siswa mitra $nama diajukan ke Admin Doc.")
    }

    fun submitMitraJob(kode: String, judul: String, perusahaan: String, prefektur: String, gajiYen: Int, kuota: Int) {
        val mitraName = _uiState.value.user?.namaMitra ?: "Mitra LPK"
        val mitraId = _uiState.value.user?.mitraId ?: "MTR-LOCAL"
        val job = JobPosting(
            id = "JOB-MTR-${System.currentTimeMillis() % 10000}",
            kodeJob = kode.ifBlank { "MTR-${System.currentTimeMillis() % 1000}" },
            judulPekerjaan = judul.trim(),
            kategoriTarget = "Semua Non-IJEF",
            perusahaanJepang = perusahaan.trim(),
            kumiaiRujukan = mitraName,
            lokasiPrefektur = prefektur.trim(),
            gajiBulananYen = gajiYen,
            gajiString = "${Calculators.formatYen(gajiYen.toLong())}/bulan",
            gajiEstimasiIdr = gajiYen.toLong() * Calculators.ESTIMATED_KURS_JPY_IDR,
            persyaratanJLPT = "JLPT N4 / JFT-A2",
            deskripsiPekerjaan = "Lowongan dikirim oleh mitra $mitraName.",
            fasilitasAsrama = "Subsidi asrama & Shakai Hoken.",
            kuotaSiswa = kuota,
            statusJob = "Aktif",
            tskSumberJob = mitraName
        )
        val submission = MitraApprovalSubmission(
            id = "SUB-${System.currentTimeMillis() % 10000}",
            submissionType = "TAMBAH_JOB_MITRA",
            mitraId = mitraId,
            mitraName = mitraName,
            mitraEmail = _uiState.value.user?.email ?: "",
            targetId = job.id,
            targetTitle = judul.trim(),
            targetCategory = perusahaan.trim(),
            detailRingkas = "$prefektur • ${Calculators.formatYen(gajiYen.toLong())}/bln • Kuota $kuota",
            submittedAt = nowStamp(),
            status = "MENUNGGU_APPROVAL",
            catatanApproval = "Menunggu otorisasi job order oleh Admin Doc."
        )
        repository.addJobPosting(job)
        repository.addMitraSubmission(submission)
        launchCloudWrite { it.upsertJob(job) }
        launchCloudWrite { it.upsertSubmission(submission) }
        showMessage("Job order $judul dikirim untuk approval.")
    }

    fun reviewSubmission(id: String, status: String, note: String) {
        val reviewer = _uiState.value.user?.displayName ?: "Admin Doc"
        repository.reviewMitraSubmission(id, status, reviewer, note)
        snapshot.value.mitraSubmissions.firstOrNull { it.id == id }?.let { updated ->
            launchCloudWrite { it.upsertSubmission(updated) }
        }
        showMessage("Pengajuan mitra diperbarui: $status")
    }

    fun addLead(lead: MarketingLead) {
        repository.addLead(lead)
        launchCloudWrite { it.upsertLead(lead) }
        showMessage("Lead ${lead.namaLengkap} ditambahkan ke pipeline.")
    }

    fun moveLeadStatus(leadId: String, status: String) {
        repository.updateLeadStatus(leadId, status)
        snapshot.value.leads.firstOrNull { it.id == leadId }?.let { updated ->
            launchCloudWrite { it.upsertLead(updated) }
        }
        showMessage("Status lead diperbarui ke ${status.replace('_', ' ')}.")
    }

    fun logLeadFollowUp(leadId: String, method: String, hasil: String, next: String) {
        val staff = _uiState.value.user?.displayName ?: "Tim Marketing"
        repository.addLeadFollowUp(
            leadId,
            FollowUpLogItem(
                id = "FL-${System.currentTimeMillis() % 10000}",
                tanggal = today(),
                petugas = staff,
                metode = method,
                hasil = hasil,
                tindakLanjut = next
            )
        )
        snapshot.value.leads.firstOrNull { it.id == leadId }?.let { updated ->
            launchCloudWrite { it.upsertLead(updated) }
        }
        showMessage("Log follow-up berhasil disimpan.")
    }

    fun convertLeadToStudent(leadId: String) {
        val student = repository.integrateLeadToStudent(leadId)
        if (student != null) {
            launchCloudWrite { it.upsertStudent(student) }
            snapshot.value.leads.firstOrNull { it.id == leadId }?.let { updatedLead ->
                launchCloudWrite { it.upsertLead(updatedLead) }
            }
            showMessage("Deal! ${student.namaLengkap} terintegrasi ke Master Siswa (${student.id}).")
        } else {
            showMessage("Lead sudah terintegrasi sebelumnya.")
        }
    }

    fun addCampaign(campaign: CampaignItem) {
        repository.addCampaign(campaign)
        showMessage("Kampanye ${campaign.namaKampanye} ditambahkan.")
    }

    companion object {
        private const val TAG = "SimantapVM"
        const val SUPER_ADMIN_EMAIL = "hokageijefcorp@gmail.com"
    }
}
