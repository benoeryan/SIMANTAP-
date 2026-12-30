# Desain Arsitektur Terpadu Web & Native Android — SIMANTAP LPK IJEF CORP

**Tanggal:** 2026-12-30  
**Status:** Final Draft (siap persetujuan akhir sebelum perencanaan & implementasi)  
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
- Menyatukan **Brand & Appearance Studio** pada path global `settings/app_theme_config` **dan Firebase Storage (`branding/`)** di Web maupun Android (`firebase-storage` ditambahkan ke Android agar tidak menyimpan URI lokal `content://`).
- Mengunci allowlist **SuperAdmin** tepat pada **3 email**: `hokageijefcorp@gmail.com`, `irsanijefcorp@gmail.com`, `benoeryan21@gmail.com` (tanpa substring matching). Akun admin/staf/SuperAdmin tambahan didaftarkan secara manual oleh SuperAdmin yang sudah ada.
- Menghapus **auto-login demo SuperAdmin** di Web (`AuthContext.tsx`) sehingga pengunjung belum login masuk ke landing/login screen dan wajib autentikasi Firebase.
- Menyamakan `applicationId` Android native menjadi `com.ijef.simantap` agar selaras dengan `capacitor.config.ts`.
- Mengamankan `firestore.rules` (melalui subagent spesialis `firestore-rules-author`) dan `storage.rules`.
- Menjaga **Supabase** sebagai sumber impor *read-only* legacy (tidak menulis data operasional ke dua database terpisah), mempertahankan `server.ts` (Gemini API) untuk lokal/build Node, serta `scripts/parse_sheet.py` (Google Sheets) & `netlify.toml` (static `vite build`).
- Memverifikasi build Web (`tsc --noEmit` & `npm run build`) dan kompilasi Android (`./gradlew :app:compileDebugKotlin`).

**Non-Goals:**
- Tidak melakukan deployment live ke Netlify, Firebase Hosting/Rules, atau Google Play dari sesi ini (`FIREBASE_TOKEN`, `app/google-services.json`, dan token Netlify belum tersedia di VM).
- Tidak memigrasi data dari named database AI Studio (`ai-studio-android-simantap-1679a7ca-d451-4ede-ad96-b3eaec658951`) karena data asli berada di Firebase `simantap-ijef` `(default)`.
- Tidak mengubah `server.ts` ke Netlify Functions sekarang (tetap lokal dulu / opsional `dist/server.cjs`, sesuai keputusan pengguna).

**Anti-Goals:**
- Tidak menggunakan `allow read, write: if true;` di `firestore.rules` atau `storage.rules`.
- Tidak membiarkan user biasa mempromosikan dirinya sendiri menjadi `SuperAdmin` atau staf melalui write ke `users/{uid}`.
- Tidak menjalankan `seedWorkspaceIfEmpty()` otomatis atau `resetToSeedData()` ke koleksi global produksi `(default)`.
- Tidak mempublikasikan URI lokal `content://` ke `settings/app_theme_config`.
- Tidak membiarkan Android crash akibat deserialisasi campuran `Timestamp` vs `String` / `Number`.
- Tidak meng-hardcode rahasia server (`GEMINI_API_KEY`, service account key) atau menyertakan cache `.gradle/` ke git.

## 3. Batasan & Kondisi Environment

- **Toolchain tersedia:** JDK 21, Node.js 22, Bun, Android SDK (`/opt/android-sdk`: platforms 34/35/36, build-tools 33.0.2/34.0.0/35.0.0).
- **Belum tersedia di VM:** `app/google-services.json`, `FIREBASE_TOKEN` / `GOOGLE_APPLICATION_CREDENTIALS`, `GEMINI_API_KEY`, `VITE_SUPABASE_URL` / `VITE_SUPABASE_ANON_KEY`.
- **Dampak `app/build.gradle.kts`:** Plugin `com.google.gms.google-services` diterapkan secara kondisional bila `file("google-services.json").exists()`, agar `./gradlew :app:compileDebugKotlin` tetap terverifikasi sekarang dan Google Services otomatis aktif saat `app/google-services.json` ditambahkan.

## 4. Pendekatan yang Dipertimbangkan

