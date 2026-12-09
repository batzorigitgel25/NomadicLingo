package com.example.data

import android.content.Context
import android.util.Log
import com.example.model.LanguageProgress
import com.example.model.ProficiencyLevel
import com.example.model.TargetLanguage
import com.example.model.TutorMessageRecord
import com.example.model.UserProfile
import com.example.model.VocabProgress
import com.example.ui.i18n.AppLanguagePrefs
import com.google.firebase.Timestamp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Purely device-local repository used when the user enters Offline Mode without signing in.
 * Never accesses Firebase Firestore or anonymous auth.
 */
class LocalOfflineRepository(context: Context) : LearningDataSource {
    private val stateFile = File(context.applicationContext.filesDir, "offline_learner_state_v1.json")
    private val mutex = Mutex()
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile
    private var loadedFromDisk = false

    private val _profile = MutableStateFlow<UserProfile?>(null)
    private val _customLanguages = MutableStateFlow<List<TargetLanguage>>(emptyList())
    private val _languageProgress = MutableStateFlow<Map<String, LanguageProgress>>(emptyMap())
    private val _vocabProgress = MutableStateFlow<Map<String, VocabProgress>>(emptyMap())
    private val _tutorMessages = MutableStateFlow<List<TutorMessageRecord>>(emptyList())

    init {
        ioScope.launch {
            mutex.withLock {
                if (!loadedFromDisk) {
                    loadFromDisk()
                    loadedFromDisk = true
                }
            }
        }
    }

    private fun ensureLoadedLocked() {
        if (!loadedFromDisk) {
            loadFromDisk()
            loadedFromDisk = true
        }
    }

    override fun observeUserProfile(userId: String): Flow<UserProfile?> = _profile

    override fun observeCustomLanguages(userId: String): Flow<List<TargetLanguage>> = _customLanguages

    override fun observeLanguageProgress(userId: String): Flow<Map<String, LanguageProgress>> =
        _languageProgress

    override fun observeVocabProgress(userId: String): Flow<Map<String, VocabProgress>> =
        _vocabProgress

    override fun observeTutorMessages(
        userId: String,
        languageCode: String
    ): Flow<List<TutorMessageRecord>> = _tutorMessages.map { list ->
        list.filter { it.languageCode == languageCode }
    }

