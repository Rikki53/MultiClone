package com.tonvix.multiclone.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.cloneDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "multiclone_clones",
)

/**
 * Penyimpanan daftar clone. Sengaja sederhana (DataStore + JSON) — tidak ada
 * server, tidak ada akun, semua data hanya di HP user.
 */
class CloneStore(private val context: Context) {

    private val clonesKey = stringPreferencesKey("clones_json")
    private val json = Json { ignoreUnknownKeys = true }

    val clones: Flow<List<Clone>> = context.cloneDataStore.data.map { prefs ->
        val raw = prefs[clonesKey].orEmpty()
        if (raw.isBlank()) emptyList() else runCatching {
            json.decodeFromString<List<Clone>>(raw)
        }.getOrDefault(emptyList())
    }

    suspend fun snapshot(): List<Clone> = clones.first()

    suspend fun add(clone: Clone) {
        context.cloneDataStore.edit { prefs ->
            val current = snapshot()
            prefs[clonesKey] = json.encodeToString(current + clone)
        }
    }

    suspend fun update(updated: Clone) {
        context.cloneDataStore.edit { prefs ->
            val current = snapshot().map { if (it.id == updated.id) updated else it }
            prefs[clonesKey] = json.encodeToString(current)
        }
    }

    suspend fun remove(cloneId: String) {
        context.cloneDataStore.edit { prefs ->
            val current = snapshot().filterNot { it.id == cloneId }
            prefs[clonesKey] = json.encodeToString(current)
        }
    }
}
