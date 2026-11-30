package com.navaf.tafsir.ui

import android.widget.TextView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.navaf.tafsir.data.Word
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.text.HtmlCompat
import com.navaf.tafsir.audio.HifzPlayer
import com.navaf.tafsir.data.Ayah
import com.navaf.tafsir.data.AudioSource
import com.navaf.tafsir.data.SurahContent
import com.navaf.tafsir.data.SurahIntro
import com.navaf.tafsir.data.TafsirBook

const val BISMILLAH = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahScreen(vm: AppViewModel, number: Int, startTab: Int, onBack: () -> Unit) {
    val prefs = vm.prefs
    @Suppress("UNUSED_VARIABLE") val v = prefs.version
    var tab by rememberSaveable { mutableIntStateOf(startTab) }
    var content by remember { mutableStateOf<SurahContent?>(null) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var reloadKey by remember { mutableIntStateOf(0) }
    var showSettings by remember { mutableStateOf(false) }
    var tafsirAyah by remember { mutableStateOf<Ayah?>(null) }

    LaunchedEffect(number, reloadKey) {
        loadError = null
        try {
            content = vm.content(number)
            prefs.lastSurah = number
        } catch (e: Exception) {
            loadError = "Couldn't load this surah. Please check your internet connection."
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                    },
                    title = {
                        Column {
                            Text("$number. ${vm.surahName(number)}", fontWeight = FontWeight.Bold)
                            content?.info?.let {
                                Text("${it.meaningEnglish} · ${it.ayahCount} ayahs · ${it.revelation}", fontSize = 12.sp)
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = { showSettings = true }) { Icon(Icons.Default.Settings, "Settings") }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Emerald,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White,
                        actionIconContentColor = Color.White,
                    ),
                )
                TabRow(selectedTabIndex = tab, containerColor = Emerald, contentColor = Color.White) {
                    Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Background") })
                    Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Meaning & Tafsir") })
                }
            }
        },
        bottomBar = { AudioBar(vm, number) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {
            if (tab == 0) {
                BackgroundTab(vm, number, content)
            } else {
                val c = content
                when {
                    loadError != null -> Column(
                        Modifier.fillMaxSize().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(loadError!!, color = Muted, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { reloadKey++ }) { Text("Retry") }
                    }
                    c == null -> Loading("Loading meaning and notes…")
                    else -> LazyColumn(Modifier.fillMaxSize()) {
                        if (c.showBismillah) item {
                            Text(
                                BISMILLAH, fontFamily = QuranFont, fontSize = 26.sp, color = Emerald,
                                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(12.dp),
                            )
                        }
                        items(c.ayahs, key = { it.numberInSurah }) { a ->
                            AyahCard(
                                a, prefs.arabicSize, prefs.textSize, prefs.showEnglish, prefs.showNotes,
                                showWbw = prefs.showWordByWord,
                                onTafsir = { tafsirAyah = a },
                                onWord = { url -> vm.player.playWord(url) },
                            )
                        }
                        item { Spacer(Modifier.height(24.dp)) }
                    }
                }
            }
        }
    }

    tafsirAyah?.let { a -> TafsirSheet(vm, a, onDismiss = { tafsirAyah = null }) }
    if (showSettings) SettingsDialog(vm, onDismiss = { showSettings = false })
}

// ---------------------------------------------------------------- Background

