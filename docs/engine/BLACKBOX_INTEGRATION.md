# BlackBox Engine — Integrasi (ALEX5402/NewBlackbox)

Status saat ini (4 Des 2026): **TERPASANG di v1.0.2.** Build ini memakai
engine BlackBox penuh — clone diluncurkan langsung dari virtual space.
Container Lokal (`LocalVirtualEngine.kt`) tinggal sebagai jalur probe /
import file APK tunggal.

## 1. Hasil riset (terverifikasi dari source, 4 Des 2026)

| Proyek | Status | Keterangan |
|---|---|---|
| FBlackBox/BlackBox (upstream asli) | **Tidak maintained** | Push terakhir 12 Apr 2024. targetSdk 30, Android 5–12. Jangan pakai. |
| ALEX5402/NewBlackbox | **Maintained, dipakai** | Fork aktif. Android 5–14+, compileSdk 35, targetSdk **28** (sengaja, demi kompatibilitas), AGP 8.13.2, NDK 29.0.13846066, Java 21. Pin: `89b59836c66f173756a4ae258cf379a957649820`. |
| MaxCloner (ashiquesheriefofficial-max) | **Patch split-APK** | Fork yang menambahkan dukungan split APK. 4 file dipakai verbatim (Apache-2.0): `BEnvironment.java`, `CopyExecutor.java`, `PackageManagerCompat.java`, `BActivityThread.java` — lihat `tools/bcore-split-patch/`. |
| ZiTanIOI/BlackBox | Fork | Klaim kompatibilitas sampai Android 16. Belum diverifikasi. |
| Nbill27/openclone | Alternatif lain | Bukan virtual space — me-repackage APK dengan package name baru + sign ulang. WhatsApp/Muse yang cek signature & Play Integrity akan gagal. Bukan jalur utama MultiClone. |

API yang dipakai (BlackBoxCore.java, commit pin di atas — diverifikasi
langsung dari source, bukan dari Docs.md saja):

```java
BlackBoxCore core = BlackBoxCore.get();
InstallResult r = core.installPackageAsUser(packageName, userId); // host-installed app
InstallResult r = core.installPackageAsUser(apkFile, userId);     // satu file APK
boolean ok = core.launchApk(packageName, userId);
boolean installed = core.isInstalled(packageName, userId);
core.uninstallPackageAsUser(packageName, userId);
core.clearPackage(packageName, userId);   // hapus data
core.stopPackage(packageName, userId);    // matikan proses
```

`InstallResult`: `public boolean success`, `String packageName`, `String msg`.
`launchApk` mengembalikan boolean (tidak ada kode int). `startVirtualProcess`
TIDAK ADA di BlackBoxCore commit ini — jangan pakai (dulu sempat jadi
fallback di adapter, sudah dihapus).

Init host (lihat `MultiCloneApp.kt`, mengikuti pola aplikasi demo
NewBlackbox + CloneX v3.0):
- `attachBaseContext`: `BlackBoxCore.get().doAttachBaseContext(base, ClientConfiguration)`
  dengan `getHostPackageName() = packageName` host.
- `onCreate`: `BlackBoxCore.get().doCreate()`.
- Kalau salah satu melempar, aplikasi TIDAK mati: `engineInitError`
  dicatat dan aplikasi jalan degraded (adapter menolak semua operasi
  dengan pesan jelas).

## 2. Cara kerja build (CI)

`.github/workflows/build.yml` membangun engine dulu, baru APK:

1. JDK 21: clone NewBlackbox di commit pin, jalankan
   `tools/patch-bcore-split.py` (menyalin 4 file MaxCloner + menambah
   `/data/data/com.tonvix.multiclone` ke hidden-paths di
   `AntiDetection.cpp`; script memverifikasi dirinya sendiri).
2. JDK 21: `./gradlew :Bcore:assembleRelease` (gradlew repo itu, Gradle
   8.14.5, NDK 29.0.13846066) -> `app/libs/bcore-release.aar`.
3. JDK 21: `./gradlew :black-reflection:jar` -> `app/libs/black-reflection.jar`
   (AAR tidak membundel modul ini, tapi Bcore membutuhkannya saat runtime).
