package com.example.data.logic

import com.example.data.model.AppLanguage
import com.example.data.model.AsesmenDisc
import com.example.data.model.AsesmenPsikotes
import com.example.data.seed.DISC_QUESTIONS
import com.example.data.seed.PSIKOTES_QUESTIONS
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.roundToLong

data class TrainingComponentCost(
    val key: String,
    val label: String,
    val nominal: Long,
    val keterangan: String
)

data class TrainingProgramPackage(
    val id: String,
    val namaPaket: String,
    val kategori: String,
    val durasiBulan: Int,
    val jamPelajaran: Int,
    val biayaStandar: Long,
    val deskripsi: String,
    val komponenBiaya: List<TrainingComponentCost>
)

data class LpkPaymentSchemeConfig(
    val id: String,
    val shortLabel: String,
    val label: String,
    val deskripsi: String,
    val dpPersen: Int,
    val bungaPersen: Int,
    val tenorDefaultBulan: Int,
    val isDanaTalang: Boolean
)

data class TermScheduleItem(
    val terminKe: Int,
    val labelTermin: String,
    val jadwalWaktu: String,
    val persentase: Int,
    val nominal: Long,
    val sisaBiaya: Long,
    val keterangan: String
)

data class TrainingFinancingCalculation(
    val packageInfo: TrainingProgramPackage,
    val scheme: LpkPaymentSchemeConfig,
    val biayaTotal: Long,
    val uangMukaDp: Long,
    val pokokCicilan: Long,
    val persentaseBunga: Int,
    val nominalBunga: Long,
    val totalKewajibanCicilan: Long,
    val totalBiayaDanBunga: Long,
    val tenorBulan: Int,
    val angsuranPerBulan: Long,
    val jadwalTermin: List<TermScheduleItem>
)

data class DepartureBillingItem(
    val key: String,
    val label: String,
    val nominal: Long,
    val keterangan: String
)

data class DepartureCicilanRow(
    val bulanKe: Int,
    val angsuranIdr: Long,
    val angsuranYen: Long,
    val sisaTalanganIdr: Long,
    val keterangan: String
)

data class DepartureFinancingSimulation(
    val skema: String, // DANA_TALANG_100 | DANA_MANDIRI
    val skemaLabel: String,
    val biayaTotal: Long,
    val uangMukaDp: Long,
    val plafondDanaTalang: Long,
    val tenorBulan: Int,
    val angsuranPerBulanIdr: Long,
    val angsuranPerBulanYen: Long,
    val kursJpyIdr: Int,
    val estimasiGajiYen: Long,
    val sisaGajiBersihYen: Long,
    val komponenBilling: List<DepartureBillingItem>,
    val jadwalTermin: List<TermScheduleItem>,
    val rincianCicilanJepang: List<DepartureCicilanRow>
)

data class ApprovalStageInfo(
    val step: Int,
    val title: String,
    val badgeLabel: String,
    val nextActor: String,
    val progressFraction: Float
)

object Calculators {

    const val ESTIMATED_KURS_JPY_IDR = 108

