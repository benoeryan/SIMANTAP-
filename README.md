# SIMANTAP — LPK IJEF CORP

## Arsitektur di Environment Ini
Proyek aktif di environment AI Studio ini adalah aplikasi **native Android (Kotlin + Jetpack Compose + Material 3 + Firebase Firestore)** sehingga pratinjau *Streaming Android Emulator* langsung menjalankan APK native dengan sinkronisasi real-time Cloud Firestore.

## Fitur Utama yang Sudah Terintegrasi (Native Android)
- **Adaptive Multi-Device (HP & Tablet/Foldable):**
  - HP (`< 600dp`): Bottom `NavigationBar` sticky, modal bottom sheet, target sentuh minimal `48dp`.
  - Tablet/Foldable (`>= 600dp`): Side `NavigationRail`, container terpusat proporsional, KPI 4 kolom, grid data 2 kolom (`Admin Siswa` & koleksi cloud `candidates`).
- **Sistem Desain 60-30-10 & Dynamic Theme Provider:**
  - `60%` Surface netral (`#FFFFFF` & `#F8FAFC`), `30%` Deep Slate (`#0F172A` & `#1E293B`), `10%` Dynamic IJEF Red (`#DC2626`).
  - `ThemeConfigRepository` memuat cache lokal (`filesDir/app_theme_config.json`) secara instan dan menyinkronkan konfigurasi `users/{uid}/app_theme_config/active` ke Firebase Firestore.
- **Brand & Appearance Studio (Superadmin):**
  - Diakses dari ikon palet di bar atas untuk akun Superadmin.
  - Editor palet warna (primary, secondary, surface + preset swatch + input Hex + indikator kontras WCAG + tombol **Reset IJEF**).
  - Asset & Image Manager dengan Android Photo Picker tanpa izin tambahan atau URL HTTPS (`logo_light_url`, `logo_dark_url`, `hero_banner_url`, `login_bg_url`, `announcement_banner_url`, `card_placeholder_job_url`).
  - **Live Multi-Device Preview** (toggle **HP / Tab / Web**) + **Sticky Action Bar** dengan tombol **Publish Changes**.
- **Firebase Firestore Live & Google Sign-In:**
  - Terintegrasi dengan `CredentialManager` (`GetSignInWithGoogleOption`) tanpa mode lokal.
  - Koleksi terisolasi per akun Google: `users`, `students`, `jobs`, `applications`, `leads`, `submissions`, `health_records`, `candidates`, dan `app_theme_config`.

## Berkas Integrasi Capacitor & PWA (Untuk Repo Web React)
File konfigurasi bridge juga sudah disiapkan untuk repo React + Vite + Capacitor Anda agar skema tema & branding tetap selaras antara Web, Tablet, dan Android Studio:
- `capacitor.config.ts` (`appId: "com.ijef.simantap"`, `appName: "SIMANTAP"`, `webDir: "dist"`)
- `public/manifest.json` (konfigurasi PWA + `theme_color: "#DC2626"` + `start_url: "/#/"`)
- `app_theme_config.example.json` (contoh kontrak JSON bersama untuk `app_theme_config`)

### Alur Update Repo React + Capacitor ke Android Studio
```bash
git pull
npm run build
npx cap sync android
```

## Build Native Android (Proyek Ini)
- `compileSdk = 36`, `minSdk = 24`, `targetSdk = 36`, JDK 21, AGP 9.1.1, Kotlin 2.2.21
- Jalankan `./gradlew :app:compileDebugKotlin` atau `./gradlew :app:assembleDebug`.
