package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.MathCatalog
import com.example.data.MathDifficulty
import com.example.data.MathFormulaCard
import com.example.data.MathQuestion
import com.example.data.MathTopic
import com.example.model.LanguageProgress
import com.example.model.VocabProgress
import com.example.ui.i18n.AppUiLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.uiText
import kotlin.math.roundToInt

private enum class MathMode(val labelMn: String, val labelEn: String) {
    PRACTICE("Бодлого бодох", "Practice Quiz"),
    FORMULAS("Томьёоны карт", "Formula Cards")
}

@Composable
fun MathScreen(
    mathProgress: LanguageProgress?,
    vocabProgress: Map<String, VocabProgress>,
    onCompleteMathStage: (stageId: String, correctCount: Int, totalCount: Int, baseXp: Long) -> Unit,
    onRecordFormulaReview: (cardId: String, mastered: Boolean) -> Unit,
    onBackToLanguages: () -> Unit = {},
    onOpenLanguagePicker: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiLang = LocalAppLanguage.current
    val isEn = uiLang == AppUiLanguage.EN

    var activeMode by remember { mutableStateOf(MathMode.PRACTICE) }
    var selectedDifficulty by remember { mutableStateOf(MathDifficulty.EASY) }
    var activeQuizTopic by remember { mutableStateOf<MathTopic?>(null) }
    var quizQuestions by remember { mutableStateOf<List<MathQuestion>>(emptyList()) }
    var quizSessionNonce by remember { mutableIntStateOf(0) }

    val activeTopic = activeQuizTopic
    if (activeTopic != null && quizQuestions.isNotEmpty()) {
        BackHandler {
            activeQuizTopic = null
            quizQuestions = emptyList()
        }
        MathQuizRunner(
            topic = activeTopic,
            difficulty = selectedDifficulty,
            questions = quizQuestions,
            sessionNonce = quizSessionNonce,
            isEn = isEn,
            onReplay = {
                quizSessionNonce++
                quizQuestions = MathCatalog.generatePracticeSet(activeTopic, selectedDifficulty)
            },
            onComplete = { correct, total ->
                val stageId = "math_${activeTopic.id}_${selectedDifficulty.id}"
                onCompleteMathStage(stageId, correct, total, selectedDifficulty.xpReward)
            },
            onExit = {
                activeQuizTopic = null
                quizQuestions = emptyList()
            },
            modifier = modifier
        )
        return
    }

    val completedStageIds = mathProgress?.completedLessonIds?.toSet() ?: emptySet()
    val mathXp = mathProgress?.xp ?: 0L

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "math_language_nav_row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onBackToLanguages,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("math_back_to_languages_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(uiText("Хэлний хичээлүүд", "Languages"))
                    }
                    OutlinedButton(
                        onClick = onOpenLanguagePicker,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("math_open_language_picker_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Public,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(uiText("Бүх хэл (75+)", "All (75+)"))
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Calculate,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = uiText("Математикийн Дасгал", "Mathematics Studio"),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = uiText(
                                    "Тооцоолол, бутархай, алгебр, геометрийн бодлого ба томьёонуудыг офлайнаар давтаарай.",
                                    "Practice arithmetic, fractions, algebra, geometry, and formula cards offline."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.Bolt,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "$mathXp XP",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                                Text(
                                    text = uiText(
                                        "${completedStageIds.size}/12 шат",
                                        "${completedStageIds.size}/12 stages"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MathMode.entries.forEach { mode ->
                        FilterChip(
                            selected = activeMode == mode,
                            onClick = { activeMode = mode },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (mode == MathMode.PRACTICE) {
                                        Icons.Filled.Calculate
                                    } else {
                                        Icons.Filled.Functions
                                    },
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(uiText(mode.labelMn, mode.labelEn)) },
                            modifier = Modifier.testTag("math_mode_${mode.name.lowercase()}")
                        )
                    }
                }
            }

            if (activeMode == MathMode.PRACTICE) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = uiText("Хүндрэлийн түвшин:", "Difficulty level:"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(MathDifficulty.entries) { diff ->
                                FilterChip(
                                    selected = selectedDifficulty == diff,
                                    onClick = { selectedDifficulty = diff },
                                    label = {
                                        Text(
                                            "${if (isEn) diff.labelEn else diff.labelMn} (+${diff.xpReward} XP)"
                                        )
                                    },
                                    modifier = Modifier.testTag("math_difficulty_${diff.id}")
                                )
                            }
                        }
                    }
                }

                items(MathTopic.entries, key = { it.id }) { topic ->
                    val stageId = "math_${topic.id}_${selectedDifficulty.id}"
                    val isCompleted = completedStageIds.contains(stageId)
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ),
                        border = BorderStroke(
                            if (isCompleted) 1.5.dp else 1.dp,
                            if (isCompleted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                quizSessionNonce++
                                quizQuestions = MathCatalog.generatePracticeSet(topic, selectedDifficulty)
                                activeQuizTopic = topic
                            }
                            .testTag("math_topic_card_${topic.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = if (isCompleted) {
                                    MaterialTheme.colorScheme.tertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer
                                },
                                shape = CircleShape,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = topic.iconEmoji,
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (isEn) topic.titleEn else topic.titleMn,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (isCompleted) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = uiText("Давсан", "Completed"),
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = if (isEn) topic.subtitleEn else topic.subtitleMn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primary,
                                shape = CircleShape,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = uiText("Бодлого эхлүүлэх", "Start math quiz"),
                                        tint = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    MathFormulasSection(
                        cards = MathCatalog.formulaCards,
                        vocabProgress = vocabProgress,
                        isEn = isEn,
                        onRecordFormulaReview = onRecordFormulaReview
                    )
                }
            }
        }
    }
}

