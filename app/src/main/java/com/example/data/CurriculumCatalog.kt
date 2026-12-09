package com.example.data

import com.example.model.FlashcardItem
import com.example.model.LessonModule
import com.example.model.TargetLanguage
import com.example.model.TutorScenario

object CurriculumCatalog {
    private val allLessons: List<LessonModule> =
        CurriculumLessonsPart1.lessons + CurriculumLessonsPart2.lessons

    val tutorScenarios: List<TutorScenario> = listOf(
        TutorScenario(
            id = "greetings",
            titleMn = "Анхны танилцуулга",
            subtitleMn = "Өөрийгөө танилцуулж, хаанаас ирснээ ярих",
            promptHint = "Танилцуулга болон анхны мэндчилгээний дадлага эхлүүлье."
        ),
        TutorScenario(
            id = "cafe",
            titleMn = "Кафед захиалга өгөх",
            subtitleMn = "Кофе, хоол захиалж үнэ тооцоо асуух",
            promptHint = "Бид одоо кафед байна гэж төсөөлье. Та зөөгч болоод надтай яриа өрнүүлээрэй."
        ),
        TutorScenario(
            id = "travel",
            titleMn = "Аялал ба Зам асуух",
            subtitleMn = "Буудал, галт тэрэг, чиглэл тодруулах",
            promptHint = "Аялалд гараад зам асууж байгаа нөхцөлөөр харилцан яриа хийе."
        ),
        TutorScenario(
            id = "daily",
            titleMn = "Чөлөөт яриа ба Дүрэм",
            subtitleMn = "Сонирхсон үг, өгүүлбэрээ монголоор асуух",
            promptHint = "Өдөр тутмын чөлөөт яриа өрнүүлж, дүрмийн алдааг маань монголоор тайлбарлаж өгөөрэй."
        )
    )

    fun lessonsForLanguage(languageCode: String): List<LessonModule> =
        allLessons
            .filter { it.languageCode == languageCode }
            .sortedBy { it.order }
            .map { it.withShuffledOptions() }

    fun lessonById(lessonId: String): LessonModule? =
        allLessons.firstOrNull { it.id == lessonId }?.withShuffledOptions()

    private fun LessonModule.withShuffledOptions(): LessonModule =
        copy(
            exercises = exercises.map { ex ->
                if (ex.options.size > 1) ex.copy(options = ex.options.shuffled()) else ex
            }
        )

    fun flashcardsForLanguage(languageCode: String): List<FlashcardItem> =
        CurriculumFlashcards.flashcards.filter { it.languageCode == languageCode }

    fun hasPrebuiltContent(languageCode: String): Boolean =
        allLessons.any { it.languageCode == languageCode }

    fun prebuiltLanguageCodes(): Set<String> =
        allLessons.map { it.languageCode }.toSet()

    fun allLanguages(): List<TargetLanguage> = WorldLanguagesCatalog.allLanguages
}
