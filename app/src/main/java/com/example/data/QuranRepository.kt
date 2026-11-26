package com.example.data

import android.content.Context
import com.example.model.AyahData
import com.example.model.QuizQuestion
import com.example.model.SurahContent
import com.example.model.SurahMeta
import com.example.model.VerseMistake
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class QuranRepository(
    private val context: Context,
    private val apiService: AlQuranApiService = AlQuranApiService.create()
) {
    private val cacheDir = File(context.applicationContext.filesDir, "quran_cache").apply { mkdirs() }
    private val memoryCache = mutableMapOf<Int, SurahContent>()

    suspend fun loadSurah(surahNumber: Int): Result<SurahContent> = withContext(Dispatchers.IO) {
        val meta = QuranCatalog.findSurah(surahNumber)
            ?: return@withContext Result.failure(IllegalArgumentException("Surah $surahNumber tidak ditemukan di Juz 29-30."))

        memoryCache[surahNumber]?.let { return@withContext Result.success(it) }

        val cacheFile = File(cacheDir, "surah_$surahNumber.json")
        if (cacheFile.exists()) {
            runCatching { readCacheFile(meta, cacheFile) }
                .getOrNull()
                ?.let { cached ->
                    memoryCache[surahNumber] = cached
                    return@withContext Result.success(cached)
                }
        }

        // Fetch live authentic Arabic Uthmani + Indonesian translation from AlQuran.cloud
        val networkResult = runCatching {
            val response = apiService.getSurahWithIndonesian(surahNumber)
            val arabicDto = response.data.getOrNull(0)
            val idDto = response.data.getOrNull(1)
            if (arabicDto == null || arabicDto.ayahs.isEmpty()) {
                error("Respons ayat kosong dari server Al-Qur'an.")
            }
            val translations = idDto?.ayahs?.associateBy { it.numberInSurah } ?: emptyMap()
            val ayahs = arabicDto.ayahs.map { dto ->
                val cleanedArabic = cleanBismillahPrefixIfPresent(surahNumber, dto.numberInSurah, dto.text)
                AyahData(
                    numberInSurah = dto.numberInSurah,
                    textArabic = cleanedArabic,
                    translationId = translations[dto.numberInSurah]?.text ?: ""
                )
            }
            val content = SurahContent(meta = meta, ayahs = ayahs, isFromNetwork = true)
            writeCacheFile(cacheFile, ayahs)
            memoryCache[surahNumber] = content
            content
        }

        if (networkResult.isSuccess) return@withContext networkResult

        // Fallback to built-in authentic seed verses if offline
        val seed = QuranCatalog.offlineSeedAyahs[surahNumber]
        if (seed != null) {
            val fallback = SurahContent(meta = meta, ayahs = seed, isFromNetwork = false)
            memoryCache[surahNumber] = fallback
            return@withContext Result.success(fallback)
        }

        Result.failure(
            networkResult.exceptionOrNull()
                ?: IllegalStateException("Gagal memuat surah. Pastikan koneksi internet aktif.")
        )
    }

    fun generateQuizQuestions(content: SurahContent): List<QuizQuestion> {
        val ayahs = content.ayahs
        if (ayahs.isEmpty()) return emptyList()

        // Pool of extra distractor verses from offline seeds in case a surah has < 4 verses (e.g. Al-Kautsar, Al-Asr)
        val backupPool = QuranCatalog.offlineSeedAyahs.values.flatten()

        return ayahs.mapIndexed { index, targetAyah ->
            val previousAyah = if (index > 0) ayahs[index - 1] else null
            val sameSurahDistractors = ayahs
                .filter { it.numberInSurah != targetAyah.numberInSurah }
                .shuffled()
                .take(3)

            val distractors = if (sameSurahDistractors.size == 3) {
                sameSurahDistractors
            } else {
                val needed = 3 - sameSurahDistractors.size
                val extra = backupPool
                    .filter { candidate ->
                        candidate.textArabic != targetAyah.textArabic &&
                            sameSurahDistractors.none { it.textArabic == candidate.textArabic }
                    }
                    .shuffled()
                    .take(needed)
                sameSurahDistractors + extra
            }

            val options = (listOf(targetAyah) + distractors).shuffled()

            QuizQuestion(
                surahNumber = content.meta.number,
                surahName = content.meta.nameLatin,
                targetAyahNumber = targetAyah.numberInSurah,
                totalAyahs = ayahs.size,
                promptPreviousAyah = previousAyah,
                correctAyah = targetAyah,
                options = options
            )
        }
    }

    suspend fun generateMurojaahQuestion(mistake: VerseMistake): QuizQuestion {
        val surahResult = loadSurah(mistake.surahNumber.toInt())
        val surahContent = surahResult.getOrNull()
        val targetAyah = AyahData(
            numberInSurah = mistake.ayahNumber.toInt(),
            textArabic = mistake.correctAyahArabic,
            translationId = mistake.correctAyahTranslation
        )
        val prevAyah = if (mistake.previousAyahArabic.isNotBlank()) {
            AyahData(
                numberInSurah = (mistake.ayahNumber - 1).coerceAtLeast(1).toInt(),
                textArabic = mistake.previousAyahArabic,
                translationId = ""
            )
        } else null

        val candidatePool = (surahContent?.ayahs ?: emptyList()) +
            QuranCatalog.offlineSeedAyahs.values.flatten()

        val distractors = candidatePool
            .filter { it.textArabic != targetAyah.textArabic && it.textArabic != prevAyah?.textArabic }
            .distinctBy { it.textArabic }
            .shuffled()
            .take(3)

        val options = (listOf(targetAyah) + distractors).shuffled()

        return QuizQuestion(
            surahNumber = mistake.surahNumber.toInt(),
            surahName = mistake.surahName,
            targetAyahNumber = mistake.ayahNumber.toInt(),
            totalAyahs = surahContent?.meta?.totalAyahs ?: QuranCatalog.findSurah(mistake.surahNumber.toInt())?.totalAyahs ?: 10,
            promptPreviousAyah = prevAyah,
            correctAyah = targetAyah,
            options = options
        )
    }

    private fun cleanBismillahPrefixIfPresent(surahNumber: Int, ayahNum: Int, text: String): String {
        if (surahNumber == 1 || surahNumber == 9 || ayahNum != 1) return text.trim()
        val bismillahVariants = listOf(
            "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ ",
            "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ",
            "بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ "
        )
        var result = text.trim()
        for (prefix in bismillahVariants) {
            if (result.startsWith(prefix)) {
                result = result.removePrefix(prefix).trim()
                break
            }
        }
        return result
    }

    private fun readCacheFile(meta: SurahMeta, file: File): SurahContent {
        val arr = JSONArray(file.readText())
        val ayahs = buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                add(
                    AyahData(
                        numberInSurah = obj.getInt("n"),
                        textArabic = obj.getString("ar"),
                        translationId = obj.optString("id", "")
                    )
                )
            }
        }
        return SurahContent(meta = meta, ayahs = ayahs, isFromNetwork = false)
    }

    private fun writeCacheFile(file: File, ayahs: List<AyahData>) {
        val arr = JSONArray()
        ayahs.forEach { ayah ->
            arr.put(
                JSONObject().apply {
                    put("n", ayah.numberInSurah)
                    put("ar", ayah.textArabic)
                    put("id", ayah.translationId)
                }
            )
        }
        file.writeText(arr.toString())
    }
}
