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
import com.example.ui.i18n.AppLanguagePrefs
import com.facebook.FacebookSdk
import com.facebook.login.LoginManager
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.auth.FacebookAuthProvider
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWebException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.OAuthProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val TAG = "Auth"

@Volatile
private var facebookSdkReady = false

@SuppressLint("DiscouragedApi")
private fun resolveDefaultWebClientId(context: Context): String? {
    val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
    if (resId == 0) return null
    return runCatching { context.getString(resId) }.getOrNull()?.takeIf { it.isNotBlank() }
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

private fun cloudAuthUnavailableMessage(): String = AppLanguagePrefs.pick(
    "Үүлэн бүртгэл энэ хувилбар эсвэл төхөөрөмж дээр идэвхгүй байна. \"Туршилтаар оролдож үзэх\" товчоор шууд ашиглаарай.",
    "Cloud sign-in is unavailable in this build or device. Tap \"Try It Out\" to use the app immediately."
)

fun signInWithFacebookToken(
    accessTokenString: String,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    context: Context? = null
) {
    val auth = FirebaseRuntime.authOrNull(context)
    if (auth == null) {
        onAuthError(cloudAuthUnavailableMessage())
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
            onAuthError(
                AppLanguagePrefs.pick(
                    "Энэ имэйл хаяг өөр нэвтрэх аргаар (жишээ нь Google) аль хэдийн бүртгэгдсэн байна. Өмнөх эрхээрээ нэвтэрнэ үү.",
                    "This email is already linked to another sign-in method (such as Google). Please sign in with that method."
                )
            )
        } catch (t: Throwable) {
            Log.e(TAG, "Facebook Firebase sign-in failed", t)
            onAuthError(
                t.localizedMessage ?: AppLanguagePrefs.pick(
                    "Facebook эрхээр нэвтрэхэд алдаа гарлаа.",
                    "Failed to sign in with Facebook."
                )
            )
        }
    }
}

fun signInWithFacebookWebOAuth(
    context: Context,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val auth = FirebaseRuntime.authOrNull(context)
    if (auth == null) {
        onAuthError(cloudAuthUnavailableMessage())
        return
    }
    val activity = context as? Activity
    if (activity == null) {
        onAuthError(
            AppLanguagePrefs.pick(
                "Facebook нэвтрэлтийн цонх нээх боломжгүй байна.",
                "Unable to open Facebook sign-in window."
            )
        )
        return
    }
    if (!FirebaseRuntime.hasBrowserForOAuth(context)) {
        onAuthError(cloudAuthUnavailableMessage())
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
                handleFacebookWebOAuthFailure(e, onAuthError, onAuthCancelled)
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
                handleFacebookWebOAuthFailure(e, onAuthError, onAuthCancelled)
            }
    } catch (t: Throwable) {
        Log.e(TAG, "Unable to launch Facebook Web OAuth activity", t)
        onAuthError(t.localizedMessage ?: cloudAuthUnavailableMessage())
    }
}

