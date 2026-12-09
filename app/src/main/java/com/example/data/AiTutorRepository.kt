package com.example.data

import android.util.Log
import com.example.firebase.FirebaseRuntime
import com.example.model.TargetLanguage
import com.example.model.TutorMessageRecord
import com.example.model.TutorScenario
import com.example.ui.i18n.AppUiLanguage
import com.example.ui.i18n.localizedName
import com.example.ui.i18n.localizedTitle
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

sealed interface TutorStreamEvent {
    data class Streaming(val partialText: String) : TutorStreamEvent
    data class Completed(val fullText: String) : TutorStreamEvent
    data class Error(val message: String) : TutorStreamEvent
}

class AiTutorRepository {

    private fun systemInstructionFor(uiLang: AppUiLanguage): Content = content {
        text(
            if (uiLang == AppUiLanguage.EN) {
                """
                You are a friendly, encouraging AI language tutor in the NomadicLingo app.
                You teach any world language to English-speaking learners.
                Keep your response structure clear and easy to scan:
                1. First reply or roleplay in 1-2 natural, concise sentences in the target language. (If non-Latin script or special pronunciation, include romanization/phonetics in parentheses).
                2. Next write "🇬🇧 Translation:" followed by the English translation.
                3. If the learner made a mistake or asked a question, add "💡 Tip:" with a brief, clear explanation in English.
                4. End with 1 short follow-up question in the target language (with an English translation).
                """.trimIndent()
            } else {
                """
                Та бол NomadicLingo аппликейшний эелдэг, урам зориг өгдөг AI хэлний багш.
                Та монгол хэлээр ярьдаг суралцагчид дэлхийн бүх орны ямар ч гадаад хэлийг зааж байна.
                Хариултын бүтэц үргэлж тодорхой, уншихад эвтэйхэн байх ёстой:
                1. Эхлээд зорилтот гадаад хэлээр 1-2 байгалийн, товч өгүүлбэрээр хариул эсвэл дүрд тогло. (Хэрэв латин бус үсэгтэй эсвэл дуудлага нь онцлог хэл бол хаалтанд уншлагын галигийг монгол кирилл эсвэл пиньин/латинаар бич).
                2. Дараа нь "🇲🇳 Орчуулга:" гээд монгол орчуулгыг нь бич.
                3. Хэрэв суралцагчийн мессежид алдаа байвал эсвэл асуулт асуусан бол "💡 Зөвлөгөө:" хэсэгт монгол хэлээр эелдэг, ойлгомжтой тайлбар өг.
                4. Төгсгөлд нь харилцан яриаг үргэлжлүүлэх 1 богино асуулт зорилтот хэлээр (монгол орчуулгатай) тавь.
                """.trimIndent()
            }
        )
    }

    private fun createModel(
        modelName: String,
        thinkingLevel: ThinkingLevel,
        uiLang: AppUiLanguage
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                this.thinkingLevel = thinkingLevel
            }
        },
        systemInstruction = systemInstructionFor(uiLang)
    )

    private val primaryModelMn by lazy { createModel("gemini-4-hydrogen", ThinkingLevel.LOW, AppUiLanguage.MN) }
    private val fallbackModelMn by lazy { createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, AppUiLanguage.MN) }

    private val primaryModelEn by lazy { createModel("gemini-4-hydrogen", ThinkingLevel.LOW, AppUiLanguage.EN) }
    private val fallbackModelEn by lazy { createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, AppUiLanguage.EN) }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary AI tutor timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary AI tutor hit transient error; failing over to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun streamReply(
        language: TargetLanguage,
        scenario: TutorScenario,
        history: List<TutorMessageRecord>,
        userMessage: String,
        uiLang: AppUiLanguage = AppUiLanguage.MN
    ): Flow<TutorStreamEvent> = flow {
        if (!FirebaseRuntime.isInitialized()) {
            emit(
                TutorStreamEvent.Error(
                    if (uiLang == AppUiLanguage.EN) {
                        "Cloud AI is unavailable in this build. Switching to Offline AI."
                    } else {
                        "Үүлэн AI энэ хувилбарт тохируулагдаагүй тул Офлайн AI горим ашиглана уу."
                    }
                )
            )
            return@flow
        }
        try {
            val recentHistory = history.takeLast(40).map { record ->
                content(if (record.role == "model") "model" else "user") {
                    text(record.text)
                }
            }

            val contextualPrompt = if (uiLang == AppUiLanguage.EN) {
                buildString {
                    append("[Target language: ${language.localizedName(AppUiLanguage.EN)} (${language.nativeName})]\n")
                    append("[Scenario: ${scenario.localizedTitle(AppUiLanguage.EN)}]\n")
                    append("Learner message: $userMessage")
                }
            } else {
                buildString {
                    append("[Суралцаж буй хэл: ${language.nameMn} (${language.nativeName})]\n")
                    append("[Сэдэв: ${scenario.titleMn} — ${scenario.promptHint}]\n")
                    append("Суралцагчийн зурвас: $userMessage")
                }
            }

            val primary = if (uiLang == AppUiLanguage.EN) primaryModelEn else primaryModelMn
            val fallback = if (uiLang == AppUiLanguage.EN) fallbackModelEn else fallbackModelMn

            val resultText = runWithFallback(primary, fallback) { model ->
                val accumulated = StringBuilder()
                val chat = model.startChat(history = recentHistory)
                chat.sendMessageStream(contextualPrompt).collect { chunk ->
                    val piece = chunk.text
                    if (!piece.isNullOrEmpty()) {
                        accumulated.append(piece)
                        emit(TutorStreamEvent.Streaming(accumulated.toString()))
                    }
                }
                accumulated.toString().trim()
            }

            if (resultText.isNotEmpty()) {
                emit(TutorStreamEvent.Completed(resultText))
            } else {
                emit(
                    TutorStreamEvent.Error(
                        if (uiLang == AppUiLanguage.EN) "AI Tutor returned an empty response. Please try again."
                        else "AI багш хоосон хариу буцаалаа. Дахин оролдоно уу."
                    )
                )
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI tutor response timed out after failover", e)
            emit(
                TutorStreamEvent.Error(
                    if (uiLang == AppUiLanguage.EN) "Response timed out. Please retry."
                    else "AI багшийн хариу хүлээх хугацаа хэтэрлээ. Дахин оролдоно уу."
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI tutor failed", e)
            emit(
                TutorStreamEvent.Error(
                    e.localizedMessage
                        ?: if (uiLang == AppUiLanguage.EN) "Failed to connect to AI Tutor."
                        else "AI багштай холбогдоход алдаа гарлаа."
                )
            )
        }
    }

    private companion object {
        const val TAG = "AiTutorRepository"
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
