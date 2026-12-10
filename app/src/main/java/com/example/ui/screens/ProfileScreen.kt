package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AchievementCatalog
import com.example.data.EvaluatedBadge
import com.example.data.WorldLanguagesCatalog
import com.example.firebase.detectMobileServicesEnvironment
import com.example.model.LanguageProgress
import com.example.model.ProficiencyLevel
import com.example.model.TargetLanguage
import com.example.model.UserProfile
import com.example.model.VocabProgress
import com.example.notifications.PracticeReminderScheduler
import com.example.ui.components.AchievementsShowcaseSection
import com.example.ui.components.AlkhanKheeDivider
import com.example.ui.i18n.AppLanguagePrefs
import com.example.ui.i18n.AppUiLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.MnEnTogglePill
import com.example.ui.i18n.localizedName
import com.example.ui.i18n.uiText
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.AppThemePrefs
import java.text.DateFormat
import java.util.Date

@Composable
fun ProfileScreen(
    profile: UserProfile,
    selectedLanguage: TargetLanguage,
    customLanguages: List<TargetLanguage>,
    languageProgressMap: Map<String, LanguageProgress>,
    vocabProgressMap: Map<String, VocabProgress>,
    userEmail: String? = null,
    badges: List<EvaluatedBadge> = remember(profile, languageProgressMap, vocabProgressMap) {
        AchievementCatalog.evaluateAll(profile, languageProgressMap, vocabProgressMap)
    },
    isOnline: Boolean = true,
    isOfflineGuestMode: Boolean = false,
    onSelectLanguage: (TargetLanguage) -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onOpenLevelAssessment: () -> Unit = {},
    onUpdateDailyGoal: (Long) -> Unit,
    onSignInFromOffline: () -> Unit = {},
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uiLang = LocalAppLanguage.current
    val masteredWordsCount = vocabProgressMap.values.count {
        it.mastery == "mastered" && it.languageCode != "math"
    }
    var showSettingsSheet by rememberSaveable { mutableStateOf(false) }

    val displayedLanguages = remember(selectedLanguage, customLanguages, languageProgressMap, vocabProgressMap) {
        filterUsedStudiedLanguages(
            selectedLanguage = selectedLanguage,
            customLanguages = customLanguages,
            languageProgressMap = languageProgressMap,
            vocabProgressMap = vocabProgressMap
        )
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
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
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = uiText("Хэрэглэгчийн профайл", "User Profile"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = if (isOfflineGuestMode) {
                                            uiText("Зочин", "Guest")
                                        } else {
                                            uiText("Профайл", "Profile")
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    IconButton(
                                        onClick = { showSettingsSheet = true },
                                        modifier = Modifier
                                            .size(40.dp)
                                            .minimumInteractiveComponentSize()
                                            .testTag("profile_settings_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Settings,
                                            contentDescription = uiText("Тохиргоо", "Settings"),
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = CircleShape,
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = uiText("Хэрэглэгчийн зураг", "User avatar"),
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text(
                                    text = profile.displayName.ifBlank { uiText("Суралцагч", "Learner") },
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (!userEmail.isNullOrBlank()) {
                                    Text(
                                        text = userEmail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = uiText(
                                        "Идэвхтэй хэл: ${selectedLanguage.flagEmoji} ${selectedLanguage.nameMn}",
                                        "Active language: ${selectedLanguage.flagEmoji} ${selectedLanguage.localizedName(uiLang)}"
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                val currentLevel = ProficiencyLevel.fromCode(profile.proficiencyLevel)
                                Text(
                                    text = uiText(
                                        "Одоогийн түвшин: ${currentLevel.localizedTitle(false)}",
                                        "Current level: ${currentLevel.localizedTitle(true)}"
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onOpenLevelAssessment,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("profile_level_assessment_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Quiz,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(uiText("Хэл сонгох ба Түвшин шалгах", "Choose Language & Check Level"))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatTile(
                                icon = Icons.Filled.Bolt,
                                label = uiText("Нийт XP", "Total XP"),
                                value = "${profile.totalXp}",
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                icon = Icons.Filled.LocalFireDepartment,
                                label = uiText("Цуваа", "Streak"),
                                value = if (uiLang == AppUiLanguage.EN) "${profile.streakDays}d" else "${profile.streakDays} өдөр",
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                icon = Icons.Filled.Style,
                                label = uiText("Цээжилсэн үг", "Mastered"),
                                value = "$masteredWordsCount",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            item {
                AchievementsShowcaseSection(badges = badges)
            }

            item {
                AlkhanKheeDivider()
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = uiText("Судалж буй хэлнүүд", "Languages"),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    OutlinedButton(
                        onClick = onOpenLanguagePicker,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Public,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(uiText("75+ хэл", "75+ Languages"))
                    }
                }
            }

            if (displayedLanguages.isEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("empty_studied_languages_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = uiText(
                                    "Одоогоор дасгал хийсэн хэл алга байна",
                                    "No practiced languages yet"
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = uiText(
                                    "Аль нэг хэл дээр хичээл дуусгах эсвэл флаш карт ажилласны дараа энд зөвхөн таны хэрэглэж хийсэн хэлнүүд харагдана.",
                                    "After you complete a lesson or practice flashcards, only the languages you have actually studied will appear here."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(displayedLanguages, key = { it.code }) { lang ->
                    val prog = languageProgressMap[lang.code]
                    val completed = prog?.lessonsCompletedCount ?: 0L
                    val xp = prog?.xp ?: 0L
                    val reviewedCards = vocabProgressMap.values.count {
                        it.languageCode == lang.code && it.reviewCount > 0L
                    }
                    val usesPrebuilt = lang.isPrebuilt && uiLang == AppUiLanguage.MN
                    val expectedTotal = maxOf(if (usesPrebuilt) 4 else 3, completed.toInt())
                    val ratio = if (completed > 0L) {
                        (completed.toFloat() / expectedTotal.toFloat()).coerceIn(0f, 1f)
                    } else {
                        (reviewedCards.toFloat() / 5f).coerceIn(0.12f, 1f)
                    }
                    val isSelected = lang.code == selectedLanguage.code

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(
                            if (isSelected) 1.5.dp else 1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clickable { onSelectLanguage(lang) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${lang.flagEmoji} ${lang.localizedName(uiLang)} (${lang.nativeName})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = when {
                                        completed == 0L && reviewedCards > 0 -> if (uiLang == AppUiLanguage.EN) {
                                            "$xp XP • $reviewedCards cards"
                                        } else {
                                            "$xp XP • $reviewedCards карт"
                                        }
                                        uiLang == AppUiLanguage.EN -> "$xp XP • $completed/$expectedTotal lessons"
                                        else -> "$xp XP • $completed/$expectedTotal хичээл"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { ratio },
                                color = MaterialTheme.colorScheme.tertiary,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    if (showSettingsSheet) {
        val currentThemeMode by AppThemePrefs.current.collectAsStateWithLifecycle()
        ProfileSettingsSheet(
            profile = profile,
            isOnline = isOnline,
            isOfflineGuestMode = isOfflineGuestMode,
            currentThemeMode = currentThemeMode,
            onSelectThemeMode = { AppThemePrefs.setThemeMode(context, it) },
            onToggleUiLanguage = { AppLanguagePrefs.setLanguage(context, it) },
            onUpdateDailyGoal = onUpdateDailyGoal,
            onSignInFromOffline = {
                showSettingsSheet = false
                onSignInFromOffline()
            },
            onSignOut = {
                showSettingsSheet = false
                onSignOut()
            },
            onDismiss = { showSettingsSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileSettingsSheet(
    profile: UserProfile,
    isOnline: Boolean,
    isOfflineGuestMode: Boolean,
    currentThemeMode: AppThemeMode,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onToggleUiLanguage: (AppUiLanguage) -> Unit,
    onUpdateDailyGoal: (Long) -> Unit,
    onSignInFromOffline: () -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    val uiLang = LocalAppLanguage.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val goalOptions = listOf(50L, 100L, 250L, 500L, 1000L)
    var customGoalInput by remember(profile.dailyGoalXp) {
        mutableStateOf(profile.dailyGoalXp.toString())
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .testTag("profile_settings_sheet"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = uiText("Тохиргоо", "Settings"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = uiText("Хаах", "Close")
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiText("Аппын хэл", "App Language"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = uiText(
                                "Заавар болон AI багшийн хэлийг солих",
                                "Switch interface & AI explanation language"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    MnEnTogglePill(
                        current = uiLang,
                        onSelect = onToggleUiLanguage
                    )
                }
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_theme_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column {
                        Text(
                            text = uiText("Харагдах горим", "Appearance Theme"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = uiText(
                                "Цайвар, харанхуй эсвэл төхөөрөмжийн горим сонгох",
                                "Choose Light, Dark, or Device theme"
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AppThemeMode.entries.forEach { mode ->
                            val selected = currentThemeMode == mode
                            val icon = when (mode) {
                                AppThemeMode.LIGHT -> Icons.Filled.LightMode
                                AppThemeMode.DARK -> Icons.Filled.DarkMode
                                AppThemeMode.SYSTEM -> Icons.Filled.Smartphone
                            }
                            val label = if (uiLang == AppUiLanguage.EN) mode.labelEn else mode.labelMn
                            Surface(
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainer
                                },
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    }
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onSelectThemeMode(mode) }
                                    .testTag("theme_mode_${mode.code}")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 8.dp, vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        tint = if (selected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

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
                        text = uiText("Өдрийн зорилтот XP", "Daily XP Goal"),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(goalOptions) { goal ->
                            FilterChip(
                                selected = profile.dailyGoalXp == goal,
                                onClick = { onUpdateDailyGoal(goal) },
                                label = { Text("$goal XP") }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    val parsedCustomGoal = customGoalInput.trim().toLongOrNull()
                    val isCustomGoalValid = parsedCustomGoal != null && parsedCustomGoal in 10L..1_000_000L
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = customGoalInput,
                            onValueChange = { value ->
                                if (value.all { it.isDigit() } && value.length <= 7) {
                                    customGoalInput = value
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            label = {
                                Text(uiText("Өөрийн зорилго (XP)", "Custom goal (XP)"))
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("custom_goal_xp_input")
                        )
                        Button(
                            onClick = {
                                parsedCustomGoal?.let { onUpdateDailyGoal(it) }
                            },
                            enabled = isCustomGoalValid && parsedCustomGoal != profile.dailyGoalXp,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("save_custom_goal_button")
                        ) {
                            Text(uiText("Хадгалах", "Save"))
                        }
                    }
                }
            }

            run {
                val settingsContext = LocalContext.current
                var hasNotificationPermission by remember {
                    mutableStateOf(PracticeReminderScheduler.isPermissionGranted(settingsContext))
                }
                var remindersEnabled by remember {
                    mutableStateOf(PracticeReminderScheduler.isRemindersEnabled(settingsContext))
                }
                var nextCheckMs by remember {
                    mutableStateOf(PracticeReminderScheduler.getNextScheduledAtMs(settingsContext))
                }
                var permissionDeniedMessage by remember { mutableStateOf(false) }

                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { granted ->
                    hasNotificationPermission = granted
                    if (granted) {
                        permissionDeniedMessage = false
                        remindersEnabled = true
                        PracticeReminderScheduler.setRemindersEnabled(settingsContext, true)
                        nextCheckMs = PracticeReminderScheduler.getNextScheduledAtMs(settingsContext)
                    } else {
                        permissionDeniedMessage = true
                        remindersEnabled = false
                        PracticeReminderScheduler.setRemindersEnabled(settingsContext, false)
                        nextCheckMs = 0L
                    }
                }

                val isActive = remindersEnabled && hasNotificationPermission
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_reminder_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (isActive) {
                                        Icons.Filled.NotificationsActive
                                    } else {
                                        Icons.Filled.NotificationsOff
                                    },
                                    contentDescription = null,
                                    tint = if (isActive) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = uiText("24 цагийн давтлагын сануулга", "24h Practice Reminder"),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = uiText(
                                            "Апп нээгээгүй 24 цаг хэтэрвэл сануулах",
                                            "Notify if you haven't opened the app for 24h"
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = isActive,
                                onCheckedChange = { wantEnable ->
                                    if (wantEnable) {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                            !PracticeReminderScheduler.isPermissionGranted(settingsContext)
                                        ) {
                                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                        } else {
                                            permissionDeniedMessage = false
                                            remindersEnabled = true
                                            PracticeReminderScheduler.setRemindersEnabled(settingsContext, true)
                                            nextCheckMs = PracticeReminderScheduler.getNextScheduledAtMs(settingsContext)
                                        }
                                    } else {
                                        permissionDeniedMessage = false
                                        remindersEnabled = false
                                        PracticeReminderScheduler.setRemindersEnabled(settingsContext, false)
                                        nextCheckMs = 0L
                                    }
                                },
                                modifier = Modifier.testTag("reminder_toggle_switch")
                            )
                        }

                        if (isActive && nextCheckMs > 0L) {
                            val formattedTime = remember(nextCheckMs) {
                                DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                                    .format(Date(nextCheckMs))
                            }
                            Text(
                                text = uiText(
                                    "Дараагийн шалгалт: $formattedTime",
                                    "Next inactivity check: $formattedTime"
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        } else if (permissionDeniedMessage || (remindersEnabled && !hasNotificationPermission)) {
                            Text(
                                text = uiText(
                                    "Мэдэгдлийн зөвшөөрөл шаардлагатай. Төхөөрөмжийн тохиргооноос зөвшөөрнө үү.",
                                    "Notification permission is required. Enable notifications in device settings."
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            run {
                val settingsCtx = LocalContext.current
                val serviceEnv = remember(settingsCtx) {
                    detectMobileServicesEnvironment(settingsCtx)
                }
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_services_status")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uiText("Үйлчилгээний орчин", "Services Runtime"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = serviceEnv.statusBadge(uiLang == AppUiLanguage.EN),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }

            if (isOfflineGuestMode) {
                Button(
                    onClick = onSignInFromOffline,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("offline_sign_in_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Login,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        uiText(
                            "Google / Facebook-ээр нэвтэрэх",
                            "Sign In with Google / Facebook"
                        )
                    )
                }
            }

            OutlinedButton(
                onClick = onSignOut,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when {
                        isOfflineGuestMode && isOnline -> uiText("Туршилтаас гарах", "Exit Trial Mode")
                        isOfflineGuestMode -> uiText("Офлайн горимоос гарах", "Exit Offline Mode")
                        else -> uiText("Бүртгэлээс гарах", "Sign Out")
                    },
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}

@Composable
private fun StatTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

fun filterUsedStudiedLanguages(
    selectedLanguage: TargetLanguage,
    customLanguages: List<TargetLanguage>,
    languageProgressMap: Map<String, LanguageProgress>,
    vocabProgressMap: Map<String, VocabProgress>
): List<TargetLanguage> {
    val practicedLessonCodes = languageProgressMap.entries
        .filter { (code, prog) ->
            code != "math" && (prog.xp > 0L || prog.lessonsCompletedCount > 0L)
        }
        .map { it.key }
    val practicedVocabCodes = vocabProgressMap.values
        .filter { it.languageCode.isNotBlank() && it.languageCode != "math" && it.reviewCount > 0L }
        .map { it.languageCode }

    val usedCodes = (practicedLessonCodes + practicedVocabCodes).distinct()
    if (usedCodes.isEmpty()) return emptyList()

    val knownPool = listOf(selectedLanguage) + customLanguages
    return usedCodes
        .map { code ->
            knownPool.firstOrNull { it.code == code }
                ?: WorldLanguagesCatalog.findByCode(code, customLanguages)
        }
        .sortedWith(
            compareByDescending<TargetLanguage> { it.code == selectedLanguage.code }
                .thenByDescending { languageProgressMap[it.code]?.xp ?: 0L }
                .thenByDescending { languageProgressMap[it.code]?.lessonsCompletedCount ?: 0L }
        )
}
