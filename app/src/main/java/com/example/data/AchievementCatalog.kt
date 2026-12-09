package com.example.data

import com.example.model.LanguageProgress
import com.example.model.UserProfile
import com.example.model.VocabProgress

enum class BadgeCategory(
    val labelMn: String,
    val labelEn: String
) {
    VOCABULARY("Үгсийн сан", "Vocabulary"),
    STREAK("Цуваа", "Streaks"),
    MASTERY("Хичээл & XP", "Lessons & XP")
}

enum class BadgeTier(
    val labelMn: String,
    val labelEn: String
) {
    BRONZE("Хүрэл", "Bronze"),
    SILVER("Мөнгө", "Silver"),
    GOLD("Алт", "Gold"),
    EMERALD("Маргад", "Emerald")
}

enum class BadgeIconKey {
    WORD_SPARK,
    WORD_BOOK,
    WORD_STACK,
    LEXICON_HERO,
    WORDS_100,
    STREAK_3,
    STREAK_7,
    STREAK_30,
    FIRST_LESSON,
    TEN_LESSONS,
    POLYGLOT,
    XP_MASTER
}

data class BadgeDefinition(
    val id: String,
    val category: BadgeCategory,
    val tier: BadgeTier,
    val iconKey: BadgeIconKey,
    val titleMn: String,
    val titleEn: String,
    val descriptionMn: String,
    val descriptionEn: String,
    val targetValue: Long
)

data class EvaluatedBadge(
    val definition: BadgeDefinition,
    val currentValue: Long,
    val isUnlocked: Boolean
) {
    val cappedCurrent: Long
        get() = currentValue.coerceIn(0L, definition.targetValue)

    val progressFraction: Float
        get() = if (definition.targetValue <= 0L) {
            1f
        } else {
            (currentValue.toFloat() / definition.targetValue.toFloat()).coerceIn(0f, 1f)
        }
}

object AchievementCatalog {

    val allBadges: List<BadgeDefinition> = listOf(
        // Vocabulary milestones
        BadgeDefinition(
            id = "vocab_1",
            category = BadgeCategory.VOCABULARY,
            tier = BadgeTier.BRONZE,
            iconKey = BadgeIconKey.WORD_SPARK,
            titleMn = "Анхны үг",
            titleEn = "First Word",
            descriptionMn = "Эхний 1 үгийг флаш картаар бүрэн цээжлэх",
            descriptionEn = "Master your very first vocabulary word",
            targetValue = 1L
        ),
        BadgeDefinition(
            id = "vocab_10",
            category = BadgeCategory.VOCABULARY,
            tier = BadgeTier.BRONZE,
            iconKey = BadgeIconKey.WORD_BOOK,
            titleMn = "10 үг сурсан",
            titleEn = "10 Words Learned",
            descriptionMn = "10 үгийг бүрэн цээжилж үгсийн сангаа эхлүүлэх",
            descriptionEn = "Master 10 vocabulary words with flashcards",
            targetValue = 10L
        ),
        BadgeDefinition(
            id = "vocab_25",
            category = BadgeCategory.VOCABULARY,
            tier = BadgeTier.SILVER,
            iconKey = BadgeIconKey.WORD_STACK,
            titleMn = "25 үгийн сан",
            titleEn = "25 Words Collector",
            descriptionMn = "25 үгийг цээжилж өдөр тутмын ярианд бэлэн болох",
            descriptionEn = "Master 25 words across your flashcard decks",
            targetValue = 25L
        ),
        BadgeDefinition(
            id = "vocab_50",
            category = BadgeCategory.VOCABULARY,
            tier = BadgeTier.GOLD,
            iconKey = BadgeIconKey.LEXICON_HERO,
            titleMn = "50 үгийн баатар",
            titleEn = "50 Words Hero",
            descriptionMn = "50 үгийг амжилттай цээжлэн баталгаажуулах",
            descriptionEn = "Master 50 vocabulary words in your decks",
            targetValue = 50L
        ),
        BadgeDefinition(
            id = "vocab_100",
            category = BadgeCategory.VOCABULARY,
            tier = BadgeTier.EMERALD,
            iconKey = BadgeIconKey.WORDS_100,
            titleMn = "100 үг сурсан",
            titleEn = "100 Words Learned",
            descriptionMn = "100 шинэ үгийг бүрэн цээжилж дээд амжилт тогтоох",
            descriptionEn = "Reach the 100 mastered vocabulary words milestone",
            targetValue = 100L
        ),

        // Streak milestones
        BadgeDefinition(
            id = "streak_3",
            category = BadgeCategory.STREAK,
            tier = BadgeTier.BRONZE,
            iconKey = BadgeIconKey.STREAK_3,
            titleMn = "3 өдрийн цуваа",
            titleEn = "3-Day Streak",
            descriptionMn = "3 өдөр дараалан хичээл хийж дадал хэвшүүлэх",
            descriptionEn = "Practice for 3 consecutive days",
            targetValue = 3L
        ),
        BadgeDefinition(
            id = "streak_7",
            category = BadgeCategory.STREAK,
            tier = BadgeTier.GOLD,
            iconKey = BadgeIconKey.STREAK_7,
            titleMn = "7 өдрийн цуваа",
            titleEn = "7-Day Streak",
            descriptionMn = "Бүтэн долоо хоног алгасалгүй давтах",
            descriptionEn = "Maintain a full 7-day learning streak",
            targetValue = 7L
        ),
        BadgeDefinition(
            id = "streak_30",
            category = BadgeCategory.STREAK,
            tier = BadgeTier.EMERALD,
            iconKey = BadgeIconKey.STREAK_30,
            titleMn = "30 өдрийн тууштай",
            titleEn = "30-Day Legend",
            descriptionMn = "Сарын турш тасралтгүй өдөр бүр суралцах",
            descriptionEn = "Keep learning every day for 30 days straight",
            targetValue = 30L
        ),

        // Lessons, Polyglot & XP milestones
        BadgeDefinition(
            id = "lesson_1",
            category = BadgeCategory.MASTERY,
            tier = BadgeTier.BRONZE,
            iconKey = BadgeIconKey.FIRST_LESSON,
            titleMn = "Анхны хичээл",
            titleEn = "First Lesson",
            descriptionMn = "Эхний хичээлийг амжилттай дуусгах",
            descriptionEn = "Complete your first interactive lesson",
            targetValue = 1L
        ),
        BadgeDefinition(
            id = "lesson_10",
            category = BadgeCategory.MASTERY,
            tier = BadgeTier.SILVER,
            iconKey = BadgeIconKey.TEN_LESSONS,
            titleMn = "10 хичээлийн зам",
            titleEn = "10 Lessons Done",
            descriptionMn = "Нийт 10 хичээлийг амжилттай давах",
            descriptionEn = "Complete 10 lessons across languages",
            targetValue = 10L
        ),
        BadgeDefinition(
            id = "polyglot_2",
            category = BadgeCategory.MASTERY,
            tier = BadgeTier.GOLD,
            iconKey = BadgeIconKey.POLYGLOT,
            titleMn = "Олон хэлтэн",
            titleEn = "Polyglot Spark",
            descriptionMn = "2 ба түүнээс олон хэл дээр дасгал хийх",
            descriptionEn = "Earn XP or complete lessons in 2+ languages",
            targetValue = 2L
        ),
        BadgeDefinition(
            id = "xp_500",
            category = BadgeCategory.MASTERY,
            tier = BadgeTier.EMERALD,
            iconKey = BadgeIconKey.XP_MASTER,
            titleMn = "500 XP Аянчин",
            titleEn = "500 XP Voyager",
            descriptionMn = "Нийт 500 оноо (XP) цуглуулах",
            descriptionEn = "Collect 500 total XP across your journey",
            targetValue = 500L
        )
    )

