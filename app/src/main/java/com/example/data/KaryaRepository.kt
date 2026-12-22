package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.KaryaIslami
import com.example.model.KaryaJenis
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "gudang_puisi_prefs")

class KaryaRepository(private val context: Context) {

    private object PrefKeys {
        val FAVORITE_IDS = stringSetPreferencesKey("favorite_ids")
        val PRACTICED_IDS = stringSetPreferencesKey("practiced_ids")
        val READER_SIZE_INDEX = intPreferencesKey("reader_size_index")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
    }

    suspend fun loadAllKarya(): List<KaryaIslami> = withContext(Dispatchers.IO) {
        val assetFiles = context.assets.list("").orEmpty().toList()
        val puisiFiles = assetFiles
            .filter { it.startsWith("puisi_") && it.endsWith(".json") }
            .sorted()
        val pantunFiles = assetFiles
            .filter { it.startsWith("pantun_") && it.endsWith(".json") }
            .sorted()

        val puisiList = puisiFiles
            .flatMap { parseAsset(it, KaryaJenis.PUISI) }
            .sortedBy { it.nomor }
        val pantunList = pantunFiles
            .flatMap { parseAsset(it, KaryaJenis.PANTUN) }
            .sortedBy { it.nomor }

        puisiList + pantunList
    }

    private fun parseAsset(fileName: String, jenis: KaryaJenis): List<KaryaIslami> {
        val jsonText = context.assets.open(fileName).bufferedReader().use { it.readText() }
        val jsonArray = JSONArray(jsonText)
        val result = ArrayList<KaryaIslami>(jsonArray.length())
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            result.add(
                KaryaIslami(
                    id = obj.getString("id"),
                    nomor = obj.getInt("nomor"),
                    jenis = jenis,
                    judul = obj.getString("judul"),
                    kategori = obj.getString("kategori"),
                    jenjang = obj.getString("jenjang"),
                    acara = obj.getString("acara"),
                    isi = obj.getString("isi"),
                    hikmah = obj.getString("hikmah"),
                    tipsPentas = obj.getString("tipsPentas")
                )
            )
        }
        return result
    }

    val favoriteIdsFlow: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[PrefKeys.FAVORITE_IDS] ?: emptySet()
    }

    val practicedIdsFlow: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        prefs[PrefKeys.PRACTICED_IDS] ?: emptySet()
    }

    val readerSizeIndexFlow: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[PrefKeys.READER_SIZE_INDEX] ?: 1
    }

    val darkModeFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[PrefKeys.DARK_MODE] ?: false
    }

    suspend fun toggleFavorite(id: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[PrefKeys.FAVORITE_IDS] ?: emptySet()
            prefs[PrefKeys.FAVORITE_IDS] = if (id in current) current - id else current + id
        }
    }

    suspend fun togglePracticed(id: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[PrefKeys.PRACTICED_IDS] ?: emptySet()
            prefs[PrefKeys.PRACTICED_IDS] = if (id in current) current - id else current + id
        }
    }

    suspend fun setReaderSizeIndex(index: Int) {
        context.dataStore.edit { prefs ->
            prefs[PrefKeys.READER_SIZE_INDEX] = index
        }
    }

    suspend fun toggleDarkMode() {
        context.dataStore.edit { prefs ->
            val current = prefs[PrefKeys.DARK_MODE] ?: false
            prefs[PrefKeys.DARK_MODE] = !current
        }
    }
}
