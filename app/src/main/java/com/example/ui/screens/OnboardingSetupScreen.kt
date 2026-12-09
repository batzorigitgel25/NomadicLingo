package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.PlacementTestCatalog
import com.example.data.WorldLanguagesCatalog
import com.example.model.PlacementQuestion
import com.example.model.ProficiencyLevel
import com.example.model.TargetLanguage
import com.example.ui.components.AlkhanKheeDivider
import com.example.ui.i18n.AppLanguagePrefs
import com.example.ui.i18n.AppUiLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.MnEnTogglePill
import com.example.ui.i18n.localizedName
import com.example.ui.i18n.localizedScriptHint
import com.example.ui.i18n.regionLabel
import com.example.ui.i18n.uiText

private enum class OnboardingStep {
    CHOOSE_LANGUAGE,
    LEVEL_QUIZ,
    RESULT_SUMMARY
}

@Composable
fun OnboardingSetupScreen(
    learnerName: String,
    initialLanguage: TargetLanguage,
    customLanguages: List<TargetLanguage>,
    startDirectlyAtQuiz: Boolean = false,
    canDismiss: Boolean = false,
    onDismiss: () -> Unit = {},
    onCompleteSetup: (TargetLanguage, ProficiencyLevel, Long) -> Unit
) {
    val context = LocalContext.current
    val uiLang = LocalAppLanguage.current
    val isEn = uiLang == AppUiLanguage.EN

    var step by remember(startDirectlyAtQuiz) {
        mutableStateOf(
            if (startDirectlyAtQuiz) OnboardingStep.LEVEL_QUIZ else OnboardingStep.CHOOSE_LANGUAGE
        )
    }
    var chosenLanguage by remember(initialLanguage.code) { mutableStateOf(initialLanguage) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedRegion by remember { mutableStateOf("Бүгд") }
    var customLangInput by remember { mutableStateOf("") }

    var quizAttempt by remember { mutableIntStateOf(0) }
    val questions = remember(chosenLanguage.code, uiLang, quizAttempt) {
        PlacementTestCatalog.questionsForLanguage(chosenLanguage, uiLang)
    }
    var questionIndex by remember(chosenLanguage.code, uiLang, quizAttempt) { mutableIntStateOf(0) }
    var selectedOption by remember(chosenLanguage.code, uiLang, quizAttempt) { mutableStateOf<String?>(null) }
    var correctCount by remember(chosenLanguage.code, uiLang, quizAttempt) { mutableIntStateOf(0) }
    var assessedLevel by remember { mutableStateOf(ProficiencyLevel.A1) }
    var skippedToBeginner by remember { mutableStateOf(false) }

    fun resetQuiz() {
        quizAttempt += 1
        questionIndex = 0
        selectedOption = null
        correctCount = 0
        skippedToBeginner = false
    }

    BackHandler(enabled = step != OnboardingStep.CHOOSE_LANGUAGE || canDismiss) {
        when (step) {
            OnboardingStep.RESULT_SUMMARY -> step = OnboardingStep.LEVEL_QUIZ
            OnboardingStep.LEVEL_QUIZ -> {
                if (startDirectlyAtQuiz && canDismiss) {
                    onDismiss()
                } else {
                    step = OnboardingStep.CHOOSE_LANGUAGE
                }
            }
            OnboardingStep.CHOOSE_LANGUAGE -> if (canDismiss) onDismiss()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
            ) {
                // Header bar with step progress + MN/EN switch + optional close
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (step != OnboardingStep.CHOOSE_LANGUAGE) {
                                IconButton(
                                    onClick = {
                                        step = when (step) {
                                            OnboardingStep.RESULT_SUMMARY -> OnboardingStep.LEVEL_QUIZ
                                            OnboardingStep.LEVEL_QUIZ -> OnboardingStep.CHOOSE_LANGUAGE
                                            OnboardingStep.CHOOSE_LANGUAGE -> OnboardingStep.CHOOSE_LANGUAGE
                                        }
                                    },
                                    modifier = Modifier.testTag("onboarding_back_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = uiText("Буцах", "Back")
                                    )
                                }
                            } else if (canDismiss) {
                                IconButton(
                                    onClick = onDismiss,
                                    modifier = Modifier.testTag("onboarding_close_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = uiText("Хаах", "Close")
                                    )
                                }
                            }
                            Text(
                                text = when (step) {
                                    OnboardingStep.CHOOSE_LANGUAGE -> uiText("1/2 • Хэл сонгох", "Step 1/2 • Language")
                                    OnboardingStep.LEVEL_QUIZ -> uiText("2/2 • Түвшин шалгах", "Step 2/2 • Level Check")
                                    OnboardingStep.RESULT_SUMMARY -> uiText("Дүн • Бэлэн боллоо", "Result • Ready")
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        MnEnTogglePill(
                            current = uiLang,
                            onSelect = { AppLanguagePrefs.setLanguage(context, it) }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    val stepProgress = when (step) {
                        OnboardingStep.CHOOSE_LANGUAGE -> 0.38f
                        OnboardingStep.LEVEL_QUIZ -> {
                            val qRatio = if (questions.isNotEmpty()) {
                                (questionIndex + 1).toFloat() / questions.size.toFloat()
                            } else 1f
                            0.4f + (0.45f * qRatio)
                        }
                        OnboardingStep.RESULT_SUMMARY -> 1f
                    }
                    LinearProgressIndicator(
                        progress = { stepProgress },
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }

                AlkhanKheeDivider(modifier = Modifier.padding(horizontal = 18.dp))

                AnimatedContent(
                    targetState = step,
                    label = "onboarding_step_transition",
                    modifier = Modifier.weight(1f)
                ) { currentStep ->
                    when (currentStep) {
                        OnboardingStep.CHOOSE_LANGUAGE -> ChooseLanguageStep(
                            learnerName = learnerName,
                            chosenLanguage = chosenLanguage,
                            customLanguages = customLanguages,
                            searchQuery = searchQuery,
                            selectedRegion = selectedRegion,
                            customLangInput = customLangInput,
                            uiLang = uiLang,
                            onSearchChange = { searchQuery = it },
                            onRegionChange = { selectedRegion = it },
                            onCustomLangInputChange = { customLangInput = it },
                            onSelectLanguage = { lang ->
                                chosenLanguage = lang
                                resetQuiz()
                            },
                            onAddCustomLanguage = { rawName ->
                                val custom = WorldLanguagesCatalog.buildCustomLanguage(rawName)
                                chosenLanguage = custom
                                customLangInput = ""
                                resetQuiz()
                            },
                            onContinueToQuiz = {
                                resetQuiz()
                                step = OnboardingStep.LEVEL_QUIZ
                            },
                            onSkipDirectBeginner = {
                                onCompleteSetup(chosenLanguage, ProficiencyLevel.A1, 0L)
                            }
                        )

                        OnboardingStep.LEVEL_QUIZ -> {
                            val currentQuestion = questions.getOrNull(questionIndex)
                            if (currentQuestion == null) {
                                assessedLevel = ProficiencyLevel.A1
                                step = OnboardingStep.RESULT_SUMMARY
                            } else {
                                LevelQuizStep(
                                    language = chosenLanguage,
                                    question = currentQuestion,
                                    questionIndex = questionIndex,
                                    totalQuestions = questions.size,
                                    selectedOption = selectedOption,
                                    uiLang = uiLang,
                                    onSelectOption = { option ->
                                        if (selectedOption == null) {
                                            selectedOption = option
                                            if (option == currentQuestion.correctAnswer) {
                                                correctCount += 1
                                            }
                                        }
                                    },
                                    onNext = {
                                        if (questionIndex + 1 < questions.size) {
                                            questionIndex += 1
                                            selectedOption = null
                                        } else {
                                            assessedLevel = PlacementTestCatalog.evaluateLevel(
                                                correctCount = correctCount,
                                                totalCount = questions.size
                                            )
                                            skippedToBeginner = false
                                            step = OnboardingStep.RESULT_SUMMARY
                                        }
                                    },
                                    onSkipAsBeginner = {
                                        assessedLevel = ProficiencyLevel.A1
                                        skippedToBeginner = true
                                        step = OnboardingStep.RESULT_SUMMARY
                                    }
                                )
                            }
                        }

                        OnboardingStep.RESULT_SUMMARY -> LevelResultStep(
                            language = chosenLanguage,
                            assessedLevel = assessedLevel,
                            correctCount = correctCount,
                            totalQuestions = questions.size,
                            skippedToBeginner = skippedToBeginner,
                            isEn = isEn,
                            uiLang = uiLang,
                            onChangeLevel = { assessedLevel = it },
                            onRetake = {
                                resetQuiz()
                                step = OnboardingStep.LEVEL_QUIZ
                            },
                            onChangeLanguage = {
                                step = OnboardingStep.CHOOSE_LANGUAGE
                            },
                            onStartLearning = {
                                val bonusXp = if (skippedToBeginner) 0L else 15L
                                onCompleteSetup(chosenLanguage, assessedLevel, bonusXp)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChooseLanguageStep(
    learnerName: String,
    chosenLanguage: TargetLanguage,
    customLanguages: List<TargetLanguage>,
    searchQuery: String,
    selectedRegion: String,
    customLangInput: String,
    uiLang: AppUiLanguage,
    onSearchChange: (String) -> Unit,
    onRegionChange: (String) -> Unit,
    onCustomLangInputChange: (String) -> Unit,
    onSelectLanguage: (TargetLanguage) -> Unit,
    onAddCustomLanguage: (String) -> Unit,
    onContinueToQuiz: () -> Unit,
    onSkipDirectBeginner: () -> Unit
) {
    val allCombined = remember(customLanguages, chosenLanguage) {
        (listOf(chosenLanguage) + customLanguages + WorldLanguagesCatalog.allLanguages)
            .distinctBy { it.code }
    }
    val regionChips = remember {
        WorldLanguagesCatalog.regions
    }
    val filtered = remember(allCombined, searchQuery, selectedRegion, uiLang) {
        val q = searchQuery.trim().lowercase()
        allCombined.filter { lang ->
            val matchesRegion = selectedRegion == "Бүгд" || lang.regionMn == selectedRegion
            val matchesQuery = q.isEmpty() ||
                lang.nameMn.lowercase().contains(q) ||
                lang.localizedName(AppUiLanguage.EN).lowercase().contains(q) ||
                lang.nativeName.lowercase().contains(q) ||
                lang.localizedName(uiLang).lowercase().contains(q) ||
                lang.code.lowercase().contains(q)
            matchesRegion && matchesQuery
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                val safeName = learnerName.ifBlank { uiText("Суралцагч", "Learner") }
                Text(
                    text = uiText(
                        "Сайн уу, $safeName! 👋",
                        "Welcome, $safeName! 👋"
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = uiText(
                        "Ямар хэл сурахаа сонгоод, дараа нь түвшин шалгах богино сорил өгөөрэй.",
                        "Pick the language you want to learn, then take a quick level check."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    singleLine = true,
                    placeholder = {
                        Text(uiText("75+ хэлнээс хайх (жишээ нь: Англи, Солонгос)...", "Search 75+ languages..."))
                    },
                    leadingIcon = {
                        Icon(imageVector = Icons.Filled.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(
                                    imageVector = Icons.Filled.Clear,
                                    contentDescription = uiText("Цэвэрлэх", "Clear")
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboarding_language_search")
                )

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(regionChips) { region ->
                        FilterChip(
                            selected = selectedRegion == region,
                            onClick = { onRegionChange(region) },
                            label = { Text(regionLabel(region, uiLang)) }
                        )
                    }
                }
            }

            items(filtered, key = { it.code }) { lang ->
                val isSelected = lang.code == chosenLanguage.code
                Surface(
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clickable { onSelectLanguage(lang) }
                        .testTag("onboarding_lang_${lang.code}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = lang.flagEmoji,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${lang.localizedName(uiLang)} • ${lang.nativeName}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = lang.localizedScriptHint(uiLang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = uiText("Сонгосон", "Selected"),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = uiText("Жагсаалтад байхгүй хэл нэмэх", "Add another world language"),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = customLangInput,
                                onValueChange = { if (it.length <= 40) onCustomLangInputChange(it) },
                                singleLine = true,
                                placeholder = { Text(uiText("Хэлний нэр...", "Language name...")) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = { onAddCustomLanguage(customLangInput) },
                                enabled = customLangInput.trim().length >= 2,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.height(52.dp)
                            ) {
                                Icon(imageVector = Icons.Filled.Add, contentDescription = null)
                            }
                        }
                    }
                }
            }
        }

        // Bottom Sticky Action Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            shadowElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Button(
                    onClick = onContinueToQuiz,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("onboarding_continue_to_quiz")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Quiz,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = uiText(
                            "${chosenLanguage.flagEmoji} ${chosenLanguage.localizedName(uiLang)} — Түвшин шалгах",
                            "${chosenLanguage.flagEmoji} ${chosenLanguage.localizedName(uiLang)} — Level Check"
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                TextButton(
                    onClick = onSkipDirectBeginner,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .testTag("onboarding_skip_to_lessons")
                ) {
                    Text(
                        text = uiText(
                            "Шууд анхан шатнаас эхлэх (A1)",
                            "Skip quiz & start from Beginner (A1)"
                        ),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun LevelQuizStep(
    language: TargetLanguage,
    question: PlacementQuestion,
    questionIndex: Int,
    totalQuestions: Int,
    selectedOption: String?,
    uiLang: AppUiLanguage,
    onSelectOption: (String) -> Unit,
    onNext: () -> Unit,
    onSkipAsBeginner: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(50)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(text = language.flagEmoji, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${language.localizedName(uiLang)} • ${question.targetLevel.code}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            Text(
                text = uiText(
                    "Асуулт ${questionIndex + 1}/$totalQuestions",
                    "Question ${questionIndex + 1}/$totalQuestions"
                ),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = question.prompt,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (question.targetSnippet.isNotBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = question.targetSnippet,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            question.options.forEachIndexed { idx, option ->
                val isAnswered = selectedOption != null
                val isPicked = selectedOption == option
                val isCorrect = option == question.correctAnswer

                val containerColor = when {
                    !isAnswered -> MaterialTheme.colorScheme.surfaceContainerLow
                    isCorrect -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                    isPicked -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                    else -> MaterialTheme.colorScheme.surfaceContainerLow
                }
                val borderColor = when {
                    !isAnswered -> MaterialTheme.colorScheme.outlineVariant
                    isCorrect -> MaterialTheme.colorScheme.tertiary
                    isPicked -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.outlineVariant
                }

                Surface(
                    color = containerColor,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(if (isPicked || (isAnswered && isCorrect)) 2.dp else 1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clickable(enabled = !isAnswered) { onSelectOption(option) }
                        .testTag("placement_option_$idx")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = CircleShape,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${'A' + idx}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (isAnswered && isCorrect) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            }
        }

        if (selectedOption != null && question.explanation.isNotBlank()) {
            Surface(
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = question.explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        if (selectedOption != null) {
            Button(
                onClick = onNext,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("placement_next_button")
            ) {
                Text(
                    text = if (questionIndex + 1 < totalQuestions) {
                        uiText("Дараагийн асуулт", "Next Question")
                    } else {
                        uiText("Түвшний үр дүн харах", "See My Level")
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
            }
        } else {
            OutlinedButton(
                onClick = onSkipAsBeginner,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("placement_skip_beginner_button")
            ) {
                Text(
                    text = uiText(
                        "Энэ хэлийг шинээр эхэлж байна (Алгасах → A1)",
                        "I'm brand new to this language (Skip → A1)"
                    ),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun LevelResultStep(
    language: TargetLanguage,
    assessedLevel: ProficiencyLevel,
    correctCount: Int,
    totalQuestions: Int,
    skippedToBeginner: Boolean,
    isEn: Boolean,
    uiLang: AppUiLanguage,
    onChangeLevel: (ProficiencyLevel) -> Unit,
    onRetake: () -> Unit,
    onChangeLanguage: () -> Unit,
    onStartLearning: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = CircleShape,
            modifier = Modifier.size(84.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(44.dp)
                )
            }
        }

        Text(
            text = "${language.flagEmoji} ${language.localizedName(uiLang)}",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
            ),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = assessedLevel.localizedTitle(isEn),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                    )
                }

                Text(
                    text = assessedLevel.localizedDescription(isEn),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                if (!skippedToBeginner && totalQuestions > 0) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = uiText(
                                "Сорилын дүн: $correctCount/$totalQuestions зөв • +15 XP урамшуулал",
                                "Quiz score: $correctCount/$totalQuestions correct • +15 XP bonus"
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = uiText("Хэрэв хүсвэл түвшнээ өөрчилж болно:", "Adjust your starting level if needed:"),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ProficiencyLevel.entries) { lvl ->
                    FilterChip(
                        selected = assessedLevel == lvl,
                        onClick = { onChangeLevel(lvl) },
                        leadingIcon = if (assessedLevel == lvl) {
                            { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                        label = { Text(lvl.localizedTitle(isEn)) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = onStartLearning,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("onboarding_finish_button")
        ) {
            Text(
                text = uiText("Суралцаж эхлэх", "Start Learning"),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onRetake,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text(uiText("Дахин шалгах", "Retake"))
            }
            OutlinedButton(
                onClick = onChangeLanguage,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Translate,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(uiText("Хэл солих", "Change"))
            }
        }
    }
}