@Composable
private fun MathFormulasSection(
    cards: List<MathFormulaCard>,
    vocabProgress: Map<String, VocabProgress>,
    isEn: Boolean,
    onRecordFormulaReview: (cardId: String, mastered: Boolean) -> Unit
) {
    var cardIndex by remember { mutableIntStateOf(0) }
    var flipped by remember(cardIndex) { mutableStateOf(false) }

    val masteredCount = cards.count { vocabProgress[it.id]?.mastery == "mastered" }
    val remainingCount = (cards.size - masteredCount).coerceAtLeast(0)
    val fraction = if (cards.isNotEmpty()) masteredCount.toFloat() / cards.size.toFloat() else 0f
    val animatedFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 260f),
        label = "math_formula_progress"
    )

    val currentCard = cards[cardIndex.coerceIn(0, cards.lastIndex)]
    val rotationY by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 360f),
        label = "math_card_flip"
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("math_formula_progress_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEn) "Formula Mastery" else "Томьёо цээжилсэн ахиц",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${(fraction * 100f).roundToInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
                LinearProgressIndicator(
                    progress = { animatedFraction },
                    color = MaterialTheme.colorScheme.tertiary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isEn) "Mastered: $masteredCount" else "Цээжилсэн: $masteredCount",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Text(
                        text = if (isEn) "Remaining: $remainingCount" else "Үлдсэн: $remainingCount",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        val isMastered = vocabProgress[currentCard.id]?.mastery == "mastered"
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (rotationY > 90f) {
                    MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                }
            ),
            border = BorderStroke(
                1.5.dp,
                if (isMastered) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.outline
            ),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .graphicsLayer {
                    this.rotationY = rotationY
                    cameraDistance = 12f * density
                }
                .clickable { flipped = !flipped }
                .testTag("math_formula_flip_card")
        ) {
            if (rotationY <= 90f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${currentCard.topic.iconEmoji} ${if (isEn) currentCard.titleEn else currentCard.titleMn}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${cardIndex + 1} / ${cards.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = currentCard.formula,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center)
                    )
                    Row(
                        modifier = Modifier.align(Alignment.BottomEnd),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Flip,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isEn) "Tap for example" else "Жишээ харах",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { this.rotationY = 180f }
                        .padding(18.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = currentCard.example,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (isEn) currentCard.explanationEn else currentCard.explanationMn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    onRecordFormulaReview(currentCard.id, false)
                    flipped = false
                    cardIndex = (cardIndex + 1) % cards.size
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isEn) "Review" else "Давтах")
            }
            Button(
                onClick = {
                    onRecordFormulaReview(currentCard.id, true)
                    flipped = false
                    cardIndex = (cardIndex + 1) % cards.size
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (isEn) "Got it (+5 XP)" else "Мэдлээ (+5 XP)")
            }
        }
    }
}

