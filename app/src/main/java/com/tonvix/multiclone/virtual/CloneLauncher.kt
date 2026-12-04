package com.tonvix.multiclone.virtual

import android.content.Context
import android.content.Intent
import com.tonvix.multiclone.data.Clone
import java.io.File

/**
 * Orkestrasi peluncuran clone:
 * 1. Kalau AAR BlackBox ada dan READY -> luncurkan lewat BlackBox.
 * 2. Kalau tidak -> probe container lokal, hasilnya ditampilkan di
 *    VirtualHostActivity. TIDAK PERNAH fallback ke aplikasi asli.
 */
object CloneLauncher {

    fun launch(context: Context, clone: Clone, apkFile: File): LaunchResult {
        val blackBox = BlackBoxEngineAdapter()
        if (blackBox.isPresent()) {
            val result = blackBox.launchClone(clone)
            if (result.success) return result
            // BlackBox ada tapi menolak — sampaikan apa adanya, jangan
            // diam-diam membuka aplikasi asli.
            return result
        }
        return LocalVirtualEngine(context).launchClone(clone, apkFile)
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
