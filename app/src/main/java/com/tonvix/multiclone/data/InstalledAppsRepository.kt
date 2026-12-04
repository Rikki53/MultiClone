package com.tonvix.multiclone.data

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build

data class InstalledApp(
    val packageName: String,
    val label: String,
    val icon: Drawable?,
    val versionName: String?,
    val sourceApkPath: String,
    /** APK split (App Bundle): config.arm64, config.xxhdpi, dsb. Bisa kosong. */
    val splitApkPaths: List<String> = emptyList(),
    val isSystem: Boolean,
    val apkSizeBytes: Long,
)

/**
 * Daftar aplikasi terinstall via PackageManager. Aplikasi sistem yang tidak
 * punya launcher disembunyikan secara default — yang bisa digandakan adalah
 * aplikasi yang memang bisa dibuka user (WhatsApp, Muse, dsb).
 */
class InstalledAppsRepository(private val packageManager: PackageManager) {

    @Suppress("DEPRECATION")
    fun loadInstalledApps(): List<InstalledApp> {
        val apps = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            packageManager.getInstalledApplications(
                PackageManager.ApplicationInfoFlags.of(0),
            )
        } else {
            packageManager.getInstalledApplications(0)
        }
        return apps
            .filter { it.flags and ApplicationInfo.FLAG_SYSTEM == 0 || hasLauncher(it.packageName) }
            .mapNotNull { info ->
                val source = info.sourceDir ?: return@mapNotNull null
                val apkFile = java.io.File(source)
                if (!apkFile.exists()) return@mapNotNull null
                // Split APK (App Bundle): WhatsApp, Muse, dsb. terinstall sebagai
                // base.apk + split_*.apk. Tanpa split, base.apk saja tidak lengkap
                // dan pemeriksaan container pasti gagal.
                val splits = info.splitSourceDirs?.toList().orEmpty()
                    .filter { java.io.File(it).exists() }
                val totalSize = apkFile.length() +
                    splits.sumOf { java.io.File(it).length() }
                InstalledApp(
                    packageName = info.packageName,
                    label = packageManager.getApplicationLabel(info).toString(),
                    icon = runCatching { packageManager.getApplicationIcon(info) }.getOrNull(),
                    versionName = runCatching {
                        packageManager.getPackageInfo(info.packageName, 0).versionName
                    }.getOrNull(),
                    sourceApkPath = source,
                    splitApkPaths = splits,
                    isSystem = info.flags and ApplicationInfo.FLAG_SYSTEM != 0,
                    apkSizeBytes = totalSize,
                )
            }
            .sortedBy { it.label.lowercase() }
    }

    private fun hasLauncher(packageName: String): Boolean {
        return packageManager.getLaunchIntentForPackage(packageName) != null
    }
}
