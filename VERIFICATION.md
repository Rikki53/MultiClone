# VERIFIKASI — MultiClone v1.0.0 → v1.0.2

Daftar per item (skill `verify_every_item`): tiap item dicek sendiri-sendiri,
tidak ada klaim "selesai" tanpa bukti. Diperbarui 4 Des 2026 (v1.0.2: engine
BlackBox terpasang — lihat §9).

## 1. Proyek Android baru di ~/workspace/multiclone/

| Item | Hasil |
|---|---|
| Kotlin + Jetpack Compose only, tanpa XML layout | ✅ — semua layar Compose; XML hanya AndroidManifest, strings, themes, icon vector |
| Package `com.tonvix.multiclone` | ✅ — `namespace` + `applicationId` di `app/build.gradle.kts`, diverifikasi grep |
| App name MultiClone | ✅ — `strings.xml` + manifest label |
| versionName 1.0.0, versionCode 1 | ✅ — `app/build.gradle.kts` |
| minSdk 26, targetSdk 34, compileSdk 34 | ✅ — `app/build.gradle.kts` |
| Gradle wrapper + version catalog `gradle/libs.versions.toml` | ✅ — Gradle 8.9, AGP 8.5.2, Kotlin 2.0.21, Compose BOM 2024.09.00 |
| JDK 17 (skill android-vibe-coding) | ✅ dipakai di CI (`setup-java` Temurin 17); lokal: Temurin 17 di `/opt/jdk17` |
| Skill android-vibe-coding dibaca dulu | ✅ — sebelum menulis kode |

## 2. Virtual engine open-source (riset BlackBox)

| Item | Hasil |
|---|---|
| FBlackBox/BlackBox (upstream) | ❌ TIDAK dipakai — push terakhir 12 Apr 2024, targetSdk 30, Android 5–12 |
| ALEX5402/NewBlackbox | ✅ Dipilih sebagai jalur engine penuh. Verifikasi: repo ada (HEAD `89b59836`), README + Docs.md dibaca 4 Des 2026. Android 5–14+, AGP 8.13.2, NDK 29.0.13846066. API `installPackageAsUser(File, int)` terkonfirmasi dari Docs.md |
| BlackBox TERPASANG di v1.0.2 | ✅ Engine dibangun di CI dari source (pin `89b59836c66f173756a4ae258cf379a957649820` + patch split MaxCloner). AAR/JAR tidak di-commit. targetSdk 28 (syarat engine, sideload-only). Lihat `docs/engine/BLACKBOX_INTEGRATION.md` + §9 di bawah |
| Container virtual jujur tanpa BlackBox | ✅ `LocalVirtualEngine`: salin APK ke ruang virtual, `PackageManager.getPackageArchiveInfo`, DEX dimuat via `DexClassLoader` di dalam proses MultiClone. BUKAN shortcut buka aplikasi asli |
| Tanpa Work Profile | ✅ grep `DevicePolicyManager|createManagedProfile|isManagedProfile|DeviceAdminReceiver` = KOSONG. Kata "Work Profile" hanya muncul di teks "tanpa Work Profile" |
| Tanpa root / tanpa ADB di kode | ✅ grep root/ADB = kosong (satu-satunya hit adalah false positive `TIRAMISU` dari pola `su\b`) |

## 3. Fitur wajib (UI Bahasa Indonesia)

| Item | Hasil |
|---|---|
| Daftar aplikasi terinstall (nama + ikon) | ✅ `AddCloneScreen` + `InstalledAppsRepository` (PackageManager, ikon Drawable) |
| Buat banyak clone (WA 1/2/3, Muse 1–4), nama + nomor beda | ✅ `CloneViewModel.createClone`, `nextCloneNumber`, `cloneDisplayName` |
| Data tiap clone terpisah | ✅ `VirtualSpaceManager`: `virtual_space/<id>/data|cache|apk`, SHA-256 APK tercatat |
| Launcher clone (daftar + Buka + Hapus) | ✅ `HomeScreen` — Buka / Hapus / Hapus Data / Hapus Cache |
| Info penyimpanan per clone | ✅ ukuran virtual per clone dihitung rekursif, tampil di kartu clone |
| Layar Bantuan jujur (cara kerja + batasan) | ✅ `HelpScreen` — WhatsApp, Muse, notifikasi, GMS, bank, Play Integrity |
| Tanpa Work Profile di mana pun | ✅ lihat item 2 |

## 4. GitHub Actions (.github/workflows/build.yml)

| Item | Hasil |
|---|---|
| ubuntu-latest, setup-java JDK 17 Temurin | ✅ |
| chmod +x gradlew, assembleDebug, upload artifact | ✅ (+ lintDebug + testDebugUnitTest) |
| Tidak andalkan build lokal Box | ✅ — workflow adalah jalur build utama |

## 5. Repo GitHub

| Item | Hasil |
|---|---|
| JANGAN buat repo / push | ✅ TIDAK dibuat — `gh auth status`: not logged in (diverifikasi 4 Des 2026) |
| Proyek siap-push | ✅ — target repo: `Rikki53/MultiClone`, langkah ada di README |

## 6. Verifikasi build & keamanan

