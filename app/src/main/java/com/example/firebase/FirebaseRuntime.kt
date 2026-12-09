package com.example.firebase

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

/**
 * Defensive runtime guards for Firebase and browser capabilities across GMS phones,
 * microG devices, non-GMS HarmonyOS tablets, and CI APKs built without google-services.json.
 */
object FirebaseRuntime {
    private const val TAG = "FirebaseRuntime"

    fun isInitialized(context: Context? = null): Boolean {
        return try {
            val appCtx = context?.applicationContext
            if (appCtx != null) {
                if (FirebaseApp.getApps(appCtx).isNotEmpty()) {
                    true
                } else {
                    FirebaseApp.initializeApp(appCtx) != null
                }
            } else {
                FirebaseApp.getInstance()
                true
            }
        } catch (t: Throwable) {
            safeLogW("Firebase availability check failed: ${t.message}")
            false
        }
    }

    fun authOrNull(context: Context? = null): FirebaseAuth? {
        if (!isInitialized(context)) return null
        return try {
            Firebase.auth
        } catch (t: Throwable) {
            safeLogW("FirebaseAuth unavailable: ${t.message}")
            null
        }
    }

    fun firestoreOrNull(context: Context, databaseId: String): FirebaseFirestore? {
        if (!isInitialized(context)) return null
        return try {
            FirebaseFirestore.getInstance(databaseId)
        } catch (t: Throwable) {
            safeLogW("FirebaseFirestore unavailable: ${t.message}")
            null
        }
    }

    private fun safeLogW(message: String) {
        try {
            Log.w(TAG, message)
        } catch (_: Throwable) {
            // Ignored in plain JVM unit tests where android.util.Log is stubbed.
        }
    }

    fun hasBrowserForOAuth(context: Context): Boolean {
        return try {
            val pm = context.packageManager
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://accounts.google.com"))
                .addCategory(Intent.CATEGORY_BROWSABLE)
            val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
            }
            resolved.isNotEmpty()
        } catch (_: Throwable) {
            false
        }
    }
}
