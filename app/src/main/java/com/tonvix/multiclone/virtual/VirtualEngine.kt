package com.tonvix.multiclone.virtual

import com.tonvix.multiclone.data.Clone
import java.io.File

/** Status engine virtual yang tersedia di build ini. */
enum class EngineStatus {
    /** Engine BlackBox (AAR) tidak ada di build ini. */
    NOT_INSTALLED,

    /** Engine BlackBox terdeteksi dan siap dipakai. */
    READY,

    /** Engine terdeteksi tapi gagal diinisialisasi. */
    ERROR,
}

data class LaunchResult(
    val success: Boolean,
    val title: String,
    val message: String,
    val detail: String = "",
)

/**
 * Kontrak engine virtual. Implementasi pertama adalah [LocalVirtualEngine]
 * (container lokal jujur, tanpa Work Profile, tanpa root). Kalau AAR
 * BlackBox dipasang di app/libs/, [BlackBoxEngineAdapter] mengambil alih
 * peluncuran penuh.
 */
interface VirtualEngine {
    val engineName: String
    val status: EngineStatus

    /** Daftarkan APK clone ke dalam virtual space. */
    fun installClone(apkFile: File, virtualUserId: Int): Boolean

    /** Luncurkan clone. TIDAK PERNAH membuka aplikasi asli secara diam-diam. */
    fun launchClone(clone: Clone, apkFile: File): LaunchResult
}
