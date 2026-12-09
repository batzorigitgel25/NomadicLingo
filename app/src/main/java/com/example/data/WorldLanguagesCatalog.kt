package com.example.data

import com.example.model.TargetLanguage

object WorldLanguagesCatalog {
    val regions: List<String> = listOf(
        "Бүгд",
        "Ази",
        "Европ",
        "Ойрхи Дорнод",
        "Америк",
        "Африк",
        "Номхон далай"
    )

    val allLanguages: List<TargetLanguage> = listOf(
        // Featured / Prebuilt 6
        TargetLanguage.EN,
        TargetLanguage.KO,
        TargetLanguage.JA,
        TargetLanguage.ZH,
        TargetLanguage.DE,
        TargetLanguage.FR,
        TargetLanguage("mn", "Монгол хэл", "Монгол хэл", "🇲🇳", "mn-MN", "Ази", "Босоо монгол бичиг ба кирилл"),

        // Popular & Global Languages across every continent
        TargetLanguage("ru", "Орос хэл", "Русский", "🇷🇺", "ru-RU", "Европ", "Кирилл цагаан толгой ба баялаг дүрэм"),
        TargetLanguage("es", "Испани хэл", "Español", "🇪🇸", "es-ES", "Европ", "Дэлхийн 20+ орны албан ёсны хэл"),
        TargetLanguage("tr", "Түрк хэл", "Türkçe", "🇹🇷", "tr-TR", "Европ", "Алтай язгуурын хэл, монгол хэлтэй ойр бүтэц"),
        TargetLanguage("ar", "Араб хэл", "العربية", "🇸🇦", "ar-SA", "Ойрхи Дорнод", "Баруунаас зүүн бичдэг эртний уран бичлэг"),
        TargetLanguage("it", "Итали хэл", "Italiano", "🇮🇹", "it-IT", "Европ", "Урлаг, хөгжим, хоолны соёлын хэл"),
        TargetLanguage("pt", "Португал хэл", "Português", "🇵🇹", "pt-PT", "Европ", "Европ ба Латин Америкийн өргөн тархсан хэл"),
        TargetLanguage("pt_br", "Бразилын Португал", "Português (BR)", "🇧🇷", "pt-BR", "Америк", "Өмнөд Америкийн хамгийн том улсын хэл"),
        TargetLanguage("es_mx", "Мексикийн Испани", "Español (MX)", "🇲🇽", "es-MX", "Америк", "Латин Америкийн өдөр тутмын аялга"),
        TargetLanguage("hi", "Хинди хэл", "हिन्दी", "🇮🇳", "hi-IN", "Ази", "Деванагари бичиг ба Энэтхэгийн үндсэн хэл"),
        TargetLanguage("th", "Тай хэл", "ไทย", "🇹🇭", "th-TH", "Ази", "Өнгөний ялгаа ба уламжлалт бичиг"),
        TargetLanguage("vi", "Вьетнам хэл", "Tiếng Việt", "🇻🇳", "vi-VN", "Ази", "Латин үсэг ба 6 өнгөний дуудлага"),
        TargetLanguage("kk", "Казах хэл", "Қазақша", "🇰🇿", "kk-KZ", "Ази", "Түрэг язгуурын хэл, Монголтой ойр соёл"),
        TargetLanguage("uz", "Узбек хэл", "Oʻzbekcha", "🇺🇿", "uz-UZ", "Ази", "Төв Азийн эртний торгоны замын хэл"),
        TargetLanguage("ky", "Киргиз хэл", "Кыргызча", "🇰🇬", "ky-KG", "Ази", "Тэнгэр уулын нүүдэлчдийн хэл"),
        TargetLanguage("id", "Индонези хэл", "Bahasa Indonesia", "🇮🇩", "id-ID", "Ази", "Зүүн Өмнөд Азийн сурахад ээлтэй хэл"),
        TargetLanguage("ms", "Малай хэл", "Bahasa Melayu", "🇲🇾", "ms-MY", "Ази", "Малайз, Брунейн албан ёсны хэл"),
        TargetLanguage("tl", "Филиппин (Тагалог)", "Filipino", "🇵🇭", "fil-PH", "Ази", "Филиппин арлын өдөр тутмын хэл"),
        TargetLanguage("bn", "Бенгал хэл", "বাংলা", "🇧🇩", "bn-BD", "Ази", "Бангладеш ба Энэтхэгийн яруу найргийн хэл"),
        TargetLanguage("ur", "Урду хэл", "اردو", "🇵🇰", "ur-PK", "Ази", "Пакистаны албан ёсны уран хэл"),
        TargetLanguage("ne", "Непал хэл", "नेपाली", "🇳🇵", "ne-NP", "Ази", "Гималайн уулын орны хэл"),
        TargetLanguage("si", "Сингал хэл", "සිංහල", "🇱🇰", "si-LK", "Ази", "Шри Ланка арлын дугуй хэлбэрийн бичиг"),
        TargetLanguage("my", "Мьянмар (Бирм)", "မြန်မာဘာသာ", "🇲🇲", "my-MM", "Ази", "Мьянмарын уламжлалт дугуй бичиг"),
        TargetLanguage("km", "Кхмер хэл", "ភាសាខ្មែរ", "🇰🇭", "km-KH", "Ази", "Камбожийн Ангкор Ватын хэл"),
        TargetLanguage("lo", "Лаос хэл", "ລາວ", "🇱🇦", "lo-LA", "Ази", "Лаос улсын зөөлөн аялгуутай хэл"),
        TargetLanguage("ta", "Тамил хэл", "தமிழ்", "🇮🇳", "ta-IN", "Ази", "Дэлхийн хамгийн эртний амьд хэлнүүдийн нэг"),
        TargetLanguage("te", "Тэлүгү хэл", "తెలుగు", "🇮🇳", "te-IN", "Ази", "Өмнөд Энэтхэгийн эгшигт хэл"),
        TargetLanguage("bo", "Төвд хэл", "བོད་སྐད", "🏔️", "bo-CN", "Ази", "Төвдийн буддын болон соёлын эртний хэл"),
        TargetLanguage("zh_tw", "Уламжлалт Хятад", "繁體中文", "🇹🇼", "zh-TW", "Ази", "Тайвань, Хонконгийн уламжлалт ханз"),

        // Europe
        TargetLanguage("nl", "Голланд хэл", "Nederlands", "🇳🇱", "nl-NL", "Европ", "Нидерланд, Бельгийн албан ёсны хэл"),
        TargetLanguage("pl", "Польш хэл", "Polski", "🇵🇱", "pl-PL", "Европ", "Төв Европын славян хэл"),
        TargetLanguage("uk", "Украин хэл", "Українська", "🇺🇦", "uk-UA", "Европ", "Кирилл үсэгтэй уянгалаг славян хэл"),
        TargetLanguage("el", "Грек хэл", "Ελληνικά", "🇬🇷", "el-GR", "Европ", "Эртний философи, олимпийн өлгий хэл"),
        TargetLanguage("sv", "Швед хэл", "Svenska", "🇸🇪", "sv-SE", "Европ", "Скандинавын аялгуутай хэл"),
        TargetLanguage("no", "Норвеги хэл", "Norsk", "🇳🇴", "nb-NO", "Европ", "Фьордын нутгийн цэгцтэй хэл"),
        TargetLanguage("da", "Дани хэл", "Dansk", "🇩🇰", "da-DK", "Европ", "Дани улсын үндэсний хэл"),
        TargetLanguage("fi", "Финланд хэл", "Suomi", "🇫🇮", "fi-FI", "Европ", "Урал язгуурын залгамал хэл"),
        TargetLanguage("hu", "Унгар хэл", "Magyar", "🇭🇺", "hu-HU", "Европ", "Төв Европын өвөрмөц залгамал хэл"),
        TargetLanguage("cs", "Чех хэл", "Čeština", "🇨🇿", "cs-CZ", "Европ", "Праг ба Чехийн албан ёсны хэл"),
        TargetLanguage("sk", "Словак хэл", "Slovenčina", "🇸🇰", "sk-SK", "Европ", "Словак улсын славян хэл"),
        TargetLanguage("ro", "Румын хэл", "Română", "🇷🇴", "ro-RO", "Европ", "Зүүн Европын романс хэл"),
        TargetLanguage("bg", "Болгар хэл", "Български", "🇧🇬", "bg-BG", "Европ", "Кирилл бичгийн өлгий хэл"),
        TargetLanguage("sr", "Серб хэл", "Српски", "🇷🇸", "sr-RS", "Европ", "Кирилл ба латинаар хослон бичдэг"),
        TargetLanguage("hr", "Хорват хэл", "Hrvatski", "🇭🇷", "hr-HR", "Европ", "Адриатын эргийн хэл"),
        TargetLanguage("sl", "Словени хэл", "Slovenščina", "🇸🇮", "sl-SI", "Европ", "Альпийн нурууны славян хэл"),
        TargetLanguage("sq", "Албани хэл", "Shqip", "🇦🇱", "sq-AL", "Европ", "Балканы бие даасан эртний хэл"),
        TargetLanguage("ka", "Гүрж хэл", "ქართული", "🇬🇪", "ka-GE", "Европ", "Өвөрмөц үзэсгэлэнт цагаан толгойтой"),
        TargetLanguage("hy", "Армени хэл", "Հայերեն", "🇦🇲", "hy-AM", "Европ", "Кавказын эртний бичиг үсэгтэй хэл"),
        TargetLanguage("az", "Азербайжан хэл", "Azərbaycan", "🇦🇿", "az-AZ", "Европ", "Түрэг язгуурын хэл"),
        TargetLanguage("et", "Эстони хэл", "Eesti", "🇪🇪", "et-EE", "Европ", "Фин-Угор язгуурын Балтийн хэл"),
        TargetLanguage("lv", "Латви хэл", "Latviešu", "🇱🇻", "lv-LV", "Европ", "Балтийн эртний хэл"),
        TargetLanguage("lt", "Литва хэл", "Lietuvių", "🇱🇹", "lt-LT", "Европ", "Эртний индо-европ шинжээ хадгалсан хэл"),
        TargetLanguage("ga", "Ирланд хэл", "Gaeilge", "🇮🇪", "ga-IE", "Европ", "Кельт соёлын уламжлалт хэл"),
        TargetLanguage("is", "Исланд хэл", "Íslenska", "🇮🇸", "is-IS", "Европ", "Викингийн үеийн нордик хэл"),
        TargetLanguage("ca", "Каталан хэл", "Català", "🇦🇩", "ca-ES", "Европ", "Андорра ба Барселоны хэл"),
        TargetLanguage("eu", "Баск хэл", "Euskara", "🏔️", "eu-ES", "Европ", "Европын хамгийн эртний бие даасан хэл"),

        // Middle East
        TargetLanguage("fa", "Перс (Фарси)", "فارسی", "🇮🇷", "fa-IR", "Ойрхи Дорнод", "Иран, Персийн яруу найргийн хэл"),
        TargetLanguage("he", "Еврей (Иврит)", "עברית", "🇮🇱", "he-IL", "Ойрхи Дорнод", "Израилийн албан ёсны хэл"),
        TargetLanguage("ku", "Курд хэл", "Kurdî", "☀️", "ku-TR", "Ойрхи Дорнод", "Ойрхи Дорнодын эртний хэл"),

        // Africa
        TargetLanguage("sw", "Суахили хэл", "Kiswahili", "🇰🇪", "sw-KE", "Африк", "Зүүн Африкийн олон орны нийтийн хэл"),
        TargetLanguage("am", "Амхар хэл", "አማርኛ", "🇪🇹", "am-ET", "Африк", "Этиопын эртний Геэз бичигтэй хэл"),
        TargetLanguage("ha", "Хауса хэл", "Hausa", "🇳🇬", "ha-NG", "Африк", "Баруун Африкийн худалдааны хэл"),
        TargetLanguage("yo", "Ёоруба хэл", "Yorùbá", "🇳🇬", "yo-NG", "Африк", "Нигерийн өнгө аялгуутай хэл"),
        TargetLanguage("zu", "Зулу хэл", "isiZulu", "🇿🇦", "zu-ZA", "Африк", "Өмнөд Африкийн хамгийн өргөн тархсан хэл"),
        TargetLanguage("af", "Африкаанс хэл", "Afrikaans", "🇿🇦", "af-ZA", "Африк", "Өмнөд Африк ба Намибийн хэл"),
        TargetLanguage("so", "Сомали хэл", "Soomaali", "🇸🇴", "so-SO", "Африк", "Африкийн эвэр бүсийн хэл"),
        TargetLanguage("mg", "Малагаси хэл", "Malagasy", "🇲🇬", "mg-MG", "Африк", "Мадагаскар арлын албан ёсны хэл"),

        // Americas & Oceania
        TargetLanguage("ht", "Гаити Креол", "Kreyòl ayisyen", "🇭🇹", "ht-HT", "Америк", "Франц суурьтай Карибын тэнгисийн хэл"),
        TargetLanguage("qu", "Кечуа хэл", "Runasimi", "🇵🇪", "qu-PE", "Америк", "Перу, Анд нурууны Инк соёлын хэл"),
        TargetLanguage("gn", "Гуарани хэл", "Avañe'ẽ", "🇵🇾", "gn-PY", "Америк", "Парагвайн уугуул албан ёсны хэл"),
        TargetLanguage("mi", "Маори хэл", "Te Reo Māori", "🇳🇿", "mi-NZ", "Номхон далай", "Шинэ Зеландын уугуул соёлын хэл"),
        TargetLanguage("sm", "Самоа хэл", "Gagana Samoa", "🇼🇸", "sm-WS", "Номхон далай", "Полинезийн уламжлалт хэл"),
        TargetLanguage("haw", "Хавай хэл", "ʻŌlelo Hawaiʻi", "🌺", "haw-US", "Номхон далай", "Номхон далайн уянгалаг арлын хэл"),
        TargetLanguage("eo", "Эсперанто", "Esperanto", "🌐", "eo", "Бусад", "Олон улсын хиймэл нийтлэг хэл")
    )

