package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.KaryaIslami
import com.example.model.KaryaJenis
import com.example.model.ReaderTextSize
import com.example.model.ScrollSpeed
import com.example.ui.theme.CoralBadge
import com.example.ui.theme.LoraFontFamily
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailBacaScreen(
    karya: KaryaIslami,
    isFavorite: Boolean,
    isPracticed: Boolean,
    readerTextSize: ReaderTextSize,
    isStageMode: Boolean,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onTogglePracticed: () -> Unit,
    onCycleTextSize: () -> Unit,
    onToggleStageMode: () -> Unit,
    onNavigateAdjacent: (Int) -> Unit,
    isSplitPane: Boolean = false
) {
    BackHandler(enabled = !isSplitPane || isStageMode) {
        if (isStageMode) {
            onToggleStageMode()
        } else {
            onBack()
        }
    }

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var isAutoScrolling by remember { mutableStateOf(false) }
    var scrollSpeed by remember { mutableStateOf(ScrollSpeed.SEDANG) }
    var isSpeaking by remember { mutableStateOf(false) }
    var ttsReady by remember { mutableStateOf(false) }

    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val idLocale = Locale("id", "ID")
                val res = engine?.setLanguage(idLocale)
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine?.setLanguage(Locale.getDefault())
                }
                engine?.setSpeechRate(0.92f)
                ttsReady = true
            }
        }
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                isSpeaking = true
            }
            override fun onDone(utteranceId: String?) {
                isSpeaking = false
            }
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                isSpeaking = false
            }
        })
        engine
    }

    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    LaunchedEffect(karya.id) {
        scrollState.scrollTo(0)
        isAutoScrolling = false
        if (isSpeaking) {
            tts.stop()
            isSpeaking = false
        }
    }

    LaunchedEffect(isAutoScrolling, scrollSpeed, isStageMode) {
        if (isStageMode && isAutoScrolling) {
            while (isAutoScrolling && scrollState.value < scrollState.maxValue) {
                delay(scrollSpeed.delayMs)
                scrollState.scrollTo((scrollState.value + 1).coerceAtMost(scrollState.maxValue))
            }
            isAutoScrolling = false
        }
    }

    val jenisLabel = if (karya.jenis == KaryaJenis.PUISI) "Puisi" else "Pantun"
    val nomorStr = karya.nomor.toString().padStart(3, '0')
    val stageBg = Color(0xFF071E17)
    val stagePaperText = Color(0xFFFDF8EB)
    val stageGold = Color(0xFFF7C96B)

    Scaffold(
        contentWindowInsets = if (isSplitPane) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = if (isStageMode) stageBg else MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                windowInsets = if (isSplitPane) WindowInsets(0, 0, 0, 0) else TopAppBarDefaults.windowInsets,
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = if (isStageMode) stageBg else MaterialTheme.colorScheme.surface,
                    titleContentColor = if (isStageMode) stageGold else MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = if (isStageMode) stagePaperText else MaterialTheme.colorScheme.onSurface
                ),
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (isStageMode) onToggleStageMode() else onBack()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("detail_back_button")
                    ) {
                        Icon(
                            imageVector = if (isSplitPane && !isStageMode) Icons.Rounded.Close else Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = if (isSplitPane && !isStageMode) "Tutup panel baca" else stringResource(id = R.string.cd_back)
                        )
                    }
                },
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isStageMode) "MODE PENTAS TPA" else "$jenisLabel #$nomorStr",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = karya.kategori,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isStageMode) stagePaperText.copy(alpha = 0.75f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("detail_fav_button")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = stringResource(id = R.string.cd_favorite),
                            tint = if (isFavorite) CoralBadge else if (isStageMode) stagePaperText else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        onClick = onToggleStageMode,
                        shape = RoundedCornerShape(12.dp),
                        color = if (isStageMode) stageGold else MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("detail_stage_mode_toggle")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = null,
                                tint = if (isStageMode) stageBg else MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isStageMode) "Tutup" else "Pentas",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isStageMode) stageBg else MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 820.dp)
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (isStageMode) {
                    // Stage / Teleprompter Controls
                    Surface(
                        color = Color(0xFF103327),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, stageGold.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { isAutoScrolling = !isAutoScrolling },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = stageGold,
                                        contentColor = stageBg
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("stage_autoscroll_btn")
                                ) {
                                    Icon(
                                        imageVector = if (isAutoScrolling) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isAutoScrolling) "Jeda Gulir" else "Gulir Otomatis",
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ScrollSpeed.entries.forEach { spd ->
                                        val active = scrollSpeed == spd
                                        Surface(
                                            onClick = { scrollSpeed = spd },
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (active) Color(0xFF1F5B46) else Color.Transparent,
                                            border = BorderStroke(
                                                1.dp,
                                                if (active) stageGold else stagePaperText.copy(alpha = 0.25f)
                                            ),
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = spd.label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (active) stageGold else stagePaperText
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Ukuran Teks Panggung: ${readerTextSize.label}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = stagePaperText.copy(alpha = 0.85f)
                                )
                                FilledTonalButton(
                                    onClick = onCycleTextSize,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.FormatSize,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Ubah Ukuran")
                                }
                            }
                        }
                    }

                    // Oversized Podium Text
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Text(
                            text = karya.judul,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = LoraFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = stageGold,
                            textAlign = TextAlign.Center
                        )

                        val effectiveSizeSp = (readerTextSize.fontSizeSp + 4f).sp
                        val effectiveLineSp = (readerTextSize.lineHeightSp + 6f).sp

                        karya.baitList.forEach { bait ->
                            Text(
                                text = bait,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = LoraFontFamily,
                                    fontSize = effectiveSizeSp,
                                    lineHeight = effectiveLineSp
                                ),
                                color = stagePaperText,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Surface(
                            color = Color(0xFF103327),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, stageGold.copy(alpha = 0.3f))
                        ) {
                            Text(
                                text = "Tips Pentas: ${karya.tipsPentas}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = stageGold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                } else {
                    // Normal Editorial Manuscript Reader Mode
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = karya.jenjang,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = karya.acara,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Surface(
                            onClick = onCycleTextSize,
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FormatSize,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = readerTextSize.label,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }

                    // Main Poetry / Pantun Paper Card
                    Card(
                        shape = RoundedCornerShape(26.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.16f),
                                            Color.Transparent,
                                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.14f)
                                        )
                                    )
                                )
                                .padding(horizontal = 22.dp, vertical = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            Text(
                                text = karya.judul,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = LoraFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )

                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                modifier = Modifier.padding(horizontal = 32.dp)
                            )

                            if (karya.jenis == KaryaJenis.PANTUN) {
                                val lines = karya.isi.lines().filter { it.isNotBlank() }
                                val sampiran = lines.take(2).joinToString("\n")
                                val isiPantun = lines.drop(2).joinToString("\n")
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = sampiran,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = LoraFontFamily,
                                            fontSize = readerTextSize.fontSizeSp.sp,
                                            lineHeight = readerTextSize.lineHeightSp.sp,
                                            fontStyle = FontStyle.Italic
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    if (isiPantun.isNotEmpty()) {
                                        Text(
                                            text = isiPantun,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontFamily = LoraFontFamily,
                                                fontSize = readerTextSize.fontSizeSp.sp,
                                                lineHeight = readerTextSize.lineHeightSp.sp,
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            } else {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    karya.baitList.forEach { bait ->
                                        Text(
                                            text = bait,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontFamily = LoraFontFamily,
                                                fontSize = readerTextSize.fontSizeSp.sp,
                                                lineHeight = readerTextSize.lineHeightSp.sp
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Action Buttons: TTS, Mark Practiced, Copy, Share
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (isSpeaking) {
                                    tts.stop()
                                    isSpeaking = false
                                } else if (ttsReady) {
                                    val spokenText = "${karya.judul}. ${karya.isi}"
                                    tts.speak(spokenText, TextToSpeech.QUEUE_FLUSH, null, karya.id)
                                    isSpeaking = true
                                } else {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Suara perangkat sedang disiapkan...")
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("detail_tts_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = stringResource(id = R.string.cd_speak),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isSpeaking) "Hentikan" else "Bacakan")
                        }

                        FilledTonalButton(
                            onClick = onTogglePracticed,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("detail_practiced_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = if (isPracticed) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                }
                            )
                        ) {
                            Icon(
                                imageVector = if (isPracticed) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isPracticed) "Sudah Dilatih" else "Tandai Hafal")
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val textToCopy = "${karya.judul}\n\n${karya.isi}\n\n— Gudang Puisi Islami TPA"
                                clipboard.setPrimaryClip(ClipData.newPlainText(karya.judul, textToCopy))
                                scope.launch {
                                    snackbarHostState.showSnackbar("Teks disalin ke papan klip!")
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("detail_copy_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = stringResource(id = R.string.cd_copy),
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Salin Teks")
                        }

                        OutlinedButton(
                            onClick = {
                                val shareText = "*${karya.judul}*\n(${karya.jenis.label} • ${karya.kategori})\n\n${karya.isi}\n\nHikmah: ${karya.hikmah}\n\n_Dibagikan dari Gudang Puisi Islami TPA_"
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, karya.judul)
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Bagikan Karya TPA"))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("detail_share_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = stringResource(id = R.string.cd_share),
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Bagikan")
                        }
                    }

                    // Hikmah & Tips Pentas Cards
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Pesan Hikmah untuk Santri",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = karya.hikmah,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(22.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Tips Pembacaan & Ekspresi Pentas",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = karya.tipsPentas,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Previous / Next Navigation
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        FilledTonalButton(
                            onClick = { onNavigateAdjacent(-1) },
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sebelumnya")
                        }
                        FilledTonalButton(
                            onClick = { onNavigateAdjacent(1) },
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Berikutnya")
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