    val TRAINING_PACKAGES_LPK = listOf(
        TrainingProgramPackage(
            id = "REGULER_OFFLINE",
            namaPaket = "Reguler Offline (N5–N4 & Asrama)",
            kategori = "Reguler Offline",
            durasiBulan = 5,
            jamPelajaran = 480,
            biayaStandar = 10_000_000L,
            deskripsi = "Bahasa Jepang intensif tatap muka, asrama/mess, pembinaan FMD & etika kerja Jepang.",
            komponenBiaya = listOf(
                TrainingComponentCost("pendaftaran", "Registrasi & Administrasi", 500_000L, "Pendaftaran, ID Card & Berkas Diklat"),
                TrainingComponentCost("pendidikan", "Pendidikan & Honor Sensei", 5_000_000L, "480 Jam Tatap Muka & Bimbingan Bahasa"),
                TrainingComponentCost("asrama", "Akomodasi Asrama / Mess", 2_500_000L, "Kamar, Listrik, Air & Kebersihan"),
                TrainingComponentCost("modul", "Buku Modul & Seragam", 800_000L, "Minna no Nihongo, Kanji & Kaos Diklat"),
                TrainingComponentCost("tryout", "Tryout JFT-Basic & Ujian", 600_000L, "Simulasi CBT & Sertifikat LPK"),
                TrainingComponentCost("fmd", "Pembinaan FMD & Etika", 600_000L, "Kedisiplinan & Budaya Hou-Ren-So")
            )
        ),
        TrainingProgramPackage(
            id = "ONLINE_ELEARNING",
            namaPaket = "Kelas Online E-Learning (JFT-Basic A2)",
            kategori = "Kelas Daring",
            durasiBulan = 3,
            jamPelajaran = 200,
            biayaStandar = 3_000_000L,
            deskripsi = "Live Zoom interaktif & Portal LMS untuk calon siswa di luar kota.",
            komponenBiaya = listOf(
                TrainingComponentCost("pendaftaran", "Registrasi & Akun LMS", 300_000L, "Akses User LMS & Registrasi"),
                TrainingComponentCost("pendidikan", "Pengajaran Live Zoom", 1_800_000L, "200 Jam Pembelajaran Daring"),
                TrainingComponentCost("modul", "Modul Fisik + Ongkir", 500_000L, "Buku Bahasa, Flashcard & Kamus"),
                TrainingComponentCost("tryout", "Tryout Online & Sertifikat", 400_000L, "Simulasi CBT & Sertifikat Resmi")
            )
        ),
        TrainingProgramPackage(
            id = "PEMANTAPAN_SSW",
            namaPaket = "Kelas Pemantapan SSW",
            kategori = "Pemantapan Skill",
            durasiBulan = 2,
            jamPelajaran = 120,
            biayaStandar = 2_500_000L,
            deskripsi = "Pendalaman teknis ujian keahlian Tokutei Ginou & bank soal Prometric.",
            komponenBiaya = listOf(
                TrainingComponentCost("pendaftaran", "Pendaftaran & Administrasi", 300_000L, "Pendataan Bidang SSW"),
                TrainingComponentCost("pendidikan", "Bimbingan Teknis SSW", 1_400_000L, "120 Jam Materi & Praktik"),
                TrainingComponentCost("modul", "Modul & Bank Soal", 500_000L, "Materi Spesifik Bidang Kerja"),
                TrainingComponentCost("tryout", "Tryout CBT & Sertifikat", 300_000L, "Mock Exam Prometric")
            )
        ),
        TrainingProgramPackage(
            id = "PEMANTAPAN_MENSETSU",
            namaPaket = "Kelas Pemantapan Mensetsu",
            kategori = "Interview Prep",
            durasiBulan = 1,
            jamPelajaran = 60,
            biayaStandar = 1_000_000L,
            deskripsi = "Simulasi wawancara user Jepang, video Jikoshoukai & bedah Rirekisho JIS.",
            komponenBiaya = listOf(
                TrainingComponentCost("pendaftaran", "Validasi Berkas", 200_000L, "Review Profil Siswa"),
                TrainingComponentCost("pendidikan", "Interview & Kaiwa Bisnis", 500_000L, "Simulasi Tanya-Jawab User"),
                TrainingComponentCost("modul", "Panduan & Video Profil", 200_000L, "Recording Jikoshoukai"),
                TrainingComponentCost("tryout", "Mock Interview User", 100_000L, "Feedback Tim Ahli")
            )
        )
    )

