package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.HijaiyahAudioPlayer
import com.example.data.FirestoreMurajaahRepository
import com.example.data.MurajaahDataSource
import com.example.data.MurajaahRepository
import com.example.data.QuranRepository
import com.example.data.attemptAutoSignIn
import com.example.data.signOutGoogle
import com.example.model.UserProfile
import com.example.ui.components.QrisDonationDialog
import com.example.ui.components.TopHudBar
import com.example.ui.screens.GoogleProfileSetupScreen
import com.example.ui.screens.HijaiyahScreen
import com.example.ui.screens.HomeLearnScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.MurojaahScreen
import com.example.ui.screens.NormalAuthScreen
import com.example.ui.screens.ProfileShopScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.UnlockProfileScreen
import com.example.ui.theme.MurajaahTheme
import com.example.viewmodel.MurajaahViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

enum class AppTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    LEARN("learn", "Belajar", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    MUROJAAH("murojaah", "Murojaah", Icons.Filled.Refresh, Icons.Outlined.Refresh),
    HIJAIYAH("hijaiyah", "Abjad", Icons.Filled.GraphicEq, Icons.Outlined.GraphicEq),
    LEADERBOARD("leaderboard", "Peringkat", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents),
    PROFILE("profile", "Profil", Icons.Filled.Person, Icons.Outlined.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MurajaahTheme {
                MurajaRootApp()
            }
        }
    }
}

