# SIMANTAP Unified Web + Native Android + Single Firebase Implementation Plan

> **For agentic workers:** Execute task-by-task using `superpowers:executing-plans` (native execution in this session), delegating `firestore.rules` authoring strictly to the mandatory `firestore-rules-author` subagent. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Restore the deleted SIMANTAP React/Vite web app alongside the existing Kotlin/Compose Android app, unify both onto one Firebase Firestore `(default)` database and Storage bucket on project `simantap-ijef`, enforce the 3-email SuperAdmin RBAC model, remove auto-login demo & global auto-seeding, and verify both builds pass.

**Architecture:** Restore the 224 web files from commit `97099f2` while preserving `HEAD`'s `Admin2CVPortalView.tsx` and `public/manifest.json`. Refactor Android's Firestore & Theme repositories to use the `(default)` database, shared top-level collections, safe mixed-type snapshot parsing, and Firebase Storage uploads for Brand Studio assets. Author zero-trust `firestore.rules` (via `firestore-rules-author`) and hardened `storage.rules`, using an O(1) `staff_roles/{emailLower}` index so the 3 core SuperAdmins can register additional staff/admins manually.

**Tech Stack:** React 19, Vite 6, Tailwind CSS 4, TypeScript 5.8, Firebase JS SDK 12, Supabase JS (read-only legacy), Express + `@google/genai` (local server), Kotlin 2.2.21, Jetpack Compose Material 3, Firebase BoM (Auth, Firestore, Storage), Gradle 9.3.1 / AGP 9.1.1, Node 22, JDK 21.

**Spec:** [docs/superpowers/specs/2026-12-30-unified-web-android-firebase-design.md](../specs/2026-12-30-unified-web-android-firebase-design.md)

## Global Constraints

- **Project ID:** `simantap-ijef`, **Firestore Database:** `(default)` on both Web and Android.
- **Android `applicationId`:** `com.ijef.simantap` (matches `capacitor.config.ts`).
- **Core SuperAdmin emails (exact, case-insensitive, NO substring matching):**
  - `hokageijefcorp@gmail.com`
  - `irsanijefcorp@gmail.com`
  - `benoeryan21@gmail.com`
- **No auto-login demo SuperAdmin** on Web (`AuthContext.tsx`).
- **No automatic dummy seeding** (`seedWorkspaceIfEmpty()` / cloud-overwriting `resetToSeedData()`) into global `(default)` collections from Android.
- **No `content://` URIs** written to global `settings/app_theme_config`; Android Brand Studio must upload images to Firebase Storage (`branding/`) and save HTTPS URLs.
- **Supabase (`src/lib/supabase.ts`):** Read-only legacy import source (`saveSiswaToSupabase` must not write to Supabase).
- **No `allow read, write: if true;`** in `firestore.rules` or `storage.rules`.
- **`firestore.rules`** MUST be authored by the `firestore-rules-author` subagent.
- **Do not commit** `.gradle/`, `local.properties`, `app/google-services.json`, `debug.keystore`, or secrets.
- **`com.google.gms.google-services`** applied conditionally only when `app/google-services.json` exists.

## Review Focus

1. Mixed-type Firestore documents in `firestore_backup.json` (e.g., `updatedAt` as ISO `String` vs `Timestamp`, `beratBadan` as `"62"` string vs integer, `jobs` missing `userId`): Android `fromDocumentSnapshot` must parse safely without crashing.
2. Self-promotion via `users/{uid}`: non-SuperAdmin attempting to write `role`, `isSuperAdmin`, `adminRole`, or `portalAccess` on their own profile document must be denied by `firestore.rules`.
3. Non-SuperAdmin attempting to publish `settings/app_theme_config` or mutate `staff_roles/{emailLower}` must be denied by `firestore.rules`, while unauthenticated visitors can still read `settings/app_theme_config` and `jobs`.
4. Android startup & Brand Studio image upload without `app/google-services.json` or Firebase initialized: app must not crash on startup and must surface a clear Indonesian error message without saving `content://` URIs.
5. `Admin2CVPortalView.tsx` (`HEAD`) compatibility with restored `97099f2` files and `AuthContext.tsx` / `authUtils.ts` updates: TypeScript & Vite build must succeed cleanly.

---

### Task 1: Restore Web App from `97099f2`, Preserve Latest Updates & Repo Hygiene

