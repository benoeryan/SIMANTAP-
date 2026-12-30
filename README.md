# SIMANTAP (LPK IJEF CORP) — Enterprise Unified Codebase

Sistem Informasi Manajemen Siswa, Document Verification, dan Job Matching Jepang (React + TypeScript + Tailwind CSS + Capacitor + Firebase Firestore & Storage).

## 🚀 Sinkronisasi GitHub → Android Studio (Capacitor)
Setiap perubahan yang dilakukan di Google AI Studio / GitHub dapat disinkronkan ke Android Studio dengan menjalankan perintah berikut di terminal:

```bash
git pull origin main && npm run build && npx cap sync android
```

Setelah itu, buka folder `android/` di **Android Studio** dan jalankan (*Run*) ke perangkat fisik atau emulator Android.

## 🎨 Dynamic Brand & Appearance Studio
SuperAdmin dapat mengakses halaman CMS **Brand & Appearance Studio** untuk mengubah palet warna (60-30-10 Rule), logo instansi, hero banner, dan asset branding secara real-time yang otomatis tersinkronisasi ke Web, Tablet, dan Android WebView via Firebase Firestore & Storage.
