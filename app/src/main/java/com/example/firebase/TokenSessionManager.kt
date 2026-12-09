package com.example.firebase

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.TimeUnit

/**
 * Automatically manages Firebase Auth ID tokens and pending OAuth redirects across
 * Google Play Services, microG, and Web OAuth sessions.
 */
object TokenSessionManager {
    private const val TAG = "TokenSessionManager"
    private val REFRESH_THRESHOLD_SECONDS = TimeUnit.MINUTES.toSeconds(5)

    suspend fun ensureFreshIdToken(
        user: FirebaseUser? = Firebase.auth.currentUser,
        forceRefresh: Boolean = false
    ): String? {
        val currentUser = user ?: return null
        return try {
            val cached = withTimeoutOrNull(4_000L) {
                currentUser.getIdToken(forceRefresh).await()
            } ?: return null
            val expSeconds = cached.expirationTimestamp
            val nowSeconds = TimeUnit.MILLISECONDS.toSeconds(System.currentTimeMillis())
            val needsRefresh = !forceRefresh && expSeconds > 0L && (expSeconds - nowSeconds) <= REFRESH_THRESHOLD_SECONDS

            if (needsRefresh) {
                Log.d(TAG, "Firebase ID token expires soon; refreshing automatically.")
                withTimeoutOrNull(4_000L) {
                    currentUser.getIdToken(true).await().token
                } ?: cached.token
            } else {
                cached.token
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Automatic Firebase ID token refresh failed: ${e.message}", e)
            null
        }
    }

    suspend fun consumePendingAuthResult(): FirebaseUser? {
        val pendingTask = Firebase.auth.pendingAuthResult ?: return null
        return try {
            val result = withTimeoutOrNull(4_000L) {
                pendingTask.await()
            } ?: return null
            Log.d(TAG, "Consumed pending OAuth result automatically for uid=${result.user?.uid}")
            result.user
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Pending OAuth result failed: ${e.message}", e)
            null
        }
    }

    fun registerIdTokenListener(onTokenUpdated: (FirebaseUser?) -> Unit): FirebaseAuth.IdTokenListener {
        val listener = FirebaseAuth.IdTokenListener { auth ->
            onTokenUpdated(auth.currentUser)
        }
        Firebase.auth.addIdTokenListener(listener)
        return listener
    }

    fun unregisterIdTokenListener(listener: FirebaseAuth.IdTokenListener) {
        Firebase.auth.removeIdTokenListener(listener)
    }
}