**Files:**
- Restore from `97099f2`: all 224 files deleted in `555d9e5` (including `package.json`, `tsconfig.json`, `vite.config.ts`, `index.html`, `src/main.tsx`, `src/App.tsx`, `src/index.css`, `src/lib/firebase.ts`, `src/lib/supabase.ts`, `server.ts`, `firebase-applet-config.json`, `firestore_backup.json`, `public/_redirects`, `scripts/*`, `.env.example`, and all deleted `src/` subdirs).
- Preserve `HEAD`: `src/components/cvportal/Admin2CVPortalView.tsx`, `public/manifest.json`, `app/**`, `gradle/**`, `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties`, `gradlew`, `capacitor.config.ts`, `app_theme_config.example.json`.
- Modify: `netlify.toml`, `.gitignore`, `firebase.json`
- Remove from git tracking: `.gradle/`

- [ ] **Step 1:** Restore all files deleted between `97099f2` and `555d9e5` plus restore `package.json`, `tsconfig.json`, `vite.config.ts` from `97099f2`, without touching `HEAD`'s `Admin2CVPortalView.tsx`, `public/manifest.json`, `firestore.rules`, `storage.rules`, or Android files.
- [ ] **Step 2:** Remove `.gradle/` from git index (`git rm -r --cached .gradle`) and update `.gitignore` to ignore `.gradle/`, `local.properties`, `app/google-services.json`, `debug.keystore`, `*.apk`, `*.aab`, `node_modules/`, `dist/`, `.env*` (`!.env.example`).
- [ ] **Step 3:** Update `netlify.toml` to `command = "npx vite build"`, `publish = "dist"`, `NODE_VERSION = "22"`, keeping SPA `/* -> /index.html` 200 redirect.
- [ ] **Step 4:** Update `firebase.json` to target database `"(default)"` with `rules: "firestore.rules"`, add `"storage": { "rules": "storage.rules" }`, and configure `auth`/`firestore`/`storage` emulators.
- [ ] **Step 5:** Install dependencies (`npm install` or `bun install`) and verify `node_modules` resolves cleanly.

---

### Task 2: Unify Web Firebase, Auth (No Auto-Login Demo), Exact SuperAdmin RBAC & Read-Only Supabase

**Files:**
- Modify: `src/utils/authUtils.ts`
- Modify: `src/context/AuthContext.tsx`
- Modify: `src/lib/firebase.ts`
- Modify: `src/lib/supabase.ts`
- Modify: `src/services/themeService.ts`
- Modify: `src/components/cvportal/Admin2AccountRoleManagement.tsx` (sync `staff_roles` on save/delete if present)
- Modify: `.env.example`

- [ ] **Step 1:** Update `src/utils/authUtils.ts`:
  - Set `SUPER_ADMIN_IDENTIFIERS` strictly to `['hokageijefcorp@gmail.com', 'irsanijefcorp@gmail.com', 'benoeryan21@gmail.com']`.
  - Match emails **strictly by exact lowercase equality** (`userEmail === identLower`). Remove `startsWith`, `displayName.includes`, and substring matching.
  - Ensure `isSuperAdminUser` only trusts exact core email, or `staff_roles`/explicit admin role verified from DB (`masterAdminList` exact email match).
- [ ] **Step 2:** Update `src/context/AuthContext.tsx`:
  - Remove auto-login demo SuperAdmin session creation in `onAuthStateChanged` and error fallbacks (`localStorage.ijef_demo_auth`). Unauthenticated users stay `user = null`.
  - Update `DEFAULT_INITIAL_ADMIN_USERS` so only the 3 core emails carry `isSuperAdmin: true` / `role: 'SuperAdmin'`.
  - On Firebase Auth sign-in, sync basic non-privileged profile fields (`userId`, `email`, `displayName`, `updatedAt`, `serverUpdatedAt`) to `users/{uid}` and read `staff_roles/{emailLower}` to determine verified role/SuperAdmin status.
- [ ] **Step 3:** Update `src/lib/firebase.ts`:
  - Ensure Firestore always connects to the `(default)` database (do not pass empty/legacy named DB ID).
  - Add `serverUpdatedAt: serverTimestamp()` (keeping `updatedAt` ISO string) across writes, add `saveUserProfileToFirestore`, `saveMitraSubmissionToFirestore`, `fetchMitraSubmissionsFromFirestore`, `syncStaffRoleToFirestore`, `deleteStaffRoleFromFirestore`, and `fetchMyStaffRole`.
  - Wire `saveAdminUserToFirestore` & `deleteAdminUserFromFirestore` to also sync `staff_roles/{emailLower}` when called by a SuperAdmin.
