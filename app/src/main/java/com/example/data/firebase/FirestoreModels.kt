package com.example.data.firebase

import androidx.annotation.Keep
import com.example.data.model.CalonSiswa
import com.example.data.model.HasilKesehatan
import com.example.data.model.JobApplication
import com.example.data.model.JobPosting
import com.example.data.model.MarketingLead
import com.example.data.model.MitraApprovalSubmission
import com.example.data.model.PortalMode
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

internal fun sanitizeDocId(raw: String): String {
    val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
    return cleaned.ifBlank { "doc_${System.currentTimeMillis()}" }
}

private fun clamp(value: String, maxLen: Int): String = value.trim().take(maxLen)

private fun clampNonBlank(value: String, fallback: String, maxLen: Int): String {
    val trimmed = value.trim()
    return (trimmed.ifBlank { fallback }).take(maxLen)
}

@Keep
@IgnoreExtraProperties
data class FsUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "",
    val activePortal: String = PortalMode.ADMIN_SISWA.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FsStudent(
    @DocumentId val id: String = "",
    val userId: String = "",
    val namaLengkap: String = "",
    val namaPanggilan: String = "",
    val email: String = "",
    val noHp: String = "",
    val kategoriKandidat: String = "SISWA IJEF - Offline",
    val statusPendaftaran: String = "Terdaftar",
    val alamatDomisili: String = "",
    val jenisKelamin: String = "Laki-laki",
    val golonganDarah: String = "O",
    val tempatLahir: String = "",
    val tanggalLahir: String = "",
    val namaAyah: String = "",
    val pekerjaanAyah: String = "",
    val namaIbu: String = "",
    val pekerjaanIbu: String = "",
    val createdDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(fallback: CalonSiswa? = null): CalonSiswa = CalonSiswa(
        id = id.ifBlank { fallback?.id ?: "SISWA-SYNC" },
        namaLengkap = namaLengkap,
        namaPanggilan = namaPanggilan,
        noHp = noHp,
        email = email,
        kategoriKandidat = kategoriKandidat,
        kewarganegaraan = fallback?.kewarganegaraan ?: "WNI",
        noKtp = fallback?.noKtp ?: "",
        noKk = fallback?.noKk ?: "",
        alamatDomisili = alamatDomisili,
        tempatLahir = tempatLahir,
        tanggalLahir = tanggalLahir,
        agama = fallback?.agama ?: "Islam",
        jenisKelamin = jenisKelamin.ifBlank { "Laki-laki" },
        golonganDarah = golonganDarah.ifBlank { "O" },
        statusPerkawinan = fallback?.statusPerkawinan ?: "Lajang",
        namaAyah = namaAyah,
        pekerjaanAyah = pekerjaanAyah,
        namaIbu = namaIbu,
        pekerjaanIbu = pekerjaanIbu,
        statusPendaftaran = statusPendaftaran,
        dokumen = fallback?.dokumen ?: com.example.data.model.StudentDocuments(),
        createdAt = createdDate.ifBlank { fallback?.createdAt ?: "" }
    )
}

fun CalonSiswa.toFirestoreCreateMap(userId: String): Map<String, Any> = buildMap<String, Any?> {
    put("userId", userId)
    put("namaLengkap", clampNonBlank(namaLengkap, "Tanpa Nama", 150))
    put("email", clamp(email, 200))
    put("noHp", clamp(noHp, 50))
    put("kategoriKandidat", clampNonBlank(kategoriKandidat, "SISWA IJEF - Offline", 100))
    put("statusPendaftaran", clampNonBlank(statusPendaftaran, "Terdaftar", 100))
    if (namaPanggilan.isNotBlank()) put("namaPanggilan", clamp(namaPanggilan, 80))
    if (alamatDomisili.isNotBlank()) put("alamatDomisili", clamp(alamatDomisili, 400))
    if (jenisKelamin.isNotBlank()) put("jenisKelamin", clamp(jenisKelamin, 40))
    if (golonganDarah.isNotBlank()) put("golonganDarah", clamp(golonganDarah, 10))
    if (tempatLahir.isNotBlank()) put("tempatLahir", clamp(tempatLahir, 100))
    if (tanggalLahir.isNotBlank()) put("tanggalLahir", clamp(tanggalLahir, 40))
    if (namaAyah.isNotBlank()) put("namaAyah", clamp(namaAyah, 150))
    if (pekerjaanAyah.isNotBlank()) put("pekerjaanAyah", clamp(pekerjaanAyah, 120))
    if (namaIbu.isNotBlank()) put("namaIbu", clamp(namaIbu, 150))
    if (pekerjaanIbu.isNotBlank()) put("pekerjaanIbu", clamp(pekerjaanIbu, 120))
    if (createdAt.isNotBlank()) put("createdDate", clamp(createdAt, 40))
    put("createdAt", FieldValue.serverTimestamp())
    put("updatedAt", FieldValue.serverTimestamp())
}.filterValues { it != null }.mapValues { it.value!! }

