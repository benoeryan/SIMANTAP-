package com.example.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class AppLanguage { ID, JA }

@Serializable
enum class UserRole { SISWA, ADMIN, MITRA, MARKETING }

@Serializable
enum class PortalMode {
    ADMIN_SISWA,
    ADMIN_DOC,
    MARKETING_CRM,
    MITRA_PORTAL,
    SISWA_PORTAL
}

@Serializable
data class UserProfile(
    val uid: String,
    val email: String,
    val displayName: String,
    val role: UserRole,
    val adminRole: String = "",
    val isSuperAdmin: Boolean = false,
    val mitraId: String? = null,
    val namaMitra: String? = null
)

@Serializable
data class StudentDocuments(
    val pasFoto: Boolean = false,
    val ktpSiswa: Boolean = false,
    val kartuKeluarga: Boolean = false,
    val ijazah: Boolean = false,
    val skck: Boolean = false,
    val cv: Boolean = false,
    val paspor: Boolean = false,
    val sertifikatBahasa: Boolean = false,
    val sertifikatSsw: Boolean = false
) {
    fun completedCount(): Int = listOf(
        pasFoto, ktpSiswa, kartuKeluarga, ijazah, skck, cv, paspor, sertifikatBahasa, sertifikatSsw
    ).count { it }

    fun totalCount(): Int = 9
}

@Serializable
data class CalonSiswa(
    val id: String,
    val namaLengkap: String,
    val namaPanggilan: String = "",
    val noHp: String,
    val email: String,
    val kategoriKandidat: String,
    val kewarganegaraan: String = "WNI",
    val noKtp: String = "",
    val noKk: String = "",
    val alamatDomisili: String = "",
    val tempatLahir: String = "",
    val tanggalLahir: String = "",
    val agama: String = "Islam",
    val jenisKelamin: String = "Laki-laki",
    val golonganDarah: String = "O",
    val statusPerkawinan: String = "Lajang",
    val namaAyah: String = "",
    val pekerjaanAyah: String = "",
    val namaIbu: String = "",
    val pekerjaanIbu: String = "",
    val statusPendaftaran: String = "Terdaftar",
    val dokumen: StudentDocuments = StudentDocuments(),
    val createdAt: String = ""
)

@Serializable
data class EducationHistory(
    val namaSekolah: String,
    val jurusan: String = "",
    val tahunMasuk: String = "",
    val tahunLulus: String = ""
)

@Serializable
data class WorkExperience(
    val namaPerusahaan: String,
    val posisiJabatan: String = "",
    val lokasi: String = "",
    val tahunMasuk: String = "",
    val tahunKeluar: String = "",
    val deskripsiTugas: String = ""
)

@Serializable
data class CVRirekisho(
    val id: String,
    val siswaId: String,
    val kodeReferensi: String = "",
    val kodeJob: String = "",
    val kategoriKandidat: String = "",
    val bidangKerja: String = "",
    val namaLengkap: String,
    val namaKatakana: String = "",
    val namaPanggilan: String = "",
    val email: String = "",
    val noHp: String = "",
    val tempatTanggalLahir: String = "",
    val umur: Int = 0,
    val alamatLengkap: String = "",
    val jenisKelamin: String = "Laki-laki",
    val agama: String = "Islam",
    val golonganDarah: String = "O",
    val tinggiBadan: Int = 0,
    val beratBadan: Int = 0,
    val statusPernikahan: String = "Lajang",
    val butaWarna: String = "TIDAK",
    val merokok: String = "TIDAK",
    val tato: String = "TIDAK",
    val memilikiPaspor: String = "TIDAK",
    val memilikiSim: String = "TIDAK",
    val levelBahasaJepang: String = "N4",
    val skorJftAtauJlpt: String = "",
    val sertifikatSsw: List<String> = emptyList(),
    val statusProgres: String = "Belum Ada",
    val namaTSK: String = "-",
    val detailProgres: String = "-",
    val statusCV: String = "Draft",
    val kelebihanId: String = "",
    val kelebihanJp: String = "",
    val kekuranganId: String = "",
    val kekuranganJp: String = "",
    val alasanJepangId: String = "",
    val alasanJepangJp: String = "",
    val prKeunggulanId: String = "",
    val prKeunggulanJp: String = "",
    val hobi: String = "",
    val riwayatPendidikan: List<EducationHistory> = emptyList(),
    val riwayatPekerjaan: List<WorkExperience> = emptyList(),
    val tanggalSubmit: String = "-",
    val isBaru: Boolean = false
)

