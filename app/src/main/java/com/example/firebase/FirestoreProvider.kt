package com.example.firebase

import android.content.Context
import android.util.Log
import com.example.R
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings

object FirestoreProvider {
    private const val TAG = "FirestoreProvider"
    private val lock = Any()
    @Volatile
    private var configured = false

    private fun resolveDatabaseId(appContext: Context): String {
        return runCatching { appContext.getString(R.string.firestore_database_id) }
            .getOrNull()
            ?.takeIf { it.isNotBlank() }
            ?: "(default)"
    }

    fun getInstanceOrNull(context: Context): FirebaseFirestore? {
        val appContext = context.applicationContext
        val databaseId = resolveDatabaseId(appContext)
        val db = FirebaseRuntime.firestoreOrNull(appContext, databaseId) ?: return null
        if (!configured) {
            synchronized(lock) {
                if (!configured) {
                    try {
                        val settings = FirebaseFirestoreSettings.Builder()
                            .setLocalCacheSettings(
                                PersistentCacheSettings.newBuilder()
                                    .setSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
                                    .build()
                            )
                            .build()
                        db.firestoreSettings = settings
                    } catch (e: IllegalStateException) {
                        Log.d(TAG, "Firestore settings already initialized: ${e.message}")
                    } catch (t: Throwable) {
                        Log.w(TAG, "Could not apply unlimited persistent cache settings: ${t.message}")
                    }
                    configured = true
                }
            }
        }
        return db
    }

    fun getInstance(context: Context): FirebaseFirestore {
        return checkNotNull(getInstanceOrNull(context)) {
            "FirebaseFirestore is not initialized in this build."
        }
    }
}
