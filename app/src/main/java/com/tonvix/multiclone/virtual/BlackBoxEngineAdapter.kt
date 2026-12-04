package com.tonvix.multiclone.virtual

import android.content.Context
import android.util.Log
import com.tonvix.multiclone.MultiCloneApp
import com.tonvix.multiclone.data.Clone
import top.niunaijun.blackbox.BlackBoxCore
import top.niunaijun.blackbox.entity.pm.InstallResult
import java.io.File

/**
 * Adapter ke BlackBox Core (ALEX5402/NewBlackbox) — DIRECT CALL, bukan
 * reflection. AAR Bcore adalah dependency compile-time (dibangun di CI
 * dari repo NewBlackbox, lihat .github/workflows/build.yml), jadi
 * pemanggilan langsung lebih andal daripada reflection: salah ketik nama
 * method ketahuan saat compile, bukan diam-diam gagal saat runtime.
 *
 * API yang dipakai (NewBlackbox, pin 89b59836):
 * - BlackBoxCore.get().installPackageAsUser(String, int) -> InstallResult
 *   (clone aplikasi terinstall di host berdasarkan nama paket; engine
 *   menyalin base + semua split — patch MaxCloner, lihat tools/)
 * - BlackBoxCore.get().installPackageAsUser(File, int) -> InstallResult
 *   (install satu file APK — jalur import file tunggal)
 * - BlackBoxCore.get().launchApk(String, int) -> boolean
 * - BlackBoxCore.get().isInstalled(String, int) -> boolean
 * - BlackBoxCore.get().uninstallPackageAsUser(String, int)
 * - BlackBoxCore.get().clearPackage(String, int)  (hapus data)
 * - BlackBoxCore.get().stopPackage(String, int)   (matikan proses)
 *
 * Semua panggilan dibungkus try/catch dan TIDAK PERNAH melempar keluar:
 * kalau engine gagal start ([MultiCloneApp.engineInitError] non-null),
 * setiap method mengembalikan hasil gagal yang jelas (degraded mode).
 */
class BlackBoxEngineAdapter(private val context: Context) {

    val engineName: String = "BlackBox (NewBlackbox / ALEX5402)"

    val status: EngineStatus
        get() = if (MultiCloneApp.engineInitError == null) {
            EngineStatus.READY
        } else {
            EngineStatus.ERROR
        }

    /** AAR adalah dependency compile-time — kelas BlackBoxCore selalu ada. */
    fun isPresent(): Boolean = true

    /** Engine sudah init dengan benar (doAttachBaseContext + doCreate OK). */
    fun isReady(): Boolean = MultiCloneApp.engineInitError == null

    /** Alasan engine gagal start, atau null kalau engine sehat. */
    private fun engineDown(): String? = MultiCloneApp.engineInitError

    /**
     * userId kosong pertama (0..9) untuk paket ini.
     * @return userId 0..9, -1 kalau sudah 10 clone (penuh),
     *         -2 kalau virtual space tidak bisa diperiksa (error).
     */
    fun firstFreeUserId(packageName: String): Int {
        if (engineDown() != null) return -2
        return try {
            for (userId in 0..9) {
                if (!BlackBoxCore.get().isInstalled(packageName, userId)) {
                    return userId
                }
            }
            -1
        } catch (e: Throwable) {
            Log.w(TAG, "firstFreeUserId gagal", e)
            -2
        }
    }

    fun isInstalled(packageName: String, userId: Int): Boolean {
        if (engineDown() != null) return false
        return runCatching {
            BlackBoxCore.get().isInstalled(packageName, userId)
        }.getOrDefault(false)
    }

    /**
     * Install aplikasi yang sudah terinstall di host. Engine yang menyalin
     * base APK + semua split (patch MaxCloner) dan mengekstrak native lib
     * dari tiap split — pemanggil tidak perlu menyalin APK sendiri.
     */
    fun installFromHost(packageName: String, userId: Int): InstallResult {
        engineDown()?.let {
            return InstallResult().installError("Engine belum siap: $it")
        }
        return runCatching {
            BlackBoxCore.get().installPackageAsUser(packageName, userId)
        }.getOrElse { e ->
            InstallResult().installError("Install gagal: ${e.message}")
        }
    }

    /** Install satu file APK (jalur import file tunggal, bukan dari host). */
    fun installApk(apkFile: File, userId: Int): InstallResult {
        engineDown()?.let {
            return InstallResult().installError("Engine belum siap: $it")
        }
        return runCatching {
            BlackBoxCore.get().installPackageAsUser(apkFile, userId)
        }.getOrElse { e ->
            InstallResult().installError("Install gagal: ${e.message}")
        }
    }

    /** Luncurkan clone. TIDAK PERNAH membuka aplikasi asli secara diam-diam. */
    fun launchClone(clone: Clone): LaunchResult {
        engineDown()?.let {
            return LaunchResult(
                false,
                "Engine virtual belum siap",
                "BlackBox gagal start: $it",
            )
        }
        return runCatching {
            if (BlackBoxCore.get().launchApk(clone.packageName, clone.userId)) {
                LaunchResult(
                    true,
                    "Clone diluncurkan",
                    "${clone.displayName} berjalan di virtual space BlackBox.",
                )
            } else {
                LaunchResult(
                    false,
                    "Clone tidak bisa dibuka",
                    "Engine menolak peluncuran ${clone.packageName} " +
                        "(userId ${clone.userId}). Coba Hapus Data clone " +
                        "lalu buka lagi.",
                )
            }
        }.getOrElse { e ->
            LaunchResult(false, "Gagal memanggil BlackBox", "Error: ${e.message}")
        }
    }

    /** Hentikan proses clone lalu hapus install-nya dari engine. */
    fun uninstall(packageName: String, userId: Int): Boolean {
        if (engineDown() != null) return false
        return runCatching {
            BlackBoxCore.get().stopPackage(packageName, userId)
            BlackBoxCore.get().uninstallPackageAsUser(packageName, userId)
            !BlackBoxCore.get().isInstalled(packageName, userId)
        }.getOrDefault(false)
    }

    /** Hapus semua data clone (setara "Hapus Data" di pengaturan). */
    fun clearData(packageName: String, userId: Int): Boolean {
        if (engineDown() != null) return false
        return runCatching {
            BlackBoxCore.get().clearPackage(packageName, userId)
            true
        }.getOrDefault(false)
    }

    /**
     * Hapus cache clone saja. NewBlackbox tidak punya API cache-only —
     * hapus langsung isi direktori cache engine untuk clone ini.
     * Rumus path sama seperti yang dipakai BEnvironment — sengaja tidak
     * memanggil BEnvironment langsung supaya build tidak bergantung pada
     * kelas internal Bcore yang bisa berubah nama saat AAR di-minify.
     */
    fun clearCache(packageName: String, userId: Int): Boolean {
        if (engineDown() != null) return false
        return runCatching {
            val cacheDir = engineDataCacheDir(packageName, userId)
            cacheDir.listFiles()?.forEach { it.deleteRecursively() }
            true
        }.getOrDefault(false)
    }

    private fun engineDataCacheDir(packageName: String, userId: Int): File {
        val dataDir = context.cacheDir.parentFile ?: context.filesDir
        return File(dataDir, "blackbox/data/user/$userId/$packageName/cache")
    }

    companion object {
        private const val TAG = "BlackBoxEngine"
    }
}