fun CalonSiswa.toFirestoreUpdateMap(): Map<String, Any> = buildMap<String, Any?> {
    put("namaLengkap", clampNonBlank(namaLengkap, "Tanpa Nama", 150))
    put("email", clamp(email, 200))
    put("noHp", clamp(noHp, 50))
    put("kategoriKandidat", clampNonBlank(kategoriKandidat, "SISWA IJEF - Offline", 100))
    put("statusPendaftaran", clampNonBlank(statusPendaftaran, "Terdaftar", 100))
    put("namaPanggilan", clamp(namaPanggilan, 80))
    put("alamatDomisili", clamp(alamatDomisili, 400))
    put("jenisKelamin", clamp(jenisKelamin, 40))
    put("golonganDarah", clamp(golonganDarah, 10))
    put("tempatLahir", clamp(tempatLahir, 100))
    put("tanggalLahir", clamp(tanggalLahir, 40))
    put("namaAyah", clamp(namaAyah, 150))
    put("pekerjaanAyah", clamp(pekerjaanAyah, 120))
    put("namaIbu", clamp(namaIbu, 150))
    put("pekerjaanIbu", clamp(pekerjaanIbu, 120))
    put("createdDate", clamp(createdAt, 40))
    put("updatedAt", FieldValue.serverTimestamp())
}.filterValues { it != null }.mapValues { it.value!! }

@Keep
@IgnoreExtraProperties
data class FsJob(
    @DocumentId val id: String = "",
    val userId: String = "",
    val kodeJob: String = "",
    val judulPekerjaan: String = "",
    val kategoriTarget: String = "",
    val perusahaanJepang: String = "",
    val kumiaiRujukan: String = "",
    val lokasiPrefektur: String = "",
    val gajiBulananYen: Long = 0L,
    val gajiString: String = "",
    val gajiEstimasiIdr: Long = 0L,
    val persyaratanJLPT: String = "",
    val deskripsiPekerjaan: String = "",
    val fasilitasAsrama: String = "",
    val kuotaSiswa: Long = 1L,
    val statusJob: String = "Aktif",
    val tskSumberJob: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(fallback: JobPosting? = null): JobPosting = JobPosting(
        id = id.ifBlank { fallback?.id ?: "JOB-SYNC" },
        kodeJob = kodeJob,
        judulPekerjaan = judulPekerjaan,
        kategoriTarget = kategoriTarget,
        kategoriDomisili = fallback?.kategoriDomisili ?: "Lokal (Indonesia)",
        perusahaanJepang = perusahaanJepang,
        kumiaiRujukan = kumiaiRujukan,
        lokasiPrefektur = lokasiPrefektur,
        jenisKelamin = fallback?.jenisKelamin ?: "男女 (Laki-laki & Perempuan)",
        gajiBulananYen = gajiBulananYen.toInt(),
        gajiString = gajiString,
        gajiEstimasiIdr = gajiEstimasiIdr,
        persyaratanJLPT = persyaratanJLPT,
        kualifikasi = fallback?.kualifikasi ?: "",
        biayaProses = fallback?.biayaProses ?: "Rp 25.000.000",
        deskripsiPekerjaan = deskripsiPekerjaan,
        fasilitasAsrama = fasilitasAsrama,
        kuotaSiswa = kuotaSiswa.toInt(),
        statusJob = statusJob,
        tskSumberJob = tskSumberJob
    )
}

