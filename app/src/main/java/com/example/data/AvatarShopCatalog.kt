package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.model.AchievementDef
import com.example.model.Gender
import com.example.model.RankRewardDef
import com.example.model.ShopCategory
import com.example.model.ShopItem
import com.example.model.SkinToneOption
import com.example.model.UserProfile
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

object AvatarShopCatalog {
    val skinTones = listOf(
        SkinToneOption("tone_1", "Putih Cerah", Color(0xFFFDE2C8), Color(0xFFE7C2A0)),
        SkinToneOption("tone_2", "Kuning Langsat", Color(0xFFF4CEAA), Color(0xFFD9AE84)),
        SkinToneOption("tone_3", "Sawo Matang", Color(0xFFD9A679), Color(0xFFBA8456)),
        SkinToneOption("tone_4", "Cokelat Hangat", Color(0xFFB57C50), Color(0xFF935F38)),
        SkinToneOption("tone_5", "Cokelat Tua", Color(0xFF8C5835), Color(0xFF6B3E21)),
        SkinToneOption("tone_6", "Gelap Eksotis", Color(0xFF623B24), Color(0xFF472716))
    )

    val shopItems = listOf(
        // Baju Islami (Koko, Gamis, Abaya)
        ShopItem(
            id = "koko_putih",
            name = "Baju Koko Putih",
            description = "Koko katun bersih klasik untuk sholat & mengaji.",
            category = ShopCategory.OUTFIT,
            priceCoins = 0,
            primaryColor = Color(0xFFF7F5EE),
            accentColor = Color(0xFFD4A843),
            recommendedGender = Gender.MALE
        ),
        ShopItem(
            id = "koko_emerald",
            name = "Baju Koko Zamrud",
            description = "Baju koko elegan bernuansa hijau masjid.",
            category = ShopCategory.OUTFIT,
            priceCoins = 15,
            primaryColor = Color(0xFF145C47),
            accentColor = Color(0xFFD4A843),
            recommendedGender = Gender.MALE
        ),
        ShopItem(
            id = "koko_navy",
            name = "Baju Koko Kurta Navy",
            description = "Kurta koko modern berkerah shanghai biru tua.",
            category = ShopCategory.OUTFIT,
            priceCoins = 20,
            primaryColor = Color(0xFF1D3557),
            accentColor = Color(0xFF9EC5E6),
            recommendedGender = Gender.MALE
        ),
        ShopItem(
            id = "gamis_putih",
            name = "Baju Gamis Sunnah",
            description = "Gamis panjang putih bersih bergaya jubah haramain.",
            category = ShopCategory.OUTFIT,
            priceCoins = 20,
            primaryColor = Color(0xFFFAF8F2),
            accentColor = Color(0xFF1F6E58),
            recommendedGender = Gender.MALE
        ),
        ShopItem(
            id = "gamis_sage",
            name = "Baju Gamis Sage",
            description = "Gamis adem warna hijau sage dengan lis bordir.",
            category = ShopCategory.OUTFIT,
            priceCoins = 25,
            primaryColor = Color(0xFF4F7968),
            accentColor = Color(0xFFE7D39B),
            recommendedGender = Gender.MALE
        ),
        ShopItem(
            id = "gamis_maroon",
            name = "Baju Gamis Marun Emas",
            description = "Gamis eksklusif dengan aksen keemasan di kerah.",
            category = ShopCategory.OUTFIT,
            priceCoins = 30,
            primaryColor = Color(0xFF6B242B),
            accentColor = Color(0xFFD4A843),
            recommendedGender = Gender.MALE
        ),
        ShopItem(
            id = "abaya_hitam",
            name = "Baju Abaya Klasik",
            description = "Abaya syar'i hitam anggun dan nyaman.",
            category = ShopCategory.OUTFIT,
            priceCoins = 0,
            primaryColor = Color(0xFF22252A),
            accentColor = Color(0xFFD4A843),
            recommendedGender = Gender.FEMALE
        ),
        ShopItem(
            id = "abaya_emerald",
            name = "Baju Abaya Zamrud",
            description = "Abaya hijau zamrud dengan detail manset emas.",
            category = ShopCategory.OUTFIT,
            priceCoins = 20,
            primaryColor = Color(0xFF124D3C),
            accentColor = Color(0xFFE6C875),
            recommendedGender = Gender.FEMALE
        ),
        ShopItem(
            id = "abaya_olive",
            name = "Baju Abaya Zaitun",
            description = "Abaya lembut warna zaitun dengan potongan syar'i.",
            category = ShopCategory.OUTFIT,
            priceCoins = 25,
            primaryColor = Color(0xFF5D6B4A),
            accentColor = Color(0xFFF3ECE0),
            recommendedGender = Gender.FEMALE
        ),
        ShopItem(
            id = "abaya_royal_gold",
            name = "Baju Abaya Kiswah",
            description = "Abaya hitam elegan berhiaskan sulam benang emas.",
            category = ShopCategory.OUTFIT,
            priceCoins = 40,
            primaryColor = Color(0xFF191C20),
            accentColor = Color(0xFFF0C75E),
            recommendedGender = Gender.FEMALE
        ),

        // Headwear: Peci, Kufi/Kofia, Taqiyah, Keffiyeh & Berbagai Gaya Kerudung/Hijab
        ShopItem(
            id = "peci_hitam",
            name = "Peci Beludru Hitam",
            description = "Peci khas masjid yang rapi dan berwibawa.",
            category = ShopCategory.HEADWEAR,
            priceCoins = 0,
            primaryColor = Color(0xFF1D1E22),
            accentColor = Color(0xFFD4A843),
            recommendedGender = Gender.MALE
        ),
        ShopItem(
            id = "kufi_emas",
            name = "Kofia / Kufi Rajut",
            description = "Topi kufi rajut tradisional bermotif geometris.",
            category = ShopCategory.HEADWEAR,
            priceCoins = 15,
            primaryColor = Color(0xFF2E5C4D),
            accentColor = Color(0xFFE6C875),
            recommendedGender = Gender.MALE
        ),
        ShopItem(
            id = "taqiyah_putih",
            name = "Taqiyah Putih",
            description = "Kopiah taqiyah putih bersih khas penuntut ilmu.",
            category = ShopCategory.HEADWEAR,
            priceCoins = 15,
            primaryColor = Color(0xFFFBF9F3),
            accentColor = Color(0xFF9CB4A8),
            recommendedGender = Gender.MALE
        ),
        ShopItem(
            id = "keffiyeh_merah",
            name = "Keffiyeh Merah-Putih",
            description = "Sorban keffiyeh bermotif klasik dengan igal hitam.",
            category = ShopCategory.HEADWEAR,
            priceCoins = 30,
            primaryColor = Color(0xFFFAF6EE),
            accentColor = Color(0xFFB33939),
            recommendedGender = Gender.MALE
        ),
        ShopItem(
            id = "keffiyeh_hitam",
            name = "Keffiyeh Hitam-Putih",
            description = "Sorban keffiyeh ikonik dengan ikat kepala igal.",
            category = ShopCategory.HEADWEAR,
            priceCoins = 30,
            primaryColor = Color(0xFFF8F6F0),
            accentColor = Color(0xFF24282E),
            recommendedGender = Gender.MALE
        ),
        ShopItem(
            id = "hijab_syari_emerald",
            name = "Hijab Syar'i Zamrud",
            description = "Kerudung syar'i panjang menutup dada dengan rapi.",
            category = ShopCategory.HEADWEAR,
            priceCoins = 0,
            primaryColor = Color(0xFF155A46),
            accentColor = Color(0xFFD4A843),
            recommendedGender = Gender.FEMALE
        ),
        ShopItem(
            id = "pashmina_sage",
            name = "Hijab Pashmina Sage",
            description = "Gaya pashmina lilit lembut bernuansa sage.",
            category = ShopCategory.HEADWEAR,
            priceCoins = 15,
            primaryColor = Color(0xFF6B8F7E),
            accentColor = Color(0xFFF3ECE0),
            recommendedGender = Gender.FEMALE
        ),
        ShopItem(
            id = "khimar_navy",
            name = "Khimar Instan Navy",
            description = "Khimar syar'i berpet tegak warna biru dongker.",
            category = ShopCategory.HEADWEAR,
            priceCoins = 20,
            primaryColor = Color(0xFF1E324D),
            accentColor = Color(0xFFD4A843),
            recommendedGender = Gender.FEMALE
        ),
        ShopItem(
            id = "bergo_cream",
            name = "Bergo Harian Krem",
            description = "Kerudung bergo praktis warna krem hangat.",
            category = ShopCategory.HEADWEAR,
            priceCoins = 15,
            primaryColor = Color(0xFFEBDCCB),
            accentColor = Color(0xFF9C7214),
            recommendedGender = Gender.FEMALE
        ),
        ShopItem(
            id = "hijab_gold_silk",
            name = "Hijab Sutra Keemasan",
            description = "Kerudung silk berkilau lembut dengan pinggiran emas.",
            category = ShopCategory.HEADWEAR,
            priceCoins = 35,
            primaryColor = Color(0xFFCFA54B),
            accentColor = Color(0xFFFFF3D1),
            recommendedGender = Gender.FEMALE
        ),

        // Accessories
        ShopItem(
            id = "none",
            name = "Tanpa Aksesoris",
            description = "Tampilan polos dan bersih.",
            category = ShopCategory.ACCESSORY,
            priceCoins = 0,
            primaryColor = Color(0xFFCFD8D3),
            accentColor = Color(0xFF7B8C84)
        ),
        ShopItem(
            id = "tasbih_kayu",
            name = "Tasbih Kayu Kokka",
            description = "Kalung tasbih kayu alami untuk menemani dzikir.",
            category = ShopCategory.ACCESSORY,
            priceCoins = 10,
            primaryColor = Color(0xFF7D4E2D),
            accentColor = Color(0xFFD4A843)
        ),
        ShopItem(
            id = "siwak",
            name = "Kayu Siwak Sunnah",
            description = "Siwak di saku baju sebagai penghidup sunnah.",
            category = ShopCategory.ACCESSORY,
            priceCoins = 10,
            primaryColor = Color(0xFFD2B48C),
            accentColor = Color(0xFF8C6239)
        ),
        ShopItem(
            id = "kacamata_bulat",
            name = "Kacamata Cendekia",
            description = "Kacamata frame emas tipis khas penghafal tekun.",
            category = ShopCategory.ACCESSORY,
            priceCoins = 20,
            primaryColor = Color(0xFFD4A843),
            accentColor = Color(0xFF2B3A34)
        ),
        ShopItem(
            id = "pin_bulan_bintang",
            name = "Pin Bulan Sabit",
            description = "Lencana emas bulan sabit yang disematkan di dada.",
            category = ShopCategory.ACCESSORY,
            priceCoins = 25,
            primaryColor = Color(0xFFD4A843),
            accentColor = Color(0xFF0E4D3B)
        ),
        ShopItem(
            id = "bros_bunga",
            name = "Bros Hijab Mutiara",
            description = "Bros mutiara anggun untuk kerudung dan abaya.",
            category = ShopCategory.ACCESSORY,
            priceCoins = 20,
            primaryColor = Color(0xFFFFF5E1),
            accentColor = Color(0xFFD4A843),
            recommendedGender = Gender.FEMALE
        )
    )

