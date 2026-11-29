package com.navaf.tafsir.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.navaf.tafsir.data.Stories
import com.navaf.tafsir.data.Story

/** openSurah(surahNumber, tab) — tab 0 = Background, 1 = Read & Tafsir */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(vm: AppViewModel, openSurah: (Int, Int) -> Unit) {
    @Suppress("UNUSED_VARIABLE") val v = vm.prefs.version
    var tab by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text("Quran Tafsir", fontWeight = FontWeight.Bold)
                            Text("Meaning · Background · Explanation", fontSize = 12.sp)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Emerald, titleContentColor = Color.White),
                )
                TabRow(selectedTabIndex = tab, containerColor = Emerald, contentColor = Color.White) {
                    Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Surahs") })
                    Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Stories & Events") })
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {
            if (tab == 0) SurahList(vm, openSurah) else StoriesList(vm, openSurah)
        }
    }
}

@Composable
private fun SurahList(vm: AppViewModel, openSurah: (Int, Int) -> Unit) {
    var query by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize()) {
        val last = vm.prefs.lastSurah
        if (last > 0 && vm.surahs.isNotEmpty()) {
            Text(
                "▶ Continue: $last. ${vm.surahName(last)}",
                color = Emerald, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).clickable { openSurah(last, 1) },
            )
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            placeholder = { Text("Search surah name or number") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
        )
        when {
            vm.surahsError != null -> Column(
                Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(vm.surahsError!!, color = Muted)
                Spacer(Modifier.height(12.dp))
                Button(onClick = { vm.loadSurahList() }) { Text("Retry") }
            }
            vm.surahs.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Emerald)
            }
            else -> {
                val q = query.trim().lowercase()
                val list = vm.surahs.filter {
                    q.isEmpty() || it.number.toString() == q || it.nameEnglish.lowercase().contains(q) ||
                        it.meaningEnglish.lowercase().contains(q) || it.nameArabic.contains(q)
                }
                LazyColumn(Modifier.fillMaxSize()) {
                    items(list, key = { it.number }) { s ->
                        Row(
                            Modifier.fillMaxWidth().clickable { openSurah(s.number, 0) }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier.size(40.dp).clip(CircleShape).background(EmeraldLight),
                                contentAlignment = Alignment.Center,
                            ) { Text("${s.number}", color = Emerald, fontWeight = FontWeight.Bold) }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(s.nameEnglish, fontWeight = FontWeight.SemiBold)
                                    if (vm.tahaUrls.containsKey(s.number)) {
                                        Spacer(Modifier.width(6.dp))
                                        Icon(Icons.Default.Headphones, "Taha Al Junaid", tint = Gold, modifier = Modifier.size(14.dp))
                                    }
                                }
                                Text(
                                    "${s.meaningEnglish} · ${s.ayahCount} ayahs · ${s.revelation}",
                                    color = Muted, fontSize = 12.sp,
                                )
                            }
                            Text(s.nameArabic, fontFamily = QuranFont, fontSize = 20.sp, color = Emerald)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StoriesList(vm: AppViewModel, openSurah: (Int, Int) -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 12.dp)) {
        item { SectionTitle("Stories of the Prophets") }
        items(Stories.PROPHETS) { StoryCard(it, vm, openSurah) }
        item { SectionTitle("Other stories in the Quran") }
        items(Stories.OTHERS) { StoryCard(it, vm, openSurah) }
        item { SectionTitle("Events in the life of the Prophet ﷺ") }
        items(Stories.SEERAH) { StoryCard(it, vm, openSurah) }
        item {
            Text(
                "Tap a surah to read its background (why and when it was revealed) and the full explanation.",
                color = Muted, fontSize = 12.sp, modifier = Modifier.padding(vertical = 16.dp),
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text, color = Emerald, fontWeight = FontWeight.Bold, fontSize = 17.sp,
        modifier = Modifier.padding(top = 16.dp, bottom = 6.dp),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StoryCard(story: Story, vm: AppViewModel, openSurah: (Int, Int) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(story.title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Text(story.subtitle, color = Muted, fontSize = 13.sp)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                story.surahs.forEach { n ->
                    AssistChip(
                        onClick = { openSurah(n, 0) },
                        label = { Text("$n. ${vm.surahName(n)}", fontSize = 12.sp) },
                    )
                }
            }
        }
    }
}