fun JobPosting.toFirestoreCreateMap(userId: String): Map<String, Any> = buildMap<String, Any?> {
    put("userId", userId)
    put("kodeJob", clampNonBlank(kodeJob, "JOB", 60))
    put("judulPekerjaan", clampNonBlank(judulPekerjaan, "Lowongan Jepang", 200))
    put("kategoriTarget", clampNonBlank(kategoriTarget, "Umum", 120))
    put("perusahaanJepang", clampNonBlank(perusahaanJepang, "Mitra Jepang", 200))
    put("lokasiPrefektur", clampNonBlank(lokasiPrefektur, "Tokyo", 120))
    put("gajiBulananYen", gajiBulananYen.coerceIn(0, 5_000_000).toLong())
    put("gajiEstimasiIdr", gajiEstimasiIdr.coerceAtLeast(0L))
    put("kuotaSiswa", kuotaSiswa.coerceIn(0, 1000).toLong())
    put("statusJob", clampNonBlank(statusJob, "Aktif", 60))
    if (kumiaiRujukan.isNotBlank()) put("kumiaiRujukan", clamp(kumiaiRujukan, 200))
    if (gajiString.isNotBlank()) put("gajiString", clamp(gajiString, 80))
    if (persyaratanJLPT.isNotBlank()) put("persyaratanJLPT", clamp(persyaratanJLPT, 80))
    if (deskripsiPekerjaan.isNotBlank()) put("deskripsiPekerjaan", clamp(deskripsiPekerjaan, 1000))
    if (fasilitasAsrama.isNotBlank()) put("fasilitasAsrama", clamp(fasilitasAsrama, 400))
    if (tskSumberJob.isNotBlank()) put("tskSumberJob", clamp(tskSumberJob, 200))
    put("createdAt", FieldValue.serverTimestamp())
    put("updatedAt", FieldValue.serverTimestamp())
}.filterValues { it != null }.mapValues { it.value!! }

@Keep
@IgnoreExtraProperties
data class FsApplication(
    @DocumentId val id: String = "",
    val userId: String = "",
    val jobId: String = "",
    val jobJudul: String = "",
    val perusahaanJepang: String = "",
    val siswaId: String = "",
    val namaSiswa: String = "",
    val emailSiswa: String = "",
    val kategoriKandidat: String = "",
    val tanggalLamar: String = "",
    val statusLamaran: String = "",
    val namaMitra: String = "",
    val rekomendasiMitra: String = "",
    val jadwalInterview: String = "",
    val catatanPerusahaan: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): JobApplication = JobApplication(
        id = id,
        jobId = jobId,
        jobJudul = jobJudul,
        perusahaanJepang = perusahaanJepang,
        siswaId = siswaId,
        namaSiswa = namaSiswa,
        emailSiswa = emailSiswa,
        kategoriKandidat = kategoriKandidat,
        tanggalLamar = tanggalLamar,
        statusLamaran = statusLamaran,
        jadwalInterview = jadwalInterview,
        catatanPerusahaan = catatanPerusahaan,
        namaMitra = namaMitra,
        rekomendasiMitra = rekomendasiMitra
    )
}

fun JobApplication.toFirestoreCreateMap(userId: String): Map<String, Any> = buildMap<String, Any?> {
    put("userId", userId)
    put("jobId", clampNonBlank(jobId, "JOB", 128))
    put("jobJudul", clampNonBlank(jobJudul, "Lowongan", 200))
    put("perusahaanJepang", clampNonBlank(perusahaanJepang, "Mitra Jepang", 200))
    put("siswaId", clampNonBlank(siswaId, "SISWA", 128))
    put("namaSiswa", clampNonBlank(namaSiswa, "Kandidat", 150))
    put("tanggalLamar", clampNonBlank(tanggalLamar, "-", 40))
    put("statusLamaran", clampNonBlank(statusLamaran, "Nihongo Check Admin Doc", 100))
    if (emailSiswa.isNotBlank()) put("emailSiswa", clamp(emailSiswa, 200))
    if (kategoriKandidat.isNotBlank()) put("kategoriKandidat", clamp(kategoriKandidat, 100))
    if (namaMitra.isNotBlank()) put("namaMitra", clamp(namaMitra, 200))
    if (rekomendasiMitra.isNotBlank()) put("rekomendasiMitra", clamp(rekomendasiMitra, 500))
    if (jadwalInterview.isNotBlank()) put("jadwalInterview", clamp(jadwalInterview, 120))
    if (catatanPerusahaan.isNotBlank()) put("catatanPerusahaan", clamp(catatanPerusahaan, 500))
    put("createdAt", FieldValue.serverTimestamp())
    put("updatedAt", FieldValue.serverTimestamp())
}.filterValues { it != null }.mapValues { it.value!! }

