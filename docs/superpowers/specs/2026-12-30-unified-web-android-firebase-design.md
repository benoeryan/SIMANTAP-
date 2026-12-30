# Desain Arsitektur Terpadu Web & Native Android — SIMANTAP LPK IJEF CORP

**Tanggal:** 2026-12-30  
**Status:** Draft (menunggu persetujuan pengguna)  
**Pendekatan Terpilih:** Pendekatan A — Satu Database Firestore `(default)` & Koleksi Global Bersama

---

## 1. Tujuan & Latar Belakang

Repositori `benoeryan/SIMANTAP-` saat ini terpecah dan tidak bisa di-build karena:
1. Pada commit `555d9e5`, **224 file aplikasi web React/Vite** (~144.000 baris: `index.html`, `src/App.tsx`, `src/main.tsx`, `src/index.css`, `src/lib/firebase.ts`, `src/lib/supabase.ts`, `server.ts`, `firestore_backup.json`, dll.) terhapus saat proyek native Android (Kotlin + Jetpack Compose) dimasukkan.
2. Commit `5d427ed`–`559d047` mengembalikan sebagian file web ([Admin2CVPortalView.tsx](file:///home/antigravity/benoeryan/SIMANTAP-/src/components/cvportal/Admin2CVPortalView.tsx), [netlify.toml](file:///home/antigravity/benoeryan/SIMANTAP-/netlify.toml)), namun `package.json`, `tsconfig.json`, dan `vite.config.ts` yang ditambahkan memakai versi lama (React 18, Firebase 10, Vite 5) yang tidak cocok dengan dependensi asli di commit `97099f2` (React 19, Firebase 12, Vite 6, Tailwind 4, Supabase, Gemini AI, Express).
3. Versi Web (`97099f2`) dan Native Android (`HEAD`) menggunakan **database Firestore, pola koleksi, format timestamp, dan allowlist SuperAdmin yang berbeda**.

Tujuan perubahan ini adalah memulihkan aplikasi **Web React/Vite** secara utuh (dengan mempertahankan pembaruan terbaru), menyatukan **Web & Native Android** ke **satu skema Firebase Firestore & Storage**, mengamankan aturan akses, dan memastikan seluruh integrasi yang sudah ada di proyek terhubung rapi serta terverifikasi build-nya.

## 2. Goals, Non-Goals, & Anti-Goals

**Goals:**
- Memulihkan 224 file aplikasi web dari commit `97099f2` sambil mempertahankan pembaruan terbaru (`Brand & Appearance Studio` tab dan pembersihan dashboard di [Admin2CVPortalView.tsx](file:///home/antigravity/benoeryan/SIMANTAP-/src/components/cvportal/Admin2CVPortalView.tsx), plus [public/manifest.json](file:///home/antigravity/benoeryan/SIMANTAP-/public/manifest.json)).
- Menyatukan Web & Native Android pada **satu database Firestore `(default)`** di project `simantap-ijef` dengan **koleksi global bersama** dan kontrak data kompatibel dua arah.
- Menyatukan **Brand & Appearance Studio** pada path global `settings/app_theme_config` sehingga perubahan warna 60-30-10 dan aset branding di Web maupun Android langsung sinkron real-time.
- Menyatukan daftar email **SuperAdmin** di Web (`authUtils.ts`), Android (`SimantapViewModel.kt`), dan `firestore.rules` (termasuk `hokageijefcorp@gmail.com`).
- Mengamankan `firestore.rules` (dikerjakan via subagent spesialis `firestore-rules-author`) dan menyelaraskan `storage.rules`.
- Menjaga integrasi **Firebase** (Auth, Firestore, Storage), **Supabase**, **Gemini API** (`server.ts`), **Google Sheets** (`scripts/parse_sheet.py`), **Netlify**, serta **PWA/Capacitor**.
- Memverifikasi build Web (`tsc --noEmit` & `npm run build`) dan kompilasi Android (`./gradlew :app:compileDebugKotlin`) serta tes unit/rules yang tersedia.

**Non-Goals:**
- Tidak melakukan deployment live ke Netlify, Firebase Hosting/Firestore Rules, atau Google Play dari sesi ini (kredensial `FIREBASE_TOKEN`, `app/google-services.json`, dan token Netlify belum tersedia di VM).
- Tidak memodifikasi data produksi di Firestore/Supabase secara langsung tanpa kredensial dan persetujuan terpisah.
- Tidak menghapus dukungan Capacitor PWA (`capacitor.config.ts`).

**Anti-Goals:**
- Tidak menggunakan `allow read, write: if true;` di `firestore.rules`.
- Tidak membiarkan Android crash akibat deserialisasi `Timestamp` vs `String` saat membaca dokumen yang ditulis oleh Web.
- Tidak mengisolasi data operasional (`calon_siswa`, `jobs`, `lamaran_kerja`, `settings/app_theme_config`) di dalam `users/{uid}/...` karena itu merusak kolaborasi lintas portal (Admin, Marketing, Mitra, Siswa).
- Tidak meng-hardcode rahasia server (`GEMINI_API_KEY`, service account key) ke dalam repo.
- Tidak menyertakan cache `.gradle/` baru atau file build sementara ke git.

## 3. Batasan & Kondisi Environment

- **Toolchain tersedia:** JDK 21, Node.js 22, Bun, Android SDK (`/opt/android-sdk`: platforms 34/35/36, build-tools 33.0.2/34.0.0/35.0.0).
- **Yang belum ada di VM saat ini:**
  - `app/google-services.json` (dibutuhkan oleh plugin `com.google.gms.google-services` untuk build Firebase Android live & `default_web_client_id`).
  - `FIREBASE_TOKEN` / `GOOGLE_APPLICATION_CREDENTIALS` (untuk deploy rules / emulator / upload data live).
  - `GEMINI_API_KEY` (untuk endpoint `/api/admin2/candidates/translate` di `server.ts`).
  - `VITE_SUPABASE_URL` / `VITE_SUPABASE_ANON_KEY` (override env; kode `src/lib/supabase.ts` di `97099f2` memiliki fallback client-side ke proyek Supabase yang sudah terkonfigurasi).
- **Dampak `app/build.gradle.kts`:** `com.google.gms.google-services` saat ini aktif tanpa syarat, sehingga build Gradle Android akan gagal jika `app/google-services.json` belum ada.

## 4. Pendekatan yang Dipertimbangkan

1. **Pendekatan A — Satu Database `(default)` & Koleksi Global Bersama (Dipilih)**
   - Web dipulihkan dari `97099f2` + update terbaru.
   - Android di-refactor untuk mengarah ke database `(default)` project `simantap-ijef` dan koleksi global bersama yang sama dengan Web (termasuk `settings/app_theme_config`).
   - `firestore.rules` diperbarui dengan model autentikasi + RBAC SuperAdmin/Admin/Marketing/Mitra/Siswa.
   - *Alasan dipilih:* Satu-satunya cara agar alur bisnis lintas portal SIMANTAP (Admin ↔ Marketing ↔ Mitra ↔ Siswa) berbagi data yang sama secara real-time di Web maupun Android, sekaligus tetap kompatibel dengan backup 175 kandidat (`firestore_backup.json`).

2. **Pendekatan B — Skema Terisolasi Per-User (`users/{uid}/...`) + Named DB**
   - Mengubah seluruh Web agar memakai named DB AI Studio dan `users/{uid}/...`.
   - *Ditolak:* Merusak kolaborasi lintas akun dan memutus tema global Brand Studio.

3. **Pendekatan C — Web + Capacitor Wrapper Saja**
   - Menghapus pemeliharaan native Android Kotlin.
   - *Ditolak:* Pengguna secara eksplisit meminta Web dan Native Android keduanya berjalan.

## 5. Desain Arsitektur & Skema Satu Firebase

### 5.1 Target Project & Database
- **Project ID:** `simantap-ijef`
- **Database Firestore:** `(default)` pada Web dan Android.
  - Web: `getFirestore(app)` (atau `initializeFirestore(app, { experimentalAutoDetectLongPolling: true })` tanpa `customDbId` kosong).
  - Android: `FirebaseFirestore.getInstance()` (default database), menggantikan `FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))`.
  - [firebase.json](file:///home/antigravity/benoeryan/SIMANTAP-/firebase.json): diarahkan ke database `"(default)"` dengan `rules: "firestore.rules"` serta konfigurasi `storage.rules` dan emulator (`auth`, `firestore`, `storage`).
  - [app/src/main/res/values/firebase_applet_config.xml](file:///home/antigravity/benoeryan/SIMANTAP-/app/src/main/res/values/firebase_applet_config.xml): simpan `firestore_database_id` sebagai `"(default)"` (atau dokumentasikan tidak lagi memakai named DB AI Studio) agar konfigurasi tetap konsisten.

### 5.2 Kontrak Koleksi Kanonik Bersama

| Domain | Koleksi Kanonik Firestore | Pemetaan Android (sebelum → sesudah) | Pemetaan Web (`src/lib/firebase.ts`) | Catatan Doc ID |
|---|---|---|---|---|
| Profil User & Portal Aktif | `users/{uid}` | `users/{uid}` (tetap) | Tambah helper `saveUserProfileToFirestore` / sync di AuthContext jika login Firebase | `{uid}` (Auth UID) |
| Master Calon Siswa | `calon_siswa/{id}` | `users/{uid}/students` → `calon_siswa` | `calon_siswa` (tetap) | `siswaId` (sanitized) |
| Profil Kandidat / Rirekisho | `candidates/{id}` | `users/{uid}/candidates` → `candidates` | `candidates` (tetap) | `candidateId` |
| Lowongan Jepang | `jobs/{id}` | `users/{uid}/jobs` → `jobs` | `jobs` (utama; fallback baca `lowongan_kerja` tetap dipertahankan) | `jobId` |
| Lamaran Kerja | `lamaran_kerja/{id}` | `users/{uid}/applications` → `lamaran_kerja` | `lamaran_kerja` (tetap) | `appId` |
| Lead Marketing & CRM | `marketing_leads/{id}` | `users/{uid}/leads` → `marketing_leads` | `marketing_leads` (tetap) | `leadId` |
| Kampanye Marketing | `marketing_campaigns/{id}` | (opsional/read) | `marketing_campaigns` (tetap) | `campaignId` |
| Staf Marketing | `marketing_staff/{id}` | (opsional/read) | `marketing_staff` (tetap) | `staffId` |
| Pengajuan Approval Mitra | `mitra_submissions/{id}` | `users/{uid}/submissions` → `mitra_submissions` | Tambah helper `saveMitraSubmissionToFirestore` & `fetchMitraSubmissionsFromFirestore` | `submissionId` |
| Organisasi Mitra | `mitra_organizations/{id}` | (opsional/read) | `mitra_organizations` (tetap) | `mitraId` |
| Rekam Kesehatan (MCU) | `hasil_kesehatan/{id}` | `users/{uid}/health_records` → `hasil_kesehatan` | `hasil_kesehatan` (tetap) | `${siswaId}_health` (Android membaca `siswaId` atau strip suffix `_health`) |
| Asesmen Psikotes | `asesmen_psikotes/{id}` | — | `asesmen_psikotes` (tetap) | `{siswaId}_psikotes` |
| Asesmen DISC | `asesmen_disc/{id}` | — | `asesmen_disc` (tetap) | `{siswaId}_disc` |
| Dukungan Dana | `aplikasi_dukungan_dana/{id}` | — | `aplikasi_dukungan_dana` (tetap) | `{siswaId}_dana` |
| Surat Perjanjian | `surat_perjanjian/{id}` | — | `surat_perjanjian` (tetap) | `{siswaId}_kontrak` |
| Daftar Admin RBAC | `admin_users/{id}` | — | `admin_users` (tetap) | `adminId` |
| Pengaturan Master | `pengaturan_master/global_config` | — | `pengaturan_master/global_config` (tetap) | `global_config` |
| Tema Brand & Appearance Studio | `settings/app_theme_config` | `users/{uid}/app_theme_config/active` → `settings/app_theme_config` | `settings/app_theme_config` (tetap) | `app_theme_config` |

### 5.3 Kompatibilitas Field & Timestamp (Anti-Crash Lintas Platform)
- **Masalah yang dicegah:** Web menulis `updatedAt` sebagai ISO string dan `timestamp` sebagai `serverTimestamp()`, sedangkan Android lama mengasumsikan `createdAt` & `updatedAt` selalu bertipe Firestore `Timestamp`.
- **Kontrak bersama:**
  - Setiap penulisan di **Web** menyertakan `updatedAt` (ISO string, agar semua UI web lama tetap jalan) **dan** `serverUpdatedAt: serverTimestamp()` (plus `serverCreatedAt` saat create).
  - Setiap penulisan di **Android** menyertakan `ownerUid` (atau `userId` = Auth UID penulis, untuk audit/kepemilikan), `updatedAt` (ISO string) **dan** `serverUpdatedAt: FieldValue.serverTimestamp()` (plus `serverCreatedAt` saat create).
  - Pada **Android**, semua mapper pembacaan dokumen (`FirestoreModels.kt`, `CandidateFirestoreRepository.kt`, `AppThemeConfig.kt`) beralih ke fungsi `fromDocumentSnapshot(doc)` yang aman terhadap variasi tipe (membaca `String` maupun `Timestamp`, `Number` maupun `String` untuk angka, `Boolean` aman, default string kosong jika field opsional belum ada). Ini mencegah crash `RuntimeException` saat Android membaca dokumen hasil tulis Web atau backup `firestore_backup.json`.
- **Kontrak `settings/app_theme_config`:**
  - Firestore field name kanonik memakai **camelCase** sesuai [themeService.ts](file:///home/antigravity/benoeryan/SIMANTAP-/src/services/themeService.ts): `brandName`, `tagline`, `primaryColor`, `secondaryColor`, `surfaceColor`, `logoLightUrl`, `logoDarkUrl`, `heroBannerUrl`, `loginBgUrl`, `announcementBannerUrl`, `cardPlaceholderJobUrl`, `updatedAtIso`, `serverUpdatedAt`.
  - Di cache lokal Android (`filesDir/app_theme_config.json`), serialisasi tetap memakai `@SerialName` snake_case sesuai [app_theme_config.example.json](file:///home/antigravity/benoeryan/SIMANTAP-/app_theme_config.example.json).
  - Android `ThemeConfigRepository` menambahkan **real-time listener** (`snapshots()`) ke `settings/app_theme_config` agar perubahan dari Web Brand Studio langsung tampil di HP/Tablet.

### 5.4 Identitas & SuperAdmin Allowlist Terpadu
Daftar email SuperAdmin yang disatukan di Web ([authUtils.ts](file:///home/antigravity/benoeryan/SIMANTAP-/src/utils/authUtils.ts)), Android (`SimantapViewModel.kt`), dan `firestore.rules`:
- `admin@ijefcorp.com`
- `admin2@ijefcorp.com`
- `benoeryan@gmail.com`
- `benoeryan21@gmail.com`
- `maharanialipijefcorp@gmail.com`
- `irsanijefcorp@gmail.com`
- `hokageijefcorp@gmail.com`

**Application ID Android:** Diselaraskan atau dibiarkan cocok dengan Firebase project saat `google-services.json` dipasang:
- Target kanonik di [capacitor.config.ts](file:///home/antigravity/benoeryan/SIMANTAP-/capacitor.config.ts) & [README.md](file:///home/antigravity/benoeryan/SIMANTAP-/README.md) adalah `com.ijef.simantap`.
- `app/build.gradle.kts` saat ini memakai `com.aistudio.simantap.ijefk`. Kita ubah default-nya ke `com.ijef.simantap` agar satu identitas dengan Capacitor & PWA (kecuali nanti `google-services.json` user terdaftar untuk package lain — dicatat jelas di README).

### 5.5 Aturan Keamanan (`firestore.rules` & `storage.rules`)
- **`firestore.rules`** *(wajib dibuat/diedit melalui subagent spesialis `firestore-rules-author`)*:
  - Default-deny (`allow read, write: if false;` pada `/{document=**}`).
  - `settings/app_theme_config`: `read` publik (agar Landing Page bisa memuat warna & logo sebelum login), `write` hanya `isSuperAdmin()` (atau `isAdmin()` dengan validasi field & panjang string).
  - `users/{uid}`: `read`/`write` oleh pemilik (`request.auth.uid == uid`) atau `isSuperAdmin()`.
  - `jobs` & `lowongan_kerja`: `read` publik (untuk Public Landing Showcase), `write` oleh user terautentikasi dengan validasi peran/skema (SuperAdmin / staff back-office / Mitra terverifikasi untuk pengajuan).
  - `calon_siswa`, `candidates`, `lamaran_kerja`, `hasil_kesehatan`, `asesmen_psikotes`, `asesmen_disc`, `aplikasi_dukungan_dana`, `surat_perjanjian`, `marketing_leads`, `marketing_campaigns`, `marketing_staff`, `mitra_submissions`, `mitra_organizations`, `admin_users`, `pengaturan_master`: `read`/`write` terbatas untuk user terautentikasi sesuai peran (`isSuperAdmin()`, staff/admin terdaftar di `admin_users` atau custom claim, atau pemilik dokumen `userId`/`email` untuk portal Siswa/Mitra), dengan validasi tipe & ukuran field agar tidak ada akses terbuka tanpa login.
  - Catatan penting: jika pengguna menjalankan aplikasi Web dengan login demo lokal (tanpa Firebase Auth aktif), rule yang membutuhkan `request.auth != null` akan menolak tulis Firestore — hal ini dijelaskan secara transparan agar autentikasi Firebase (Google Sign-In / Email) tetap menjadi sumber otorisasi utama.
- **`storage.rules`**: Tetap membatasi upload `branding/**` untuk user terautentikasi, maks 2MB, MIME `image/*`.
- **Tes Rules (`firestore.test.js`):** Diperbarui agar menguji koleksi kanonik baru dan skema `settings/app_theme_config`.

## 6. Pemulihan Web & Integrasi Eksternal

1. **Pemulihan Web dari `97099f2`:**
   - Kembalikan 224 file yang terhapus di `555d9e5` dari commit `97099f2` (termasuk `package.json`, `tsconfig.json`, `vite.config.ts`, `index.html`, `src/main.tsx`, `src/App.tsx`, `src/index.css`, `src/lib/firebase.ts`, `src/lib/supabase.ts`, `server.ts`, `firebase-applet-config.json`, `firestore_backup.json`, `public/_redirects`, `scripts/*`, semua `src/components/*`, `src/context/*`, `src/data/*`, `src/hooks/*`, `src/i18n/*`, `src/types/*`, `src/utils/*`, `.env.example`).
   - **Pertahankan** versi `HEAD` untuk [src/components/cvportal/Admin2CVPortalView.tsx](file:///home/antigravity/benoeryan/SIMANTAP-/src/components/cvportal/Admin2CVPortalView.tsx) (tab `Brand & Appearance Studio` + desain bersih dashboard) dan [public/manifest.json](file:///home/antigravity/benoeryan/SIMANTAP-/public/manifest.json).
   - **Periksa** [netlify.toml](file:///home/antigravity/benoeryan/SIMANTAP-/netlify.toml): pastikan `NODE_VERSION` kompatibel dengan Vite 6 & React 19 (ubah dari `"18.18.0"` ke `"20"` atau `"22"`), dan `command = "npm run build"` hanya membangun frontend atau keduanya secara bersih tanpa gagal.
   - **Hapus cache Gradle yang ter-track (`git rm -r --cached .gradle/`)** dan lengkapi `.gitignore` agar `.gradle/`, `local.properties`, `app/google-services.json`, `debug.keystore` tidak bocor ke git.
2. **Integrasi Eksternal yang Disatukan:**
   - **Firebase (Auth, Firestore, Storage):** Web & Android terhubung ke project `simantap-ijef`, database `(default)`, dan skema kanonik bersama.
   - **Supabase (`src/lib/supabase.ts`):** Dipertahankan utuh dari `97099f2` dengan konfigurasi env `VITE_SUPABASE_URL` & `VITE_SUPABASE_ANON_KEY` di `.env.example`.
   - **Gemini API (`server.ts`):** Endpoint `/api/admin2/candidates/translate` dan API Express Admin 2 dipulihkan dari `97099f2` (membaca `process.env.GEMINI_API_KEY`).
   - **Google Sheets (`scripts/parse_sheet.py`):** Dipulihkan dari `97099f2` untuk sinkronisasi/impor data lowongan.
   - **PWA & Capacitor (`capacitor.config.ts`, `public/manifest.json`):** Diselaraskan dengan `applicationId` `com.ijef.simantap` dan `theme_color` `#DC2626`.
3. **Kesiapan Build Android tanpa `google-services.json`:**
   - Pada `app/build.gradle.kts`, plugin `com.google.gms.google-services` diterapkan secara kondisional hanya bila `file("google-services.json").exists()`, agar kompilasi Kotlin lokal & CI tetap bisa diverifikasi sekarang sementara integrasi Google Services otomatis aktif begitu file `google-services.json` resmi diletakkan di `app/`.
   - Tambahkan `app/google-services.json.example` (tanpa secret nyata) dan perbarui `README.md` dengan langkah setup 1 halaman untuk Web, Android, Firebase Rules, Supabase, Gemini, dan Netlify.
   - Pada `GoogleAuthHelper.kt` & `MainActivity.kt`, pastikan jika `google-services.json` / `default_web_client_id` belum tersedia atau Firebase belum terinisialisasi, aplikasi tetap aman menampilkan pesan konfigurasi yang jelas dan tidak crash di startup.

## 7. Verifikasi & Kriteria Selesai

- Web:
  - `npm install` (atau `bun install`) sukses tanpa konflik dependensi.
  - `npx tsc --noEmit` lulus (atau tidak ada error baru di file yang diubah).
  - `npm run build` menghasilkan bundle `dist/` (dan `dist/server.cjs`) tanpa error.
- Android:
  - `./gradlew :app:compileDebugKotlin` lulus tanpa error kompilasi dengan `ANDROID_HOME=/opt/android-sdk`.
  - Cek bahwa seluruh repository Kotlin (`FirestoreSyncRepository`, `CandidateFirestoreRepository`, `ThemeConfigRepository`) sudah mengarah ke database `(default)` dan koleksi kanonik bersama.
- Firebase:
  - `firestore.rules` valid (disusun oleh `firestore-rules-author`, tanpa open read/write) dan `firebase.json` menunjuk database `(default)`.
  - `firestore.test.js` selaras dengan skema kanonik (dijalankan jika Java/Firebase emulator tersedia).
- Repo Hygiene:
  - `.gitignore` rapi dan tidak ada rahasia (`GEMINI_API_KEY`, token, keystore) ter-commit.
  - `README.md` diperbarui agar akurat untuk arsitektur terpadu Web + Android.

## 8. Keputusan yang Diserahkan ke Builder

- Cara paling bersih mengekstrak & memverifikasi 224 file dari `97099f2` tanpa menimpa file `HEAD` yang memang sengaja diperbarui (`Admin2CVPortalView.tsx`, `public/manifest.json`, `app/*`).
- Detail struktur helper `fromDocumentSnapshot` / `safeTimestamp` di Kotlin selama tidak mengubah perilaku UI yang ada dan tahan terhadap tipe campuran `String` / `Timestamp` / `Number`.
- Perbaikan kecil TypeScript/import jika ada ketidakcocokan antara `Admin2CVPortalView.tsx` versi `HEAD` dengan file hasil restore `97099f2`.
- Memastikan `build` di `netlify.toml` menggunakan `vite build` (karena Netlify static hosting tidak menjalankan `dist/server.cjs`), sementara `npm run build:all` / `npm run build` tetap mendukung build server bila diperlukan.
- Penyesuaian `app/src/main/java/com/example/ui/SimantapViewModel.kt` agar tidak mengasumsikan `isSuperAdmin = true` untuk semua user secara otomatis di mode skema global, melainkan memeriksa `SUPER_ADMIN_EMAILS` yang sama dengan Web (kecuali saat melihat preview/navigasi demo yang aman).