4. JDK 17: `./gradlew assembleDebug` (AGP 8.5.2) -> APK arm64-v8a
   (`app/build/outputs/apk/debug/arm64-v8a/app-arm64-v8a-debug.apk`).

AAR/JAR **tidak di-commit** (`.gitignore`: `app/libs/*.aar`).
Build lokal: `./tools/build-bcore.sh` (butuh JDK 21 + NDK 29), lalu
`./gradlew assembleDebug`.

## 3. Keputusan yang sudah diambil (otorisasi user, 4 Des 2026)

- **targetSdk 34 -> 28.** Syarat engine (hook hidden-API NewBlackbox
  mengandalkannya). Konsekuensi: sideload-only, tidak akan pernah ke
  Play Store. Lint `ExpiredTargetSdkVersion` di-disable dengan sengaja.
- **Direct call, bukan reflection.** AAR adalah dependency compile-time
  (dibangun di CI), jadi pemanggilan langsung ke `BlackBoxCore` lebih
  andal: salah ketik nama method ketahuan saat compile. Konsekuensi:
  build lokal tanpa AAR akan gagal compile — jalankan
  `./tools/build-bcore.sh` dulu.
- **AAR dibangun di CI, tidak di-commit.** Lihat §2.
- **Atribusi Apache-2.0:** file `NOTICE` (NewBlackbox, MaxCloner,
  FreeReflection, black-reflection) + seksi atribusi di layar Bantuan.
- **Split APK wajib jalan:** WhatsApp/Muse dari Play adalah App Bundle
  (base + config splits). Stock NewBlackbox hanya menyalin base.apk —
  karena itu patch MaxCloner diterapkan. Mekanisme: `installPackageAsUser`
  (String) memakai `InstallOption.installBySystem()` sehingga
  `ApplicationInfo` host (termasuk `splitSourceDirs`) dipakai langsung;
  `CopyExecutor` yang di-patch menyalin split + mengekstrak native lib
  dari tiap split untuk jalur install dari file.

## 4. Pemetaan clone -> engine

- `Clone.userId`: user virtual BlackBox (0, 1, 2, ...). Clone baru
  memakai userId kosong pertama untuk paket itu (cek `isInstalled`,
  0..9; biasanya `number - 1`). Maksimal 10 clone per paket.
- `CloneStore` memakai `Json { ignoreUnknownKeys = true }`, jadi clone
  lama (tanpa field `userId`) tetap terbaca — tapi **tidak bisa dibuka**:
  `CloneLauncher` mengecek `isInstalled(packageName, userId)` dan
  menampilkan layar jujur "Clone lama perlu dibuat ulang". Jangan
  pura-pura jalan.
- Hapus clone: `stopPackage` + `uninstallPackageAsUser` di engine, lalu
  hapus catatan + sisa direktori lokal.
- Hapus Data: `clearPackage`. Hapus Cache: NewBlackbox tidak punya API
  cache-only — hapus langsung isi
  `blackbox/data/user/<userId>/<pkg>/cache` (rumus path sama seperti
  `BEnvironment`, sengaja tidak memanggil kelas internal Bcore karena
  AAR di-minify).
- Salinan APK lama di `filesDir/virtual_space/` hanya dipertahankan
  sebagai jalur import file APK tunggal (`installPackageAsUser(File, …)`),
  bukan untuk clone dari aplikasi terinstall.

## 5. Yang harus diuji setelah install (per aplikasi)

1. WhatsApp clone: install, daftar nomor berbeda, kirim/terima pesan.
2. Muse clone: login akun berbeda.
3. Notifikasi clone saat aplikasi host tertutup.
4. Google Play Services / login Google di dalam virtual space.
5. Aplikasi bank — ekspektasi: gagal (Play Integrity), jangan kejar.

Catatan upstream yang jujur:
- Docs.md menulis "Root access (recommended for full functionality)".
- README upstream: "Stability has not been tested extensively and is for
  learning and communication purposes only."
- Tidak ada jaminan 100% untuk aplikasi apa pun — berlaku juga untuk
  Parallel Space dan aplikasi sejenis.