    val PAYMENT_SCHEMES_LPK = listOf(
        LpkPaymentSchemeConfig(
            id = "CASH_LUNAS",
            shortLabel = "Cash 100%",
            label = "1. Lunas di Awal (Cash 100%)",
            deskripsi = "Pembayaran lunas 100% saat registrasi tanpa bunga (0%).",
            dpPersen = 100,
            bungaPersen = 0,
            tenorDefaultBulan = 0,
            isDanaTalang = false
        ),
        LpkPaymentSchemeConfig(
            id = "DT_100_6B",
            shortLabel = "DT 100%",
            label = "2. Dana Talang 100% (DP 0 - 6 Bln)",
            deskripsi = "Talangan penuh tanpa DP, dicicil 6 bulan dengan bunga 16%.",
            dpPersen = 0,
            bungaPersen = 16,
            tenorDefaultBulan = 6,
            isDanaTalang = true
        ),
        LpkPaymentSchemeConfig(
            id = "DT_50_5B",
            shortLabel = "DT 50%",
            label = "3. Dana Talang 50% (DP 50% - 5 Bln)",
            deskripsi = "DP 50%, sisa talangan 50% dicicil 5 bulan dengan bunga 23%.",
            dpPersen = 50,
            bungaPersen = 23,
            tenorDefaultBulan = 5,
            isDanaTalang = true
        ),
        LpkPaymentSchemeConfig(
            id = "BERTAHAP_50_3B",
            shortLabel = "DP 50% (0%)",
            label = "4. Bertahap DP 50% (3 Bln - 0%)",
            deskripsi = "DP 50%, sisa dicicil 3 bulan tanpa bunga (0%).",
            dpPersen = 50,
            bungaPersen = 0,
            tenorDefaultBulan = 3,
            isDanaTalang = false
        ),
        LpkPaymentSchemeConfig(
            id = "BERTAHAP_30_6B",
            shortLabel = "DP 30%",
            label = "5. Bertahap DP 30% (6 Bln - 30%)",
            deskripsi = "DP 30%, sisa 70% dicicil 6 bulan dengan bunga 30%.",
            dpPersen = 30,
            bungaPersen = 30,
            tenorDefaultBulan = 6,
            isDanaTalang = false
        )
    )

    val DEFAULT_DEPARTURE_BILLING_ITEMS = listOf(
        DepartureBillingItem("visa_coe", "Pengurusan Visa Kerja & CoE", 4_500_000L, "Verifikasi imigrasi Jepang & Kedubes"),
        DepartureBillingItem("tiket_pesawat", "Tiket Pesawat ke Jepang (One-Way)", 8_500_000L, "Garuda / ANA / Japan Airlines / Batik"),
        DepartureBillingItem("asuransi", "Asuransi Perjalanan & Perlindungan SSW", 2_000_000L, "Proteksi keselamatan & kerja luar negeri"),
        DepartureBillingItem("mcu_final", "MCU Final Pra-Keberangkatan & Vaksin", 1_500_000L, "Standar RS Imigrasi Jepang"),
        DepartureBillingItem("legalitas_epmi", "E-PMI / KTKLN & Penanganan BP2MI", 5_000_000L, "SISKOP2MI, legalisir notaris & materai"),
        DepartureBillingItem("orientasi_lpk", "Handling LPK, Airport & PAP", 3_500_000L, "Penjemputan pihak Kumiai/TSK Jepang")
    )

