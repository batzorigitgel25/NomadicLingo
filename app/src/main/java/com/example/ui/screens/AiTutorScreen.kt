package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CurriculumCatalog
import com.example.data.OfflineNanoStatus
import com.example.model.TargetLanguage
import com.example.model.TutorMessageRecord
import com.example.model.TutorScenario
import com.example.model.UiState
import com.example.speech.LanguageSpeechManager
import com.example.ui.i18n.AppUiLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.localizedName
import com.example.ui.i18n.localizedSubtitle
import com.example.ui.i18n.localizedTitle
import com.example.ui.i18n.uiText

@Composable
fun AiTutorScreen(
    selectedLanguage: TargetLanguage,
    messagesState: UiState<List<TutorMessageRecord>>,
    streamingText: String?,
    isGenerating: Boolean,
    tutorError: String?,
    speechManager: LanguageSpeechManager,
    isOnline: Boolean = true,
    offlineNanoStatus: OfflineNanoStatus = OfflineNanoStatus.UNAVAILABLE,
    offlineNanoDownloadBytes: Long? = null,
    onDownloadOfflineAi: () -> Unit = {},
    onSendMessage: (TutorScenario, String) -> Unit,
    onClearChat: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiLang = LocalAppLanguage.current
    val scenarios = CurriculumCatalog.tutorScenarios
    var selectedScenario by remember { mutableStateOf(scenarios.first()) }
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val messages = (messagesState as? UiState.Success)?.data ?: emptyList()

    LaunchedEffect(messages.size, streamingText) {
        if (messages.isNotEmpty() || !streamingText.isNullOrEmpty()) {
            val totalItems = messages.size + if (streamingText != null) 1 else 0
            val targetIdx = (totalItems - 1).coerceAtLeast(0)
            listState.animateScrollToItem(targetIdx)
        }
    }

    val starterPrompts = remember(selectedLanguage, selectedScenario, uiLang) {
        val langName = selectedLanguage.localizedName(uiLang)
        if (uiLang == AppUiLanguage.EN) {
            when (selectedScenario.id) {
                "greetings" -> listOf(
                    "Hi! I'd like to practice introducing myself in $langName.",
                    "What are the most polite phrases for meeting someone for the first time?"
                )
                "cafe" -> listOf(
                    "Let's roleplay ordering coffee and a pastry at a café.",
                    "How do I politely ask for the bill?"
                )
                "travel" -> listOf(
                    "How do I ask where the train station is?",
                    "How do you say 'Could you please help me?' in $langName?"
                )
                else -> listOf(
                    "Teach me 3 essential everyday phrases in $langName today.",
                    "What is the most important grammar tip for beginners in $langName?"
                )
            }
        } else {
            when (selectedScenario.id) {
                "greetings" -> listOf(
                    "Сайн байна уу? Өөрийгөө ${selectedLanguage.nameMn}-ээр танилцуулж сурмаар байна.",
                    "Анх уулзахдаа ямар эелдэг үг хэлдэг вэ?"
                )
                "cafe" -> listOf(
                    "Кафед орж кофе, талх захиалах харилцан яриа эхлүүлээч.",
                    "Тооцоо асуух өгүүлбэр зааж өгөөч."
                )
                "travel" -> listOf(
                    "Галт тэрэгний буудал хаана байгааг яаж асуух вэ?",
                    "Надад туслаач гэдгийг ${selectedLanguage.nameMn}-ээр хэрхэн хэлэх вэ?"
                )
                else -> listOf(
                    "Өнөөдөр надад 3 хэрэгтэй өдөр тутмын хэллэг зааж өгөөч.",
                    "Энэ хэлний дүрмийн хамгийн гол онцлог юу вэ?"
                )
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
        ) {
            // Tutor Header
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_ai_tutor_avatar_1796217994616),
                            contentDescription = uiText("AI Багш", "AI Tutor"),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = uiText("NomadicLingo AI Багш", "NomadicLingo AI Tutor"),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = uiText(
                                    "${selectedLanguage.flagEmoji} ${selectedLanguage.nameMn} • Монгол тайлбартай",
                                    "${selectedLanguage.flagEmoji} ${selectedLanguage.localizedName(uiLang)} • With English explanations"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (messages.isNotEmpty()) {
                            IconButton(
                                onClick = onClearChat,
                                modifier = Modifier.testTag("tutor_clear_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteSweep,
                                    contentDescription = uiText("Яриа цэвэрлэх", "Clear chat"),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(scenarios, key = { it.id }) { scenario ->
                            FilterChip(
                                selected = selectedScenario.id == scenario.id,
                                onClick = { selectedScenario = scenario },
                                label = { Text(scenario.localizedTitle(uiLang)) }
                            )
                        }
                    }
                }
            }

            if (!isOnline) {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("tutor_offline_ai_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (offlineNanoStatus == OfflineNanoStatus.AVAILABLE) {
                                Icons.Filled.AutoAwesome
                            } else {
                                Icons.Filled.CloudDone
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (offlineNanoStatus == OfflineNanoStatus.AVAILABLE) {
                                uiText(
                                    "Офлайн AI багш идэвхтэй (Gemini Nano) • Интернетгүй үед ч харилцан ярилцана.",
                                    "Offline AI Active (Gemini Nano on-device) • Chat freely without internet."
                                )
                            } else {
                                uiText(
                                    "Офлайн AI багш идэвхтэй • Интернетгүй үед ч үг хэллэг, дуудлага, ярианы дадлага хийнэ.",
                                    "Offline AI Active • Practice vocabulary, pronunciation, and dialogues without internet."
                                )
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
            } else if (offlineNanoStatus == OfflineNanoStatus.DOWNLOADABLE ||
                offlineNanoStatus == OfflineNanoStatus.DOWNLOADING
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("tutor_nano_download_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Download,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (offlineNanoStatus == OfflineNanoStatus.DOWNLOADING) {
                                val mb = (offlineNanoDownloadBytes ?: 0L) / (1024L * 1024L)
                                uiText(
                                    "Төхөөрөмжийн Gemini Nano татаж байна... (${mb} MB)",
                                    "Downloading on-device Gemini Nano... (${mb} MB)"
                                )
                            } else {
                                uiText(
                                    "Офлайн AI (Gemini Nano) татах боломжтой",
                                    "Download on-device Gemini Nano for richer offline AI"
                                )
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        if (offlineNanoStatus == OfflineNanoStatus.DOWNLOADABLE) {
                            TextButton(
                                onClick = onDownloadOfflineAi,
                                modifier = Modifier.testTag("tutor_download_nano_button")
                            ) {
                                Text(uiText("Татах", "Download"))
                            }
                        } else {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        }
                    }
                }
            }

            if (tutorError != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tutorError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onDismissError) {
                            Text(uiText("Хаах", "Close"))
                        }
                    }
                }
            }

            // Messages area
            when (messagesState) {
                is UiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = messagesState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                is UiState.Success -> {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (messages.isEmpty() && streamingText == null) {
                            item {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    shape = RoundedCornerShape(20.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = uiText(
                                                "Сайн байна уу! Би таны ${selectedLanguage.nameMn}-ний AI багш байна.",
                                                "Hello! I'm your AI Tutor for ${selectedLanguage.localizedName(uiLang)}."
                                            ),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = uiText(
                                                "Сонгосон сэдэв: ${selectedScenario.titleMn} (${selectedScenario.subtitleMn}). Доорх бэлэн асуултуудаас дарж эсвэл өөрөө монголоор/гадаад хэлээр бичээд эхлээрэй!",
                                                "Topic: ${selectedScenario.localizedTitle(uiLang)} (${selectedScenario.localizedSubtitle(uiLang)}). Tap a starter prompt below or write your own message!"
                                            ),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        starterPrompts.forEach { starter ->
                                            Surface(
                                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 4.dp)
                                                    .clickable(enabled = !isGenerating) {
                                                        onSendMessage(selectedScenario, starter)
                                                    }
                                            ) {
                                                Text(
                                                    text = "💬 $starter",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                    modifier = Modifier.padding(10.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        items(messages, key = { it.id }) { msg ->
                            TutorBubble(
                                text = msg.text,
                                isUser = msg.role == "user",
                                onSpeak = {
                                    // Speak first sentence / line in target language
                                    val firstLine = msg.text.lineSequence().firstOrNull().orEmpty()
                                    if (firstLine.isNotBlank()) {
                                        speechManager.speak(firstLine, selectedLanguage)
                                    }
                                }
                            )
                        }

                        if (streamingText != null) {
                            item {
                                val thinkingText = uiText("Бодож байна...", "Thinking...")
                                TutorBubble(
                                    text = if (streamingText.isBlank()) thinkingText else streamingText,
                                    isUser = false,
                                    isStreamingPlaceholder = streamingText.isBlank(),
                                    onSpeak = {}
                                )
                            }
                        }
                    }
                }
            }

            // Input bar
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        enabled = true,
                        placeholder = {
                            Text(
                                if (!isOnline) {
                                    uiText(
                                        "Офлайн AI багшаас ${selectedLanguage.nameMn}-ний үг, яриа асууна уу...",
                                        "Ask Offline AI about ${selectedLanguage.localizedName(uiLang)} phrases..."
                                    )
                                } else {
                                    uiText(
                                        "Монголоор эсвэл ${selectedLanguage.nameMn}-ээр бичнэ үү...",
                                        "Write in English or ${selectedLanguage.localizedName(uiLang)}..."
                                    )
                                }
                            )
                        },
                        maxLines = 6,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tutor_input_field")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            val msg = inputText.trim()
                            if (msg.isNotEmpty()) {
                                inputText = ""
                                onSendMessage(selectedScenario, msg)
                            }
                        },
                        enabled = inputText.isNotBlank() && !isGenerating,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("tutor_send_button")
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = uiText("Илгээх", "Send"),
                                tint = if (inputText.isNotBlank()) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TutorBubble(
    text: String,
    isUser: Boolean,
    isStreamingPlaceholder: Boolean = false,
    onSpeak: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = if (isUser) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp
            ),
            border = if (isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.widthIn(max = 340.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isUser) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                if (!isUser && !isStreamingPlaceholder) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        IconButton(
                            onClick = onSpeak,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = uiText("Эхний өгүүлбэрийг сонсох", "Listen to first sentence"),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
