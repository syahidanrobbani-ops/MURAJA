package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AvatarShopCatalog
import com.example.data.FirestoreMurajaahRepository
import com.example.data.MurajaahDataSource
import com.example.data.QuranCatalog
import com.example.data.QuranRepository
import com.example.model.Gender
import com.example.model.LeaderboardEntry
import com.example.model.QuizQuestion
import com.example.model.ShopCategory
import com.example.model.ShopItem
import com.example.model.SurahMeta
import com.example.model.SurahProgress
import com.example.model.UserProfile
import com.example.model.VerseMistake
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizSessionState(
    val surahMeta: SurahMeta,
    val questions: List<QuizQuestion>,
    val currentIndex: Int = 0,
    val selectedOptionAyahNumber: Int? = null,
    val isAnswerChecked: Boolean = false,
    val isLastAnswerCorrect: Boolean = false,
    val sessionCorrectCount: Int = 0,
    val sessionMistakeCount: Int = 0,
    val sessionXpEarned: Long = 0L,
    val sessionCoinsEarned: Long = 0L,
    val maxSessionCombo: Int = 0,
    val isCompleted: Boolean = false,
    val isFromNetwork: Boolean = false
)

data class MurojaahSessionState(
    val mistake: VerseMistake,
    val question: QuizQuestion,
    val selectedOptionAyahNumber: Int? = null,
    val isAnswerChecked: Boolean = false,
    val isLastAnswerCorrect: Boolean = false
)