    fun calculateTrainingFinancing(
        packageId: String,
        schemeId: String,
        customCost: Long? = null
    ): TrainingFinancingCalculation {
        val pkg = TRAINING_PACKAGES_LPK.firstOrNull { it.id == packageId } ?: TRAINING_PACKAGES_LPK.first()
        val scheme = PAYMENT_SCHEMES_LPK.firstOrNull { it.id == schemeId } ?: PAYMENT_SCHEMES_LPK[1]
        val biayaTotal = if (customCost != null && customCost > 0) customCost else pkg.biayaStandar

        val dp = ((biayaTotal * scheme.dpPersen) / 100.0).roundToLong()
        val pokok = max(0L, biayaTotal - dp)
        val bunga = ((pokok * scheme.bungaPersen) / 100.0).roundToLong()
        val totalCicilan = pokok + bunga
        val totalSemua = dp + totalCicilan
        val tenor = scheme.tenorDefaultBulan
        val angsuran = if (tenor > 0) (totalCicilan.toDouble() / tenor).roundToLong() else 0L

        val jadwal = mutableListOf<TermScheduleItem>()
        if (scheme.id == "CASH_LUNAS") {
            jadwal.add(
                TermScheduleItem(
                    terminKe = 1,
                    labelTermin = "Pelunasan Penuh (100%)",
                    jadwalWaktu = "Saat Pendaftaran / Masuk Kelas",
                    persentase = 100,
                    nominal = biayaTotal,
                    sisaBiaya = 0L,
                    keterangan = "Lunas di awal tanpa bunga (0%)"
                )
            )
        } else {
            if (dp > 0L) {
                jadwal.add(
                    TermScheduleItem(
                        terminKe = 0,
                        labelTermin = "Uang Muka (DP ${scheme.dpPersen}%)",
                        jadwalWaktu = "Saat Pendaftaran / Masuk Asrama",
                        persentase = scheme.dpPersen,
                        nominal = dp,
                        sisaBiaya = totalCicilan,
                        keterangan = "Pembayaran awal sebelum kelas dimulai"
                    )
                )
            }
            var sisa = totalCicilan
            for (i in 1..tenor) {
                val nom = if (i == tenor) sisa else angsuran
                sisa = max(0L, sisa - nom)
                jadwal.add(
                    TermScheduleItem(
                        terminKe = i,
                        labelTermin = "Angsuran Bulan ke-$i",
                        jadwalWaktu = "Bulan ke-$i Masa Pembelajaran",
                        persentase = ((100 - scheme.dpPersen).toDouble() / tenor).roundToInt(),
                        nominal = nom,
                        sisaBiaya = sisa,
                        keterangan = if (scheme.bungaPersen > 0) {
                            "Cicilan + Bunga ${scheme.bungaPersen}% ($i/$tenor)"
                        } else {
                            "Cicilan Bertahap Bunga 0% ($i/$tenor)"
                        }
                    )
                )
            }
        }

        return TrainingFinancingCalculation(
            packageInfo = pkg,
            scheme = scheme,
            biayaTotal = biayaTotal,
            uangMukaDp = dp,
            pokokCicilan = pokok,
            persentaseBunga = scheme.bungaPersen,
            nominalBunga = bunga,
            totalKewajibanCicilan = totalCicilan,
            totalBiayaDanBunga = totalSemua,
            tenorBulan = tenor,
            angsuranPerBulan = angsuran,
            jadwalTermin = jadwal
        )
    }

    fun calculateDepartureFinancing(
        skema: String,
        biayaKeberangkatan: Long = 25_000_000L,
        tenorBulanChoice: Int = 12,
        estimasiGajiYen: Long = 205_000L,
        kurs: Int = ESTIMATED_KURS_JPY_IDR
    ): DepartureFinancingSimulation {
        val total = max(0L, biayaKeberangkatan)
        val ratio = total.toDouble() / 25_000_000.0
        val billing = DEFAULT_DEPARTURE_BILLING_ITEMS.map {
            it.copy(nominal = (it.nominal * ratio).roundToLong())
        }

        return if (skema == "DANA_MANDIRI") {
            val t1 = (total * 0.40).roundToLong()
            val t2 = (total * 0.35).roundToLong()
            val t3 = max(0L, total - t1 - t2)
            DepartureFinancingSimulation(
                skema = "DANA_MANDIRI",
                skemaLabel = "DANA MANDIRI (Bebas Potongan Gaji)",
                biayaTotal = total,
                uangMukaDp = total,
                plafondDanaTalang = 0L,
                tenorBulan = 0,
                angsuranPerBulanIdr = 0L,
                angsuranPerBulanYen = 0L,
                kursJpyIdr = kurs,
                estimasiGajiYen = estimasiGajiYen,
                sisaGajiBersihYen = estimasiGajiYen,
                komponenBilling = billing,
                jadwalTermin = listOf(
                    TermScheduleItem(1, "Termin 1: Terbit CoE", "Saat CoE dari Imigrasi Jepang", 40, t1, total - t1, "Legalitas & dokumen imigrasi"),
                    TermScheduleItem(2, "Termin 2: Terbit Visa SSW", "Saat Paspor & Visa Terbit", 35, t2, t3, "Visa, asuransi & MCU final"),
                    TermScheduleItem(3, "Termin 3: Tiket & Terbang", "Maks. H-7 Keberangkatan", 25, t3, 0L, "Tiket pesawat, e-PMI & handling")
                ),
                rincianCicilanJepang = emptyList()
            )
        } else {
            val tenor = if (tenorBulanChoice > 0) tenorBulanChoice else 12
            val angsuranIdr = (total.toDouble() / tenor).roundToLong()
            val angsuranYen = (angsuranIdr.toDouble() / kurs).roundToLong()
            val sisaGaji = max(0L, estimasiGajiYen - angsuranYen)
            var sisaTalangan = total
            val rows = (1..tenor).map { bulan ->
                val nom = if (bulan == tenor) sisaTalangan else angsuranIdr
                sisaTalangan = max(0L, sisaTalangan - nom)
                DepartureCicilanRow(
                    bulanKe = bulan,
                    angsuranIdr = nom,
                    angsuranYen = (nom.toDouble() / kurs).roundToLong(),
                    sisaTalanganIdr = sisaTalangan,
                    keterangan = "Potong Gaji Jepang Bulan ke-$bulan"
                )
            }
            DepartureFinancingSimulation(
                skema = "DANA_TALANG_100",
                skemaLabel = "DANA TALANG 100% (DP 0 / Potong Gaji)",
                biayaTotal = total,
                uangMukaDp = 0L,
                plafondDanaTalang = total,
                tenorBulan = tenor,
                angsuranPerBulanIdr = angsuranIdr,
                angsuranPerBulanYen = angsuranYen,
                kursJpyIdr = kurs,
                estimasiGajiYen = estimasiGajiYen,
                sisaGajiBersihYen = sisaGaji,
                komponenBilling = billing,
                jadwalTermin = listOf(
                    TermScheduleItem(1, "Pra-Keberangkatan (DP Rp 0)", "CoE, Visa & Tiket", 0, 0L, total, "Ditalangi penuh LPK IJEF"),
                    TermScheduleItem(2, "Cicilan Potong Gaji ($tenor Bln)", "Mulai Bulan ke-1 di Jepang", 100, total, 0L, "${formatRupiah(angsuranIdr)} (± ${formatYen(angsuranYen)})/bln")
                ),
                rincianCicilanJepang = rows
            )
        }
    }

