# BlackBox Engine — Integrasi (ALEX5402/NewBlackbox)

Status saat ini (4 Des 2026): **BELUM terpasang.** Build ini memakai
Container Lokal (lihat `LocalVirtualEngine.kt`). File ini menjelaskan cara
memasang engine penuh dan konflik toolchain yang harus diselesaikan dulu.

## 1. Hasil riset

| Proyek | Status | Keterangan |
|---|---|---|
| FBlackBox/BlackBox (upstream asli) | **Tidak maintained** | Push terakhir 12 Apr 2024. targetSdk 30, Android 5–12. Jangan pakai. |
| ALEX5402/NewBlackbox | **Maintained** | Fork aktif. Android 5–14+, compileSdk 35, targetSdk **28** (sengaja, demi kompatibilitas), AGP 8.13.2, NDK 29.0.13846066. README minta JDK 17, tapi CLAUDE.md di repo yang sama menulis source/target 21 (JDK 21). Verifikasi sebelum build. |
| ZiTanIOI/BlackBox | Fork | Klaim kompatibilitas sampai Android 16. Belum diverifikasi. |
| Nbill27/openclone | Alternatif lain | Bukan virtual space — me-repackage APK dengan package name baru + sign ulang. WhatsApp/Muse yang cek signature & Play Integrity akan gagal. Bukan jalur utama MultiClone. |

API yang dipakai (Docs.md NewBlackbox, commit `89b59836`):

```java
BlackBoxCore core = BlackBoxCore.get();
InstallResult r = core.installPackageAsUser(apkFile, userId); // r.isSuccess()
core.uninstallPackage(packageName, userId);
core.clearAppData(packageName, userId);
core.isAppInstalled(packageName, userId);
core.getInstalledApps(userId);
```

Peluncuran: `launchApk(String, int)` bila ada di commit yang dipakai,
fallback `startVirtualProcess(String, int)` — lihat
`BlackBoxEngineAdapter.kt` (reflection, dua-duanya dicoba).

## 2. Cara memasang

```bash
git clone https://github.com/ALEX5402/NewBlackbox.git /tmp/NewBlackbox
cd /tmp/NewBlackbox
./gradlew :Bcore:assembleRelease   # hasilkan AAR (nama modul: Bcore)
cp Bcore/build/outputs/aar/*.aar ~/workspace/multiclone/app/libs/blackbox-core.aar
cd ~/workspace/multiclone
./gradlew assembleDebug
```

`app/build.gradle.kts` sudah berisi
`implementation(fileTree(dir="libs", include=["*.aar"]))`, jadi AAR langsung
terdeteksi. `BlackBoxEngineAdapter` mendeteksi kelas
`top.niunaijun.blackbox.BlackBoxCore` lewat reflection dan mengambil alih
peluncuran. Tanpa AAR, aplikasi tetap build dan memakai Container Lokal.

Catatan upstream yang jujur:
- Docs.md menulis "Root access (recommended for full functionality)".
- README upstream: "Stability has not been tested extensively and is for
  learning and communication purposes only."
- Disarankan downgrade targetSdk ke 28 atau di bawah untuk kompatibilitas
  terbaik — bertabrakan dengan targetSdk 34 MultiClone.

## 3. Konflik toolchain yang harus diselesaikan

| Item | MultiClone (saat ini) | NewBlackbox Bcore |
|---|---|---|
| JDK | 17 | 17 (README) / 21 (CLAUDE.md) — verifikasi |
| AGP | 8.5.2 | 8.13.2 |
| compileSdk | 34 | 35 |
| targetSdk | 34 | 28 (sengaja) |
| NDK | — | 29.0.13846066 (wajib, native hooks Dobby/xDL) |
| Kotlin | 2.0.21 | 1.9.23 (modul app) |

Opsi: (a) naikkan MultiClone ke toolchain NewBlackbox dan terima targetSdk 28
di modul engine saja; (b) build AAR Bcore secara terpisah di repo NewBlackbox
lalu konsumsi sebagai biner (jalur yang dipilih — AAR tidak di-commit,
lihat `.gitignore`).

## 4. Yang harus diuji setelah AAR terpasang (per aplikasi)

1. WhatsApp clone: install, daftar nomor berbeda, kirim/terima pesan.
2. Muse clone: login akun berbeda.
3. Notifikasi clone saat aplikasi host tertutup.
4. Google Play Services / login Google di dalam virtual space.
5. Aplikasi bank — ekspektasi: gagal (Play Integrity), jangan kejar.
