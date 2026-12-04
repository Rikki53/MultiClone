package com.tonvix.multiclone.virtual

import com.tonvix.multiclone.data.Clone
import java.io.File

/**
 * Adapter ke BlackBox Core (ALEX5402/NewBlackbox) — SEMUA akses lewat
 * reflection, supaya aplikasi tetap bisa compile dan jalan TANPA AAR.
 *
 * API yang dipakai (dari Docs.md NewBlackbox, commit 89b59836):
 * - BlackBoxCore.get().installPackageAsUser(File apkFile, int userId)
 *   -> InstallResult { isSuccess(), getPackageName(), getErrorMessage() }
 * - BlackBoxCore.get().uninstallPackage(String packageName, int userId)
 * - BlackBoxCore.get().clearAppData(String packageName, int userId)
 * - BlackBoxCore.get().isAppInstalled(String packageName, int userId)
 * - Peluncuran: launchApk(String, int) bila ada di commit yang dipakai,
 *   fallback ke startVirtualProcess(String, int).
 *
 * CARA AKTIF: build AAR Bcore dari repo NewBlackbox, taruh di app/libs/
 * (lihat docs/engine/BLACKBOX_INTEGRATION.md). Tanpa AAR, [status] adalah
 * NOT_INSTALLED dan peluncuran dialihkan ke [LocalVirtualEngine].
 */
class BlackBoxEngineAdapter {

    override fun toString(): String = "BlackBoxEngineAdapter"

    val engineName: String = "BlackBox (NewBlackbox / ALEX5402)"

    val status: EngineStatus
        get() = if (isPresent()) EngineStatus.READY else EngineStatus.NOT_INSTALLED

    fun isPresent(): Boolean = runCatching {
        Class.forName("top.niunaijun.blackbox.BlackBoxCore")
        true
    }.getOrDefault(false)

    private fun coreInstance(): Any? = runCatching {
        val clazz = Class.forName("top.niunaijun.blackbox.BlackBoxCore")
        clazz.getMethod("get").invoke(null)
    }.getOrNull()

    fun installClone(apkFile: File, virtualUserId: Int): Boolean {
        val core = coreInstance() ?: return false
        return runCatching {
            val result = core.javaClass
                .getMethod("installPackageAsUser", File::class.java, Int::class.javaPrimitiveType)
                .invoke(core, apkFile, virtualUserId)
            // InstallResult.isSuccess()
            result?.javaClass?.getMethod("isSuccess")?.invoke(result) as? Boolean ?: false
        }.getOrDefault(false)
    }

    fun launchClone(clone: Clone): LaunchResult {
        val core = coreInstance()
            ?: return LaunchResult(false, "BlackBox tidak ditemukan", "AAR BlackBox belum dipasang di app/libs/.")
        return runCatching {
            // Coba launchApk dulu, lalu startVirtualProcess sebagai fallback.
            val launched = tryLaunch(core, "launchApk", clone)
                ?: tryLaunch(core, "startVirtualProcess", clone)
                ?: false
            if (launched) {
                LaunchResult(true, "Clone diluncurkan", "${clone.displayName} berjalan di virtual space BlackBox.")
            } else {
                LaunchResult(
                    false,
                    "BlackBox menolak peluncuran",
                    "Engine mengembalikan false untuk ${clone.packageName}. " +
                        "Lihat logcat (tag BlackBox) untuk detailnya.",
                )
            }
        }.getOrElse { e ->
            LaunchResult(false, "Gagal memanggil BlackBox", "Reflection error: ${e.message}")
        }
    }

    private fun tryLaunch(core: Any, methodName: String, clone: Clone): Boolean? {
        return runCatching {
            val method = core.javaClass.getMethod(
                methodName,
                String::class.java,
                Int::class.javaPrimitiveType,
            )
            method.invoke(core, clone.packageName, 0) as? Boolean
        }.getOrNull()
    }

    fun uninstallClone(packageName: String, virtualUserId: Int): Boolean {
        val core = coreInstance() ?: return false
        return runCatching {
            core.javaClass.getMethod(
                "uninstallPackage",
                String::class.java,
                Int::class.javaPrimitiveType,
            ).invoke(core, packageName, virtualUserId)
            true
        }.getOrDefault(false)
    }
}
