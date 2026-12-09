package com.example

import com.example.data.AchievementCatalog
import com.example.data.CurriculumCatalog
import com.example.data.MathCatalog
import com.example.data.MathDifficulty
import com.example.data.MathTopic
import com.example.data.OfflineAiEngine
import com.example.data.OfflineStarterCourses
import com.example.data.PlacementTestCatalog
import com.example.data.TutorStreamEvent
import com.example.data.WorldLanguagesCatalog
import com.example.model.ExerciseType
import com.example.model.LanguageProgress
import com.example.model.TargetLanguage
import com.example.model.TutorMessageRecord
import com.example.model.UserProfile
import com.example.model.VocabProgress
import com.example.notifications.PracticeReminderDecision
import com.example.notifications.PracticeReminderScheduler
import com.example.notifications.evaluateReminderAction
import com.example.ui.i18n.AppUiLanguage
import com.example.ui.screens.filterLearnableLanguages
import com.example.ui.screens.filterUsedStudiedLanguages
import com.example.ui.screens.isLessonStageUnlocked
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

/**
 * Local unit tests for NomadicLingo curriculum, offline AI, and placement logic.
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun curriculumAndStarterOptions_areShuffledAcrossPositions() {
    val firstIndices = mutableSetOf<Int>()
    repeat(12) {
      val enLessons = CurriculumCatalog.lessonsForLanguage("en")
      enLessons.flatMap { it.exercises }
        .filter { it.type == ExerciseType.MULTIPLE_CHOICE || it.type == ExerciseType.LISTEN_CHOICE }
        .forEach { ex ->
          assertTrue("Correct answer must exist in options", ex.options.contains(ex.correctAnswer))
          firstIndices.add(ex.options.indexOf(ex.correctAnswer))
        }
    }
    assertTrue("Expected correct answers across multiple indices, got $firstIndices", firstIndices.size > 1)

    val starterIndices = mutableSetOf<Int>()
    repeat(12) {
      val koStarter = OfflineStarterCourses.getStarterCourse("ko", AppUiLanguage.MN)
      assertNotNull(koStarter)
      koStarter!!.lessons.flatMap { it.exercises }
        .filter { it.type == ExerciseType.MULTIPLE_CHOICE || it.type == ExerciseType.LISTEN_CHOICE }
        .forEach { ex ->
          assertTrue(ex.options.contains(ex.correctAnswer))
          starterIndices.add(ex.options.indexOf(ex.correctAnswer))
        }
    }
    assertTrue("Expected starter answers across multiple indices, got $starterIndices", starterIndices.size > 1)
  }

  @Test
  fun placementQuestions_curatedOptionsAreShuffledAndValid() {
    val indices = mutableSetOf<Int>()
    repeat(12) {
      val questions = PlacementTestCatalog.questionsForLanguage(TargetLanguage.EN, AppUiLanguage.MN)
      assertTrue(questions.isNotEmpty())
      questions.forEach { q ->
        assertTrue("Placement question must contain correctAnswer in options", q.options.contains(q.correctAnswer))
        indices.add(q.options.indexOf(q.correctAnswer))
      }
    }
    assertTrue("Expected placement answers across multiple indices, got $indices", indices.size > 1)
  }

  @Test
  fun lessonStages_unlockStrictlyOneByOne() {
    val lessons = CurriculumCatalog.lessonsForLanguage("en")
    assertTrue(lessons.size >= 3)

    // Initially only stage 1 (index 0) is unlocked
    assertTrue(isLessonStageUnlocked(0, lessons, emptySet()))
    assertFalse(isLessonStageUnlocked(1, lessons, emptySet()))
    assertFalse(isLessonStageUnlocked(2, lessons, emptySet()))

    // Completing stage 1 unlocks stage 2, while stage 3 remains locked
    val afterStage1 = setOf(lessons[0].id)
    assertTrue(isLessonStageUnlocked(0, lessons, afterStage1))
    assertTrue(isLessonStageUnlocked(1, lessons, afterStage1))
    assertFalse(isLessonStageUnlocked(2, lessons, afterStage1))

    // Completing stage 2 unlocks stage 3
    val afterStage2 = setOf(lessons[0].id, lessons[1].id)
    assertTrue(isLessonStageUnlocked(2, lessons, afterStage2))
  }

  @Test
  fun learnableLanguageSearch_matchesMongolianEnglishNativeAndCode() {
    val all = WorldLanguagesCatalog.allLanguages
    assertTrue(filterLearnableLanguages(all, "Солонгос").any { it.code == "ko" })
    assertTrue(filterLearnableLanguages(all, "japanese").any { it.code == "ja" })
    assertTrue(filterLearnableLanguages(all, "Español").any { it.code == "es" })
    assertTrue(filterLearnableLanguages(all, "fr").any { it.code == "fr" })
    assertTrue(filterLearnableLanguages(all, "   ").isEmpty())
  }

  @Test
  fun offlineAiEngine_answersOfflineQueriesAndAdvancesScenarios() = runBlocking {
    val engine = OfflineAiEngine(context = null, aiCourseGenerator = null, streamDelayMs = 0L)
    val greetings = CurriculumCatalog.tutorScenarios.first { it.id == "greetings" }
    val cafe = CurriculumCatalog.tutorScenarios.first { it.id == "cafe" }
    val daily = CurriculumCatalog.tutorScenarios.first { it.id == "daily" }

    val koEvents = engine.streamOfflineReply(
      language = TargetLanguage.KO,
      scenario = greetings,
      history = emptyList(),
      userMessage = "Анх уулзахдаа ямар эелдэг үг хэлдэг вэ?",
      uiLang = AppUiLanguage.MN
    ).toList()
    val koReply = (koEvents.last() as TutorStreamEvent.Completed).fullText
    assertTrue("Expected MN translation section in $koReply", koReply.contains("🇲🇳 Орчуулга:"))

    val jaEvents = engine.streamOfflineReply(
      language = TargetLanguage.JA,
      scenario = cafe,
      history = emptyList(),
      userMessage = "Could I have some water, please?",
      uiLang = AppUiLanguage.EN
    ).toList()
    val jaReply = (jaEvents.last() as TutorStreamEvent.Completed).fullText
    assertTrue("Expected EN translation section in $jaReply", jaReply.contains("🇬🇧 Translation:"))
    assertTrue("Expected Japanese water phrase in $jaReply", jaReply.contains("お水"))

    val threePhrasesEvents = engine.streamOfflineReply(
      language = TargetLanguage.EN,
      scenario = daily,
      history = emptyList(),
      userMessage = "Өнөөдөр надад 3 хэрэгтэй өдөр тутмын хэллэг зааж өгөөч.",
      uiLang = AppUiLanguage.MN
    ).toList()
    val threeReply = (threePhrasesEvents.last() as TutorStreamEvent.Completed).fullText
    assertTrue("Expected 3 numbered phrases in $threeReply", threeReply.contains("1.") && threeReply.contains("3."))

    val turn1 = (engine.streamOfflineReply(
      language = TargetLanguage.DE,
      scenario = cafe,
      history = emptyList(),
      userMessage = "Let's practice",
      uiLang = AppUiLanguage.EN
    ).toList().last() as TutorStreamEvent.Completed).fullText
    val turn2 = (engine.streamOfflineReply(
      language = TargetLanguage.DE,
      scenario = cafe,
      history = listOf(TutorMessageRecord(id = "m1", role = "model", text = turn1)),
      userMessage = "Next one please",
      uiLang = AppUiLanguage.EN
    ).toList().last() as TutorStreamEvent.Completed).fullText
    assertNotEquals("Expected follow-up turn to progress beyond first phrase", turn1, turn2)

    val customLang = TargetLanguage("sw", "Суахили", "Kiswahili", "🇰🇪", "sw-KE", "Африк", "Латин бичиг")
    val uncachedEvents = engine.streamOfflineReply(
      language = customLang,
      scenario = greetings,
      history = emptyList(),
      userMessage = "Сайн уу",
      uiLang = AppUiLanguage.MN
    ).toList()
    assertTrue(uncachedEvents.last() is TutorStreamEvent.Completed)
  }

  @Test
  fun mathCatalog_generatesValidQuestionsAcrossTopicsAndShufflesOptions() {
    val answerPositions = mutableSetOf<Int>()
    for (topic in MathTopic.entries) {
      for (difficulty in MathDifficulty.entries) {
        val questions = MathCatalog.generatePracticeSet(topic, difficulty, count = 8)
        assertEquals(8, questions.size)
        questions.forEach { q ->
          assertEquals(4, q.options.size)
          assertEquals(4, q.options.distinct().size)
          assertTrue(
            "Correct answer ${q.correctAnswer} missing from ${q.options} for ${q.expression}",
            q.options.contains(q.correctAnswer)
          )
          answerPositions.add(q.options.indexOf(q.correctAnswer))
          assertTrue(q.explanationMn.isNotBlank())
          assertTrue(q.explanationEn.isNotBlank())
        }
      }
      assertTrue(
        "Expected formula cards for $topic",
        MathCatalog.formulaCards.any { it.topic == topic }
      )
    }
    assertTrue("Expected shuffled math options across indices, got $answerPositions", answerPositions.size > 1)
  }

  @Test
  fun studiedLanguages_includesOnlyPracticedLanguages() {
    val empty = filterUsedStudiedLanguages(
      selectedLanguage = TargetLanguage.EN,
      customLanguages = listOf(TargetLanguage("sw", "Суахили", "Kiswahili", "🇰🇪", "sw-KE", "Африк", "")),
      languageProgressMap = mapOf("math" to LanguageProgress(languageCode = "math", xp = 120L, lessonsCompletedCount = 2L)),
      vocabProgressMap = emptyMap()
    )
    assertTrue("Expected empty when no foreign language has progress", empty.isEmpty())

    val studied = filterUsedStudiedLanguages(
      selectedLanguage = TargetLanguage.KO,
      customLanguages = emptyList(),
      languageProgressMap = mapOf(
        "en" to LanguageProgress(languageCode = "en", xp = 90L, lessonsCompletedCount = 2L),
        "ko" to LanguageProgress(languageCode = "ko", xp = 45L, lessonsCompletedCount = 1L),
        "fr" to LanguageProgress(languageCode = "fr", xp = 0L, lessonsCompletedCount = 0L),
        "math" to LanguageProgress(languageCode = "math", xp = 80L, lessonsCompletedCount = 1L)
      ),
      vocabProgressMap = mapOf(
        "ja_1" to VocabProgress(id = "ja_1", languageCode = "ja", mastery = "learning", reviewCount = 2L),
        "de_0" to VocabProgress(id = "de_0", languageCode = "de", mastery = "learning", reviewCount = 0L)
      )
    )
    assertEquals(listOf("ko", "en", "ja"), studied.map { it.code })
  }

  @Test
  fun achievementCatalog_tracksVocabularyAndStreakMilestones() {
    val hundredMasteredVocab = (1..100).associate { idx ->
      "en_w_$idx" to VocabProgress(
        id = "en_w_$idx",
        languageCode = "en",
        mastery = "mastered",
        reviewCount = 1L
      )
    } + mapOf(
      // Math formula cards should not count as foreign-language vocabulary words
      "math_f_1" to VocabProgress(id = "math_f_1", languageCode = "math", mastery = "mastered", reviewCount = 1L)
    )

    val profile = UserProfile(
      userId = "u1",
      displayName = "Bat",
      totalXp = 550L,
      streakDays = 7L
    )
    val langProgress = mapOf(
      "en" to LanguageProgress(languageCode = "en", xp = 400L, lessonsCompletedCount = 8L),
      "ko" to LanguageProgress(languageCode = "ko", xp = 150L, lessonsCompletedCount = 2L)
    )

    val evaluated = AchievementCatalog.evaluateAll(profile, langProgress, hundredMasteredVocab)
    val unlocked = evaluated.filter { it.isUnlocked }.map { it.definition.id }.toSet()

    assertTrue(unlocked.contains("vocab_1"))
    assertTrue(unlocked.contains("vocab_10"))
    assertTrue(unlocked.contains("vocab_25"))
    assertTrue(unlocked.contains("vocab_50"))
    assertTrue(unlocked.contains("vocab_100"))
    assertTrue(unlocked.contains("streak_3"))
    assertTrue(unlocked.contains("streak_7"))
    assertFalse(unlocked.contains("streak_30"))
    assertTrue(unlocked.contains("lesson_1"))
    assertTrue(unlocked.contains("lesson_10"))
    assertTrue(unlocked.contains("polyglot_2"))
    assertTrue(unlocked.contains("xp_500"))

    val fresh = AchievementCatalog.newlyUnlockedBadges(
      seenBadgeIds = setOf("vocab_1", "vocab_10", "streak_3"),
      evaluatedBadges = evaluated
    ).map { it.id }
    assertTrue(fresh.contains("vocab_100"))
    assertTrue(fresh.contains("streak_7"))
    assertFalse(fresh.contains("vocab_1"))
  }

  @Test
  fun appThemeMode_parsesLightDarkAndDeviceCodes() {
    assertEquals(AppThemeMode.LIGHT, AppThemeMode.fromCode("light"))
    assertEquals(AppThemeMode.DARK, AppThemeMode.fromCode("dark"))
    assertEquals(AppThemeMode.SYSTEM, AppThemeMode.fromCode("device"))
    assertEquals(AppThemeMode.SYSTEM, AppThemeMode.fromCode(null))
  }

  @Test
  fun practiceReminder_evaluates24HourInactivityThresholds() {
    val threshold = PracticeReminderScheduler.INACTIVITY_THRESHOLD_MS
    val t0 = 1_700_000_000_000L

    // Disabled cancels scheduling
    assertEquals(
      PracticeReminderDecision.Cancel,
      evaluateReminderAction(
        enabled = false,
        lastOpenTimestampMs = t0,
        nowMs = t0 + threshold + 1_000L,
        alreadySentForLastOpen = false
      )
    )

    // Before 24 hours: schedules for t0 + 24h
    assertEquals(
      PracticeReminderDecision.ScheduleAt(t0 + threshold),
      evaluateReminderAction(
        enabled = true,
        lastOpenTimestampMs = t0,
        nowMs = t0 + (threshold / 2L),
        alreadySentForLastOpen = false
      )
    )

    // At or past 24 hours without prior notification: notifies immediately
    assertEquals(
      PracticeReminderDecision.NotifyNow,
      evaluateReminderAction(
        enabled = true,
        lastOpenTimestampMs = t0,
        nowMs = t0 + threshold + 60_000L,
        alreadySentForLastOpen = false
      )
    )

    // Already notified for this inactivity window: skips duplicates
    assertEquals(
      PracticeReminderDecision.SkipAlreadyNotified,
      evaluateReminderAction(
        enabled = true,
        lastOpenTimestampMs = t0,
        nowMs = t0 + threshold + 120_000L,
        alreadySentForLastOpen = true
      )
    )
  }

  @Test
  fun firebaseRuntime_returnsNullSafelyWhenUninitialized() {
    assertFalse(com.example.firebase.FirebaseRuntime.isInitialized())
    assertNull(com.example.firebase.FirebaseRuntime.authOrNull())
  }
}