@Keep
@IgnoreExtraProperties
data class FsLead(
    @DocumentId val id: String = "",
    val userId: String = "",
    val namaLengkap: String = "",
    val namaPanggilan: String = "",
    val noWhatsapp: String = "",
    val email: String = "",
    val kotaDomisili: String = "",
    val jenisKelamin: String = "Laki-laki",
    val kategoriKandidat: String = "",
    val bidangMinat: String = "",
    val sumberLead: String = "",
    val statusLead: String = "LEAD_BARU",
    val tahapFollowUp: String = "",
    val catatanKonsultasi: String = "",
    val integratedToAdmin1: Boolean = false,
    val integratedStudentId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(fallback: MarketingLead? = null): MarketingLead = MarketingLead(
        id = id.ifBlank { fallback?.id ?: "LEAD-SYNC" },
        namaLengkap = namaLengkap,
        namaPanggilan = namaPanggilan,
        noWhatsapp = noWhatsapp,
        email = email,
        kotaDomisili = kotaDomisili,
        jenisKelamin = jenisKelamin.ifBlank { "Laki-laki" },
        kategoriKandidat = kategoriKandidat,
        bidangMinat = bidangMinat,
        sumberLead = sumberLead,
        pendidikanTerakhir = fallback?.pendidikanTerakhir ?: "SMK",
        riwayatBahasaJepang = fallback?.riwayatBahasaJepang ?: "Belum Pernah",
        assignedStaff = fallback?.assignedStaff ?: "Beno Ryan",
        statusLead = statusLead,
        tahapFollowUp = tahapFollowUp,
        statusPembayaranBooking = fallback?.statusPembayaranBooking ?: "BELUM",
        nominalBookingFee = fallback?.nominalBookingFee ?: 0L,
        catatanKonsultasi = catatanKonsultasi,
        riwayatFollowUp = fallback?.riwayatFollowUp ?: emptyList(),
        integratedToAdmin1 = integratedToAdmin1,
        integratedStudentId = integratedStudentId.ifBlank { null },
        createdAt = fallback?.createdAt ?: ""
    )
}

fun MarketingLead.toFirestoreCreateMap(userId: String): Map<String, Any> = buildMap<String, Any?> {
    put("userId", userId)
    put("namaLengkap", clampNonBlank(namaLengkap, "Calon Lead", 150))
    put("noWhatsapp", clamp(noWhatsapp, 50))
    put("email", clamp(email, 200))
    put("kotaDomisili", clamp(kotaDomisili, 120))
    put("kategoriKandidat", clampNonBlank(kategoriKandidat, "SISWA IJEF - Offline", 100))
    put("bidangMinat", clamp(bidangMinat, 120))
    put("sumberLead", clamp(sumberLead, 120))
    put("statusLead", clampNonBlank(statusLead, "LEAD_BARU", 60))
    put("integratedToAdmin1", integratedToAdmin1)
    if (namaPanggilan.isNotBlank()) put("namaPanggilan", clamp(namaPanggilan, 80))
    if (jenisKelamin.isNotBlank()) put("jenisKelamin", clamp(jenisKelamin, 40))
    if (tahapFollowUp.isNotBlank()) put("tahapFollowUp", clamp(tahapFollowUp, 300))
    if (catatanKonsultasi.isNotBlank()) put("catatanKonsultasi", clamp(catatanKonsultasi, 500))
    if (!integratedStudentId.isNullOrBlank()) put("integratedStudentId", clamp(integratedStudentId, 128))
    put("createdAt", FieldValue.serverTimestamp())
    put("updatedAt", FieldValue.serverTimestamp())
}.filterValues { it != null }.mapValues { it.value!! }

@Keep
@IgnoreExtraProperties
data class FsMitraSubmission(
    @DocumentId val id: String = "",
    val userId: String = "",
    val submissionType: String = "",
    val mitraId: String = "",
    val mitraName: String = "",
    val mitraEmail: String = "",
    val targetId: String = "",
    val targetTitle: String = "",
    val targetCategory: String = "",
    val detailRingkas: String = "",
    val submittedAt: String = "",
    val status: String = "MENUNGGU_APPROVAL",
    val reviewedBy: String = "",
    val catatanApproval: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): MitraApprovalSubmission = MitraApprovalSubmission(
        id = id,
        submissionType = submissionType,
        mitraId = mitraId,
        mitraName = mitraName,
        mitraEmail = mitraEmail,
        targetId = targetId,
        targetTitle = targetTitle,
        targetCategory = targetCategory,
        detailRingkas = detailRingkas,
        submittedAt = submittedAt,
        status = status,
        reviewedBy = reviewedBy,
        catatanApproval = catatanApproval
    )
}

