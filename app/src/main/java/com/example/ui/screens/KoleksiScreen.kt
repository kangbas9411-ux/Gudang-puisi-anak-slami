package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.KaryaIslami
import com.example.model.KaryaJenis
import com.example.ui.components.KaryaCard
import com.example.ui.components.TpaSearchBar
import com.example.ui.theme.LoraFontFamily
import kotlinx.coroutines.launch

@Composable
fun KoleksiScreen(
    jenis: KaryaJenis,
    itemsList: List<KaryaIslami>,
    totalCount: Int,
    query: String,
    onQueryChange: (String) -> Unit,
    categories: List<String>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    secondaryFilters: List<String>,
    selectedSecondaryFilter: String,
    onSelectSecondaryFilter: (String) -> Unit,
    favoriteIds: Set<String>,
    practicedIds: Set<String>,
    onOpenKarya: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenRandom: () -> Unit,
    modifier: Modifier = Modifier,
    selectedKaryaId: String? = null
) {
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    val showScrollTop by remember {
        derivedStateOf { gridState.firstVisibleItemIndex > 4 }
    }

    val bannerRes = if (jenis == KaryaJenis.PUISI) R.drawable.img_puisi_banner else R.drawable.img_pantun_banner
    val bannerCd = if (jenis == KaryaJenis.PUISI) {
        stringResource(id = R.string.cd_puisi_banner)
    } else {
        stringResource(id = R.string.cd_pantun_banner)
    }
    val headline = if (jenis == KaryaJenis.PUISI) "$totalCount Puisi Islami" else "$totalCount Pantun Islami"
    val subheadline = if (jenis == KaryaJenis.PUISI) {
        "Syair indah untuk lomba, hafalan, & perenungan santri"
    } else {
        "Pantun berima a-b-a-b untuk MC, salam, & nasihat TPA"
    }

    val jumpTargets = remember(itemsList) {
        if (itemsList.size <= 40) {
            emptyList()
        } else {
            val step = (itemsList.size / 4).coerceAtLeast(1)
            listOf(0, step, step * 2, step * 3).distinct().map { idx ->
                val nomor = itemsList[idx].nomor
                "#$nomor" to (idx + 4) // +4 header items above cards
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 300.dp),
            state = gridState,
            modifier = Modifier
                .widthIn(max = 1120.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(134.dp)
                    ) {
                        Image(
                            painter = painterResource(id = bannerRes),
                            contentDescription = bannerCd,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xDE072A1F),
                                            Color(0x99072A1F),
                                            Color(0x44072A1F)
                                        )
                                    )
                                )
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    color = Color(0x40FFFFFF),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "Menampilkan ${itemsList.size} dari $totalCount",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFFFE5A3),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = headline,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = LoraFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Color.White
                                )
                                Text(
                                    text = subheadline,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE7F2ED)
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            FilledTonalButton(
                                onClick = onOpenRandom,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("btn_random_${jenis.name.lowercase()}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Casino,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Acak", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                TpaSearchBar(
                    query = query,
                    onQueryChange = onQueryChange,
                    placeholder = if (jenis == KaryaJenis.PUISI) {
                        "Cari judul, nomor (#750), bait puisi, atau hikmah..."
                    } else {
                        "Cari judul, nomor (#750), sampiran, atau isi pantun..."
                    },
                    testTag = "search_${jenis.name.lowercase()}"
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(categories) { category ->
                            val selected = category == selectedCategory
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectCategory(category) },
                                label = {
                                    Text(
                                        text = category,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                )
                            )
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(secondaryFilters) { filter ->
                            val selected = filter == selectedSecondaryFilter
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectSecondaryFilter(filter) },
                                label = {
                                    Text(
                                        text = if (filter == "Semua") {
                                            if (jenis == KaryaJenis.PUISI) "Semua Jenjang" else "Semua Acara"
                                        } else filter,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            )
                        }
                    }
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                if (jumpTargets.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item {
                            Text(
                                text = "Lompat cepat:",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        items(jumpTargets) { (label, gridIndex) ->
                            AssistChip(
                                onClick = { scope.launch { gridState.animateScrollToItem(gridIndex) } },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }

            if (itemsList.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SearchOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "Karya tidak ditemukan",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Coba ubah kata kunci pencarian atau pilih kategori 'Semua'.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        FilledTonalButton(
                            onClick = {
                                onQueryChange("")
                                onSelectCategory("Semua")
                                onSelectSecondaryFilter("Semua")
                            }
                        ) {
                            Text("Reset Filter")
                        }
                    }
                }
            } else {
                items(itemsList, key = { it.id }) { item ->
                    KaryaCard(
                        karya = item,
                        isFavorite = item.id in favoriteIds,
                        isPracticed = item.id in practicedIds,
                        isSelected = item.id == selectedKaryaId,
                        onClick = { onOpenKarya(item.id) },
                        onToggleFavorite = { onToggleFavorite(item.id) }
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = showScrollTop,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            SmallFloatingActionButton(
                onClick = { scope.launch { gridState.animateScrollToItem(0) } },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Icon(
                    imageVector = Icons.Rounded.ArrowUpward,
                    contentDescription = "Kembali ke atas"
                )
            }
        }
    }
}