| Item | Hasil |
|---|---|
| `./gradlew lintDebug` | ❌ TIDAK BISA diverifikasi lokal (lihat bawah) — akan jalan di CI |
| `./gradlew testDebugUnitTest` | ❌ TIDAK BISA diverifikasi lokal — akan jalan di CI |
| `./gradlew assembleDebug` lokal (heap 2g) | ❌ GAGAL — bukan OOM, tapi sandbox mencegat TCP loopback Java (lihat bawah). APK belum ada |
| Tidak ada secret/keystore di repo | ✅ grep keystore/password/api-key = kosong; `.gitignore` menolak `*.jks`, `*.keystore`, `local.properties` |
| Daftar semua file | ✅ 40 file — lihat `find` di laporan akhir |

## Build lokal — hasil percobaan (4 Des 2026, lengkap)

Yang berhasil disiapkan di VM ini:
- JDK 17 Temurin di `/opt/jdk17` (`java -version` OK).
- Android SDK di `/opt/android-sdk`: platform `android-34` (ext12, dari
  Google) + build-tools `34.0.0` (aapt2/d8/zipalign OK) + cmdline-tools.
- Gradle 8.9 dist diunduh via wget dan dipasang di wrapper dists —
  `./gradlew --version` jalan, "Welcome to Gradle 8.9!".
- `local.properties` (gitignored) menunjuk ke `/opt/android-sdk`.

Kegagalan 1 — `/tmp` penuh: `/tmp` ternyata tmpfs 512 MB. Download awal
(JDK 193 MB + cmdtools 153 MB) memenuhinya, sehingga download platform/
build-tools sesudahnya gagal dengan file 0 byte / terpotong di 35.438.592
byte. Teratasi: bersihkan `/tmp`, pindah download ke `~/dl-tmp`.

Kegagalan 2 — `sdkmanager` Java tidak bisa bicara ke proxy: Java
`HttpURLConnection` gagal di `doTunneling0` (proxy egress butuh auth dan
format respons CONNECT tidak dipahami Java). Teratasi sebagian dengan
download langsung via wget/curl + mirror Tencent (build-tools).

Kegagalan 3 — **Gradle client↔daemon gagal (penyebab akhir, fatal)**:
daemon Gradle start normal, listen di `127.0.0.1:34519`, tapi client
menerima byte sampah: `IllegalArgumentException: Unexpected type tag 109`
(109 = huruf ASCII `m`). Uji penentu: program Java kecil konek ke server
Python yang listen di `127.0.0.1:34519` — Java menerima balasan
`muse: Other TCP`, sementara server Python TIDAK PERNAH menerima koneksi
itu. Sebaliknya Python→Python loopback normal. Kesimpulan: sandbox
mencegat TCP loopback dari proses Java, sehingga handshake Gradle
client↔daemon tidak pernah berhasil — baik `--no-daemon` maupun
`--foreground` (yang malah idle 10 menit menunggu build yang tak datang).
Ini BUKAN OOM (RAM bebas ~500 MB, daemon RSS cuma ~144 MB) dan bukan
salah kode proyek. Satu-satunya jalur build: **GitHub Actions** — sama
seperti pelajaran ChordWave (build Box gagal, Actions sukses).

## Build lokal — catatan

- VM ini awalnya tanpa JDK dan tanpa Android SDK (`java: command not found`).
- `apt-get update` macet >10 menit lewat proxy → dibatalkan, diganti
  download langsung Temurin 17 + Android cmdline-tools (cepat lewat proxy).
- Hasil percobaan build lokal: lihat bagian 6 di atas.

## 9. Integrasi engine BlackBox (v1.0.2, 4 Des 2026)

| Item | Hasil |
|---|---|
| Pin NewBlackbox `89b59836c66f173756a4ae258cf379a957649820` | ✅ Diverifikasi dari source: API `installPackageAsUser(String/File, int)`, `launchApk(String, int)`, `isInstalled`, `clearPackage`, `stopPackage`, `uninstallPackageAsUser` ada di `BlackBoxCore.java` commit tersebut |
| Patch split-APK MaxCloner (4 file + AntiDetection) | ✅ File disalin verbatim dari MaxCloner (via CloneX, tanpa branding CloneX di dalam file Java); `CopyExecutor` menyalin split dari `hostInfo.splitSourceDirs`; `BActivityThread` dexPath = base + splits; anchor AntiDetection `/data/data/top.niunaijun.blackboxa` ada di upstream |
| CI membangun AAR + JAR | ⏳ Dibuktikan run Actions (lihat laporan build): `:Bcore:assembleRelease` (JDK 21, NDK 29.0.13846066) + `:black-reflection:jar` → `app/libs/` |
| targetSdk 28 | ✅ `app/build.gradle.kts`; lint `ExpiredTargetSdkVersion` di-disable; sideload-only |
| Direct call (bukan reflection) | ✅ `MultiCloneApp` (`doAttachBaseContext` + `doCreate`) + `BlackBoxEngineAdapter` memanggil `BlackBoxCore` langsung; degraded mode via `engineInitError` |
| Clone baru bisa diluncurkan | ⏳ Hanya bisa dibuktikan di HP (butuh install + tap Buka); CI hanya memverifikasi APK ter-build + terverifikasi androguard |
| Clone lama v1.0.1/v1.0.2 | ✅ Ditangani jujur: `CloneLauncher` cek `isInstalled` → layar "Clone lama perlu dibuat ulang", tidak pura-pura jalan |