@Composable
private fun BackgroundTab(vm: AppViewModel, number: Int, content: SurahContent?) {
    val prefs = vm.prefs
    val lang = prefs.introLanguage
    var intro by remember(number, lang) { mutableStateOf<SurahIntro?>(null) }
    var error by remember(number, lang) { mutableStateOf<String?>(null) }
    var retry by remember { mutableIntStateOf(0) }

    LaunchedEffect(number, lang, retry) {
        error = null
        try {
            intro = vm.repo.intro(number, lang)
        } catch (e: Exception) {
            error = "Couldn't load the background. Check your internet connection."
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp)) {
        // header card
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Emerald).padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            content?.info?.let {
                Text(it.nameArabic, fontFamily = QuranFont, fontSize = 32.sp, color = Color.White)
                Text(
                    "${it.nameEnglish} — ${it.meaningEnglish}",
                    color = Color(0xFFD8E8E0), fontSize = 14.sp, textAlign = TextAlign.Center,
                )
                Text(
                    "${if (it.revelation == "Meccan") "Revealed in Makkah" else "Revealed in Madinah"} · ${it.ayahCount} ayahs",
                    color = Gold, fontSize = 13.sp,
                )
            } ?: Text(vm.surahName(number), color = Color.White, fontSize = 20.sp)
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = lang == "ml", onClick = { prefs.introLanguage = "ml" }, label = { Text("മലയാളം") })
            FilterChip(selected = lang == "en", onClick = { prefs.introLanguage = "en" }, label = { Text("English") })
        }
        Spacer(Modifier.height(8.dp))
        val i = intro
        when {
            error != null -> {
                Text(error!!, color = Muted)
                TextButton(onClick = { retry++ }) { Text("Retry") }
            }
            i == null -> Loading("Loading background…")
            else -> {
                Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    HtmlText(i.html, prefs.textSize, Modifier.padding(14.dp))
                }
                if (i.source.isNotBlank()) {
                    Text("Source: ${i.source}", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

// ---------------------------------------------------------------- Ayah

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AyahCard(
    a: Ayah,
    arabicSize: Int,
    textSize: Int,
    showEnglish: Boolean,
    showNotes: Boolean,
    showWbw: Boolean,
    onTafsir: () -> Unit,
    onWord: (String) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 5.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(32.dp).clip(CircleShape).background(EmeraldLight),
                    contentAlignment = Alignment.Center,
                ) { Text("${a.numberInSurah}", color = Emerald, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                Spacer(Modifier.weight(1f))
                OutlinedButton(onClick = onTafsir) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Tafsir", fontSize = 13.sp)
                }
            }
            Text(
                a.arabic,
                fontFamily = QuranFont,
                fontSize = arabicSize.sp,
                lineHeight = (arabicSize * 1.9).sp,
                color = Ink,
                textAlign = TextAlign.Right,
                style = TextStyle(textDirection = TextDirection.Rtl),
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            )
            if (showWbw && a.words.isNotEmpty()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        a.words.forEach { w -> WordChip(w) { w.audioUrl?.let(onWord) } }
                    }
                }
            }
            if (a.malayalam.isNotBlank()) {
                Text(a.malayalam, fontSize = textSize.sp, lineHeight = (textSize * 1.55).sp, color = Ink)
            }
            if (showNotes && a.malayalamNotes.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFFFF7E0)).padding(10.dp)
                ) {
                    Text("കുറിപ്പ് · Note", color = Gold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(a.malayalamNotes, fontSize = (textSize - 1).sp, lineHeight = (textSize * 1.5).sp, color = Ink)
                }
            }
            if (showEnglish) {
                HorizontalDivider(Modifier.padding(vertical = 8.dp), color = Color(0xFFEDE6D2))
                Text(a.english, fontSize = (textSize - 1).sp, lineHeight = (textSize * 1.45).sp, color = Muted)
            }
        }
    }
}

@Composable
private fun WordChip(w: Word, onClick: () -> Unit) {
    Column(
        Modifier
            .widthIn(min = 56.dp, max = 140.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFFF7F4EC))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(w.arabic, fontFamily = QuranFont, fontSize = 22.sp, color = Emerald, textAlign = TextAlign.Center)
        if (w.transliteration.isNotBlank()) {
            Text(w.transliteration, fontSize = 10.sp, color = Muted, textAlign = TextAlign.Center)
        }
        Text(w.meaning, fontSize = 11.sp, color = Ink, textAlign = TextAlign.Center)
    }
}

// ---------------------------------------------------------------- Tafsir sheet

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TafsirSheet(vm: AppViewModel, a: Ayah, onDismiss: () -> Unit) {
    val prefs = vm.prefs
    val book = prefs.tafsirBook
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var data by remember(a.surah, book) { mutableStateOf<Map<Int, String>?>(null) }
    var error by remember(a.surah, book) { mutableStateOf<String?>(null) }

    LaunchedEffect(a.surah, book) {
        try {
            data = vm.tafsir(a.surah, book)
        } catch (e: Exception) {
            error = "Couldn't load the tafsir. Check your internet connection."
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, containerColor = Cream) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).verticalScroll(rememberScrollState())) {
            Text(
                "Tafsir · ${vm.surahName(a.surah)} ${a.surah}:${a.numberInSurah}",
                fontWeight = FontWeight.Bold, color = Emerald, fontSize = 18.sp,
            )
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TafsirBook.entries.forEach { b ->
                    FilterChip(selected = book == b, onClick = { prefs.tafsirBook = b }, label = { Text(b.title, fontSize = 12.sp) })
                }
            }
            Text(
                a.arabic, fontFamily = QuranFont, fontSize = 24.sp, lineHeight = 44.sp,
                textAlign = TextAlign.Right, style = TextStyle(textDirection = TextDirection.Rtl),
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            )
            val d = data
            when {
                error != null -> Text(error!!, color = Muted)
                d == null -> Loading("Loading ${book.title}…")
                else -> {
                    // Ibn Kathir often explains a group of ayahs in one passage, attached to the first ayah.
                    var from = a.numberInSurah
                    while (from > 1 && d[from].isNullOrBlank()) from--
                    val html = d[from].orEmpty()
                    if (html.isBlank()) {
                        Text("No commentary is available for this ayah in ${book.title}.", color = Muted)
                    } else {
                        if (from != a.numberInSurah) {
                            Text(
                                "This ayah is explained together with ayah $from:",
                                color = Gold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                            )
                        }
                        HtmlText(html, prefs.textSize, Modifier.padding(vertical = 6.dp))
                    }
                    Text(
                        if (book == TafsirBook.MALAYALAM)
                            "മലയാളം: Al-Mukhtasar fi Tafsir al-Quran (Tafsir Center for Quranic Studies), via QUL / Tarteel."
                        else "English commentary from Quran.com.",
                        color = Muted, fontSize = 11.sp, modifier = Modifier.padding(vertical = 8.dp),
                    )
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

// ---------------------------------------------------------------- Audio

@Composable
private fun AudioBar(vm: AppViewModel, surah: Int) {
    val player = vm.player
    val prefs = vm.prefs
    val wantTaha = prefs.audioSource == AudioSource.TAHA_JUNAID
    val (url, isTaha) = vm.audioUrl(surah, wantTaha)
    val active = player.mode == HifzPlayer.Mode.FULL

    Surface(shadowElevation = 10.dp, color = Color.White) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 10.dp, vertical = 6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AudioSource.entries.forEach { s ->
                    FilterChip(
                        selected = prefs.audioSource == s,
                        onClick = { player.stop(); prefs.audioSource = s },
                        label = { Text(s.label, fontSize = 11.sp) },
                    )
                }
            }
            if (wantTaha && !isTaha) {
                Text(
                    "Taha Al Junaid hasn't recorded this surah in the collection — playing Alafasy.",
                    fontSize = 11.sp, color = Muted,
                )
            }
            player.error?.let { Text(it, color = Color(0xFFB3261E), fontSize = 12.sp) }
            if (active && player.durationMs > 0) {
                Slider(
                    value = player.positionMs.toFloat(),
                    onValueChange = { player.seekTo(it.toInt()) },
                    valueRange = 0f..player.durationMs.toFloat(),
                    colors = SliderDefaults.colors(thumbColor = Emerald, activeTrackColor = Emerald),
                    modifier = Modifier.height(28.dp),
                )
                Row {
                    Text(fmt(player.positionMs), fontSize = 11.sp, color = Muted)
                    Spacer(Modifier.weight(1f))
                    Text(fmt(player.durationMs), fontSize = 11.sp, color = Muted)
                }
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { player.skip(-10_000) }, enabled = active) { Icon(Icons.Default.Replay10, "Back 10s") }
                FilledIconButton(
                    onClick = { if (active) player.togglePause() else player.playFull(url) },
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = Emerald),
                ) {
                    if (player.isLoading) CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    else Icon(if (active && player.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, "Play/Pause")
                }
                IconButton(onClick = { player.skip(10_000) }, enabled = active) { Icon(Icons.Default.Forward10, "Forward 10s") }
                IconButton(onClick = { player.stop() }, enabled = active) { Icon(Icons.Default.Stop, "Stop") }
            }
        }
    }
}

