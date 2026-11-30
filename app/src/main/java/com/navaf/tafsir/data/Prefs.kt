package com.navaf.tafsir.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

class Prefs(context: Context) {
    private val p = context.getSharedPreferences("tafsir_prefs", Context.MODE_PRIVATE)

    /** Bumped on every change so Compose screens refresh. */
    var version by mutableIntStateOf(0)
        private set

    var showEnglish: Boolean
        get() = p.getBoolean("en", true)
        set(v) { p.edit().putBoolean("en", v).apply(); version++ }

    var showWordByWord: Boolean
        get() = p.getBoolean("wbw", true)
        set(v) { p.edit().putBoolean("wbw", v).apply(); version++ }

    var showNotes: Boolean
        get() = p.getBoolean("notes", true)
        set(v) { p.edit().putBoolean("notes", v).apply(); version++ }

    var arabicSize: Int
        get() = p.getInt("arabicSize", 28)
        set(v) { p.edit().putInt("arabicSize", v).apply(); version++ }

    var textSize: Int
        get() = p.getInt("textSize", 16)
        set(v) { p.edit().putInt("textSize", v).apply(); version++ }

    /** "ml" or "en" for surah background */
    var introLanguage: String
        get() = p.getString("introLang", "ml")!!
        set(v) { p.edit().putString("introLang", v).apply(); version++ }

    var tafsirBook: TafsirBook
        get() = TafsirBook.entries.firstOrNull { it.name == p.getString("book2", null) } ?: TafsirBook.MALAYALAM
        set(v) { p.edit().putString("book2", v.name).apply(); version++ }

    var audioSource: AudioSource
        get() = AudioSource.entries.firstOrNull { it.name == p.getString("audio", null) } ?: AudioSource.TAHA_JUNAID
        set(v) { p.edit().putString("audio", v.name).apply(); version++ }

    var lastSurah: Int
        get() = p.getInt("lastSurah", 0)
        set(v) { p.edit().putInt("lastSurah", v).apply(); version++ }
}
