package com.example.ui.i18n

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.core.content.edit
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.firebase.MobileServicesEnvironment
import com.example.model.TargetLanguage
import com.example.model.TutorScenario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppUiLanguage(
    val code: String,
    val flagEmoji: String,
    val shortLabel: String,
    val fullLabel: String
) {
    MN("mn", "🇲🇳", "MN", "Монгол"),
    EN("en", "🇬🇧", "EN", "English");

    companion object {
        fun fromCode(code: String?): AppUiLanguage =
            if (code == "en") EN else MN
    }
}

object AppLanguagePrefs {
    private const val PREFS_NAME = "nomadic_lingo_prefs"
    private const val KEY_UI_LANGUAGE = "app_ui_language"

    private val _current = MutableStateFlow(AppUiLanguage.MN)
    val current: StateFlow<AppUiLanguage> = _current.asStateFlow()

    fun init(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        _current.value = AppUiLanguage.fromCode(prefs.getString(KEY_UI_LANGUAGE, AppUiLanguage.MN.code))
    }

    fun setLanguage(context: Context, language: AppUiLanguage) {
        _current.value = language
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit {
                putString(KEY_UI_LANGUAGE, language.code)
            }
    }

    fun toggle(context: Context) {
        val next = if (_current.value == AppUiLanguage.MN) AppUiLanguage.EN else AppUiLanguage.MN
        setLanguage(context, next)
    }

    fun pick(mn: String, en: String): String =
        if (_current.value == AppUiLanguage.EN) en else mn
}

val LocalAppLanguage = compositionLocalOf { AppUiLanguage.MN }

@Composable
fun uiText(mn: String, en: String): String =
    if (LocalAppLanguage.current == AppUiLanguage.EN) en else mn

private val englishNamesByCode: Map<String, String> = mapOf(
    "en" to "English",
    "ko" to "Korean",
    "ja" to "Japanese",
    "zh" to "Chinese (Simplified)",
    "zh_tw" to "Chinese (Traditional)",
    "de" to "German",
    "fr" to "French",
    "mn" to "Mongolian",
    "ru" to "Russian",
    "es" to "Spanish",
    "es_mx" to "Spanish (Mexico)",
    "tr" to "Turkish",
    "ar" to "Arabic",
    "it" to "Italian",
    "pt" to "Portuguese",
    "pt_br" to "Portuguese (Brazil)",
    "hi" to "Hindi",
    "th" to "Thai",
    "vi" to "Vietnamese",
    "kk" to "Kazakh",
    "uz" to "Uzbek",
    "ky" to "Kyrgyz",
    "id" to "Indonesian",
    "ms" to "Malay",
    "tl" to "Filipino",
    "bn" to "Bengali",
    "ur" to "Urdu",
    "ne" to "Nepali",
    "si" to "Sinhala",
    "my" to "Burmese",
    "km" to "Khmer",
    "lo" to "Lao",
    "ta" to "Tamil",
    "te" to "Telugu",
    "bo" to "Tibetan",
    "nl" to "Dutch",
    "pl" to "Polish",
    "uk" to "Ukrainian",
    "el" to "Greek",
    "sv" to "Swedish",
    "no" to "Norwegian",
    "da" to "Danish",
    "fi" to "Finnish",
    "hu" to "Hungarian",
    "cs" to "Czech",
    "sk" to "Slovak",
    "ro" to "Romanian",
    "bg" to "Bulgarian",
    "sr" to "Serbian",
    "hr" to "Croatian",
    "sl" to "Slovenian",
    "sq" to "Albanian",
    "ka" to "Georgian",
    "hy" to "Armenian",
    "az" to "Azerbaijani",
    "et" to "Estonian",
    "lv" to "Latvian",
    "lt" to "Lithuanian",
    "ga" to "Irish",
    "is" to "Icelandic",
    "ca" to "Catalan",
    "eu" to "Basque",
    "fa" to "Persian",
    "he" to "Hebrew",
    "ku" to "Kurdish",
    "sw" to "Swahili",
    "am" to "Amharic",
    "ha" to "Hausa",
    "yo" to "Yoruba",
    "zu" to "Zulu",
    "af" to "Afrikaans",
    "so" to "Somali",
    "mg" to "Malagasy",
    "ht" to "Haitian Creole",
    "qu" to "Quechua",
    "gn" to "Guarani",
    "mi" to "Māori",
    "sm" to "Samoan",
    "haw" to "Hawaiian",
    "eo" to "Esperanto"
)

