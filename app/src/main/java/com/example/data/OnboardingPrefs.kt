package com.example.data

import android.content.Context
import androidx.core.content.edit
import com.example.model.ProficiencyLevel

/**
 * Lightweight per-user local cache for onboarding completion, selected language, and level
 * so returning learners never experience UI flicker while waiting for Firestore snapshots.
 */
object OnboardingPrefs {
    private const val PREFS_NAME = "nomadic_lingo_onboarding_prefs"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun hasEntry(context: Context, userId: String): Boolean =
        prefs(context).contains("completed_$userId")

    fun isCompleted(context: Context, userId: String): Boolean =
        prefs(context).getBoolean("completed_$userId", false)

    fun savedLanguageCode(context: Context, userId: String): String =
        prefs(context).getString("lang_$userId", "en") ?: "en"

    fun savedLevelCode(context: Context, userId: String): String =
        ProficiencyLevel.fromCode(prefs(context).getString("level_$userId", "A1")).code

    fun markCompleted(
        context: Context,
        userId: String,
        languageCode: String,
        levelCode: String
    ) {
        prefs(context).edit {
            putBoolean("completed_$userId", true)
            putString("lang_$userId", languageCode)
            putString("level_$userId", ProficiencyLevel.fromCode(levelCode).code)
        }
    }
}
