package com.tonvix.multiclone.data

import kotlinx.serialization.Serializable

/**
 * Satu salinan (clone) dari sebuah aplikasi terinstall.
 *
 * [id] stabil dan unik, dipakai sebagai nama direktori virtual:
 * filesDir/virtual_space/<id>/ — data tiap clone TIDAK PERNAH bercampur.
 * [number] adalah nomor urut per [packageName]: WhatsApp 1, WhatsApp 2,
 * WhatsApp 3 — aplikasi asli yang terinstall TIDAK dihitung.
 * [userId] adalah user virtual BlackBox tempat clone ini terinstall
 * (0, 1, 2, ...). Clone baru: userId kosong pertama untuk paket itu
 * (biasanya number - 1). Clone lama (v1.0.1/v1.0.2, hanya salinan file)
 * tidak punya userId engine — default 0, dan TIDAK BISA dibuka via
 * engine (lihat CloneLauncher): harus dibuat ulang.
 */
@Serializable
data class Clone(
    val id: String,
    val packageName: String,
    val appLabel: String,
    val number: Int,
    val displayName: String,
    val versionName: String?,
    val apkSha256: String?,
    val createdAtMillis: Long,
    val lastLaunchedAtMillis: Long? = null,
    val userId: Int = 0,
) {
    /** Direktori virtual clone ini, relatif terhadap filesDir. */
    fun relativeDir(): String = "virtual_space/$id"
}