    override suspend fun ensureUserProfile(userId: String, displayName: String?): Result<Unit> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                ensureLoadedLocked()
                if (_profile.value == null) {
                    val defaultName = displayName?.trim()?.take(80)?.ifBlank { null }
                        ?: AppLanguagePrefs.pick("Офлайн суралцагч", "Offline Learner")
                    _profile.value = UserProfile(
                        id = userId,
                        userId = userId,
                        displayName = defaultName,
                        selectedLanguageCode = TargetLanguage.EN.code,
                        proficiencyLevel = ProficiencyLevel.A1.code,
                        onboardingCompleted = false,
                        totalXp = 0L,
                        streakDays = 0L,
                        lastPracticeDate = "",
                        dailyGoalXp = 50L
                    )
                    persistToDisk()
                }
            }
            Result.success(Unit)
        }

    override suspend fun completeOnboardingAssessment(
        userId: String,
        languageCode: String,
        proficiencyLevel: String,
        bonusXp: Long
    ): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            ensureLoadedLocked()
            val safeLevel = ProficiencyLevel.fromCode(proficiencyLevel).code
            val safeBonus = bonusXp.coerceIn(0L, 50L)
            val current = _profile.value ?: UserProfile(
                id = userId,
                userId = userId,
                displayName = AppLanguagePrefs.pick("Офлайн суралцагч", "Offline Learner")
            )
            _profile.value = current.copy(
                selectedLanguageCode = languageCode,
                proficiencyLevel = safeLevel,
                onboardingCompleted = true,
                totalXp = current.totalXp + safeBonus
            )
            persistToDisk()
        }
        Result.success(Unit)
    }

    override suspend fun addCustomLanguage(userId: String, language: TargetLanguage): Result<Unit> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                ensureLoadedLocked()
                val updated = (_customLanguages.value.filterNot { it.code == language.code } +
                    language.copy(isCustom = true, isPrebuilt = false))
                _customLanguages.value = updated
                persistToDisk()
            }
            Result.success(Unit)
        }

    override suspend fun selectLanguage(userId: String, languageCode: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                ensureLoadedLocked()
                val current = _profile.value ?: UserProfile(
                    id = userId,
                    userId = userId,
                    displayName = AppLanguagePrefs.pick("Офлайн суралцагч", "Offline Learner")
                )
                _profile.value = current.copy(selectedLanguageCode = languageCode)
                persistToDisk()
            }
            Result.success(Unit)
        }

    override suspend fun updateDailyGoal(userId: String, dailyGoalXp: Long): Result<Unit> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                ensureLoadedLocked()
                val clamped = dailyGoalXp.coerceIn(10L, 1_000_000L)
                val current = _profile.value ?: UserProfile(
                    id = userId,
                    userId = userId,
                    displayName = AppLanguagePrefs.pick("Офлайн суралцагч", "Offline Learner")
                )
                _profile.value = current.copy(dailyGoalXp = clamped)
                persistToDisk()
            }
            Result.success(Unit)
        }

    override suspend fun completeLesson(
        userId: String,
        languageCode: String,
        lessonId: String,
        earnedXp: Long
    ): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            ensureLoadedLocked()
            val safeXp = earnedXp.coerceAtLeast(5L)
            val current = _profile.value ?: UserProfile(
                id = userId,
                userId = userId,
                displayName = AppLanguagePrefs.pick("Офлайн суралцагч", "Offline Learner")
            )
            val today = todayDateString()
            val yesterday = yesterdayDateString()
            val newStreak = when (current.lastPracticeDate) {
                today -> if (current.streakDays == 0L) 1L else current.streakDays
                yesterday -> current.streakDays + 1L
                else -> 1L
            }
            _profile.value = current.copy(
                totalXp = current.totalXp + safeXp,
                streakDays = newStreak,
                lastPracticeDate = today
            )

            val langMap = _languageProgress.value.toMutableMap()
            val existing = langMap[languageCode]
            val updatedIds = ((existing?.completedLessonIds ?: emptyList()) + lessonId).distinct()
            langMap[languageCode] = LanguageProgress(
                id = languageCode,
                userId = userId,
                languageCode = languageCode,
                xp = (existing?.xp ?: 0L) + safeXp,
                completedLessonIds = updatedIds,
                lessonsCompletedCount = updatedIds.size.toLong()
            )
            _languageProgress.value = langMap
            persistToDisk()
        }
        Result.success(Unit)
    }

    override suspend fun recordFlashcardReview(
        userId: String,
        languageCode: String,
        cardId: String,
        mastered: Boolean
    ): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            ensureLoadedLocked()
            val mastery = if (mastered) "mastered" else "learning"
            val vocabMap = _vocabProgress.value.toMutableMap()
            val existing = vocabMap[cardId]
            vocabMap[cardId] = VocabProgress(
                id = cardId,
                userId = userId,
                languageCode = languageCode,
                mastery = mastery,
                reviewCount = (existing?.reviewCount ?: 0L) + 1L
            )
            _vocabProgress.value = vocabMap

            if (mastered) {
                val current = _profile.value ?: UserProfile(
                    id = userId,
                    userId = userId,
                    displayName = AppLanguagePrefs.pick("Офлайн суралцагч", "Offline Learner")
                )
                _profile.value = current.copy(totalXp = current.totalXp + 5L)
            }
            persistToDisk()
        }
        Result.success(Unit)
    }

    override suspend fun saveTutorMessage(
        userId: String,
        languageCode: String,
        topicId: String,
        role: String,
        text: String
    ): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            ensureLoadedLocked()
            val record = TutorMessageRecord(
                id = UUID.randomUUID().toString(),
                userId = userId,
                languageCode = languageCode,
                topicId = topicId,
                role = if (role == "model") "model" else "user",
                text = text.trim().take(4000).ifBlank { "..." },
                createdAt = Timestamp.now()
            )
            _tutorMessages.value = _tutorMessages.value + record
            persistToDisk()
        }
        Result.success(Unit)
    }

    override suspend fun clearTutorMessages(userId: String, languageCode: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                ensureLoadedLocked()
                _tutorMessages.value = _tutorMessages.value.filterNot { it.languageCode == languageCode }
                persistToDisk()
            }
            Result.success(Unit)
        }

    private fun loadFromDisk() {
        if (!stateFile.exists()) return
        try {
            val root = JSONObject(stateFile.readText())
            root.optJSONObject("profile")?.let { p ->
                _profile.value = UserProfile(
                    id = p.optString("userId", OFFLINE_USER_ID),
                    userId = p.optString("userId", OFFLINE_USER_ID),
                    displayName = p.optString("displayName", "Офлайн суралцагч"),
                    selectedLanguageCode = p.optString("selectedLanguageCode", TargetLanguage.EN.code),
                    proficiencyLevel = p.optString("proficiencyLevel", ProficiencyLevel.A1.code),
                    onboardingCompleted = p.optBoolean("onboardingCompleted", false),
                    totalXp = p.optLong("totalXp", 0L),
                    streakDays = p.optLong("streakDays", 0L),
                    lastPracticeDate = p.optString("lastPracticeDate", ""),
                    dailyGoalXp = p.optLong("dailyGoalXp", 50L)
                )
            }

            val customArr = root.optJSONArray("customLanguages") ?: JSONArray()
            val customs = mutableListOf<TargetLanguage>()
            for (i in 0 until customArr.length()) {
                val obj = customArr.getJSONObject(i)
                customs.add(
                    TargetLanguage(
                        code = obj.optString("code"),
                        nameMn = obj.optString("nameMn"),
                        nativeName = obj.optString("nativeName"),
                        flagEmoji = obj.optString("flagEmoji", "🌍"),
                        localeTag = obj.optString("localeTag", "en-US"),
                        regionMn = obj.optString("regionMn", "Бусад"),
                        scriptHintMn = "Хэрэглэгчийн нэмсэн дэлхийн хэл",
                        isPrebuilt = false,
                        isCustom = true
                    )
                )
            }
            _customLanguages.value = customs

            val langArr = root.optJSONArray("languageProgress") ?: JSONArray()
            val langMap = mutableMapOf<String, LanguageProgress>()
            for (i in 0 until langArr.length()) {
                val obj = langArr.getJSONObject(i)
                val code = obj.optString("languageCode")
                val idsArr = obj.optJSONArray("completedLessonIds") ?: JSONArray()
                val ids = (0 until idsArr.length()).map { idsArr.optString(it) }.filter { it.isNotBlank() }
                if (code.isNotBlank()) {
                    langMap[code] = LanguageProgress(
                        id = code,
                        userId = OFFLINE_USER_ID,
                        languageCode = code,
                        xp = obj.optLong("xp", 0L),
                        completedLessonIds = ids,
                        lessonsCompletedCount = obj.optLong("lessonsCompletedCount", ids.size.toLong())
                    )
                }
            }
            _languageProgress.value = langMap

            val vocabArr = root.optJSONArray("vocabProgress") ?: JSONArray()
            val vocabMap = mutableMapOf<String, VocabProgress>()
            for (i in 0 until vocabArr.length()) {
                val obj = vocabArr.getJSONObject(i)
                val id = obj.optString("id")
                if (id.isNotBlank()) {
                    vocabMap[id] = VocabProgress(
                        id = id,
                        userId = OFFLINE_USER_ID,
                        languageCode = obj.optString("languageCode", TargetLanguage.EN.code),
                        mastery = obj.optString("mastery", "learning"),
                        reviewCount = obj.optLong("reviewCount", 1L)
                    )
                }
            }
            _vocabProgress.value = vocabMap

            val msgArr = root.optJSONArray("tutorMessages") ?: JSONArray()
            val msgs = mutableListOf<TutorMessageRecord>()
            for (i in 0 until msgArr.length()) {
                val obj = msgArr.getJSONObject(i)
                msgs.add(
                    TutorMessageRecord(
                        id = obj.optString("id", UUID.randomUUID().toString()),
                        userId = OFFLINE_USER_ID,
                        languageCode = obj.optString("languageCode", TargetLanguage.EN.code),
                        topicId = obj.optString("topicId", "daily"),
                        role = obj.optString("role", "user"),
                        text = obj.optString("text", "")
                    )
                )
            }
            _tutorMessages.value = msgs
        } catch (e: Exception) {
            Log.w(TAG, "Failed to load offline learner state: ${e.message}", e)
        }
    }

    private fun persistToDisk() {
        try {
            val root = JSONObject()
            _profile.value?.let { p ->
                root.put(
                    "profile",
                    JSONObject().apply {
                        put("userId", p.userId)
                        put("displayName", p.displayName)
                        put("selectedLanguageCode", p.selectedLanguageCode)
                        put("proficiencyLevel", p.proficiencyLevel)
                        put("onboardingCompleted", p.onboardingCompleted)
                        put("totalXp", p.totalXp)
                        put("streakDays", p.streakDays)
                        put("lastPracticeDate", p.lastPracticeDate)
                        put("dailyGoalXp", p.dailyGoalXp)
                    }
                )
            }
            root.put(
                "customLanguages",
                JSONArray().apply {
                    _customLanguages.value.forEach { lang ->
                        put(
                            JSONObject().apply {
                                put("code", lang.code)
                                put("nameMn", lang.nameMn)
                                put("nativeName", lang.nativeName)
                                put("flagEmoji", lang.flagEmoji)
                                put("localeTag", lang.localeTag)
                                put("regionMn", lang.regionMn)
                            }
                        )
                    }
                }
            )
            root.put(
                "languageProgress",
                JSONArray().apply {
                    _languageProgress.value.values.forEach { lp ->
                        put(
                            JSONObject().apply {
                                put("languageCode", lp.languageCode)
                                put("xp", lp.xp)
                                put("lessonsCompletedCount", lp.lessonsCompletedCount)
                                put("completedLessonIds", JSONArray(lp.completedLessonIds))
                            }
                        )
                    }
                }
            )
            root.put(
                "vocabProgress",
                JSONArray().apply {
                    _vocabProgress.value.values.forEach { vp ->
                        put(
                            JSONObject().apply {
                                put("id", vp.id)
                                put("languageCode", vp.languageCode)
                                put("mastery", vp.mastery)
                                put("reviewCount", vp.reviewCount)
                            }
                        )
                    }
                }
            )
            root.put(
                "tutorMessages",
                JSONArray().apply {
                    _tutorMessages.value.takeLast(200).forEach { m ->
                        put(
                            JSONObject().apply {
                                put("id", m.id)
                                put("languageCode", m.languageCode)
                                put("topicId", m.topicId)
                                put("role", m.role)
                                put("text", m.text)
                            }
                        )
                    }
                }
            )
            stateFile.writeText(root.toString())
        } catch (e: Exception) {
            Log.w(TAG, "Failed to persist offline learner state: ${e.message}", e)
        }
    }

    private fun todayDateString(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun yesterdayDateString(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    companion object {
        const val OFFLINE_USER_ID = "local_offline_learner"
        private const val TAG = "LocalOfflineRepo"
    }
}