@Composable
fun MurajaRootApp() {
    val context = LocalContext.current
    val localRepository = remember(context) { MurajaahRepository(context) }
    val cloudRepository = remember(context) { FirestoreMurajaahRepository(context) }
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val scope = rememberCoroutineScope()

    val localUserId by localRepository.activeUserIdFlow.collectAsStateWithLifecycle()
    var firebaseUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            firebaseUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (Firebase.auth.currentUser == null && localUserId == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { firebaseUser = Firebase.auth.currentUser },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    var authLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    val activeFirebaseUser = firebaseUser
    val activeLocalId = localUserId

    when {
        activeFirebaseUser != null -> {
            val uid = activeFirebaseUser.uid
            key("cloud_$uid") {
                AuthenticatedMurajaHost(
                    repository = cloudRepository,
                    currentUserId = uid,
                    suggestedGoogleName = activeFirebaseUser.displayName.orEmpty(),
                    onSignOutClick = {
                        signOutGoogle(
                            credentialManager = credentialManager,
                            scope = scope,
                            onSignOutComplete = { firebaseUser = null }
                        )
                    }
                )
            }
        }

        activeLocalId != null -> {
            key("local_$activeLocalId") {
                AuthenticatedMurajaHost(
                    repository = localRepository,
                    currentUserId = activeLocalId,
                    suggestedGoogleName = "",
                    onSignOutClick = { localRepository.signOut() }
                )
            }
        }

        else -> {
            NormalAuthScreen(
                isLoading = authLoading,
                errorMessage = authError,
                onRegister = { name, password, gender ->
                    scope.launch {
                        authLoading = true
                        authError = null
                        val res = localRepository.registerAccount(name, password, gender)
                        authLoading = false
                        res.onFailure { authError = it.localizedMessage ?: "Gagal mendaftar akun." }
                    }
                },
                onSignIn = { name, password ->
                    scope.launch {
                        authLoading = true
                        authError = null
                        val res = localRepository.signInWithNameAndPassword(name, password)
                        authLoading = false
                        res.onFailure { authError = it.localizedMessage ?: "Gagal masuk ke akun." }
                    }
                },
                onGoogleAuthSuccess = {
                    authError = null
                    firebaseUser = Firebase.auth.currentUser
                },
                onGoogleAuthError = { msg ->
                    authError = msg
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedMurajaHost(
    repository: MurajaahDataSource,
    currentUserId: String,
    suggestedGoogleName: String,
    onSignOutClick: () -> Unit
) {
    val context = LocalContext.current
    val vmKey = "${if (repository.isCloudMode) "cloud" else "local"}_$currentUserId"

    val viewModel: MurajaahViewModel = viewModel(
        key = vmKey,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                MurajaahViewModel(
                    repository = repository,
                    quranRepository = QuranRepository(app),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val audioPlayer = remember(context) { HijaiyahAudioPlayer(context) }
    DisposableEffect(audioPlayer) {
        onDispose { audioPlayer.release() }
    }

    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val mistakesState by viewModel.mistakesState.collectAsStateWithLifecycle()
    val progressState by viewModel.surahProgressState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val quizSession by viewModel.quizSession.collectAsStateWithLifecycle()
    val quizLoading by viewModel.quizLoading.collectAsStateWithLifecycle()
    val murojaahSession by viewModel.murojaahSession.collectAsStateWithLifecycle()
    val bannerMessage by viewModel.bannerMessage.collectAsStateWithLifecycle()
    val accountLockVerified by viewModel.accountLockVerified.collectAsStateWithLifecycle()

    when (val state = profileState) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is UiState.Error -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Button(
                        onClick = onSignOutClick,
                        modifier = Modifier.padding(top = 16.dp)
                    ) {
                        Text("Kembali ke Login")
                    }
                }
            }
        }

        is UiState.Success -> {
            val profile = state.data
            if (profile == null) {
                if (viewModel.isCloudMode) {
                    GoogleProfileSetupScreen(
                        suggestedName = suggestedGoogleName,
                        isLoading = quizLoading,
                        errorMessage = bannerMessage,
                        onSaveProfile = { name, password, gender ->
                            viewModel.clearBannerMessage()
                            viewModel.createCloudProfile(name, password, gender)
                        },
                        onSignOut = onSignOutClick
                    )
                } else {
                    LaunchedEffect(Unit) { onSignOutClick() }
                }
            } else if (!accountLockVerified) {
                UnlockProfileScreen(
                    profile = profile,
                    errorMessage = bannerMessage,
                    onUnlock = { password ->
                        viewModel.clearBannerMessage()
                        viewModel.unlockProfile(password, profile)
                    },
                    onSignOut = onSignOutClick
                )
            } else {
                val activeQuiz = quizSession
                if (activeQuiz != null) {
                    QuizScreen(
                        session = activeQuiz,
                        currentStreak = profile.currentStreak,
                        onSelectOption = viewModel::selectQuizOption,
                        onCheckAnswer = viewModel::checkQuizAnswer,
                        onNextQuestion = viewModel::advanceQuizQuestion,
                        onExitQuiz = viewModel::closeQuizSession
                    )
                } else {
                    MainAdaptiveShell(
                        profile = profile,
                        mistakes = (mistakesState as? UiState.Success)?.data ?: emptyList(),
                        progressList = (progressState as? UiState.Success)?.data ?: emptyList(),
                        leaderboardState = leaderboardState,
                        murojaahSession = murojaahSession,
                        bannerMessage = bannerMessage,
                        onDismissBanner = viewModel::clearBannerMessage,
                        audioPlayer = audioPlayer,
                        viewModel = viewModel,
                        onSignOut = onSignOutClick
                    )
                }
            }
        }
    }

    if (quizLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.35f)),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
        }
    }
}

@Composable
private fun MainAdaptiveShell(
    profile: UserProfile,
    mistakes: List<com.example.model.VerseMistake>,
    progressList: List<com.example.model.SurahProgress>,
    leaderboardState: UiState<List<com.example.model.LeaderboardEntry>>,
    murojaahSession: com.example.viewmodel.MurojaahSessionState?,
    bannerMessage: String?,
    onDismissBanner: () -> Unit,
    audioPlayer: HijaiyahAudioPlayer,
    viewModel: MurajaahViewModel,
    onSignOut: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableStateOf(AppTab.LEARN) }
    var showDonationDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(bannerMessage) {
        if (!bannerMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(bannerMessage)
            onDismissBanner()
        }
    }

    if (showDonationDialog) {
        QrisDonationDialog(onDismiss = { showDonationDialog = false })
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopHudBar(
                    profile = profile,
                    onOpenDonation = { showDonationDialog = true },
                    modifier = Modifier.statusBarsPadding()
                )
            },
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar {
                        AppTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("nav_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail {
                        AppTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { selectedTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("rail_${tab.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (selectedTab) {
                        AppTab.LEARN -> HomeLearnScreen(
                            profile = profile,
                            progressList = progressList,
                            onStartSurah = viewModel::startSurahQuiz
                        )
                        AppTab.MUROJAAH -> MurojaahScreen(
                            profile = profile,
                            mistakes = mistakes,
                            activeSession = murojaahSession,
                            onStartReview = viewModel::startMurojaahReview,
                            onSelectOption = viewModel::selectMurojaahOption,
                            onCheckAnswer = viewModel::checkMurojaahAnswer,
                            onCloseSession = viewModel::closeMurojaahSession
                        )
                        AppTab.HIJAIYAH -> HijaiyahScreen(
                            profile = profile,
                            audioPlayer = audioPlayer,
                            onUnlockAbjadAchievement = viewModel::unlockAbjadAchievementIfEligible
                        )
                        AppTab.LEADERBOARD -> LeaderboardScreen(
                            profile = profile,
                            leaderboardState = leaderboardState,
                            isCloudMode = viewModel.isCloudMode,
                            onClaimRankReward = viewModel::claimRankReward
                        )
                        AppTab.PROFILE -> ProfileShopScreen(
                            profile = profile,
                            isCloudMode = viewModel.isCloudMode,
                            onSelectSkinTone = viewModel::selectFreeSkinTone,
                            onBuyOrEquipItem = viewModel::buyOrEquipShopItem,
                            onUpdateAccountDetails = viewModel::updateAccountDetails,
                            onLockProfile = viewModel::lockProfile,
                            onSignOut = onSignOut
                        )
                    }
                }
            }
        }
    }
}
