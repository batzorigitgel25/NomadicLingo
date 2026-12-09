package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.speech.SpeechRecognizer
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.model.ExerciseType
import com.example.model.LessonModule
import com.example.model.TargetLanguage
import com.example.speech.LanguageSpeechManager
import com.example.ui.i18n.AppLanguagePrefs
import com.example.ui.i18n.uiText

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LessonRunnerScreen(
    lesson: LessonModule,
    language: TargetLanguage,
    speechManager: LanguageSpeechManager,
    isOnline: Boolean = true,
    onCompleteLesson: (correctCount: Int, totalCount: Int) -> Unit,
    onExit: () -> Unit
) {
    BackHandler { onExit() }

    val context = LocalContext.current
    val exercises = lesson.exercises
    var currentIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var isFinished by remember { mutableStateOf(false) }

    // Per-question state
    var selectedOption by remember(currentIndex) { mutableStateOf<String?>(null) }
    val builtWords = remember(currentIndex) { mutableStateListOf<String>() }
    var typedFallback by remember(currentIndex) { mutableStateOf("") }
    var spokenTranscript by remember(currentIndex) { mutableStateOf("") }
    var isListeningMic by remember(currentIndex) { mutableStateOf(false) }
    var speechStatusNote by remember(currentIndex) { mutableStateOf<String?>(null) }
    var activeRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }

    var hasChecked by remember(currentIndex) { mutableStateOf(false) }
    var isCurrentCorrect by remember(currentIndex) { mutableStateOf(false) }

    DisposableEffect(currentIndex) {
        onDispose {
            activeRecognizer?.destroy()
            activeRecognizer = null
        }
    }

    val currentExercise = exercises.getOrNull(currentIndex)
    val shuffledOptions = remember(lesson.id, currentExercise?.id, currentIndex) {
        currentExercise?.options?.shuffled().orEmpty()
    }
    val shuffledWordBank = remember(lesson.id, currentExercise?.id, currentIndex) {
        currentExercise?.wordBank?.shuffled().orEmpty()
    }

    fun startSpeechCapture() {
        if (currentExercise == null) return
        activeRecognizer?.destroy()
        activeRecognizer = null
        speechStatusNote = null
        isListeningMic = true
        activeRecognizer = speechManager.startListening(
            language = language,
            preferOffline = !isOnline,
            onPartial = { partial -> spokenTranscript = partial },
            onResult = { result ->
                isListeningMic = false
                activeRecognizer?.destroy()
                activeRecognizer = null
                spokenTranscript = result
                val matched = LanguageSpeechManager.matchesSpokenText(
                    result,
                    currentExercise.expectedSpeechText
                )
                hasChecked = true
                isCurrentCorrect = matched
                if (matched) correctCount++
            },
            onError = { msg ->
                isListeningMic = false
                activeRecognizer?.destroy()
                activeRecognizer = null
                speechStatusNote = msg
            }
        )
        if (activeRecognizer == null) {
            isListeningMic = false
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startSpeechCapture()
        } else {
            speechStatusNote = AppLanguagePrefs.pick(
                "Микрофоны зөвшөөрөл олгогдоогүй тул доор бичиж эсвэл алгасаж шалгана уу.",
                "Microphone permission denied. Please type below or skip this check."
            )
        }
    }

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            if (isFinished || currentExercise == null) {
                val earnedXp = (lesson.xpReward * (correctCount.toFloat() / exercises.size.coerceAtLeast(1))
                    .coerceAtLeast(0.4f)).toInt().coerceAtLeast(10)

                Column(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = CircleShape,
                        modifier = Modifier.size(96.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = uiText("Хичээл дууссан", "Lesson completed"),
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(52.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = uiText("Гайхалтай! Хичээл дууслаа", "Awesome! Lesson Complete"),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${language.flagEmoji} ${lesson.titleMn}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(uiText("Зөв хариулсан:", "Correct:"), style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    "$correctCount / ${exercises.size}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(uiText("Авсан оноо:", "Earned XP:"), style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    "+$earnedXp XP",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = uiText(
                                    "💡 Соёлын тэмдэглэл: ${lesson.culturalTipMn}",
                                    "💡 Cultural Note: ${lesson.culturalTipMn}"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onExit,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("lesson_finish_button")
                    ) {
                        Text(uiText("Үргэлжлүүлэх", "Continue"), style = MaterialTheme.typography.titleMedium)
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .widthIn(max = 580.dp)
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    // Header Progress Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onExit,
                            modifier = Modifier.testTag("lesson_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = uiText("Хичээлээс гарах", "Exit lesson")
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        LinearProgressIndicator(
                            progress = { (currentIndex + 1).toFloat() / exercises.size.toFloat() },
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .weight(1f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "${currentIndex + 1}/${exercises.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = currentExercise.promptMn,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        // Target phrase card + TTS Audio controls
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                if (currentExercise.type != ExerciseType.LISTEN_CHOICE) {
                                    Text(
                                        text = currentExercise.targetText,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (currentExercise.transliteration.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = uiText(
                                                "Галиг: ${currentExercise.transliteration}",
                                                "Reading: ${currentExercise.transliteration}"
                                            ),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            speechManager.speak(currentExercise.targetText, language, slow = false) { err ->
                                                speechStatusNote = err
                                            }
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("lesson_tts_play")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = uiText("Сонсох", "Listen"),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(uiText("Сонсох", "Listen"))
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            speechManager.speak(currentExercise.targetText, language, slow = true) { err ->
                                                speechStatusNote = err
                                            }
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.SlowMotionVideo,
                                            contentDescription = uiText("Удаан сонсох", "Listen slowly"),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(uiText("Удаан", "Slow"))
                                    }
                                }
                            }
                        }

                        // Exercise-specific interaction UI
                        when (currentExercise.type) {
                            ExerciseType.MULTIPLE_CHOICE, ExerciseType.LISTEN_CHOICE -> {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    shuffledOptions.forEachIndexed { idx, option ->
                                        val isSelected = selectedOption == option
                                        val isCorrectOpt = option == currentExercise.correctAnswer
                                        val bgColor = when {
                                            hasChecked && isCorrectOpt -> MaterialTheme.colorScheme.tertiaryContainer
                                            hasChecked && isSelected && !isCorrectOpt -> MaterialTheme.colorScheme.errorContainer
                                            isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                            else -> MaterialTheme.colorScheme.surfaceContainerLow
                                        }
                                        val strokeColor = when {
                                            hasChecked && isCorrectOpt -> MaterialTheme.colorScheme.tertiary
                                            hasChecked && isSelected && !isCorrectOpt -> MaterialTheme.colorScheme.error
                                            isSelected -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.outlineVariant
                                        }

                                        Surface(
                                            color = bgColor,
                                            shape = RoundedCornerShape(16.dp),
                                            border = BorderStroke(if (isSelected) 2.dp else 1.dp, strokeColor),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .minimumInteractiveComponentSize()
                                                .clickable(enabled = !hasChecked) {
                                                    selectedOption = option
                                                }
                                                .testTag("option_$idx")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = option,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (hasChecked && isCorrectOpt) {
                                                    Icon(
                                                        imageVector = Icons.Filled.CheckCircle,
                                                        contentDescription = uiText("Зөв", "Correct"),
                                                        tint = MaterialTheme.colorScheme.tertiary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            ExerciseType.SENTENCE_BUILD -> {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    shape = RoundedCornerShape(18.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(92.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(12.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        if (builtWords.isEmpty()) {
                                            Text(
                                                text = uiText(
                                                    "Доорх үгс дээр дарж өгүүлбэрээ энд угсарна уу...",
                                                    "Tap the words below to build your sentence here..."
                                                ),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        } else {
                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                builtWords.forEachIndexed { idx, word ->
                                                    Surface(
                                                        color = MaterialTheme.colorScheme.primaryContainer,
                                                        shape = RoundedCornerShape(12.dp),
                                                        modifier = Modifier
                                                            .clickable(enabled = !hasChecked) {
                                                                builtWords.removeAt(idx)
                                                            }
                                                    ) {
                                                        Text(
                                                            text = word,
                                                            style = MaterialTheme.typography.titleSmall,
                                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    shuffledWordBank.forEachIndexed { idx, word ->
                                        val usedCount = builtWords.count { it == word }
                                        val totalAvailable = shuffledWordBank.count { it == word }
                                        val isAvailable = usedCount < totalAvailable

                                        Surface(
                                            color = if (isAvailable) {
                                                MaterialTheme.colorScheme.surfaceContainerLow
                                            } else {
                                                MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.4f)
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clickable(enabled = isAvailable && !hasChecked) {
                                                    builtWords.add(word)
                                                }
                                                .testTag("word_bank_$idx")
                                        ) {
                                            Text(
                                                text = word,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = if (isAvailable) {
                                                    MaterialTheme.colorScheme.onSurface
                                                } else {
                                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                                },
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            ExerciseType.SPEAK_CHECK -> {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Button(
                                        onClick = {
                                            if (isListeningMic) {
                                                activeRecognizer?.stopListening()
                                                isListeningMic = false
                                            } else {
                                                val granted = ContextCompat.checkSelfPermission(
                                                    context,
                                                    Manifest.permission.RECORD_AUDIO
                                                ) == PackageManager.PERMISSION_GRANTED
                                                if (granted) {
                                                    startSpeechCapture()
                                                } else {
                                                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                                }
                                            }
                                        },
                                        enabled = !hasChecked,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isListeningMic) {
                                                MaterialTheme.colorScheme.error
                                            } else {
                                                MaterialTheme.colorScheme.primary
                                            }
                                        ),
                                        shape = RoundedCornerShape(18.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(56.dp)
                                            .testTag("speak_mic_button")
                                    ) {
                                        Icon(
                                            imageVector = if (isListeningMic) Icons.Filled.Stop else Icons.Filled.Mic,
                                            contentDescription = uiText("Микрофон", "Microphone")
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isListeningMic) {
                                                uiText("Сонсож байна... Зогсоох", "Listening... Stop")
                                            } else {
                                                uiText("Ярьж шалгах", "Speak to Check")
                                            },
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                    }

                                    if (spokenTranscript.isNotBlank()) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceContainer,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = uiText(
                                                    "Таны хэлсэн: \"$spokenTranscript\"",
                                                    "You said: \"$spokenTranscript\""
                                                ),
                                                style = MaterialTheme.typography.bodyMedium,
                                                modifier = Modifier.padding(12.dp)
                                            )
                                        }
                                    }

                                    if (!hasChecked) {
                                        OutlinedTextField(
                                            value = typedFallback,
                                            onValueChange = { typedFallback = it },
                                            label = {
                                                Text(
                                                    uiText(
                                                        "Эсвэл энд бичиж шалгана уу",
                                                        "Or type your answer here"
                                                    )
                                                )
                                            },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        TextButton(
                                            onClick = {
                                                hasChecked = true
                                                isCurrentCorrect = true
                                                correctCount++
                                            }
                                        ) {
                                            Text(
                                                uiText(
                                                    "Одоогоор алгасах (сонссон гэж тэмдэглэх)",
                                                    "Skip for now (mark as practiced)"
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (speechStatusNote != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = speechStatusNote ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        AnimatedVisibility(visible = hasChecked) {
                            Surface(
                                color = if (isCurrentCorrect) {
                                    MaterialTheme.colorScheme.tertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.errorContainer
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = if (isCurrentCorrect) {
                                            uiText("✅ Зөв байна! Маш сайн!", "✅ Correct! Well done!")
                                        } else {
                                            uiText(
                                                "❌ Зөв хариу: ${currentExercise.correctAnswer}",
                                                "❌ Correct answer: ${currentExercise.correctAnswer}"
                                            )
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCurrentCorrect) {
                                            MaterialTheme.colorScheme.onTertiaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onErrorContainer
                                        }
                                    )
                                    if (currentExercise.grammarNoteMn.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = currentExercise.grammarNoteMn,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (isCurrentCorrect) {
                                                MaterialTheme.colorScheme.onTertiaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onErrorContainer
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val canCheck = when (currentExercise.type) {
                        ExerciseType.MULTIPLE_CHOICE, ExerciseType.LISTEN_CHOICE -> selectedOption != null
                        ExerciseType.SENTENCE_BUILD -> builtWords.isNotEmpty()
                        ExerciseType.SPEAK_CHECK -> typedFallback.isNotBlank()
                    }

                    if (!hasChecked) {
                        Button(
                            onClick = {
                                val userAnswer = when (currentExercise.type) {
                                    ExerciseType.MULTIPLE_CHOICE, ExerciseType.LISTEN_CHOICE -> selectedOption.orEmpty()
                                    ExerciseType.SENTENCE_BUILD -> builtWords.joinToString(" ")
                                    ExerciseType.SPEAK_CHECK -> typedFallback.trim()
                                }
                                val matched = if (currentExercise.type == ExerciseType.SPEAK_CHECK) {
                                    LanguageSpeechManager.matchesSpokenText(userAnswer, currentExercise.expectedSpeechText)
                                } else {
                                    userAnswer.trim() == currentExercise.correctAnswer.trim()
                                }
                                hasChecked = true
                                isCurrentCorrect = matched
                                if (matched) correctCount++
                            },
                            enabled = canCheck,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("lesson_check_button")
                        ) {
                            Text(uiText("Шалгах", "Check"), style = MaterialTheme.typography.titleMedium)
                        }
                    } else {
                        Button(
                            onClick = {
                                if (currentIndex + 1 < exercises.size) {
                                    currentIndex++
                                } else {
                                    isFinished = true
                                    onCompleteLesson(correctCount, exercises.size)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCurrentCorrect) {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("lesson_next_button")
                        ) {
                            Text(
                                text = if (currentIndex + 1 < exercises.size) {
                                    uiText("Дараагийнх", "Next")
                                } else {
                                    uiText("Дуусгах", "Finish")
                                },
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
        }
    }
}
