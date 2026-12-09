package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DownloadForOffline
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.WorldLanguagesCatalog
import com.example.model.LanguageProgress
import com.example.model.TargetLanguage
import com.example.ui.i18n.AppUiLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.localizedName
import com.example.ui.i18n.localizedRegion
import com.example.ui.i18n.regionLabel
import com.example.ui.i18n.uiText

/**
 * Custom Canvas divider inspired by traditional Mongolian Alkhan Khee (hammer meander) border.
 */
@Composable
fun AlkhanKheeDivider(modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f)
    val accentColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp)
    ) {
        val unit = 16.dp.toPx()
        val midY = size.height / 2f
        val stepH = 4.dp.toPx()
        val count = (size.width / unit).toInt().coerceAtLeast(1)
        val startX = (size.width - count * unit) / 2f

        val path = Path()
        var x = startX
        path.moveTo(x, midY)
        for (i in 0 until count) {
            val u = unit
            path.lineTo(x + u * 0.25f, midY)
            path.lineTo(x + u * 0.25f, midY - stepH)
            path.lineTo(x + u * 0.65f, midY - stepH)
            path.lineTo(x + u * 0.65f, midY + stepH)
            path.lineTo(x + u * 0.85f, midY + stepH)
            path.lineTo(x + u * 0.85f, midY)
            path.lineTo(x + u, midY)
            x += u
        }

        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Square, join = StrokeJoin.Miter)
        )
        drawCircle(
            color = accentColor,
            radius = 2.5.dp.toPx(),
            center = Offset(size.width / 2f, midY)
        )
    }
}

