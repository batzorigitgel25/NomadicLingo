package com.example.data

import android.content.Context
import android.util.Log
import com.example.firebase.FirebaseRuntime
import com.example.model.ExerciseType
import com.example.model.FlashcardItem
import com.example.model.GeneratedCoursePack
import com.example.model.LessonExercise
import com.example.model.LessonModule
import com.example.model.TargetLanguage
import com.example.ui.i18n.AppUiLanguage
import com.example.ui.i18n.localizedName
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class AiCourseGenerator(context: Context) {
    private val cacheDir = File(context.applicationContext.filesDir, "generated_courses")

    private val courseSchema = Schema.obj(
        properties = mapOf(
            "lessons" to Schema.array(
                description = "Exactly 3 beginner lessons for Mongolian learners",
                items = Schema.obj(
                    properties = mapOf(
                        "titleMn" to Schema.string(description = "Lesson title in Mongolian"),
                        "subtitleMn" to Schema.string(description = "Short lesson subtitle in Mongolian"),
                        "culturalTipMn" to Schema.string(description = "Helpful cultural or grammar tip in Mongolian"),
                        "exercises" to Schema.array(
                            description = "Exactly 4 exercises covering multiple_choice, listen_choice, sentence_build, speak_check",
                            items = Schema.obj(
                                properties = mapOf(
                                    "type" to Schema.enumeration(
                                        values = listOf("multiple_choice", "listen_choice", "sentence_build", "speak_check"),
                                        description = "Exercise interaction type"
                                    ),
                                    "promptMn" to Schema.string(description = "Question prompt in Mongolian"),
                                    "targetText" to Schema.string(description = "Phrase in the target world language"),
                                    "transliteration" to Schema.string(description = "Phonetic reading guide in Mongolian Cyrillic or Latin"),
                                    "grammarNoteMn" to Schema.string(description = "Brief explanation in Mongolian"),
                                    "options" to Schema.array(
                                        items = Schema.string(),
                                        description = "4 answer choices for multiple_choice or listen_choice; empty for others"
                                    ),
                                    "wordBank" to Schema.array(
                                        items = Schema.string(),
                                        description = "Shuffled word chips for sentence_build (plus 1 distractor); empty for others"
                                    ),
                                    "correctAnswer" to Schema.string(description = "Exact correct option or exact space-joined sentence for sentence_build")
                                )
                            )
                        )
                    )
                )
            ),
            "flashcards" to Schema.array(
                description = "Exactly 10 essential vocabulary flashcards",
                items = Schema.obj(
                    properties = mapOf(
                        "categoryMn" to Schema.string(description = "Category name in Mongolian, e.g. Мэндчилгээ, Хоол унд"),
                        "targetWord" to Schema.string(description = "Word or short phrase in target language"),
                        "transliteration" to Schema.string(description = "Pronunciation guide for Mongolian speakers"),
                        "meaningMn" to Schema.string(description = "Meaning in Mongolian"),
                        "exampleTarget" to Schema.string(description = "Short example sentence in target language"),
                        "exampleMn" to Schema.string(description = "Mongolian translation of the example sentence")
                    )
                )
            )
        )
    )

    private fun createCourseModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = courseSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        createCourseModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createCourseModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun generateCourseJsonWithFallback(prompt: String): String {
        suspend fun streamJson(model: GenerativeModel): String {
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val piece = chunk.text
                if (!piece.isNullOrEmpty()) {
                    buffer.append(piece)
                }
            }
            return buffer.toString().trim()
        }

        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { streamJson(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary course model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary course model hit transient error; failing over", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { streamJson(fallbackModel) }
    }

    suspend fun loadCachedCourse(
        languageCode: String,
        uiLang: AppUiLanguage = AppUiLanguage.MN
    ): GeneratedCoursePack? =
        withContext(Dispatchers.IO) {
            val file = cacheFile(languageCode, uiLang)
            val fallbackLegacy = if (uiLang == AppUiLanguage.MN) {
                File(cacheDir, "course_v1_${languageCode.replace(Regex("[^a-z0-9_\\-]"), "_")}.json")
            } else null
            val target = when {
                file.exists() -> file
                fallbackLegacy != null && fallbackLegacy.exists() -> fallbackLegacy
                else -> return@withContext null
            }
            try {
                parseCourseJson(languageCode, target.readText(), uiLang, lessonOffset = 0, flashcardOffset = 0)
            } catch (e: Exception) {
                Log.w(TAG, "Failed to read cached course for $languageCode (${uiLang.code})", e)
                null
            }
        }

    suspend fun loadCachedExtraPack(
        languageCode: String,
        uiLang: AppUiLanguage = AppUiLanguage.MN,
        lessonOffset: Int = 0,
        flashcardOffset: Int = 0
    ): GeneratedCoursePack? =
        withContext(Dispatchers.IO) {
            val file = extraCacheFile(languageCode, uiLang)
            if (!file.exists()) return@withContext null
            try {
                parseCourseJson(languageCode, file.readText(), uiLang, lessonOffset, flashcardOffset)
            } catch (e: Exception) {
                Log.w(TAG, "Failed to read extra course pack for $languageCode (${uiLang.code})", e)
                null
            }
        }

    fun isCourseCachedOffline(
        languageCode: String,
        uiLang: AppUiLanguage = AppUiLanguage.MN
    ): Boolean {
        val file = cacheFile(languageCode, uiLang)
        if (file.exists() && file.length() > 20L) return true
        if (uiLang == AppUiLanguage.MN) {
            val legacy = File(cacheDir, "course_v1_${languageCode.replace(Regex("[^a-z0-9_\\-]"), "_")}.json")
            if (legacy.exists() && legacy.length() > 20L) return true
        }
        return false
    }

    fun cachedLanguageCodes(uiLang: AppUiLanguage = AppUiLanguage.MN): Set<String> {
        if (!cacheDir.exists()) return emptySet()
        val prefix = "course_v1_${uiLang.code}_"
        return cacheDir.listFiles()
            ?.mapNotNull { file ->
                val name = file.name
                if (file.length() > 20L && name.startsWith(prefix) && name.endsWith(".json")) {
                    name.removePrefix(prefix).removeSuffix(".json")
                } else if (uiLang == AppUiLanguage.MN &&
                    file.length() > 20L &&
                    name.startsWith("course_v1_") &&
                    !name.startsWith("course_v1_mn_") &&
                    !name.startsWith("course_v1_en_") &&
                    name.endsWith(".json")
                ) {
                    name.removePrefix("course_v1_").removeSuffix(".json")
                } else {
                    null
                }
            }
            ?.toSet()
            ?: emptySet()
    }

    suspend fun downloadCourseForOffline(
        language: TargetLanguage,
        uiLang: AppUiLanguage = AppUiLanguage.MN
    ): Result<GeneratedCoursePack> {
        val existing = loadCachedCourse(language.code, uiLang)
        if (existing != null && existing.lessons.isNotEmpty() && existing.flashcards.isNotEmpty()) {
            return Result.success(existing)
        }
        return generateAndCacheCourse(language, uiLang)
    }

    suspend fun generateAndCacheCourse(
        language: TargetLanguage,
        uiLang: AppUiLanguage = AppUiLanguage.MN
    ): Result<GeneratedCoursePack> {
        if (!FirebaseRuntime.isInitialized()) {
            return Result.failure(
                IllegalStateException(
                    if (uiLang == AppUiLanguage.EN) "Cloud AI is not configured in this build."
                    else "Үүлэн AI энэ хувилбарт идэвхжээгүй байна."
                )
            )
        }
        return try {
            val prompt = if (uiLang == AppUiLanguage.EN) {
                val enName = language.localizedName(AppUiLanguage.EN)
                """
                You are an expert language curriculum designer teaching English-speaking learners.
                Target language to teach: "$enName" (${language.nativeName}, code: ${language.code}).
                Create a complete beginner course pack in JSON:
                1. Exactly 3 progressive lessons (1: Greetings & Introductions, 2: Numbers, Time & Daily Life, 3: Food, Travel & Polite Requests).
                   Each lesson MUST have EXACTLY 4 exercises (in order: multiple_choice, listen_choice, sentence_build, speak_check).
                   - For multiple_choice and listen_choice, provide 4 options where correctAnswer matches exactly one option.
                   - For sentence_build, correctAnswer is a space-separated 3-5 word sentence and wordBank has those shuffled words + 1 distractor.
                   - For speak_check, correctAnswer equals targetText.
                   - Write ALL prompts (promptMn), titles (titleMn), subtitles (subtitleMn), grammar notes (grammarNoteMn), and cultural tips (culturalTipMn) in clear, natural ENGLISH.
                2. Exactly 10 essential flashcards (targetWord, transliteration, meaningMn in English, categoryMn in English, exampleTarget, exampleMn in English).
                """.trimIndent()
            } else {
                """
                Та монгол хэлээр гадаад хэл заадаг шилдэг хөтөлбөр зохиогч.
                Суралцах хэл: "${language.nameMn}" (${language.nativeName}, код: ${language.code}, бүс нутаг: ${language.regionMn}).
                Энэ хэлээр анхан шатны сургалтын иж бүрэн багц бүтээнэ үү:
                1. Нийт 3 шаталсан хичээл (1: Мэндчилгээ ба Танилцуулга, 2: Тоо, Цаг хугацаа ба Өдөр тутам, 3: Хоол унд, Аялал ба Эелдэг хүсэлт).
                   Хичээл бүрт ЯГ 4 дасгал оруул (дарааллаар: multiple_choice, listen_choice, sentence_build, speak_check).
                   - multiple_choice ба listen_choice дээр 4 сонголт заавал өгч, correctAnswer нь тэдний яг нэгтэй нь тэнцүү байна.
                   - sentence_build дээр correctAnswer нь хоосон зайгаар тусгаарлагдсан 3-5 үгтэй өгүүлбэр байх ба wordBank дотор тэр үгс бүгд (хольсон дарааллаар) + 1 илүү үг байна.
                   - speak_check дээр correctAnswer нь targetText-тэй тэнцүү байна.
                   - Бүх тайлбар, асуулт, соёлын зөвлөгөө цэвэр Монгол хэлээр байна.
                2. Нийт 10 хамгийн чухал флаш карт (targetWord, галиг, монгол утга, жишээ өгүүлбэр ба орчуулга).
                """.trimIndent()
            }

            val rawJson = generateCourseJsonWithFallback(prompt)
                .takeIf { it.isNotBlank() }
                ?: return Result.failure(
                    IllegalStateException(
                        if (uiLang == AppUiLanguage.EN) "AI returned an empty response."
                        else "AI хоосон хариу буцаалаа."
                    )
                )

            val pack = parseCourseJson(language.code, rawJson, uiLang, lessonOffset = 0, flashcardOffset = 0)
            if (pack.lessons.isEmpty() || pack.flashcards.isEmpty()) {
                return Result.failure(
                    IllegalStateException(
                        if (uiLang == AppUiLanguage.EN) "Generated course data was incomplete."
                        else "Үүссэн хичээлийн өгөгдөл дутуу байна."
                    )
                )
            }

            withContext(Dispatchers.IO) {
                if (!cacheDir.exists()) cacheDir.mkdirs()
                cacheFile(language.code, uiLang).writeText(rawJson)
                extraCacheFile(language.code, uiLang).delete()
            }
            Result.success(pack)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Course generation timed out for ${language.code}", e)
            Result.failure(
                Exception(
                    if (uiLang == AppUiLanguage.EN) "Course generation timed out after 25s. Please retry."
                    else "Хичээл бэлтгэх хугацаа хэтэрлээ. Дахин оролдоно уу."
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate course for ${language.code}", e)
            Result.failure(e)
        }
    }

    suspend fun generateAndAppendExtraPack(
        language: TargetLanguage,
        existingLessons: List<LessonModule>,
        existingFlashcards: List<FlashcardItem>,
        uiLang: AppUiLanguage = AppUiLanguage.MN
    ): Result<GeneratedCoursePack> {
        if (!FirebaseRuntime.isInitialized()) {
            return Result.failure(
                IllegalStateException(
                    if (uiLang == AppUiLanguage.EN) "Cloud AI is not configured in this build."
                    else "Үүлэн AI энэ хувилбарт идэвхжээгүй байна."
                )
            )
        }
        return try {
            val lessonOffset = (existingLessons.maxOfOrNull { it.order } ?: existingLessons.size).coerceAtLeast(existingLessons.size)
            val flashcardOffset = existingFlashcards.size
            val recentTopics = existingLessons.takeLast(6).joinToString(", ") { it.titleMn }.ifBlank { "Basics" }
            val recentWords = existingFlashcards.takeLast(20).joinToString(", ") { it.targetWord }.ifBlank { "None" }
            val difficultyHintEn = when {
                lessonOffset >= 9 -> "upper-intermediate & fluent storytelling, idioms, nuanced conversation"
                lessonOffset >= 6 -> "intermediate practical dialogue, travel emergencies, work & hobbies"
                else -> "elementary-to-intermediate shopping, directions, family, weather & daily plans"
            }
            val difficultyHintMn = when {
                lessonOffset >= 9 -> "дундаас дээш ба ахисан түвшний хэлц үг, гүнзгий харилцан яриа"
                lessonOffset >= 6 -> "дунд шатны ажил, хобби, эрүүл мэнд, аяллын яриа"
                else -> "анхан-дунд шатны дэлгүүр, гэр бүл, цаг агаар, өдөр тутмын төлөвлөгөө"
            }

            val prompt = if (uiLang == AppUiLanguage.EN) {
                val enName = language.localizedName(AppUiLanguage.EN)
                """
                You are an expert language curriculum designer teaching English-speaking learners.
                Target language: "$enName" (${language.nativeName}, code: ${language.code}).
                The learner already completed $lessonOffset lessons (recent topics: $recentTopics) and $flashcardOffset flashcards (recent words: $recentWords).
                Create the NEXT progressive expansion pack in JSON WITHOUT repeating previous topics or words:
                1. Exactly 3 NEW lessons (levels ${lessonOffset + 1}, ${lessonOffset + 2}, ${lessonOffset + 3}) focusing on: $difficultyHintEn.
                   Each lesson MUST have EXACTLY 4 exercises (in order: multiple_choice, listen_choice, sentence_build, speak_check).
                   - Write ALL prompts (promptMn), titles (titleMn), subtitles (subtitleMn), grammar notes (grammarNoteMn), and cultural tips (culturalTipMn) in clear ENGLISH.
                2. Exactly 10 NEW vocabulary flashcards NOT in [$recentWords] (meaningMn, categoryMn, exampleMn in English).
                """.trimIndent()
            } else {
                """
                Та монгол хэлээр гадаад хэл заадаг шилдэг хөтөлбөр зохиогч.
                Суралцах хэл: "${language.nameMn}" (${language.nativeName}, код: ${language.code}).
                Суралцагч өмнө нь $lessonOffset хичээл (сэдвүүд: $recentTopics) болон $flashcardOffset флаш карт ($recentWords) судалсан байна.
                Өмнөх үг, сэдвүүдийг давтахгүйгээр ДАРААГИЙН шатны өргөтгөсөн багцыг JSON бүтцээр үүсгэнэ үү:
                1. ЯГ 3 ШИНЭ хичээл (${lessonOffset + 1}, ${lessonOffset + 2}, ${lessonOffset + 3}-р шат) — чиглэл: $difficultyHintMn.
                   Хичээл бүрт ЯГ 4 дасгал оруул (дарааллаар: multiple_choice, listen_choice, sentence_build, speak_check).
                   - Бүх тайлбар, асуулт, соёлын зөвлөгөө цэвэр Монгол хэлээр байна.
                2. [$recentWords] дотор ороогүй ЯГ 10 ШИНЭ флаш карт (targetWord, галиг, монгол утга, жишээ өгүүлбэр ба орчуулга).
                """.trimIndent()
            }

            val rawJson = generateCourseJsonWithFallback(prompt)
                .takeIf { it.isNotBlank() }
                ?: return Result.failure(
                    IllegalStateException(
                        if (uiLang == AppUiLanguage.EN) "AI returned an empty response."
                        else "AI хоосон хариу буцаалаа."
                    )
                )

            val newPack = parseCourseJson(
                languageCode = language.code,
                jsonString = rawJson,
                uiLang = uiLang,
                lessonOffset = lessonOffset,
                flashcardOffset = flashcardOffset
            )
            if (newPack.lessons.isEmpty() || newPack.flashcards.isEmpty()) {
                return Result.failure(
                    IllegalStateException(
                        if (uiLang == AppUiLanguage.EN) "Generated course expansion was incomplete."
                        else "Шинэ шатны хичээлийн өгөгдөл дутуу байна."
                    )
                )
            }

            withContext(Dispatchers.IO) {
                if (!cacheDir.exists()) cacheDir.mkdirs()
                val extraFile = extraCacheFile(language.code, uiLang)
                val mergedRoot = if (extraFile.exists()) {
                    try {
                        JSONObject(extraFile.readText())
                    } catch (_: Exception) {
                        JSONObject()
                    }
                } else {
                    JSONObject()
                }
                val newRoot = JSONObject(rawJson)
                val mergedLessons = mergedRoot.optJSONArray("lessons") ?: JSONArray()
                val newLessons = newRoot.optJSONArray("lessons") ?: JSONArray()
                for (i in 0 until newLessons.length()) {
                    mergedLessons.put(newLessons.getJSONObject(i))
                }
                val mergedFlashcards = mergedRoot.optJSONArray("flashcards") ?: JSONArray()
                val newFlashcards = newRoot.optJSONArray("flashcards") ?: JSONArray()
                for (i in 0 until newFlashcards.length()) {
                    mergedFlashcards.put(newFlashcards.getJSONObject(i))
                }
                mergedRoot.put("lessons", mergedLessons)
                mergedRoot.put("flashcards", mergedFlashcards)
                extraFile.writeText(mergedRoot.toString())
            }

            Result.success(newPack)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Extra pack generation timed out for ${language.code}", e)
            Result.failure(
                Exception(
                    if (uiLang == AppUiLanguage.EN) "Generation timed out after 25s. Please retry."
                    else "Шинэ шат үүсгэх хугацаа хэтэрлээ. Дахин оролдоно уу."
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate extra pack for ${language.code}", e)
            Result.failure(e)
        }
    }

    private fun cacheFile(
        languageCode: String,
        uiLang: AppUiLanguage
    ): File {
        val safeCode = languageCode.replace(Regex("[^a-z0-9_\\-]"), "_")
        return File(cacheDir, "course_v1_${uiLang.code}_$safeCode.json")
    }

    private fun extraCacheFile(
        languageCode: String,
        uiLang: AppUiLanguage
    ): File {
        val safeCode = languageCode.replace(Regex("[^a-z0-9_\\-]"), "_")
        return File(cacheDir, "course_extra_v1_${uiLang.code}_$safeCode.json")
    }

    private fun parseCourseJson(
        languageCode: String,
        jsonString: String,
        uiLang: AppUiLanguage,
        lessonOffset: Int = 0,
        flashcardOffset: Int = 0
    ): GeneratedCoursePack {
        val root = JSONObject(jsonString)
        val lessonsArray = root.optJSONArray("lessons") ?: JSONArray()
        val flashcardsArray = root.optJSONArray("flashcards") ?: JSONArray()

        val lessons = mutableListOf<LessonModule>()
        for (i in 0 until lessonsArray.length()) {
            val lObj = lessonsArray.getJSONObject(i)
            val exArray = lObj.optJSONArray("exercises") ?: JSONArray()
            val exercises = mutableListOf<LessonExercise>()
            val globalOrder = lessonOffset + i + 1

            for (j in 0 until exArray.length()) {
                val eObj = exArray.getJSONObject(j)
                val typeStr = eObj.optString("type", "multiple_choice")
                val exType = when (typeStr) {
                    "listen_choice" -> ExerciseType.LISTEN_CHOICE
                    "sentence_build" -> ExerciseType.SENTENCE_BUILD
                    "speak_check" -> ExerciseType.SPEAK_CHECK
                    else -> ExerciseType.MULTIPLE_CHOICE
                }

                var opts = jsonArrayToList(eObj.optJSONArray("options"))
                var bank = jsonArrayToList(eObj.optJSONArray("wordBank"))
                val targetText = eObj.optString("targetText", "")
                var correctAnswer = eObj.optString("correctAnswer", "")

                if (exType == ExerciseType.SENTENCE_BUILD) {
                    if (bank.isEmpty() && correctAnswer.isNotBlank()) {
                        bank = correctAnswer.split(" ").filter { it.isNotBlank() }.shuffled()
                    } else if (bank.size > 1 && bank.joinToString(" ") == correctAnswer.trim()) {
                        bank = bank.shuffled()
                    }
                }
                if (exType == ExerciseType.MULTIPLE_CHOICE || exType == ExerciseType.LISTEN_CHOICE) {
                    if (opts.isNotEmpty() && !opts.contains(correctAnswer)) {
                        correctAnswer = opts.first()
                    }
                    if (opts.size > 1) {
                        opts = opts.shuffled()
                    }
                }
                if (exType == ExerciseType.SPEAK_CHECK && correctAnswer.isBlank()) {
                    correctAnswer = targetText
                }

                exercises.add(
                    LessonExercise(
                        id = "${languageCode}_ai_l${globalOrder}_e${j + 1}",
                        type = exType,
                        promptMn = eObj.optString(
                            "promptMn",
                            if (uiLang == AppUiLanguage.EN) "Choose the correct answer:" else "Зөв хариултыг сонгоно уу:"
                        ),
                        targetText = targetText,
                        transliteration = eObj.optString("transliteration", ""),
                        grammarNoteMn = eObj.optString("grammarNoteMn", ""),
                        options = opts,
                        correctAnswer = correctAnswer,
                        wordBank = bank,
                        expectedSpeechText = targetText.ifBlank { correctAnswer }
                    )
                )
            }

            if (exercises.isNotEmpty()) {
                lessons.add(
                    LessonModule(
                        id = "${languageCode}_ai_lesson_$globalOrder",
                        languageCode = languageCode,
                        order = globalOrder,
                        titleMn = lObj.optString(
                            "titleMn",
                            if (uiLang == AppUiLanguage.EN) "Lesson $globalOrder" else "Хичээл $globalOrder"
                        ),
                        subtitleMn = lObj.optString(
                            "subtitleMn",
                            if (uiLang == AppUiLanguage.EN) "Core expressions & practice" else "Үндсэн харилцаа ба дадлага"
                        ),
                        xpReward = 25 + ((globalOrder - 1).coerceAtMost(10)) * 5,
                        culturalTipMn = lObj.optString(
                            "culturalTipMn",
                            if (uiLang == AppUiLanguage.EN) "10 minutes of daily review builds lasting fluency." else "Өдөр бүр 10 минут давтах нь хамгийн үр дүнтэй."
                        ),
                        exercises = exercises
                    )
                )
            }
        }

        val flashcards = mutableListOf<FlashcardItem>()
        for (i in 0 until flashcardsArray.length()) {
            val fObj = flashcardsArray.getJSONObject(i)
            val targetWord = fObj.optString("targetWord", "").trim()
            val meaningMn = fObj.optString("meaningMn", "").trim()
            val globalFcIndex = flashcardOffset + i + 1
            if (targetWord.isNotEmpty() && meaningMn.isNotEmpty()) {
                flashcards.add(
                    FlashcardItem(
                        id = "${languageCode}_ai_fc_$globalFcIndex",
                        languageCode = languageCode,
                        categoryMn = fObj.optString(
                            "categoryMn",
                            if (uiLang == AppUiLanguage.EN) "Essentials" else "Үндсэн үгс"
                        ),
                        targetWord = targetWord,
                        transliteration = fObj.optString("transliteration", ""),
                        meaningMn = meaningMn,
                        exampleTarget = fObj.optString("exampleTarget", targetWord),
                        exampleMn = fObj.optString("exampleMn", meaningMn)
                    )
                )
            }
        }

        return GeneratedCoursePack(
            languageCode = languageCode,
            lessons = lessons,
            flashcards = flashcards
        )
    }

    private fun jsonArrayToList(array: JSONArray?): List<String> {
        if (array == null) return emptyList()
        return (0 until array.length())
            .map { array.optString(it, "").trim() }
            .filter { it.isNotEmpty() }
    }

    private companion object {
        const val TAG = "AiCourseGenerator"
        const val PRIMARY_TIMEOUT_MS = 25_000L
        const val FALLBACK_TIMEOUT_MS = 35_000L
        val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
            "unavailable",
            "overloaded",
            "high demand",
            "resource exhausted",
            "resource_exhausted",
            "quota",
            "rate limit",
            "too many requests",
            "deadline exceeded"
        )
    }
}