@Serializable
data class JobPosting(
    val id: String,
    val kodeJob: String,
    val judulPekerjaan: String,
    val kategoriTarget: String,
    val kategoriDomisili: String = "Lokal (Indonesia)",
    val perusahaanJepang: String,
    val kumiaiRujukan: String,
    val lokasiPrefektur: String,
    val jenisKelamin: String = "男女 (Laki-laki & Perempuan)",
    val gajiBulananYen: Int,
    val gajiString: String = "",
    val gajiEstimasiIdr: Long,
    val persyaratanJLPT: String,
    val kualifikasi: String = "",
    val biayaProses: String = "Rp 25.000.000",
    val deskripsiPekerjaan: String,
    val fasilitasAsrama: String,
    val kuotaSiswa: Int,
    val statusJob: String = "Aktif",
    val tskSumberJob: String = ""
)

@Serializable
data class JobApplication(
    val id: String,
    val jobId: String,
    val jobJudul: String,
    val perusahaanJepang: String,
    val siswaId: String,
    val namaSiswa: String,
    val emailSiswa: String,
    val kategoriKandidat: String,
    val tanggalLamar: String,
    val statusLamaran: String,
    val metodeInterview: String = "ONLINE",
    val jadwalInterview: String = "",
    val catatanPerusahaan: String = "",
    val namaMitra: String = "",
    val rekomendasiMitra: String = ""
)

@Serializable
data class HasilKesehatan(
    val id: String,
    val siswaId: String,
    val namaSiswa: String,
    val tinggiBadan: Int = 170,
    val beratBadan: Int = 62,
    val bmiIndex: Double = 21.5,
    val tekananDarah: String = "120/80",
    val denyutNadi: Int = 74,
    val butaWarna: String = "Normal",
    val visusMataKiri: String = "6/6",
    val visusMataKanan: String = "6/6",
    val tesPushUp: Int = 30,
    val tesSitUp: Int = 30,
    val tesAngkatBeban: String = "Lulus (20kg)",
    val tesKeseimbangan: String = "Normal",
    val riwayatPenyakitSerius: String = "Tidak Ada",
    val riwayatTbc: String = "Tidak Ada",
    val riwayatHepatitis: String = "Tidak Ada",
    val penyakitAsma: String = "Tidak Ada",
    val kepemilikanTato: String = "Tidak Ada Tato",
    val perokokAktif: String = "Bukan Perokok",
    val hasilRontgenParu: String = "Normal / Jernih",
    val hasilHbsAg: String = "Non-Reaktif (Bebas Hep B)",
    val hasilTesUrine: String = "Bebas Narkoba (Negatif)",
    val statusFit: String = "PENDING",
    val catatanDokter: String = "",
    val evaluatorName: String = "dr. Hendra Kurniawan, Sp.Ok",
    val updatedAt: String = ""
)

@Serializable
data class DiscQuestionChoice(
    val id: String,
    val text: String,
    val mostTrait: String,
    val leastTrait: String
)

@Serializable
data class DiscQuestionSet(
    val setNumber: Int,
    val choices: List<DiscQuestionChoice>
)

@Serializable
data class AsesmenDisc(
    val id: String,
    val siswaId: String,
    val namaSiswa: String,
    val scoreD: Int,
    val scoreI: Int,
    val scoreS: Int,
    val scoreC: Int,
    val dominantType: String,
    val secondaryType: String = "None",
    val description: String = "",
    val recommendedRoles: List<String> = emptyList(),
    val createdAt: String = ""
)

@Serializable
data class PsikotesOption(
    val key: String,
    val text: String
)

@Serializable
data class PsikotesQuestion(
    val id: Int,
    val category: String,
    val question: String,
    val options: List<PsikotesOption>,
    val correctAnswer: String
)