1. **Pendekatan A — Satu Database `(default)` & Koleksi Global Bersama (Dipilih)**
   - Memulihkan 224 file Web dari `97099f2` + update terbaru, meng-refactor Android agar membaca/menulis `(default)` dan koleksi global yang sama dengan Web, menambahkan `firebase-storage` ke Android, menghapus auto-login demo Web, serta mengamankan `firestore.rules` dan `storage.rules`.
   - *Alasan dipilih:* Satu-satunya cara agar seluruh portal (Admin, Marketing, Mitra, Siswa) berbagi data yang sama secara real-time di Web & Android serta langsung kompatibel dengan data asli di `simantap-ijef` `(default)`.
2. **Pendekatan B — Skema Terisolasi Per-User (`users/{uid}/...`) + Named DB**
   - *Ditolak:* Merusak kolaborasi lintas akun dan tema global.
3. **Pendekatan C — Web + Capacitor Wrapper Saja**
   - *Ditolak:* Pengguna meminta Web & Native Android keduanya berjalan.

## 5. Desain Arsitektur & Skema Satu Firebase

### 5.1 Target Project & Database
- **Project ID:** `simantap-ijef`
- **Firestore Database:** `(default)` di Web dan Android.
  - Web (`src/lib/firebase.ts`): `initializeFirestore(app, { experimentalAutoDetectLongPolling: true })` / `getFirestore(app)` tanpa `customDbId` kosong.
  - Android: `FirebaseFirestore.getInstance()` (default database).
  - [firebase.json](file:///home/antigravity/benoeryan/SIMANTAP-/firebase.json): diarahkan ke `database: "(default)"`, `rules: "firestore.rules"`, plus blok `storage` (`storage.rules`) dan emulator (`auth`, `firestore`, `storage`).
  - [firebase_applet_config.xml](file:///home/antigravity/benoeryan/SIMANTAP-/app/src/main/res/values/firebase_applet_config.xml): `firestore_database_id` diisi `(default)` atau dihapus pemakaian named DB-nya.
- **Android `applicationId`:** Disamakan menjadi `com.ijef.simantap` di `app/build.gradle.kts` (selaras dengan `capacitor.config.ts`). *Catatan README:* saat mendaftarkan app native Android di Firebase Console & mengunduh `app/google-services.json`, daftarkan package `com.ijef.simantap` beserta SHA-1 keystore. (Jika suatu saat keduanya dipasang bersamaan di 1 perangkat, Capacitor atau native bisa diberi suffix `.web` — keputusan builder hanya mencatat opsi itu di README.)

### 5.2 SuperAdmin Allowlist & Model RBAC *(Keputusan Pengguna + Panggilan Teknis)*
- **Allowlist SuperAdmin tetap (exact email match, case-insensitive, tanpa substring matching):**
  - `hokageijefcorp@gmail.com`
  - `irsanijefcorp@gmail.com`
  - `benoeryan21@gmail.com`
- **Pendaftaran SuperAdmin/Staf tambahan secara manual oleh SuperAdmin:**
  - Dokumen peran otoritatif di Firestore disimpan terindeks **Auth UID** atau email yang dinormalisasi: `staff_roles/{emailLower}` (atau `users/{uid}` field `role`, `adminRole`, `isSuperAdmin`, `portalAccess` yang **hanya boleh ditulis oleh `isSuperAdmin()`** — bukan oleh pemilik akun!).
  - *Panggilan teknis (builder call):* Untuk kompatibilitas penuh dengan UI `admin_users` lama (yang ID-nya `ADM-01`, dst.) sekaligus memungkinkan `firestore.rules` melakukan `exists()`/`get()` secara O(1) tanpa query koleksi:
    - Gunakan koleksi indeks `staff_roles/{emailLower}` (`{ email, role, adminRole, isSuperAdmin, portalAccess, active, updatedBy, updatedAt }`) yang **hanya boleh dibuat/diubah/dihapus oleh SuperAdmin**.
    - Saat SuperAdmin menambah/mengubah/menghapus admin di UI Web (`Admin2AccountRoleManagement` / `saveAdminUserToFirestore`), sinkronkan juga dokumen `staff_roles/{emailLower}`.
    - Di `firestore.rules`, helper `isSuperAdmin()` memeriksa email exact di 3 email inti **atau** `get(/databases/$(database)/documents/staff_roles/$(request.auth.token.email.lower())).data.isSuperAdmin == true && ...active == true`. Helper `isStaffOrAdmin()` memeriksa `isSuperAdmin()` **atau** keberadaan dokumen aktif di `staff_roles/{emailLower}`. (Cek `request.auth.token.email_verified == true` untuk keamanan ekstra? *Panggilan teknis:* izinkan `request.auth.token.email` pada akun Google OAuth / verified email — detail diverifikasi oleh `firestore-rules-author`.)
    - Di `users/{uid}`, pemilik akun hanya boleh mengubah field profil non-privilese (`displayName`, `activePortal`, `updatedAt`, `serverUpdatedAt`) — **dilarang** menulis/mengubah `role`, `isSuperAdmin`, `adminRole`, atau `portalAccess`.
- **Android `SimantapViewModel.kt`:** Menghapus `val isSuper = true` hardcoded; menghitung `isSuperAdmin` berdasarkan 3 email inti **atau** dokumen `staff_roles/{emailLower}` (dengan default `false` untuk user biasa).
- **Web `AuthContext.tsx` & `authUtils.ts`:**
  - Menghapus auto-login demo SuperAdmin (`localStorage.ijef_demo_auth` fallback di `onAuthStateChanged` dan fallback login error). Pengunjung yang belum login diarahkan ke landing page / login screen dan harus masuk via Firebase Auth.
  - Memperbarui `SUPER_ADMIN_IDENTIFIERS` di `authUtils.ts` menjadi tepat 3 email di atas (tanpa substring `includes('benoeryan')` / `includes('hokage')` / `displayName.includes(...)`).
  - Memperbarui `DEFAULT_INITIAL_ADMIN_USERS` di `AuthContext.tsx` sehingga selain 3 email inti tidak ditandai `isSuperAdmin: true` secara hardcoded.

### 5.3 Kontrak Koleksi Kanonik Bersama

| Domain | Koleksi Kanonik Firestore | Pemetaan Android (sebelum → sesudah) | Pemetaan Web (`src/lib/firebase.ts`) | Catatan Doc ID |
|---|---|---|---|---|
| Profil User & Portal Aktif | `users/{uid}` | `users/{uid}` (tetap) | Tambah `saveUserProfileToFirestore` | `{uid}` |
| Indeks Peran Staff/SuperAdmin | `staff_roles/{emailLower}` | Read-only cek peran saat login | Sync saat SuperAdmin mengelola `admin_users` | `email.toLowerCase()` |
| Master Calon Siswa | `calon_siswa/{id}` | `users/{uid}/students` → `calon_siswa` | `calon_siswa` (tetap) | `siswaId` |
| Profil Kandidat / Rirekisho | `candidates/{id}` | `users/{uid}/candidates` → `candidates` | `candidates` (tetap) | `candidateId` |
| Lowongan Jepang | `jobs/{id}` | `users/{uid}/jobs` → `jobs` | `jobs` (fallback baca `lowongan_kerja`) | `jobId` |
| Lamaran Kerja | `lamaran_kerja/{id}` | `users/{uid}/applications` → `lamaran_kerja` | `lamaran_kerja` (tetap) | `appId` |
| Lead Marketing & CRM | `marketing_leads/{id}` | `users/{uid}/leads` → `marketing_leads` | `marketing_leads` (tetap) | `leadId` |
| Kampanye Marketing | `marketing_campaigns/{id}` | (opsional/read) | `marketing_campaigns` (tetap) | `campaignId` |
| Staf Marketing | `marketing_staff/{id}` | (opsional/read) | `marketing_staff` (tetap) | `staffId` |
| Pengajuan Approval Mitra | `mitra_submissions/{id}` | `users/{uid}/submissions` → `mitra_submissions` | Tambah `saveMitraSubmissionToFirestore` & `fetchMitraSubmissionsFromFirestore` | `submissionId` |
| Organisasi Mitra | `mitra_organizations/{id}` | (opsional/read) | `mitra_organizations` (tetap) | `mitraId` |
| Rekam Kesehatan (MCU) | `hasil_kesehatan/{id}` | `users/{uid}/health_records` → `hasil_kesehatan` | `hasil_kesehatan` (tetap) | `${siswaId}_health` |
| Asesmen Psikotes | `asesmen_psikotes/{id}` | — | `asesmen_psikotes` (tetap) | `{siswaId}_psikotes` |
| Asesmen DISC | `asesmen_disc/{id}` | — | `asesmen_disc` (tetap) | `{siswaId}_disc` |
| Dukungan Dana | `aplikasi_dukungan_dana/{id}` | — | `aplikasi_dukungan_dana` (tetap) | `{siswaId}_dana` |
| Surat Perjanjian | `surat_perjanjian/{id}` | — | `surat_perjanjian` (tetap) | `{siswaId}_kontrak` |
| Daftar Admin (UI legacy) | `admin_users/{id}` | — | `admin_users` (tetap, disinkronkan ke `staff_roles`) | `adminId` |
| Pengaturan Master | `pengaturan_master/global_config` | — | `pengaturan_master/global_config` (tetap) | `global_config` |
| Tema Brand & Appearance Studio | `settings/app_theme_config` | `users/{uid}/app_theme_config/active` → `settings/app_theme_config` | `settings/app_theme_config` (tetap) | `app_theme_config` |

### 5.4 Kompatibilitas Field, Timestamp, & Penghapusan Auto-Seed Global
- **Timestamp aman lintas platform:**
  - Web & Android keduanya menulis `updatedAt` (ISO string untuk kompatibilitas UI Web) **dan** `serverUpdatedAt: serverTimestamp()` (serta `serverCreatedAt` saat create).
  - Android menulis `userId` / `ownerUid` = Auth UID penulis saat create (tidak memutus baca dokumen lama yang tidak memiliki `userId`, misalnya di `jobs` dari `firestore_backup.json`).
  - Android mengganti `doc.toObject(...)` di `FirestoreModels.kt` dan `CandidateFirestoreRepository.kt` dengan helper `fromDocumentSnapshot(doc)` yang aman terhadap tipe campuran (`Timestamp` vs `String`, `Number` vs `String` — mis. `beratBadan` di `firestore_backup.json` yang berupa string — serta nilai null/kosong).
- **Penghapusan auto-seeding ke DB global *(panggilan teknis)*:**
  - Menghapus pemanggilan otomatis `sync.seedWorkspaceIfEmpty(snapshot.value)` saat login di `SimantapViewModel.kt`.
  - Membatasi tombol "Sinkronkan Ulang Data Asli / Reset" di `MainActivity.kt` / `SimantapViewModel.kt` agar hanya mereset state lokal UI (tidak menimpa koleksi global produksi dengan dummy `SeedData`), kecuali aksi eksplisit SuperAdmin yang dilindungi konfirmasi.

### 5.5 Brand & Appearance Studio + Firebase Storage (Web & Android)
- **Firestore path:** `settings/app_theme_config` dengan field camelCase (`brandName`, `tagline`, `primaryColor`, `secondaryColor`, `surfaceColor`, `logoLightUrl`, `logoDarkUrl`, `heroBannerUrl`, `loginBgUrl`, `announcementBannerUrl`, `cardPlaceholderJobUrl`, `updatedAtIso`, `serverUpdatedAt`).
- **Real-time listener:** Android `ThemeConfigRepository` menambahkan listener `snapshots()` pada `settings/app_theme_config` agar perubahan dari Web langsung memperbarui tampilan Android (dan sebaliknya).
- **Firebase Storage di Android *(keputusan pengguna)*:**
  - Tambahkan `firebase-storage` ke `gradle/libs.versions.toml` dan `app/build.gradle.kts`.
  - Di `BrandStudioScreen.kt` / `ThemeConfigRepository`, saat SuperAdmin memilih gambar lewat `PickVisualMedia()`, unggah byte gambar (validasi ukuran `< 2MB` dan MIME `image/*`) ke `branding/{assetKey}_{timestamp}.{ext}` di Firebase Storage, lalu simpan **download URL HTTPS** (bukan `content://` URI lokal) ke `settings/app_theme_config`. Jika upload gagal atau Firebase belum terkonfigurasi, tampilkan pesan error yang jelas dan jangan menulis URI `content://` ke Firestore.
- **Cache lokal Android (`filesDir/app_theme_config.json`):** tetap memakai `@SerialName` snake_case sesuai [app_theme_config.example.json](file:///home/antigravity/benoeryan/SIMANTAP-/app_theme_config.example.json).

### 5.6 Aturan Keamanan (`firestore.rules` & `storage.rules`)
- **`firestore.rules`** *(wajib disusun/diubah via subagent spesialis `firestore-rules-author`)*:
  - Default-deny (`/{document=**}` → `false`).
  - `settings/app_theme_config`: `read` publik (untuk warna & logo landing page), `write` hanya `isSuperAdmin()` dengan validasi field & panjang string.
  - `staff_roles/{emailLower}`: `read` oleh `isSuperAdmin()` atau pemilik email tersebut (`request.auth.token.email.lower() == emailLower`), `write` hanya `isSuperAdmin()` (melarang penghapusan diri sendiri oleh 3 email inti).
  - `users/{uid}`: `read` oleh pemilik atau `isSuperAdmin()`; `create`/`update` oleh pemilik dibatasi **hanya field profil non-privilese** (`userId`, `email`, `displayName`, `activePortal`, `updatedAt`, `serverUpdatedAt`, `serverCreatedAt`), sedangkan `isSuperAdmin()` boleh mengubah field peran.
  - `jobs` & `lowongan_kerja`: `read` publik (untuk Public Landing Showcase), `write` hanya `isStaffOrAdmin()` (atau `isSuperAdmin()`).
  - `calon_siswa`, `candidates`, `lamaran_kerja`, `hasil_kesehatan`, `asesmen_psikotes`, `asesmen_disc`, `aplikasi_dukungan_dana`, `surat_perjanjian`, `marketing_leads`, `marketing_campaigns`, `marketing_staff`, `mitra_submissions`, `mitra_organizations`: `read`/`write` untuk `isStaffOrAdmin()`; untuk Siswa/Mitra non-staff dibatasi ke dokumen miliknya sendiri (berdasarkan `userId == request.auth.uid` atau `email`/`mitraEmail` yang cocok dengan `request.auth.token.email`), dengan validasi field dasar.
  - `admin_users` & `pengaturan_master`: `read` oleh `isStaffOrAdmin()`, `write` hanya `isSuperAdmin()`.
- **`storage.rules`** *(panggilan teknis)*:
  - `branding/**`: `allow read: if true;`, `allow write` hanya oleh 3 email SuperAdmin inti (maks 2MB, `image/*`).
  - `documents/{siswaId}/**` dan path lainnya: tidak lagi `allow read: if true;` — dibatasi `allow read, write: if request.auth != null;` dengan batas ukuran wajar (mis. `< 10MB`), atau default-deny untuk path tak dikenal. *(Catatan: aturan role dinamis lintas Storage→Firestore bila dibutuhkan dapat diaktifkan melalui custom claims; untuk aturan tanpa Firestore lookup di Storage, auth + ukuran/MIME + SuperAdmin email whitelist pada `branding/**` sudah jauh lebih aman daripada `if true`.)*
- **`firestore.test.js`:** Diperbarui agar menguji koleksi kanonik baru, larangan self-promotion di `users/{uid}`, larangan non-SuperAdmin menulis `settings/app_theme_config` dan `staff_roles`, serta akses publik baca `jobs` & `settings/app_theme_config`.

## 6. Pemulihan Web & Integrasi Eksternal

1. **Pemulihan Web dari `97099f2`:**
   - Kembalikan 224 file yang terhapus di `555d9e5` dari commit `97099f2` (termasuk `package.json`, `tsconfig.json`, `vite.config.ts`, `index.html`, `src/main.tsx`, `src/App.tsx`, `src/index.css`, `src/lib/firebase.ts`, `src/lib/supabase.ts`, `server.ts`, `firebase-applet-config.json`, `firestore_backup.json`, `public/_redirects`, `scripts/*`, semua `src/components/*`, `src/context/*`, `src/data/*`, `src/hooks/*`, `src/i18n/*`, `src/types/*`, `src/utils/*`, `.env.example`).
   - **Pertahankan** versi `HEAD` untuk [src/components/cvportal/Admin2CVPortalView.tsx](file:///home/antigravity/benoeryan/SIMANTAP-/src/components/cvportal/Admin2CVPortalView.tsx) (tab `Brand & Appearance Studio` + dashboard bersih) dan [public/manifest.json](file:///home/antigravity/benoeryan/SIMANTAP-/public/manifest.json).
   - **Periksa [netlify.toml](file:///home/antigravity/benoeryan/SIMANTAP-/netlify.toml):** ubah `NODE_VERSION = "22"` (kompatibel Vite 6 / React 19) dan `command = "npx vite build"` (static build Netlify tidak menjalankan `dist/server.cjs`).
   - **Kebersihan repo:** keluarkan cache `.gradle/` dari git tracking (`git rm -r --cached .gradle/`) dan rapikan `.gitignore` (`.gradle/`, `local.properties`, `app/google-services.json`, `debug.keystore`).
2. **Integrasi Eksternal:**
   - **Supabase (`src/lib/supabase.ts`):** Diubah menjadi **read-only legacy import source** — `fetchSiswaFromSupabase` & `mapSupabaseSiswaToDomain` tetap bekerja untuk impor data lama (dengan env `VITE_SUPABASE_URL` & `VITE_SUPABASE_ANON_KEY` terdokumentasi di `.env.example`), sedangkan `saveSiswaToSupabase` tidak lagi melakukan penulisan split-brain (mengembalikan `{ success: false, readOnly: true, error: 'Supabase dalam mode read-only legacy; seluruh penulisan disatukan ke Firebase Firestore.' }` dan log warning).
   - **Gemini API (`server.ts`):** Tetap tersedia untuk dijalankan secara lokal (`npm run dev` / `npm run build` → `dist/server.cjs`) dengan `GEMINI_API_KEY` via environment variable.
   - **Google Sheets (`scripts/parse_sheet.py`):** Dipulihkan dari `97099f2`.
   - **PWA & Capacitor (`capacitor.config.ts`, `public/manifest.json`):** Diselaraskan dengan `com.ijef.simantap`.
3. **Kesiapan Build Android tanpa `app/google-services.json`:**
   - Plugin `com.google.gms.google-services` diterapkan secara kondisional jika `file("google-services.json").exists()`.
   - Tambahkan `app/google-services.json.example` (placeholder aman tanpa kredensial nyata) dan perbarui `README.md` dengan panduan setup terpadu (Firebase `(default)`, registrasi `com.ijef.simantap` + SHA-1, deploy `firestore.rules` & `storage.rules`, env Supabase/Gemini, Netlify, Android Studio).
   - Guard di `GoogleAuthHelper.kt` & `MainActivity.kt` agar startup tidak crash jika `google-services.json` belum dipasang.

## 7. Verifikasi & Kriteria Selesai

- **Web:**
  - `npm install` (atau `bun install`) sukses tanpa konflik dependensi.
  - `npx tsc --noEmit` lulus (tanpa error baru pada perubahan kita; laporkan hasil apa adanya).
  - `npx vite build` (dan `npm run build` untuk bundle `dist/server.cjs`) lulus.
- **Android:**
  - `./gradlew :app:compileDebugKotlin` lulus dengan `ANDROID_HOME=/opt/android-sdk`.
  - Seluruh repository Kotlin (`FirestoreSyncRepository`, `CandidateFirestoreRepository`, `ThemeConfigRepository`) menunjuk `(default)` dan koleksi global kanonik, memakai parser snapshot tahan campuran tipe, tidak melakukan auto-seed ke produksi, dan mengunggah aset Brand Studio ke Firebase Storage.
- **Security Rules & Hygiene:**
  - `firestore.rules` dibuat oleh `firestore-rules-author`, tanpa open read/write, dengan 3 email SuperAdmin exact + `staff_roles` + perlindungan privilese `users/{uid}`.
  - `storage.rules` diamankan (SuperAdmin write untuk `branding/**`, auth wajib untuk `documents/**`).
  - `firestore.test.js` selaras dengan skema kanonik.
  - Tidak ada secret/cache `.gradle/` yang ter-commit.

## 8. Keputusan yang Diserahkan ke Builder

- Cara paling aman mengekstrak 224 file dari `97099f2` tanpa menimpa `Admin2CVPortalView.tsx`, `public/manifest.json`, dan direktori `app/`.
- Struktur helper `fromDocumentSnapshot` / `safeString` / `safeLong` / `safeTimestamp` di Kotlin.
- Penyesuaian minor import/tipe di `Admin2CVPortalView.tsx` atau `BrandAppearanceStudio.tsx` jika ada ketidakselarasan dengan file hasil pemulihan `97099f2`.
- Rincian implementasi tampilan UI error saat `google-services.json` belum tersedia atau saat upload Firebase Storage gagal.
- Penyesuaian kecil di `AuthContext.tsx` / `Admin2AccountRoleManagement.tsx` untuk memanggil sinkronisasi `staff_roles/{emailLower}` saat SuperAdmin menambah/mengedit/menghapus admin.