@Composable
private fun MathQuizRunner(
    topic: MathTopic,
    difficulty: MathDifficulty,
    questions: List<MathQuestion>,
    sessionNonce: Int,
    isEn: Boolean,
    onReplay: () -> Unit,
    onComplete: (Int, Int) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    var index by remember(sessionNonce) { mutableIntStateOf(0) }
    var selectedAnswer by remember(sessionNonce, index) { mutableStateOf<String?>(null) }
    var checked by remember(sessionNonce, index) { mutableStateOf(false) }
    var correctCount by remember(sessionNonce) { mutableIntStateOf(0) }
    var finished by remember(sessionNonce) { mutableStateOf(false) }

    val question = questions.getOrNull(index)

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onExit,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = if (isEn) "Back" else "Буцах"
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${topic.iconEmoji} ${if (isEn) topic.titleEn else topic.titleMn} • ${if (isEn) difficulty.labelEn else difficulty.labelMn}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (!finished) {
                        Text(
                            text = "${index + 1} / ${questions.size} • ${if (isEn) "Correct" else "Зөв"}: $correctCount",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = {
                    if (finished) 1f else (index + 1).toFloat() / questions.size.toFloat()
                },
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
            )

            if (finished) {
                val pct = ((correctCount.toFloat() / questions.size.toFloat()) * 100f).roundToInt()
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("math_quiz_summary_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(52.dp)
                        )
                        Text(
                            text = if (isEn) "Math Practice Complete!" else "Математикийн дасгал дууслаа!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "$correctCount / ${questions.size} ($pct%)",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Button(
                            onClick = onReplay,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("math_quiz_replay_button")
                        ) {
                            Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isEn) "Practice New Problems" else "Шинэ бодлого бодох")
                        }
                        OutlinedButton(
                            onClick = onExit,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(if (isEn) "Back to Topics" else "Сэдвүүд рүү буцах")
                        }
                    }
                }
            } else if (question != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isEn) question.questionEn else question.questionMn,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = question.expression,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    question.options.forEachIndexed { optIdx, option ->
                        val isSelected = selectedAnswer == option
                        val isCorrect = option == question.correctAnswer
                        val containerColor = when {
                            !checked && isSelected -> MaterialTheme.colorScheme.primaryContainer
                            checked && isCorrect -> MaterialTheme.colorScheme.tertiaryContainer
                            checked && isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.surfaceContainerLow
                        }
                        val borderColor = when {
                            !checked && isSelected -> MaterialTheme.colorScheme.primary
                            checked && isCorrect -> MaterialTheme.colorScheme.tertiary
                            checked && isSelected && !isCorrect -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }

                        Surface(
                            color = containerColor,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(if (isSelected || (checked && isCorrect)) 2.dp else 1.dp, borderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clickable(enabled = !checked) { selectedAnswer = option }
                                .testTag("math_option_$optIdx")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = option,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                if (checked && isCorrect) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary
                                    )
                                } else if (checked && isSelected && !isCorrect) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }

                if (checked) {
                    val isRight = selectedAnswer == question.correctAnswer
                    Surface(
                        color = if (isRight) {
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f)
                        } else {
                            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (isRight) {
                                    if (isEn) "Correct!" else "Зөв байна!"
                                } else {
                                    if (isEn) "Answer: ${question.correctAnswer}" else "Зөв хариу: ${question.correctAnswer}"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isEn) question.explanationEn else question.explanationMn,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        if (!checked) {
                            if (selectedAnswer == question.correctAnswer) {
                                correctCount++
                            }
                            checked = true
                        } else if (index < questions.lastIndex) {
                            index++
                        } else {
                            finished = true
                            onComplete(correctCount, questions.size)
                        }
                    },
                    enabled = checked || selectedAnswer != null,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("math_check_next_button")
                ) {
                    Text(
                        when {
                            !checked -> if (isEn) "Check Answer" else "Шалгах"
                            index < questions.lastIndex -> if (isEn) "Next Problem" else "Дараагийн бодлого"
                            else -> if (isEn) "Finish & Claim XP" else "Дуусгах ба XP авах"
                        }
                    )
                }
            }
        }
    }
}