@Serializable
data class AsesmenPsikotes(
    val id: String,
    val siswaId: String,
    val namaSiswa: String,
    val totalCorrect: Int,
    val totalQuestions: Int = 50,
    val scorePercentage: Int,
    val statusKelulusan: String,
    val analogiKata: Int = 0,
    val logikaMatematika: Int = 0,
    val penalaranVerbal: Int = 0,
    val penalaranSpasial: Int = 0,
    val createdAt: String = ""
)

@Serializable
data class ApprovalStepLog(
    val stage: String,
    val actorName: String,
    val role: String,
    val date: String,
    val status: String,
    val notes: String = ""
)

@Serializable
data class AplikasiDukunganDana(
    val id: String,
    val siswaId: String,
    val namaSiswa: String,
    val namaPenjamin: String,
    val ktpPenjamin: String = "",
    val npwpPenjamin: String = "",
    val pekerjaanPenjamin: String = "Wiraswasta",
    val hubunganPenjamin: String = "Orang Tua",
    val noHpPenjamin: String = "",
    val paketPelatihanId: String = "REGULER_OFFLINE",
    val programOption: String = "DT 100%",
    val biayaTotal: Long,
    val uangMukaDp: Long,
    val plafondPinjaman: Long,
    val tenorBulan: Int,
    val angsuranPerBulan: Long,
    val tanggalPengajuan: String,
    val statusPersetujuan: String = "PENGAJUAN",
    val catatanApproval: String = "",
    val approvalHistory: List<ApprovalStepLog> = emptyList()
)

@Serializable
data class PasalItem(
    val id: String,
    val judul: String,
    val isi: String
)

@Serializable
data class SuratPerjanjian(
    val id: String,
    val siswaId: String,
    val nomorSurat: String,
    val tanggalSurat: String,
    val pihakPertamaNama: String = "Drs. Bambang Wijaya, M.M.",
    val pihakPertamaJabatan: String = "Direktur Utama LPK IJEF CORP",
    val pihakKeduaNama: String,
    val pihakKeduaKtp: String = "",
    val pihakKeduaAlamat: String = "",
    val pihakKeduaNoHp: String = "",
    val pihakKeduaEmail: String = "",
    val penjaminNama: String = "",
    val penjaminKtp: String = "",
    val programPelatihan: String = "Program Pendidikan & Pelatihan Magang / Tokutei Ginou Jepang",
    val durasiPelatihanBulan: Int = 5,
    val garansiJobMatching: Boolean = true,
    val statusPersetujuan: String = "DRAFT",
    val pasalList: List<PasalItem> = defaultPasalList()
)

fun defaultPasalList(): List<PasalItem> = listOf(
    PasalItem(
        id = "P1",
        judul = "Pasal 1 — Ruang Lingkup Pelatihan",
        isi = "Pihak Pertama menyelenggarakan pendidikan Bahasa Jepang (N5–N4 / JFT-Basic A2), pembinaan FMD, serta persiapan sertifikasi Tokutei Ginou bagi Pihak Kedua."
    ),
    PasalItem(
        id = "P2",
        judul = "Pasal 2 — Hak & Kewajiban Siswa",
        isi = "Pihak Kedua wajib mengikuti seluruh sesi pelatihan, tata tertib asrama, pemeriksaan kesehatan (MCU), asesmen psikologis, dan jadwal wawancara user Jepang."
    ),
    PasalItem(
        id = "P3",
        judul = "Pasal 3 — Skema Pembiayaan & Dana Talang",
        isi = "Biaya pelatihan dan keberangkatan mengikuti skema yang disetujui dalam dokumen Aplikasi Dukungan Dana dengan sepengetahuan Penjamin resmi."
    ),
    PasalItem(
        id = "P4",
        judul = "Pasal 4 — Jaminan Penyaluran & Matching Job",
        isi = "Pihak Pertama memberikan pendampingan matching job hingga penerbitan CoE & Visa Kerja bagi siswa yang memenuhi standar bahasa, kesehatan, dan kedisiplinan."
    )
)

