package com.example.data

import android.content.Context
import com.example.model.Gender
import com.example.model.LeaderboardEntry
import com.example.model.SurahProgress
import com.example.model.UserProfile
import com.example.model.VerseMistake
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import java.security.SecureRandom
import java.util.UUID
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class MurajaahRepository(context: Context) : MurajaahDataSource {
    override val isCloudMode: Boolean = false
    private val appContext = context.applicationContext
    private val dao = MurajaahDatabase.getInstance(appContext).murajaahDao()
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _activeUserId = MutableStateFlow(prefs.getString(KEY_ACTIVE_USER_ID, null))
    val activeUserIdFlow: StateFlow<String?> = _activeUserId.asStateFlow()

    override fun observeUserProfile(userId: String): Flow<UserProfile?> =
        dao.observeUser(userId).map { it?.toDomain() }

    override fun observeMistakes(userId: String): Flow<List<VerseMistake>> =
        dao.observeMistakes(userId).map { list -> list.map { it.toDomain() } }

    override fun observeSurahProgress(userId: String): Flow<List<SurahProgress>> =
        dao.observeSurahProgress(userId).map { list -> list.map { it.toDomain() } }

    override fun observeTopLeaderboard(): Flow<List<LeaderboardEntry>> =
        dao.observeTopLeaderboard().map { list -> list.map { it.toLeaderboardEntry() } }

    suspend fun registerAccount(
        displayName: String,
        passwordRaw: String,
        gender: Gender
    ): Result<UserProfile> = runCatching {
        val cleanName = displayName.trim().take(40)
        require(cleanName.length >= 2) { "Nama minimal 2 karakter." }
        require(passwordRaw.length >= 4) { "Kata sandi minimal 4 karakter." }

        val existing = dao.getUserByNameLower(cleanName.lowercase())
        require(existing == null) { "Nama \"$cleanName\" sudah terdaftar. Silakan masuk atau gunakan nama lain." }

        val uid = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val defaultOutfit = if (gender == Gender.MALE) "koko_putih" else "abaya_hitam"
        val defaultHeadwear = if (gender == Gender.MALE) "peci_hitam" else "hijab_syari_emerald"
        val ownedStarter = listOf("koko_putih", "peci_hitam", "abaya_hitam", "hijab_syari_emerald", "none")

        val entity = UserAccountEntity(
            userId = uid,
            displayName = cleanName,
            displayNameLower = cleanName.lowercase(),
            gender = gender.name,
            passwordHash = hashPassword(passwordRaw),
            xp = 0L,
            level = 1L,
            coins = 0L,
            currentStreak = 0L,
            bestStreak = 0L,
            dailyStreak = 0L,
            bestDailyStreak = 0L,
            lastPracticeDate = "",
            totalAyatMemorized = 0L,
            totalSurahCompleted = 0L,
            skinToneId = "tone_3",
            equippedOutfitId = defaultOutfit,
            equippedHeadwearId = defaultHeadwear,
            equippedAccessoryId = "none",
            ownedItemIdsCsv = ownedStarter.joinToString(","),
            completedSurahIdsCsv = "",
            unlockedAchievementIdsCsv = "",
            createdAtMillis = now,
            updatedAtMillis = now
        )
        dao.upsertUser(entity)
        setActiveSession(uid)
        entity.toDomain()
    }

    suspend fun signInWithNameAndPassword(
        displayName: String,
        passwordRaw: String
    ): Result<UserProfile> = runCatching {
        val cleanName = displayName.trim()
        require(cleanName.isNotEmpty()) { "Masukkan nama akun Anda." }
        require(passwordRaw.isNotEmpty()) { "Masukkan kata sandi Anda." }

        val entity = dao.getUserByNameLower(cleanName.lowercase())
            ?: throw IllegalArgumentException("Akun dengan nama \"$cleanName\" belum terdaftar.")

        require(verifyPassword(passwordRaw, entity.passwordHash)) {
            "Kata sandi tidak cocok."
        }
        setActiveSession(entity.userId)
        entity.toDomain()
    }

    fun signOut() {
        prefs.edit().remove(KEY_ACTIVE_USER_ID).apply()
        _activeUserId.value = null
    }

    override suspend fun updateLearningProgress(profile: UserProfile): Result<Unit> = runCatching {
        val current = dao.getUserById(profile.userId) ?: error("Akun tidak ditemukan.")
        dao.upsertUser(
            current.copy(
                xp = profile.xp,
                level = profile.level,
                coins = profile.coins,
                currentStreak = profile.currentStreak,
                bestStreak = profile.bestStreak,
                dailyStreak = profile.dailyStreak,
                bestDailyStreak = profile.bestDailyStreak,
                lastPracticeDate = profile.lastPracticeDate,
                totalAyatMemorized = profile.totalAyatMemorized,
                totalSurahCompleted = profile.totalSurahCompleted,
                completedSurahIdsCsv = profile.completedSurahIds.distinct().joinToString(","),
                unlockedAchievementIdsCsv = profile.unlockedAchievementIds.distinct().joinToString(","),
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    override suspend fun updateAvatarAppearance(profile: UserProfile): Result<Unit> = runCatching {
        val current = dao.getUserById(profile.userId) ?: error("Akun tidak ditemukan.")
        dao.upsertUser(
            current.copy(
                coins = profile.coins,
                skinToneId = profile.skinToneId,
                equippedOutfitId = profile.equippedOutfitId,
                equippedHeadwearId = profile.equippedHeadwearId,
                equippedAccessoryId = profile.equippedAccessoryId,
                ownedItemIdsCsv = profile.ownedItemIds.distinct().joinToString(","),
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    override suspend fun updateAccountDetails(
        profile: UserProfile,
        newName: String,
        newGender: Gender,
        newPasswordRaw: String?
    ): Result<Unit> = runCatching {
        val cleanName = newName.trim().take(40)
        require(cleanName.length >= 2) { "Nama minimal 2 karakter." }
        val other = dao.getUserByNameLower(cleanName.lowercase())
        require(other == null || other.userId == profile.userId) {
            "Nama \"$cleanName\" sudah dipakai akun lain."
        }

        val current = dao.getUserById(profile.userId) ?: error("Akun tidak ditemukan.")
        val nextHash = if (!newPasswordRaw.isNullOrBlank()) {
            require(newPasswordRaw.length >= 4) { "Kata sandi minimal 4 karakter." }
            hashPassword(newPasswordRaw)
        } else {
            current.passwordHash
        }

        dao.upsertUser(
            current.copy(
                displayName = cleanName,
                displayNameLower = cleanName.lowercase(),
                gender = newGender.name,
                passwordHash = nextHash,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    override fun verifyProfilePassword(passwordRaw: String, profile: UserProfile): Boolean {
        return verifyPassword(passwordRaw, profile.passwordHash)
    }

    override suspend fun recordMistake(
        userId: String,
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        previousAyahArabic: String,
        correctAyahArabic: String,
        correctAyahTranslation: String
    ): Result<Unit> = runCatching {
        val mistakeId = "${userId}_${surahNumber}_$ayahNumber"
        val existing = dao.getMistakeById(mistakeId)
        val now = System.currentTimeMillis()
        dao.upsertMistake(
            VerseMistakeEntity(
                id = mistakeId,
                userId = userId,
                surahNumber = surahNumber.toLong(),
                surahName = surahName,
                ayahNumber = ayahNumber.toLong(),
                previousAyahArabic = previousAyahArabic,
                correctAyahArabic = correctAyahArabic,
                correctAyahTranslation = correctAyahTranslation,
                wrongCount = (existing?.wrongCount ?: 0L) + 1L,
                resolved = false,
                updatedAtMillis = now
            )
        )
    }

    override suspend fun resolveMistake(userId: String, mistakeId: String): Result<Unit> = runCatching {
        dao.markMistakeResolved(mistakeId, userId, System.currentTimeMillis())
    }

    override suspend fun upsertSurahProgress(
        userId: String,
        surahNumber: Int,
        juzNumber: Int,
        highestAyahPassed: Int,
        totalAyahs: Int,
        flawlessCompleted: Boolean,
        bestCombo: Int
    ): Result<Unit> = runCatching {
        val progressId = "${userId}_$surahNumber"
        val existing = dao.getSurahProgressById(progressId)
        dao.upsertSurahProgress(
            SurahProgressEntity(
                id = progressId,
                userId = userId,
                surahNumber = surahNumber.toLong(),
                juzNumber = juzNumber.toLong(),
                highestAyahPassed = maxOf(existing?.highestAyahPassed ?: 0L, highestAyahPassed.toLong()),
                totalAyahs = totalAyahs.toLong(),
                flawlessCompleted = (existing?.flawlessCompleted ?: false) || flawlessCompleted,
                bestCombo = maxOf(existing?.bestCombo ?: 0L, bestCombo.toLong()),
                updatedAtMillis = System.currentTimeMillis()
            )
        )
    }

    private fun setActiveSession(userId: String) {
        prefs.edit().putString(KEY_ACTIVE_USER_ID, userId).apply()
        _activeUserId.value = userId
    }

    private fun hashPassword(password: String): String {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        val derived = pbkdf2(password, salt)
        return "${salt.toHex()}:${derived.toHex()}"
    }

    private fun verifyPassword(password: String, stored: String): Boolean {
        val parts = stored.split(":")
        if (parts.size != 2) return false
        val salt = parts[0].fromHexOrNull() ?: return false
        val expected = parts[1].fromHexOrNull() ?: return false
        val actual = pbkdf2(password, salt)
        if (actual.size != expected.size) return false
        var diff = 0
        for (i in actual.indices) {
            diff = diff or (actual[i].toInt() xor expected[i].toInt())
        }
        return diff == 0
    }

    private fun pbkdf2(password: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, 12000, 256)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    private fun String.fromHexOrNull(): ByteArray? {
        if (length % 2 != 0) return null
        return runCatching {
            ByteArray(length / 2) { i ->
                substring(i * 2, i * 2 + 2).toInt(16).toByte()
            }
        }.getOrNull()
    }

    private companion object {
        const val PREFS_NAME = "muraja_session"
        const val KEY_ACTIVE_USER_ID = "active_user_id"
    }
}