    val achievements = listOf(
        AchievementDef(
            id = "ach_first_5_ayat",
            title = "Langkah Pertama",
            description = "Berhasil menghafal 5 ayat pertama dengan benar.",
            rewardXp = 10L,
            rewardCoins = 5L,
            iconKey = "star"
        ),
        AchievementDef(
            id = "ach_streak_10",
            title = "Kombo Istiqomah",
            description = "Menjawab 10 ayat berturut-turut tanpa salah pilih.",
            rewardXp = 20L,
            rewardCoins = 10L,
            iconKey = "bolt"
        ),
        AchievementDef(
            id = "ach_an_naba",
            title = "Penghafal An-Naba",
            description = "Menyelesaikan seluruh 40 ayat Surah An-Naba.",
            rewardXp = 25L,
            rewardCoins = 15L,
            iconKey = "book"
        ),
        AchievementDef(
            id = "ach_longest_juz_30",
            title = "Surah Terbanyak Juz 30",
            description = "Menghafal Surah An-Nazi'at (46 ayat), surah terbanyak ayatnya di Juz 30.",
            rewardXp = 45L,
            rewardCoins = 30L,
            iconKey = "workspace"
        ),
        AchievementDef(
            id = "ach_longest_juz_29",
            title = "Surah Terbanyak Juz 29",
            description = "Menghafal Surah Al-Muddassir (56 ayat), surah terbanyak ayatnya di Juz 29.",
            rewardXp = 60L,
            rewardCoins = 40L,
            iconKey = "workspace"
        ),
        AchievementDef(
            id = "ach_level_3_abjad",
            title = "Ahli Makhraj",
            description = "Mencapai Level 3 dan membuka fasilitas Abjad Hijaiyah.",
            rewardXp = 15L,
            rewardCoins = 10L,
            iconKey = "record_voice"
        ),
        AchievementDef(
            id = "ach_level_5_murojaah",
            title = "Pejuang Murojaah",
            description = "Mencapai Level 5 dan membuka kursus Murojaah ayat salah.",
            rewardXp = 30L,
            rewardCoins = 20L,
            iconKey = "refresh"
        ),
        AchievementDef(
            id = "ach_daily_streak_7",
            title = "Istiqomah 7 Hari",
            description = "Berlatih menghafal ayat selama 7 hari berturut-turut.",
            rewardXp = 70L,
            rewardCoins = 40L,
            iconKey = "fire"
        ),
        AchievementDef(
            id = "ach_juz_30",
            title = "Hafiz Juz 30",
            description = "Menyelesaikan seluruh 37 surah pada Juz 30 (Juz Amma).",
            rewardXp = 150L,
            rewardCoins = 100L,
            iconKey = "crown"
        ),
        AchievementDef(
            id = "ach_juz_29",
            title = "Hafiz Juz 29",
            description = "Menyelesaikan seluruh 11 surah pada Juz 29 (Tabarak).",
            rewardXp = 150L,
            rewardCoins = 100L,
            iconKey = "mosque"
        )
    )