@Composable
fun TopLearnerBar(
    selectedLanguage: TargetLanguage,
    totalXp: Long,
    streakDays: Long,
    isOnline: Boolean = true,
    isMathSelected: Boolean = false,
    onLanguagePickerClick: () -> Unit,
    onToggleUiLanguage: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiLang = LocalAppLanguage.current

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .weight(1f, fill = false)
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onLanguagePickerClick)
                    .testTag("language_switcher_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = if (isMathSelected) "🧮" else selectedLanguage.flagEmoji,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (isMathSelected) {
                            uiText("Математик", "Math")
                        } else {
                            selectedLanguage.localizedName(uiLang)
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = uiText("Хэл солих", "Switch language"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.75f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onToggleUiLanguage)
                        .testTag("top_bar_ui_lang_toggle")
                ) {
                    Text(
                        text = "${uiLang.flagEmoji} ${uiLang.shortLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                    )
                }

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = uiText("Өдрийн цуваа", "Day streak"),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = if (uiLang == AppUiLanguage.EN) "${streakDays}d" else "${streakDays} өдөр",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = uiText("Нийт XP оноо", "Total XP"),
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "$totalXp XP",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguagePickerBottomSheet(
    selectedLanguage: TargetLanguage,
    customLanguages: List<TargetLanguage>,
    progressMap: Map<String, LanguageProgress>,
    isOnline: Boolean = true,
    isMathSelected: Boolean = false,
    offlineReadyCodes: Set<String> = emptySet(),
    downloadingLanguageCode: String? = null,
    onDownloadLanguage: (TargetLanguage) -> Unit = {},
    onSelect: (TargetLanguage) -> Unit,
    onSelectMath: () -> Unit = {},
    onAddCustomLanguage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val uiLang = LocalAppLanguage.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }
    var selectedRegion by remember { mutableStateOf("Бүгд") }
    var showAddCustomForm by remember { mutableStateOf(false) }
    var customLanguageInput by remember { mutableStateOf("") }

    val regionFilters = remember {
        listOf("Бүгд", "Офлайн бэлэн") + WorldLanguagesCatalog.regions.drop(1) + "Миний нэмсэн"
    }

    val combinedLanguages = remember(customLanguages) {
        (customLanguages + WorldLanguagesCatalog.allLanguages).distinctBy { it.code }
    }

    val filteredLanguages = remember(combinedLanguages, searchQuery, selectedRegion, offlineReadyCodes) {
        val q = searchQuery.trim().lowercase()
        combinedLanguages.filter { lang ->
            val regionMatch = when (selectedRegion) {
                "Бүгд" -> true
                "Офлайн бэлэн" -> lang.code in offlineReadyCodes
                "Миний нэмсэн" -> lang.isCustom
                else -> lang.regionMn.contains(selectedRegion, ignoreCase = true)
            }
            val queryMatch = q.isEmpty() ||
                lang.nameMn.lowercase().contains(q) ||
                lang.localizedName(AppUiLanguage.EN).lowercase().contains(q) ||
                lang.nativeName.lowercase().contains(q) ||
                lang.regionMn.lowercase().contains(q) ||
                lang.code.lowercase().contains(q)
            regionMatch && queryMatch
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = uiText(
                    "Дэлхийн хэлнүүд (${combinedLanguages.size}+)",
                    "World Languages (${combinedLanguages.size}+)"
                ),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = uiText(
                    "Бүх орны хэл монгол тайлбар болон AI багштай. Жагсаалтад байхгүй хэлээ ч нэмэх боломжтой.",
                    "Every world language comes with an AI course & tutor. You can also add any unlisted language."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        uiText(
                            "Хайх: Испани, Араб, Суахили, ru...",
                            "Search: Spanish, Arabic, Mongolian, ja..."
                        )
                    )
                },
                leadingIcon = {
                    Icon(imageVector = Icons.Filled.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Filled.Clear,
                                contentDescription = uiText("Цэвэрлэх", "Clear")
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("language_search_input")
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(regionFilters) { region ->
                    val label = if (region == "Офлайн бэлэн") {
                        uiText("Офлайн бэлэн", "Offline Ready")
                    } else {
                        regionLabel(region, uiLang)
                    }
                    FilterChip(
                        selected = selectedRegion == region,
                        onClick = { selectedRegion = region },
                        label = { Text(label) }
                    )
                }
            }

            if (showAddCustomForm) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = uiText("Шинэ дэлхийн хэл нэмэх", "Add a New World Language"),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = customLanguageInput,
                                onValueChange = { customLanguageInput = it },
                                placeholder = {
                                    Text(uiText("Ж: Мальта хэл, Навахо...", "e.g., Maltese, Navajo..."))
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("custom_language_input")
                            )
                            Button(
                                onClick = {
                                    val clean = customLanguageInput.trim()
                                    if (clean.isNotEmpty()) {
                                        onAddCustomLanguage(clean)
                                        customLanguageInput = ""
                                        showAddCustomForm = false
                                        onDismiss()
                                    }
                                },
                                enabled = customLanguageInput.isNotBlank(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(uiText("Нэмэх", "Add"))
                            }
                        }
                    }
                }
            } else {
                OutlinedButton(
                    onClick = { showAddCustomForm = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("toggle_add_custom_language")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        uiText(
                            "Жагсаалтад байхгүй өөр хэл нэмэх",
                            "Add another unlisted language"
                        )
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val showMathRow = (selectedRegion == "Бүгд" || selectedRegion == "Офлайн бэлэн") &&
                    (searchQuery.isBlank() ||
                        searchQuery.trim().lowercase().let { q ->
                            "математик".contains(q) || "mathematics".contains(q) || "math".contains(q) || "тоо".contains(q)
                        })
                if (showMathRow) {
                    item(key = "picker_math_subject") {
                        val mathProg = progressMap["math"]
                        val mathCompleted = mathProg?.lessonsCompletedCount ?: 0L
                        val mathXp = mathProg?.xp ?: 0L
                        Surface(
                            color = if (isMathSelected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                width = if (isMathSelected) 1.5.dp else 1.dp,
                                color = if (isMathSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    onSelectMath()
                                    onDismiss()
                                }
                                .testTag("select_lang_math")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "🧮", style = MaterialTheme.typography.headlineSmall)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = uiText("Математик • Mathematics", "Mathematics • Математик"),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = buildString {
                                            append(uiText("Тооцоолол, Бутархай, Алгебр, Геометр", "Arithmetic, Fractions, Algebra, Geometry"))
                                            if (mathCompleted > 0 || mathXp > 0) {
                                                append(" • $mathCompleted • $mathXp XP")
                                            }
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Filled.OfflinePin,
                                    contentDescription = uiText("Офлайн бэлэн", "Offline ready"),
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier
                                        .padding(end = 6.dp)
                                        .size(18.dp)
                                )
                                if (isMathSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = uiText("Сонгогдсон", "Selected"),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                items(filteredLanguages, key = { it.code }) { lang ->
                    val isSelected = !isMathSelected && lang.code == selectedLanguage.code
                    val langProgress = progressMap[lang.code]
                    val completedCount = langProgress?.lessonsCompletedCount ?: 0L
                    val langXp = langProgress?.xp ?: 0L
                    val usesPrebuilt = lang.isPrebuilt && uiLang == AppUiLanguage.MN

                    Surface(
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clickable {
                                onSelect(lang)
                                onDismiss()
                            }
                            .testTag("select_lang_${lang.code}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = lang.flagEmoji, style = MaterialTheme.typography.headlineSmall)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "${lang.localizedName(uiLang)} • ${lang.nativeName}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = buildString {
                                        append(lang.localizedRegion(uiLang))
                                        append(" • ")
                                        append(
                                            if (usesPrebuilt) {
                                                uiText("Бэлэн хөтөлбөр", "Built-in")
                                            } else {
                                                uiText("AI хөтөлбөр", "AI Course")
                                            }
                                        )
                                        if (completedCount > 0 || langXp > 0) {
                                            append(
                                                if (uiLang == AppUiLanguage.EN) {
                                                    " • $completedCount lessons • $langXp XP"
                                                } else {
                                                    " • $completedCount хичээл • $langXp XP"
                                                }
                                            )
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            val isOfflineReady = lang.code in offlineReadyCodes
                            val isDownloading = downloadingLanguageCode == lang.code
                            if (isOfflineReady) {
                                Icon(
                                    imageVector = Icons.Filled.OfflinePin,
                                    contentDescription = uiText("Офлайн бэлэн", "Offline ready"),
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier
                                        .padding(end = 6.dp)
                                        .size(18.dp)
                                )
                            } else if (isOnline) {
                                IconButton(
                                    onClick = { onDownloadLanguage(lang) },
                                    enabled = downloadingLanguageCode == null,
                                    modifier = Modifier.testTag("download_offline_${lang.code}")
                                ) {
                                    if (isDownloading) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.DownloadForOffline,
                                            contentDescription = uiText("Офлайн татах", "Download offline"),
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            } else if (!usesPrebuilt) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = uiText("AI хичээл", "AI course"),
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier
                                        .padding(end = 6.dp)
                                        .size(16.dp)
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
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
