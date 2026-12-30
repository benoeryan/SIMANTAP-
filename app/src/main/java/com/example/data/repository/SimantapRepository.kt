package com.example.data.repository

import android.content.Context
import com.example.data.logic.Calculators
import com.example.data.model.AplikasiDukunganDana
import com.example.data.model.ApprovalStepLog
import com.example.data.model.AsesmenDisc
import com.example.data.model.AsesmenPsikotes
import com.example.data.model.CVRirekisho
import com.example.data.model.CalonSiswa
import com.example.data.model.CampaignItem
import com.example.data.model.FollowUpLogItem
import com.example.data.model.HasilKesehatan
import com.example.data.model.JobApplication
import com.example.data.model.JobPosting
import com.example.data.model.MarketingLead
import com.example.data.model.MitraApprovalSubmission
import com.example.data.model.SimantapSnapshot
import com.example.data.model.SuratPerjanjian
import com.example.data.seed.SeedData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SimantapRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = false
    }

    private val stateFile: File get() = File(context.filesDir, "simantap_state_v3.json")

    private val _snapshot = MutableStateFlow(loadInitial())
    val snapshot: StateFlow<SimantapSnapshot> = _snapshot.asStateFlow()

    private fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    private fun nowStamp(): String = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())

    private fun loadInitial(): SimantapSnapshot {
        return try {
            if (stateFile.exists()) {
                val decoded = json.decodeFromString<SimantapSnapshot>(stateFile.readText())
                if (decoded.students.isNotEmpty() && decoded.jobs.isNotEmpty()) decoded
                else SeedData.initialSnapshot()
            } else {
                SeedData.initialSnapshot()
            }
        } catch (_: Exception) {
            SeedData.initialSnapshot()
        }
    }

    private fun mutate(transform: (SimantapSnapshot) -> SimantapSnapshot) {
        _snapshot.update { current ->
            val updated = transform(current)
            runCatching { stateFile.writeText(json.encodeToString(updated)) }
            updated
        }
    }

    fun resetToSeedData() {
        mutate { SeedData.initialSnapshot() }
    }

    // ---------- Remote Firestore Snapshot Merges ----------
    fun applyRemoteStudents(remote: List<CalonSiswa>) {
        if (remote.isEmpty()) return
        mutate { s ->
            val existingById = s.students.associateBy { it.id }
            val merged = remote.map { incoming ->
                val local = existingById[incoming.id]
                if (local != null) incoming.copy(
                    kewarganegaraan = local.kewarganegaraan,
                    noKtp = local.noKtp,
                    noKk = local.noKk,
                    agama = local.agama,
                    statusPerkawinan = local.statusPerkawinan,
                    dokumen = local.dokumen
                ) else incoming
            }.sortedByDescending { it.createdAt }
            s.copy(students = merged)
        }
    }

    fun applyRemoteJobs(remote: List<JobPosting>) {
        if (remote.isEmpty()) return
        mutate { s ->
            val existingById = s.jobs.associateBy { it.id }
            val merged = remote.map { incoming ->
                val local = existingById[incoming.id]
                if (local != null) incoming.copy(
                    kategoriDomisili = local.kategoriDomisili,
                    jenisKelamin = local.jenisKelamin,
                    kualifikasi = local.kualifikasi,
                    biayaProses = local.biayaProses
                ) else incoming
            }
            s.copy(jobs = merged)
        }
    }

    fun applyRemoteApplications(remote: List<JobApplication>) {
        if (remote.isEmpty()) return
        mutate { s -> s.copy(applications = remote.sortedByDescending { it.tanggalLamar }) }
    }

    fun applyRemoteLeads(remote: List<MarketingLead>) {
        if (remote.isEmpty()) return
        mutate { s ->
            val existingById = s.leads.associateBy { it.id }
            val merged = remote.map { incoming ->
                val local = existingById[incoming.id]
                if (local != null) incoming.copy(
                    pendidikanTerakhir = local.pendidikanTerakhir,
                    riwayatBahasaJepang = local.riwayatBahasaJepang,
                    assignedStaff = local.assignedStaff,
                    statusPembayaranBooking = local.statusPembayaranBooking,
                    nominalBookingFee = local.nominalBookingFee,
                    riwayatFollowUp = local.riwayatFollowUp,
                    createdAt = local.createdAt
                ) else incoming
            }
            s.copy(leads = merged)
        }
    }

    fun applyRemoteSubmissions(remote: List<MitraApprovalSubmission>) {
        if (remote.isEmpty()) return
        mutate { s -> s.copy(mitraSubmissions = remote.sortedByDescending { it.submittedAt }) }
    }

    fun applyRemoteHealthRecords(remote: List<HasilKesehatan>) {
        if (remote.isEmpty()) return
        mutate { s ->
            val mergedMap = s.healthRecords.toMutableMap()
            remote.forEach { incoming ->
                val local = mergedMap[incoming.siswaId]
                mergedMap[incoming.siswaId] = if (local != null) {
                    local.copy(
                        namaSiswa = incoming.namaSiswa,
                        tinggiBadan = incoming.tinggiBadan,
                        beratBadan = incoming.beratBadan,
                        bmiIndex = incoming.bmiIndex,
                        tekananDarah = incoming.tekananDarah,
                        butaWarna = incoming.butaWarna,
                        statusFit = incoming.statusFit,
                        catatanDokter = incoming.catatanDokter,
                        evaluatorName = incoming.evaluatorName,
                        updatedAt = incoming.updatedAt
                    )
                } else incoming
            }
            s.copy(healthRecords = mergedMap)
        }
    }

    // ---------- Students ----------
    fun addOrUpdateStudent(student: CalonSiswa) {
        mutate { s ->
            val exists = s.students.any { it.id == student.id }
            val next = if (exists) s.students.map { if (it.id == student.id) student else it }
            else listOf(student) + s.students
            s.copy(students = next)
        }
    }

    fun deleteStudent(studentId: String) {
        mutate { s -> s.copy(students = s.students.filterNot { it.id == studentId }) }
    }

    // ---------- MCU / Health ----------
    fun saveHealthRecord(record: HasilKesehatan) {
        val bmi = Calculators.calculateBmi(record.tinggiBadan, record.beratBadan)
        val stamped = record.copy(bmiIndex = bmi, updatedAt = today())
        mutate { s -> s.copy(healthRecords = s.healthRecords + (stamped.siswaId to stamped)) }
    }

    // ---------- DISC ----------
    fun saveDiscAssessment(siswaId: String, namaSiswa: String, mostSelections: Map<Int, String>): AsesmenDisc {
        val result = Calculators.calculateDiscResult(siswaId, namaSiswa, mostSelections)
        mutate { s -> s.copy(discRecords = s.discRecords + (siswaId to result)) }
        return result
    }

    // ---------- Psikotes ----------
    fun savePsikotesAssessment(siswaId: String, namaSiswa: String, answers: Map<Int, String>): AsesmenPsikotes {
        val result = Calculators.gradePsikotes(siswaId, namaSiswa, answers)
        mutate { s -> s.copy(psikotesRecords = s.psikotesRecords + (siswaId to result)) }
        return result
    }

    // ---------- Financing / Dana Talang ----------
    fun addFinancingApplication(app: AplikasiDukunganDana) {
        mutate { s -> s.copy(financingRecords = listOf(app) + s.financingRecords) }
    }

    fun advanceFinancingApproval(id: String, approve: Boolean, actorName: String, note: String) {
        mutate { s ->
            val updated = s.financingRecords.map { rec ->
                if (rec.id != id) rec
                else {
                    val (nextStatus, stage) = if (!approve) {
                        "DITOLAK" to "ADMIN"
                    } else {
                        when (rec.statusPersetujuan) {
                            "DRAFT" -> "PENGAJUAN" to "PEMOHON"
                            "PENGAJUAN" -> "VERIFIKASI_ADMIN" to "ADMIN"
                            "VERIFIKASI_ADMIN" -> "APPROVAL_MANAGER" to "USER_MANAGER"
                            "APPROVAL_MANAGER" -> "DISETUJUI" to "GENERAL_MANAGER"
                            else -> rec.statusPersetujuan to "GENERAL_MANAGER"
                        }
                    }
                    val log = ApprovalStepLog(
                        stage = stage,
                        actorName = actorName,
                        role = stage.replace('_', ' '),
                        date = nowStamp(),
                        status = if (approve) "DISETUJUI" else "DITOLAK",
                        notes = note
                    )
                    rec.copy(
                        statusPersetujuan = nextStatus,
                        catatanApproval = note.ifBlank { rec.catatanApproval },
                        approvalHistory = rec.approvalHistory + log
                    )
                }
            }
            s.copy(financingRecords = updated)
        }
    }

    // ---------- Contracts ----------
    fun saveContract(contract: SuratPerjanjian) {
        mutate { s ->
            val exists = s.contractRecords.any { it.id == contract.id }
            val next = if (exists) s.contractRecords.map { if (it.id == contract.id) contract else it }
            else listOf(contract) + s.contractRecords
            s.copy(contractRecords = next)
        }
    }

    // ---------- CV Rirekisho ----------
    fun saveRirekisho(cv: CVRirekisho) {
        mutate { s ->
            val exists = s.rirekishoList.any { it.id == cv.id }
            val next = if (exists) s.rirekishoList.map { if (it.id == cv.id) cv else it }
            else listOf(cv) + s.rirekishoList
            s.copy(rirekishoList = next)
        }
    }

    // ---------- Jobs & Applications ----------
    fun addJobPosting(job: JobPosting) {
        mutate { s -> s.copy(jobs = listOf(job) + s.jobs) }
    }

    fun applyToJob(
        job: JobPosting,
        student: CalonSiswa,
        namaMitra: String = "",
        rekomendasiMitra: String = ""
    ) {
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
            statusLamaran = if (namaMitra.isNotBlank()) "Verifikasi Berkas Mitra" else "Nihongo Check Admin Doc",
            namaMitra = namaMitra,
            rekomendasiMitra = rekomendasiMitra
        )
        mutate { s -> s.copy(applications = listOf(newApp) + s.applications) }
    }

    fun updateApplicationStatus(appId: String, newStatus: String, schedule: String = "", note: String = "") {
        mutate { s ->
            s.copy(
                applications = s.applications.map {
                    if (it.id != appId) it
                    else it.copy(
                        statusLamaran = newStatus,
                        jadwalInterview = schedule.ifBlank { it.jadwalInterview },
                        catatanPerusahaan = note.ifBlank { it.catatanPerusahaan }
                    )
                }
            )
        }
    }

    // ---------- Mitra Submissions ----------
    fun addMitraSubmission(submission: MitraApprovalSubmission) {
        mutate { s -> s.copy(mitraSubmissions = listOf(submission) + s.mitraSubmissions) }
    }

    fun reviewMitraSubmission(id: String, newStatus: String, reviewer: String, note: String) {
        mutate { s ->
            s.copy(
                mitraSubmissions = s.mitraSubmissions.map {
                    if (it.id != id) it
                    else it.copy(status = newStatus, reviewedBy = reviewer, catatanApproval = note)
                }
            )
        }
    }

    // ---------- Marketing CRM ----------
    fun addLead(lead: MarketingLead) {
        mutate { s -> s.copy(leads = listOf(lead) + s.leads) }
    }

    fun updateLeadStatus(leadId: String, newStatus: String) {
        mutate { s ->
            s.copy(leads = s.leads.map { if (it.id == leadId) it.copy(statusLead = newStatus) else it })
        }
    }

    fun addLeadFollowUp(leadId: String, log: FollowUpLogItem) {
        mutate { s ->
            s.copy(
                leads = s.leads.map {
                    if (it.id != leadId) it
                    else it.copy(
                        riwayatFollowUp = it.riwayatFollowUp + log,
                        tahapFollowUp = log.tindakLanjut.ifBlank { log.hasil }
                    )
                }
            )
        }
    }

    fun integrateLeadToStudent(leadId: String): CalonSiswa? {
        var created: CalonSiswa? = null
        mutate { s ->
            val lead = s.leads.firstOrNull { it.id == leadId } ?: return@mutate s
            if (lead.integratedToAdmin1) return@mutate s
            val newId = "SISWA-CRM-${System.currentTimeMillis() % 100000}"
            val student = CalonSiswa(
                id = newId,
                namaLengkap = lead.namaLengkap,
                namaPanggilan = lead.namaPanggilan,
                noHp = lead.noWhatsapp,
                email = lead.email,
                kategoriKandidat = lead.kategoriKandidat,
                alamatDomisili = lead.kotaDomisili,
                jenisKelamin = lead.jenisKelamin,
                statusPendaftaran = "Integrasi CRM (Deal)",
                createdAt = today()
            )
            created = student
            s.copy(
                students = listOf(student) + s.students,
                leads = s.leads.map {
                    if (it.id == leadId) it.copy(
                        statusLead = "DEAL_TERDAFTAR",
                        integratedToAdmin1 = true,
                        integratedStudentId = newId
                    ) else it
                }
            )
        }
        return created
    }

    fun addCampaign(campaign: CampaignItem) {
        mutate { s -> s.copy(campaigns = listOf(campaign) + s.campaigns) }
    }
}
