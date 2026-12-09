package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Locale

data class TargetLanguage(
    val code: String,
    val nameMn: String,
    val nativeName: String,
    val flagEmoji: String,
    val localeTag: String,
    val regionMn: String,
    val scriptHintMn: String,
    val isPrebuilt: Boolean = false,
    val isCustom: Boolean = false
) {
    fun toLocale(): Locale = Locale.forLanguageTag(localeTag)

    companion object {
        val EN = TargetLanguage("en", "Англи хэл", "English", "🇬🇧", "en-US", "Европ ба Америк", "Олон улсын харилцааны хэл", isPrebuilt = true)
        val KO = TargetLanguage("ko", "Солонгос хэл", "한국어", "🇰🇷", "ko-KR", "Ази", "Хангыл бичиг ба эелдэг хэллэг", isPrebuilt = true)
        val JA = TargetLanguage("ja", "Япон хэл", "日本語", "🇯🇵", "ja-JP", "Ази", "Хирагана, Катакана ба Канзи", isPrebuilt = true)
        val ZH = TargetLanguage("zh", "Хятад хэл", "中文", "🇨🇳", "zh-CN", "Ази", "Ханз ба 4 өнгөний дуудлага", isPrebuilt = true)
        val DE = TargetLanguage("de", "Герман хэл", "Deutsch", "🇩🇪", "de-DE", "Европ", "Нарийн дүрэм ба цэгцтэй бүтэц", isPrebuilt = true)
        val FR = TargetLanguage("fr", "Франц хэл", "Français", "🇫🇷", "fr-FR", "Европ", "Уянгалаг дуудлага ба соёлын хэл", isPrebuilt = true)
    }
}

enum class ExerciseType {
    MULTIPLE_CHOICE,
    LISTEN_CHOICE,
    SENTENCE_BUILD,
    SPEAK_CHECK
}

data class LessonExercise(
    val id: String,
    val type: ExerciseType,
    val promptMn: String,
    val targetText: String,
    val transliteration: String = "",
    val grammarNoteMn: String = "",
    val options: List<String> = emptyList(),
    val correctAnswer: String,
    val wordBank: List<String> = emptyList(),
    val expectedSpeechText: String = targetText
)

data class LessonModule(
    val id: String,
    val languageCode: String,
    val order: Int,
    val titleMn: String,
    val subtitleMn: String,
    val xpReward: Int,
    val culturalTipMn: String,
    val exercises: List<LessonExercise>
)

data class FlashcardItem(
    val id: String,
    val languageCode: String,
    val categoryMn: String,
    val targetWord: String,
    val transliteration: String,
    val meaningMn: String,
    val exampleTarget: String,
    val exampleMn: String
)

data class TutorScenario(
    val id: String,
    val titleMn: String,
    val subtitleMn: String,
    val promptHint: String
)

data class GeneratedCoursePack(
    val languageCode: String,
    val lessons: List<LessonModule>,
    val flashcards: List<FlashcardItem>
)

enum class ProficiencyLevel(
    val code: String,
    val labelMn: String,
    val labelEn: String,
    val descriptionMn: String,
    val descriptionEn: String
) {
    A1(
        code = "A1",
        labelMn = "Анхан шат",
        labelEn = "Beginner",
        descriptionMn = "Цагаан толгой, мэндчилгээ, өдөр тутмын суурь үгсээс эхэлнэ.",
        descriptionEn = "Starts from core greetings, essential words, and basics."
    ),
    A2(
        code = "A2",
        labelMn = "Суурь шат",
        labelEn = "Elementary",
        descriptionMn = "Өдөр тутмын энгийн харилцаа, аялал болон захиалгын хэллэгүүдийг бататгана.",
        descriptionEn = "Builds everyday conversations, café ordering, and travel phrases."
    ),
    B1(
        code = "B1",
        labelMn = "Дунд шат",
        labelEn = "Intermediate",
        descriptionMn = "Өгүүлбэр угсрах, дүрмийн ялгаа болон чөлөөт яриагаар гүнзгийрүүлнэ.",
        descriptionEn = "Deepens sentence grammar, nuances, and interactive AI conversation."
    ),
    B2(
        code = "B2",
        labelMn = "Ахисан шат",
        labelEn = "Upper-Intermediate",
        descriptionMn = "Бодит амьдралын чөлөөт яриа, баялаг үгийн сан болон ахисан дадлагад төвлөрнө.",
        descriptionEn = "Focuses on fluent dialogue, rich vocabulary, and advanced practice."
    );

    fun localizedTitle(isEnglish: Boolean): String =
        if (isEnglish) "$code • $labelEn" else "$code • $labelMn"

    fun localizedDescription(isEnglish: Boolean): String =
        if (isEnglish) descriptionEn else descriptionMn

    companion object {
        fun fromCode(code: String?): ProficiencyLevel =
            entries.firstOrNull { it.code.equals(code?.trim(), ignoreCase = true) } ?: A1
    }
}

data class PlacementQuestion(
    val id: String,
    val targetLevel: ProficiencyLevel,
    val prompt: String,
    val targetSnippet: String = "",
    val options: List<String>,
    val correctAnswer: String,
    val explanation: String = ""
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val selectedLanguageCode: String = "en",
    val proficiencyLevel: String = "A1",
    val onboardingCompleted: Boolean = false,
    val totalXp: Long = 0L,
    val streakDays: Long = 0L,
    val lastPracticeDate: String = "",
    val dailyGoalXp: Long = 50L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomLanguageRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val languageCode: String = "",
    val nameMn: String = "",
    val nativeName: String = "",
    val flagEmoji: String = "🌍",
    val localeTag: String = "en-US",
    val regionMn: String = "Бусад",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toTargetLanguage(): TargetLanguage = TargetLanguage(
        code = languageCode.ifBlank { id },
        nameMn = nameMn,
        nativeName = nativeName.ifBlank { nameMn },
        flagEmoji = flagEmoji.ifBlank { "🌍" },
        localeTag = localeTag.ifBlank { "en-US" },
        regionMn = regionMn.ifBlank { "Бусад" },
        scriptHintMn = "Хэрэглэгчийн нэмсэн дэлхийн хэл",
        isPrebuilt = false,
        isCustom = true
    )
}

@Keep
@IgnoreExtraProperties
data class LanguageProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val languageCode: String = "en",
    val xp: Long = 0L,
    val completedLessonIds: List<String> = emptyList(),
    val lessonsCompletedCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VocabProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val languageCode: String = "en",
    val mastery: String = "new",
    val reviewCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TutorMessageRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val languageCode: String = "en",
    val topicId: String = "general",
    val role: String = "user",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
