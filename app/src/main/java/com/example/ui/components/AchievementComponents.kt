package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.BadgeCategory
import com.example.data.BadgeDefinition
import com.example.data.BadgeIconKey
import com.example.data.BadgeTier
import com.example.data.EvaluatedBadge
import com.example.ui.i18n.AppUiLanguage
import com.example.ui.i18n.LocalAppLanguage
import com.example.ui.i18n.uiText

@Composable
fun AchievementsShowcaseSection(
    badges: List<EvaluatedBadge>,
    modifier: Modifier = Modifier
) {
    val uiLang = LocalAppLanguage.current
    var selectedCategory by remember { mutableStateOf<BadgeCategory?>(null) }
    var inspectedBadge by remember { mutableStateOf<EvaluatedBadge?>(null) }

    val unlockedCount = badges.count { it.isUnlocked }
    val totalCount = badges.size.coerceAtLeast(1)
    val overallProgress by animateFloatAsState(
        targetValue = unlockedCount.toFloat() / totalCount.toFloat(),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "badge_overall_progress"
    )

    val filteredBadges = remember(badges, selectedCategory) {
        if (selectedCategory == null) badges else badges.filter { it.definition.category == selectedCategory }
    }
    val badgeRows = remember(filteredBadges) { filteredBadges.chunked(2) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("achievements_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = CircleShape,
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = uiText("Амжилтын тэмдгүүд", "Achievement Badges"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = uiText(
                                    "Үгийн сан, цуваа болон хичээлийн зорилгоо биелүүлж цуглуулаарай",
                                    "Earn medals for vocabulary milestones, streaks & lessons"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "$unlockedCount / ${badges.size}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { overallProgress },
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .testTag("achievements_overall_progress")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text(uiText("Бүгд (${badges.size})", "All (${badges.size})")) },
                        modifier = Modifier.testTag("badge_filter_all")
                    )
                    BadgeCategory.entries.forEach { cat ->
                        val catEarned = badges.count { it.definition.category == cat && it.isUnlocked }
                        val catTotal = badges.count { it.definition.category == cat }
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = {
                                Text(
                                    if (uiLang == AppUiLanguage.EN) {
                                        "${cat.labelEn} ($catEarned/$catTotal)"
                                    } else {
                                        "${cat.labelMn} ($catEarned/$catTotal)"
                                    }
                                )
                            },
                            modifier = Modifier.testTag("badge_filter_${cat.name.lowercase()}")
                        )
                    }
                }
            }
        }

        badgeRows.forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowItems.forEach { badge ->
                    BadgeMedalCard(
                        badge = badge,
                        onClick = { inspectedBadge = badge },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowItems.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }

    inspectedBadge?.let { selected ->
        BadgeDetailDialog(
            badge = selected,
            onDismiss = { inspectedBadge = null }
        )
    }
}

