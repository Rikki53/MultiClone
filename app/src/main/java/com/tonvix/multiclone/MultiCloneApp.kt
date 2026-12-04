package com.tonvix.multiclone

import android.app.Application
import com.tonvix.multiclone.virtual.VirtualSpaceManager

/** Inisialisasi ruang virtual (direktori) saat aplikasi pertama dibuka. */
class MultiCloneApp : Application() {
    override fun onCreate() {
        super.onCreate()
        VirtualSpaceManager(this).spaceRoot()
    }
}
