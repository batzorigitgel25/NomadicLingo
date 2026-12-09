package com.example.data

import android.content.Context
import com.example.firebase.FirestoreProvider
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.model.CustomLanguageRecord
import com.example.model.LanguageProgress
import com.example.model.ProficiencyLevel
import com.example.model.TargetLanguage
import com.example.model.TutorMessageRecord
import com.example.model.UserProfile
import com.example.model.VocabProgress
import com.example.firebase.FirebaseRuntime
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class LearningRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth? = FirebaseRuntime.authOrNull(),
    private val isOnlineProvider: () -> Boolean = { true }
) : LearningDataSource {
    constructor(
        context: Context,
        isOnlineProvider: () -> Boolean = { true }
    ) : this(
        db = FirestoreProvider.getInstance(context),
        auth = FirebaseRuntime.authOrNull(context),
        isOnlineProvider = isOnlineProvider
    )

    private fun requireVerifiedUserId(expectedUserId: String): String {
        val uid = auth?.currentUser?.uid
            ?: throw IllegalStateException("Google эрхээр нэвтэрсэн байх шаардлагатай.")
        check(uid == expectedUserId) { "Хэрэглэгчийн бүртгэл өөрчлөгдсөн байна." }
        return uid
    }

    private fun sanitizeLangCode(code: String): String {
        val clean = code.trim().lowercase(Locale.ROOT)
        require(clean.matches(Regex("^[a-z0-9_\\-]{2,32}$"))) {
            "Хэлний код буруу байна: $code"
        }
        return clean
    }

    private suspend fun getDocumentOfflineSafe(
        docRef: DocumentReference,
        preferCacheIfPresent: Boolean = true
    ): DocumentSnapshot? {
        if (preferCacheIfPresent || !isOnlineProvider()) {
            val cached = try {
                docRef.get(Source.CACHE).await()
            } catch (_: Exception) {
                null
            }
            if (!isOnlineProvider() || (cached != null && cached.exists())) {
                return cached
            }
        }
        return try {
            withTimeoutOrNull(2_000L) {
                docRef.get(Source.DEFAULT).await()
            } ?: try {
                docRef.get(Source.CACHE).await()
            } catch (_: Exception) {
                null
            }
        } catch (e: FirebaseFirestoreException) {
            if (e.code == FirebaseFirestoreException.Code.UNAVAILABLE ||
                e.code == FirebaseFirestoreException.Code.DEADLINE_EXCEEDED
            ) {
                try {
                    docRef.get(Source.CACHE).await()
                } catch (_: Exception) {
                    null
                }
            } else {
                throw e
            }
        }
    }

    private suspend fun <T> awaitWriteOfflineSafe(task: Task<T>) {
        if (!isOnlineProvider()) {
            // Firestore persistent cache records the write locally and syncs automatically once online.
            return
        }
        withTimeoutOrNull(600L) {
            task.await()
        }
    }

    override fun observeUserProfile(userId: String): Flow<UserProfile?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth?.currentUser?.uid == userId) {
                    handleFirestoreError(exceptionToLog, OperationType.GET, "users/$userId")
                }
                throw error
            }

    override fun observeCustomLanguages(userId: String): Flow<List<TargetLanguage>> =
        db.collection("users").document(userId).collection("customLanguages")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    CustomLanguageRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).map { it.toTargetLanguage() }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth?.currentUser?.uid == userId) {
                    handleFirestoreError(
                        exceptionToLog,
                        OperationType.LIST,
                        "users/$userId/customLanguages"
                    )
                }
                throw error
            }

    override fun observeLanguageProgress(userId: String): Flow<Map<String, LanguageProgress>> =
        db.collection("users").document(userId).collection("languageProgress")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    LanguageProgress::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).associateBy { it.languageCode }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth?.currentUser?.uid == userId) {
                    handleFirestoreError(
                        exceptionToLog,
                        OperationType.LIST,
                        "users/$userId/languageProgress"
                    )
                }
                throw error
            }

    override fun observeVocabProgress(userId: String): Flow<Map<String, VocabProgress>> =
        db.collection("users").document(userId).collection("vocabProgress")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    VocabProgress::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).associateBy { it.id }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth?.currentUser?.uid == userId) {
                    handleFirestoreError(
                        exceptionToLog,
                        OperationType.LIST,
                        "users/$userId/vocabProgress"
                    )
                }
                throw error
            }

    override fun observeTutorMessages(userId: String, languageCode: String): Flow<List<TutorMessageRecord>> =
        db.collection("users").document(userId).collection("tutorMessages")
            .whereEqualTo("languageCode", languageCode)
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    TutorMessageRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth?.currentUser?.uid == userId) {
                    handleFirestoreError(
                        exceptionToLog,
                        OperationType.LIST,
                        "users/$userId/tutorMessages"
                    )
                }
                throw error
            }

    override suspend fun ensureUserProfile(userId: String, displayName: String?): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireVerifiedUserId(userId)
            if (!isOnlineProvider()) {
                return Result.success(Unit)
            }
            val docRef = db.collection("users").document(uid)
            val snapshot = getDocumentOfflineSafe(docRef)
            if (snapshot != null && !snapshot.exists()) {
                val safeName = displayName?.trim()?.take(80)?.ifBlank { "Суралцагч" } ?: "Суралцагч"
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "selectedLanguageCode" to TargetLanguage.EN.code,
                    "proficiencyLevel" to ProficiencyLevel.A1.code,
                    "onboardingCompleted" to false,
                    "totalXp" to 0L,
                    "streakDays" to 0L,
                    "lastPracticeDate" to "",
                    "dailyGoalXp" to 50L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                awaitWriteOfflineSafe(docRef.set(payload))
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun completeOnboardingAssessment(
        userId: String,
        languageCode: String,
        proficiencyLevel: String,
        bonusXp: Long
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireVerifiedUserId(userId)
            val safeLang = sanitizeLangCode(languageCode)
            val safeLevel = ProficiencyLevel.fromCode(proficiencyLevel).code
            val safeBonus = bonusXp.coerceIn(0L, 50L)
            val docRef = db.collection("users").document(uid)
            val snap = getDocumentOfflineSafe(docRef)
            if (snap != null && snap.exists()) {
                val updateMap = mutableMapOf<String, Any>(
                    "selectedLanguageCode" to safeLang,
                    "proficiencyLevel" to safeLevel,
                    "onboardingCompleted" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (safeBonus > 0L) {
                    updateMap["totalXp"] = FieldValue.increment(safeBonus)
                }
                awaitWriteOfflineSafe(docRef.update(updateMap))
            } else {
                val safeName = auth?.currentUser?.displayName?.trim()?.take(80)?.ifBlank { "Суралцагч" } ?: "Суралцагч"
                awaitWriteOfflineSafe(
                    docRef.set(
                        mapOf(
                            "userId" to uid,
                            "displayName" to safeName,
                            "selectedLanguageCode" to safeLang,
                            "proficiencyLevel" to safeLevel,
                            "onboardingCompleted" to true,
                            "totalXp" to safeBonus,
                            "streakDays" to 0L,
                            "lastPracticeDate" to "",
                            "dailyGoalXp" to 50L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun addCustomLanguage(userId: String, language: TargetLanguage): Result<Unit> {
        val safeLang = sanitizeLangCode(language.code)
        val path = "users/$userId/customLanguages/$safeLang"
        return try {
            val uid = requireVerifiedUserId(userId)
            val docRef = db.collection("users").document(uid)
                .collection("customLanguages").document(safeLang)
            val snap = getDocumentOfflineSafe(docRef)
            val safeNameMn = language.nameMn.trim().take(60).ifBlank { safeLang }
            val safeNative = language.nativeName.trim().take(60).ifBlank { safeNameMn }
            val safeFlag = language.flagEmoji.trim().take(16).ifBlank { "🌍" }
            val safeLocale = language.localeTag.trim().take(20).ifBlank { "en-US" }
            val safeRegion = language.regionMn.trim().take(40).ifBlank { "Бусад" }

            if (snap != null && snap.exists()) {
                awaitWriteOfflineSafe(
                    docRef.update(
                        mapOf(
                            "nameMn" to safeNameMn,
                            "nativeName" to safeNative,
                            "flagEmoji" to safeFlag,
                            "localeTag" to safeLocale,
                            "regionMn" to safeRegion,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                )
            } else {
                awaitWriteOfflineSafe(
                    docRef.set(
                        mapOf(
                            "userId" to uid,
                            "languageCode" to safeLang,
                            "nameMn" to safeNameMn,
                            "nativeName" to safeNative,
                            "flagEmoji" to safeFlag,
                            "localeTag" to safeLocale,
                            "regionMn" to safeRegion,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun selectLanguage(userId: String, languageCode: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireVerifiedUserId(userId)
            val safeLang = sanitizeLangCode(languageCode)
            val docRef = db.collection("users").document(uid)
            val snap = getDocumentOfflineSafe(docRef)
            if (snap != null && snap.exists()) {
                awaitWriteOfflineSafe(
                    docRef.update(
                        mapOf(
                            "selectedLanguageCode" to safeLang,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun updateDailyGoal(userId: String, dailyGoalXp: Long): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireVerifiedUserId(userId)
            val clampedGoal = dailyGoalXp.coerceIn(10L, 1_000_000L)
            val docRef = db.collection("users").document(uid)
            val snap = getDocumentOfflineSafe(docRef)
            if (snap != null && snap.exists()) {
                awaitWriteOfflineSafe(
                    docRef.update(
                        mapOf(
                            "dailyGoalXp" to clampedGoal,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun completeLesson(
        userId: String,
        languageCode: String,
        lessonId: String,
        earnedXp: Long
    ): Result<Unit> {
        val safeLang = sanitizeLangCode(languageCode)
        val path = "users/$userId/languageProgress/$safeLang"
        return try {
            val uid = requireVerifiedUserId(userId)
            val safeXp = earnedXp.coerceAtLeast(5L)

            val userRef = db.collection("users").document(uid)
            val langRef = userRef.collection("languageProgress").document(safeLang)

            val userSnap = getDocumentOfflineSafe(userRef)
            val currentProfile = userSnap?.toObject(
                UserProfile::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )

            val todayStr = todayDateString()
            val yesterdayStr = yesterdayDateString()
            val prevDate = currentProfile?.lastPracticeDate ?: ""
            val prevStreak = currentProfile?.streakDays ?: 0L
            val newStreak = when (prevDate) {
                todayStr -> if (prevStreak == 0L) 1L else prevStreak
                yesterdayStr -> prevStreak + 1L
                else -> 1L
            }

            if (userSnap != null && userSnap.exists()) {
                awaitWriteOfflineSafe(
                    userRef.update(
                        mapOf(
                            "totalXp" to FieldValue.increment(safeXp),
                            "streakDays" to newStreak,
                            "lastPracticeDate" to todayStr,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                )
            } else {
                awaitWriteOfflineSafe(
                    userRef.set(
                        mapOf(
                            "userId" to uid,
                            "displayName" to (auth?.currentUser?.displayName?.take(80)?.ifBlank { "Суралцагч" } ?: "Суралцагч"),
                            "selectedLanguageCode" to safeLang,
                            "proficiencyLevel" to ProficiencyLevel.A1.code,
                            "onboardingCompleted" to true,
                            "totalXp" to safeXp,
                            "streakDays" to newStreak,
                            "lastPracticeDate" to todayStr,
                            "dailyGoalXp" to 50L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                )
            }

            val langSnap = getDocumentOfflineSafe(langRef)
            if (langSnap != null && langSnap.exists()) {
                val existing = langSnap.toObject(
                    LanguageProgress::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
                val updatedIds = ((existing?.completedLessonIds ?: emptyList()) + lessonId)
                    .distinct()
                awaitWriteOfflineSafe(
                    langRef.update(
                        mapOf(
                            "xp" to FieldValue.increment(safeXp),
                            "completedLessonIds" to updatedIds,
                            "lessonsCompletedCount" to updatedIds.size.toLong(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                )
            } else {
                awaitWriteOfflineSafe(
                    langRef.set(
                        mapOf(
                            "userId" to uid,
                            "languageCode" to safeLang,
                            "xp" to safeXp,
                            "completedLessonIds" to listOf(lessonId),
                            "lessonsCompletedCount" to 1L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                )
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun recordFlashcardReview(
        userId: String,
        languageCode: String,
        cardId: String,
        mastered: Boolean
    ): Result<Unit> {
        val path = "users/$userId/vocabProgress/$cardId"
        return try {
            val uid = requireVerifiedUserId(userId)
            val safeLang = sanitizeLangCode(languageCode)
            require(cardId.matches(Regex("^[a-zA-Z0-9_\\-]{1,128}$"))) {
                "Invalid card ID"
            }
            val mastery = if (mastered) "mastered" else "learning"
            val docRef = db.collection("users").document(uid)
                .collection("vocabProgress").document(cardId)

            val snap = getDocumentOfflineSafe(docRef)
            if (snap != null && snap.exists()) {
                awaitWriteOfflineSafe(
                    docRef.update(
                        mapOf(
                            "mastery" to mastery,
                            "reviewCount" to FieldValue.increment(1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                )
            } else {
                awaitWriteOfflineSafe(
                    docRef.set(
                        mapOf(
                            "userId" to uid,
                            "languageCode" to safeLang,
                            "mastery" to mastery,
                            "reviewCount" to 1L,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                )
            }

            if (mastered) {
                val userRef = db.collection("users").document(uid)
                val userSnap = getDocumentOfflineSafe(userRef)
                if (userSnap != null && userSnap.exists()) {
                    awaitWriteOfflineSafe(
                        userRef.update(
                            mapOf(
                                "totalXp" to FieldValue.increment(5L),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    )
                }
            }

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun saveTutorMessage(
        userId: String,
        languageCode: String,
        topicId: String,
        role: String,
        text: String
    ): Result<Unit> {
        val path = "users/$userId/tutorMessages"
        return try {
            val uid = requireVerifiedUserId(userId)
            val safeLang = sanitizeLangCode(languageCode)
            val safeRole = if (role == "model") "model" else "user"
            val safeTopic = topicId.trim().take(64).ifBlank { "daily" }
            val safeText = text.trim().take(4000).ifBlank { "..." }

            val docRef = db.collection("users").document(uid)
                .collection("tutorMessages").document()

            awaitWriteOfflineSafe(
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "languageCode" to safeLang,
                        "topicId" to safeTopic,
                        "role" to safeRole,
                        "text" to safeText,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun clearTutorMessages(userId: String, languageCode: String): Result<Unit> {
        val path = "users/$userId/tutorMessages"
        return try {
            val uid = requireVerifiedUserId(userId)
            val safeLang = sanitizeLangCode(languageCode)
            val query = db.collection("users").document(uid)
                .collection("tutorMessages")
                .whereEqualTo("languageCode", safeLang)
            val snapshot = if (!isOnlineProvider()) {
                query.get(Source.CACHE).await()
            } else {
                withTimeoutOrNull(4_000L) { query.get(Source.DEFAULT).await() }
                    ?: query.get(Source.CACHE).await()
            }

            for (doc in snapshot.documents) {
                awaitWriteOfflineSafe(doc.reference.delete())
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun todayDateString(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(Date())
    }

    private fun yesterdayDateString(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return fmt.format(cal.time)
    }
}
