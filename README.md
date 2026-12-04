# MultiClone

Gandakan aplikasi yang sudah terinstall — contoh WhatsApp jadi 3 aplikasi,
Muse jadi 4 aplikasi — masing-masing login akun berbeda dan data terpisah.
Pakai **virtual space**, **tanpa Work Profile**, tanpa root, tanpa ADB.

- Package: `com.tonvix.multiclone`
- Versi: 1.0.0 (versionCode 1)
- minSdk 26 (Android 8.0) · targetSdk 34 · compileSdk 34
- Kotlin 2.0.21 + Jetpack Compose only · AGP 8.5.2 · Gradle 8.9 · JDK 17
- **100% gratis**: tanpa paywall, langganan, IAP, iklan, akun, atau server.
  Semua proses cloning lokal di HP.

## Status jujur (4 Des 2026)

Build ini adalah **v1.0.0 fondasi + container lokal yang jujur**:

- ✅ Daftar aplikasi terinstall (nama + ikon + versi + ukuran)
- ✅ Buat banyak clone (WA 1, WA 2, WA 3, Muse 1–4), nama + nomor badge beda
- ✅ Data tiap clone terpisah (`filesDir/virtual_space/<id-clone>/data|cache|apk`)
- ✅ Launcher clone di dalam aplikasi (Buka / Hapus / Hapus Data / Hapus Cache)
- ✅ Info penyimpanan per clone, layar Bantuan dengan batasan jujur
- ✅ Container lokal memverifikasi APK sungguhan: PackageManager membaca
  manifest APK clone + DEX dimuat di dalam proses MultiClone
  (`DexClassLoader`) — bukan shortcut yang membuka aplikasi asli
- ⚠️ **Peluncuran penuh sampai aplikasi tampil belum bisa di build ini.**
  Menjalankan Activity aplikasi lain butuh engine virtual dengan native
  hooks (BlackBox). Tanpa engine itu, tombol Buka menampilkan hasil
  pemeriksaan container + langkah berikutnya — TIDAK PERNAH diam-diam
  membuka aplikasi asli.
- ❌ Tidak ada Work Profile di mana pun di kode (cek: `grep -ri
  "DevicePolicyManager\|createManagedProfile\|work profile" --include=*.kt`).

Engine yang dipilih: **BlackBox — fork maintained ALEX5402/NewBlackbox**
(upstream FBlackBox terakhir update Apr 2024, jangan pakai). Integrasi
terdokumentasi lengkap di `docs/engine/BLACKBOX_INTEGRATION.md`, termasuk
konflik toolchain (NDK 29, targetSdk 28 vs 34, JDK 17 vs 21) dan cara
memasang AAR Bcore di `app/libs/`.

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
./gradlew assembleDebug -Pandroid.injected.build.abi=arm64-v8a
# APK: app/build/outputs/apk/debug/app-debug.apk
./gradlew lintDebug testDebugUnitTest
```

Build utama lewat **GitHub Actions** (`.github/workflows/build.yml`):
JDK 17 Temurin → lint → unit test → assembleDebug → upload APK artifact.
Jangan build di Box — RAM Box tidak cukup untuk kompilasi Kotlin.

## Langkah berikutnya (untuk dapat APK)

1. Buat repo baru `Rikki53/MultiClone` di GitHub (belum dibuat — `gh` di VM
   ini belum login).
2. Push isi folder ini ke `main`.
3. Buka tab Actions → unduh artifact `MultiClone-debug-apk`.
4. (Lanjutan) Pasang AAR BlackBox sesuai
   `docs/engine/BLACKBOX_INTEGRATION.md`, uji WhatsApp + Muse per aplikasi.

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

Lisensi engine BlackBox: Apache License 2.0 (FBlackBox/ALEX5402).
