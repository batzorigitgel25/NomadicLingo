package com.example.data

import android.content.Context
import android.util.Log
import com.example.model.ExerciseType
import com.example.model.FlashcardItem
import com.example.model.LessonModule
import com.example.model.TargetLanguage
import com.example.model.TutorMessageRecord
import com.example.model.TutorScenario
import com.example.ui.i18n.AppUiLanguage
import com.example.ui.i18n.localizedName
import com.example.ui.i18n.localizedTitle
import com.google.mlkit.genai.common.DownloadStatus
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.prompt.Generation
import com.google.mlkit.genai.prompt.GenerativeModel
import com.google.mlkit.genai.prompt.SystemInstruction
import com.google.mlkit.genai.prompt.TextPart
import com.google.mlkit.genai.prompt.generateContentRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

enum class OfflineNanoStatus {
    CHECKING,
    AVAILABLE,
    DOWNLOADABLE,
    DOWNLOADING,
    UNAVAILABLE
}

internal data class OfflinePhraseEntry(
    val targetText: String,
    val transliteration: String,
    val meaning: String,
    val note: String,
    val exampleTarget: String,
    val exampleMeaning: String,
    val category: String
)

internal data class OfflineKnowledgeBase(
    val entries: List<OfflinePhraseEntry>,
    val culturalTips: List<String>
)

/**
 * Two-tier On-Device Offline AI Engine for NomadicLingo:
 * 1. Tier 1: Hardware-accelerated Gemini Nano via ML Kit GenAI Prompt API when AVAILABLE.
 * 2. Tier 2: Curriculum-grounded local AI tutor engine backed by bundled starter courses,
 *    built-in lessons/flashcards, and cached AI course packs — always 100% offline-capable.
 */
