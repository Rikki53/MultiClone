package com.tonvix.multiclone.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tonvix.multiclone.data.Clone
import com.tonvix.multiclone.data.CloneStore
import com.tonvix.multiclone.data.InstalledApp
import com.tonvix.multiclone.data.InstalledAppsRepository
import com.tonvix.multiclone.virtual.BlackBoxEngineAdapter
import com.tonvix.multiclone.virtual.CloneLauncher
import com.tonvix.multiclone.virtual.EngineStatus
import com.tonvix.multiclone.virtual.LocalVirtualEngine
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
    private val blackBox = BlackBoxEngineAdapter()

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
    val engineName: String = if (blackBox.isPresent()) {
        blackBox.engineName
    } else {
        LocalVirtualEngine(context).engineName
    }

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

    /** Buat clone baru dari aplikasi terinstall. Bisa berkali-kali (WA 1, 2, 3…). */
    fun createClone(app: InstalledApp) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val existing = store.snapshot()
                val number = space.nextCloneNumber(existing, app.packageName)
                val id = UUID.randomUUID().toString()
                val sha = space.copyApkIntoSpace(app.sourceApkPath, app.splitApkPaths, id)
                val clone = Clone(
                    id = id,
                    packageName = app.packageName,
                    appLabel = app.label,
                    number = number,
                    displayName = space.cloneDisplayName(app.label, number),
                    versionName = app.versionName,
                    apkSha256 = sha,
                    createdAtMillis = System.currentTimeMillis(),
                )
                // Verifikasi container: APK harus bisa dibaca PackageManager.
                // Alasan gagal yang sebenarnya ditampilkan, bukan pesan generik.
                val probe = LocalVirtualEngine(context).probeApk(space.cloneApkFile(id))
                if (probe.packageName == null) {
                    space.deleteClone(id)
                    _statusMessage.value = "Gagal membuat ${clone.displayName}: ${probe.error ?: "APK tidak lolos pemeriksaan container."}"
                    return@launch
                }
                store.add(clone)
                refreshCloneSizes()
                _statusMessage.value = "${clone.displayName} dibuat. Data tersimpan terpisah di virtual space."
            }.onFailure { e ->
                _statusMessage.value = "Gagal membuat clone: ${e.message}"
            }
        }
    }

    fun openClone(clone: Clone) {
        viewModelScope.launch(Dispatchers.IO) {
            val apkFile = space.cloneApkFile(clone.id)
            val result = CloneLauncher.launch(context, clone, apkFile)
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
            store.remove(clone.id)
            space.deleteClone(clone.id)
            refreshCloneSizes()
            _statusMessage.value = "${clone.displayName} dihapus beserta datanya."
        }
    }

    fun clearCloneData(clone: Clone) {
        viewModelScope.launch(Dispatchers.IO) {
            val ok = space.clearData(clone.id)
            refreshCloneSizes()
            _statusMessage.value = if (ok) "Data ${clone.displayName} dibersihkan." else "Gagal membersihkan data."
        }
    }

    fun clearCloneCache(clone: Clone) {
        viewModelScope.launch(Dispatchers.IO) {
            val ok = space.clearCache(clone.id)
            refreshCloneSizes()
            _statusMessage.value = if (ok) "Cache ${clone.displayName} dibersihkan." else "Gagal membersihkan cache."
        }
    }

    fun consumeStatusMessage() {
        _statusMessage.value = null
    }
}
