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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DownloadForOffline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.WorldLanguagesCatalog
import com.example.model.LanguageProgress
import com.example.model.LessonModule
import com.example.model.ProficiencyLevel
import com.example.model.TargetLanguage
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.components.AlkhanKheeDivider
import com.example.ui.i18n.AppUiLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.localizedName
import com.example.ui.i18n.localizedRegion
import com.example.ui.i18n.localizedScriptHint
import com.example.ui.i18n.uiText

@Composable
fun LessonPathScreen(
    selectedLanguage: TargetLanguage,
    customLanguages: List<TargetLanguage>,
    lessonsState: UiState<List<LessonModule>>,
    profile: UserProfile,
    languageProgress: LanguageProgress?,
    languageProgressMap: Map<String, LanguageProgress>,
    isOnline: Boolean = true,
    isCourseOfflineReady: Boolean = true,
    isDownloadingOffline: Boolean = false,
    isAppendingCourse: Boolean = false,
    onSelectLanguage: (TargetLanguage) -> Unit,
    onAddCustomLanguage: (String) -> Unit = {},
    onOpenLanguagePicker: () -> Unit,
    onStartLesson: (LessonModule) -> Unit,
    onRetryGenerateCourse: (Boolean) -> Unit,
    onGenerateMoreContent: () -> Unit = {},
    onDownloadForOffline: () -> Unit = {},
    onOpenFlashcards: () -> Unit,
    onOpenTutor: () -> Unit,
    onOpenLevelAssessment: () -> Unit = {},
    onOpenMath: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiLang = LocalAppLanguage.current
    val lessons = (lessonsState as? UiState.Success)?.data ?: emptyList()
    val completedIds = languageProgress?.completedLessonIds.orEmpty().toSet()
    var languageSearchQuery by remember { mutableStateOf("") }

    val quickRibbonLanguages = remember(selectedLanguage, customLanguages, languageProgressMap) {
        val started = WorldLanguagesCatalog.allLanguages.filter {
            (languageProgressMap[it.code]?.xp ?: 0L) > 0L
        }
        (listOf(selectedLanguage) + customLanguages + started + WorldLanguagesCatalog.allLanguages)
            .distinctBy { it.code }
    }

    val allSearchableLanguages = remember(selectedLanguage, customLanguages) {
        (listOf(selectedLanguage) + customLanguages + WorldLanguagesCatalog.allLanguages)
            .distinctBy { it.code }
    }

    val searchedLanguages = remember(allSearchableLanguages, languageSearchQuery) {
        filterLearnableLanguages(allSearchableLanguages, languageSearchQuery).take(8)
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
            // Inline search bar for the language the user wants to learn
            item(key = "inline_language_search") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = languageSearchQuery,
                        onValueChange = { languageSearchQuery = it },
                        placeholder = {
                            Text(
                                uiText(
                                    "Сурах хэл эсвэл Математик хайх: Англи, Солонгос...",
                                    "Search a language or Math: Korean, Japanese..."
                                )
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = uiText("Хэл хайх", "Search language")
                            )
                        },
                        trailingIcon = {
                            if (languageSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { languageSearchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Filled.Clear,
                                        contentDescription = uiText("Цэвэрлэх", "Clear")
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("lesson_language_search_input")
                    )

                    if (languageSearchQuery.isNotBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val cleanSearch = languageSearchQuery.trim().lowercase()
                                val matchesMath = cleanSearch.isNotEmpty() &&
                                    ("математик".contains(cleanSearch) ||
                                        "mathematics".contains(cleanSearch) ||
                                        "math".contains(cleanSearch) ||
                                        "тоо".contains(cleanSearch))

                                if (matchesMath) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .clickable {
                                                languageSearchQuery = ""
                                                onOpenMath()
                                            }
                                            .testTag("search_result_math")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                        ) {
                                            Text(text = "🧮", style = MaterialTheme.typography.titleMedium)
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = uiText("Математик • Mathematics", "Mathematics • Математик"),
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = uiText(
                                                        "Тооцоолол, Бутархай, Алгебр, Геометр",
                                                        "Arithmetic, Fractions, Algebra, Geometry"
                                                    ),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }

                                if (searchedLanguages.isEmpty() && !matchesMath) {
                                    val cleanQuery = languageSearchQuery.trim()
                                    Text(
                                        text = uiText(
                                            "\"$cleanQuery\" жагсаалтад хараахан алга. Шууд нэмээд сурч эхлэх боломжтой:",
                                            "\"$cleanQuery\" is not listed yet. Add and start learning it right away:"
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Button(
                                        onClick = {
                                            onAddCustomLanguage(cleanQuery)
                                            languageSearchQuery = ""
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .testTag("inline_add_custom_language_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Add,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            uiText(
                                                "\"$cleanQuery\" хэл нэмэх",
                                                "Add \"$cleanQuery\""
                                            )
                                        )
                                    }
                                } else {
                                    searchedLanguages.forEach { lang ->
                                        val isActive = lang.code == selectedLanguage.code
                                        Surface(
                                            color = if (isActive) {
                                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                            } else {
                                                MaterialTheme.colorScheme.surface
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(
                                                1.dp,
                                                if (isActive) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.outlineVariant
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .minimumInteractiveComponentSize()
                                                .clickable {
                                                    onSelectLanguage(lang)
                                                    languageSearchQuery = ""
                                                }
                                                .testTag("search_result_lang_${lang.code}")
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                            ) {
                                                Text(
                                                    text = lang.flagEmoji,
                                                    style = MaterialTheme.typography.titleMedium
                                                )
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "${lang.localizedName(uiLang)} • ${lang.nativeName}",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = lang.localizedRegion(uiLang),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                if (isActive) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Check,
                                                        contentDescription = uiText("Сонгогдсон", "Selected"),
                                                        tint = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            // Quick world-language selector ribbon + "All 75+ languages" trigger
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item(key = "open_all_world_languages") {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onOpenLanguagePicker)
                                .testTag("open_world_languages_chip")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Public,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = uiText("Бүх хэл (75+)", "All (75+)"),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }

                    item(key = "open_math_subject") {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onOpenMath)
                                .testTag("quick_lang_math")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(text = "🧮", style = MaterialTheme.typography.bodyMedium)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = uiText("Математик", "Math"),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }

                    items(quickRibbonLanguages, key = { it.code }) { lang ->
                        val isActive = lang.code == selectedLanguage.code
                        Surface(
                            color = if (isActive) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(
                                1.dp,
                                if (isActive) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { onSelectLanguage(lang) }
                                .testTag("quick_lang_${lang.code}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(text = lang.flagEmoji, style = MaterialTheme.typography.bodyMedium)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = lang.localizedName(uiLang),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isActive) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (!isOnline) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("offline_status_banner")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = uiText(
                                    "Офлайн горим • Таны ахиц ба XP төхөөрөмж дээр хадгалагдана",
                                    "Offline Mode • Progress & XP save locally on your device"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            // Cultural Banner + Daily XP Goal Card
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(92.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_culture_banner_1796217996907),
                                contentDescription = uiText("Монгол уламжлалт хээ угалз", "Mongolian cultural pattern banner"),
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "${selectedLanguage.flagEmoji} ${selectedLanguage.localizedName(uiLang)} (${selectedLanguage.nativeName})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.padding(16.dp)) {
                            val langXp = languageProgress?.xp ?: 0L
                            val goal = profile.dailyGoalXp.coerceAtLeast(10L)
                            val goalRatio = (profile.totalXp.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
                            val totalLessonsDisplay = if (lessons.isNotEmpty()) lessons.size else 3

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = uiText("Сайн уу, ${profile.displayName}!", "Hello, ${profile.displayName}!"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = uiText(
                                        "${completedIds.size}/$totalLessonsDisplay хичээл • $langXp XP",
                                        "${completedIds.size}/$totalLessonsDisplay lessons • $langXp XP"
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${selectedLanguage.localizedRegion(uiLang)} • ${selectedLanguage.localizedScriptHint(uiLang)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { goalRatio },
                                color = MaterialTheme.colorScheme.secondary,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            val currentLevel = ProficiencyLevel.fromCode(profile.proficiencyLevel)
                            val isEn = uiLang == AppUiLanguage.EN
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = uiText(
                                        "Зорилтот оноо: ${profile.totalXp} / $goal XP",
                                        "Daily XP target: ${profile.totalXp} / $goal XP"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable(onClick = onOpenLevelAssessment)
                                        .testTag("lesson_level_check_chip")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Quiz,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = uiText(
                                                "Түвшин: ${currentLevel.code} • Шалгах",
                                                "Level: ${currentLevel.code} • Test"
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onTertiaryContainer
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onOpenFlashcards,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("shortcut_flashcards_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Style,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        uiText("Үг цээжлэх", "Flashcards"),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                                OutlinedButton(
                                    onClick = onOpenTutor,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("shortcut_tutor_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        uiText("AI Багш", "AI Tutor"),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            if (isCourseOfflineReady) {
                                Surface(
                                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.OfflinePin,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = uiText(
                                                "Офлайн бэлэн • Интернетгүй үед ч нээгдэнэ",
                                                "Offline Ready • Available without internet"
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            } else if (isOnline) {
                                OutlinedButton(
                                    onClick = onDownloadForOffline,
                                    enabled = !isDownloadingOffline,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .testTag("save_course_offline_button")
                                ) {
                                    if (isDownloadingOffline) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(uiText("Офлайн хадгалж байна...", "Saving offline..."))
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.DownloadForOffline,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(uiText("Офлайн хадгалах", "Save for Offline"))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    AlkhanKheeDivider()
                    Text(
                        text = uiText("Суралцах шатлал", "Learning Path"),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            when (lessonsState) {
                is UiState.Loading -> {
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
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator()
                                Text(
                                    text = uiText(
                                        "AI багш ${selectedLanguage.nameMn}-ний хичээлийг бэлтгэж байна...",
                                        "AI Tutor is preparing your ${selectedLanguage.localizedName(AppUiLanguage.EN)} lessons..."
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = uiText(
                                        "Анх удаа сонгож байгаа тул 3 шатлалтай хичээл ба 10 флаш картыг монгол тайлбартайгаар үүсгэж байна.",
                                        "Generating 3 progressive lessons and 10 flashcards with English explanations."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                is UiState.Error -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f)
                            ),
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
                                    text = lessonsState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    textAlign = TextAlign.Center
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { onRetryGenerateCourse(false) }) {
                                        Text(uiText("Дахин оролдох", "Retry"))
                                    }
                                    OutlinedButton(onClick = onOpenLanguagePicker) {
                                        Text(uiText("Офлайн хэлнүүд", "Offline Languages"))
                                    }
                                }
                            }
                        }
                    }
                }

                is UiState.Success -> {
                    itemsIndexed(lessons, key = { _, lesson -> lesson.id }) { index, lesson ->
                        val isCompleted = completedIds.contains(lesson.id)
                        val isUnlocked = isLessonStageUnlocked(index, lessons, completedIds)
                        val isNext = !isCompleted && isUnlocked
                        val previousOrder = lessons.getOrNull(index - 1)?.order

                        LessonPathCard(
                            lesson = lesson,
                            isCompleted = isCompleted,
                            isUnlocked = isUnlocked,
                            isHighlighted = isNext,
                            previousStageOrder = previousOrder,
                            onStartClick = {
                                if (isUnlocked) {
                                    onStartLesson(lesson)
                                }
                            }
                        )
                    }

                    item(key = "generate_more_lessons") {
                        Button(
                            onClick = onGenerateMoreContent,
                            enabled = !isAppendingCourse,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("generate_more_lessons_button")
                        ) {
                            if (isAppendingCourse) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    uiText(
                                        "Шинэ шат үүсгэж байна...",
                                        "Generating next level..."
                                    )
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    uiText(
                                        "➕ Дараагийн шат нэмэх (+3 хичээл, +10 үг)",
                                        "➕ Add Next Level (+3 lessons, +10 words)"
                                    )
                                )
                            }
                        }
                    }

                    if (!selectedLanguage.isPrebuilt || uiLang == AppUiLanguage.EN) {
                        item {
                            OutlinedButton(
                                onClick = { onRetryGenerateCourse(true) },
                                enabled = !isAppendingCourse,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("regenerate_ai_course_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    uiText(
                                        "AI-аар шинэ хичээлийн багц үүсгэх",
                                        "Generate New AI Course Pack"
                                    )
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun LessonPathCard(
    lesson: LessonModule,
    isCompleted: Boolean,
    isUnlocked: Boolean,
    isHighlighted: Boolean,
    previousStageOrder: Int?,
    onStartClick: () -> Unit
) {
    val borderColor = when {
        isCompleted -> MaterialTheme.colorScheme.tertiary
        isHighlighted -> MaterialTheme.colorScheme.primary
        !isUnlocked -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = when {
                isHighlighted -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
                !isUnlocked -> MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.6f)
                else -> MaterialTheme.colorScheme.surfaceContainerLow
            }
        ),
        border = BorderStroke(if (isHighlighted || isCompleted) 1.5.dp else 1.dp, borderColor),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("lesson_card_${lesson.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = when {
                        isCompleted -> MaterialTheme.colorScheme.tertiary
                        isHighlighted -> MaterialTheme.colorScheme.primary
                        !isUnlocked -> MaterialTheme.colorScheme.surfaceContainerHighest
                        else -> MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    shape = CircleShape,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        when {
                            isCompleted -> {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = uiText("Дууссан", "Completed"),
                                    tint = MaterialTheme.colorScheme.onTertiary
                                )
                            }
                            !isUnlocked -> {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = uiText("Түгжээтэй", "Locked"),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            else -> {
                                Text(
                                    text = "${lesson.order}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isHighlighted) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = lesson.titleMn,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isUnlocked) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    Text(
                        text = lesson.subtitleMn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    color = if (isUnlocked) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "+${lesson.xpReward} XP",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isUnlocked) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.6f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "💡 ${lesson.culturalTipMn}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(10.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onStartClick,
                enabled = isUnlocked,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCompleted) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("start_lesson_${lesson.id}")
            ) {
                Icon(
                    imageVector = if (isUnlocked) Icons.Filled.PlayArrow else Icons.Filled.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when {
                        !isUnlocked -> uiText(
                            "Түгжээтэй • ${previousStageOrder ?: (lesson.order - 1)}-р үеийг давна уу",
                            "Locked • Complete stage ${previousStageOrder ?: (lesson.order - 1)} first"
                        )
                        isCompleted -> uiText("Дахин давтах", "Practice Again")
                        else -> uiText("Хичээл эхлүүлэх", "Start Lesson")
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

internal fun isLessonStageUnlocked(
    index: Int,
    lessons: List<LessonModule>,
    completedIds: Set<String>
): Boolean {
    val lesson = lessons.getOrNull(index) ?: return false
    if (index == 0 || completedIds.contains(lesson.id)) return true
    return completedIds.contains(lessons[index - 1].id)
}

internal fun filterLearnableLanguages(
    languages: List<TargetLanguage>,
    query: String
): List<TargetLanguage> {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return emptyList()
    return languages.filter { lang ->
        lang.nameMn.lowercase().contains(q) ||
            lang.localizedName(AppUiLanguage.EN).lowercase().contains(q) ||
            lang.nativeName.lowercase().contains(q) ||
            lang.regionMn.lowercase().contains(q) ||
            lang.code.lowercase().contains(q)
    }
}
