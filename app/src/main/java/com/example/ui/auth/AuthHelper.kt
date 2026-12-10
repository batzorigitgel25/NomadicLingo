package com.example.ui.auth

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.GetCredentialProviderConfigurationException
import androidx.credentials.exceptions.GetCredentialUnsupportedException
import androidx.credentials.exceptions.NoCredentialException
import com.example.BuildConfig
import com.example.firebase.FirebaseRuntime
import com.example.firebase.MobileServicesEnvironment
import com.example.firebase.TokenSessionManager
import com.example.firebase.detectMobileServicesEnvironment
import com.facebook.FacebookSdk
import com.facebook.login.LoginManager
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.auth.FacebookAuthProvider
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "Auth"

@Volatile
private var facebookSdkReady = false

@SuppressLint("DiscouragedApi")
private fun resolveDefaultWebClientIdResult(context: Context): Result<String> {
    return try {
        val resId = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName
        )
        if (resId == 0) {
            return Result.failure(
                IllegalStateException(
                    "default_web_client_id resource not found (google-services.json missing or Web OAuth client not configured)."
                )
            )
        }
        val value = context.getString(resId).trim()
        if (value.isBlank()) {
            Result.failure(
                IllegalStateException("default_web_client_id is blank in APK resources.")
            )
        } else {
            Result.success(value)
        }
    } catch (t: Throwable) {
        Result.failure(t)
    }
}

private fun formatAuthInitDiagnostic(context: Context?): String {
    val err = FirebaseRuntime.lastInitError
    val configSummary = context?.let { FirebaseRuntime.diagnoseFirebaseConfig(it) }
    return buildString {
        if (err != null) {
            append(FirebaseRuntime.formatThrowable(err))
        } else {
            append("java.lang.IllegalStateException: FirebaseAuth instance is null.")
        }
        if (!configSummary.isNullOrBlank()) {
            append("\n").append(configSummary)
        }
    }
}

fun isFacebookLoginConfigured(): Boolean {
    val appId = BuildConfig.FACEBOOK_APP_ID.trim()
    val clientToken = BuildConfig.FACEBOOK_CLIENT_TOKEN.trim()
    return appId.isNotEmpty() &&
        !appId.equals("MY_FACEBOOK_APP_ID", ignoreCase = true) &&
        clientToken.isNotEmpty() &&
        !clientToken.equals("MY_FACEBOOK_CLIENT_TOKEN", ignoreCase = true)
}

fun ensureFacebookSdkInitialized(context: Context): Boolean {
    if (!isFacebookLoginConfigured()) return false
    return try {
        if (!facebookSdkReady && !FacebookSdk.isInitialized()) {
            FacebookSdk.setApplicationId(BuildConfig.FACEBOOK_APP_ID.trim())
            FacebookSdk.setClientToken(BuildConfig.FACEBOOK_CLIENT_TOKEN.trim())
            @Suppress("DEPRECATION")
            FacebookSdk.sdkInitialize(context.applicationContext)
            FacebookSdk.setAutoInitEnabled(true)
            FacebookSdk.fullyInitialize()
        }
        facebookSdkReady = FacebookSdk.isInitialized()
        facebookSdkReady
    } catch (t: Throwable) {
        Log.w(TAG, "Facebook SDK initialization failed: ${t.message}", t)
        false
    }
}

fun signInWithFacebookToken(
    accessTokenString: String,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    context: Context? = null
) {
    val auth = FirebaseRuntime.authOrNull(context)
    if (auth == null) {
        onAuthError(formatAuthInitDiagnostic(context))
        return
    }
    scope.launch {
        try {
            val credential = FacebookAuthProvider.getCredential(accessTokenString)
            val result = auth.signInWithCredential(credential).await()
            TokenSessionManager.ensureFreshIdToken(result.user)
            onAuthSuccess()
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthUserCollisionException) {
            Log.w(TAG, "Facebook account collision with existing provider", e)
            onAuthError(FirebaseRuntime.formatThrowable(e))
        } catch (t: Throwable) {
            Log.e(TAG, "Facebook Firebase sign-in failed", t)
            onAuthError(FirebaseRuntime.formatThrowable(t))
        }
    }
}

