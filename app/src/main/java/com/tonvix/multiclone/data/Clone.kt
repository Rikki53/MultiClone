package com.tonvix.multiclone.data

import kotlinx.serialization.Serializable

/**
 * Satu salinan (clone) dari sebuah aplikasi terinstall.
 *
 * [id] stabil dan unik, dipakai sebagai nama direktori virtual:
 * filesDir/virtual_space/<id>/ — data tiap clone TIDAK PERNAH bercampur.
 * [number] adalah nomor urut per [packageName]: WhatsApp 1, WhatsApp 2,
 * WhatsApp 3 — aplikasi asli yang terinstall TIDAK dihitung.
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
) {
    /** Direktori virtual clone ini, relatif terhadap filesDir. */
    fun relativeDir(): String = "virtual_space/$id"
}
