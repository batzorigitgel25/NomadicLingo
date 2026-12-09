package com.example.speech

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.util.Log
import com.example.model.TargetLanguage
import com.example.ui.i18n.AppLanguagePrefs
import com.example.ui.i18n.localizedName
import java.util.Locale

class LanguageSpeechManager(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    init {
        tts = try {
            TextToSpeech(appContext) { status ->
                isTtsReady = (status == TextToSpeech.SUCCESS)
                if (!isTtsReady) {
                    Log.w(TAG, "TextToSpeech initialization failed with status=$status")
                }
            }
        } catch (t: Throwable) {
            Log.w(TAG, "TextToSpeech unavailable on this device: ${t.message}", t)
            isTtsReady = false
            null
        }
    }

    fun speak(
        text: String,
        language: TargetLanguage,
        slow: Boolean = false,
        onStatus: (String?) -> Unit = {}
    ) {
        val engine = tts
        if (engine == null || !isTtsReady) {
            onStatus(
                AppLanguagePrefs.pick(
                    "Төхөөрөмжийн дуу уншигч (TTS) бэлэн болоогүй байна.",
                    "Device Text-to-Speech is not ready yet."
                )
            )
            return
        }
        try {
            val locale = language.toLocale()
            val langResult = engine.setLanguage(locale)
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.w(TAG, "TTS language missing for ${locale.toLanguageTag()}, attempting base language")
                val fallbackResult = engine.setLanguage(Locale.forLanguageTag(language.code))
                if (fallbackResult == TextToSpeech.LANG_MISSING_DATA || fallbackResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    val langName = language.localizedName(AppLanguagePrefs.current.value)
                    onStatus(
                        AppLanguagePrefs.pick(
                            "$langName-ний дуут багц энэ төхөөрөмж дээр суугаагүй байна.",
                            "Voice pack for $langName is not installed on this device."
                        )
                    )
                    return
                }
            }
            engine.setSpeechRate(if (slow) 0.72f else 0.95f)
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "nomadic_${System.currentTimeMillis()}")
            onStatus(null)
        } catch (t: Throwable) {
            Log.w(TAG, "TTS speak failed: ${t.message}", t)
            onStatus(
                AppLanguagePrefs.pick(
                    "Төхөөрөмжийн дуу уншигч ажиллуулахад алдаа гарлаа.",
                    "Unable to play device Text-to-Speech."
                )
            )
        }
    }

    fun isSpeechRecognitionAvailable(): Boolean = try {
        SpeechRecognizer.isRecognitionAvailable(appContext)
    } catch (_: Throwable) {
        false
    }

    fun startListening(
        language: TargetLanguage,
        preferOffline: Boolean = false,
        onPartial: (String) -> Unit,
        onResult: (String) -> Unit,
        onError: (String) -> Unit
    ): SpeechRecognizer? {
        if (!isSpeechRecognitionAvailable()) {
            onError(
                AppLanguagePrefs.pick(
                    "Энэ төхөөрөмж эсвэл эмулятор дээр дуу таних үйлчилгээ идэвхгүй байна.",
                    "Speech recognition service is unavailable on this device."
                )
            )
            return null
        }

        val recognizer = try {
            SpeechRecognizer.createSpeechRecognizer(appContext)
        } catch (t: Throwable) {
            Log.w(TAG, "Failed to create speech recognizer: ${t.message}", t)
            onError(
                AppLanguagePrefs.pick(
                    "Энэ төхөөрөмж дээр дуу таних үйлчилгээг ажиллуулах боломжгүй байна.",
                    "Speech recognition could not be started on this device."
                )
            )
            return null
        }

        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}

            override fun onError(error: Int) {
                val message = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> AppLanguagePrefs.pick(
                        "Таны хэлсэн үгийг таньж чадсангүй. Ахин тод хэлж үзнэ үү.",
                        "Could not recognize speech. Please speak clearly and try again."
                    )
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> AppLanguagePrefs.pick(
                        "Дуу хоолой сонсогдсонгүй.",
                        "No speech detected."
                    )
                    SpeechRecognizer.ERROR_AUDIO -> AppLanguagePrefs.pick(
                        "Микрофоны бичлэгт алдаа гарлаа.",
                        "Microphone audio recording error."
                    )
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                        AppLanguagePrefs.pick(
                            "Сүлжээгүй тул дуу таних ажиллахгүй байна. Доорх талбарт бичээд шалгаж болно.",
                            "Speech recognition needs internet here. You can type your answer below to check."
                        )
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS ->
                        AppLanguagePrefs.pick(
                            "Микрофоны зөвшөөрөл олгогдоогүй байна.",
                            "Microphone permission not granted."
                        )
                    else -> AppLanguagePrefs.pick(
                        "Дуудлага шалгахад алдаа гарлаа (код: $error).",
                        "Speech check error (code: $error)."
                    )
                }
                onError(message)
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val top = matches?.firstOrNull().orEmpty()
                if (top.isNotBlank()) {
                    onResult(top)
                } else {
                    onError("Үр дүн хоосон байна. Дахин оролдоно уу.")
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    .orEmpty()
                if (partial.isNotBlank()) {
                    onPartial(partial)
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, language.localeTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, language.localeTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            if (preferOffline) {
                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            }
        }

        try {
            recognizer.startListening(intent)
        } catch (t: Throwable) {
            Log.e(TAG, "Failed to start speech recognizer", t)
            onError(t.localizedMessage ?: "Микрофон асаахад алдаа гарлаа.")
            runCatching { recognizer.destroy() }
            return null
        }

        return recognizer
    }

    fun release() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }

    companion object {
        private const val TAG = "LanguageSpeechManager"

        fun matchesSpokenText(spoken: String, expected: String): Boolean {
            val cleanSpoken = normalizeForSpeechCompare(spoken)
            val cleanExpected = normalizeForSpeechCompare(expected)
            if (cleanSpoken.isEmpty() || cleanExpected.isEmpty()) return false
            if (cleanSpoken.contains(cleanExpected) || cleanExpected.contains(cleanSpoken)) return true

            val expectedTokens = cleanExpected.split(" ").filter { it.isNotBlank() }
            if (expectedTokens.size > 1) {
                val matched = expectedTokens.count { cleanSpoken.contains(it) }
                return matched * 2 >= expectedTokens.size
            }
            return levenshteinDistance(cleanSpoken, cleanExpected) <= (cleanExpected.length / 3).coerceAtLeast(1)
        }

        private fun normalizeForSpeechCompare(input: String): String =
            input.lowercase(Locale.ROOT)
                .replace(Regex("[^\\p{L}\\p{N}\\s]"), "")
                .replace(Regex("\\s+"), " ")
                .trim()

        private fun levenshteinDistance(a: String, b: String): Int {
            val dp = Array(a.length + 1) { IntArray(b.length + 1) }
            for (i in 0..a.length) dp[i][0] = i
            for (j in 0..b.length) dp[0][j] = j
            for (i in 1..a.length) {
                for (j in 1..b.length) {
                    val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                    dp[i][j] = minOf(
                        dp[i - 1][j] + 1,
                        dp[i][j - 1] + 1,
                        dp[i - 1][j - 1] + cost
                    )
                }
            }
            return dp[a.length][b.length]
        }
    }
}
