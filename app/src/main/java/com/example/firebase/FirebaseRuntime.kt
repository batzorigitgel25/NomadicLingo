package com.example.firebase

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.util.Log
import com.google.android.gms.common.api.ApiException
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import androidx.credentials.exceptions.GetCredentialException

/**
 * Defensive runtime guards and diagnostics for Firebase and browser capabilities across GMS phones,
 * microG devices, non-GMS HarmonyOS tablets, and CI APKs.
 */
object FirebaseRuntime {
    private const val TAG = "FirebaseRuntime"

    @Volatile
    var lastInitError: Throwable? = null
        private set

    fun isInitialized(context: Context? = null): Boolean {
        return try {
            val appCtx = context?.applicationContext
            val ok = if (appCtx != null) {
                if (FirebaseApp.getApps(appCtx).isNotEmpty()) {
                    true
                } else {
                    FirebaseApp.initializeApp(appCtx) != null
                }
            } else {
                FirebaseApp.getInstance()
                true
            }
            if (ok) {
                lastInitError = null
            }
            ok
        } catch (t: Throwable) {
            lastInitError = t
            safeLogW("Firebase availability check failed: ${t::class.java.name}: ${t.message}")
            false
        }
    }

    fun authOrNull(context: Context? = null): FirebaseAuth? {
        if (!isInitialized(context)) return null
        return try {
            Firebase.auth
        } catch (t: Throwable) {
            lastInitError = t
            safeLogW("FirebaseAuth unavailable: ${t::class.java.name}: ${t.message}")
            null
        }
    }

    fun firestoreOrNull(context: Context, databaseId: String): FirebaseFirestore? {
        if (!isInitialized(context)) return null
        return try {
            FirebaseFirestore.getInstance(databaseId)
        } catch (t: Throwable) {
            lastInitError = t
            safeLogW("FirebaseFirestore unavailable: ${t::class.java.name}: ${t.message}")
            null
        }
    }

    @SuppressLint("DiscouragedApi")
    private fun getStringByName(context: Context, name: String): String? {
        val id = context.resources.getIdentifier(name, "string", context.packageName)
        if (id == 0) return null
        return runCatching { context.getString(id) }.getOrNull()?.takeIf { it.isNotBlank() }
    }

    fun diagnoseFirebaseConfig(context: Context): String {
        val appId = getStringByName(context, "google_app_id")
        val webClientId = getStringByName(context, "default_web_client_id")
        val projectId = getStringByName(context, "project_id")
        val initErr = lastInitError?.let { formatThrowable(it) }
        return buildString {
            append("projectId=").append(projectId ?: "<missing>")
            append(", google_app_id=").append(if (appId.isNullOrBlank()) "<missing>" else "present")
            append(", default_web_client_id=").append(
                if (webClientId.isNullOrBlank()) "<missing>" else webClientId
            )
            if (!initErr.isNullOrBlank()) {
                append("\ninitError: ").append(initErr)
            }
        }
    }

    fun formatThrowable(t: Throwable): String {
        val className = t::class.java.name
        val extraCode = when (t) {
            is FirebaseAuthException -> "errorCode=${t.errorCode}"
            is GetCredentialException -> "type=${t.type}"
            is ApiException -> "statusCode=${t.statusCode}"
            is FirebaseException -> "firebaseError"
            else -> null
        }
        val cause = t.cause
        val causeCode = when (cause) {
            is FirebaseAuthException -> "errorCode=${cause.errorCode}"
            is GetCredentialException -> "type=${cause.type}"
            is ApiException -> "statusCode=${cause.statusCode}"
            else -> null
        }
        return buildString {
            append(className)
            if (!extraCode.isNullOrBlank()) {
                append(" [").append(extraCode).append("]")
            }
            val msg = t.message ?: t.localizedMessage
            if (!msg.isNullOrBlank()) {
                append(": ").append(msg)
            }
            if (cause != null) {
                append("\nCaused by: ").append(cause::class.java.name)
                if (!causeCode.isNullOrBlank()) {
                    append(" [").append(causeCode).append("]")
                }
                if (!cause.message.isNullOrBlank()) {
                    append(": ").append(cause.message)
                }
            }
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
                pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, 0)
            }
            resolved.isNotEmpty()
        } catch (_: Throwable) {
            false
        }
    }
}