    // Hadiah peringkat Top 10: Rank #1 mendapat paling banyak, Rank #10 mendapat paling sedikit
    val rankRewards = listOf(
        RankRewardDef(1, "Juara #1 Penghafal", rewardXp = 150L, rewardCoins = 100L),
        RankRewardDef(2, "Peringkat #2", rewardXp = 120L, rewardCoins = 80L),
        RankRewardDef(3, "Peringkat #3", rewardXp = 100L, rewardCoins = 65L),
        RankRewardDef(4, "Peringkat #4", rewardXp = 80L, rewardCoins = 50L),
        RankRewardDef(5, "Peringkat #5", rewardXp = 65L, rewardCoins = 40L),
        RankRewardDef(6, "Peringkat #6", rewardXp = 50L, rewardCoins = 32L),
        RankRewardDef(7, "Peringkat #7", rewardXp = 40L, rewardCoins = 25L),
        RankRewardDef(8, "Peringkat #8", rewardXp = 30L, rewardCoins = 20L),
        RankRewardDef(9, "Peringkat #9", rewardXp = 20L, rewardCoins = 15L),
        RankRewardDef(10, "Peringkat #10", rewardXp = 15L, rewardCoins = 10L)
    )

    fun rewardForRank(rank: Int): RankRewardDef? =
        rankRewards.firstOrNull { it.rank == rank }

