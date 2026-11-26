package com.example.model

import com.squareup.moshi.JsonClass

data class SurahMeta(
    val number: Int,
    val nameArabic: String,
    val nameLatin: String,
    val meaningId: String,
    val totalAyahs: Int,
    val juz: Int
)

data class AyahData(
    val numberInSurah: Int,
    val textArabic: String,
    val translationId: String
)

data class SurahContent(
    val meta: SurahMeta,
    val ayahs: List<AyahData>,
    val isFromNetwork: Boolean = false
)

data class QuizQuestion(
    val surahNumber: Int,
    val surahName: String,
    val targetAyahNumber: Int,
    val totalAyahs: Int,
    val promptPreviousAyah: AyahData?,
    val correctAyah: AyahData,
    val options: List<AyahData>
)

data class HijaiyahLetter(
    val id: String,
    val arabic: String,
    val name: String,
    val phonetic: String,
    val speakTextAr: String,
    val makhrajGroup: String,
    val articulationPoint: String,
    val sifatHuruf: String,
    val aimanSuwaidTip: String
)

// Retrofit / Moshi DTOs for https://api.alquran.cloud/v1/surah/{n}/editions/quran-uthmani,id.indonesian
@JsonClass(generateAdapter = true)
data class AlQuranMultiEditionResponse(
    val code: Int = 0,
    val status: String = "",
    val data: List<AlQuranSurahEditionDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AlQuranSurahEditionDto(
    val number: Int = 0,
    val name: String = "",
    val englishName: String = "",
    val numberOfAyahs: Int = 0,
    val ayahs: List<AlQuranAyahDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AlQuranAyahDto(
    val number: Int = 0,
    val text: String = "",
    val numberInSurah: Int = 0
)