// ---------------------------------------------------------------- helpers

@Composable
fun HtmlText(html: String, sizeSp: Int, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = { ctx ->
            TextView(ctx).apply {
                setTextColor(0xFF1E2A26.toInt())
                setLineSpacing(0f, 1.4f)
                setTextIsSelectable(true)
            }
        },
        update = { tv ->
            tv.textSize = sizeSp.toFloat()
            tv.text = HtmlCompat.fromHtml(html, HtmlCompat.FROM_HTML_MODE_COMPACT)
        },
    )
}

@Composable
private fun Loading(label: String) {
    Column(Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        CircularProgressIndicator(color = Emerald)
        Spacer(Modifier.height(8.dp))
        Text(label, color = Muted, fontSize = 13.sp)
    }
}

private fun fmt(ms: Int): String {
    val s = ms / 1000
    return "%d:%02d".format(s / 60, s % 60)
}

@Composable
private fun SettingsDialog(vm: AppViewModel, onDismiss: () -> Unit) {
    val prefs = vm.prefs
    @Suppress("UNUSED_VARIABLE") val v = prefs.version
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } },
        title = { Text("Reading settings") },
        text = {
            Column {
                SettingSwitch("English translation", prefs.showEnglish) { prefs.showEnglish = it }
                SettingSwitch("Word-by-word (English)", prefs.showWordByWord) { prefs.showWordByWord = it }
                SettingSwitch("Malayalam notes (കുറിപ്പ്)", prefs.showNotes) { prefs.showNotes = it }
                Spacer(Modifier.height(8.dp))
                Text("Arabic size: ${prefs.arabicSize}", fontSize = 13.sp)
                Slider(value = prefs.arabicSize.toFloat(), onValueChange = { prefs.arabicSize = it.toInt() }, valueRange = 20f..44f)
                Text("Text size: ${prefs.textSize}", fontSize = 13.sp)
                Slider(value = prefs.textSize.toFloat(), onValueChange = { prefs.textSize = it.toInt() }, valueRange = 13f..24f)
                Text(
                    "Sources: Background — Tafheemul Quran (thafheem.net) via Quran.com; Malayalam — Abdul Hameed & " +
                        "Kunhi Mohammed (QuranEnc); English — Saheeh International; Tafsir — Ibn Kathir (abridged), " +
                        "Ma'arif al-Qur'an (Quran.com); Malayalam tafsir — Al-Mukhtasar (Tafsir Center for Quranic Studies); Audio — Taha Al Junaid (Quran Central), Alafasy.",
                    fontSize = 11.sp, color = Muted,
                )
                TextButton(onClick = { vm.clearCache() }) { Text("Clear downloaded data") }
            }
        },
    )
}

@Composable
private fun SettingSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
