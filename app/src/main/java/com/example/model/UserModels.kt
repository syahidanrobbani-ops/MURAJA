package com.example.model

import androidx.compose.ui.graphics.Color

enum class Gender(val labelId: String) {
    MALE("Laki-laki"),
    FEMALE("Perempuan");

    companion object {
        fun fromRaw(raw: String?): Gender =
            entries.firstOrNull { it.name == raw } ?: MALE
    }
}

data class UserProfile(
    val userId: String = "",
    val displayName: String = "",
    val gender: String = Gender.MALE.name,
    val passwordHash: String = "",
    val xp: Long = 0L,
    val level: Long = 1L,
    val coins: Long = 0L,
    val currentStreak: Long = 0L,
    val bestStreak: Long = 0L,
    val dailyStreak: Long = 0L,
    val bestDailyStreak: Long = 0L,
    val lastPracticeDate: String = "",
    val totalAyatMemorized: Long = 0L,
    val totalSurahCompleted: Long = 0L,
    val skinToneId: String = "tone_3",
    val equippedOutfitId: String = "koko_putih",
    val equippedHeadwearId: String = "peci_hitam",
    val equippedAccessoryId: String = "none",
    val ownedItemIds: List<String> = listOf("koko_putih", "peci_hitam"),
    val completedSurahIds: List<String> = emptyList(),
    val unlockedAchievementIds: List<String> = emptyList()
) {
    val genderEnum: Gender get() = Gender.fromRaw(gender)
}

data class VerseMistake(
    val id: String = "",
    val surahNumber: Long = 78L,
    val surahName: String = "",
    val ayahNumber: Long = 1L,
    val previousAyahArabic: String = "",
    val correctAyahArabic: String = "",
    val correctAyahTranslation: String = "",
    val wrongCount: Long = 1L,
    val resolved: Boolean = false
)

data class SurahProgress(
    val id: String = "",
    val surahNumber: Long = 78L,
    val juzNumber: Long = 30L,
    val highestAyahPassed: Long = 0L,
    val totalAyahs: Long = 40L,
    val flawlessCompleted: Boolean = false,
    val bestCombo: Long = 0L
)

data class LeaderboardEntry(
    val userId: String = "",
    val displayName: String = "",
    val gender: String = Gender.MALE.name,
    val level: Long = 1L,
    val xp: Long = 0L,
    val totalAyatMemorized: Long = 0L,
    val totalSurahCompleted: Long = 0L,
    val skinToneId: String = "tone_3",
    val equippedOutfitId: String = "koko_putih",
    val equippedHeadwearId: String = "peci_hitam",
    val equippedAccessoryId: String = "none"
)

enum class ShopCategory(val titleId: String) {
    SKIN_TONE("Warna Kulit (Gratis)"),
    OUTFIT("Baju Islami"),
    HEADWEAR("Peci, Kufi & Hijab"),
    ACCESSORY("Aksesoris")
}

data class SkinToneOption(
    val id: String,
    val name: String,
    val color: Color,
    val shadowColor: Color
)

data class ShopItem(
    val id: String,
    val name: String,
    val description: String,
    val category: ShopCategory,
    val priceCoins: Int,
    val primaryColor: Color,
    val accentColor: Color,
    val recommendedGender: Gender? = null
)

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val rewardXp: Long,
    val rewardCoins: Long,
    val iconKey: String
)

data class RankRewardDef(
    val rank: Int,
    val title: String,
    val rewardXp: Long,
    val rewardCoins: Long
)
