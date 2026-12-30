package com.example.data.seed

import com.example.data.model.DiscQuestionChoice
import com.example.data.model.DiscQuestionSet
import com.example.data.model.PsikotesOption
import com.example.data.model.PsikotesQuestion

private fun dChoice(id: String, text: String, trait: String) =
    DiscQuestionChoice(id = id, text = text, mostTrait = trait, leastTrait = trait)

val DISC_QUESTIONS: List<DiscQuestionSet> = listOf(
    DiscQuestionSet(1, listOf(
        dChoice("1a", "Gampang bergaul, ramah, dan ramah tamah", "I"),
        dChoice("1b", "Membawa kepercayaan diri dan keberanian tinggi", "D"),
        dChoice("1c", "Sabar, tenang, dan dapat diandalkan", "S"),
        dChoice("1d", "Rapi, cermat, dan berpegang pada aturan", "C")
    )),
    DiscQuestionSet(2, listOf(
        dChoice("2a", "Suka memimpin dan mengambil keputusan dengan cepat", "D"),
        dChoice("2b", "Suka menghibur, membangkitkan semangat orang lain", "I"),
        dChoice("2c", "Penyayang, suka membantu, dan setia kawan", "S"),
        dChoice("2d", "Suka menganalisis data dan fakta secara detail", "C")
    )),
    DiscQuestionSet(3, listOf(
        dChoice("3a", "Menerima keadaan dan tidak suka konflik", "S"),
        dChoice("3b", "Kritis, teliti, dan mengutamakan kualitas kerja", "C"),
        dChoice("3c", "Komunikatif dan pandai meyakinkan orang lain", "I"),
        dChoice("3d", "Tegas, kompetitif, dan berfokus pada hasil akhir", "D")
    )),
    DiscQuestionSet(4, listOf(
        dChoice("4a", "Berhati-hati dan menyukai standar kerja yang tinggi", "C"),
        dChoice("4b", "Penuh energi, antusias, dan ekspresif", "I"),
        dChoice("4c", "Pantang menyerah dan siap menghadapi tantangan besar", "D"),
        dChoice("4d", "Pendengar yang baik dan suka bekerja konsisten", "S")
    )),
    DiscQuestionSet(5, listOf(
        dChoice("5a", "Suka mempengaruhi orang lain untuk mencapai tujuan", "I"),
        dChoice("5b", "Metodis, sistematis, dan patuh pada pedoman", "C"),
        dChoice("5c", "Mandiri dan tidak takut mengambil risiko", "D"),
        dChoice("5d", "Menghindari ketegangan dan menjaga keharmonisan tim", "S")
    )),
    DiscQuestionSet(6, listOf(
        dChoice("6a", "Berpegang teguh pada prosedur yang teruji", "C"),
        dChoice("6b", "Penuh empati dan mengutamakan kerja sama tim", "S"),
        dChoice("6c", "Berani bertindak dan langsung mengejar target", "D"),
        dChoice("6d", "Menarik perhatian dan membuat suasana hidup", "I")
    )),
    DiscQuestionSet(7, listOf(
        dChoice("7a", "Bersikap manis, santun, dan mudah didekati", "S"),
        dChoice("7b", "Inspiratif dan penuh dengan ide-ide baru", "I"),
        dChoice("7c", "Logis dan bertindak berdasarkan instruksi yang jelas", "C"),
        dChoice("7d", "Suka mengendalikan situasi dan menyelesaikan masalah", "D")
    )),
    DiscQuestionSet(8, listOf(
        dChoice("8a", "Optimis dan memandang masa depan secara positif", "I"),
        dChoice("8b", "Keras kepala dalam mencapai target (Direct)", "D"),
        dChoice("8c", "Dapat dipercaya dan menjalankan rutinitas dengan stabil", "S"),
        dChoice("8d", "Presisi, akurat, dan menghindari kesalahan sekecil apa pun", "C")
    )),
    DiscQuestionSet(9, listOf(
        dChoice("9a", "Suka membantu orang lain tanpa pamrih", "S"),
        dChoice("9b", "Cepat tanggap dan efisien dalam menyelesaikan pekerjaan", "D"),
        dChoice("9c", "Pandai berbicara dan mudah mencari teman baru", "I"),
        dChoice("9d", "Meneliti detail sebelum membuat keputusan", "C")
    )),
    DiscQuestionSet(10, listOf(
        dChoice("10a", "Disiplin tinggi dan taat pada jadwal kerja", "C"),
        dChoice("10b", "Berani memimpin kelompok menuju perubahan", "D"),
        dChoice("10c", "Sabar menghadapi tekanan dan pendengar yang tekun", "S"),
        dChoice("10d", "Riang, fleksibel, dan pandai mencairkan suasana", "I")
    )),
    DiscQuestionSet(11, listOf(
        dChoice("11a", "Inovatif dan tidak suka dibatasi aturan kaku", "I"),
        dChoice("11b", "Komitmen tinggi terhadap ketepatan tugas", "C"),
        dChoice("11c", "Tenang dan stabil menghadapi situasi sulit", "S"),
        dChoice("11d", "Menuntut efisiensi tinggi dan keunggulan", "D")
    )),
    DiscQuestionSet(12, listOf(
        dChoice("12a", "Ramah dan memotivasi rekan kerja", "I"),
        dChoice("12b", "Penuh pertimbangan sebelum bertindak", "C"),
        dChoice("12c", "Pekerja keras yang konsisten dan suportif", "S"),
        dChoice("12d", "Proaktif dan berfokus pada hasil konkret", "D")
    )),
    DiscQuestionSet(13, listOf(
        dChoice("13a", "Menginginkan lingkungan yang aman dan terprediksi", "S"),
        dChoice("13b", "Mandiri dan menyelesaikan hambatan secara independen", "D"),
        dChoice("13c", "Suka berdiskusi dan berbagi ide dengan banyak orang", "I"),
        dChoice("13d", "Sangat teratur dan mementingkan akurasi", "C")
    )),
    DiscQuestionSet(14, listOf(
        dChoice("14a", "Analitis dan suka memecahkan rumusan masalah", "C"),
        dChoice("14b", "Persuasif dan suka menginspirasi tim", "I"),
        dChoice("14c", "Konstan, sabar, dan setia pada organisasi", "S"),
        dChoice("14d", "Dominan dan suka mengambil alih tanggung jawab", "D")
    )),
    DiscQuestionSet(15, listOf(
        dChoice("15a", "Cepat mengambil peluang di tengah risiko", "D"),
        dChoice("15b", "Bersahabat dan pandai membangun jaringan relasi", "I"),
        dChoice("15c", "Kooperatif dan mengutamakan kenyamanan tim", "S"),
        dChoice("15d", "Memastikan semua langkah sesuai standar operasional", "C")
    )),
    DiscQuestionSet(16, listOf(
        dChoice("16a", "Perfeksionis dan memperhatikan hal-hal kecil", "C"),
        dChoice("16b", "Tenang dan tidak gampang terpancing emosi", "S"),
        dChoice("16c", "Suka menjadi pusat perhatian dan spontan", "I"),
        dChoice("16d", "Tegas dan berani membuat keputusan mendesak", "D")
    )),
    DiscQuestionSet(17, listOf(
        dChoice("17a", "Penuh energi dan selalu ceria", "I"),
        dChoice("17b", "Fokus pada pencapaian target dan tenggat waktu", "D"),
        dChoice("17c", "Sabar, dapat diandalkan, dan setia", "S"),
        dChoice("17d", "Skeptis, obyektif, dan menguji kebenaran fakta", "C")
    )),
    DiscQuestionSet(18, listOf(
        dChoice("18a", "Mudah menyesuaikan diri dan diplomatis", "S"),
        dChoice("18b", "Suka tantangan baru yang memicu adrenalin", "D"),
        dChoice("18c", "Pandai mencairkan suasana dengan humor", "I"),
        dChoice("18d", "Teliti dan mematuhi batas spesifikasi", "C")
    )),
    DiscQuestionSet(19, listOf(
        dChoice("19a", "Teratur dan selalu mengikuti petunjuk kerja", "C"),
        dChoice("19b", "Komunikatif dan menarik minat pendengar", "I"),
        dChoice("19c", "Penuh dorongan untuk menguasai kompetensi baru", "D"),
        dChoice("19d", "Setia, rendah hati, dan suka membantu", "S")
    )),
    DiscQuestionSet(20, listOf(
        dChoice("20a", "Suka memberi arahan dan instruksi pada anggota tim", "D"),
        dChoice("20b", "Hangat, ramah, dan pandai bersosialisasi", "I"),
        dChoice("20c", "Konsisten, sabar, dan menyukai stabilitas", "S"),
        dChoice("20d", "Kritis, cermat, dan berpegang pada standar mutu", "C")
    )),
    DiscQuestionSet(21, listOf(
        dChoice("21a", "Suka berimprovisasi dan berinteraksi luas", "I"),
        dChoice("21b", "Menyukai kerapian dan keteraturan data", "C"),
        dChoice("21c", "Berani bertindak dan tidak ragu memimpin", "D"),
        dChoice("21d", "Pendengar baik yang menjaga ketenangan lingkungan", "S")
    )),
    DiscQuestionSet(22, listOf(
        dChoice("22a", "Mencari kepastian dan keamanan jangka panjang", "S"),
        dChoice("22b", "Suka hasil instan dan kemajuan nyata", "D"),
        dChoice("22c", "Mampu mempengaruhi pendapat orang lain", "I"),
        dChoice("22d", "Akurat dan konsisten dalam perhitungan", "C")
    )),
    DiscQuestionSet(23, listOf(
        dChoice("23a", "Sangat teliti dan disiplin dengan standar resmi", "C"),
        dChoice("23b", "Menyenangkan, berwawasan luas, dan atraktif", "I"),
        dChoice("23c", "Kompetitif dan selalu ingin menang", "D"),
        dChoice("23d", "Sabar, toleran, dan mementingkan kebersamaan", "S")
    )),
    DiscQuestionSet(24, listOf(
        dChoice("24a", "Penyabar dan mengutamakan kenyamanan bersama", "S"),
        dChoice("24b", "Proaktif dan tidak menunda pekerjaan", "D"),
        dChoice("24c", "Penuh semangat, optimis, dan populer", "I"),
        dChoice("24d", "Berpatokan pada logika, fakta, dan bukti sah", "C")
    ))
)