class OfflineAiEngine(
    private val context: Context? = null,
    private val aiCourseGenerator: AiCourseGenerator? = null,
    private val streamDelayMs: Long = 16L
) {

    private val _nanoStatus = MutableStateFlow(
        if (context == null) OfflineNanoStatus.UNAVAILABLE else OfflineNanoStatus.CHECKING
    )
    val nanoStatus: StateFlow<OfflineNanoStatus> = _nanoStatus.asStateFlow()

    private val _nanoDownloadBytes = MutableStateFlow<Long?>(null)
    val nanoDownloadBytes: StateFlow<Long?> = _nanoDownloadBytes.asStateFlow()

    @Volatile
    private var modelInstance: GenerativeModel? = null

    private fun getOrCreateModel(): GenerativeModel? {
        if (context == null) return null
        modelInstance?.let { return it }
        return synchronized(this) {
            modelInstance ?: try {
                Generation.getClient().also { modelInstance = it }
            } catch (t: Throwable) {
                Log.w(TAG, "ML Kit GenAI client unavailable on this device", t)
                null
            }
        }
    }

    suspend fun refreshNanoStatus(): OfflineNanoStatus {
        val model = getOrCreateModel()
        if (model == null) {
            _nanoStatus.value = OfflineNanoStatus.UNAVAILABLE
            return OfflineNanoStatus.UNAVAILABLE
        }
        return withContext(Dispatchers.IO) {
            try {
                val mapped = when (model.checkStatus()) {
                    FeatureStatus.AVAILABLE -> OfflineNanoStatus.AVAILABLE
                    FeatureStatus.DOWNLOADABLE -> OfflineNanoStatus.DOWNLOADABLE
                    FeatureStatus.DOWNLOADING -> OfflineNanoStatus.DOWNLOADING
                    else -> OfflineNanoStatus.UNAVAILABLE
                }
                _nanoStatus.value = mapped
                mapped
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.w(TAG, "Failed checking Gemini Nano status", t)
                _nanoStatus.value = OfflineNanoStatus.UNAVAILABLE
                OfflineNanoStatus.UNAVAILABLE
            }
        }
    }

    suspend fun downloadGeminiNano(): Result<Unit> {
        val model = getOrCreateModel()
            ?: return Result.failure(IllegalStateException("On-device Gemini Nano is not supported on this device."))

        return withContext(Dispatchers.IO) {
            try {
                when (model.checkStatus()) {
                    FeatureStatus.AVAILABLE -> {
                        _nanoStatus.value = OfflineNanoStatus.AVAILABLE
                        return@withContext Result.success(Unit)
                    }
                    FeatureStatus.UNAVAILABLE -> {
                        _nanoStatus.value = OfflineNanoStatus.UNAVAILABLE
                        return@withContext Result.failure(
                            IllegalStateException("Gemini Nano is not supported on this device.")
                        )
                    }
                    else -> Unit
                }

                var failureMessage: String? = null
                var completed = false
                model.download().collect { status ->
                    when (status) {
                        is DownloadStatus.DownloadStarted -> {
                            _nanoStatus.value = OfflineNanoStatus.DOWNLOADING
                            _nanoDownloadBytes.value = 0L
                        }
                        is DownloadStatus.DownloadProgress -> {
                            _nanoStatus.value = OfflineNanoStatus.DOWNLOADING
                            _nanoDownloadBytes.value = status.totalBytesDownloaded
                        }
                        DownloadStatus.DownloadCompleted -> {
                            _nanoStatus.value = OfflineNanoStatus.AVAILABLE
                            _nanoDownloadBytes.value = null
                            completed = true
                        }
                        is DownloadStatus.DownloadFailed -> {
                            _nanoStatus.value = OfflineNanoStatus.DOWNLOADABLE
                            _nanoDownloadBytes.value = null
                            failureMessage = status.e.localizedMessage
                        }
                    }
                }
                if (completed) {
                    Result.success(Unit)
                } else {
                    Result.failure(IllegalStateException(failureMessage ?: "Gemini Nano download did not complete."))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                Log.e(TAG, "Failed downloading Gemini Nano", t)
                _nanoDownloadBytes.value = null
                refreshNanoStatus()
                Result.failure(t)
            }
        }
    }

    fun streamOfflineReply(
        language: TargetLanguage,
        scenario: TutorScenario,
        history: List<TutorMessageRecord>,
        userMessage: String,
        uiLang: AppUiLanguage = AppUiLanguage.MN
    ): Flow<TutorStreamEvent> = flow {
        val knowledge = buildKnowledgeBase(language.code, uiLang)

        if (context != null) {
            val status = refreshNanoStatus()
            if (status == OfflineNanoStatus.AVAILABLE) {
                val nanoSuccess = tryStreamWithGeminiNano(
                    language = language,
                    scenario = scenario,
                    history = history,
                    userMessage = userMessage,
                    knowledge = knowledge,
                    uiLang = uiLang,
                    onEmit = { emit(it) }
                )
                if (nanoSuccess) return@flow
            }
        }

        // Tier 2: Guaranteed offline Curriculum-Grounded AI Tutor response
        val localReply = generateCurriculumGroundedReply(
            language = language,
            scenario = scenario,
            history = history,
            userMessage = userMessage,
            knowledge = knowledge,
            uiLang = uiLang
        )

        val chunks = localReply.split(Regex("(?<=\\s)"))
        val acc = StringBuilder()
        for (chunk in chunks) {
            acc.append(chunk)
            if (streamDelayMs > 0L) {
                emit(TutorStreamEvent.Streaming(acc.toString()))
                delay(streamDelayMs)
            }
        }
        emit(TutorStreamEvent.Completed(localReply.trim()))
    }

    private suspend fun tryStreamWithGeminiNano(
        language: TargetLanguage,
        scenario: TutorScenario,
        history: List<TutorMessageRecord>,
        userMessage: String,
        knowledge: OfflineKnowledgeBase,
        uiLang: AppUiLanguage,
        onEmit: suspend (TutorStreamEvent) -> Unit
    ): Boolean {
        val model = getOrCreateModel() ?: return false
        return try {
            val langName = language.localizedName(uiLang)
            val groundedSnippets = knowledge.entries
                .take(5)
                .joinToString("; ") { "${it.targetText} = ${it.meaning}" }
            val recentTurns = history.takeLast(4).joinToString("\n") { msg ->
                val speaker = if (msg.role == "model") "Tutor" else "Learner"
                "$speaker: ${msg.text.lineSequence().firstOrNull().orEmpty()}"
            }

            val instructionText = if (uiLang == AppUiLanguage.EN) {
                """
                You are NomadicLingo's concise offline AI language tutor teaching $langName (${language.nativeName}).
                Format cleanly:
                1. Reply naturally in 1-2 short $langName sentences (add romanization in parentheses if non-Latin).
                2. "🇬🇧 Translation:" English translation.
                3. "💡 Tip:" short helpful grammar or usage note.
                4. End with 1 short follow-up question in $langName + translation.
                """.trimIndent()
            } else {
                """
                Та бол NomadicLingo-ийн офлайн AI хэлний багш (${language.nameMn} / ${language.nativeName}).
                Хариултаа товч, ойлгомжтой бүтцээр бич:
                1. ${language.nameMn} хэлээр 1-2 богино өгүүлбэрээр хариул (хэрэв шаардлагатай бол хаалтанд уншлагын галиг бич).
                2. "🇲🇳 Орчуулга:" гэж монгол орчуулгыг бич.
                3. "💡 Зөвлөгөө:" гэж товч тайлбар өг.
                4. Төгсгөлд нь яриаг үргэлжлүүлэх 1 богино асуулт ${language.nameMn}-ээр (монгол орчуулгатай) тавь.
                """.trimIndent()
            }

            val promptBody = buildString {
                append("Topic: ${scenario.localizedTitle(uiLang)}\n")
                if (groundedSnippets.isNotBlank()) {
                    append("Reference vocabulary: $groundedSnippets\n")
                }
                if (recentTurns.isNotBlank()) {
                    append("Recent context:\n$recentTurns\n")
                }
                append("Learner: $userMessage")
            }

            val supportsSystemPrompt = try {
                model.isSystemPromptAvailable()
            } catch (_: Throwable) {
                false
            }

            val request = if (supportsSystemPrompt) {
                generateContentRequest(
                    SystemInstruction(instructionText),
                    TextPart(promptBody)
                ) {
                    temperature = 0.55f
                    maxOutputTokens = 320
                }
            } else {
                generateContentRequest(
                    TextPart("$instructionText\n\n$promptBody")
                ) {
                    temperature = 0.55f
                    maxOutputTokens = 320
                }
            }

            val acc = StringBuilder()
            withTimeout(25_000L) {
                model.generateContentStream(request).collect { chunk ->
                    val piece = chunk.candidates.firstOrNull()?.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        acc.append(piece)
                        onEmit(TutorStreamEvent.Streaming(acc.toString()))
                    }
                }
            }

            val finalText = acc.toString().trim()
            if (finalText.isNotEmpty()) {
                onEmit(TutorStreamEvent.Completed(finalText))
                true
            } else {
                false
            }
        } catch (e: TimeoutCancellationException) {
            Log.w(TAG, "Gemini Nano timed out, falling back to local curriculum engine", e)
            false
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            Log.w(TAG, "Gemini Nano inference failed, falling back to local curriculum engine", t)
            false
        }
    }

    internal suspend fun buildKnowledgeBase(
        languageCode: String,
        uiLang: AppUiLanguage
    ): OfflineKnowledgeBase = withContext(Dispatchers.IO) {
        val starter = OfflineStarterCourses.getStarterCourse(languageCode, uiLang)
        val cached = aiCourseGenerator?.loadCachedCourse(languageCode, uiLang)
        val cachedExtra = aiCourseGenerator?.loadCachedExtraPack(languageCode, uiLang)

        val entries = mutableListOf<OfflinePhraseEntry>()
        val tips = mutableSetOf<String>()

        fun appendFromLessons(lessons: List<LessonModule>) {
            lessons.forEach { lesson ->
                if (lesson.culturalTipMn.isNotBlank()) {
                    tips.add(lesson.culturalTipMn.trim())
                }
                lesson.exercises.forEach { ex ->
                    val target = ex.targetText.trim()
                    if (target.isNotEmpty()) {
                        val meaning = resolveMeaningFromExercise(ex.type, ex.correctAnswer, ex.promptMn, target)
                        if (meaning.isNotBlank()) {
                            entries.add(
                                OfflinePhraseEntry(
                                    targetText = target,
                                    transliteration = ex.transliteration.trim(),
                                    meaning = meaning,
                                    note = ex.grammarNoteMn.trim(),
                                    exampleTarget = target,
                                    exampleMeaning = meaning,
                                    category = lesson.titleMn.trim()
                                )
                            )
                        }
                    }
                }
            }
        }

        fun appendFromFlashcards(cards: List<FlashcardItem>) {
            cards.forEach { card ->
                if (card.targetWord.isNotBlank() && card.meaningMn.isNotBlank()) {
                    entries.add(
                        OfflinePhraseEntry(
                            targetText = card.targetWord.trim(),
                            transliteration = card.transliteration.trim(),
                            meaning = card.meaningMn.trim(),
                            note = "",
                            exampleTarget = card.exampleTarget.trim().ifBlank { card.targetWord.trim() },
                            exampleMeaning = card.exampleMn.trim().ifBlank { card.meaningMn.trim() },
                            category = card.categoryMn.trim()
                        )
                    )
                }
            }
        }

        if (uiLang == AppUiLanguage.EN) {
            // Prefer English-localized packs first
            starter?.let {
                appendFromFlashcards(it.flashcards)
                appendFromLessons(it.lessons)
            }
            cached?.let {
                appendFromFlashcards(it.flashcards)
                appendFromLessons(it.lessons)
            }
            cachedExtra?.let {
                appendFromFlashcards(it.flashcards)
                appendFromLessons(it.lessons)
            }
            if (entries.isEmpty()) {
                appendFromFlashcards(CurriculumCatalog.flashcardsForLanguage(languageCode))
                appendFromLessons(CurriculumCatalog.lessonsForLanguage(languageCode))
            }
        } else {
            appendFromFlashcards(CurriculumCatalog.flashcardsForLanguage(languageCode))
            appendFromLessons(CurriculumCatalog.lessonsForLanguage(languageCode))
            starter?.let {
                appendFromFlashcards(it.flashcards)
                appendFromLessons(it.lessons)
            }
            cached?.let {
                appendFromFlashcards(it.flashcards)
                appendFromLessons(it.lessons)
            }
            cachedExtra?.let {
                appendFromFlashcards(it.flashcards)
                appendFromLessons(it.lessons)
            }
        }

        // Deduplicate by normalized targetText, merging notes/examples when richer entry exists
        val deduped = linkedMapOf<String, OfflinePhraseEntry>()
        entries.forEach { entry ->
            val key = normalizeText(entry.targetText)
            val existing = deduped[key]
            if (existing == null) {
                deduped[key] = entry
            } else {
                deduped[key] = existing.copy(
                    transliteration = existing.transliteration.ifBlank { entry.transliteration },
                    note = existing.note.ifBlank { entry.note },
                    exampleTarget = if (existing.exampleTarget == existing.targetText && entry.exampleTarget != entry.targetText) {
                        entry.exampleTarget
                    } else existing.exampleTarget,
                    exampleMeaning = if (existing.exampleMeaning == existing.meaning && entry.exampleMeaning != entry.meaning) {
                        entry.exampleMeaning
                    } else existing.exampleMeaning
                )
            }
        }

        OfflineKnowledgeBase(
            entries = deduped.values.toList(),
            culturalTips = tips.toList()
        )
    }

    internal fun generateCurriculumGroundedReply(
        language: TargetLanguage,
        scenario: TutorScenario,
        history: List<TutorMessageRecord>,
        userMessage: String,
        knowledge: OfflineKnowledgeBase,
        uiLang: AppUiLanguage
    ): String {
        val isEn = uiLang == AppUiLanguage.EN
        val langTitle = language.localizedName(uiLang)
        val entries = knowledge.entries

        if (entries.isEmpty()) {
            return buildUncachedLanguageReply(language, langTitle, isEn)
        }

        val normalizedInput = normalizeText(userMessage)
        val pastModelTexts = history.filter { it.role == "model" }.map { normalizeText(it.text) }

        val asksThreePhrases = Regex("(^|\\s)3(\\s|$)|гурван|хэдэн үг|essential everyday|teach me").containsMatchIn(normalizedInput)
        val asksGrammarTip = Regex("дүрэм|дүрмийн|онцлог|зөвлөгөө|grammar|feature|tip").containsMatchIn(normalizedInput)

        // 1. Check multi-phrase request ("Teach me 3 essential phrases...")
        if (asksThreePhrases) {
            val scenarioPool = filterByScenario(entries, scenario.id)
            val chosen = (scenarioPool + entries)
                .distinctBy { normalizeText(it.targetText) }
                .filterNot { entry -> pastModelTexts.any { it.contains(normalizeText(entry.targetText)) } }
                .ifEmpty { scenarioPool.ifEmpty { entries } }
                .take(3)

            val nextQuestion = pickFollowUpEntry(entries, scenario.id, chosen.toSet(), pastModelTexts)
            return formatMultiPhraseResponse(chosen, nextQuestion, knowledge.culturalTips.firstOrNull(), langTitle, isEn)
        }

        // 2. Semantic / direct match against curriculum & starter phrase bank
        val matchedEntry = findBestMatchingEntry(normalizedInput, entries)
        if (matchedEntry != null && matchedEntry.score >= 2) {
            val followUp = pickFollowUpEntry(entries, scenario.id, setOf(matchedEntry.entry), pastModelTexts)
            return formatSingleEntryResponse(
                entry = matchedEntry.entry,
                followUp = followUp,
                culturalTip = knowledge.culturalTips.firstOrNull(),
                userMatchedTarget = matchedEntry.matchedTargetText,
                isEn = isEn
            )
        }

        // 3. Grammar / tip inquiry
        if (asksGrammarTip) {
            val sample = entries.firstOrNull { it.note.isNotBlank() }
                ?: filterByScenario(entries, scenario.id).firstOrNull()
                ?: entries.first()
            val tipText = sample.note.ifBlank {
                knowledge.culturalTips.firstOrNull().orEmpty()
            }.ifBlank {
                if (isEn) "${language.nativeName}: ${language.scriptHintMn}" else language.scriptHintMn
            }
            val followUp = pickFollowUpEntry(entries, scenario.id, setOf(sample), pastModelTexts)
            return formatGrammarTipResponse(sample, tipText, followUp, isEn)
        }

        // 4. Scenario roleplay turn (avoiding repeats from chat history)
        val scenarioPool = filterByScenario(entries, scenario.id).ifEmpty { entries }
        val primary = scenarioPool.firstOrNull { entry ->
            pastModelTexts.none { it.contains(normalizeText(entry.targetText)) }
        } ?: scenarioPool.first()

        val followUp = pickFollowUpEntry(entries, scenario.id, setOf(primary), pastModelTexts)
        return formatScenarioTurnResponse(
            entry = primary,
            followUp = followUp,
            culturalTip = knowledge.culturalTips.firstOrNull(),
            scenario = scenario,
            userMessage = userMessage,
            isEn = isEn
        )
    }

    private data class MatchCandidate(
        val entry: OfflinePhraseEntry,
        val score: Int,
        val matchedTargetText: Boolean
    )

    private fun findBestMatchingEntry(
        normalizedInput: String,
        entries: List<OfflinePhraseEntry>
    ): MatchCandidate? {
        if (normalizedInput.isBlank()) return null

        val inputTokens = extractMeaningfulTokens(normalizedInput)
        val semanticHints = buildSemanticTargetHints(normalizedInput)
        var best: MatchCandidate? = null

        for (entry in entries) {
            val normTarget = normalizeText(entry.targetText)
            val normMeaning = normalizeText(entry.meaning)
            val normExTarget = normalizeText(entry.exampleTarget)
            val normExMeaning = normalizeText(entry.exampleMeaning)

            var score = 0
            var matchedTarget = false

            if (normTarget.length >= 2 && normalizedInput.contains(normTarget)) {
                score += 10
                matchedTarget = true
            } else if (normExTarget.length >= 3 && normalizedInput.contains(normExTarget)) {
                score += 7
                matchedTarget = true
            }

            if (normMeaning.length >= 3 && normalizedInput.contains(normMeaning)) {
                score += 8
            }

            val entryMeaningTokens = extractMeaningfulTokens("$normMeaning $normExMeaning")
            val entryTargetTokens = extractMeaningfulTokens("$normTarget $normExTarget")

            for (token in inputTokens) {
                if (token.length < 2) continue
                if (entryTargetTokens.any { it == token || (token.length >= 4 && it.contains(token)) }) {
                    score += 4
                    matchedTarget = true
                }
                if (entryMeaningTokens.any { it == token || (token.length >= 4 && (it.contains(token) || token.contains(it))) }) {
                    score += 3
                }
            }

            for (hint in semanticHints) {
                if (normMeaning.contains(hint) || normExMeaning.contains(hint)) {
                    score += 4
                }
            }

            if (score > (best?.score ?: 0)) {
                best = MatchCandidate(entry, score, matchedTarget)
            }
        }
        return best
    }

    private fun buildSemanticTargetHints(normalizedInput: String): Set<String> {
        val hints = mutableSetOf<String>()
        val rules = listOf(
            listOf("ус", "water") to listOf("ус", "water"),
            listOf("кофе", "coffee", "талх", "pastry", "хоол", "food") to listOf("кофе", "coffee", "хоол", "food", "амттай", "delicious"),
            listOf("тооцоо", "үнэ", "хэд", "bill", "price", "much", "cost") to listOf("хэд", "үнэ", "much", "cost", "тооцоо", "bill"),
            listOf("буудал", "галт тэрэг", "зам", "чиглэл", "хаана", "station", "train", "where", "hotel", "direction") to listOf("буудал", "хаана", "station", "where", "зочид", "hotel"),
            listOf("тусал", "туслаач", "help") to listOf("тусал", "help"),
            listOf("танилц", "нэр", "намайг", "introduce", "name", "meet") to listOf("танилц", "нэр", "meet", "name"),
            listOf("мэнд", "сайн уу", "сайн байна уу", "уулзах", "hello", "morning", "greeting") to listOf("сайн", "мэнд", "hello", "morning", "meet"),
            listOf("баярлалаа", "thank") to listOf("баярлалаа", "thank"),
            listOf("уучлаарай", "sorry", "excuse") to listOf("уучлаарай", "sorry", "excuse"),
            listOf("баяртай", "маргааш", "bye", "tomorrow") to listOf("баяртай", "маргааш", "bye", "tomorrow", "see you")
        )
        for ((triggers, targets) in rules) {
            if (triggers.any { normalizedInput.contains(it) }) {
                hints.addAll(targets)
            }
        }
        return hints
    }

    private fun filterByScenario(
        entries: List<OfflinePhraseEntry>,
        scenarioId: String
    ): List<OfflinePhraseEntry> {
        val keywords = when (scenarioId) {
            "greetings" -> listOf("мэнд", "танилц", "сайн", "намайг", "greet", "introduc", "hello", "morning", "meet", "name", "баярлалаа", "thank")
            "cafe" -> listOf("хоол", "кофе", "ус", "амт", "тооцоо", "хэд", "захиал", "food", "drink", "coffee", "water", "delicious", "price", "much")
            "travel" -> listOf("аялал", "буудал", "хаана", "зам", "тусал", "уучлаарай", "travel", "station", "where", "hotel", "help", "excuse")
            else -> listOf("өдөр", "ойлго", "баяртай", "маргааш", "daily", "understand", "see you", "bye")
        }
        return entries.filter { entry ->
            val haystack = normalizeText("${entry.category} ${entry.meaning} ${entry.exampleMeaning} ${entry.note}")
            keywords.any { haystack.contains(it) }
        }
    }

    private fun pickFollowUpEntry(
        entries: List<OfflinePhraseEntry>,
        scenarioId: String,
        excluding: Set<OfflinePhraseEntry>,
        pastModelTexts: List<String>
    ): OfflinePhraseEntry? {
        val excludedKeys = excluding.map { normalizeText(it.targetText) }.toSet()
        val scenarioPool = filterByScenario(entries, scenarioId)
        val candidates = (scenarioPool + entries)
            .distinctBy { normalizeText(it.targetText) }
            .filterNot { excludedKeys.contains(normalizeText(it.targetText)) }

        return candidates.firstOrNull { entry ->
            pastModelTexts.none { it.contains(normalizeText(entry.targetText)) }
        } ?: candidates.firstOrNull()
    }

    private fun formatSingleEntryResponse(
        entry: OfflinePhraseEntry,
        followUp: OfflinePhraseEntry?,
        culturalTip: String?,
        userMatchedTarget: Boolean,
        isEn: Boolean
    ): String = buildString {
        val lineTarget = if (entry.exampleTarget.isNotBlank() && entry.exampleTarget != entry.targetText) {
            entry.exampleTarget
        } else {
            entry.targetText
        }
        val lineTranslation = if (entry.exampleTarget.isNotBlank() && entry.exampleTarget != entry.targetText) {
            entry.exampleMeaning
        } else {
            entry.meaning
        }
        val phonetics = formatPhonetics(entry.transliteration)

        append(lineTarget)
        if (phonetics.isNotBlank()) append(" $phonetics")
        append("\n\n")

        if (isEn) {
            append("🇬🇧 Translation: $lineTranslation")
            val tip = entry.note.ifBlank { culturalTip.orEmpty() }
            if (tip.isNotBlank()) {
                append("\n💡 Tip: ")
                if (userMatchedTarget) {
                    append("Great use of \"${entry.targetText}\"! ")
                } else if (entry.exampleTarget != entry.targetText) {
                    append("Key phrase: \"${entry.targetText}\" (${entry.meaning}). ")
                }
                append(tip)
            } else if (userMatchedTarget) {
                append("\n💡 Tip: Great job practicing \"${entry.targetText}\" offline!")
            }
            if (followUp != null) {
                append("\n\n🗣️ Next practice: Try saying \"${followUp.targetText}\"")
                if (followUp.transliteration.isNotBlank()) append(" (${followUp.transliteration})")
                append(" — \"${followUp.meaning}\".")
            }
        } else {
            append("🇲🇳 Орчуулга: $lineTranslation")
            val tip = entry.note.ifBlank { culturalTip.orEmpty() }
            if (tip.isNotBlank()) {
                append("\n💡 Зөвлөгөө: ")
                if (userMatchedTarget) {
                    append("\"${entry.targetText}\" гэдгийг зөв ашиглалаа! ")
                } else if (entry.exampleTarget != entry.targetText) {
                    append("Гол үг: \"${entry.targetText}\" (${entry.meaning}). ")
                }
                append(tip)
            } else if (userMatchedTarget) {
                append("\n💡 Зөвлөгөө: \"${entry.targetText}\" хэллэгийг маш сайн давтаж байна!")
            }
            if (followUp != null) {
                append("\n\n🗣️ Дараагийн дадлага: \"${followUp.targetText}\"")
                if (followUp.transliteration.isNotBlank()) append(" (${followUp.transliteration})")
                append(" — \"${followUp.meaning}\" гэж хэлээд үзээрэй!")
            }
        }
    }

    private fun formatMultiPhraseResponse(
        chosen: List<OfflinePhraseEntry>,
        followUp: OfflinePhraseEntry?,
        culturalTip: String?,
        langTitle: String,
        isEn: Boolean
    ): String = buildString {
        val primary = chosen.first()
        append(primary.targetText)
        val phon = formatPhonetics(primary.transliteration)
        if (phon.isNotBlank()) append(" $phon")
        append("\n\n")

        if (isEn) {
            append("🇬🇧 Translation: ${primary.meaning}\n")
            append("💡 Tip: Essential offline phrases in $langTitle:\n")
            chosen.forEachIndexed { idx, item ->
                val p = if (item.transliteration.isNotBlank()) " (${item.transliteration})" else ""
                append("${idx + 1}. ${item.targetText}$p — ${item.meaning}\n")
            }
            if (!culturalTip.isNullOrBlank()) {
                append(culturalTip)
            }
            if (followUp != null) {
                append("\n\n🗣️ Try next: ${followUp.targetText} (${followUp.meaning})")
            }
        } else {
            append("🇲🇳 Орчуулга: ${primary.meaning}\n")
            append("💡 Зөвлөгөө: $langTitle-ний өдөр тутмын чухал хэллэгүүд:\n")
            chosen.forEachIndexed { idx, item ->
                val p = if (item.transliteration.isNotBlank()) " (${item.transliteration})" else ""
                append("${idx + 1}. ${item.targetText}$p — ${item.meaning}\n")
            }
            if (!culturalTip.isNullOrBlank()) {
                append(culturalTip)
            }
            if (followUp != null) {
                append("\n\n🗣️ Дараагийн асуулт: \"${followUp.targetText}\" (${followUp.meaning}) гэж давтаарай!")
            }
        }
    }

    private fun formatGrammarTipResponse(
        sample: OfflinePhraseEntry,
        tipText: String,
        followUp: OfflinePhraseEntry?,
        isEn: Boolean
    ): String = buildString {
        append(sample.targetText)
        val phon = formatPhonetics(sample.transliteration)
        if (phon.isNotBlank()) append(" $phon")
        append("\n\n")
        if (isEn) {
            append("🇬🇧 Translation: ${sample.meaning}\n")
            append("💡 Tip: $tipText")
            if (followUp != null) {
                append("\n\n🗣️ Try saying: ${followUp.targetText} (${followUp.meaning})")
            }
        } else {
            append("🇲🇳 Орчуулга: ${sample.meaning}\n")
            append("💡 Зөвлөгөө: $tipText")
            if (followUp != null) {
                append("\n\n🗣️ Туршиж хэлээрэй: \"${followUp.targetText}\" (${followUp.meaning})")
            }
        }
    }

    private fun formatScenarioTurnResponse(
        entry: OfflinePhraseEntry,
        followUp: OfflinePhraseEntry?,
        culturalTip: String?,
        scenario: TutorScenario,
        userMessage: String,
        isEn: Boolean
    ): String = buildString {
        val displaySentence = entry.exampleTarget.ifBlank { entry.targetText }
        val displayTranslation = entry.exampleMeaning.ifBlank { entry.meaning }
        val phon = formatPhonetics(entry.transliteration)

        append(displaySentence)
        if (phon.isNotBlank()) append(" $phon")
        append("\n\n")

        if (isEn) {
            append("🇬🇧 Translation: $displayTranslation\n")
            val tip = entry.note.ifBlank { culturalTip.orEmpty() }
            append("💡 Tip: Practicing \"${scenario.localizedTitle(AppUiLanguage.EN)}\" offline. ")
            if (tip.isNotBlank()) {
                append(tip)
            } else {
                append("Core expression: \"${entry.targetText}\" = ${entry.meaning}.")
            }
            if (followUp != null) {
                append("\n\n🗣️ Reply using: \"${followUp.targetText}\" (${followUp.meaning})")
            } else if (userMessage.isNotBlank()) {
                append("\n\n🗣️ Try repeating \"${entry.targetText}\" aloud using the speaker button!")
            }
        } else {
            append("🇲🇳 Орчуулга: $displayTranslation\n")
            val tip = entry.note.ifBlank { culturalTip.orEmpty() }
            append("💡 Зөвлөгөө: \"${scenario.titleMn}\" сэдвээр офлайн дадлага хийж байна. ")
            if (tip.isNotBlank()) {
                append(tip)
            } else {
                append("Гол хэллэг: \"${entry.targetText}\" = ${entry.meaning}.")
            }
            if (followUp != null) {
                append("\n\n🗣️ Дараагийн алхам: \"${followUp.targetText}\" (${followUp.meaning}) гэж хариулаад үзээрэй!")
            } else {
                append("\n\n🗣️ Дээрх чанга яригч товчоор дуудлагыг сонсоод давтаарай!")
            }
        }
    }

    private fun buildUncachedLanguageReply(
        language: TargetLanguage,
        langTitle: String,
        isEn: Boolean
    ): String {
        return if (isEn) {
            """
            ${language.nativeName}
            
            🇬🇧 Translation: $langTitle (${language.nativeName})
            💡 Tip: This language doesn't have a cached offline phrase pack yet. Connect to the internet once to download its lessons (or download Gemini Nano on supported devices), or switch to an offline-ready language for full dialogue practice.
            """.trimIndent()
        } else {
            """
            ${language.nativeName}
            
            🇲🇳 Орчуулга: $langTitle (${language.nativeName})
            💡 Зөвлөгөө: Энэ хэлний офлайн үгсийн багц хараахан татагдаагүй байна (${language.scriptHintMn}). Интернет орсон үедээ хичээлийг нь нэг удаа татах, эсвэл офлайн бэлэн хэлнүүдээс сонгон офлайн AI багштай ярилцаарай.
            """.trimIndent()
        }
    }

    private fun resolveMeaningFromExercise(
        type: ExerciseType,
        correctAnswer: String,
        promptMn: String,
        targetText: String
    ): String {
        val cleanCorrect = correctAnswer.trim()
        if (cleanCorrect.isNotEmpty() && !cleanCorrect.equals(targetText.trim(), ignoreCase = true) &&
            type == ExerciseType.MULTIPLE_CHOICE
        ) {
            return cleanCorrect
        }
        val quoted = Regex("['\"«»]([^'\"«»]{2,60})['\"«»]").find(promptMn)?.groupValues?.getOrNull(1)?.trim()
        if (!quoted.isNullOrBlank() && !quoted.equals(targetText.trim(), ignoreCase = true)) {
            return quoted
        }
        return ""
    }

    private fun formatPhonetics(transliteration: String): String {
        val clean = transliteration.trim()
        return if (clean.isBlank()) "" else "($clean)"
    }

    private fun normalizeText(raw: String): String =
        raw.lowercase()
            .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

    private fun extractMeaningfulTokens(normalized: String): List<String> {
        val stopWords = setOf(
            "вэ", "бэ", "уу", "үү", "юу", "гэдгийг", "гэж", "хэрхэн", "яаж", "хэлэх", "юу",
            "надад", "миний", "та", "би", "энэ", "тэр", "байна", "болох", "өгөөч", "зааж",
            "in", "how", "do", "you", "say", "what", "is", "the", "a", "an", "for", "me", "to", "i"
        )
        return normalized.split(" ")
            .map { it.trim() }
            .filter { it.isNotEmpty() && it !in stopWords }
    }

    fun close() {
        try {
            modelInstance?.close()
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to close ML Kit GenAI client", t)
        } finally {
            modelInstance = null
        }
    }

    private companion object {
        const val TAG = "OfflineAiEngine"
    }
}
