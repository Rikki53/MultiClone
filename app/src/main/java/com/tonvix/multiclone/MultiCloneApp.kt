package com.tonvix.multiclone

import android.app.Application
import android.content.Context
import android.util.Log
import com.tonvix.multiclone.virtual.VirtualSpaceManager
import top.niunaijun.blackbox.BlackBoxCore
import top.niunaijun.blackbox.app.configuration.ClientConfiguration

/**
 * Inisialisasi engine virtual BlackBox (ALEX5402/NewBlackbox):
 * - attachBaseContext: BlackBoxCore.get().doAttachBaseContext(base,
 *   ClientConfiguration) — mengaitkan proses ke virtual space. Berjalan di
 *   SETIAP proses APK ini (main, :black server, dan proses stub :pN
 *   tempat clone berjalan).
 * - onCreate: BlackBoxCore.get().doCreate() — menghidupkan server engine
 *   (proses :black, DaemonService keep-alive).
 *
 * Kalau init engine gagal, aplikasi TIDAK BOLEH mati saat startup.
 * Kegagalan dicatat di [engineInitError] dan aplikasi lanjut jalan dalam
 * degraded mode: [com.tonvix.multiclone.virtual.BlackBoxEngineAdapter]
 * menolak setiap operasi dengan pesan yang jelas, bukan memanggil engine
 * yang sudah mati.
 */
class MultiCloneApp : Application() {

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        try {
            BlackBoxCore.get().doAttachBaseContext(
                base,
                object : ClientConfiguration() {
                    override fun getHostPackageName(): String = base.packageName
                },
            )
        } catch (e: Throwable) {
            engineInitError = "attachBaseContext: ${e.message}"
            Log.e(TAG, "engine init gagal di attachBaseContext", e)
        }
    }

    override fun onCreate() {
        super.onCreate()
        try {
            BlackBoxCore.get().doCreate()
        } catch (e: Throwable) {
            engineInitError = "onCreate: ${e.message}"
            Log.e(TAG, "engine init gagal di onCreate", e)
        }
        if (engineInitError == null) {
            engineInitOk = true
        }
        VirtualSpaceManager(this).spaceRoot()
    }

    companion object {
        private const val TAG = "MultiCloneApp"

        /** Non-null kalau init engine gagal; aplikasi jalan degraded. */
        @Volatile
        var engineInitError: String? = null
            private set

        @Volatile
        var engineInitOk: Boolean = false
            private set

        fun engineStatus(): String =
            if (engineInitError == null) "OK" else "gagal start: $engineInitError"
    }
}