    fun getApprovalStageInfo(status: String, lang: AppLanguage = AppLanguage.ID): ApprovalStageInfo {
        val ja = lang == AppLanguage.JA
        return when (status) {
            "PENGAJUAN" -> ApprovalStageInfo(
                1,
                if (ja) "生徒・申請者による申請" else "Pengajuan Pemohon / Siswa",
                if (ja) "段階 1/4: 申請者" else "Tahap 1/4: Siswa / Pemohon",
                if (ja) "LPK管理者" else "Admin LPK",
                0.25f
            )
            "VERIFIKASI_ADMIN" -> ApprovalStageInfo(
                2,
                if (ja) "LPK管理者確認済" else "Terverifikasi Admin LPK",
                if (ja) "段階 2/4: 管理者" else "Tahap 2/4: Admin LPK",
                if (ja) "マネージャー" else "User Manager",
                0.50f
            )
            "APPROVAL_MANAGER" -> ApprovalStageInfo(
                3,
                if (ja) "マネージャー承認済" else "Disetujui User Manager",
                if (ja) "段階 3/4: マネージャー" else "Tahap 3/4: User Manager",
                if (ja) "統括本部長 (GM)" else "General Manager",
                0.75f
            )
            "DISETUJUI" -> ApprovalStageInfo(
                4,
                if (ja) "最終承認済 (完了)" else "Disetujui Final (GM)",
                if (ja) "段階 4/4: 完了" else "Tahap 4/4: GM (Final)",
                if (ja) "実行済" else "Selesai / Pencairan",
                1.0f
            )
            "DITOLAK" -> ApprovalStageInfo(
                0,
                if (ja) "却下" else "Pengajuan Ditolak",
                if (ja) "却下" else "Ditolak",
                "-",
                0f
            )
            else -> ApprovalStageInfo(
                0,
                if (ja) "ドラフト" else "Draft Pengajuan",
                if (ja) "ドラフト" else "Draft",
                if (ja) "申請者" else "Pemohon",
                0.10f
            )
        }
    }

