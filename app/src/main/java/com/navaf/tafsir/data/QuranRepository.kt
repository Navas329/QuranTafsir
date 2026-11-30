package com.navaf.tafsir.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * All data comes from free public sources and is cached on the phone after first use.
 *
 *  - Surah list, Arabic (Uthmani), English (Saheeh International): api.alquran.cloud
 *  - Malayalam meaning + translator's notes (Abdul Hameed & Kunhi Mohammed): quranenc.com
 *  - Surah background / introduction (Malayalam from thafheem.net, English): api.quran.com chapter info
 *  - Detailed tafsir (Ibn Kathir abridged, Ma'arif al-Qur'an): api.quran.com
 *  - Audio: Muhammad Taha Al Junaid (Quran Central), Mishary Alafasy (cdn.islamic.network)
 */
class QuranRepository(context: Context) {

    private val cacheDir = File(context.filesDir, "tafsir_cache_v1").apply { mkdirs() }

    private fun httpGet(url: String): String {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 15_000
        conn.readTimeout = 40_000
        conn.setRequestProperty("User-Agent", "QuranTafsir/1.0 (Android)")
        try {
            val code = conn.responseCode
            if (code !in 200..299) throw RuntimeException("Server returned $code")
            return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun cached(key: String, url: String): String {
        val f = File(cacheDir, "$key.txt")
        if (f.exists() && f.length() > 0) return f.readText(Charsets.UTF_8)
        val body = httpGet(url)
        f.writeText(body, Charsets.UTF_8)
        return body
    }

    // ---------- surah list ----------

    suspend fun surahList(): List<SurahInfo> = withContext(Dispatchers.IO) {
        val arr = JSONObject(cached("surah_list", "https://api.alquran.cloud/v1/surah")).getJSONArray("data")
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            SurahInfo(
                number = o.getInt("number"),
                nameArabic = o.getString("name"),
                nameEnglish = o.getString("englishName"),
                meaningEnglish = o.optString("englishNameTranslation"),
                ayahCount = o.getInt("numberOfAyahs"),
                revelation = o.optString("revelationType"),
            )
        }
    }

    // ---------- ayahs ----------

    suspend fun surah(info: SurahInfo): SurahContent = withContext(Dispatchers.IO) {
        val n = info.number
        val text = JSONObject(
            cached("surah_${n}_text", "https://api.alquran.cloud/v1/surah/$n/editions/quran-uthmani,en.sahih")
        ).getJSONArray("data")
        val arabicArr = text.getJSONObject(0).getJSONArray("ayahs")
        val englishArr = text.getJSONObject(1).getJSONArray("ayahs")

        // Malayalam with footnotes
        val ml = HashMap<Int, Pair<String, String>>()
        try {
            val res = JSONObject(cached("surah_${n}_ml", "https://quranenc.com/api/v1/translation/sura/malayalam_kunhi/$n"))
                .getJSONArray("result")
            for (i in 0 until res.length()) {
                val o = res.getJSONObject(i)
                ml[o.getString("aya").toInt()] = o.optString("translation") to o.optString("footnotes")
            }
        } catch (_: Exception) {
            // fall back to alquran.cloud (same translators, without notes)
            val alt = JSONObject(cached("surah_${n}_ml_alt", "https://api.alquran.cloud/v1/surah/$n/ml.abdulhameed"))
                .getJSONObject("data").getJSONArray("ayahs")
            for (i in 0 until alt.length()) {
                val o = alt.getJSONObject(i)
                ml[o.getInt("numberInSurah")] = o.getString("text") to ""
            }
        }

        // Word by word (English), paged 50 verses at a time. Optional: the surah still opens if this fails.
        val words = HashMap<Int, List<Word>>()
        try {
            var page = 1
            while (page <= 20) {
                val o = JSONObject(
                    cached(
                        "surah_${n}_wbw_p$page",
                        "https://api.quran.com/api/v4/verses/by_chapter/$n?language=en&words=true" +
                            "&word_fields=text_uthmani&per_page=50&page=$page"
                    )
                )
                val verses = o.getJSONArray("verses")
                for (i in 0 until verses.length()) {
                    val v = verses.getJSONObject(i)
                    val arr = v.getJSONArray("words")
                    val list = ArrayList<Word>()
                    for (w in 0 until arr.length()) {
                        val wo = arr.getJSONObject(w)
                        if (wo.optString("char_type_name") != "word") continue
                        val audio = wo.optString("audio_url", "")
                        list.add(
                            Word(
                                arabic = wo.optString("text_uthmani", wo.optString("text")),
                                transliteration = wo.optJSONObject("transliteration")?.optString("text").orEmpty()
                                    .let { if (it == "null") "" else it },
                                meaning = wo.optJSONObject("translation")?.optString("text").orEmpty(),
                                audioUrl = if (audio.isNotBlank() && audio != "null") "https://audio.qurancdn.com/$audio" else null,
                            )
                        )
                    }
                    words[v.getInt("verse_number")] = list
                }
                val next = o.optJSONObject("pagination")?.opt("next_page")
                if (next == null || next == JSONObject.NULL) break
                page++
            }
        } catch (_: Exception) { }

        val showBismillah = n != 1 && n != 9
        val ayahs = (0 until arabicArr.length()).map { i ->
            val a = arabicArr.getJSONObject(i)
            val num = a.getInt("numberInSurah")
            var arabic = a.getString("text")
            if (showBismillah && num == 1) arabic = stripBismillah(arabic)
            val (mlText, mlNotes) = ml[num] ?: ("" to "")
            Ayah(
                surah = n,
                numberInSurah = num,
                arabic = arabic,
                malayalam = mlText,
                malayalamNotes = mlNotes.trim(),
                english = englishArr.getJSONObject(i).getString("text"),
                words = words[num].orEmpty(),
            )
        }
        SurahContent(info, ayahs, showBismillah)
    }

    private fun stripBismillah(text: String): String {
        val parts = text.trim().split(Regex("\\s+"))
        return if (parts.size > 4 && parts[0].startsWith("بِسْمِ")) parts.drop(4).joinToString(" ") else text
    }

    // ---------- background / introduction ----------

    /** language: "ml" (Tafheemul Quran, thafheem.net) or "en" */
    suspend fun intro(surah: Int, language: String): SurahIntro = withContext(Dispatchers.IO) {
        val o = JSONObject(
            cached("intro_${surah}_$language", "https://api.quran.com/api/v4/chapters/$surah/info?language=$language")
        ).getJSONObject("chapter_info")
        SurahIntro(html = o.optString("text"), source = o.optString("source"))
    }

    // ---------- detailed tafsir ----------

    /** Returns verse number -> tafsir HTML for the whole surah. Empty strings mean "explained together with an earlier ayah". */
    suspend fun tafsir(surah: Int, book: TafsirBook): Map<Int, String> = withContext(Dispatchers.IO) {
        if (book == TafsirBook.MALAYALAM) return@withContext malayalamTafsir(surah)
        val result = HashMap<Int, String>()
        var page = 1
        while (page <= 50) {
            val o = JSONObject(
                cached(
                    "tafsir_${book.id}_${surah}_p$page",
                    "https://api.quran.com/api/v4/tafsirs/${book.id}/by_chapter/$surah?per_page=50&page=$page"
                )
            )
            val arr = o.getJSONArray("tafsirs")
            for (i in 0 until arr.length()) {
                val t = arr.getJSONObject(i)
                val verse = t.getString("verse_key").substringAfter(":").toIntOrNull() ?: continue
                result[verse] = t.optString("text")
            }
            val next = o.optJSONObject("pagination")?.opt("next_page")
            if (next == null || next == JSONObject.NULL) break
            page++
        }
        result
    }

    /** Malayalam Al-Mukhtasar tafsir, one plain-text explanation per ayah (converted to simple HTML). */
    private fun malayalamTafsir(surah: Int): Map<Int, String> {
        val arr = org.json.JSONArray(
            cached(
                "tafsir_ml_mukhtasar_$surah",
                "https://cdn.jsdelivr.net/gh/spa5k/tafsir_api@main/tafsir/malayalam-mokhtasar/$surah.json"
            )
        )
        val result = HashMap<Int, String>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val text = o.optString("text")
                .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\n", "<br>")
            result[o.getInt("ayah")] = text
        }
        return result
    }

