package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.KaryaIslami
import com.example.model.KaryaJenis
import com.example.model.MainTab
import com.example.ui.screens.BerandaScreen
import com.example.ui.screens.DetailBacaScreen
import com.example.ui.screens.FavoritScreen
import com.example.ui.screens.KoleksiScreen
import com.example.ui.theme.GudangPuisiTheme
import com.example.ui.theme.LoraFontFamily
import com.example.ui.viewmodel.GudangUiState
import com.example.ui.viewmodel.GudangViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: GudangViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            GudangPuisiTheme(darkTheme = uiState.isDarkMode) {
                GudangPuisiApp(
                    uiState = uiState,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
private fun GudangPuisiApp(
    uiState: GudangUiState,
    viewModel: GudangViewModel
) {
    val selectedKarya = uiState.selectedKarya

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isDesktop = maxWidth >= 960.dp
        val useRail = maxWidth >= 640.dp && !isDesktop

        // On Phone/Tablet or when Stage Mode is active on Desktop, DetailBacaScreen occupies full screen.
        if (selectedKarya != null && (!isDesktop || uiState.isStageMode)) {
            DetailBacaScreen(
                karya = selectedKarya,
                isFavorite = selectedKarya.id in uiState.favoriteIds,
                isPracticed = selectedKarya.id in uiState.practicedIds,
                readerTextSize = uiState.readerTextSize,
                isStageMode = uiState.isStageMode,
                onBack = { viewModel.closeKaryaDetail() },
                onToggleFavorite = { viewModel.toggleFavorite(selectedKarya.id) },
                onTogglePracticed = { viewModel.togglePracticed(selectedKarya.id) },
                onCycleTextSize = { viewModel.cycleReaderTextSize() },
                onToggleStageMode = { viewModel.toggleStageMode() },
                onNavigateAdjacent = { offset -> viewModel.navigateDetailAdjacent(offset) },
                isSplitPane = false
            )
            return@BoxWithConstraints
        }

        if (isDesktop && selectedKarya != null && uiState.selectedTab == MainTab.BERANDA) {
            BackHandler {
                viewModel.closeKaryaDetail()
            }
        } else if (uiState.selectedTab != MainTab.BERANDA) {
            BackHandler {
                viewModel.selectTab(MainTab.BERANDA)
            }
        }

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail && !isDesktop) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = uiState.selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                modifier = Modifier.testTag("nav_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isDesktop) {
                    DesktopSidebar(
                        uiState = uiState,
                        onSelectTab = { tab ->
                            viewModel.selectTab(tab)
                            if (tab == MainTab.BERANDA) {
                                viewModel.closeKaryaDetail()
                            }
                        },
                        onOpenRandomPentas = { viewModel.openRandomKarya(null, stageMode = true) },
                        onToggleDarkMode = { viewModel.toggleDarkMode() }
                    )
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                } else if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.weight(0.2f))
                        MainTab.entries.forEach { tab ->
                            val selected = uiState.selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("rail_${tab.route}")
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center)
                        )
                    } else if (isDesktop && selectedKarya != null && uiState.selectedTab == MainTab.BERANDA) {
                        DetailBacaScreen(
                            karya = selectedKarya,
                            isFavorite = selectedKarya.id in uiState.favoriteIds,
                            isPracticed = selectedKarya.id in uiState.practicedIds,
                            readerTextSize = uiState.readerTextSize,
                            isStageMode = uiState.isStageMode,
                            onBack = { viewModel.closeKaryaDetail() },
                            onToggleFavorite = { viewModel.toggleFavorite(selectedKarya.id) },
                            onTogglePracticed = { viewModel.togglePracticed(selectedKarya.id) },
                            onCycleTextSize = { viewModel.cycleReaderTextSize() },
                            onToggleStageMode = { viewModel.toggleStageMode() },
                            onNavigateAdjacent = { offset -> viewModel.navigateDetailAdjacent(offset) },
                            isSplitPane = true
                        )
                    } else {
                        val showMasterDetail = isDesktop &&
                            selectedKarya != null &&
                            uiState.selectedTab != MainTab.BERANDA

                        Row(modifier = Modifier.fillMaxSize()) {
                            Box(
                                modifier = Modifier
                                    .weight(if (showMasterDetail) 0.47f else 1f)
                                    .fillMaxHeight()
                            ) {
                                TabContent(
                                    uiState = uiState,
                                    viewModel = viewModel,
                                    selectedKaryaId = if (showMasterDetail) selectedKarya?.id else null
                                )
                            }

                            if (showMasterDetail && selectedKarya != null) {
                                VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Box(
                                    modifier = Modifier
                                        .weight(0.53f)
                                        .fillMaxHeight()
                                ) {
                                    DetailBacaScreen(
                                        karya = selectedKarya,
                                        isFavorite = selectedKarya.id in uiState.favoriteIds,
                                        isPracticed = selectedKarya.id in uiState.practicedIds,
                                        readerTextSize = uiState.readerTextSize,
                                        isStageMode = uiState.isStageMode,
                                        onBack = { viewModel.closeKaryaDetail() },
                                        onToggleFavorite = { viewModel.toggleFavorite(selectedKarya.id) },
                                        onTogglePracticed = { viewModel.togglePracticed(selectedKarya.id) },
                                        onCycleTextSize = { viewModel.cycleReaderTextSize() },
                                        onToggleStageMode = { viewModel.toggleStageMode() },
                                        onNavigateAdjacent = { offset -> viewModel.navigateDetailAdjacent(offset) },
                                        isSplitPane = true
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabContent(
    uiState: GudangUiState,
    viewModel: GudangViewModel,
    selectedKaryaId: String?
) {
    Crossfade(
        targetState = uiState.selectedTab,
        label = "main_tab_crossfade"
    ) { tab ->
        when (tab) {
            MainTab.BERANDA -> BerandaScreen(
                uiState = uiState,
                onNavigateTab = { viewModel.selectTab(it) },
                onOpenKarya = { id, stage -> viewModel.openKaryaDetail(id, stage) },
                onOpenRandom = { jenis, stage -> viewModel.openRandomKarya(jenis, stage) },
                onOpenPuisiCategory = { viewModel.openCategoryInPuisi(it) },
                onOpenPantunCategory = { viewModel.openCategoryInPantun(it) },
                onOpenPantunAcara = { viewModel.openAcaraInPantun(it) },
                onToggleDarkMode = { viewModel.toggleDarkMode() }
            )

            MainTab.PUISI -> KoleksiScreen(
                jenis = KaryaJenis.PUISI,
                itemsList = uiState.filteredPuisi,
                totalCount = uiState.puisiList.size,
                query = uiState.puisiQuery,
                onQueryChange = { viewModel.updatePuisiQuery(it) },
                categories = uiState.puisiCategories,
                selectedCategory = uiState.puisiSelectedCategory,
                onSelectCategory = { viewModel.selectPuisiCategory(it) },
                secondaryFilters = listOf("Semua", "PAUD / TK", "SD / TPA Dasar", "TPQ Lanjut"),
                selectedSecondaryFilter = uiState.puisiSelectedJenjang,
                onSelectSecondaryFilter = { viewModel.selectPuisiJenjang(it) },
                favoriteIds = uiState.favoriteIds,
                practicedIds = uiState.practicedIds,
                onOpenKarya = { viewModel.openKaryaDetail(it) },
                onToggleFavorite = { viewModel.toggleFavorite(it) },
                onOpenRandom = { viewModel.openRandomKarya(KaryaJenis.PUISI) },
                selectedKaryaId = selectedKaryaId
            )

            MainTab.PANTUN -> KoleksiScreen(
                jenis = KaryaJenis.PANTUN,
                itemsList = uiState.filteredPantun,
                totalCount = uiState.pantunList.size,
                query = uiState.pantunQuery,
                onQueryChange = { viewModel.updatePantunQuery(it) },
                categories = uiState.pantunCategories,
                selectedCategory = uiState.pantunSelectedCategory,
                onSelectCategory = { viewModel.selectPantunCategory(it) },
                secondaryFilters = listOf(
                    "Semua",
                    "Pembuka Acara",
                    "Penutup Acara",
                    "Apel Pagi TPA",
                    "Hafalan Harian",
                    "Pentas Seni",
                    "Lomba Da'i",
                    "Ramadhan",
                    "Idul Fitri"
                ),
                selectedSecondaryFilter = uiState.pantunSelectedAcara,
                onSelectSecondaryFilter = { viewModel.selectPantunAcara(it) },
                favoriteIds = uiState.favoriteIds,
                practicedIds = uiState.practicedIds,
                onOpenKarya = { viewModel.openKaryaDetail(it) },
                onToggleFavorite = { viewModel.toggleFavorite(it) },
                onOpenRandom = { viewModel.openRandomKarya(KaryaJenis.PANTUN) },
                selectedKaryaId = selectedKaryaId
            )

            MainTab.FAVORIT -> FavoritScreen(
                uiState = uiState,
                onSelectShowPracticedOnly = { viewModel.setFavoritShowPracticedOnly(it) },
                onSelectJenisFilter = { viewModel.selectFavoritJenis(it) },
                onOpenKarya = { viewModel.openKaryaDetail(it) },
                onToggleFavorite = { viewModel.toggleFavorite(it) },
                onBrowsePuisi = { viewModel.selectTab(MainTab.PUISI) },
                selectedKaryaId = selectedKaryaId
            )
        }
    }
}

@Composable
private fun DesktopSidebar(
    uiState: GudangUiState,
    onSelectTab: (MainTab) -> Unit,
    onOpenRandomPentas: () -> Unit,
    onToggleDarkMode: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .width(244.dp)
            .fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.School,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .padding(9.dp)
                            .size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Gudang Puisi",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = LoraFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${uiState.allKarya.size} Karya • Desktop",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 6.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            MainTab.entries.forEach { tab ->
                val selected = uiState.selectedTab == tab
                val badgeCount = when (tab) {
                    MainTab.BERANDA -> null
                    MainTab.PUISI -> uiState.puisiList.size
                    MainTab.PANTUN -> uiState.pantunList.size
                    MainTab.FAVORIT -> uiState.favoriteIds.size
                }
                NavigationDrawerItem(
                    selected = selected,
                    onClick = { onSelectTab(tab) },
                    icon = {
                        Icon(
                            imageVector = tabIcon(tab, selected),
                            contentDescription = tab.label
                        )
                    },
                    label = {
                        Text(
                            text = tab.label,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    badge = badgeCount?.let { count ->
                        {
                            Text(
                                text = count.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.testTag("drawer_${tab.route}")
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            FilledTonalButton(
                onClick = onOpenRandomPentas,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("desktop_stage_mode_btn")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Mode Pentas Acak")
            }

            OutlinedButton(
                onClick = onToggleDarkMode,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("desktop_dark_mode_btn")
            ) {
                Icon(
                    imageVector = if (uiState.isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (uiState.isDarkMode) "Mode Terang" else "Mode Malam")
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Column {
                        Text(
                            text = "Portal Web PC",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "kangbas.my.id",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

private fun tabIcon(tab: MainTab, selected: Boolean): ImageVector {
    return when (tab) {
        MainTab.BERANDA -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
        MainTab.PUISI -> if (selected) Icons.AutoMirrored.Rounded.MenuBook else Icons.AutoMirrored.Outlined.MenuBook
        MainTab.PANTUN -> if (selected) Icons.Rounded.RecordVoiceOver else Icons.Outlined.RecordVoiceOver
        MainTab.FAVORIT -> if (selected) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder
    }
}