    fun calculateDiscResult(
        siswaId: String,
        namaSiswa: String,
        mostSelections: Map<Int, String>
    ): AsesmenDisc {
        var countD = 0
        var countI = 0
        var countS = 0
        var countC = 0

        DISC_QUESTIONS.forEach { qSet ->
            val choiceId = mostSelections[qSet.setNumber] ?: return@forEach
            val choice = qSet.choices.firstOrNull { it.id == choiceId } ?: return@forEach
            when (choice.mostTrait) {
                "D" -> countD++
                "I" -> countI++
                "S" -> countS++
                "C" -> countC++
            }
        }

        val sorted = listOf(
            "Dominance" to countD,
            "Influence" to countI,
            "Steadiness" to countS,
            "Compliance" to countC
        ).sortedByDescending { it.second }

        val dominant = sorted[0].first
        val secondary = if (sorted[1].second > 0) sorted[1].first else "None"

        val (desc, roles) = when (dominant) {
            "Dominance" -> "Berfokus pada hasil, tegas dalam mengambil keputusan, berani menghadapi tantangan, dan memiliki jiwa kepemimpinan." to listOf(
                "Leader / Supervisor Tim", "Technical Specialist", "Manufaktur & Alat Berat", "Project Coordinator"
            )
            "Influence" -> "Komunikatif, persuasif, antusias, mudah beradaptasi, dan efektif membangun jejaring lintas budaya." to listOf(
                "Hospitality / Perhotelan", "Public Relations / Humas", "Customer Service", "Pemandu / Translator"
            )
            "Steadiness" -> "Sabar, kooperatif, loyal, konsisten menjalankan prosedur, serta menjaga keharmonisan tim." to listOf(
                "Kaigo (Caregiver)", "Operator Produksi Presisi", "Quality Control", "Administrasi LPK"
            )
            else -> "Teliti, analitis, patuh pada standar operasional (SOP), dan mengutamakan akurasi tinggi." to listOf(
                "Teknisi Presisi & CAD", "Quality Assurance", "Finance & Accounting", "Auditor Mutu"
            )
        }

        return AsesmenDisc(
            id = "DISC-${System.currentTimeMillis()}",
            siswaId = siswaId,
            namaSiswa = namaSiswa,
            scoreD = countD,
            scoreI = countI,
            scoreS = countS,
            scoreC = countC,
            dominantType = dominant,
            secondaryType = secondary,
            description = desc,
            recommendedRoles = roles,
            createdAt = "2026-12-30"
        )
    }

    fun gradePsikotes(
        siswaId: String,
        namaSiswa: String,
        userAnswers: Map<Int, String>
    ): AsesmenPsikotes {
        var total = 0
        var analogi = 0
        var logika = 0
        var verbal = 0
        var spasial = 0

        PSIKOTES_QUESTIONS.forEach { q ->
            if (userAnswers[q.id] == q.correctAnswer) {
                total++
                when (q.category) {
                    "Analogi Kata" -> analogi++
                    "Logika Matematika" -> logika++
                    "Penalaran Verbal" -> verbal++
                    "Penalaran Spasial & Abstrak" -> spasial++
                }
            }
        }

        val totalQ = PSIKOTES_QUESTIONS.size
        val pct = ((total.toDouble() / totalQ) * 100.0).roundToInt()
        val status = if (total >= 30) "LULUS" else "TIDAK LULUS"

        return AsesmenPsikotes(
            id = "PSI-${System.currentTimeMillis()}",
            siswaId = siswaId,
            namaSiswa = namaSiswa,
            totalCorrect = total,
            totalQuestions = totalQ,
            scorePercentage = pct,
            statusKelulusan = status,
            analogiKata = analogi,
            logikaMatematika = logika,
            penalaranVerbal = verbal,
            penalaranSpasial = spasial,
            createdAt = "2026-12-30"
        )
    }

    fun calculateBmi(heightCm: Int, weightKg: Int): Double {
        if (heightCm <= 0 || weightKg <= 0) return 0.0
        val hM = heightCm / 100.0
        return ((weightKg / (hM * hM)) * 10.0).roundToInt() / 10.0
    }

    fun formatRupiah(amount: Long): String {
        val nf = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
        return "Rp ${nf.format(amount)}"
    }

    fun formatYen(amount: Long): String {
        val nf = NumberFormat.getNumberInstance(Locale.JAPAN)
        return "¥${nf.format(amount)}"
    }
}