private fun handleFacebookWebOAuthFailure(
    e: Exception,
    onAuthError: (String) -> Unit,
    onAuthCancelled: () -> Unit
) {
    val errorCode = (e as? FirebaseAuthException)?.errorCode
    val msg = e.localizedMessage.orEmpty()
    when {
        e is FirebaseAuthUserCollisionException -> {
            onAuthError(
                AppLanguagePrefs.pick(
                    "Энэ имэйл хаяг өөр нэвтрэх аргаар (жишээ нь Google) аль хэдийн бүртгэгдсэн байна. Өмнөх эрхээрээ нэвтэрнэ үү.",
                    "This email is already linked to another sign-in method (such as Google). Please sign in with that method."
                )
            )
        }
        errorCode == "ERROR_OPERATION_NOT_ALLOWED" -> {
            onAuthError(
                AppLanguagePrefs.pick(
                    "Firebase Console дээр Facebook нэвтрэлт хараахан идэвхжүүлээгүй байна. Google эрхээрээ шууд нэвтэрч болно.",
                    "Facebook login is not enabled in Firebase Console yet. You can sign in directly with Google."
                )
            )
        }
        (e is FirebaseAuthWebException && errorCode == "ERROR_WEB_CONTEXT_CANCELED") ||
            errorCode == "ERROR_WEB_CONTEXT_CANCELED" ||
            msg.contains("canceled", ignoreCase = true) ||
            msg.contains("cancelled", ignoreCase = true) -> {
            Log.w(TAG, "Facebook Web OAuth cancelled by user: $msg", e)
            onAuthCancelled()
        }
        else -> {
            Log.e(TAG, "Facebook Web OAuth failed", e)
            onAuthError(
                e.localizedMessage ?: AppLanguagePrefs.pick(
                    "Facebook-ээр нэвтрэхэд алдаа гарлаа.",
                    "Failed to sign in with Facebook."
                )
            )
        }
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

            val clientId = resolveDefaultWebClientId(context)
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
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    val auth = FirebaseRuntime.authOrNull(context)
    if (auth == null) {
        onAuthError(cloudAuthUnavailableMessage())
        return
    }
    val activity = context as? Activity
    if (activity == null) {
        onAuthError(
            AppLanguagePrefs.pick(
                "Нэвтрэх цонх нээх боломжгүй байна.",
                "Unable to open sign-in window."
            )
        )
        return
    }

    val clientId = resolveDefaultWebClientId(context)
    if (clientId == null || credentialManager == null) {
        signInWithGoogleWebOAuth(
            context = activity,
            onAuthSuccess = onAuthSuccess,
            onAuthError = onAuthError,
            scope = scope,
            onAuthCancelled = onAuthCancelled
        )
        return
    }

    scope.launch {
        val env = withContext(kotlinx.coroutines.Dispatchers.IO) {
            detectMobileServicesEnvironment(context)
        }
        if (env == MobileServicesEnvironment.WEB_OAUTH_FALLBACK) {
            Log.i(TAG, "No Play Services/microG provider detected; launching Google Web OAuth inside Google Sign-In.")
            signInWithGoogleWebOAuth(
                context = activity,
                onAuthSuccess = onAuthSuccess,
                onAuthError = onAuthError,
                scope = scope,
                onAuthCancelled = onAuthCancelled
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

        suspend fun tryGoogleIdFallback(): Boolean {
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
                    true
                } else {
                    false
                }
            } catch (c: GetCredentialCancellationException) {
                throw c
            } catch (c: CancellationException) {
                throw c
            } catch (_: Throwable) {
                false
            }
        }

        try {
            val cred = credentialManager.getCredential(activity, request).credential
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                signInWithGoogleIdToken(token)
            } else if (tryGoogleIdFallback()) {
                return@launch
            } else {
                signInWithGoogleWebOAuth(activity, onAuthSuccess, onAuthError, scope, onAuthCancelled)
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: GetCredentialProviderConfigurationException) {
            Log.w(TAG, "Credential Manager provider unavailable (falling back to Web OAuth)", e)
            signInWithGoogleWebOAuth(activity, onAuthSuccess, onAuthError, scope, onAuthCancelled)
        } catch (e: GetCredentialUnsupportedException) {
            Log.w(TAG, "Credential Manager unsupported on device (falling back to Web OAuth)", e)
            signInWithGoogleWebOAuth(activity, onAuthSuccess, onAuthError, scope, onAuthCancelled)
        } catch (e: NoCredentialException) {
            Log.w(TAG, "No credentials surfaced by provider (trying GetGoogleIdOption / Web OAuth)", e)
            val fallbackOk = tryGoogleIdFallback()
            if (!fallbackOk) {
                signInWithGoogleWebOAuth(activity, onAuthSuccess, onAuthError, scope, onAuthCancelled)
            }
        } catch (e: GetCredentialException) {
            if (env == MobileServicesEnvironment.MICROG || FirebaseRuntime.hasBrowserForOAuth(activity)) {
                Log.w(TAG, "Credential Manager fallback to Web OAuth (${env.name}): ${e.message}", e)
                signInWithGoogleWebOAuth(activity, onAuthSuccess, onAuthError, scope, onAuthCancelled)
            } else {
                Log.e(TAG, "Google Sign-In failed", e)
                onAuthError(
                    e.localizedMessage ?: AppLanguagePrefs.pick(
                        "Google эрхээр нэвтрэхэд алдаа гарлаа.",
                        "Failed to sign in with Google."
                    )
                )
            }
        } catch (t: Throwable) {
            if (t is CancellationException) throw t
            if (env == MobileServicesEnvironment.MICROG || FirebaseRuntime.hasBrowserForOAuth(activity)) {
                Log.w(TAG, "Sign-in exception fallback to Web OAuth (${env.name}): ${t.message}", t)
                signInWithGoogleWebOAuth(activity, onAuthSuccess, onAuthError, scope, onAuthCancelled)
            } else {
                Log.e(TAG, "Google Sign-In failed", t)
                onAuthError(
                    t.localizedMessage ?: AppLanguagePrefs.pick(
                        "Google эрхээр нэвтрэхэд алдаа гарлаа.",
                        "Failed to sign in with Google."
                    )
                )
            }
        }
    }
}

fun signInWithGoogleWebOAuth(
    context: Context,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope? = null,
    onAuthCancelled: () -> Unit = {}
) {
    val auth = FirebaseRuntime.authOrNull(context)
    if (auth == null) {
        onAuthError(cloudAuthUnavailableMessage())
        return
    }
    val activity = context as? Activity
    if (activity == null) {
        onAuthError(
            AppLanguagePrefs.pick(
                "Вэб нэвтрэлтийн цонх нээх боломжгүй байна.",
                "Unable to open Web OAuth sign-in window."
            )
        )
        return
    }
    if (!FirebaseRuntime.hasBrowserForOAuth(context)) {
        onAuthError(cloudAuthUnavailableMessage())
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
                handleWebOAuthFailure(e, onAuthError, onAuthCancelled)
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
                handleWebOAuthFailure(e, onAuthError, onAuthCancelled)
            }
    } catch (t: Throwable) {
        Log.e(TAG, "Unable to launch Google Web OAuth activity", t)
        onAuthError(t.localizedMessage ?: cloudAuthUnavailableMessage())
    }
}

private fun handleWebOAuthFailure(
    e: Exception,
    onAuthError: (String) -> Unit,
    onAuthCancelled: () -> Unit
) {
    val errorCode = (e as? FirebaseAuthException)?.errorCode
    val msg = e.localizedMessage.orEmpty()
    if ((e is FirebaseAuthWebException && errorCode == "ERROR_WEB_CONTEXT_CANCELED") ||
        errorCode == "ERROR_WEB_CONTEXT_CANCELED" ||
        msg.contains("canceled", ignoreCase = true) ||
        msg.contains("cancelled", ignoreCase = true)
    ) {
        Log.w(TAG, "Google Web OAuth cancelled by user: $msg", e)
        onAuthCancelled()
    } else {
        Log.e(TAG, "Google Web OAuth failed", e)
        onAuthError(
            e.localizedMessage ?: AppLanguagePrefs.pick(
                "Вэб хөтчөөр Google нэвтрэхэд алдаа гарлаа.",
                "Failed to sign in with Google via browser."
            )
        )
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
