package com.navaf.tafsir.data

data class SurahInfo(
    val number: Int,
    val nameArabic: String,
    val nameEnglish: String,
    val meaningEnglish: String,
    val ayahCount: Int,
    val revelation: String,
)

data class Word(
    val arabic: String,
    val transliteration: String,
    val meaning: String,
    val audioUrl: String?,
)

data class Ayah(
    val surah: Int,
    val numberInSurah: Int,
    val arabic: String,
    val malayalam: String,
    /** Translator's explanatory notes for this ayah (Malayalam), may be empty */
    val malayalamNotes: String,
    val english: String,
    /** Word-by-word (English meaning), from Quran.com */
    val words: List<Word> = emptyList(),
)

data class SurahContent(
    val info: SurahInfo,
    val ayahs: List<Ayah>,
    val showBismillah: Boolean,
)

/** Background / introduction of a surah (HTML) */
data class SurahIntro(val html: String, val source: String)

/** One tafsir passage. Ibn Kathir often explains several ayahs together. */
data class TafsirEntry(val verseKey: String, val html: String)

enum class TafsirBook(val id: Int, val title: String) {
    /** Malayalam "Abridged Explanation of the Quran" (Al-Mukhtasar, Tafsir Center for Quranic Studies) */
    MALAYALAM(256, "മലയാളം തഫ്സീർ"),
    IBN_KATHIR(169, "Ibn Kathir (English)"),
    MAARIF(168, "Ma'arif (English)"),
}

enum class AudioSource(val label: String) {
    TAHA_JUNAID("Muhammad Taha Al Junaid"),
    ALAFASY("Mishary Alafasy"),
}

/** Major stories and events of the Quran, mapped to the surahs that tell them. */
data class Story(val title: String, val subtitle: String, val surahs: List<Int>)

object Stories {
    val PROPHETS = listOf(
        Story("Adam and Iblis", "Creation of Adam, the angels' prostration and Iblis' refusal", listOf(2, 7, 20)),
        Story("Prophet Nuh", "The call to his people, the Ark and the Flood", listOf(71, 11)),
        Story("Hud, Salih and Shu'ayb", "The people of 'Ad, Thamud and Madyan", listOf(11, 7, 26)),
        Story("Prophet Ibrahim", "Breaking the idols, the fire, and the sacrifice", listOf(14, 21, 37)),
        Story("Prophet Yusuf", "\"The best of stories\" — told in full in one surah", listOf(12)),
        Story("Musa and Fir'awn", "Birth, the call at the burning bush, Pharaoh, the Exodus", listOf(20, 28, 26)),
        Story("Musa and Khidr", "The journey of learning and the three strange events", listOf(18)),
        Story("Dawud and Sulayman", "Kingship, the jinn, the ants and the Queen of Sheba", listOf(27, 34, 38)),
        Story("Prophet Yunus", "The man of the whale and his people's repentance", listOf(10, 37)),
        Story("Maryam, Zakariyya, Yahya and Isa", "The family of Imran and the miraculous births", listOf(19, 3)),
        Story("Many prophets together", "Ibrahim, Lut, Nuh, Dawud, Sulayman, Ayyub, Yunus, Zakariyya…", listOf(21)),
    )

    val OTHERS = listOf(
        Story("People of the Cave", "Young believers who slept for centuries", listOf(18)),
        Story("Dhul-Qarnayn", "The just king and the wall against Ya'juj and Ma'juj", listOf(18)),
        Story("Luqman's advice to his son", "Timeless wisdom from a father to his son", listOf(31)),
        Story("Qarun", "The man destroyed by pride in his wealth", listOf(28)),
        Story("People of the Ditch", "Believers persecuted for their faith", listOf(85)),
        Story("Year of the Elephant", "Abraha's army marching on the Ka'bah", listOf(105)),
    )

    val SEERAH = listOf(
        Story("The Night Journey (Isra')", "The Prophet's ﷺ journey to Al-Aqsa", listOf(17)),
        Story("Battle of Badr", "The first great battle of Islam", listOf(8)),
        Story("Battle of Uhud", "Lessons from the setback at Uhud", listOf(3)),
        Story("Battle of the Trench", "The confederates besiege Madinah", listOf(33)),
        Story("Treaty of Hudaybiyyah", "\"A clear victory\"", listOf(48)),
        Story("Expedition of Tabuk", "The hypocrites exposed and the three who stayed behind", listOf(9)),
        Story("The Slander (Ifk)", "Aisha (RA) declared innocent from above the heavens", listOf(24)),
        Story("Abu Lahab", "The Prophet's ﷺ uncle and fierce opponent", listOf(111)),
    )
}
