package com.example.ui.auth

import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.R
import com.example.firebase.detectMobileServicesEnvironment
import com.example.model.TargetLanguage
import com.example.ui.components.AlkhanKheeDivider
import com.example.ui.i18n.AppLanguagePrefs
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.MnEnTogglePill
import com.example.ui.i18n.localizedName
import com.example.ui.i18n.uiText
import com.example.ui.theme.FacebookBlue
import com.example.ui.theme.FacebookOnBlue
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onContinueTrial: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiLang = LocalAppLanguage.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        runCatching { CredentialManager.create(context) }.getOrNull()
    }
    val serviceEnv = remember(context) {
        detectMobileServicesEnvironment(context)
    }
    var isFacebookSdkReady by remember { mutableStateOf(false) }

    var isGoogleLoading by remember { mutableStateOf(false) }
    var isFacebookLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val anyLoading = isGoogleLoading || isFacebookLoading

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (isGoogleLoading || isFacebookLoading) {
            // Reset stuck OAuth spinner if user backed out of external browser tab without callback
            isGoogleLoading = false
            isFacebookLoading = false
        }
    }

    LaunchedEffect(context) {
        val fbReady = withContext(Dispatchers.IO) {
            ensureFacebookSdkInitialized(context)
        }
        isFacebookSdkReady = fbReady
    }

    LaunchedEffect(Unit) {
        delay(250L)
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onUnauthenticated = {},
            scope = scope
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceContainerLow,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = uiText("Аппын хэл", "App Language"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                MnEnTogglePill(
                    current = uiLang,
                    onSelect = { AppLanguagePrefs.setLanguage(context, it) }
                )
            }

            // Hero Mongolian Steppe Illustration
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_steppe_welcome_1796217994527),
                    contentDescription = uiText("Монгол тал нутгийн зураглал", "Mongolian steppe illustration"),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                ) {
                    Text(
                        text = uiText("🇲🇳 Монгол хэлээр сурцгаая", "🌍 Learn Any World Language"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            AlkhanKheeDivider(modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = stringResource(id = R.string.app_name),
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = uiText(
                    "Монгол хэлээр дэлхийн бүх орны хэлийг хялбар, сонирхолтой аргаар суралцаарай.",
                    "Learn 75+ world languages easily with step-by-step lessons, flashcards, and an AI tutor."
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Featured & world languages showcase chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val featured = listOf(
                    TargetLanguage.EN,
                    TargetLanguage.KO,
                    TargetLanguage.JA,
                    TargetLanguage.ZH,
                    TargetLanguage.DE,
                    TargetLanguage.FR
                )
                featured.forEach { lang ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(text = lang.flagEmoji, style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = lang.localizedName(uiLang),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = uiText("🌍 +75 дэлхийн хэл", "🌍 75+ World Languages"),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Feature highlights card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FeatureRow(
                        icon = Icons.Filled.Style,
                        title = uiText("Шатлалтай хичээл ба Флаш карт", "Interactive Lessons & Flashcards"),
                        subtitle = uiText(
                            "Дүрэм, галиг, өгүүлбэр угсрах дасгалууд",
                            "Grammar notes, phonetics, and sentence building"
                        )
                    )
                    FeatureRow(
                        icon = Icons.Filled.RecordVoiceOver,
                        title = uiText("Дуудлага сонсох ба Яриа шалгах", "Pronunciation & Speaking Practice"),
                        subtitle = uiText(
                            "Төрөлх дуудлагыг сонсоод микрофоноор давтах",
                            "Listen to native audio and practice with your mic"
                        )
                    )
                    FeatureRow(
                        icon = Icons.Filled.AutoAwesome,
                        title = uiText("AI Багштай харилцан яриа", "AI Tutor Conversation"),
                        subtitle = uiText(
                            "Алдааг тань монголоор тайлбарлан засах ухаалаг дадлага",
                            "Smart dialogue with instant corrections and tips"
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            if (errorMessage != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("auth_error_banner")
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SelectionContainer {
                            Text(
                                text = errorMessage ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                        TextButton(
                            onClick = onContinueTrial,
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text(
                                text = uiText(
                                    "Бүртгэлгүй шууд орох →",
                                    "Continue Without Account →"
                                ),
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    errorMessage = null
                    isGoogleLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isGoogleLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isGoogleLoading = false
                            errorMessage = msg
                        },
                        scope = scope
                    )
                },
                enabled = !anyLoading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("google_sign_in_button")
            ) {
                if (isGoogleLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Text(
                        text = uiText("Google эрхээр нэвтрэх", "Continue with Google"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp)
            ) {
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                Text(
                    text = uiText("эсвэл", "or"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (isFacebookSdkReady) {
                ConfiguredFacebookSignInButton(
                    enabled = !anyLoading,
                    isLoading = isFacebookLoading,
                    onStartLoading = {
                        errorMessage = null
                        isFacebookLoading = true
                    },
                    onTokenReceived = { token ->
                        signInWithFacebookToken(
                            accessTokenString = token,
                            onAuthSuccess = {
                                isFacebookLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isFacebookLoading = false
                                errorMessage = msg
                            },
                            scope = scope,
                            context = context
                        )
                    },
                    onCancelled = {
                        isFacebookLoading = false
                    },
                    onError = { msg ->
                        isFacebookLoading = false
                        errorMessage = msg
                    }
                )
            } else {
                FacebookSignInButtonFrame(
                    enabled = !anyLoading,
                    isLoading = isFacebookLoading,
                    onClick = {
                        errorMessage = null
                        isFacebookLoading = true
                        signInWithFacebookWebOAuth(
                            context = context,
                            onAuthSuccess = {
                                isFacebookLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isFacebookLoading = false
                                errorMessage = msg
                            },
                            scope = scope
                        )
                    }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onContinueTrial,
                enabled = !anyLoading,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("try_app_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Explore,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = uiText(
                        "Бүртгэлгүй шууд орох",
                        "Continue Without Account"
                    ),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CloudDone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = uiText(
                        "Нэвтрэх нь сонголттой: бүртгэлгүй орвол ахиц тань төхөөрөмжид хадгалагдана, Google эрхээр орвол үүлэн санд синк хийнэ.",
                        "Sign-in is optional: guest progress is saved locally on your device, or sign in with Google to sync to the cloud."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Text(
                    text = serviceEnv.statusBadge(uiLang == com.example.ui.i18n.AppUiLanguage.EN),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
private fun ConfiguredFacebookSignInButton(
    enabled: Boolean,
    isLoading: Boolean,
    onStartLoading: () -> Unit,
    onTokenReceived: (String) -> Unit,
    onCancelled: () -> Unit,
    onError: (String) -> Unit
) {
    val callbackManager = remember { CallbackManager.Factory.create() }
    val loginManager = remember { LoginManager.getInstance() }

    val launcher = rememberLauncherForActivityResult(
        contract = loginManager.createLogInActivityResultContract(callbackManager, null)
    ) {
        // Handled through registered FacebookCallback
    }

    DisposableEffect(loginManager, callbackManager) {
        val callback = object : FacebookCallback<LoginResult> {
            override fun onSuccess(result: LoginResult) {
                onTokenReceived(result.accessToken.token)
            }

            override fun onCancel() {
                Log.w("Auth", "Facebook Sign-In cancelled by user")
                onCancelled()
            }

            override fun onError(error: FacebookException) {
                Log.e("Auth", "Facebook SDK Sign-In error", error)
                onError(error.localizedMessage ?: "Facebook-ээр нэвтрэхэд алдаа гарлаа.")
            }
        }
        loginManager.registerCallback(callbackManager, callback)
        onDispose {
            loginManager.unregisterCallback(callbackManager)
        }
    }

    FacebookSignInButtonFrame(
        enabled = enabled,
        isLoading = isLoading,
        onClick = {
            onStartLoading()
            launcher.launch(listOf("email", "public_profile"))
        }
    )
}

@Composable
private fun FacebookSignInButtonFrame(
    enabled: Boolean,
    isLoading: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = FacebookBlue,
            contentColor = FacebookOnBlue
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .testTag("facebook_sign_in_button")
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = FacebookOnBlue,
                strokeWidth = 2.5.dp
            )
        } else {
            Surface(
                color = FacebookOnBlue,
                shape = CircleShape,
                modifier = Modifier.size(24.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "f",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = FacebookBlue
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = uiText("Facebook-ээр нэвтрэх", "Continue with Facebook"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun FeatureRow(icon: ImageVector, title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
