package com.tonvix.multiclone.virtual

import android.content.Context
import android.content.Intent
import com.tonvix.multiclone.MultiCloneApp
import com.tonvix.multiclone.data.Clone

/**
 * Orkestrasi peluncuran clone:
 * 1. Engine BlackBox siap + clone terinstall di engine (cek isInstalled)
 *    -> luncurkan lewat BlackBox (launchApk, pakai clone.userId).
 * 2. Clone TIDAK terinstall di engine -> clone lama (v1.0.1/v1.0.2, hanya
 *    salinan file di filesDir, bukan install engine). Sampaikan dengan
 *    jujur di VirtualHostActivity: hapus lalu buat ulang. JANGAN pura-pura
 *    jalan, dan TIDAK PERNAH fallback ke aplikasi asli.
 * 3. Engine belum siap (gagal start) -> sampaikan alasannya apa adanya.
 */
object CloneLauncher {

    fun launch(context: Context, clone: Clone): LaunchResult {
        val blackBox = BlackBoxEngineAdapter(context)
        if (!blackBox.isReady()) {
            return LaunchResult(
                false,
                "Engine virtual belum siap",
                "Clone tidak bisa diluncurkan karena engine BlackBox " +
                    "gagal start: " +
                    (MultiCloneApp.engineInitError ?: "tidak diketahui") +
                    ". Coba tutup total aplikasi lalu buka lagi.",
                "Paket: ${clone.packageName}\nuserId: ${clone.userId}",
            )
        }
        if (!blackBox.isInstalled(clone.packageName, clone.userId)) {
            return LaunchResult(
                false,
                "Clone lama perlu dibuat ulang",
                "Clone ${clone.displayName} dibuat sebelum engine BlackBox " +
                    "terpasang, jadi tidak ada di virtual space engine. " +
                    "Hapus clone ini lalu buat baru — clone baru langsung " +
                    "bisa dibuka.",
                "Paket: ${clone.packageName}\nuserId: ${clone.userId}\n\n" +
                    "Clone lama hanya berupa salinan file di penyimpanan " +
                    "privat, bukan install engine.",
            )
        }
        return blackBox.launchClone(clone)
    }

    fun openHostActivity(context: Context, clone: Clone, result: LaunchResult) {
        val intent = Intent(context, VirtualHostActivity::class.java).apply {
            // Dipanggil dari applicationContext (ViewModel) -> wajib NEW_TASK.
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra(VirtualHostActivity.EXTRA_CLONE_ID, clone.id)
            putExtra(VirtualHostActivity.EXTRA_TITLE, result.title)
            putExtra(VirtualHostActivity.EXTRA_MESSAGE, result.message)
            putExtra(VirtualHostActivity.EXTRA_DETAIL, result.detail)
        }
        context.startActivity(intent)
    }
}