fun MitraApprovalSubmission.toFirestoreCreateMap(userId: String): Map<String, Any> = buildMap<String, Any?> {
    put("userId", userId)
    put("submissionType", clampNonBlank(submissionType, "REGISTRASI_SISWA", 60))
    put("mitraId", clampNonBlank(mitraId, "MTR-LOCAL", 128))
    put("mitraName", clampNonBlank(mitraName, "Mitra LPK", 200))
    put("targetId", clampNonBlank(targetId, "TARGET", 128))
    put("targetTitle", clampNonBlank(targetTitle, "Pengajuan", 240))
    put("submittedAt", clampNonBlank(submittedAt, "-", 60))
    put("status", clampNonBlank(status, "MENUNGGU_APPROVAL", 60))
    if (mitraEmail.isNotBlank()) put("mitraEmail", clamp(mitraEmail, 200))
    if (targetCategory.isNotBlank()) put("targetCategory", clamp(targetCategory, 150))
    if (detailRingkas.isNotBlank()) put("detailRingkas", clamp(detailRingkas, 400))
    if (reviewedBy.isNotBlank()) put("reviewedBy", clamp(reviewedBy, 150))
    if (catatanApproval.isNotBlank()) put("catatanApproval", clamp(catatanApproval, 500))
    put("createdAt", FieldValue.serverTimestamp())
    put("updatedAt", FieldValue.serverTimestamp())
}.filterValues { it != null }.mapValues { it.value!! }

@Keep
@IgnoreExtraProperties
data class FsHealthRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val siswaId: String = "",
    val namaSiswa: String = "",
    val tinggiBadan: Long = 170L,
    val beratBadan: Long = 62L,
    val bmiIndex: Double = 21.5,
    val tekananDarah: String = "120/80",
    val butaWarna: String = "Normal",
    val statusFit: String = "PENDING",
    val catatanDokter: String = "",
    val evaluatorName: String = "",
    val checkedDate: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(fallback: HasilKesehatan? = null): HasilKesehatan = (fallback ?: HasilKesehatan(
        id = id.ifBlank { siswaId },
        siswaId = siswaId,
        namaSiswa = namaSiswa
    )).copy(
        id = id.ifBlank { siswaId },
        siswaId = siswaId,
        namaSiswa = namaSiswa,
        tinggiBadan = tinggiBadan.toInt(),
        beratBadan = beratBadan.toInt(),
        bmiIndex = bmiIndex,
        tekananDarah = tekananDarah.ifBlank { "120/80" },
        butaWarna = butaWarna.ifBlank { "Normal" },
        statusFit = statusFit,
        catatanDokter = catatanDokter,
        evaluatorName = evaluatorName.ifBlank { "dr. Hendra Kurniawan, Sp.Ok" },
        updatedAt = checkedDate.ifBlank { fallback?.updatedAt ?: "" }
    )
}

fun HasilKesehatan.toFirestoreCreateMap(userId: String): Map<String, Any> = buildMap<String, Any?> {
    put("userId", userId)
    put("siswaId", clampNonBlank(siswaId, "SISWA", 128))
    put("namaSiswa", clampNonBlank(namaSiswa, "Kandidat", 150))
    put("tinggiBadan", tinggiBadan.coerceIn(50, 250).toLong())
    put("beratBadan", beratBadan.coerceIn(20, 250).toLong())
    put("bmiIndex", bmiIndex.coerceIn(0.0, 100.0))
    put("statusFit", clampNonBlank(statusFit, "PENDING", 60))
    if (tekananDarah.isNotBlank()) put("tekananDarah", clamp(tekananDarah, 40))
    if (butaWarna.isNotBlank()) put("butaWarna", clamp(butaWarna, 60))
    if (catatanDokter.isNotBlank()) put("catatanDokter", clamp(catatanDokter, 600))
    if (evaluatorName.isNotBlank()) put("evaluatorName", clamp(evaluatorName, 150))
    if (updatedAt.isNotBlank()) put("checkedDate", clamp(updatedAt, 40))
    put("createdAt", FieldValue.serverTimestamp())
    put("updatedAt", FieldValue.serverTimestamp())
}.filterValues { it != null }.mapValues { it.value!! }
