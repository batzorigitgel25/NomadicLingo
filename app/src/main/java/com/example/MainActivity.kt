package com.example

import android.Manifest
import android.content.Context
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Style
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.core.view.WindowCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AiCourseGenerator
import com.example.data.AiTutorRepository
import com.example.data.LearningDataSource
import com.example.data.LearningRepository
import com.example.data.LocalOfflineRepository
import com.example.firebase.FirebaseRuntime
import com.example.firebase.TokenSessionManager
import com.example.firebase.configureAppCheck
import com.example.model.LessonModule
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.network.NetworkMonitor
import com.example.notifications.PracticeReminderScheduler
import com.example.speech.LanguageSpeechManager
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.components.BadgeUnlockedCelebrationDialog
import com.example.ui.components.LanguagePickerBottomSheet
import com.example.ui.components.TopLearnerBar
import com.example.ui.i18n.AppLanguagePrefs
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.uiText
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.FlashcardsScreen
import com.example.ui.screens.LessonPathScreen
import com.example.ui.screens.LessonRunnerScreen
import com.example.ui.screens.MathScreen
import com.example.ui.screens.OnboardingSetupScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.AppThemePrefs
import com.example.ui.theme.NomadicLingoTheme
import com.example.viewmodel.LearningViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)
        AppLanguagePrefs.init(this)
        AppThemePrefs.init(this)
        PracticeReminderScheduler.recordAppOpened(this)

        enableEdgeToEdge()
        setContent {
            val appUiLang by AppLanguagePrefs.current.collectAsStateWithLifecycle()
            val appThemeMode by AppThemePrefs.current.collectAsStateWithLifecycle()
            val isDark = when (appThemeMode) {
                AppThemeMode.DARK -> true
                AppThemeMode.LIGHT -> false
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            val view = LocalView.current
            if (!view.isInEditMode) {
                SideEffect {
                    val controller = WindowCompat.getInsetsController(window, view)
                    controller.isAppearanceLightStatusBars = !isDark
                    controller.isAppearanceLightNavigationBars = !isDark
                }
            }
            CompositionLocalProvider(LocalAppLanguage provides appUiLang) {
                NomadicLingoTheme(themeMode = appThemeMode, darkTheme = isDark) {
                    AppNavigation()
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        PracticeReminderScheduler.recordAppOpened(this)
    }
}

private fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

private enum class MainTab(
    val labelMn: String,
    val labelEn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTagName: String
) {
    LESSONS("Хичээл", "Lessons", Icons.Filled.School, Icons.Outlined.School, "tab_lessons"),
    FLASHCARDS("Флаш карт", "Flashcards", Icons.Filled.Style, Icons.Outlined.Style, "tab_flashcards"),
    TUTOR("AI Багш", "AI Tutor", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "tab_tutor"),
    PROFILE("Профайл", "Profile", Icons.Filled.Person, Icons.Outlined.Person, "tab_profile")
}

@Composable
fun AppNavigation(
    auth: FirebaseAuth? = FirebaseRuntime.authOrNull(LocalContext.current)
) {
    val context = LocalContext.current
    val networkMonitor = remember(context) { NetworkMonitor(context.applicationContext) }
    DisposableEffect(networkMonitor) {
        onDispose { networkMonitor.release() }
    }

    val authFlow = remember(auth) { auth?.authStateFlow() ?: flowOf(null) }
    val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = auth?.currentUser)
    val isOnline by networkMonitor.isOnline.collectAsStateWithLifecycle()
    var useTrialGuestMode by rememberSaveable { mutableStateOf(false) }
    var suppressAutoOffline by rememberSaveable { mutableStateOf(false) }
    var autoEnteredOffline by rememberSaveable {
        mutableStateOf(auth == null || (auth.currentUser == null && !networkMonitor.isOnline.value))
    }

    LaunchedEffect(isOnline, currentUser, auth) {
        if (currentUser != null || (auth != null && isOnline)) {
            suppressAutoOffline = false
        }
        if (auth == null && !suppressAutoOffline) {
            autoEnteredOffline = true
        } else if (currentUser == null && !isOnline && !suppressAutoOffline) {
            autoEnteredOffline = true
        }
    }

    val user = currentUser
    val isGuestOrOfflineActive = useTrialGuestMode || autoEnteredOffline

    if (user != null) {
        key(user.uid) {
            AuthenticatedApp(
                currentUserId = user.uid,
                displayName = user.displayName,
                userEmail = user.email,
                networkMonitor = networkMonitor,
                isOfflineGuestMode = false,
                onExitOfflineMode = {}
            )
        }
    } else if (isGuestOrOfflineActive) {
        key(LocalOfflineRepository.OFFLINE_USER_ID) {
            AuthenticatedApp(
                currentUserId = LocalOfflineRepository.OFFLINE_USER_ID,
                displayName = null,
                userEmail = null,
                networkMonitor = networkMonitor,
                isOfflineGuestMode = true,
                onExitOfflineMode = {
                    useTrialGuestMode = false
                    autoEnteredOffline = false
                    if (!isOnline || auth == null) {
                        suppressAutoOffline = true
                    }
                }
            )
        }
    } else {
        AuthScreen(
            onAuthSuccess = {},
            onContinueTrial = { useTrialGuestMode = true }
        )
    }
}

@Composable
private fun AuthenticatedApp(
    currentUserId: String,
    displayName: String?,
    userEmail: String?,
    networkMonitor: NetworkMonitor,
    isOfflineGuestMode: Boolean,
    onExitOfflineMode: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }

    val viewModel: LearningViewModel = viewModel(
        key = "${currentUserId}_$isOfflineGuestMode",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val repo: LearningDataSource = if (isOfflineGuestMode) {
                    LocalOfflineRepository(app)
                } else {
                    LearningRepository(
                        context = app,
                        isOnlineProvider = { networkMonitor.isCurrentlyOnline() }
                    )
                }
                LearningViewModel(
                    repository = repo,
                    aiTutorRepository = AiTutorRepository(),
                    aiCourseGenerator = AiCourseGenerator(app),
                    networkMonitor = networkMonitor,
                    currentUserId = currentUserId,
                    initialDisplayName = displayName,
                    isOfflineGuestMode = isOfflineGuestMode,
                    appContext = app
                )
            }
        }
    )

    val speechManager = remember(context) { LanguageSpeechManager(context) }
    DisposableEffect(speechManager) {
        onDispose { speechManager.release() }
    }

    LaunchedEffect(currentUserId, isOfflineGuestMode) {
        if (!isOfflineGuestMode) {
            TokenSessionManager.ensureFreshIdToken()
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (!isOfflineGuestMode) {
            scope.launch {
                TokenSessionManager.ensureFreshIdToken()
            }
        }
    }

    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val selectedLanguage by viewModel.selectedLanguage.collectAsStateWithLifecycle()
    val customLanguages by viewModel.customLanguages.collectAsStateWithLifecycle()
    val courseLessonsState by viewModel.courseLessonsState.collectAsStateWithLifecycle()
    val courseFlashcardsState by viewModel.courseFlashcardsState.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val languageProgressState by viewModel.languageProgressState.collectAsStateWithLifecycle()
    val vocabProgressState by viewModel.vocabProgressState.collectAsStateWithLifecycle()
    val tutorMessagesState by viewModel.tutorMessagesState.collectAsStateWithLifecycle()
    val tutorStreamingText by viewModel.tutorStreamingText.collectAsStateWithLifecycle()
    val isTutorGenerating by viewModel.isTutorGenerating.collectAsStateWithLifecycle()
    val tutorError by viewModel.tutorError.collectAsStateWithLifecycle()
    val isAppendingCourse by viewModel.isAppendingCourse.collectAsStateWithLifecycle()
    val isProfileHydrating by viewModel.isProfileHydrating.collectAsStateWithLifecycle()
    val manualAssessmentMode by viewModel.manualAssessmentMode.collectAsStateWithLifecycle()
    val downloadedOfflineCodes by viewModel.downloadedOfflineCodes.collectAsStateWithLifecycle()
    val downloadingLanguageCode by viewModel.downloadingLanguageCode.collectAsStateWithLifecycle()
    val isSelectedCourseOfflineReady by viewModel.isSelectedCourseOfflineReady.collectAsStateWithLifecycle()
    val offlineNanoStatus by viewModel.offlineNanoStatus.collectAsStateWithLifecycle()
    val offlineNanoDownloadBytes by viewModel.offlineNanoDownloadBytes.collectAsStateWithLifecycle()
    val badges by viewModel.badgesState.collectAsStateWithLifecycle()
    val newlyUnlockedBadge by viewModel.newlyUnlockedBadge.collectAsStateWithLifecycle()
    val actionFeedback by viewModel.actionFeedback.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(MainTab.LESSONS) }
    var showMathMode by rememberSaveable { mutableStateOf(false) }
    var activeLesson by remember { mutableStateOf<LessonModule?>(null) }
    var showLanguagePicker by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(actionFeedback) {
        val msg = actionFeedback
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearActionFeedback()
        }
    }

    if (currentTab != MainTab.LESSONS && activeLesson == null) {
        BackHandler { currentTab = MainTab.LESSONS }
    } else if (currentTab == MainTab.LESSONS && showMathMode && activeLesson == null) {
        BackHandler { showMathMode = false }
    }

    val profile = (profileState as? UiState.Success)?.data
        ?: UserProfile(
            userId = currentUserId,
            displayName = displayName ?: uiText("Суралцагч", "Learner")
        )
    val langProgressMap = (languageProgressState as? UiState.Success)?.data ?: emptyMap()
    val vocabProgressMap = (vocabProgressState as? UiState.Success)?.data ?: emptyMap()

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        PracticeReminderScheduler.setRemindersEnabled(context, granted)
    }

    LaunchedEffect(selectedLanguage.code, profile.streakDays) {
        PracticeReminderScheduler.updateContextMetadata(
            context = context,
            languageCode = selectedLanguage.code,
            streakDays = profile.streakDays
        )
    }

    LaunchedEffect(profile.onboardingCompleted) {
        if (profile.onboardingCompleted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val prefs = context.getSharedPreferences("nomadic_lingo_prefs", Context.MODE_PRIVATE)
            val alreadyPrompted = prefs.getBoolean("prompted_notification_permission", false)
            if (!alreadyPrompted &&
                !PracticeReminderScheduler.isPermissionGranted(context) &&
                PracticeReminderScheduler.isRemindersEnabled(context)
            ) {
                prefs.edit { putBoolean("prompted_notification_permission", true) }
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val assessmentMode = manualAssessmentMode
    if (assessmentMode != null) {
        OnboardingSetupScreen(
            learnerName = profile.displayName,
            initialLanguage = selectedLanguage,
            customLanguages = customLanguages,
            startDirectlyAtQuiz = assessmentMode,
            canDismiss = true,
            onDismiss = viewModel::dismissManualAssessment,
            onCompleteSetup = viewModel::completeOnboardingSetup
        )
        return
    }

    if (isProfileHydrating) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    if (!profile.onboardingCompleted) {
        OnboardingSetupScreen(
            learnerName = profile.displayName,
            initialLanguage = selectedLanguage,
            customLanguages = customLanguages,
            startDirectlyAtQuiz = false,
            canDismiss = false,
            onCompleteSetup = viewModel::completeOnboardingSetup
        )
        return
    }

    val activeLessonVal = activeLesson
    if (activeLessonVal != null) {
        LessonRunnerScreen(
            lesson = activeLessonVal,
            language = selectedLanguage,
            speechManager = speechManager,
            isOnline = isOnline,
            onCompleteLesson = { correctCount, totalCount ->
                viewModel.completeLesson(activeLessonVal, correctCount, totalCount)
            },
            onExit = { activeLesson = null }
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            val label = uiText(tab.labelMn, tab.labelEn)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag(tab.testTagName)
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
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            val label = uiText(tab.labelMn, tab.labelEn)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier
                                    .padding(vertical = 4.dp)
                                    .testTag(tab.testTagName)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    TopLearnerBar(
                        selectedLanguage = selectedLanguage,
                        totalXp = profile.totalXp,
                        streakDays = profile.streakDays,
                        isOnline = isOnline,
                        isMathSelected = showMathMode && currentTab == MainTab.LESSONS,
                        onLanguagePickerClick = { showLanguagePicker = true },
                        onToggleUiLanguage = { AppLanguagePrefs.toggle(context) }
                    )

                    when (val pState = profileState) {
                        is UiState.Loading -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                        is UiState.Error -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = pState.message,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        is UiState.Success -> {
                            when (currentTab) {
                                MainTab.LESSONS -> if (showMathMode) {
                                    MathScreen(
                                        mathProgress = langProgressMap["math"],
                                        vocabProgress = vocabProgressMap,
                                        onCompleteMathStage = viewModel::completeMathStage,
                                        onRecordFormulaReview = viewModel::recordMathFormulaReview,
                                        onBackToLanguages = { showMathMode = false },
                                        onOpenLanguagePicker = { showLanguagePicker = true }
                                    )
                                } else {
                                    LessonPathScreen(
                                        selectedLanguage = selectedLanguage,
                                        customLanguages = customLanguages,
                                        lessonsState = courseLessonsState,
                                        profile = profile,
                                        languageProgress = langProgressMap[selectedLanguage.code],
                                        languageProgressMap = langProgressMap,
                                        isOnline = isOnline,
                                        isCourseOfflineReady = isSelectedCourseOfflineReady,
                                        isDownloadingOffline = downloadingLanguageCode == selectedLanguage.code,
                                        isAppendingCourse = isAppendingCourse,
                                        onSelectLanguage = {
                                            showMathMode = false
                                            viewModel.selectLanguage(it)
                                        },
                                        onAddCustomLanguage = {
                                            showMathMode = false
                                            viewModel.addAndSelectCustomLanguage(it)
                                        },
                                        onOpenLanguagePicker = { showLanguagePicker = true },
                                        onStartLesson = { lesson -> activeLesson = lesson },
                                        onRetryGenerateCourse = viewModel::retryOrRegenerateCourse,
                                        onGenerateMoreContent = viewModel::generateMoreCourseContent,
                                        onDownloadForOffline = { viewModel.downloadLanguageForOffline(selectedLanguage) },
                                        onOpenFlashcards = { currentTab = MainTab.FLASHCARDS },
                                        onOpenTutor = { currentTab = MainTab.TUTOR },
                                        onOpenLevelAssessment = { viewModel.openLanguageAndLevelAssessment(startAtQuiz = true) },
                                        onOpenMath = { showMathMode = true }
                                    )
                                }
                                MainTab.FLASHCARDS -> FlashcardsScreen(
                                    selectedLanguage = selectedLanguage,
                                    flashcardsState = courseFlashcardsState,
                                    vocabProgress = vocabProgressMap,
                                    speechManager = speechManager,
                                    isOnline = isOnline,
                                    isAppendingCourse = isAppendingCourse,
                                    onRecordReview = viewModel::recordFlashcardReview,
                                    onRetryGenerateCourse = { viewModel.retryOrRegenerateCourse(false) },
                                    onGenerateMoreContent = viewModel::generateMoreCourseContent
                                )
                                MainTab.TUTOR -> AiTutorScreen(
                                    selectedLanguage = selectedLanguage,
                                    messagesState = tutorMessagesState,
                                    streamingText = tutorStreamingText,
                                    isGenerating = isTutorGenerating,
                                    tutorError = tutorError,
                                    speechManager = speechManager,
                                    isOnline = isOnline,
                                    offlineNanoStatus = offlineNanoStatus,
                                    offlineNanoDownloadBytes = offlineNanoDownloadBytes,
                                    onDownloadOfflineAi = viewModel::downloadOfflineAiModel,
                                    onSendMessage = viewModel::sendTutorMessage,
                                    onClearChat = viewModel::clearTutorChat,
                                    onDismissError = viewModel::clearTutorError
                                )
                                MainTab.PROFILE -> ProfileScreen(
                                    profile = profile,
                                    userEmail = userEmail,
                                    badges = badges,
                                    selectedLanguage = selectedLanguage,
                                    customLanguages = customLanguages,
                                    languageProgressMap = langProgressMap,
                                    vocabProgressMap = vocabProgressMap,
                                    isOnline = isOnline,
                                    isOfflineGuestMode = isOfflineGuestMode,
                                    onSelectLanguage = {
                                        showMathMode = false
                                        viewModel.selectLanguage(it)
                                    },
                                    onOpenLanguagePicker = { showLanguagePicker = true },
                                    onOpenLevelAssessment = { viewModel.openLanguageAndLevelAssessment(startAtQuiz = false) },
                                    onUpdateDailyGoal = viewModel::updateDailyGoal,
                                    onSignInFromOffline = onExitOfflineMode,
                                    onSignOut = {
                                        if (isOfflineGuestMode) {
                                            onExitOfflineMode()
                                        } else {
                                            signOutUser(
                                                credentialManager = credentialManager,
                                                scope = scope
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLanguagePicker) {
        LanguagePickerBottomSheet(
            selectedLanguage = selectedLanguage,
            customLanguages = customLanguages,
            progressMap = langProgressMap,
            isOnline = isOnline,
            isMathSelected = showMathMode && currentTab == MainTab.LESSONS,
            offlineReadyCodes = downloadedOfflineCodes,
            downloadingLanguageCode = downloadingLanguageCode,
            onDownloadLanguage = viewModel::downloadLanguageForOffline,
            onSelect = {
                showMathMode = false
                viewModel.selectLanguage(it)
                currentTab = MainTab.LESSONS
            },
            onSelectMath = {
                showMathMode = true
                currentTab = MainTab.LESSONS
            },
            onAddCustomLanguage = {
                showMathMode = false
                viewModel.addAndSelectCustomLanguage(it)
                currentTab = MainTab.LESSONS
            },
            onDismiss = { showLanguagePicker = false }
        )
    }

    newlyUnlockedBadge?.let { badge ->
        BadgeUnlockedCelebrationDialog(
            badge = badge,
            onDismiss = viewModel::dismissUnlockedBadge
        )
    }
}
