package com.navaf.tafsir.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.navaf.tafsir.audio.HifzPlayer
import com.navaf.tafsir.data.Prefs
import com.navaf.tafsir.data.QuranRepository
import com.navaf.tafsir.data.SurahContent
import com.navaf.tafsir.data.SurahInfo
import com.navaf.tafsir.data.TafsirBook
import kotlinx.coroutines.launch

class AppViewModel(app: Application) : AndroidViewModel(app) {

    val repo = QuranRepository(app)
    val prefs = Prefs(app)
    val player = HifzPlayer()

    var surahs by mutableStateOf<List<SurahInfo>>(emptyList())
        private set
    var surahsError by mutableStateOf<String?>(null)
        private set
    var tahaUrls by mutableStateOf<Map<Int, String>>(emptyMap())
        private set

    private val contentCache = HashMap<Int, SurahContent>()
    private val tafsirCache = HashMap<String, Map<Int, String>>()

    init {
        loadSurahList()
        viewModelScope.launch { tahaUrls = repo.tahaJunaidUrls() }
    }

    fun loadSurahList() {
        surahsError = null
        viewModelScope.launch {
            try {
                surahs = repo.surahList()
            } catch (e: Exception) {
                surahsError = "Couldn't load the surah list. Connect to the internet and tap Retry."
            }
        }
    }

    fun surahName(n: Int): String = surahs.firstOrNull { it.number == n }?.nameEnglish ?: "Surah $n"

    suspend fun content(number: Int): SurahContent {
        contentCache[number]?.let { return it }
        val info = surahs.firstOrNull { it.number == number } ?: repo.surahList().first { it.number == number }
        return repo.surah(info).also { contentCache[number] = it }
    }

    suspend fun tafsir(surah: Int, book: TafsirBook): Map<Int, String> {
        val key = "${book.id}:$surah"
        tafsirCache[key]?.let { return it }
        return repo.tafsir(surah, book).also { tafsirCache[key] = it }
    }

    /** Audio URL for the chosen reciter; Taha Al Junaid falls back to Alafasy when a surah isn't recorded. */
    fun audioUrl(surah: Int, wantTaha: Boolean): Pair<String, Boolean> {
        val taha = tahaUrls[surah]
        return if (wantTaha && taha != null) taha to true else repo.alafasyUrl(surah) to false
    }

    fun clearCache() {
        contentCache.clear()
        tafsirCache.clear()
        repo.clearCache()
        loadSurahList()
    }

    override fun onCleared() {
        player.release()
        super.onCleared()
    }
}
