package com.example.data

import com.example.model.LanguageProgress
import com.example.model.TargetLanguage
import com.example.model.TutorMessageRecord
import com.example.model.UserProfile
import com.example.model.VocabProgress
import kotlinx.coroutines.flow.Flow

interface LearningDataSource {
    fun observeUserProfile(userId: String): Flow<UserProfile?>
    fun observeCustomLanguages(userId: String): Flow<List<TargetLanguage>>
    fun observeLanguageProgress(userId: String): Flow<Map<String, LanguageProgress>>
    fun observeVocabProgress(userId: String): Flow<Map<String, VocabProgress>>
    fun observeTutorMessages(userId: String, languageCode: String): Flow<List<TutorMessageRecord>>

    suspend fun ensureUserProfile(userId: String, displayName: String?): Result<Unit>
    suspend fun completeOnboardingAssessment(
        userId: String,
        languageCode: String,
        proficiencyLevel: String,
        bonusXp: Long
    ): Result<Unit>
    suspend fun addCustomLanguage(userId: String, language: TargetLanguage): Result<Unit>
    suspend fun selectLanguage(userId: String, languageCode: String): Result<Unit>
    suspend fun updateDailyGoal(userId: String, dailyGoalXp: Long): Result<Unit>
    suspend fun completeLesson(
        userId: String,
        languageCode: String,
        lessonId: String,
        earnedXp: Long
    ): Result<Unit>
    suspend fun recordFlashcardReview(
        userId: String,
        languageCode: String,
        cardId: String,
        mastered: Boolean
    ): Result<Unit>
    suspend fun saveTutorMessage(
        userId: String,
        languageCode: String,
        topicId: String,
        role: String,
        text: String
    ): Result<Unit>
    suspend fun clearTutorMessages(userId: String, languageCode: String): Result<Unit>
}
