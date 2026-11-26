package com.example.data

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.example.model.Gender
import com.example.model.LeaderboardEntry
import com.example.model.SurahProgress
import com.example.model.UserProfile
import com.example.model.VerseMistake
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest

@Keep
@IgnoreExtraProperties
data class FsUserProfile(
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
    val ownedItemIds: List<String> = emptyList(),
    val completedSurahIds: List<String> = emptyList(),
    val unlockedAchievementIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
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
        ownedItemIds = ownedItemIds,
        completedSurahIds = completedSurahIds,
        unlockedAchievementIds = unlockedAchievementIds
    )
}

@Keep
@IgnoreExtraProperties
data class FsVerseMistake(
    @DocumentId val id: String = "",
    val surahNumber: Long = 78L,
    val surahName: String = "",
    val ayahNumber: Long = 1L,
    val previousAyahArabic: String = "",
    val correctAyahArabic: String = "",
    val correctAyahTranslation: String = "",
    val wrongCount: Long = 1L,
    val resolved: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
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

@Keep
@IgnoreExtraProperties
data class FsSurahProgress(
    @DocumentId val id: String = "",
    val surahNumber: Long = 78L,
    val juzNumber: Long = 30L,
    val highestAyahPassed: Long = 0L,
    val totalAyahs: Long = 40L,
    val flawlessCompleted: Boolean = false,
    val bestCombo: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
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

@Keep
@IgnoreExtraProperties
data class FsLeaderboardEntry(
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
    val equippedAccessoryId: String = "none",
    val publicEntry: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): LeaderboardEntry = LeaderboardEntry(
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

class FirestoreMurajaahRepository(
    private val db: FirebaseFirestore
) : MurajaahDataSource {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    override val isCloudMode: Boolean = true
    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Pengguna harus masuk dengan Google sebelum mengakses Cloud Firestore.")
        }
        return uid
    }

    override fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        if (uid != userId) {
            throw IllegalStateException("UID sesi tidak cocok dengan profil yang diminta.")
        }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(FsUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDomain()
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    override fun observeMistakes(userId: String): Flow<List<VerseMistake>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/mistakes"
        emitAll(
            db.collection("users").document(uid).collection("mistakes")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(FsVerseMistake::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.toDomain() }
                        .filter { !it.resolved }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    override fun observeSurahProgress(userId: String): Flow<List<SurahProgress>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/surah_progress"
        emitAll(
            db.collection("users").document(uid).collection("surah_progress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(FsSurahProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.toDomain() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    override fun observeTopLeaderboard(): Flow<List<LeaderboardEntry>> = flow {
        val uid = requireUserId()
        val path = "leaderboard"
        emitAll(
            db.collection("leaderboard")
                .whereEqualTo("publicEntry", true)
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(FsLeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .map { it.toDomain() }
                        .sortedWith(
                            compareByDescending<LeaderboardEntry> { it.totalAyatMemorized }
                                .thenByDescending { it.xp }
                        )
                        .take(10)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createCloudProfile(
        displayName: String,
        passwordRaw: String,
        gender: Gender
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cleanName = displayName.trim().take(40)
            require(cleanName.length >= 2) { "Nama minimal 2 karakter." }
            require(passwordRaw.length >= 4) { "Kata sandi minimal 4 karakter." }

            val defaultOutfit = if (gender == Gender.MALE) "koko_putih" else "abaya_hitam"
            val defaultHeadwear = if (gender == Gender.MALE) "peci_hitam" else "hijab_syari_emerald"
            val ownedStarter = listOf("koko_putih", "peci_hitam", "abaya_hitam", "hijab_syari_emerald", "none")

            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            val userPayload = mapOf(
                "userId" to uid,
                "displayName" to cleanName,
                "gender" to gender.name,
                "passwordHash" to sha256Hex(passwordRaw),
                "xp" to 0L,
                "level" to 1L,
                "coins" to 0L,
                "currentStreak" to 0L,
                "bestStreak" to 0L,
                "dailyStreak" to 0L,
                "bestDailyStreak" to 0L,
                "lastPracticeDate" to "",
                "totalAyatMemorized" to 0L,
                "totalSurahCompleted" to 0L,
                "skinToneId" to "tone_3",
                "equippedOutfitId" to defaultOutfit,
                "equippedHeadwearId" to defaultHeadwear,
                "equippedAccessoryId" to "none",
                "ownedItemIds" to ownedStarter,
                "completedSurahIds" to emptyList<String>(),
                "unlockedAchievementIds" to emptyList<String>(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            userRef.set(userPayload).await()

            val lbRef = db.collection("leaderboard").document(uid)
            docPath = lbRef.path
            val lbPayload = mapOf(
                "userId" to uid,
                "displayName" to cleanName,
                "gender" to gender.name,
                "level" to 1L,
                "xp" to 0L,
                "totalAyatMemorized" to 0L,
                "totalSurahCompleted" to 0L,
                "skinToneId" to "tone_3",
                "equippedOutfitId" to defaultOutfit,
                "equippedHeadwearId" to defaultHeadwear,
                "equippedAccessoryId" to "none",
                "publicEntry" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            lbRef.set(lbPayload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun updateLearningProgress(profile: UserProfile): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            userRef.update(
                mapOf(
                    "xp" to profile.xp.coerceIn(0L, 1_000_000L),
                    "level" to profile.level.coerceIn(1L, 100L),
                    "coins" to profile.coins.coerceIn(0L, 1_000_000L),
                    "currentStreak" to profile.currentStreak.coerceIn(0L, 10_000L),
                    "bestStreak" to profile.bestStreak.coerceIn(0L, 10_000L),
                    "dailyStreak" to profile.dailyStreak.coerceIn(0L, 10_000L),
                    "bestDailyStreak" to profile.bestDailyStreak.coerceIn(0L, 10_000L),
                    "lastPracticeDate" to profile.lastPracticeDate.take(16),
                    "totalAyatMemorized" to profile.totalAyatMemorized.coerceIn(0L, 10_000L),
                    "totalSurahCompleted" to profile.totalSurahCompleted.coerceIn(0L, 114L),
                    "completedSurahIds" to profile.completedSurahIds.distinct().take(114),
                    "unlockedAchievementIds" to profile.unlockedAchievementIds.distinct().take(50),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            syncLeaderboardEntry(uid, profile)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun updateAvatarAppearance(profile: UserProfile): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            userRef.update(
                mapOf(
                    "coins" to profile.coins.coerceIn(0L, 1_000_000L),
                    "skinToneId" to profile.skinToneId.take(30),
                    "equippedOutfitId" to profile.equippedOutfitId.take(40),
                    "equippedHeadwearId" to profile.equippedHeadwearId.take(40),
                    "equippedAccessoryId" to profile.equippedAccessoryId.take(40),
                    "ownedItemIds" to profile.ownedItemIds.distinct().take(100),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            syncLeaderboardEntry(uid, profile)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun updateAccountDetails(
        profile: UserProfile,
        newName: String,
        newGender: Gender,
        newPasswordRaw: String?
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val cleanName = newName.trim().take(40)
            require(cleanName.length >= 2) { "Nama minimal 2 karakter." }
            val nextHash = if (!newPasswordRaw.isNullOrBlank()) {
                require(newPasswordRaw.length >= 4) { "Kata sandi minimal 4 karakter." }
                sha256Hex(newPasswordRaw)
            } else {
                profile.passwordHash
            }

            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            userRef.update(
                mapOf(
                    "displayName" to cleanName,
                    "gender" to newGender.name,
                    "passwordHash" to nextHash,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            syncLeaderboardEntry(
                uid,
                profile.copy(displayName = cleanName, gender = newGender.name)
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override fun verifyProfilePassword(passwordRaw: String, profile: UserProfile): Boolean {
        return sha256Hex(passwordRaw) == profile.passwordHash
    }

    override suspend fun recordMistake(
        userId: String,
        surahNumber: Int,
        surahName: String,
        ayahNumber: Int,
        previousAyahArabic: String,
        correctAyahArabic: String,
        correctAyahTranslation: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/mistakes"
        return try {
            val uid = requireUserId()
            val mistakeId = "${surahNumber}_$ayahNumber"
            val docRef = db.collection("users").document(uid).collection("mistakes").document(mistakeId)
            docPath = docRef.path

            val safeSurah = surahNumber.coerceIn(67, 114).toLong()
            val safeAyah = ayahNumber.coerceIn(1, 60).toLong()
            val safeSurahName = surahName.trim().ifEmpty { "Surah $safeSurah" }.take(60)
            val safePrev = previousAyahArabic.take(1000)
            val safeCorrect = correctAyahArabic.ifEmpty { "-" }.take(1000)
            val safeTrans = correctAyahTranslation.take(1000)

            val snap = docRef.get().await()
            if (snap.exists()) {
                val existingWrong = (snap.getLong("wrongCount") ?: 0L).coerceIn(0L, 999L)
                docRef.update(
                    mapOf(
                        "wrongCount" to (existingWrong + 1L),
                        "resolved" to false,
                        "previousAyahArabic" to safePrev,
                        "correctAyahArabic" to safeCorrect,
                        "correctAyahTranslation" to safeTrans,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "surahNumber" to safeSurah,
                        "surahName" to safeSurahName,
                        "ayahNumber" to safeAyah,
                        "previousAyahArabic" to safePrev,
                        "correctAyahArabic" to safeCorrect,
                        "correctAyahTranslation" to safeTrans,
                        "wrongCount" to 1L,
                        "resolved" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun resolveMistake(userId: String, mistakeId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/mistakes/$mistakeId"
        return try {
            val uid = requireUserId()
            require(mistakeId.isNotBlank()) { "ID kesalahan tidak valid." }
            val docRef = db.collection("users").document(uid).collection("mistakes").document(mistakeId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "resolved" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun upsertSurahProgress(
        userId: String,
        surahNumber: Int,
        juzNumber: Int,
        highestAyahPassed: Int,
        totalAyahs: Int,
        flawlessCompleted: Boolean,
        bestCombo: Int
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/surah_progress/$surahNumber"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("surah_progress").document(surahNumber.toString())
            docPath = docRef.path

            val safeSurah = surahNumber.coerceIn(67, 114).toLong()
            val safeJuz = if (juzNumber == 29) 29L else 30L
            val safeHighest = highestAyahPassed.coerceIn(0, 60).toLong()
            val safeTotal = totalAyahs.coerceIn(3, 60).toLong()
            val safeCombo = bestCombo.coerceIn(0, 100).toLong()

            val snap = docRef.get().await()
            if (snap.exists()) {
                val prevHighest = snap.getLong("highestAyahPassed") ?: 0L
                val prevFlawless = snap.getBoolean("flawlessCompleted") ?: false
                val prevCombo = snap.getLong("bestCombo") ?: 0L
                docRef.update(
                    mapOf(
                        "highestAyahPassed" to maxOf(prevHighest, safeHighest),
                        "flawlessCompleted" to (prevFlawless || flawlessCompleted),
                        "bestCombo" to maxOf(prevCombo, safeCombo),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "surahNumber" to safeSurah,
                        "juzNumber" to safeJuz,
                        "highestAyahPassed" to safeHighest,
                        "totalAyahs" to safeTotal,
                        "flawlessCompleted" to flawlessCompleted,
                        "bestCombo" to safeCombo,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun syncLeaderboardEntry(uid: String, profile: UserProfile) {
        val lbRef = db.collection("leaderboard").document(uid)
        val snap = lbRef.get().await()
        val payload = mapOf(
            "displayName" to profile.displayName.trim().take(40),
            "gender" to profile.gender,
            "level" to profile.level.coerceIn(1L, 100L),
            "xp" to profile.xp.coerceIn(0L, 1_000_000L),
            "totalAyatMemorized" to profile.totalAyatMemorized.coerceIn(0L, 10_000L),
            "totalSurahCompleted" to profile.totalSurahCompleted.coerceIn(0L, 114L),
            "skinToneId" to profile.skinToneId.take(30),
            "equippedOutfitId" to profile.equippedOutfitId.take(40),
            "equippedHeadwearId" to profile.equippedHeadwearId.take(40),
            "equippedAccessoryId" to profile.equippedAccessoryId.take(40),
            "publicEntry" to true,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (snap.exists()) {
            lbRef.update(payload).await()
        } else {
            lbRef.set(
                payload + mapOf(
                    "userId" to uid,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    private fun sha256Hex(raw: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
