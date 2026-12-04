# MultiClone

Gandakan aplikasi yang sudah terinstall — contoh WhatsApp jadi 3 aplikasi,
Muse jadi 4 aplikasi — masing-masing login akun berbeda dan data terpisah.
Pakai **virtual space**, **tanpa Work Profile**, tanpa root, tanpa ADB.

- Package: `com.tonvix.multiclone`
- Versi: 1.0.2 (versionCode 3)
- minSdk 26 (Android 8.0) · targetSdk 28 (syarat engine BlackBox — sideload-only) · compileSdk 34
- Kotlin 2.0.21 + Jetpack Compose only · AGP 8.5.2 · Gradle 8.9 · JDK 17 (aplikasi) / JDK 21 (engine)
- **100% gratis**: tanpa paywall, langganan, IAP, iklan, akun, atau server.
  Semua proses cloning lokal di HP.

## Status jujur (4 Des 2026)

Build ini adalah **v1.0.2 — engine BlackBox terpasang**:

- ✅ Daftar aplikasi terinstall (nama + ikon + versi + ukuran)
- ✅ Buat banyak clone (WA 1, WA 2, WA 3, Muse 1–4), nama + nomor badge beda
- ✅ Data tiap clone terpisah (user virtual BlackBox 0, 1, 2, ...)
- ✅ Launcher clone di dalam aplikasi (tap ikon = Buka; tekan lama = Hapus / Hapus Data / Hapus Cache)
- ✅ Info penyimpanan per clone, layar Bantuan dengan batasan jujur
- ✅ **Peluncuran penuh: clone dibuka lewat engine BlackBox**
  (`installPackageAsUser` + `launchApk`) — base APK + semua split
  disalin engine (patch split-APK MaxCloner), jadi aplikasi App Bundle
  (WhatsApp, Muse) terinstall utuh. Clone lama v1.0.1/v1.0.2 (hanya
  salinan file) TIDAK BISA dibuka — harus dibuat ulang, dan aplikasi
  menjelaskannya dengan jujur, bukan pura-pura jalan.
- ❌ Tidak ada Work Profile di mana pun di kode (cek: `grep -ri
  "DevicePolicyManager\|createManagedProfile\|work profile" --include=*.kt`).

Engine: **BlackBox — fork maintained ALEX5402/NewBlackbox**
(upstream FBlackBox terakhir update Apr 2024, jangan pakai), pin
`89b59836c66f173756a4ae258cf379a957649820`, + patch split-APK MaxCloner.
AAR Bcore dibangun di CI dari source (tidak di-commit). Detail lengkap di
`docs/engine/BLACKBOX_INTEGRATION.md` dan atribusi di file `NOTICE`.

## Batasan jujur (khusus WhatsApp & Muse)

- WhatsApp: tiap clone wajib nomor berbeda; WhatsApp bisa mendeteksi
  lingkungan virtual dan minta verifikasi ulang; backup chat asli tidak
  terbawa otomatis.
- Muse / aplikasi AI: login akun terpisah per clone, tapi login Google di
  dalam virtual space hanya tiruan — bisa gagal.
- Notifikasi clone tidak selalu tepat waktu.
- Aplikasi bank & aplikasi dengan Play Integrity hampir pasti TIDAK BISA
  jalan di virtual space mana pun.
- Tidak ada jaminan 100% untuk aplikasi apa pun — berlaku juga untuk
  Parallel Space dan sejenisnya.

## Build

```bash
# 1. Build engine dulu (butuh JDK 21 + NDK 29) — hasil ke app/libs/:
./tools/build-bcore.sh
# 2. Build aplikasi (JDK 17):
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/arm64-v8a/app-arm64-v8a-debug.apk
./gradlew lintDebug testDebugUnitTest
```

Build utama lewat **GitHub Actions** (`.github/workflows/build.yml`):
JDK 21 → build engine (Bcore AAR + black-reflection JAR) → JDK 17 Temurin
→ lint → unit test → assembleDebug → upload APK artifact.
Jangan build di Box — RAM Box tidak cukup untuk kompilasi Kotlin.

## Repo & rilis

Repo: `Rikki53/MultiClone` (GitHub). APK debug diambil dari tab Actions →
artifact `MultiClone-debug-apk`. Belum ada GitHub Release — workflow hanya
menyimpan APK sebagai artifact.

## Struktur

```
app/src/main/java/com/tonvix/multiclone/
  MainActivity.kt  MultiCloneApp.kt
  data/            Clone.kt  CloneStore.kt  InstalledAppsRepository.kt
  virtual/         VirtualEngine.kt  VirtualSpaceManager.kt
                   LocalVirtualEngine.kt  BlackBoxEngineAdapter.kt
                   CloneLauncher.kt  VirtualHostActivity.kt
  ui/              CloneViewModel.kt  AppNav.kt  theme/
                   screens/ (Home, AddClone, Help)  components/
docs/engine/BLACKBOX_INTEGRATION.md
.github/workflows/build.yml
```

Lisensi engine BlackBox: Apache License 2.0 (ALEX5402/NewBlackbox +
MaxCloner split patch + FreeReflection) — atribusi lengkap di file `NOTICE`.
