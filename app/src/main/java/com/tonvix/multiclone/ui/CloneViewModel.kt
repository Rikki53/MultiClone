package com.tonvix.multiclone.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tonvix.multiclone.MultiCloneApp
import com.tonvix.multiclone.data.Clone
import com.tonvix.multiclone.data.CloneStore
import com.tonvix.multiclone.data.InstalledApp
import com.tonvix.multiclone.data.InstalledAppsRepository
import com.tonvix.multiclone.virtual.BlackBoxEngineAdapter
import com.tonvix.multiclone.virtual.CloneLauncher
import com.tonvix.multiclone.virtual.EngineStatus
import com.tonvix.multiclone.virtual.VirtualSpaceManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

class CloneViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val store = CloneStore(context)
    private val space = VirtualSpaceManager(context)
    private val blackBox = BlackBoxEngineAdapter(context)

    val clones: StateFlow<List<Clone>> = store.clones.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList(),
    )

    private val _installedApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    val installedApps: StateFlow<List<InstalledApp>> = _installedApps.asStateFlow()

    private val _isLoadingApps = MutableStateFlow(false)
    val isLoadingApps: StateFlow<Boolean> = _isLoadingApps.asStateFlow()

    private val _cloneSizes = MutableStateFlow<Map<String, Long>>(emptyMap())
    val cloneSizes: StateFlow<Map<String, Long>> = _cloneSizes.asStateFlow()

    /** Pesan status terakhir (untuk Snackbar). */
    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    val engineStatus: EngineStatus = blackBox.status
    val engineName: String = blackBox.engineName

    init {
        refreshCloneSizes()
    }

    fun refreshCloneSizes() {
        viewModelScope.launch(Dispatchers.IO) {
            val sizes = clones.value.associate { it.id to space.cloneSizeBytes(it.id) }
            _cloneSizes.value = sizes
        }
    }

    fun loadInstalledApps() {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoadingApps.value = true
            val repo = InstalledAppsRepository(context.packageManager)
            _installedApps.value = repo.loadInstalledApps()
            _isLoadingApps.value = false
        }
    }

    /**
     * Buat clone baru dari aplikasi terinstall. Bisa berkali-kali (WA 1, 2, 3…).
     *
     * Alur utama (engine): cari userId kosong pertama untuk paket itu
     * (0..9, cek isInstalled) lalu installPackageAsUser(packageName, userId)
     * — ENGINE yang menyalin base APK + semua split (patch MaxCloner).
     * Salinan APK lama di filesDir/virtual_space hanya dipertahankan sebagai
     * jalur import file tunggal, bukan untuk clone dari aplikasi terinstall.
     */
    fun createClone(app: InstalledApp) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                if (!blackBox.isReady()) {
                    _statusMessage.value =
                        "Engine virtual belum siap: " +
                            (MultiCloneApp.engineInitError ?: "BlackBox gagal start.") +
                            " Clone tidak bisa dibuat."
                    return@launch
                }
                val existing = store.snapshot()
                val number = space.nextCloneNumber(existing, app.packageName)
                val displayName = space.cloneDisplayName(app.label, number)
                val userId = blackBox.firstFreeUserId(app.packageName)
                if (userId == -2) {
                    _statusMessage.value =
                        "Tidak bisa memeriksa virtual space untuk ${app.label}. " +
                            "Coba tutup total aplikasi lalu buka lagi."
                    return@launch
                }
                if (userId < 0) {
                    _statusMessage.value =
                        "Sudah 10 clone untuk ${app.label} (batas userId 0–9). " +
                            "Hapus satu clone dulu."
                    return@launch
                }
                val result = blackBox.installFromHost(app.packageName, userId)
                if (!result.success) {
                    _statusMessage.value =
                        "Gagal membuat $displayName: ${result.msg ?: "Install engine gagal."}"
                    return@launch
                }
                val clone = Clone(
                    id = UUID.randomUUID().toString(),
                    packageName = app.packageName,
                    appLabel = app.label,
                    number = number,
                    displayName = displayName,
                    versionName = app.versionName,
                    apkSha256 = null,
                    createdAtMillis = System.currentTimeMillis(),
                    userId = userId,
                )
                store.add(clone)
                refreshCloneSizes()
                _statusMessage.value = "$displayName dibuat. Ketuk ikonnya untuk membuka."
            }.onFailure { e ->
                _statusMessage.value = "Gagal membuat clone: ${e.message}"
            }
        }
    }

    fun openClone(clone: Clone) {
        viewModelScope.launch(Dispatchers.IO) {
            val result = CloneLauncher.launch(context, clone)
            if (result.success) {
                store.update(clone.copy(lastLaunchedAtMillis = System.currentTimeMillis()))
            } else {
                withContext(Dispatchers.Main) {
                    CloneLauncher.openHostActivity(context, clone, result)
                }
            }
        }
    }

    fun deleteClone(clone: Clone) {
        viewModelScope.launch(Dispatchers.IO) {
            // Hapus dari engine dulu (clone engine), lalu catatan + sisa file lama.
            if (blackBox.isReady()) {
                blackBox.uninstall(clone.packageName, clone.userId)
            }
            store.remove(clone.id)
            space.deleteClone(clone.id)
            refreshCloneSizes()
            _statusMessage.value = "${clone.displayName} dihapus beserta datanya."
        }
    }

    fun clearCloneData(clone: Clone) {
        viewModelScope.launch(Dispatchers.IO) {
            val ok = if (blackBox.isReady()) {
                blackBox.clearData(clone.packageName, clone.userId)
            } else {
                // Clone lama (hanya salinan file): bersihkan direktori lokal.
                space.clearData(clone.id)
            }
            refreshCloneSizes()
            _statusMessage.value = if (ok) "Data ${clone.displayName} dibersihkan." else "Gagal membersihkan data."
        }
    }

    fun clearCloneCache(clone: Clone) {
        viewModelScope.launch(Dispatchers.IO) {
            val ok = if (blackBox.isReady()) {
                blackBox.clearCache(clone.packageName, clone.userId)
            } else {
                space.clearCache(clone.id)
            }
            refreshCloneSizes()
            _statusMessage.value = if (ok) "Cache ${clone.displayName} dibersihkan." else "Gagal membersihkan cache."
        }
    }

    fun consumeStatusMessage() {
        _statusMessage.value = null
    }
}