fun signInWithFacebookWebOAuth(
    context: Context,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope
) {
    val auth = FirebaseRuntime.authOrNull(context)
    if (auth == null) {
        onAuthError(formatAuthInitDiagnostic(context))
        return
    }
    val activity = context as? Activity
    if (activity == null) {
        onAuthError("java.lang.IllegalStateException: Context is not an Activity; cannot launch Facebook Web OAuth.")
        return
    }

    val provider = OAuthProvider.newBuilder("facebook.com")
        .setScopes(listOf("email", "public_profile"))
        .build()

    val pendingTask = auth.pendingAuthResult
    if (pendingTask != null) {
        pendingTask
            .addOnSuccessListener { result ->
                scope.launch {
                    TokenSessionManager.ensureFreshIdToken(result.user)
                    onAuthSuccess()
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Facebook Web OAuth pending result failed", e)
                onAuthError(FirebaseRuntime.formatThrowable(e))
            }
        return
    }

    try {
        auth.startActivityForSignInWithProvider(activity, provider)
            .addOnSuccessListener { result ->
                scope.launch {
                    TokenSessionManager.ensureFreshIdToken(result.user)
                    onAuthSuccess()
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Facebook Web OAuth failed", e)
                onAuthError(FirebaseRuntime.formatThrowable(e))
            }
    } catch (t: Throwable) {
        Log.e(TAG, "Unable to launch Facebook Web OAuth activity", t)
        onAuthError(FirebaseRuntime.formatThrowable(t))
    }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager?,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    val auth = FirebaseRuntime.authOrNull(context)
    if (auth == null) {
        onUnauthenticated()
        return
    }
    scope.launch {
        try {
            val current = auth.currentUser
            if (current != null) {
                TokenSessionManager.ensureFreshIdToken(current)
                onAuthSuccess()
                return@launch
            }

            val pendingUser = TokenSessionManager.consumePendingAuthResult()
            if (pendingUser != null) {
                TokenSessionManager.ensureFreshIdToken(pendingUser)
                onAuthSuccess()
                return@launch
            }

            if (credentialManager == null) {
                onUnauthenticated()
                return@launch
            }

            val env = detectMobileServicesEnvironment(context)
            if (env == MobileServicesEnvironment.WEB_OAUTH_FALLBACK) {
                onUnauthenticated()
                return@launch
            }

            val clientId = resolveDefaultWebClientIdResult(context).getOrNull()
            if (clientId == null) {
                onUnauthenticated()
                return@launch
            }

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setServerClientId(clientId)
                .setAutoSelectEnabled(true)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val activity = context as? Activity
            if (activity == null) {
                onUnauthenticated()
                return@launch
            }
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                val authResult = auth
                    .signInWithCredential(GoogleAuthProvider.getCredential(token, null))
                    .await()
                TokenSessionManager.ensureFreshIdToken(authResult.user)
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager?,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope
) {
    val auth = FirebaseRuntime.authOrNull(context)
    if (auth == null) {
        onAuthError(formatAuthInitDiagnostic(context))
        return
    }
    val activity = context as? Activity
    if (activity == null) {
        onAuthError("java.lang.IllegalStateException: Context is not an Activity; cannot start Google Sign-In.")
        return
    }

    val clientIdResult = resolveDefaultWebClientIdResult(context)
    val clientId = clientIdResult.getOrNull()
    if (clientId == null) {
        val configErr = clientIdResult.exceptionOrNull()?.let { FirebaseRuntime.formatThrowable(it) }
            ?: "Missing R.string.default_web_client_id"
        Log.e(TAG, "default_web_client_id missing: $configErr")
        onAuthError("$configErr\n${FirebaseRuntime.diagnoseFirebaseConfig(context)}")
        return
    }

    if (credentialManager == null) {
        signInWithGoogleWebOAuth(
            context = activity,
            onAuthSuccess = onAuthSuccess,
            onAuthError = { webErr ->
                onAuthError("CredentialManager unavailable.\nWeb OAuth: $webErr")
            },
            scope = scope
        )
        return
    }

    scope.launch {
        val env = withContext(Dispatchers.IO) {
            detectMobileServicesEnvironment(context)
        }
        if (env == MobileServicesEnvironment.WEB_OAUTH_FALLBACK) {
            Log.i(TAG, "No Play Services/microG provider detected; launching Google Web OAuth.")
            signInWithGoogleWebOAuth(
                context = activity,
                onAuthSuccess = onAuthSuccess,
                onAuthError = onAuthError,
                scope = scope
            )
            return@launch
        }

        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()

        suspend fun signInWithGoogleIdToken(token: String) {
            val authResult = auth
                .signInWithCredential(GoogleAuthProvider.getCredential(token, null))
                .await()
            TokenSessionManager.ensureFreshIdToken(authResult.user)
            onAuthSuccess()
        }

        suspend fun tryGoogleIdFallback(): Result<Unit> {
            return try {
                val googleIdOpt = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(clientId)
                    .setAutoSelectEnabled(false)
                    .build()
                val fallbackReq = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOpt)
                    .build()
                val cred = credentialManager.getCredential(activity, fallbackReq).credential
                if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                    signInWithGoogleIdToken(token)
                    Result.success(Unit)
                } else {
                    Result.failure(
                        IllegalStateException("Unexpected credential type: ${cred::class.java.name} (${cred.type})")
                    )
                }
            } catch (c: CancellationException) {
                throw c
            } catch (t: Throwable) {
                Result.failure(t)
            }
        }

        fun fallbackToWebOAuthOrReport(primaryError: Throwable) {
            val primaryText = FirebaseRuntime.formatThrowable(primaryError)
            signInWithGoogleWebOAuth(
                context = activity,
                onAuthSuccess = onAuthSuccess,
                onAuthError = { webError ->
                    onAuthError(
                        "Primary (${env.titleEn}): $primaryText\n\nWeb OAuth fallback: $webError"
                    )
                },
                scope = scope
            )
        }

        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                signInWithGoogleIdToken(token)
            } else {
                val fallback = tryGoogleIdFallback()
                if (fallback.isFailure) {
                    val err = fallback.exceptionOrNull()
                        ?: IllegalStateException("Unexpected credential type: ${cred::class.java.name}")
                    fallbackToWebOAuthOrReport(err)
                }
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthError(FirebaseRuntime.formatThrowable(e))
        } catch (e: GetCredentialProviderConfigurationException) {
            Log.w(TAG, "Credential Manager provider unavailable (falling back to Web OAuth)", e)
            fallbackToWebOAuthOrReport(e)
        } catch (e: GetCredentialUnsupportedException) {
            Log.w(TAG, "Credential Manager unsupported on device (falling back to Web OAuth)", e)
            fallbackToWebOAuthOrReport(e)
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No credentials surfaced by provider (trying GetGoogleIdOption / Web OAuth)", e)
            val fallback = tryGoogleIdFallback()
            if (fallback.isFailure) {
                fallbackToWebOAuthOrReport(fallback.exceptionOrNull() ?: e)
            }
        } catch (e: GetCredentialException) {
            Log.e(TAG, "Google Sign-In Credential Manager error", e)
            fallbackToWebOAuthOrReport(e)
        } catch (t: Throwable) {
            if (t is CancellationException) throw t
            Log.e(TAG, "Google Sign-In failed", t)
            onAuthError(FirebaseRuntime.formatThrowable(t))
        }
    }
}

fun signInWithGoogleWebOAuth(
    context: Context,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope? = null
) {
    val auth = FirebaseRuntime.authOrNull(context)
    if (auth == null) {
        onAuthError(formatAuthInitDiagnostic(context))
        return
    }
    val activity = context as? Activity
    if (activity == null) {
        onAuthError("java.lang.IllegalStateException: Context is not an Activity; cannot open Web OAuth.")
        return
    }

    val provider = OAuthProvider.newBuilder("google.com")
        .addCustomParameter("prompt", "select_account")
        .build()

    val pendingTask = auth.pendingAuthResult
    if (pendingTask != null) {
        pendingTask
            .addOnSuccessListener { result ->
                if (scope != null) {
                    scope.launch {
                        TokenSessionManager.ensureFreshIdToken(result.user)
                        onAuthSuccess()
                    }
                } else {
                    onAuthSuccess()
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Google Web OAuth pending result failed", e)
                onAuthError(FirebaseRuntime.formatThrowable(e))
            }
        return
    }

    try {
        auth.startActivityForSignInWithProvider(activity, provider)
            .addOnSuccessListener { result ->
                if (scope != null) {
                    scope.launch {
                        TokenSessionManager.ensureFreshIdToken(result.user)
                        onAuthSuccess()
                    }
                } else {
                    onAuthSuccess()
                }
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Google Web OAuth failed", e)
                onAuthError(FirebaseRuntime.formatThrowable(e))
            }
    } catch (t: Throwable) {
        Log.e(TAG, "Unable to launch Google Web OAuth activity", t)
        onAuthError(FirebaseRuntime.formatThrowable(t))
    }
}

fun signOutUser(
    credentialManager: CredentialManager?,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager?.clearCredentialState(ClearCredentialStateRequest())
            } catch (t: Throwable) {
                Log.w(TAG, "Failed to clear credential state: ${t.message}")
            }
            try {
                if (facebookSdkReady || FacebookSdk.isInitialized()) {
                    LoginManager.getInstance().logOut()
                }
            } catch (t: Throwable) {
                Log.w(TAG, "Failed to log out Facebook session: ${t.message}")
            } finally {
                runCatching { FirebaseRuntime.authOrNull()?.signOut() }
                onSignOutComplete()
            }
        }
    }
}
