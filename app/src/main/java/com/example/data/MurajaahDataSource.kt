package com.example.data

import com.example.model.Gender
import com.example.model.LeaderboardEntry
import com.example.model.SurahProgress
import com.example.model.UserProfile
import com.example.model.VerseMistake
import kotlinx.coroutines.flow.Flow

interface MurajaahDataSource {
    val isCloudMode: Boolean

    fun observeUserProfile(userId: String): Flow<UserProfile?>
    fun observeMistakes(userId: String): Flow<List<VerseMistake>>
    fun observeSurahProgress(userId: String): Flow<List<SurahProgress>>
    fun observeTopLeaderboard(): Flow<List<LeaderboardEntry>>

    suspend fun updateLearningProgress(profile: UserProfile): Result<Unit>
    suspend fun updateAvatarAppearance(profile: UserProfile): Result<Unit>
    suspend fun updateAccountDetails(
        profile: UserProfile,
        newName: String,
        newGender: Gender,
        newPasswordRaw: String?
    ): Result<Unit>

    fun verifyProfilePassword(passwordRaw: String, profile: UserProfile): Boolean

    suspend fun recordMistake(
        userId: String,
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        previousAyahArabic: String,
        correctAyahArabic: String,
        correctAyahTranslation: String
    ): Result<Unit>

    suspend fun resolveMistake(userId: String, mistakeId: String): Result<Unit>

    suspend fun upsertSurahProgress(
        userId: String,
        surahNumber: Int,
        juzNumber: Int,
        highestAyahPassed: Int,
        totalAyahs: Int,
        flawlessCompleted: Boolean,
        bestCombo: Int
    ): Result<Unit>
}