private fun pq(id: Int, cat: String, q: String, a: String, b: String, c: String, d: String, e: String, ans: String) =
    PsikotesQuestion(
        id = id,
        category = cat,
        question = q,
        options = listOf(
            PsikotesOption("A", a),
            PsikotesOption("B", b),
            PsikotesOption("C", c),
            PsikotesOption("D", d),
            PsikotesOption("E", e)
        ),
        correctAnswer = ans
    )

val PSIKOTES_QUESTIONS: List<PsikotesQuestion> = listOf(
    // 1-15: Analogi Kata
    pq(1, "Analogi Kata", "API : PANAS = ES : ...", "BEKU", "DINGIN", "AIR", "BASAH", "MENCAIR", "B"),
    pq(2, "Analogi Kata", "MOBIL : BENSIN = MANUSIA : ...", "MAKANAN", "MINUMAN", "ENERGI", "BERNAPAS", "DARAH", "A"),
    pq(3, "Analogi Kata", "KERTAS : PENA = PAPAN TULIS : ...", "PENGHAPUS", "KAPUR", "MEJA", "BENSIN", "PENSIL", "B"),
    pq(4, "Analogi Kata", "KAPAL : NAKHODA = PESAWAT : ...", "MASINIS", "SOPIR", "PILOT", "PRAMUGARI", "KAPTEN", "C"),
    pq(5, "Analogi Kata", "DOKTER : RUMAH SAKIT = GURU : ...", "MURID", "PERPUSTAKAAN", "SEKOLAH", "KELAS", "BUKU", "C"),
    pq(6, "Analogi Kata", "HAUS : MINUM = LAPAR : ...", "MASAK", "MAKAN", "KENYANG", "RESTORAN", "BUAH", "B"),
    pq(7, "Analogi Kata", "PENJAHIT : BAJU = TUKANG KAYU : ...", "GERGAJI", "MEBEL / LEMARI", "POHON", "PAKU", "RUMAH", "B"),
    pq(8, "Analogi Kata", "SINGA : RUSA = KUCING : ...", "ANJING", "TIKUS", "SUSU", "IKAN", "HARIMAU", "B"),
    pq(9, "Analogi Kata", "PANAS : DINGIN = TINGGI : ...", "BESAR", "PANJANG", "PENDEK", "KECIL", "DALAM", "C"),
    pq(10, "Analogi Kata", "MATA : LIHAT = TELINGA : ...", "BICARA", "DENGAR", "SUARA", "CIDUK", "BISIK", "B"),
    pq(11, "Analogi Kata", "HUTAN : POHON = PANTAI : ...", "AIR", "PASIR", "IKAN", "OMBAK", "PERAHU", "B"),
    pq(12, "Analogi Kata", "INDONESIA : JAKARTA = JEPANG : ...", "OSAKA", "TOKYO", "KYOTO", "SEOUL", "BEIJING", "B"),
    pq(13, "Analogi Kata", "MALAM : BULAN = SIANG : ...", "AWAN", "MATAHARI", "BINTANG", "LANGIT", "CERAH", "B"),
    pq(14, "Analogi Kata", "SEPATU : KAKI = TOPI : ...", "RAMBUT", "KEPALA", "LEHER", "MATA", "WAJAH", "B"),
    pq(15, "Analogi Kata", "DESA : PETANI = KOTA : ...", "PABRIK", "KARYAWAN / PEGAWAI", "GEDUNG", "GUBERNUR", "JALAN", "B"),
    // 16-30: Logika Matematika
    pq(16, "Logika Matematika", "Berapakah angka berikutnya: 2, 4, 8, 16, 32, ...?", "48", "50", "64", "72", "100", "C"),
    pq(17, "Logika Matematika", "Berapakah angka selanjutnya: 100, 95, 85, 70, 50, ...?", "35", "30", "25", "20", "15", "C"),
    pq(18, "Logika Matematika", "Berapakah hasil dari 15 x 8 + 40 / 5?", "128", "120", "136", "144", "112", "A"),
    pq(19, "Logika Matematika", "5 pekerja selesai dalam 12 hari. Berapa hari jika 10 pekerja?", "24 Hari", "12 Hari", "6 Hari", "8 Hari", "4 Hari", "C"),
    pq(20, "Logika Matematika", "Lanjutkan deret berikut: 3, 7, 15, 31, 63, ...?", "95", "127", "120", "128", "150", "B"),
    pq(21, "Logika Matematika", "Harga beli Rp 200.000, untung 15%. Harga jualnya?", "Rp 215.000", "Rp 220.000", "Rp 230.000", "Rp 240.000", "Rp 250.000", "C"),
    pq(22, "Logika Matematika", "Berapakah 25% dari Rp 800.000?", "Rp 150.000", "Rp 200.000", "Rp 250.000", "Rp 300.000", "Rp 400.000", "B"),
    pq(23, "Logika Matematika", "Lanjutkan deret huruf: A, C, E, G, I, ...?", "J", "K", "L", "M", "N", "B"),
    pq(24, "Logika Matematika", "Berapa angka selanjutnya: 1, 1, 2, 3, 5, 8, 13, ...?", "18", "20", "21", "24", "26", "C"),
    pq(25, "Logika Matematika", "Jika x = 4 dan y = 3, berapa nilai 2x² + 3y?", "35", "41", "25", "39", "50", "B"),
    pq(26, "Logika Matematika", "Rata-rata dari 12, 16, 20, 24, 28 adalah:", "18", "20", "22", "24", "26", "B"),
    pq(27, "Logika Matematika", "Lanjutkan deret: 81, 27, 9, 3, ...?", "0", "1", "2", "-1", "1/3", "B"),
    pq(28, "Logika Matematika", "Selisih antara 3/4 dan 1/2 adalah:", "1/8", "1/4", "1/2", "2/3", "1/3", "B"),
    pq(29, "Logika Matematika", "Jarak 180 km ditempuh dalam 3 jam. Kecepatan rata-rata:", "50 km/jam", "55 km/jam", "60 km/jam", "65 km/jam", "70 km/jam", "C"),
    pq(30, "Logika Matematika", "Deret: 5, 10, 15, 25, 40, 65, ... adalah:", "85", "95", "105", "115", "120", "C"),
    // 31-40: Penalaran Verbal
    pq(31, "Penalaran Verbal", "Semua siswa LPK IJEF wajib simulasi tes. Budi siswa LPK IJEF. Kesimpulan:", "Budi mungkin tidak ikut", "Budi wajib mengikuti simulasi tes", "Budi lulus tes", "Semua peserta adalah Budi", "Tidak ada kesimpulan", "B"),
    pq(32, "Penalaran Verbal", "Semua kendaraan bermotor beroda. Sepeda bukan kendaraan bermotor. Kesimpulan:", "Sepeda tanpa roda", "Sepeda beroda dua", "Sepeda tidak termasuk kendaraan bermotor dimaksud", "Semua roda bermotor", "Sepeda kendaraan cepat", "C"),
    pq(33, "Penalaran Verbal", "Kata yang TIDAK termasuk kelompok:", "MANGGA", "APEL", "PISANG", "BAYAM", "JERUK", "D"),
    pq(34, "Penalaran Verbal", "Kata yang TIDAK sekelompok:", "JAKARTA", "TOKYO", "LONDON", "PARIS", "BALI", "E"),
    pq(35, "Penalaran Verbal", "Antonim kata SKEPTIS:", "RAGU-RAGU", "CURIGA", "YAKIN / OPTIMIS", "ACUH", "KRITIS", "C"),
    pq(36, "Penalaran Verbal", "Sinonim kata KREDIBEL:", "DAPAT DIPERCAYA", "MAHAL", "HEROIK", "RAGU-RAGU", "LAMA", "A"),
    pq(37, "Penalaran Verbal", "Jika hujan, jalanan licin. Hari ini jalanan licin. Kesimpulan:", "Pasti hujan deras", "Mungkin hujan atau ada penyebab lain", "Tidak pernah hujan", "Licin bikin hujan", "Jalanan tidak licin", "B"),
    pq(38, "Penalaran Verbal", "Susunan logis: makanan - bergizi - kesehatan - menjaga - dapat", "Makanan bergizi dapat menjaga kesehatan", "Menjaga makanan dapat kesehatan bergizi", "Kesehatan bergizi dapat menjaga makanan", "Bergizi makanan menjaga dapat kesehatan", "Dapat makanan bergizi kesehatan menjaga", "A"),
    pq(39, "Penalaran Verbal", "Hubungan setara TELESKOP : BINTANG:", "MIKROSKOP : BAKTERI", "KACAMATA : BUKU", "KAMERA : FOTO", "LUP : MATA", "JAM : WAKTU", "A"),
    pq(40, "Penalaran Verbal", "Sebagian lulusan LPK bekerja di Jepang. Semua yang bekerja di Jepang bersertifikat bahasa. Kesimpulan:", "Semua lulusan bersertifikat", "Sebagian lulusan LPK memiliki sertifikat bahasa", "Tidak ada yang bersertifikat", "Semua bersertifikat lulusan LPK", "Semua bukan lulusan LPK", "B"),
    // 41-50: Penalaran Spasial & Abstrak
    pq(41, "Penalaran Spasial & Abstrak", "Kubus diputar 90° ke kanan dan 180° ke atas. Sisi paling depan?", "Sisi Atas Awal", "Sisi Bawah Awal", "Sisi Kiri Awal", "Sisi Kanan Awal", "Sisi Belakang Awal", "B"),
    pq(42, "Penalaran Spasial & Abstrak", "Jaring-jaring 6 persegi sama besar dilipat membentuk:", "Piramida", "Kubus", "Tabung", "Prisma Segitiga", "Kerucut", "B"),
    pq(43, "Penalaran Spasial & Abstrak", "Pola: Lingkaran → Segitiga → Persegi → Segilima → ...", "Segienam (Hexagon)", "Oval", "Segidelapan", "Bintang", "Jajaran Genjang", "A"),
    pq(44, "Penalaran Spasial & Abstrak", "Jumlah sudut dalam sebuah segitiga:", "90 Derajat", "180 Derajat", "270 Derajat", "360 Derajat", "540 Derajat", "B"),
    pq(45, "Penalaran Spasial & Abstrak", "Cerminan horizontal huruf F ke kanan adalah:", "F tegak lurus", "F terbalik menyamping", "F terbalik ke bawah", "Huruf E", "Huruf T", "B"),
    pq(46, "Penalaran Spasial & Abstrak", "Bangun yang TIDAK simetris lipat:", "Persegi", "Lingkaran", "Segitiga Sama Sisi", "Segitiga Sembarang", "Persegi Panjang", "D"),
    pq(47, "Penalaran Spasial & Abstrak", "Sudut terkecil jarum jam pukul 03.00:", "45 Derajat", "60 Derajat", "90 Derajat", "120 Derajat", "180 Derajat", "C"),
    pq(48, "Penalaran Spasial & Abstrak", "Lingkaran dibagi 8 sama besar. Sudut tiap bagian:", "30 Derajat", "45 Derajat", "60 Derajat", "75 Derajat", "90 Derajat", "B"),
    pq(49, "Penalaran Spasial & Abstrak", "Kompas ke Utara diputar 135° searah jarum jam menunjuk ke:", "Timur", "Tenggara", "Selatan", "Barat Daya", "Timur Laut", "B"),
    pq(50, "Penalaran Spasial & Abstrak", "Jumlah simetri lipat sebuah Persegi:", "1", "2", "3", "4", "8", "D")
)