- [ ] **Step 4:** Update `src/services/themeService.ts`:
  - Keep canonical path `settings/app_theme_config`, write `updatedAtIso` + `serverUpdatedAt: serverTimestamp()` and `brandName`/`tagline` fields compatible with Android.
- [ ] **Step 5:** Update `src/lib/supabase.ts`:
  - Keep `fetchSiswaFromSupabase` & `mapSupabaseSiswaToDomain` intact as read-only legacy import.
  - Change `saveSiswaToSupabase` to return `{ success: false, readOnly: true, error: 'Supabase berada dalam mode read-only legacy; seluruh penulisan disatukan ke Firebase Firestore.' }` without writing to Supabase.
- [ ] **Step 6:** Update `.env.example` documenting `VITE_SUPABASE_URL`, `VITE_SUPABASE_ANON_KEY`, `GEMINI_API_KEY`.

---

### Task 3: Security Rules (`firestore.rules` via `firestore-rules-author`, `storage.rules`, & `firestore.test.js`)

**Files:**
- Modify: `firestore.rules` *(MANDATORY: delegate to `firestore-rules-author` subagent)*
- Modify: `storage.rules`
- Modify: `firestore.test.js`

- [ ] **Step 1:** Invoke `firestore-rules-author` subagent to author production-grade zero-trust `firestore.rules` matching the unified `(default)` schema in the spec (3 exact SuperAdmin emails, `staff_roles/{emailLower}`, protected `users/{uid}` non-privileged fields, public read for `settings/app_theme_config` and `jobs`/`lowongan_kerja`, role/owner-scoped access for all other collections, default-deny).
- [ ] **Step 2:** Update `storage.rules`:
  - `branding/**`: public read, write ONLY by the 3 core SuperAdmin emails (`request.auth.token.email.lower() in [...]`), size `< 2MB`, MIME `image/*`.
  - `documents/{siswaId}/**`: `allow read, write: if request.auth != null` with size `< 10MB` (no public read!).
  - Default deny on everything else.
- [ ] **Step 3:** Update `firestore.test.js` to test the new canonical schema: unauthenticated read of `settings/app_theme_config` and `jobs`, unauthenticated deny on `calon_siswa`/`staff_roles`/`users`, self-promotion deny on `users/{uid}`, non-SuperAdmin write deny on `settings/app_theme_config` and `staff_roles`, SuperAdmin write allow on `settings/app_theme_config` and `staff_roles`.

---

### Task 4: Refactor Native Android App to Unified `(default)` DB, Shared Collections, Safe Parsing & Firebase Storage

**Files:**
- Modify: `gradle/libs.versions.toml` (add `firebase-storage`)
- Modify: `app/build.gradle.kts` (`applicationId = "com.ijef.simantap"`, conditional `google-services` plugin, add `implementation(libs.firebase.storage)`)
- Modify: `app/src/main/res/values/firebase_applet_config.xml` (set `firestore_database_id` to `(default)`)
- Modify: `app/src/main/java/com/example/data/firebase/FirestoreModels.kt` (safe `fromDocumentSnapshot` mappers + dual ISO `updatedAt` & `serverUpdatedAt`)
- Modify: `app/src/main/java/com/example/data/firebase/FirestoreSyncRepository.kt` (default DB, canonical collections `calon_siswa`, `jobs`, `lamaran_kerja`, `marketing_leads`, `mitra_submissions`, `hasil_kesehatan` with `${siswaId}_health`, `staff_roles` lookup, remove `seedWorkspaceIfEmpty` auto-seed)
- Modify: `app/src/main/java/com/example/data/firebase/CandidateFirestoreRepository.kt` (default DB, global `candidates` collection, safe `fromDocumentSnapshot` handling string `beratBadan` and mixed timestamps)
- Modify: `app/src/main/java/com/example/data/firebase/GoogleAuthHelper.kt` (safe check when Firebase / `default_web_client_id` is not initialized)
- Modify: `app/src/main/java/com/example/data/theme/AppThemeConfig.kt` (default DB, `settings/app_theme_config`, real-time `snapshots()` listener, `uploadThemeAsset(context, assetKey, uri)` using Firebase Storage `branding/` returning HTTPS URL, reject `content://` fallback)
- Modify: `app/src/main/java/com/example/ui/SimantapViewModel.kt` (remove hardcoded `isSuper = true`, check exact 3 core SuperAdmin emails + `staff_roles/{emailLower}`, remove auto `seedWorkspaceIfEmpty()` on login, keep `resetToSeedData()` local-only without overwriting global cloud)
- Modify: `app/src/main/java/com/example/ui/screens/BrandStudioScreen.kt` (upload picked image via `ThemeConfigRepository.uploadThemeAsset` instead of storing local `content://` URI, show upload progress/error)
- Modify: `app/src/main/java/com/example/MainActivity.kt` (start real-time theme listener, update reset dialog copy to local-only, handle unconfigured Firebase gracefully)
- Create: `app/google-services.json.example`

