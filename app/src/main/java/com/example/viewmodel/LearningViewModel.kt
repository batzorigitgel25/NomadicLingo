package com.example.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AchievementCatalog
import com.example.data.AiCourseGenerator
import com.example.data.AiTutorRepository
import com.example.data.BadgeDefinition
import com.example.data.CurriculumCatalog
import com.example.data.EvaluatedBadge
import com.example.data.LearningDataSource
import com.example.data.OfflineAiEngine
import com.example.data.OfflineNanoStatus
import com.example.data.OfflineStarterCourses
import com.example.data.OnboardingPrefs
import com.example.data.TutorStreamEvent
import com.example.data.WorldLanguagesCatalog
import com.example.firebase.FirebaseRuntime
import com.example.model.FlashcardItem
import com.example.model.LanguageProgress
import com.example.model.LessonModule
import com.example.model.ProficiencyLevel
import com.example.model.TargetLanguage
import com.example.model.TutorMessageRecord
import com.example.model.TutorScenario
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.VocabProgress
import com.example.network.NetworkMonitor
import com.example.ui.i18n.AppLanguagePrefs
import com.example.ui.i18n.AppUiLanguage
import com.example.ui.i18n.localizedName
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalCoroutinesApi::class)
class LearningViewModel(
    private val repository: LearningDataSource,
    private val aiTutorRepository: AiTutorRepository,
    private val aiCourseGenerator: AiCourseGenerator,
    private val networkMonitor: NetworkMonitor,
    private val currentUserId: String,
    initialDisplayName: String?,
    val isOfflineGuestMode: Boolean = false,
    private val appContext: Context? = null
) : ViewModel() {

    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline

    private val localHasEntry = appContext?.let { OnboardingPrefs.hasEntry(it, currentUserId) } == true
    private val localCompleted = appContext?.let { OnboardingPrefs.isCompleted(it, currentUserId) } == true
    private val localSavedLang = appContext?.takeIf { localCompleted }?.let {
        OnboardingPrefs.savedLanguageCode(it, currentUserId)
    }
    private val localSavedLevel = appContext?.takeIf { localCompleted }?.let {
        OnboardingPrefs.savedLevelCode(it, currentUserId)
    }

    private val _selectedLanguageCode = MutableStateFlow(localSavedLang ?: TargetLanguage.EN.code)

    private val _isProfileHydrating = MutableStateFlow(!isOfflineGuestMode && !localHasEntry)
    val isProfileHydrating: StateFlow<Boolean> = _isProfileHydrating.asStateFlow()

    private val _manualAssessmentMode = MutableStateFlow<Boolean?>(null)
    val manualAssessmentMode: StateFlow<Boolean?> = _manualAssessmentMode.asStateFlow()

    private val _optimisticOnboardingDone = MutableStateFlow(localCompleted)
    private val _optimisticLevelCode = MutableStateFlow(localSavedLevel)

    private val _tutorStreamingText = MutableStateFlow<String?>(null)
    val tutorStreamingText: StateFlow<String?> = _tutorStreamingText.asStateFlow()

    private val _isTutorGenerating = MutableStateFlow(false)
    val isTutorGenerating: StateFlow<Boolean> = _isTutorGenerating.asStateFlow()

    private val _tutorError = MutableStateFlow<String?>(null)
    val tutorError: StateFlow<String?> = _tutorError.asStateFlow()

    private val _actionFeedback = MutableStateFlow<String?>(null)
    val actionFeedback: StateFlow<String?> = _actionFeedback.asStateFlow()

    private val _courseLessonsState = MutableStateFlow<UiState<List<LessonModule>>>(
        UiState.Success(CurriculumCatalog.lessonsForLanguage(localSavedLang ?: TargetLanguage.EN.code))
    )
    val courseLessonsState: StateFlow<UiState<List<LessonModule>>> = _courseLessonsState.asStateFlow()

    private val _courseFlashcardsState = MutableStateFlow<UiState<List<FlashcardItem>>>(
        UiState.Success(CurriculumCatalog.flashcardsForLanguage(localSavedLang ?: TargetLanguage.EN.code))
    )
    val courseFlashcardsState: StateFlow<UiState<List<FlashcardItem>>> =
        _courseFlashcardsState.asStateFlow()

    private val _isAppendingCourse = MutableStateFlow(false)
    val isAppendingCourse: StateFlow<Boolean> = _isAppendingCourse.asStateFlow()

    private val _downloadedOfflineCodes = MutableStateFlow<Set<String>>(emptySet())
    val downloadedOfflineCodes: StateFlow<Set<String>> = _downloadedOfflineCodes.asStateFlow()

    private val _downloadingLanguageCode = MutableStateFlow<String?>(null)
    val downloadingLanguageCode: StateFlow<String?> = _downloadingLanguageCode.asStateFlow()

    private val _isSelectedCourseOfflineReady = MutableStateFlow(true)
    val isSelectedCourseOfflineReady: StateFlow<Boolean> = _isSelectedCourseOfflineReady.asStateFlow()

    private val offlineAiEngine = OfflineAiEngine(
        context = appContext,
        aiCourseGenerator = aiCourseGenerator
    )
    val offlineNanoStatus: StateFlow<OfflineNanoStatus> = offlineAiEngine.nanoStatus
    val offlineNanoDownloadBytes: StateFlow<Long?> = offlineAiEngine.nanoDownloadBytes

    private var hasSyncedInitialLanguage = false
    private var courseLoadJob: Job? = null
    private var hasUserActionThisSession = false
    private val badgePrefs = appContext?.getSharedPreferences("nomadiclingo_badges", Context.MODE_PRIVATE)
    private val seenBadgeIds: MutableSet<String> = badgePrefs
        ?.getStringSet("seen_badges_$currentUserId", emptySet())
        ?.toMutableSet()
        ?: mutableSetOf()
    private val _unlockedBadgeQueue = MutableStateFlow<List<BadgeDefinition>>(emptyList())
    val newlyUnlockedBadge: StateFlow<BadgeDefinition?> = _unlockedBadgeQueue
        .map { it.firstOrNull() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = null
        )

    val customLanguages: StateFlow<List<TargetLanguage>> =
        repository.observeCustomLanguages(currentUserId)
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "Error observing custom languages", firestoreError ?: error)
                emit(emptyList())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = emptyList()
            )

    val selectedLanguage: StateFlow<TargetLanguage> =
        combine(_selectedLanguageCode, customLanguages) { code, customList ->
            WorldLanguagesCatalog.findByCode(code, customList)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = TargetLanguage.EN
        )

    private val initialProfileFallback: UserProfile = run {
        val defaultName = if (isOfflineGuestMode) {
            AppLanguagePrefs.pick("Зочин суралцагч", "Guest Learner")
        } else {
            AppLanguagePrefs.pick("Суралцагч", "Learner")
        }
        UserProfile(
            userId = currentUserId,
            displayName = initialDisplayName?.ifBlank { defaultName } ?: defaultName,
            selectedLanguageCode = localSavedLang ?: TargetLanguage.EN.code,
            proficiencyLevel = localSavedLevel ?: ProficiencyLevel.A1.code,
            onboardingCompleted = localCompleted
        )
    }

    val profileState: StateFlow<UiState<UserProfile>> =
        combine(
            repository.observeUserProfile(currentUserId),
            _optimisticOnboardingDone,
            _optimisticLevelCode
        ) { profile, optDone, optLevel ->
            _isProfileHydrating.value = false
            val base = profile ?: initialProfileFallback.copy(
                selectedLanguageCode = _selectedLanguageCode.value
            )
            if (!hasSyncedInitialLanguage && profile != null) {
                val remoteLang = profile.selectedLanguageCode.ifBlank { TargetLanguage.EN.code }
                _selectedLanguageCode.value = remoteLang
                hasSyncedInitialLanguage = true
                if (profile.onboardingCompleted) {
                    appContext?.let {
                        OnboardingPrefs.markCompleted(
                            it,
                            currentUserId,
                            remoteLang,
                            profile.proficiencyLevel
                        )
                    }
                }
            }
            val resolved = base.copy(
                selectedLanguageCode = _selectedLanguageCode.value.ifBlank { base.selectedLanguageCode },
                proficiencyLevel = optLevel ?: base.proficiencyLevel,
                onboardingCompleted = base.onboardingCompleted || optDone
            )
            UiState.Success(resolved)
        }
            .catch { error ->
                _isProfileHydrating.value = false
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing profile", rootError)
                emit(UiState.Success(initialProfileFallback))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Success(initialProfileFallback)
            )

    val languageProgressState: StateFlow<UiState<Map<String, LanguageProgress>>> =
        repository.observeLanguageProgress(currentUserId)
            .map<Map<String, LanguageProgress>, UiState<Map<String, LanguageProgress>>> {
                UiState.Success(it)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing language progress", rootError)
                emit(UiState.Success(emptyMap()))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Success(emptyMap())
            )

    val vocabProgressState: StateFlow<UiState<Map<String, VocabProgress>>> =
        repository.observeVocabProgress(currentUserId)
            .map<Map<String, VocabProgress>, UiState<Map<String, VocabProgress>>> {
                UiState.Success(it)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing vocab progress", rootError)
                emit(UiState.Success(emptyMap()))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Success(emptyMap())
            )

    val tutorMessagesState: StateFlow<UiState<List<TutorMessageRecord>>> =
        _selectedLanguageCode
            .flatMapLatest { langCode ->
                repository.observeTutorMessages(currentUserId, langCode)
                    .map<List<TutorMessageRecord>, UiState<List<TutorMessageRecord>>> {
                        UiState.Success(it)
                    }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        Log.w(TAG, "Error observing tutor messages", rootError)
                        emit(UiState.Success(emptyList()))
                    }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Success(emptyList())
            )

    val badgesState: StateFlow<List<EvaluatedBadge>> =
        combine(
            profileState,
            languageProgressState,
            vocabProgressState
        ) { pState, langState, vocabState ->
            val profile = (pState as? UiState.Success)?.data ?: initialProfileFallback
            val langMap = (langState as? UiState.Success)?.data ?: emptyMap()
            val vocabMap = (vocabState as? UiState.Success)?.data ?: emptyMap()
            AchievementCatalog.evaluateAll(profile, langMap, vocabMap)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = AchievementCatalog.evaluateAll(
                initialProfileFallback,
                emptyMap(),
                emptyMap()
            )
        )

    init {
        viewModelScope.launch {
            if (_isProfileHydrating.value) {
                delay(1_200L)
                _isProfileHydrating.value = false
            }
        }
        viewModelScope.launch {
            val result = repository.ensureUserProfile(currentUserId, initialDisplayName)
            result.onFailure { e ->
                if (networkMonitor.isCurrentlyOnline()) {
                    _actionFeedback.value = e.localizedMessage
                        ?: AppLanguagePrefs.pick("Профайл үүсгэхэд алдаа гарлаа.", "Failed to create profile.")
                }
            }
        }
        viewModelScope.launch {
            offlineAiEngine.refreshNanoStatus()
        }
        viewModelScope.launch {
            combine(selectedLanguage, AppLanguagePrefs.current) { lang, uiLang ->
                lang to uiLang
            }.collect { (lang, uiLang) ->
                refreshOfflineCatalogStatus(uiLang)
                loadCourseForLanguage(lang, uiLang, forceRegenerate = false)
            }
        }
        viewModelScope.launch {
            badgesState.collect { evaluated ->
                val unlockedNow = evaluated.filter { it.isUnlocked }.map { it.definition }
                if (!hasUserActionThisSession) {
                    val added = seenBadgeIds.addAll(unlockedNow.map { it.id })
                    if (added) persistSeenBadges()
                } else {
                    val fresh = AchievementCatalog.newlyUnlockedBadges(seenBadgeIds, evaluated)
                    if (fresh.isNotEmpty()) {
                        seenBadgeIds.addAll(fresh.map { it.id })
                        persistSeenBadges()
                        _unlockedBadgeQueue.value = (_unlockedBadgeQueue.value + fresh).distinctBy { it.id }
                    }
                }
            }
        }
    }

    private fun persistSeenBadges() {
        badgePrefs?.edit()?.putStringSet("seen_badges_$currentUserId", seenBadgeIds.toSet())?.apply()
    }

    fun dismissUnlockedBadge() {
        val current = _unlockedBadgeQueue.value
        if (current.isNotEmpty()) {
            _unlockedBadgeQueue.value = current.drop(1)
        }
    }

    fun openLanguageAndLevelAssessment(startAtQuiz: Boolean = false) {
        _manualAssessmentMode.value = startAtQuiz
    }

    fun dismissManualAssessment() {
        _manualAssessmentMode.value = null
    }

    fun completeOnboardingSetup(
        language: TargetLanguage,
        level: ProficiencyLevel,
        bonusXp: Long
    ) {
        val uiLang = AppLanguagePrefs.current.value
        val isEn = uiLang == AppUiLanguage.EN
        _selectedLanguageCode.value = language.code
        hasSyncedInitialLanguage = true
        _optimisticLevelCode.value = level.code
        _optimisticOnboardingDone.value = true
        _manualAssessmentMode.value = null
        _tutorError.value = null

        appContext?.let {
            OnboardingPrefs.markCompleted(it, currentUserId, language.code, level.code)
        }

        viewModelScope.launch {
            if (language.isCustom) {
                repository.addCustomLanguage(currentUserId, language)
            }
            repository.completeOnboardingAssessment(
                userId = currentUserId,
                languageCode = language.code,
                proficiencyLevel = level.code,
                bonusXp = bonusXp
            ).onSuccess {
                val langTitle = language.localizedName(uiLang)
                _actionFeedback.value = if (isEn) {
                    "${language.flagEmoji} $langTitle • ${level.localizedTitle(true)} ready!"
                } else {
                    "${language.flagEmoji} $langTitle • ${level.localizedTitle(false)} тохируулагдлаа!"
                }
            }.onFailure { e ->
                if (networkMonitor.isCurrentlyOnline()) {
                    _actionFeedback.value = e.localizedMessage
                        ?: AppLanguagePrefs.pick("Тохиргоо хадгалахад алдаа гарлаа.", "Failed to save setup.")
                }
            }
        }
    }

    private suspend fun refreshOfflineCatalogStatus(uiLang: AppUiLanguage = AppLanguagePrefs.current.value) {
        val codes = withContext(Dispatchers.IO) {
            val builtIn = if (uiLang == AppUiLanguage.MN) {
                CurriculumCatalog.prebuiltLanguageCodes()
            } else {
                emptySet()
            }
            val starter = OfflineStarterCourses.starterSupportedCodes()
            val cached = aiCourseGenerator.cachedLanguageCodes(uiLang)
            builtIn + starter + cached
        }
        _downloadedOfflineCodes.value = codes
    }

    private fun loadCourseForLanguage(
        language: TargetLanguage,
        uiLang: AppUiLanguage,
        forceRegenerate: Boolean
    ) {
        courseLoadJob?.cancel()

        if (uiLang == AppUiLanguage.MN &&
            CurriculumCatalog.hasPrebuiltContent(language.code) &&
            !forceRegenerate
        ) {
            val baseLessons = CurriculumCatalog.lessonsForLanguage(language.code)
            val baseFlashcards = CurriculumCatalog.flashcardsForLanguage(language.code)
            _courseLessonsState.value = UiState.Success(baseLessons)
            _courseFlashcardsState.value = UiState.Success(baseFlashcards)
            _isSelectedCourseOfflineReady.value = true
            courseLoadJob = viewModelScope.launch {
                val extra = aiCourseGenerator.loadCachedExtraPack(
                    languageCode = language.code,
                    uiLang = uiLang,
                    lessonOffset = baseLessons.size,
                    flashcardOffset = baseFlashcards.size
                )
                if (extra != null) {
                    _courseLessonsState.value = UiState.Success(baseLessons + extra.lessons)
                    _courseFlashcardsState.value = UiState.Success(baseFlashcards + extra.flashcards)
                }
            }
            return
        }

        courseLoadJob = viewModelScope.launch {
            if (!forceRegenerate) {
                val cached = aiCourseGenerator.loadCachedCourse(language.code, uiLang)
                if (cached != null && cached.lessons.isNotEmpty() && cached.flashcards.isNotEmpty()) {
                    val extra = aiCourseGenerator.loadCachedExtraPack(
                        languageCode = language.code,
                        uiLang = uiLang,
                        lessonOffset = cached.lessons.size,
                        flashcardOffset = cached.flashcards.size
                    )
                    _courseLessonsState.value = UiState.Success(cached.lessons + (extra?.lessons ?: emptyList()))
                    _courseFlashcardsState.value = UiState.Success(cached.flashcards + (extra?.flashcards ?: emptyList()))
                    _isSelectedCourseOfflineReady.value = true
                    return@launch
                }

                // Load bundled starter course instantaneously without waiting up to 25-60s on network/AI.
                val starter = OfflineStarterCourses.getStarterCourse(language.code, uiLang)
                if (starter != null) {
                    val extra = aiCourseGenerator.loadCachedExtraPack(
                        languageCode = language.code,
                        uiLang = uiLang,
                        lessonOffset = starter.lessons.size,
                        flashcardOffset = starter.flashcards.size
                    )
                    _courseLessonsState.value = UiState.Success(starter.lessons + (extra?.lessons ?: emptyList()))
                    _courseFlashcardsState.value = UiState.Success(starter.flashcards + (extra?.flashcards ?: emptyList()))
                    _isSelectedCourseOfflineReady.value = true
                    return@launch
                }
            }

            val firebaseReady = FirebaseRuntime.isInitialized(appContext)
            if (!networkMonitor.isCurrentlyOnline() || !firebaseReady) {
                val starter = if (!forceRegenerate) {
                    OfflineStarterCourses.getStarterCourse(language.code, uiLang)
                } else {
                    null
                }
                if (starter != null) {
                    val extra = aiCourseGenerator.loadCachedExtraPack(
                        languageCode = language.code,
                        uiLang = uiLang,
                        lessonOffset = starter.lessons.size,
                        flashcardOffset = starter.flashcards.size
                    )
                    _courseLessonsState.value = UiState.Success(starter.lessons + (extra?.lessons ?: emptyList()))
                    _courseFlashcardsState.value = UiState.Success(starter.flashcards + (extra?.flashcards ?: emptyList()))
                    _isSelectedCourseOfflineReady.value = true
                } else {
                    val name = language.localizedName(uiLang)
                    val msg = if (uiLang == AppUiLanguage.EN) {
                        "You are offline. Connect to the internet to download $name lessons, or choose an offline-ready language."
                    } else {
                        "Та офлайн байна. $name-ний AI хичээлийг татахын тулд интернетэд холбогдох эсвэл офлайн бэлэн хэлнүүдээс сонгоно уу."
                    }
                    if (forceRegenerate) {
                        _actionFeedback.value = msg
                    } else {
                        _isSelectedCourseOfflineReady.value = false
                        _courseLessonsState.value = UiState.Error(msg)
                        _courseFlashcardsState.value = UiState.Error(msg)
                    }
                }
                return@launch
            }

            _courseLessonsState.value = UiState.Loading
            _courseFlashcardsState.value = UiState.Loading

            val result = aiCourseGenerator.generateAndCacheCourse(language, uiLang)
            result.onSuccess { pack ->
                _courseLessonsState.value = UiState.Success(pack.lessons)
                _courseFlashcardsState.value = UiState.Success(pack.flashcards)
                _isSelectedCourseOfflineReady.value = true
                refreshOfflineCatalogStatus(uiLang)
                if (forceRegenerate) {
                    val name = language.localizedName(uiLang)
                    _actionFeedback.value = if (uiLang == AppUiLanguage.EN) {
                        "New AI course saved offline for $name."
                    } else {
                        "$name-ний шинэ AI хичээл офлайн хадгалагдлаа."
                    }
                }
            }.onFailure { e ->
                val starter = if (!forceRegenerate) {
                    OfflineStarterCourses.getStarterCourse(language.code, uiLang)
                } else {
                    null
                }
                if (starter != null) {
                    _courseLessonsState.value = UiState.Success(starter.lessons)
                    _courseFlashcardsState.value = UiState.Success(starter.flashcards)
                    _isSelectedCourseOfflineReady.value = true
                    _actionFeedback.value = if (uiLang == AppUiLanguage.EN) {
                        "Loaded offline starter lessons for ${language.localizedName(uiLang)}."
                    } else {
                        "${language.nameMn}-ний офлайн үндсэн хичээл ачааллаа."
                    }
                } else {
                    val name = language.localizedName(uiLang)
                    val msg = e.localizedMessage ?: if (uiLang == AppUiLanguage.EN) {
                        "Could not prepare lessons for $name."
                    } else {
                        "$name-ний хичээл бэлтгэхэд алдаа гарлаа."
                    }
                    _isSelectedCourseOfflineReady.value = false
                    _courseLessonsState.value = UiState.Error(msg)
                    _courseFlashcardsState.value = UiState.Error(msg)
                }
            }
        }
    }

    fun downloadLanguageForOffline(language: TargetLanguage) {
        val uiLang = AppLanguagePrefs.current.value
        if (_downloadingLanguageCode.value != null) return

        _downloadingLanguageCode.value = language.code
        viewModelScope.launch {
            val alreadyCached = withContext(Dispatchers.IO) {
                (uiLang == AppUiLanguage.MN && CurriculumCatalog.hasPrebuiltContent(language.code)) ||
                    aiCourseGenerator.isCourseCachedOffline(language.code, uiLang)
            }
            if (alreadyCached) {
                refreshOfflineCatalogStatus(uiLang)
                _downloadingLanguageCode.value = null
                _actionFeedback.value = if (uiLang == AppUiLanguage.EN) {
                    "${language.localizedName(uiLang)} is already saved offline."
                } else {
                    "${language.nameMn} аль хэдийн офлайн хадгалагдсан байна."
                }
                return@launch
            }

            if (!networkMonitor.isCurrentlyOnline()) {
                _downloadingLanguageCode.value = null
                _actionFeedback.value = if (uiLang == AppUiLanguage.EN) {
                    "Connect to internet to download ${language.localizedName(uiLang)} for offline study."
                } else {
                    "${language.nameMn}-ийг офлайн татахын тулд интернетэд холбогдоно уу."
                }
                return@launch
            }

            val result = aiCourseGenerator.downloadCourseForOffline(language, uiLang)
            _downloadingLanguageCode.value = null
            result.onSuccess { pack ->
                refreshOfflineCatalogStatus(uiLang)
                if (selectedLanguage.value.code == language.code) {
                    val extra = withContext(Dispatchers.IO) {
                        aiCourseGenerator.loadCachedExtraPack(
                            languageCode = language.code,
                            uiLang = uiLang,
                            lessonOffset = pack.lessons.size,
                            flashcardOffset = pack.flashcards.size
                        )
                    }
                    _courseLessonsState.value = UiState.Success(pack.lessons + (extra?.lessons ?: emptyList()))
                    _courseFlashcardsState.value = UiState.Success(pack.flashcards + (extra?.flashcards ?: emptyList()))
                    _isSelectedCourseOfflineReady.value = true
                }
                _actionFeedback.value = if (uiLang == AppUiLanguage.EN) {
                    "${language.localizedName(uiLang)} downloaded for offline study!"
                } else {
                    "${language.nameMn} офлайн горимд амжилттай татагдлаа!"
                }
            }.onFailure { e ->
                _actionFeedback.value = e.localizedMessage ?: if (uiLang == AppUiLanguage.EN) {
                    "Offline download failed."
                } else {
                    "Офлайн татахад алдаа гарлаа."
                }
            }
        }
    }

    fun retryOrRegenerateCourse(forceRegenerate: Boolean = false) {
        loadCourseForLanguage(selectedLanguage.value, AppLanguagePrefs.current.value, forceRegenerate)
    }

    fun generateMoreCourseContent() {
        if (_isAppendingCourse.value) return
        val uiLang = AppLanguagePrefs.current.value
        if (!networkMonitor.isCurrentlyOnline()) {
            _actionFeedback.value = if (uiLang == AppUiLanguage.EN) {
                "Internet is required to generate new AI levels. Downloaded lessons work offline."
            } else {
                "Шинэ AI шат нэмэхийн тулд интернет шаардлагатай. Одоо байгаа хичээлүүд офлайн ажиллана."
            }
            return
        }

        val currentLessons = (_courseLessonsState.value as? UiState.Success)?.data ?: return
        val currentFlashcards = (_courseFlashcardsState.value as? UiState.Success)?.data ?: return
        val language = selectedLanguage.value

        _isAppendingCourse.value = true
        viewModelScope.launch {
            val result = aiCourseGenerator.generateAndAppendExtraPack(
                language = language,
                existingLessons = currentLessons,
                existingFlashcards = currentFlashcards,
                uiLang = uiLang
            )
            _isAppendingCourse.value = false
            result.onSuccess { newPack ->
                _courseLessonsState.value = UiState.Success(currentLessons + newPack.lessons)
                _courseFlashcardsState.value = UiState.Success(currentFlashcards + newPack.flashcards)
                refreshOfflineCatalogStatus(uiLang)
                _actionFeedback.value = if (uiLang == AppUiLanguage.EN) {
                    "Added ${newPack.lessons.size} new lessons and ${newPack.flashcards.size} flashcards!"
                } else {
                    "${newPack.lessons.size} шинэ хичээл ба ${newPack.flashcards.size} флаш карт нэмэгдлээ!"
                }
            }.onFailure { e ->
                _actionFeedback.value = e.localizedMessage ?: if (uiLang == AppUiLanguage.EN) {
                    "Could not generate next level."
                } else {
                    "Дараагийн шатны хичээл үүсгэхэд алдаа гарлаа."
                }
            }
        }
    }

    fun selectLanguage(language: TargetLanguage) {
        _selectedLanguageCode.value = language.code
        hasSyncedInitialLanguage = true
        _tutorError.value = null
        viewModelScope.launch {
            repository.selectLanguage(currentUserId, language.code).onFailure { e ->
                if (networkMonitor.isCurrentlyOnline()) {
                    _actionFeedback.value = e.localizedMessage
                        ?: AppLanguagePrefs.pick("Хэл солиход алдаа гарлаа.", "Failed to switch language.")
                }
            }
        }
    }

    fun addAndSelectCustomLanguage(rawName: String) {
        val trimmed = rawName.trim()
        if (trimmed.isEmpty()) return
        val newLang = WorldLanguagesCatalog.buildCustomLanguage(trimmed)
        _selectedLanguageCode.value = newLang.code
        hasSyncedInitialLanguage = true
        _tutorError.value = null

        viewModelScope.launch {
            repository.addCustomLanguage(currentUserId, newLang)
                .onSuccess {
                    repository.selectLanguage(currentUserId, newLang.code)
                    _actionFeedback.value = AppLanguagePrefs.pick(
                        "\"${newLang.nameMn}\" хэл нэмэгдлээ!",
                        "Added \"${newLang.nameMn}\"!"
                    )
                }
                .onFailure { e ->
                    _actionFeedback.value = e.localizedMessage
                        ?: AppLanguagePrefs.pick("Шинэ хэл нэмэхэд алдаа гарлаа.", "Could not add custom language.")
                }
        }
    }

    fun completeLesson(lesson: LessonModule, correctCount: Int, totalCount: Int) {
        hasUserActionThisSession = true
        val ratio = if (totalCount > 0) correctCount.toFloat() / totalCount.toFloat() else 1f
        val earnedXp = (lesson.xpReward * ratio.coerceAtLeast(0.4f)).toLong().coerceAtLeast(10L)
        val online = networkMonitor.isCurrentlyOnline()
        viewModelScope.launch {
            repository.completeLesson(
                userId = currentUserId,
                languageCode = lesson.languageCode,
                lessonId = lesson.id,
                earnedXp = earnedXp
            ).onSuccess {
                _actionFeedback.value = if (online && !isOfflineGuestMode) {
                    AppLanguagePrefs.pick(
                        "Баяр хүргэе! +$earnedXp XP оноо авлаа.",
                        "Congratulations! Earned +$earnedXp XP."
                    )
                } else {
                    AppLanguagePrefs.pick(
                        "Баяр хүргэе! +$earnedXp XP офлайн хадгалагдлаа.",
                        "Congratulations! +$earnedXp XP saved offline."
                    )
                }
            }.onFailure { e ->
                _actionFeedback.value = e.localizedMessage
                    ?: AppLanguagePrefs.pick("Ахиц хадгалахад алдаа гарлаа.", "Failed to save progress.")
            }
        }
    }

    fun recordFlashcardReview(card: FlashcardItem, mastered: Boolean) {
        hasUserActionThisSession = true
        viewModelScope.launch {
            repository.recordFlashcardReview(
                userId = currentUserId,
                languageCode = card.languageCode,
                cardId = card.id,
                mastered = mastered
            ).onSuccess {
                if (mastered) {
                    _actionFeedback.value = AppLanguagePrefs.pick(
                        "\"${card.targetWord}\" үгийг цээжиллээ (+5 XP)",
                        "Mastered \"${card.targetWord}\" (+5 XP)"
                    )
                }
            }.onFailure { e ->
                _actionFeedback.value = e.localizedMessage
                    ?: AppLanguagePrefs.pick("Үгийн ахиц хадгалахад алдаа гарлаа.", "Failed to save card progress.")
            }
        }
    }

    fun completeMathStage(stageId: String, correctCount: Int, totalCount: Int, baseXp: Long) {
        val ratio = if (totalCount > 0) correctCount.toFloat() / totalCount.toFloat() else 1f
        val earnedXp = (baseXp * ratio.coerceAtLeast(0.4f)).toLong().coerceAtLeast(10L)
        val online = networkMonitor.isCurrentlyOnline()
        viewModelScope.launch {
            repository.completeLesson(
                userId = currentUserId,
                languageCode = "math",
                lessonId = stageId,
                earnedXp = earnedXp
            ).onSuccess {
                _actionFeedback.value = if (online && !isOfflineGuestMode) {
                    AppLanguagePrefs.pick(
                        "Математикийн дасгал амжилттай! +$earnedXp XP авлаа.",
                        "Math practice complete! Earned +$earnedXp XP."
                    )
                } else {
                    AppLanguagePrefs.pick(
                        "Математикийн дасгал амжилттай! +$earnedXp XP офлайн хадгалагдлаа.",
                        "Math practice complete! +$earnedXp XP saved offline."
                    )
                }
            }.onFailure { e ->
                _actionFeedback.value = e.localizedMessage
                    ?: AppLanguagePrefs.pick("Математикийн ахиц хадгалахад алдаа гарлаа.", "Failed to save math progress.")
            }
        }
    }

    fun recordMathFormulaReview(cardId: String, mastered: Boolean) {
        viewModelScope.launch {
            repository.recordFlashcardReview(
                userId = currentUserId,
                languageCode = "math",
                cardId = cardId,
                mastered = mastered
            ).onSuccess {
                if (mastered) {
                    _actionFeedback.value = AppLanguagePrefs.pick(
                        "Томьёог цээжиллээ (+5 XP)",
                        "Formula mastered (+5 XP)"
                    )
                }
            }.onFailure { e ->
                _actionFeedback.value = e.localizedMessage
                    ?: AppLanguagePrefs.pick("Томьёоны ахиц хадгалахад алдаа гарлаа.", "Failed to save formula progress.")
            }
        }
    }

    fun downloadOfflineAiModel() {
        val uiLang = AppLanguagePrefs.current.value
        if (!networkMonitor.isCurrentlyOnline()) {
            _actionFeedback.value = if (uiLang == AppUiLanguage.EN) {
                "Connect to the internet once to download on-device Gemini Nano."
            } else {
                "Төхөөрөмжийн Gemini Nano загварыг татахын тулд нэг удаа интернетэд холбогдоно уу."
            }
            return
        }

        viewModelScope.launch {
            offlineAiEngine.downloadGeminiNano()
                .onSuccess {
                    _actionFeedback.value = if (uiLang == AppUiLanguage.EN) {
                        "On-device Gemini Nano is ready for offline AI Tutor!"
                    } else {
                        "Төхөөрөмжийн Gemini Nano амжилттай татагдлаа! Офлайн AI бэлэн."
                    }
                }
                .onFailure { e ->
                    _actionFeedback.value = e.localizedMessage ?: if (uiLang == AppUiLanguage.EN) {
                        "Could not download Gemini Nano right now."
                    } else {
                        "Gemini Nano татахад алдаа гарлаа."
                    }
                }
        }
    }

    fun sendTutorMessage(scenario: TutorScenario, rawMessage: String) {
        val trimmed = rawMessage.trim()
        if (trimmed.isEmpty() || _isTutorGenerating.value) return

        val uiLang = AppLanguagePrefs.current.value
        val online = networkMonitor.isCurrentlyOnline()
        val language = selectedLanguage.value
        val currentHistory = (tutorMessagesState.value as? UiState.Success)?.data ?: emptyList()

        _isTutorGenerating.value = true
        _tutorError.value = null
        _tutorStreamingText.value = ""

        viewModelScope.launch {
            val saveUserResult = repository.saveTutorMessage(
                userId = currentUserId,
                languageCode = language.code,
                topicId = scenario.id,
                role = "user",
                text = trimmed
            )
            if (saveUserResult.isFailure) {
                _isTutorGenerating.value = false
                _tutorStreamingText.value = null
                _tutorError.value = saveUserResult.exceptionOrNull()?.localizedMessage
                    ?: AppLanguagePrefs.pick("Зурвас хадгалахад алдаа гарлаа.", "Failed to save message.")
                return@launch
            }

            val useCloudAi = online && FirebaseRuntime.isInitialized(appContext)
            val streamFlow = if (useCloudAi) {
                aiTutorRepository.streamReply(
                    language = language,
                    scenario = scenario,
                    history = currentHistory,
                    userMessage = trimmed,
                    uiLang = uiLang
                )
            } else {
                offlineAiEngine.streamOfflineReply(
                    language = language,
                    scenario = scenario,
                    history = currentHistory,
                    userMessage = trimmed,
                    uiLang = uiLang
                )
            }

            streamFlow.collect { event ->
                when (event) {
                    is TutorStreamEvent.Streaming -> {
                        _tutorStreamingText.value = event.partialText
                    }
                    is TutorStreamEvent.Completed -> {
                        _tutorStreamingText.value = null
                        _isTutorGenerating.value = false
                        repository.saveTutorMessage(
                            userId = currentUserId,
                            languageCode = language.code,
                            topicId = scenario.id,
                            role = "model",
                            text = event.fullText
                        ).onFailure { e ->
                            _tutorError.value = e.localizedMessage
                                ?: AppLanguagePrefs.pick("AI хариу хадгалахад алдаа гарлаа.", "Failed to save AI reply.")
                        }
                    }
                    is TutorStreamEvent.Error -> {
                        _tutorStreamingText.value = null
                        _isTutorGenerating.value = false
                        _tutorError.value = event.message
                    }
                }
            }
        }
    }

    fun clearTutorChat() {
        val langCode = selectedLanguage.value.code
        viewModelScope.launch {
            repository.clearTutorMessages(currentUserId, langCode).onSuccess {
                _actionFeedback.value = AppLanguagePrefs.pick(
                    "Ярианы түүх цэвэрлэгдлээ.",
                    "Chat history cleared."
                )
            }.onFailure { e ->
                _actionFeedback.value = e.localizedMessage
                    ?: AppLanguagePrefs.pick("Түүх цэвэрлэхэд алдаа гарлаа.", "Failed to clear chat.")
            }
        }
    }

    fun updateDailyGoal(goalXp: Long) {
        viewModelScope.launch {
            repository.updateDailyGoal(currentUserId, goalXp).onSuccess {
                _actionFeedback.value = AppLanguagePrefs.pick(
                    "Өдрийн зорилго $goalXp XP болж шинэчлэгдлээ.",
                    "Daily goal updated to $goalXp XP."
                )
            }.onFailure { e ->
                _actionFeedback.value = e.localizedMessage
                    ?: AppLanguagePrefs.pick("Зорилго хадгалахад алдаа гарлаа.", "Failed to update goal.")
            }
        }
    }

    fun clearActionFeedback() {
        _actionFeedback.value = null
    }

    fun clearTutorError() {
        _tutorError.value = null
    }

    override fun onCleared() {
        offlineAiEngine.close()
        super.onCleared()
    }

    private companion object {
        const val TAG = "LearningVM"
    }
}
