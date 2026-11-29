# Quran Tafsir — meaning, background & explanation (Android)

Native Android app (Kotlin + Jetpack Compose).

## Features

- **All 114 surahs** in Uthmani script, using the bundled Amiri Quran font
- **Background of every surah**, in Malayalam (Tafheemul Quran, thafheem.net) or English: the name, when and why it was revealed, the historical setting and its main themes
- **Malayalam meaning of every ayah** (Cheriyamundam Abdul Hameed & Kunhi Mohammed Parappoor), with the translators' explanatory notes (കുറിപ്പ്)
- **English translation** (Saheeh International), which you can turn off
- **Detailed tafsir for every ayah**: **Tafsir Ibn Kathir** (abridged) and **Ma'arif al-Qur'an** (English)
- **Stories & Events**: the Prophets (Adam, Nuh, Ibrahim, Yusuf, Musa, Sulayman, Yunus, Maryam & Isa…), the People of the Cave, Dhul-Qarnayn, Luqman, Qarun, the Year of the Elephant, plus Badr, Uhud, the Trench, Hudaybiyyah, Tabuk, the Ifk and the Night Journey. Each one links to its surahs.
- **Recitation**: **Muhammad Taha Al Junaid** (64 surahs). Mishary Alafasy plays automatically for surahs Taha didn't record, and you can also choose Alafasy directly.
- Adjustable Arabic and text sizes. Everything you open is saved for offline reading (audio streams).

## Install

Download the latest APK:
`https://github.com/<your-username>/QuranTafsir/releases/latest/download/QuranTafsir.apk`

GitHub Actions builds it automatically on every change (see `.github/workflows/build-apk.yml`).

## Data sources

- Arabic text, surah list, English (Saheeh International): alquran.cloud
- Malayalam translation and notes: QuranEnc.com (`malayalam_kunhi`)
- Surah background: Quran.com chapter info (Malayalam from thafheem.net)
- Tafsir Ibn Kathir (abridged) and Ma'arif al-Qur'an: Quran.com API
- Audio: Quran Central (Taha Al Junaid), cdn.islamic.network (Alafasy)
- Font: Amiri Quran (SIL Open Font License)
