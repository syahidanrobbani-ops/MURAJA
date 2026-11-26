package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.model.LeaderboardEntry
import com.example.model.SurahProgress
import com.example.model.UserProfile
import com.example.model.VerseMistake
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey val userId: String,
    val displayName: String,
    val displayNameLower: String,
    val gender: String,
    val passwordHash: String,
    val xp: Long,
    val level: Long,
    val coins: Long,
    val currentStreak: Long,
    val bestStreak: Long,
    val dailyStreak: Long = 0L,
    val bestDailyStreak: Long = 0L,
    val lastPracticeDate: String = "",
    val totalAyatMemorized: Long,
    val totalSurahCompleted: Long,
    val skinToneId: String,
    val equippedOutfitId: String,
    val equippedHeadwearId: String,
    val equippedAccessoryId: String,
    val ownedItemIdsCsv: String,
    val completedSurahIdsCsv: String,
    val unlockedAchievementIdsCsv: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
) {
    fun toDomain(): UserProfile = UserProfile(
        userId = userId,
        displayName = displayName,
        gender = gender,
        passwordHash = passwordHash,
        xp = xp,
        level = level,
        coins = coins,
        currentStreak = currentStreak,
        bestStreak = bestStreak,
        dailyStreak = dailyStreak,
        bestDailyStreak = bestDailyStreak,
        lastPracticeDate = lastPracticeDate,
        totalAyatMemorized = totalAyatMemorized,
        totalSurahCompleted = totalSurahCompleted,
        skinToneId = skinToneId,
        equippedOutfitId = equippedOutfitId,
        equippedHeadwearId = equippedHeadwearId,
        equippedAccessoryId = equippedAccessoryId,
        ownedItemIds = ownedItemIdsCsv.split(",").filter { it.isNotBlank() },
        completedSurahIds = completedSurahIdsCsv.split(",").filter { it.isNotBlank() },
        unlockedAchievementIds = unlockedAchievementIdsCsv.split(",").filter { it.isNotBlank() }
    )

    fun toLeaderboardEntry(): LeaderboardEntry = LeaderboardEntry(
        userId = userId,
        displayName = displayName,
        gender = gender,
        level = level,
        xp = xp,
        totalAyatMemorized = totalAyatMemorized,
        totalSurahCompleted = totalSurahCompleted,
        skinToneId = skinToneId,
        equippedOutfitId = equippedOutfitId,
        equippedHeadwearId = equippedHeadwearId,
        equippedAccessoryId = equippedAccessoryId
    )
}

@Entity(tableName = "verse_mistakes")
data class VerseMistakeEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val surahNumber: Long,
    val surahName: String,
    val ayahNumber: Long,
    val previousAyahArabic: String,
    val correctAyahArabic: String,
    val correctAyahTranslation: String,
    val wrongCount: Long,
    val resolved: Boolean,
    val updatedAtMillis: Long
) {
    fun toDomain(): VerseMistake = VerseMistake(
        id = id,
        surahNumber = surahNumber,
        surahName = surahName,
        ayahNumber = ayahNumber,
        previousAyahArabic = previousAyahArabic,
        correctAyahArabic = correctAyahArabic,
        correctAyahTranslation = correctAyahTranslation,
        wrongCount = wrongCount,
        resolved = resolved
    )
}

@Entity(tableName = "surah_progress")
data class SurahProgressEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val surahNumber: Long,
    val juzNumber: Long,
    val highestAyahPassed: Long,
    val totalAyahs: Long,
    val flawlessCompleted: Boolean,
    val bestCombo: Long,
    val updatedAtMillis: Long
) {
    fun toDomain(): SurahProgress = SurahProgress(
        id = id,
        surahNumber = surahNumber,
        juzNumber = juzNumber,
        highestAyahPassed = highestAyahPassed,
        totalAyahs = totalAyahs,
        flawlessCompleted = flawlessCompleted,
        bestCombo = bestCombo
    )
}

@Dao
interface MurajaahDao {
    @Query("SELECT * FROM user_accounts WHERE userId = :userId LIMIT 1")
    fun observeUser(userId: String): Flow<UserAccountEntity?>

    @Query("SELECT * FROM user_accounts WHERE userId = :userId LIMIT 1")
    suspend fun getUserById(userId: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE displayNameLower = :nameLower LIMIT 1")
    suspend fun getUserByNameLower(nameLower: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts ORDER BY totalAyatMemorized DESC, totalSurahCompleted DESC, xp DESC LIMIT 10")
    fun observeTopLeaderboard(): Flow<List<UserAccountEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUser(user: UserAccountEntity)

    @Query("SELECT * FROM verse_mistakes WHERE userId = :userId ORDER BY resolved ASC, wrongCount DESC")
    fun observeMistakes(userId: String): Flow<List<VerseMistakeEntity>>

    @Query("SELECT * FROM verse_mistakes WHERE id = :id LIMIT 1")
    suspend fun getMistakeById(id: String): VerseMistakeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMistake(mistake: VerseMistakeEntity)

    @Query("UPDATE verse_mistakes SET resolved = 1, updatedAtMillis = :updatedAt WHERE id = :id AND userId = :userId")
    suspend fun markMistakeResolved(id: String, userId: String, updatedAt: Long)

    @Query("SELECT * FROM surah_progress WHERE userId = :userId")
    fun observeSurahProgress(userId: String): Flow<List<SurahProgressEntity>>

    @Query("SELECT * FROM surah_progress WHERE id = :id LIMIT 1")
    suspend fun getSurahProgressById(id: String): SurahProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSurahProgress(progress: SurahProgressEntity)
}

@Database(
    entities = [UserAccountEntity::class, VerseMistakeEntity::class, SurahProgressEntity::class],
    version = 2,
    exportSchema = false
)
abstract class MurajaahDatabase : RoomDatabase() {
    abstract fun murajaahDao(): MurajaahDao

    companion object {
        @Volatile
        private var INSTANCE: MurajaahDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE user_accounts ADD COLUMN dailyStreak INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE user_accounts ADD COLUMN bestDailyStreak INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE user_accounts ADD COLUMN lastPracticeDate TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): MurajaahDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MurajaahDatabase::class.java,
                    "muraja_db"
                ).addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
            }
        }
    }
}
