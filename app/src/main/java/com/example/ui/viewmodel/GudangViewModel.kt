package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.KaryaRepository
import com.example.model.KaryaIslami
import com.example.model.KaryaJenis
import com.example.model.MainTab
import com.example.model.ReaderTextSize
import java.util.Calendar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GudangUiState(
    val isLoading: Boolean = true,
    val allKarya: List<KaryaIslami> = emptyList(),
    val puisiList: List<KaryaIslami> = emptyList(),
    val pantunList: List<KaryaIslami> = emptyList(),
    val puisiCategories: List<String> = emptyList(),
    val pantunCategories: List<String> = emptyList(),
    val puisiCategoryCounts: Map<String, Int> = emptyMap(),
    val pantunCategoryCounts: Map<String, Int> = emptyMap(),
    val filteredPuisi: List<KaryaIslami> = emptyList(),
    val filteredPantun: List<KaryaIslami> = emptyList(),
    val savedKaryaList: List<KaryaIslami> = emptyList(),
    val selectedTab: MainTab = MainTab.BERANDA,
    val puisiQuery: String = "",
    val puisiSelectedCategory: String = "Semua",
    val puisiSelectedJenjang: String = "Semua",
    val pantunQuery: String = "",
    val pantunSelectedCategory: String = "Semua",
    val pantunSelectedAcara: String = "Semua",
    val favoritFilterJenis: KaryaJenis? = null,
    val favoritShowPracticedOnly: Boolean = false,
    val favoriteIds: Set<String> = emptySet(),
    val practicedIds: Set<String> = emptySet(),
    val readerTextSize: ReaderTextSize = ReaderTextSize.SEDANG,
    val isDarkMode: Boolean = false,
    val selectedKaryaId: String? = null,
    val isStageMode: Boolean = false
) {
    val selectedKarya: KaryaIslami?
        get() = selectedKaryaId?.let { id -> allKarya.firstOrNull { it.id == id } }

    val dailyPuisi: KaryaIslami?
        get() = if (puisiList.isEmpty()) null else {
            val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
            puisiList[day % puisiList.size]
        }

    val dailyPantun: KaryaIslami?
        get() = if (pantunList.isEmpty()) null else {
            val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
            pantunList[(day * 3 + 7) % pantunList.size]
        }
}

class GudangViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = KaryaRepository(application.applicationContext)

    private val allKaryaFlow = MutableStateFlow<List<KaryaIslami>>(emptyList())
    private val isLoadingFlow = MutableStateFlow(true)
    private val selectedTabFlow = MutableStateFlow(MainTab.BERANDA)
    private val puisiQueryFlow = MutableStateFlow("")
    private val puisiCatFlow = MutableStateFlow("Semua")
    private val puisiJenjangFlow = MutableStateFlow("Semua")
    private val pantunQueryFlow = MutableStateFlow("")
    private val pantunCatFlow = MutableStateFlow("Semua")
    private val pantunAcaraFlow = MutableStateFlow("Semua")
    private val favoritJenisFlow = MutableStateFlow<KaryaJenis?>(null)
    private val favoritPracticedOnlyFlow = MutableStateFlow(false)
    private val selectedKaryaIdFlow = MutableStateFlow<String?>(null)
    private val stageModeFlow = MutableStateFlow(false)

    private data class PuisiFilter(
        val query: String,
        val cat: String,
        val jenjang: String
    )

    private data class PantunFilter(
        val query: String,
        val cat: String,
        val acara: String
    )

    private data class FilterState(
        val tab: MainTab,
        val puisi: PuisiFilter,
        val pantun: PantunFilter,
        val favoritJenis: KaryaJenis?,
        val favoritPracticedOnly: Boolean
    )

    private data class PrefsState(
        val favIds: Set<String>,
        val practicedIds: Set<String>,
        val readerSizeIdx: Int,
        val isDark: Boolean
    )

    private val puisiFilterFlow = combine(
        puisiQueryFlow,
        puisiCatFlow,
        puisiJenjangFlow
    ) { query, cat, jenjang ->
        PuisiFilter(query, cat, jenjang)
    }

    private val pantunFilterFlow = combine(
        pantunQueryFlow,
        pantunCatFlow,
        pantunAcaraFlow
    ) { query, cat, acara ->
        PantunFilter(query, cat, acara)
    }

    private val filterStateFlow = combine(
        selectedTabFlow,
        puisiFilterFlow,
        pantunFilterFlow,
        favoritJenisFlow,
        favoritPracticedOnlyFlow
    ) { tab, puisi, pantun, favJenis, practicedOnly ->
        FilterState(tab, puisi, pantun, favJenis, practicedOnly)
    }

    private val prefsStateFlow = combine(
        repository.favoriteIdsFlow,
        repository.practicedIdsFlow,
        repository.readerSizeIndexFlow,
        repository.darkModeFlow
    ) { favIds, practicedIds, readerSizeIdx, isDark ->
        PrefsState(favIds, practicedIds, readerSizeIdx, isDark)
    }

    private val dataStateFlow = combine(
        allKaryaFlow,
        isLoadingFlow,
        selectedKaryaIdFlow,
        stageModeFlow
    ) { allKarya, isLoading, selectedId, stageMode ->
        Triple(allKarya to isLoading, selectedId, stageMode)
    }

    val uiState: StateFlow<GudangUiState> = combine(
        dataStateFlow,
        filterStateFlow,
        prefsStateFlow
    ) { dataTriple, filter, prefs ->
        val (allKarya, isLoading) = dataTriple.first
        val selectedId = dataTriple.second
        val stageMode = dataTriple.third

        val puisi = allKarya.filter { it.jenis == KaryaJenis.PUISI }
        val pantun = allKarya.filter { it.jenis == KaryaJenis.PANTUN }
        val puisiCounts = puisi.groupingBy { it.kategori }.eachCount()
        val pantunCounts = pantun.groupingBy { it.kategori }.eachCount()

        val puisiQ = filter.puisi.query.trim().lowercase()
        val puisiNumQ = puisiQ.removePrefix("#").toIntOrNull()
        val filteredPuisi = puisi.filter { item ->
            val matchCat = filter.puisi.cat == "Semua" || item.kategori == filter.puisi.cat
            val matchJenjang = filter.puisi.jenjang == "Semua" || item.jenjang == filter.puisi.jenjang
            val matchQuery = puisiQ.isEmpty() ||
                (puisiNumQ != null && item.nomor == puisiNumQ) ||
                item.judul.lowercase().contains(puisiQ) ||
                item.isi.lowercase().contains(puisiQ) ||
                item.hikmah.lowercase().contains(puisiQ) ||
                item.acara.lowercase().contains(puisiQ)
            matchCat && matchJenjang && matchQuery
        }

        val pantunQ = filter.pantun.query.trim().lowercase()
        val pantunNumQ = pantunQ.removePrefix("#").toIntOrNull()
        val filteredPantun = pantun.filter { item ->
            val matchCat = filter.pantun.cat == "Semua" || item.kategori == filter.pantun.cat
            val matchAcara = filter.pantun.acara == "Semua" || item.acara == filter.pantun.acara
            val matchQuery = pantunQ.isEmpty() ||
                (pantunNumQ != null && item.nomor == pantunNumQ) ||
                item.judul.lowercase().contains(pantunQ) ||
                item.isi.lowercase().contains(pantunQ) ||
                item.hikmah.lowercase().contains(pantunQ) ||
                item.acara.lowercase().contains(pantunQ)
            matchCat && matchAcara && matchQuery
        }

        val savedKaryaList = allKarya.filter { item ->
            val baseMatch = if (filter.favoritPracticedOnly) {
                item.id in prefs.practicedIds
            } else {
                item.id in prefs.favIds
            }
            val jenisMatch = filter.favoritJenis == null || item.jenis == filter.favoritJenis
            baseMatch && jenisMatch
        }

        val sizes = ReaderTextSize.entries
        val textSize = sizes[prefs.readerSizeIdx.coerceIn(0, sizes.lastIndex)]

        GudangUiState(
            isLoading = isLoading,
            allKarya = allKarya,
            puisiList = puisi,
            pantunList = pantun,
            puisiCategories = listOf("Semua") + puisi.map { it.kategori }.distinct(),
            pantunCategories = listOf("Semua") + pantun.map { it.kategori }.distinct(),
            puisiCategoryCounts = puisiCounts,
            pantunCategoryCounts = pantunCounts,
            filteredPuisi = filteredPuisi,
            filteredPantun = filteredPantun,
            savedKaryaList = savedKaryaList,
            selectedTab = filter.tab,
            puisiQuery = filter.puisi.query,
            puisiSelectedCategory = filter.puisi.cat,
            puisiSelectedJenjang = filter.puisi.jenjang,
            pantunQuery = filter.pantun.query,
            pantunSelectedCategory = filter.pantun.cat,
            pantunSelectedAcara = filter.pantun.acara,
            favoritFilterJenis = filter.favoritJenis,
            favoritShowPracticedOnly = filter.favoritPracticedOnly,
            favoriteIds = prefs.favIds,
            practicedIds = prefs.practicedIds,
            readerTextSize = textSize,
            isDarkMode = prefs.isDark,
            selectedKaryaId = selectedId,
            isStageMode = stageMode
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GudangUiState()
    )

    init {
        viewModelScope.launch {
            val loaded = repository.loadAllKarya()
            allKaryaFlow.value = loaded
            isLoadingFlow.value = false
        }
    }

    fun selectTab(tab: MainTab) {
        selectedTabFlow.value = tab
    }

    fun openCategoryInPuisi(category: String) {
        puisiCatFlow.value = category
        puisiJenjangFlow.value = "Semua"
        puisiQueryFlow.value = ""
        selectedTabFlow.value = MainTab.PUISI
    }

    fun openCategoryInPantun(category: String) {
        pantunCatFlow.value = category
        pantunAcaraFlow.value = "Semua"
        pantunQueryFlow.value = ""
        selectedTabFlow.value = MainTab.PANTUN
    }

    fun openAcaraInPantun(acara: String) {
        pantunCatFlow.value = "Semua"
        pantunAcaraFlow.value = acara
        pantunQueryFlow.value = ""
        selectedTabFlow.value = MainTab.PANTUN
    }

    fun updatePuisiQuery(query: String) {
        puisiQueryFlow.value = query
    }

    fun selectPuisiCategory(category: String) {
        puisiCatFlow.value = category
    }

    fun selectPuisiJenjang(jenjang: String) {
        puisiJenjangFlow.value = jenjang
    }

    fun updatePantunQuery(query: String) {
        pantunQueryFlow.value = query
    }

    fun selectPantunCategory(category: String) {
        pantunCatFlow.value = category
    }

    fun selectPantunAcara(acara: String) {
        pantunAcaraFlow.value = acara
    }

    fun selectFavoritJenis(jenis: KaryaJenis?) {
        favoritJenisFlow.value = jenis
    }

    fun setFavoritShowPracticedOnly(practicedOnly: Boolean) {
        favoritPracticedOnlyFlow.value = practicedOnly
    }

    fun openKaryaDetail(id: String, stageMode: Boolean = false) {
        stageModeFlow.value = stageMode
        selectedKaryaIdFlow.value = id
    }

    fun openRandomKarya(jenis: KaryaJenis? = null, stageMode: Boolean = false) {
        val pool = when (jenis) {
            KaryaJenis.PUISI -> uiState.value.puisiList
            KaryaJenis.PANTUN -> uiState.value.pantunList
            null -> uiState.value.allKarya
        }
        if (pool.isNotEmpty()) {
            val picked = pool.random()
            openKaryaDetail(picked.id, stageMode = stageMode)
        }
    }

    fun closeKaryaDetail() {
        selectedKaryaIdFlow.value = null
        stageModeFlow.value = false
    }

    fun toggleStageMode() {
        stageModeFlow.value = !stageModeFlow.value
    }

    fun navigateDetailAdjacent(offset: Int) {
        val current = uiState.value.selectedKarya ?: return
        val list = if (current.jenis == KaryaJenis.PUISI) {
            uiState.value.filteredPuisi.ifEmpty { uiState.value.puisiList }
        } else {
            uiState.value.filteredPantun.ifEmpty { uiState.value.pantunList }
        }
        val idx = list.indexOfFirst { it.id == current.id }
        if (idx >= 0 && list.isNotEmpty()) {
            val nextIdx = (idx + offset + list.size) % list.size
            selectedKaryaIdFlow.value = list[nextIdx].id
        }
    }

    fun toggleFavorite(id: String) {
        viewModelScope.launch {
            repository.toggleFavorite(id)
        }
    }

    fun togglePracticed(id: String) {
        viewModelScope.launch {
            repository.togglePracticed(id)
        }
    }

    fun cycleReaderTextSize() {
        val currentIdx = ReaderTextSize.entries.indexOf(uiState.value.readerTextSize)
        val nextIdx = (currentIdx + 1) % ReaderTextSize.entries.size
        viewModelScope.launch {
            repository.setReaderSizeIndex(nextIdx)
        }
    }

    fun setReaderTextSize(size: ReaderTextSize) {
        viewModelScope.launch {
            repository.setReaderSizeIndex(ReaderTextSize.entries.indexOf(size))
        }
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            repository.toggleDarkMode()
        }
    }
}