    // ---------- audio ----------

    suspend fun tahaJunaidUrls(): Map<Int, String> = withContext(Dispatchers.IO) {
        val result = HashMap<Int, String>()
        try {
            val rss = cached("taha_junaid_rss", "https://rss.qurancentral.com/muhammad-taha-al-junaid.rss")
            val itemRegex = Regex("<item>(.*?)</item>", RegexOption.DOT_MATCHES_ALL)
            val titleRegex = Regex("<title>(?:<!\\[CDATA\\[)?\\s*(\\d{3})")
            val encRegex = Regex("<enclosure[^>]*url=\"([^\"]+)\"")
            for (m in itemRegex.findAll(rss)) {
                val block = m.groupValues[1]
                val num = titleRegex.find(block)?.groupValues?.get(1)?.toIntOrNull() ?: continue
                val url = encRegex.find(block)?.groupValues?.get(1) ?: continue
                result[num] = url.replace("&amp;", "&")
            }
        } catch (_: Exception) { }
        if (result.isEmpty()) {
            for (num in TAHA_KNOWN_SURAHS) {
                val s = num.toString().padStart(3, '0')
                result[num] = "https://podcasts.qurancentral.com/muhammad-taha-al-junaid/muhammad-taha-al-junaid-$s-muslimcentral.com.mp3"
            }
        }
        result
    }

    fun alafasyUrl(surah: Int) = "https://cdn.islamic.network/quran/audio-surah/128/ar.alafasy/$surah.mp3"

    fun clearCache() {
        cacheDir.listFiles()?.forEach { it.delete() }
    }

    companion object {
        val TAHA_KNOWN_SURAHS: List<Int> =
            listOf(1, 2, 18, 39, 40) + (46..57).toList() + (67..69).toList() + (71..114).toList()
    }
}