    fun findByCode(code: String?, customLanguages: List<TargetLanguage> = emptyList()): TargetLanguage {
        if (code.isNullOrBlank()) return TargetLanguage.EN
        return allLanguages.firstOrNull { it.code == code }
            ?: customLanguages.firstOrNull { it.code == code }
            ?: TargetLanguage(
                code = code,
                nameMn = code.uppercase(),
                nativeName = code.uppercase(),
                flagEmoji = "🌍",
                localeTag = code.replace('_', '-'),
                regionMn = "Бусад",
                scriptHintMn = "Дэлхийн хэл",
                isPrebuilt = false,
                isCustom = true
            )
    }

    fun buildCustomLanguage(rawName: String): TargetLanguage {
        val cleanName = rawName.trim().take(50).ifBlank { "Шинэ хэл" }
        val slug = cleanName
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifBlank { Integer.toUnsignedString(cleanName.hashCode(), 36) }
            .take(20)
        val safeCode = "c_$slug"
        return TargetLanguage(
            code = safeCode,
            nameMn = cleanName,
            nativeName = cleanName,
            flagEmoji = "🌍",
            localeTag = "en-US",
            regionMn = "Бусад",
            scriptHintMn = "Хэрэглэгчийн нэмсэн дэлхийн хэл",
            isPrebuilt = false,
            isCustom = true
        )
    }
}
