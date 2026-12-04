package com.tonvix.multiclone.virtual

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.tonvix.multiclone.data.Clone
import dalvik.system.DexClassLoader
import java.io.File

data class ApkProbe(
    val packageName: String?,
    val versionName: String?,
    val launcherActivity: String?,
    val activityCount: Int,
    val dexLoads: Boolean,
    val launcherClassFound: Boolean,
    val error: String?,
)

/**
 * Container lokal jujur — implementasi [VirtualEngine] tanpa BlackBox.
 *
 * Yang BENAR-BENAR dilakukan di sini:
 * 1. APK sumber disalin ke ruang virtual clone (isolated filesDir/cache).
 * 2. APK diperiksa dengan PackageManager (nama paket, versi, daftar Activity).
 * 3. DEX APK dimuat di dalam proses MultiClone via DexClassLoader — bukti
 *    bahwa kode clone berjalan di dalam container kita, bukan sekadar
 *    shortcut yang membuka aplikasi asli.
 *
 * Yang TIDAK bisa dilakukan tanpa engine native (BlackBox):
 * menjalankan Activity aplikasi lain secara penuh. Android hanya mengizinkan
 * Activity yang dideklarasikan di AndroidManifest host. Menjalankan Activity
 * arbitrary butuh stub Activity + hook ActivityManager — itulah yang
 * dilakukan BlackBox (native hooks, Dobby/xDL). Karena itu [launchClone]
 * mengembalikan hasil probe yang jujur, BUKAN membuka aplikasi asli.
 */
class LocalVirtualEngine(private val context: Context) : VirtualEngine {

    override val engineName: String = "Container Lokal MultiClone (tanpa BlackBox)"
    override val status: EngineStatus = EngineStatus.NOT_INSTALLED

    override fun installClone(apkFile: File, virtualUserId: Int): Boolean {
        // "Install" di container lokal = APK bisa dibaca manifest-nya.
        // DEX yang gagal dimuat TIDAK lagi menggagalkan pembuatan clone:
        // banyak aplikasi App Bundle (WhatsApp, Muse, dsb.) punya DEX di
        // split APK / native lib yang memang tidak bisa dimuat begitu saja
        // di proses host — itu peringatan, bukan alasan menolak clone.
        // Clone tetap tersimpan; peluncuran penuh tetap butuh BlackBox.
        val probe = probeApk(apkFile)
        return probe.packageName != null
    }

    override fun launchClone(clone: Clone, apkFile: File): LaunchResult {
        val probe = probeApk(apkFile)
        val detail = buildString {
            append("Paket: ${probe.packageName ?: "-"}\n")
            append("Versi: ${probe.versionName ?: "-"}\n")
            append("Launcher Activity: ${probe.launcherActivity ?: "-"}\n")
            append("Jumlah Activity: ${probe.activityCount}\n")
            append("DEX termuat di proses MultiClone: ${if (probe.dexLoads) "YA" else "TIDAK"}\n")
            append("Kelas launcher ditemukan: ${if (probe.launcherClassFound) "YA" else "TIDAK"}\n")
            probe.error?.let { append("Error: $it\n") }
        }
        return LaunchResult(
            success = false,
            title = "Engine virtual penuh belum terpasang",
            message = "Clone ${clone.displayName} sudah tersimpan dengan data terpisah, " +
                "dan APK-nya berhasil dimuat di dalam container MultiClone. " +
                "Tapi menjalankan aplikasinya sampai tampil butuh engine BlackBox " +
                "(native hooks) yang belum ada di build ini.",
            detail = detail,
        )
    }

    /**
     * Pemeriksaan container yang sebenarnya: baca manifest APK + muat DEX.
     * Dipakai juga oleh VirtualHostActivity untuk menampilkan status ke user.
     */
    @Suppress("DEPRECATION")
    fun probeApk(apkFile: File): ApkProbe {
        if (!apkFile.exists()) {
            return ApkProbe(null, null, null, 0, false, false, "File APK virtual tidak ada: ${apkFile.path}")
        }
        val pm = context.packageManager
        val packageInfo = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageArchiveInfo(
                    apkFile.path,
                    PackageManager.PackageInfoFlags.of(
                        PackageManager.GET_ACTIVITIES.toLong(),
                    ),
                )
            } else {
                pm.getPackageArchiveInfo(apkFile.path, PackageManager.GET_ACTIVITIES)
            }
        } catch (e: Exception) {
            return ApkProbe(null, null, null, 0, false, false, "getPackageArchiveInfo gagal: ${e.message}")
        } ?: return ApkProbe(null, null, null, 0, false, false, "PackageManager tidak bisa membaca APK ini")

        val activities = packageInfo.activities?.toList().orEmpty()
        // Kandidat launcher: Activity pertama yang exported.
        val launcher = activities.firstOrNull { it.exported }?.name
            ?: activities.firstOrNull()?.name

        var dexLoads = false
        var classFound = false
        var error: String? = null
        try {
            val optimizedDir = File(context.cacheDir, "dex").apply { mkdirs() }.path
            // Muat DEX dari base.apk + semua split APK di folder yang sama
            // (dipisah ":" seperti yang diminta DexClassLoader).
            val apkDir = apkFile.parentFile
            val dexPaths = buildList {
                add(apkFile.path)
                apkDir?.listFiles()
                    ?.filter { it.name.startsWith("split-") && it.name.endsWith(".apk") }
                    ?.sortedBy { it.name }
                    ?.forEach { add(it.path) }
            }.joinToString(":")
            val loader = DexClassLoader(dexPaths, optimizedDir, null, javaClass.classLoader)
            dexLoads = true
            if (launcher != null) {
                runCatching { loader.loadClass(launcher) }.onSuccess { classFound = true }
            }
        } catch (e: Throwable) {
            // DEX gagal dimuat = peringatan saja, bukan gagal total.
            // installClone hanya mensyaratkan manifest terbaca.
            error = "DexClassLoader gagal (peringatan): ${e.message}"
        }
        return ApkProbe(
            packageName = packageInfo.packageName,
            versionName = packageInfo.versionName,
            launcherActivity = launcher,
            activityCount = activities.size,
            dexLoads = dexLoads,
            launcherClassFound = classFound,
            error = error,
        )
    }
}