- [ ] **Step 1:** Update `gradle/libs.versions.toml`, `app/build.gradle.kts`, `app/src/main/res/values/firebase_applet_config.xml`, and create `app/google-services.json.example`.
- [ ] **Step 2:** Update `FirestoreModels.kt` with safe snapshot helpers (`safeString`, `safeLong`, `safeDouble`, `safeBool`, `safeIsoUpdatedAt`) and unified create/update map builders emitting `updatedAt` (ISO string) + `serverUpdatedAt` (`FieldValue.serverTimestamp()`).
- [ ] **Step 3:** Update `FirestoreSyncRepository.kt` and `CandidateFirestoreRepository.kt` to use `FirebaseFirestore.getInstance()` and top-level collections (`calon_siswa`, `jobs`, `lamaran_kerja`, `marketing_leads`, `mitra_submissions`, `hasil_kesehatan`, `candidates`, `users`, `staff_roles`).
- [ ] **Step 4:** Update `AppThemeConfig.kt` and `BrandStudioScreen.kt` to sync real-time from `settings/app_theme_config` and upload picked images via Firebase Storage (`branding/`), storing HTTPS download URLs only.
- [ ] **Step 5:** Update `GoogleAuthHelper.kt`, `SimantapViewModel.kt`, and `MainActivity.kt` for exact 3-email SuperAdmin check + `staff_roles` lookup, no auto-seed, and graceful handling when `google-services.json` is absent.

---

### Task 5: Update README & Run Full Verification

**Files:**
- Modify: `README.md`

- [ ] **Step 1:** Update `README.md` documenting unified Web + Native Android architecture, `(default)` Firestore database, 3 core SuperAdmin emails + `staff_roles`, `com.ijef.simantap` registration + SHA-1 for `app/google-services.json`, Supabase read-only mode, Gemini API (`server.ts`), Google Sheets script, Netlify build, and Capacitor sync.
- [ ] **Step 2:** Run Web verification: `npx tsc --noEmit` and `npx vite build` (plus `npm run build` to verify `dist/server.cjs`). Fix any compatibility errors between restored `97099f2` files and `HEAD` `Admin2CVPortalView.tsx`.
- [ ] **Step 3:** Run Android verification: `ANDROID_HOME=/opt/android-sdk ./gradlew :app:compileDebugKotlin`. Fix any compile errors until green.
- [ ] **Step 4:** Verify git status / diff cleanliness (no `.gradle/`, no secrets, no unintended deletions), and present a concise summary of all completed work and next manual steps (`app/google-services.json`, `FIREBASE_TOKEN`, `GEMINI_API_KEY`).

---

## Self-Review

- **Spec coverage:** Every section in the spec (web restoration, preserved `Admin2CVPortalView.tsx` & `manifest.json`, `(default)` DB & canonical collections, safe mixed-type timestamps, 3 exact SuperAdmin emails + `staff_roles`, auto-login removal, auto-seed removal, `applicationId` unification, Android `firebase-storage` uploads, `firestore.rules` via `firestore-rules-author`, `storage.rules`, read-only Supabase, Gemini `server.ts`, Google Sheets, Netlify, README, verification) maps directly to Tasks 1–5.
- **Type consistency:** Canonical names (`calon_siswa`, `candidates`, `jobs`, `lamaran_kerja`, `marketing_leads`, `mitra_submissions`, `hasil_kesehatan`, `settings/app_theme_config`, `staff_roles`, `users`, `serverUpdatedAt`, `serverCreatedAt`, `com.ijef.simantap`) are consistent across all tasks.
- **Review Focus coverage:** All 5 edge cases are explicitly covered in Tasks 2, 3, and 4.