@Composable
private fun BadgeMedalCard(
    badge: EvaluatedBadge,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiLang = LocalAppLanguage.current
    val def = badge.definition
    val title = if (uiLang == AppUiLanguage.EN) def.titleEn else def.titleMn
    val tierLabel = if (uiLang == AppUiLanguage.EN) def.tier.labelEn else def.tier.labelMn
    val animatedProgress by animateFloatAsState(
        targetValue = badge.progressFraction,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "badge_progress_${def.id}"
    )

    val containerColor = if (badge.isUnlocked) {
        MaterialTheme.colorScheme.surfaceContainerLow
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest
    }
    val borderStroke = if (badge.isUnlocked) {
        BorderStroke(1.5.dp, tierAccentColor(def.tier).copy(alpha = 0.7f))
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = borderStroke,
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("badge_card_${def.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (badge.isUnlocked) {
                        tierAccentColor(def.tier).copy(alpha = 0.16f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = tierLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (badge.isUnlocked) {
                            tierAccentColor(def.tier)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                Icon(
                    imageVector = if (badge.isUnlocked) Icons.Filled.CheckCircle else Icons.Filled.Lock,
                    contentDescription = if (badge.isUnlocked) {
                        uiText("Авсан тэмдэг", "Unlocked")
                    } else {
                        uiText("Хараахан нээгдээгүй", "Locked")
                    },
                    tint = if (badge.isUnlocked) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                    },
                    modifier = Modifier.size(16.dp)
                )
            }

            BadgeMedallion(
                iconKey = def.iconKey,
                tier = def.tier,
                unlocked = badge.isUnlocked,
                size = 58.dp
            )

            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (badge.isUnlocked) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    color = if (badge.isUnlocked) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
                Text(
                    text = "${badge.cappedCurrent} / ${def.targetValue}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = if (badge.isUnlocked) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

@Composable
fun BadgeMedallion(
    iconKey: BadgeIconKey,
    tier: BadgeTier,
    unlocked: Boolean,
    size: Dp = 64.dp
) {
    val gradientColors = if (unlocked) {
        when (tier) {
            BadgeTier.BRONZE -> listOf(
                MaterialTheme.colorScheme.primary,
                MaterialTheme.colorScheme.primaryContainer
            )
            BadgeTier.SILVER -> listOf(
                Color(0xFF7B8FA1),
                Color(0xFFD6E0EA)
            )
            BadgeTier.GOLD -> listOf(
                MaterialTheme.colorScheme.secondary,
                MaterialTheme.colorScheme.secondaryContainer
            )
            BadgeTier.EMERALD -> listOf(
                MaterialTheme.colorScheme.tertiary,
                MaterialTheme.colorScheme.tertiaryContainer
            )
        }
    } else {
        listOf(
            MaterialTheme.colorScheme.surfaceContainerHigh,
            MaterialTheme.colorScheme.surfaceContainer
        )
    }

    val iconTint = if (unlocked) Color.White else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(size)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(Brush.linearGradient(gradientColors))
        ) {
            Surface(
                color = if (unlocked) Color.Black.copy(alpha = 0.14f) else Color.Transparent,
                shape = CircleShape,
                border = BorderStroke(
                    width = 2.dp,
                    color = if (unlocked) Color.White.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier.size(size * 0.78f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = iconForBadge(iconKey),
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(size * 0.44f)
                    )
                }
            }
        }
        if (!unlocked) {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = CircleShape,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 2.dp, y = 2.dp)
                    .size(20.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BadgeDetailDialog(
    badge: EvaluatedBadge,
    onDismiss: () -> Unit
) {
    val uiLang = LocalAppLanguage.current
    val def = badge.definition
    val title = if (uiLang == AppUiLanguage.EN) def.titleEn else def.titleMn
    val desc = if (uiLang == AppUiLanguage.EN) def.descriptionEn else def.descriptionMn
    val remaining = (def.targetValue - badge.currentValue).coerceAtLeast(0L)

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            BadgeMedallion(
                iconKey = def.iconKey,
                tier = def.tier,
                unlocked = badge.isUnlocked,
                size = 76.dp
            )
        },
        title = {
            Text(
                text = title,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = desc,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LinearProgressIndicator(
                    progress = { badge.progressFraction },
                    color = if (badge.isUnlocked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
                Text(
                    text = if (badge.isUnlocked) {
                        uiText(
                            "Амжилттай нээгдсэн! (${badge.cappedCurrent}/${def.targetValue})",
                            "Achievement unlocked! (${badge.cappedCurrent}/${def.targetValue})"
                        )
                    } else {
                        uiText(
                            "Явц: ${badge.cappedCurrent}/${def.targetValue} • Дахиад $remaining дутуу",
                            "Progress: ${badge.cappedCurrent}/${def.targetValue} • $remaining more to go"
                        )
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = if (badge.isUnlocked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(uiText("Хаах", "Close"))
            }
        }
    )
}

@Composable
fun BadgeUnlockedCelebrationDialog(
    badge: BadgeDefinition,
    onDismiss: () -> Unit
) {
    val uiLang = LocalAppLanguage.current
    val title = if (uiLang == AppUiLanguage.EN) badge.titleEn else badge.titleMn
    val desc = if (uiLang == AppUiLanguage.EN) badge.descriptionEn else badge.descriptionMn
    val tierLabel = if (uiLang == AppUiLanguage.EN) badge.tier.labelEn else badge.tier.labelMn
    var reveal by remember(badge.id) { mutableStateOf(false) }

    LaunchedEffect(badge.id) {
        reveal = true
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            AnimatedVisibility(
                visible = reveal,
                enter = fadeIn() + scaleIn(
                    initialScale = 0.65f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            ) {
                BadgeMedallion(
                    iconKey = badge.iconKey,
                    tier = badge.tier,
                    unlocked = true,
                    size = 84.dp
                )
            }
        },
        title = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = uiText("Шинэ амжилт нээгдлээ!", "New Badge Unlocked!"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = tierAccentColor(badge.tier).copy(alpha = 0.16f),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = tierLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = tierAccentColor(badge.tier),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_badge_celebration_button")
            ) {
                Text(uiText("Гайхалтай!", "Awesome!"))
            }
        }
    )
}

@Composable
private fun tierAccentColor(tier: BadgeTier): Color = when (tier) {
    BadgeTier.BRONZE -> MaterialTheme.colorScheme.primary
    BadgeTier.SILVER -> Color(0xFF5D7285)
    BadgeTier.GOLD -> MaterialTheme.colorScheme.secondary
    BadgeTier.EMERALD -> MaterialTheme.colorScheme.tertiary
}

private fun iconForBadge(iconKey: BadgeIconKey): ImageVector = when (iconKey) {
    BadgeIconKey.WORD_SPARK -> Icons.Filled.AutoAwesome
    BadgeIconKey.WORD_BOOK -> Icons.AutoMirrored.Filled.MenuBook
    BadgeIconKey.WORD_STACK -> Icons.Filled.LibraryBooks
    BadgeIconKey.LEXICON_HERO -> Icons.Filled.MilitaryTech
    BadgeIconKey.WORDS_100 -> Icons.Filled.WorkspacePremium
    BadgeIconKey.STREAK_3 -> Icons.Filled.LocalFireDepartment
    BadgeIconKey.STREAK_7 -> Icons.Filled.LocalFireDepartment
    BadgeIconKey.STREAK_30 -> Icons.Filled.EmojiEvents
    BadgeIconKey.FIRST_LESSON -> Icons.Filled.School
    BadgeIconKey.TEN_LESSONS -> Icons.Filled.Explore
    BadgeIconKey.POLYGLOT -> Icons.Filled.Public
    BadgeIconKey.XP_MASTER -> Icons.Filled.Bolt
}