private val englishRegionsByMn: Map<String, String> = mapOf(
    "Бүгд" to "All",
    "Офлайн бэлэн" to "Offline Ready",
    "Ази" to "Asia",
    "Европ" to "Europe",
    "Европ ба Америк" to "Europe & Americas",
    "Ойрхи Дорнод" to "Middle East",
    "Америк" to "Americas",
    "Африк" to "Africa",
    "Номхон далай" to "Oceania",
    "Бусад" to "Other",
    "Миний нэмсэн" to "Custom"
)

fun TargetLanguage.localizedName(uiLang: AppUiLanguage): String =
    if (uiLang == AppUiLanguage.EN) {
        englishNamesByCode[code] ?: nativeName.ifBlank { nameMn }
    } else {
        nameMn
    }

fun TargetLanguage.localizedRegion(uiLang: AppUiLanguage): String =
    if (uiLang == AppUiLanguage.EN) {
        englishRegionsByMn[regionMn] ?: regionMn
    } else {
        regionMn
    }

fun regionLabel(regionMn: String, uiLang: AppUiLanguage): String =
    if (uiLang == AppUiLanguage.EN) {
        englishRegionsByMn[regionMn] ?: regionMn
    } else {
        regionMn
    }

fun TargetLanguage.localizedScriptHint(uiLang: AppUiLanguage): String =
    if (uiLang == AppUiLanguage.EN) {
        when (code) {
            "en" -> "Global communication & everyday fluency"
            "ko" -> "Hangul script & polite expressions"
            "ja" -> "Hiragana, Katakana & Kanji"
            "zh", "zh_tw" -> "Hanzi characters & tonal pronunciation"
            "de" -> "Structured grammar & clear pronunciation"
            "fr" -> "Melodic pronunciation & cultural phrases"
            "mn" -> "Cyrillic Mongolian & steppe heritage"
            else -> if (isCustom) {
                "Custom world language • AI course & tutor"
            } else {
                "$nativeName • Interactive AI course & speech"
            }
        }
    } else {
        scriptHintMn
    }

fun TutorScenario.localizedTitle(uiLang: AppUiLanguage): String =
    if (uiLang == AppUiLanguage.EN) {
        when (id) {
            "greetings" -> "First Introductions"
            "cafe" -> "Ordering at a Café"
            "travel" -> "Travel & Directions"
            "daily" -> "Free Chat & Grammar"
            else -> titleMn
        }
    } else {
        titleMn
    }

fun TutorScenario.localizedSubtitle(uiLang: AppUiLanguage): String =
    if (uiLang == AppUiLanguage.EN) {
        when (id) {
            "greetings" -> "Introduce yourself & talk about where you're from"
            "cafe" -> "Order coffee, food & ask for the bill"
            "travel" -> "Stations, hotels & asking for directions"
            "daily" -> "Ask about any word or grammar rule in English"
            else -> subtitleMn
        }
    } else {
        subtitleMn
    }

fun MobileServicesEnvironment.localizedBadge(uiLang: AppUiLanguage): String =
    statusBadge(uiLang == AppUiLanguage.EN)

@Composable
fun MnEnTogglePill(
    current: AppUiLanguage,
    onSelect: (AppUiLanguage) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.padding(3.dp)
        ) {
            AppUiLanguage.entries.forEach { lang ->
                val selected = current == lang
                Surface(
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onSelect(lang) }
                        .testTag("ui_lang_${lang.code}")
                ) {
                    Text(
                        text = "${lang.flagEmoji} ${lang.shortLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}