    fun rankRewardId(rank: Int): String = "rank_reward_$rank"

    data class DailyPracticeOutcome(
        val updatedToday: Boolean,
        val nextDailyStreak: Long,
        val nextBestDailyStreak: Long,
        val bonusXp: Long,
        val nextLastPracticeDate: String
    )

    fun todayDateKey(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun daysBetweenDateKeys(prevDateKey: String, todayDateKey: String): Int? {
        val prev = parseDateKeyToMidnightMillis(prevDateKey) ?: return null
        val curr = parseDateKeyToMidnightMillis(todayDateKey) ?: return null
        return ((curr - prev) / 86_400_000.0).roundToInt()
    }

    private fun parseDateKeyToMidnightMillis(dateKey: String): Long? {
        val parts = dateKey.trim().split("-")
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        val cal = Calendar.getInstance().apply {
            clear()
            set(y, m - 1, d, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun dailyStreakBonusXp(dailyStreak: Long): Long {
        if (dailyStreak <= 0L) return 0L
        return (5L + (dailyStreak - 1L) * 5L).coerceAtMost(50L)
    }

    fun evaluateDailyPractice(
        profile: UserProfile,
        todayKey: String = todayDateKey()
    ): DailyPracticeOutcome {
        if (profile.lastPracticeDate == todayKey && profile.dailyStreak > 0L) {
            return DailyPracticeOutcome(
                updatedToday = false,
                nextDailyStreak = profile.dailyStreak,
                nextBestDailyStreak = maxOf(profile.bestDailyStreak, profile.dailyStreak),
                bonusXp = 0L,
                nextLastPracticeDate = todayKey
            )
        }
        val diff = daysBetweenDateKeys(profile.lastPracticeDate, todayKey)
        val nextStreak = if (diff == 1 && profile.dailyStreak > 0L) {
            profile.dailyStreak + 1L
        } else {
            1L
        }
        val nextBest = maxOf(profile.bestDailyStreak, nextStreak)
        val bonus = dailyStreakBonusXp(nextStreak)
        return DailyPracticeOutcome(
            updatedToday = true,
            nextDailyStreak = nextStreak,
            nextBestDailyStreak = nextBest,
            bonusXp = bonus,
            nextLastPracticeDate = todayKey
        )
    }

    fun effectiveDailyStreak(profile: UserProfile, todayKey: String = todayDateKey()): Long {
        if (profile.dailyStreak <= 0L || profile.lastPracticeDate.isBlank()) return 0L
        val diff = daysBetweenDateKeys(profile.lastPracticeDate, todayKey) ?: return 0L
        return if (diff in 0..1) profile.dailyStreak else 0L
    }

    fun hasPracticedToday(profile: UserProfile, todayKey: String = todayDateKey()): Boolean =
        profile.lastPracticeDate == todayKey && profile.dailyStreak > 0L

    fun nextDailyRewardPreviewXp(profile: UserProfile, todayKey: String = todayDateKey()): Long {
        val current = effectiveDailyStreak(profile, todayKey)
        return dailyStreakBonusXp(current + 1L)
    }

    fun findSkinTone(id: String): SkinToneOption =
        skinTones.firstOrNull { it.id == id } ?: skinTones[2]

    fun findItem(id: String): ShopItem? =
        shopItems.firstOrNull { it.id == id }

    fun calculateLevel(xp: Long): Long {
        return when {
            xp < 20L -> 1L
            xp < 50L -> 2L
            xp < 90L -> 3L
            xp < 140L -> 4L
            else -> 5L + (xp - 140L) / 50L
        }
    }

    fun xpRangeForLevel(level: Long): Pair<Long, Long> {
        return when (level) {
            1L -> 0L to 20L
            2L -> 20L to 50L
            3L -> 50L to 90L
            4L -> 90L to 140L
            else -> {
                val start = 140L + (level - 5L) * 50L
                start to (start + 50L)
            }
        }
    }
}
