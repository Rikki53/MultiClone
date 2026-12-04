package com.tonvix.multiclone.virtual

import android.content.Context
import java.io.File
import java.io.FileInputStream
import java.security.MessageDigest

/**
 * Virtual space di penyimpanan privat MultiClone.
 *
 * Struktur per clone (TIDAK PERNAH bercampur antar clone):
 * ```
 * filesDir/virtual_space/<cloneId>/
 *   apk/base.apk        <- salinan APK sumber (dibaca saja saat jalan)
 *   data/               <- data privat clone (pengganti /data/data/<pkg>)
 *   cache/              <- cache clone
 * ```
 * Tidak ada Work Profile, tidak ada root, tidak ada ADB: semua ini hanya
 * direktori biasa di dalam penyimpanan privat aplikasi host.
 */
class VirtualSpaceManager(private val context: Context) {

    fun spaceRoot(): File = File(context.filesDir, "virtual_space").apply { mkdirs() }

    fun cloneDir(cloneId: String): File = File(spaceRoot(), cloneId).apply { mkdirs() }

    fun cloneDataDir(cloneId: String): File = File(cloneDir(cloneId), "data").apply { mkdirs() }

    fun cloneCacheDir(cloneId: String): File = File(cloneDir(cloneId), "cache").apply { mkdirs() }

    fun cloneApkFile(cloneId: String): File = File(cloneDir(cloneId), "apk/base.apk")

    /** Salin APK sumber ke dalam ruang virtual clone. Mengembalikan SHA-256. */
    fun copyApkIntoSpace(sourceApkPath: String, cloneId: String): String =
        copyApkIntoSpace(sourceApkPath, emptyList(), cloneId)

    /** Salin base APK + semua split APK ke dalam ruang virtual clone. */
    fun copyApkIntoSpace(sourceApkPath: String, splitApkPaths: List<String>, cloneId: String): String {
        val source = File(sourceApkPath)
        require(source.exists()) { "APK sumber tidak ditemukan: $sourceApkPath" }
        val dest = cloneApkFile(cloneId)
        dest.parentFile?.mkdirs()
        source.copyTo(dest, overwrite = true)
        // Split APK ikut disalin (split-0.apk, split-1.apk, ...) supaya
        // base.apk yang tidak lengkap tidak membuat pemeriksaan gagal.
        splitApkPaths.forEachIndexed { index, splitPath ->
            runCatching {
                val splitFile = File(splitPath)
                if (splitFile.exists()) {
                    splitFile.copyTo(
                        File(dest.parentFile, "split-$index.apk"),
                        overwrite = true,
                    )
                }
            }
        }
        cloneDataDir(cloneId)
        cloneCacheDir(cloneId)
        return sha256(dest)
    }

    fun nextCloneNumber(existing: List<com.tonvix.multiclone.data.Clone>, packageName: String): Int {
        val max = existing.filter { it.packageName == packageName }.maxOfOrNull { it.number } ?: 0
        return max + 1
    }

    fun cloneDisplayName(appLabel: String, number: Int): String = "$appLabel $number"

    /** Total byte di direktori clone (APK + data + cache). */
    fun cloneSizeBytes(cloneId: String): Long = dirSize(cloneDir(cloneId))

    fun dataSizeBytes(cloneId: String): Long = dirSize(File(cloneDir(cloneId), "data"))

    fun cacheSizeBytes(cloneId: String): Long = dirSize(File(cloneDir(cloneId), "cache"))

    /** Hapus data clone (isi data/), APK salinan tetap ada. */
    fun clearData(cloneId: String): Boolean {
        val dataDir = File(cloneDir(cloneId), "data")
        return runCatching {
            dataDir.deleteRecursively()
            dataDir.mkdirs()
            true
        }.getOrDefault(false)
    }

    /** Hapus cache clone. */
    fun clearCache(cloneId: String): Boolean {
        val cacheDir = File(cloneDir(cloneId), "cache")
        return runCatching {
            cacheDir.deleteRecursively()
            cacheDir.mkdirs()
            true
        }.getOrDefault(false)
    }

    /** Hapus seluruh ruang virtual satu clone. */
    fun deleteClone(cloneId: String): Boolean =
        runCatching { cloneDir(cloneId).deleteRecursively() }.getOrDefault(false)

    companion object {
        fun dirSize(file: File): Long {
            if (!file.exists()) return 0L
            if (file.isFile) return file.length()
            var total = 0L
            file.listFiles()?.forEach { total += dirSize(it) }
            return total
        }

        fun sha256(file: File): String {
            val digest = MessageDigest.getInstance("SHA-256")
            FileInputStream(file).use { input ->
                val buffer = ByteArray(8192)
                var read: Int
                while (input.read(buffer).also { read = it } != -1) {
                    digest.update(buffer, 0, read)
                }
            }
            return digest.digest().joinToString("") { "%02x".format(it) }
        }

        fun formatSize(bytes: Long): String {
            if (bytes < 1024) return "$bytes B"
            val kb = bytes / 1024.0
            if (kb < 1024) return "%.1f KB".format(kb)
            val mb = kb / 1024.0
            if (mb < 1024) return "%.1f MB".format(mb)
            return "%.2f GB".format(mb / 1024.0)
        }
    }
}