@Serializable
data class AdminUser(
    val id: String,
    val name: String,
    val email: String,
    val role: String,
    val department: String = "",
    val portalAccess: String = "ADMIN_1_IJEF",
    val status: String = "AKTIF",
    val phone: String = "-",
    val picName: String = "",
    val kota: String = "",
    val address: String = "",
    val mitraType: String = "",
    val kuotaSiswa: Int = 30,
    val totalSiswaBinaan: Int = 0,
    val isSuperAdmin: Boolean = false
)

@Serializable
data class MitraApprovalSubmission(
    val id: String,
    val submissionType: String, // REGISTRASI_SISWA | TAMBAH_JOB_MITRA | LAMAR_JOB_SISWA
    val mitraId: String,
    val mitraName: String,
    val mitraEmail: String = "",
    val targetId: String,
    val targetTitle: String,
    val targetCategory: String = "",
    val detailRingkas: String = "",
    val submittedAt: String,
    val status: String = "MENUNGGU_APPROVAL", // MENUNGGU_APPROVAL | DISETUJUI | PERLU_REVISI | DITOLAK
    val reviewedBy: String = "",
    val catatanApproval: String = ""
)

@Serializable
data class FollowUpLogItem(
    val id: String,
    val tanggal: String,
    val petugas: String,
    val metode: String,
    val hasil: String,
    val tindakLanjut: String = ""
)

@Serializable
data class MarketingLead(
    val id: String,
    val namaLengkap: String,
    val namaPanggilan: String = "",
    val noWhatsapp: String,
    val email: String,
    val kotaDomisili: String,
    val jenisKelamin: String = "Laki-laki",
    val kategoriKandidat: String,
    val bidangMinat: String,
    val sumberLead: String,
    val pendidikanTerakhir: String = "SMK",
    val riwayatBahasaJepang: String = "Belum Pernah",
    val assignedStaff: String = "Beno Ryan",
    val statusLead: String = "LEAD_BARU", // LEAD_BARU | DIHUBUNGI | KONSULTASI_VISIT | DEAL_TERDAFTAR | BATAL_REJECT
    val tahapFollowUp: String = "",
    val statusPembayaranBooking: String = "BELUM",
    val nominalBookingFee: Long = 0L,
    val catatanKonsultasi: String = "",
    val riwayatFollowUp: List<FollowUpLogItem> = emptyList(),
    val integratedToAdmin1: Boolean = false,
    val integratedStudentId: String? = null,
    val createdAt: String = ""
)

@Serializable
data class MarketingStaff(
    val id: String,
    val nama: String,
    val email: String,
    val noHp: String,
    val roleMarketing: String,
    val targetBulanan: Int,
    val totalClosing: Int,
    val totalLeadsHandled: Int,
    val status: String = "AKTIF"
)

@Serializable
data class CampaignItem(
    val id: String,
    val namaKampanye: String,
    val kategoriKegiatan: String,
    val kanal: String,
    val targetAudience: String,
    val anggaranBiaya: Long,
    val totalLeads: Int,
    val totalClosing: Int,
    val status: String,
    val tanggalMulai: String,
    val tanggalSelesai: String,
    val lokasi: String = "",
    val namaInstitusi: String = "",
    val picInstitusi: String = "",
    val catatan: String = ""
)

@Serializable
data class SimantapSnapshot(
    val students: List<CalonSiswa> = emptyList(),
    val rirekishoList: List<CVRirekisho> = emptyList(),
    val jobs: List<JobPosting> = emptyList(),
    val applications: List<JobApplication> = emptyList(),
    val healthRecords: Map<String, HasilKesehatan> = emptyMap(),
    val discRecords: Map<String, AsesmenDisc> = emptyMap(),
    val psikotesRecords: Map<String, AsesmenPsikotes> = emptyMap(),
    val financingRecords: List<AplikasiDukunganDana> = emptyList(),
    val contractRecords: List<SuratPerjanjian> = emptyList(),
    val mitraSubmissions: List<MitraApprovalSubmission> = emptyList(),
    val mitraOrgs: List<AdminUser> = emptyList(),
    val leads: List<MarketingLead> = emptyList(),
    val marketingStaff: List<MarketingStaff> = emptyList(),
    val campaigns: List<CampaignItem> = emptyList()
)