class MurajaahViewModel(
    private val repository: MurajaahDataSource,
    private val quranRepository: QuranRepository,
    private val currentUserId: String
) : ViewModel() {

    val isCloudMode: Boolean = repository.isCloudMode

    private fun unwrapStreamError(error: Throwable): Throwable {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        return firestoreError ?: error
    }

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
            .catch { error ->
                val root = unwrapStreamError(error)
                emit(UiState.Error(root.message ?: "Gagal memuat profil penghafal"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val mistakesState: StateFlow<UiState<List<VerseMistake>>> =
        repository.observeMistakes(currentUserId)
            .map<List<VerseMistake>, UiState<List<VerseMistake>>> { UiState.Success(it) }
            .catch { error ->
                val root = unwrapStreamError(error)
                emit(UiState.Error(root.message ?: "Gagal memuat catatan kesalahan"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val surahProgressState: StateFlow<UiState<List<SurahProgress>>> =
        repository.observeSurahProgress(currentUserId)
            .map<List<SurahProgress>, UiState<List<SurahProgress>>> { UiState.Success(it) }
            .catch { error ->
                val root = unwrapStreamError(error)
                emit(UiState.Error(root.message ?: "Gagal memuat progres surah"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> =
        repository.observeTopLeaderboard()
            .map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { UiState.Success(it) }
            .catch { error ->
                val root = unwrapStreamError(error)
                emit(UiState.Error(root.message ?: "Gagal memuat papan peringkat"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    private val _quizLoading = MutableStateFlow(false)
    val quizLoading: StateFlow<Boolean> = _quizLoading.asStateFlow()

    private val _quizSession = MutableStateFlow<QuizSessionState?>(null)
    val quizSession: StateFlow<QuizSessionState?> = _quizSession.asStateFlow()

    private val _murojaahSession = MutableStateFlow<MurojaahSessionState?>(null)
    val murojaahSession: StateFlow<MurojaahSessionState?> = _murojaahSession.asStateFlow()

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    private val _accountLockVerified = MutableStateFlow(true)
    val accountLockVerified: StateFlow<Boolean> = _accountLockVerified.asStateFlow()

    fun clearBannerMessage() {
        _bannerMessage.value = null
    }

    fun lockProfile() {
        _accountLockVerified.value = false
    }

    fun unlockProfile(passwordRaw: String, profile: UserProfile): Boolean {
        val ok = repository.verifyProfilePassword(passwordRaw, profile)
        if (ok) {
            _accountLockVerified.value = true
        } else {
            _bannerMessage.value = "Kata sandi salah. Silakan coba lagi."
        }
        return ok
    }

    fun createCloudProfile(name: String, passwordRaw: String, gender: Gender) {
        val cloudRepo = repository as? FirestoreMurajaahRepository ?: return
        viewModelScope.launch {
            _quizLoading.value = true
            val result = cloudRepo.createCloudProfile(name, passwordRaw, gender)
            _quizLoading.value = false
            result.onFailure {
                _bannerMessage.value = it.localizedMessage ?: "Gagal membuat profil cloud."
            }
        }
    }

    fun updateAccountDetails(newName: String, newGender: Gender, newPasswordRaw: String?) {
        val profile = (userProfileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            val result = repository.updateAccountDetails(profile, newName, newGender, newPasswordRaw)
            result.onSuccess {
                _bannerMessage.value = "Profil penghafal berhasil diperbarui."
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: "Gagal memperbarui profil."
            }
        }
    }

    fun startSurahQuiz(surahNumber: Int) {
        viewModelScope.launch {
            _quizLoading.value = true
            val result = quranRepository.loadSurah(surahNumber)
            _quizLoading.value = false
            result.onSuccess { content ->
                val questions = quranRepository.generateQuizQuestions(content)
                if (questions.isEmpty()) {
                    _bannerMessage.value = "Ayat surah tidak tersedia."
                } else {
                    _quizSession.value = QuizSessionState(
                        surahMeta = content.meta,
                        questions = questions,
                        isFromNetwork = content.isFromNetwork
                    )
                }
            }.onFailure { err ->
                _bannerMessage.value = err.localizedMessage ?: "Gagal memuat ayat surah."
            }
        }
    }

    fun closeQuizSession() {
        _quizSession.value = null
    }

    fun selectQuizOption(ayahNumber: Int) {
        val session = _quizSession.value ?: return
        if (session.isAnswerChecked) return
        _quizSession.value = session.copy(selectedOptionAyahNumber = ayahNumber)
    }

    fun checkQuizAnswer() {
        val session = _quizSession.value ?: return
        val selected = session.selectedOptionAyahNumber ?: return
        if (session.isAnswerChecked) return

        val question = session.questions[session.currentIndex]
        val isCorrect = selected == question.correctAyah.numberInSurah
        val profile = (userProfileState.value as? UiState.Success)?.data ?: return

        viewModelScope.launch {
            if (isCorrect) {
                val newStreak = profile.currentStreak + 1L
                val newBestStreak = maxOf(profile.bestStreak, newStreak)
                val comboCoins = calculateComboBonus(newStreak)
                val dailyOutcome = AvatarShopCatalog.evaluateDailyPractice(profile)
                var earnedXp = 2L + dailyOutcome.bonusXp
                var earnedCoins = comboCoins
                val newTotalAyat = profile.totalAyatMemorized + 1L

                val updatedAchievements = profile.unlockedAchievementIds.toMutableList()
                val unlockedLabels = mutableListOf<String>()

                if (newTotalAyat >= 5L && !updatedAchievements.contains("ach_first_5_ayat")) {
                    val ach = AvatarShopCatalog.achievements.first { it.id == "ach_first_5_ayat" }
                    updatedAchievements.add(ach.id)
                    earnedXp += ach.rewardXp
                    earnedCoins += ach.rewardCoins
                    unlockedLabels.add(ach.title)
                }
                if (newStreak >= 10L && !updatedAchievements.contains("ach_streak_10")) {
                    val ach = AvatarShopCatalog.achievements.first { it.id == "ach_streak_10" }
                    updatedAchievements.add(ach.id)
                    earnedXp += ach.rewardXp
                    earnedCoins += ach.rewardCoins
                    unlockedLabels.add(ach.title)
                }
                if (dailyOutcome.nextDailyStreak >= 7L && !updatedAchievements.contains("ach_daily_streak_7")) {
                    val ach = AvatarShopCatalog.achievements.first { it.id == "ach_daily_streak_7" }
                    updatedAchievements.add(ach.id)
                    earnedXp += ach.rewardXp
                    earnedCoins += ach.rewardCoins
                    unlockedLabels.add(ach.title)
                }
                val tempXp = profile.xp + earnedXp
                val tempLevel = AvatarShopCatalog.calculateLevel(tempXp)

                if (tempLevel >= 3L && !updatedAchievements.contains("ach_level_3_abjad")) {
                    val ach = AvatarShopCatalog.achievements.first { it.id == "ach_level_3_abjad" }
                    updatedAchievements.add(ach.id)
                    earnedXp += ach.rewardXp
                    earnedCoins += ach.rewardCoins
                    unlockedLabels.add(ach.title)
                }
                if (tempLevel >= 5L && !updatedAchievements.contains("ach_level_5_murojaah")) {
                    val ach = AvatarShopCatalog.achievements.first { it.id == "ach_level_5_murojaah" }
                    updatedAchievements.add(ach.id)
                    earnedXp += ach.rewardXp
                    earnedCoins += ach.rewardCoins
                    unlockedLabels.add(ach.title)
                }

                val finalXp = profile.xp + earnedXp
                val finalLevel = AvatarShopCatalog.calculateLevel(finalXp)

                val updatedProfile = profile.copy(
                    xp = finalXp,
                    level = finalLevel,
                    coins = profile.coins + earnedCoins,
                    currentStreak = newStreak,
                    bestStreak = newBestStreak,
                    dailyStreak = dailyOutcome.nextDailyStreak,
                    bestDailyStreak = dailyOutcome.nextBestDailyStreak,
                    lastPracticeDate = dailyOutcome.nextLastPracticeDate,
                    totalAyatMemorized = newTotalAyat,
                    unlockedAchievementIds = updatedAchievements
                )

                repository.updateLearningProgress(updatedProfile)

                val nextSessionCombo = maxOf(session.maxSessionCombo, newStreak.toInt())
                _quizSession.update { current ->
                    current?.copy(
                        isAnswerChecked = true,
                        isLastAnswerCorrect = true,
                        sessionCorrectCount = current.sessionCorrectCount + 1,
                        sessionXpEarned = current.sessionXpEarned + earnedXp,
                        sessionCoinsEarned = current.sessionCoinsEarned + earnedCoins,
                        maxSessionCombo = nextSessionCombo
                    )
                }

                _bannerMessage.value = when {
                    unlockedLabels.isNotEmpty() && dailyOutcome.updatedToday ->
                        "Streak Harian ${dailyOutcome.nextDailyStreak} Hari (+${dailyOutcome.bonusXp} XP) & Pencapaian: ${unlockedLabels.joinToString(", ")}!"
                    unlockedLabels.isNotEmpty() ->
                        "Pencapaian Terbuka: ${unlockedLabels.joinToString(", ")}!"
                    dailyOutcome.updatedToday && comboCoins > 0L ->
                        "Streak Harian ${dailyOutcome.nextDailyStreak} Hari (+${dailyOutcome.bonusXp} XP) & Kombo ${newStreak}x (+$comboCoins Koin)!"
                    dailyOutcome.updatedToday ->
                        "Streak Harian ${dailyOutcome.nextDailyStreak} Hari! Bonus +${dailyOutcome.bonusXp} XP!"
                    comboCoins > 0L ->
                        "Kombo ${newStreak}x Berturut-turut! +$comboCoins Koin!"
                    else -> _bannerMessage.value
                }
            } else {
                val resetProfile = profile.copy(currentStreak = 0L)
                repository.updateLearningProgress(resetProfile)
                repository.recordMistake(
                    userId = currentUserId,
                    surahNumber = question.surahNumber,
                    surahName = question.surahName,
                    ayahNumber = question.targetAyahNumber,
                    previousAyahArabic = question.promptPreviousAyah?.textArabic ?: "",
                    correctAyahArabic = question.correctAyah.textArabic,
                    correctAyahTranslation = question.correctAyah.translationId
                )
                _quizSession.update { current ->
                    current?.copy(
                        isAnswerChecked = true,
                        isLastAnswerCorrect = false,
                        sessionMistakeCount = current.sessionMistakeCount + 1
                    )
                }
            }
        }
    }

    fun advanceQuizQuestion() {
        val session = _quizSession.value ?: return
        if (session.currentIndex + 1 < session.questions.size) {
            _quizSession.value = session.copy(
                currentIndex = session.currentIndex + 1,
                selectedOptionAyahNumber = null,
                isAnswerChecked = false,
                isLastAnswerCorrect = false
            )
        } else {
            val profile = (userProfileState.value as? UiState.Success)?.data
            val isFlawless = session.sessionMistakeCount == 0
            val surahBonusCoins = if (isFlawless) 10L else 0L

            _quizSession.value = session.copy(
                isCompleted = true,
                sessionCoinsEarned = session.sessionCoinsEarned + surahBonusCoins
            )

            if (profile != null) {
                viewModelScope.launch {
                    val surahIdStr = session.surahMeta.number.toString()
                    val updatedCompleted = (profile.completedSurahIds + surahIdStr).distinct()
                    val updatedAchievements = profile.unlockedAchievementIds.toMutableList()
                    var bonusXp = 0L
                    var bonusCoins = surahBonusCoins

                    if (surahIdStr == "78" && !updatedAchievements.contains("ach_an_naba")) {
                        val ach = AvatarShopCatalog.achievements.first { it.id == "ach_an_naba" }
                        updatedAchievements.add(ach.id)
                        bonusXp += ach.rewardXp
                        bonusCoins += ach.rewardCoins
                    }
                    if (surahIdStr == QuranCatalog.LONGEST_JUZ_30_SURAH_ID && !updatedAchievements.contains("ach_longest_juz_30")) {
                        val ach = AvatarShopCatalog.achievements.first { it.id == "ach_longest_juz_30" }
                        updatedAchievements.add(ach.id)
                        bonusXp += ach.rewardXp
                        bonusCoins += ach.rewardCoins
                    }
                    if (surahIdStr == QuranCatalog.LONGEST_JUZ_29_SURAH_ID && !updatedAchievements.contains("ach_longest_juz_29")) {
                        val ach = AvatarShopCatalog.achievements.first { it.id == "ach_longest_juz_29" }
                        updatedAchievements.add(ach.id)
                        bonusXp += ach.rewardXp
                        bonusCoins += ach.rewardCoins
                    }
                    if (updatedCompleted.containsAll(QuranCatalog.juz30SurahIds) && !updatedAchievements.contains("ach_juz_30")) {
                        val ach = AvatarShopCatalog.achievements.first { it.id == "ach_juz_30" }
                        updatedAchievements.add(ach.id)
                        bonusXp += ach.rewardXp
                        bonusCoins += ach.rewardCoins
                    }
                    if (updatedCompleted.containsAll(QuranCatalog.juz29SurahIds) && !updatedAchievements.contains("ach_juz_29")) {
                        val ach = AvatarShopCatalog.achievements.first { it.id == "ach_juz_29" }
                        updatedAchievements.add(ach.id)
                        bonusXp += ach.rewardXp
                        bonusCoins += ach.rewardCoins
                    }

                    val nextXp = profile.xp + bonusXp
                    val nextLevel = AvatarShopCatalog.calculateLevel(nextXp)

                    repository.updateLearningProgress(
                        profile.copy(
                            xp = nextXp,
                            level = nextLevel,
                            coins = profile.coins + bonusCoins,
                            totalSurahCompleted = updatedCompleted.size.toLong(),
                            completedSurahIds = updatedCompleted,
                            unlockedAchievementIds = updatedAchievements
                        )
                    )
                    repository.upsertSurahProgress(
                        userId = currentUserId,
                        surahNumber = session.surahMeta.number,
                        juzNumber = session.surahMeta.juz,
                        highestAyahPassed = session.surahMeta.totalAyahs,
                        totalAyahs = session.surahMeta.totalAyahs,
                        flawlessCompleted = isFlawless,
                        bestCombo = session.maxSessionCombo
                    )
                }
            }
        }
    }

    fun startMurojaahReview(mistake: VerseMistake) {
        viewModelScope.launch {
            _quizLoading.value = true
            val question = quranRepository.generateMurojaahQuestion(mistake)
            _quizLoading.value = false
            _murojaahSession.value = MurojaahSessionState(mistake = mistake, question = question)
        }
    }

    fun selectMurojaahOption(ayahNumber: Int) {
        val current = _murojaahSession.value ?: return
        if (current.isAnswerChecked) return
        _murojaahSession.value = current.copy(selectedOptionAyahNumber = ayahNumber)
    }

    fun checkMurojaahAnswer() {
        val session = _murojaahSession.value ?: return
        val selected = session.selectedOptionAyahNumber ?: return
        if (session.isAnswerChecked) return
        val isCorrect = selected == session.question.correctAyah.numberInSurah
        val profile = (userProfileState.value as? UiState.Success)?.data ?: return

        _murojaahSession.value = session.copy(
            isAnswerChecked = true,
            isLastAnswerCorrect = isCorrect
        )

        if (isCorrect) {
            viewModelScope.launch {
                repository.resolveMistake(currentUserId, session.mistake.id)
                val dailyOutcome = AvatarShopCatalog.evaluateDailyPractice(profile)
                var earnedXp = 2L + dailyOutcome.bonusXp
                var earnedCoins = 0L
                val updatedAchievements = profile.unlockedAchievementIds.toMutableList()
                val unlockedLabels = mutableListOf<String>()

                if (dailyOutcome.nextDailyStreak >= 7L && !updatedAchievements.contains("ach_daily_streak_7")) {
                    val ach = AvatarShopCatalog.achievements.first { it.id == "ach_daily_streak_7" }
                    updatedAchievements.add(ach.id)
                    earnedXp += ach.rewardXp
                    earnedCoins += ach.rewardCoins
                    unlockedLabels.add(ach.title)
                }

                val nextXp = profile.xp + earnedXp
                repository.updateLearningProgress(
                    profile.copy(
                        xp = nextXp,
                        level = AvatarShopCatalog.calculateLevel(nextXp),
                        coins = profile.coins + earnedCoins,
                        dailyStreak = dailyOutcome.nextDailyStreak,
                        bestDailyStreak = dailyOutcome.nextBestDailyStreak,
                        lastPracticeDate = dailyOutcome.nextLastPracticeDate,
                        unlockedAchievementIds = updatedAchievements
                    )
                )

                if (unlockedLabels.isNotEmpty() && dailyOutcome.updatedToday) {
                    _bannerMessage.value = "Streak Harian ${dailyOutcome.nextDailyStreak} Hari (+${dailyOutcome.bonusXp} XP) & Pencapaian: ${unlockedLabels.joinToString(", ")}!"
                } else if (dailyOutcome.updatedToday) {
                    _bannerMessage.value = "Murojaah selesai! Streak Harian ${dailyOutcome.nextDailyStreak} Hari (+${dailyOutcome.bonusXp} XP)!"
                }
            }
        }
    }

    fun closeMurojaahSession() {
        _murojaahSession.value = null
    }

    fun selectFreeSkinTone(skinToneId: String) {
        val profile = (userProfileState.value as? UiState.Success)?.data ?: return
        if (profile.skinToneId == skinToneId) return
        viewModelScope.launch {
            val updated = profile.copy(skinToneId = skinToneId)
            repository.updateAvatarAppearance(updated).onFailure {
                _bannerMessage.value = "Gagal mengubah warna kulit."
            }
        }
    }

    fun buyOrEquipShopItem(item: ShopItem) {
        val profile = (userProfileState.value as? UiState.Success)?.data ?: return
        val isOwned = item.id in profile.ownedItemIds || item.priceCoins == 0

        if (!isOwned && profile.coins < item.priceCoins) {
            _bannerMessage.value = "Koin belum cukup (${profile.coins}/${item.priceCoins}). Hafalkan ayat untuk kumpulkan koin!"
            return
        }

        val nextCoins = if (isOwned) profile.coins else profile.coins - item.priceCoins
        val nextOwned = if (item.id in profile.ownedItemIds) profile.ownedItemIds else profile.ownedItemIds + item.id

        val updated = when (item.category) {
            ShopCategory.OUTFIT -> profile.copy(
                coins = nextCoins,
                ownedItemIds = nextOwned,
                equippedOutfitId = item.id
            )
            ShopCategory.HEADWEAR -> profile.copy(
                coins = nextCoins,
                ownedItemIds = nextOwned,
                equippedHeadwearId = item.id
            )
            ShopCategory.ACCESSORY -> profile.copy(
                coins = nextCoins,
                ownedItemIds = nextOwned,
                equippedAccessoryId = item.id
            )
            ShopCategory.SKIN_TONE -> profile
        }

        viewModelScope.launch {
            repository.updateAvatarAppearance(updated).onSuccess {
                _bannerMessage.value = if (isOwned) {
                    "${item.name} dipakai!"
                } else {
                    "Berhasil membeli & memakai ${item.name}!"
                }
            }.onFailure {
                _bannerMessage.value = "Gagal menyimpan item avatar."
            }
        }
    }

    fun unlockAbjadAchievementIfEligible() {
        val profile = (userProfileState.value as? UiState.Success)?.data ?: return
        if (profile.level < 3L || profile.unlockedAchievementIds.contains("ach_level_3_abjad")) return
        val ach = AvatarShopCatalog.achievements.first { it.id == "ach_level_3_abjad" }
        val nextXp = profile.xp + ach.rewardXp
        viewModelScope.launch {
            repository.updateLearningProgress(
                profile.copy(
                    xp = nextXp,
                    level = AvatarShopCatalog.calculateLevel(nextXp),
                    coins = profile.coins + ach.rewardCoins,
                    unlockedAchievementIds = profile.unlockedAchievementIds + ach.id
                )
            )
            _bannerMessage.value = "Pencapaian Terbuka: ${ach.title} (+${ach.rewardXp} XP, +${ach.rewardCoins} Koin)!"
        }
    }

    fun claimRankReward(rank: Int) {
        val profile = (userProfileState.value as? UiState.Success)?.data ?: return
        val reward = AvatarShopCatalog.rewardForRank(rank) ?: return
        val rewardKey = AvatarShopCatalog.rankRewardId(rank)

        if (profile.totalAyatMemorized < 1L) {
            _bannerMessage.value = "Hafal minimal 1 ayat terlebih dahulu untuk mengklaim hadiah peringkat."
            return
        }
        if (profile.unlockedAchievementIds.contains(rewardKey)) {
            _bannerMessage.value = "Hadiah Peringkat #$rank sudah pernah diklaim."
            return
        }

        val nextXp = profile.xp + reward.rewardXp
        val nextLevel = AvatarShopCatalog.calculateLevel(nextXp)
        viewModelScope.launch {
            repository.updateLearningProgress(
                profile.copy(
                    xp = nextXp,
                    level = nextLevel,
                    coins = profile.coins + reward.rewardCoins,
                    unlockedAchievementIds = (profile.unlockedAchievementIds + rewardKey).distinct()
                )
            ).onSuccess {
                _bannerMessage.value = "Hadiah Peringkat #$rank diklaim! +${reward.rewardXp} XP & +${reward.rewardCoins} Koin!"
            }.onFailure {
                _bannerMessage.value = "Gagal mengklaim hadiah peringkat."
            }
        }
    }

    private fun calculateComboBonus(streak: Long): Long {
        if (streak <= 0L) return 0L
        return when {
            streak % 20L == 0L -> 30L
            streak % 10L == 0L -> 15L
            streak % 5L == 0L -> 5L
            else -> 0L
        }
    }
}