    fun evaluateAll(
        profile: UserProfile,
        languageProgressMap: Map<String, LanguageProgress>,
        vocabProgressMap: Map<String, VocabProgress>
    ): List<EvaluatedBadge> {
        val masteredWords = vocabProgressMap.values
            .count { it.mastery == "mastered" && it.languageCode != "math" }
            .toLong()
        val streakDays = profile.streakDays.coerceAtLeast(0L)
        val totalForeignLessons = languageProgressMap.entries
            .filter { it.key != "math" }
            .sumOf { it.value.lessonsCompletedCount.coerceAtLeast(0L) }
        val activeLanguagesCount = (
            languageProgressMap.entries
                .filter { (code, prog) -> code != "math" && (prog.xp > 0L || prog.lessonsCompletedCount > 0L) }
                .map { it.key } +
                vocabProgressMap.values
                    .filter { it.languageCode.isNotBlank() && it.languageCode != "math" && it.reviewCount > 0L }
                    .map { it.languageCode }
            ).distinct().size.toLong()
        val totalXp = profile.totalXp.coerceAtLeast(0L)

        return allBadges.map { def ->
            val current = when (def.category) {
                BadgeCategory.VOCABULARY -> masteredWords
                BadgeCategory.STREAK -> streakDays
                BadgeCategory.MASTERY -> when (def.id) {
                    "polyglot_2" -> activeLanguagesCount
                    "xp_500" -> totalXp
                    else -> totalForeignLessons
                }
            }
            EvaluatedBadge(
                definition = def,
                currentValue = current,
                isUnlocked = current >= def.targetValue
            )
        }
    }

    fun unlockedIds(
        profile: UserProfile,
        languageProgressMap: Map<String, LanguageProgress>,
        vocabProgressMap: Map<String, VocabProgress>
    ): Set<String> = evaluateAll(profile, languageProgressMap, vocabProgressMap)
        .filter { it.isUnlocked }
        .map { it.definition.id }
        .toSet()

    fun newlyUnlockedBadges(
        seenBadgeIds: Set<String>,
        evaluatedBadges: List<EvaluatedBadge>
    ): List<BadgeDefinition> = evaluatedBadges
        .filter { it.isUnlocked && it.definition.id !in seenBadgeIds }
        .map { it.definition }
}
