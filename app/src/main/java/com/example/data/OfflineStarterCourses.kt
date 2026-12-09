package com.example.data

import com.example.model.ExerciseType
import com.example.model.FlashcardItem
import com.example.model.GeneratedCoursePack
import com.example.model.LessonExercise
import com.example.model.LessonModule
import com.example.ui.i18n.AppUiLanguage

/**
 * Bundled authentic offline starter packs for major world languages (and EN-UI flagship courses)
 * so learners can study offline immediately even before generating expanded AI packs.
 */
object OfflineStarterCourses {

    private data class WordSeed(
        val categoryMn: String,
        val categoryEn: String,
        val target: String,
        val reading: String,
        val meaningMn: String,
        val meaningEn: String,
        val exampleTarget: String,
        val exampleMn: String,
        val exampleEn: String
    )

    private data class LangSeed(
        val code: String,
        val tipMn: String,
        val tipEn: String,
        val words: List<WordSeed>
    )

    private val seeds: Map<String, LangSeed> = listOf(
        LangSeed(
            code = "en",
            tipMn = "Англи хэлэнд эелдэг хүсэлт хэлэхдээ 'Please' болон 'Thank you' үгийг тогтмол хэрэглэдэг.",
            tipEn = "English speakers frequently pair 'Please' and 'Thank you' to keep everyday conversations polite.",
            words = listOf(
                WordSeed("Мэндчилгээ", "Greetings", "Good morning", "Гүүд морнинг", "Өглөөний мэнд", "Morning greeting", "Good morning, friend!", "Өглөөний мэнд, найз аа!", "Good morning, friend!"),
                WordSeed("Талархал", "Gratitude", "Thank you very much", "Тэнк юү вэри мач", "Маш их баярлалаа", "Expression of thanks", "Thank you very much for helping.", "Тусалсанд маш их баярлалаа.", "Thank you very much for helping."),
                WordSeed("Танилцуулга", "Introductions", "Nice to meet you", "Найс тү мийт юү", "Тантай танилцахад таатай байна", "Polite first meeting phrase", "Hello, nice to meet you!", "Сайн уу, танилцахад таатай байна!", "Hello, nice to meet you!"),
                WordSeed("Хоол унд", "Food & Drink", "Water, please", "Уотэр плийз", "Ус өгөөч", "Ordering water politely", "Could I have some water, please?", "Надад ус өгөөч?", "Could I have some water, please?"),
                WordSeed("Хоол унд", "Food & Drink", "A cup of coffee", "А кап оф кофи", "Нэг аяга кофе", "Ordering coffee", "I would like a cup of coffee.", "Би нэг аяга кофе авъя.", "I would like a cup of coffee."),
                WordSeed("Аялал", "Travel", "Where is the station?", "Уэр из дэ стэйшн", "Буудал хаана байна вэ?", "Asking for directions", "Excuse me, where is the train station?", "Уучлаарай, галт тэрэгний буудал хаана вэ?", "Excuse me, where is the train station?"),
                WordSeed("Худалдаа", "Shopping", "How much is this?", "Хау мач из дис", "Энэ хэд вэ?", "Asking the price", "How much is this book?", "Энэ ном ямар үнэтэй вэ?", "How much is this book?"),
                WordSeed("Аялал", "Travel", "Can you help me?", "Кэн юү хэлп ми", "Та надад тусалж чадах уу?", "Asking for help", "Please, can you help me find this?", "Уучлаарай, энийг олоход туслаач?", "Please, can you help me find this?"),
                WordSeed("Эелдэг үг", "Politeness", "Excuse me", "Экскюз ми", "Уучлаарай / Өршөөгөөрэй", "Polite way to get attention", "Excuse me, is this seat free?", "Уучлаарай, энэ суудал сул уу?", "Excuse me, is this seat free?"),
                WordSeed("Салах ёс", "Farewells", "See you tomorrow", "Сий юү түморөү", "Маргааш уулзъя", "Friendly goodbye", "Have a great day, see you tomorrow!", "Өдрийг сайхан өнгөрүүлээрэй, маргааш уулзъя!", "Have a great day, see you tomorrow!")
            )
        ),
        LangSeed(
            code = "ko",
            tipMn = "Солонгос хэлэнд хүндэтгэлийн '-요 (-ёо)' болон '-습니다 (-симнида)' төгсгөл маш чухал.",
            tipEn = "Korean relies on polite endings like '-요 (-yo)' and '-습니다 (-seumnida)' to show respect.",
            words = listOf(
                WordSeed("Мэндчилгээ", "Greetings", "안녕하세요", "Ан-нён-ха-сэ-ёо", "Сайн байна уу", "Hello (polite)", "안녕하세요, 만나서 반갑습니다.", "Сайн байна уу, уулзсандаа баяртай байна.", "Hello, nice to meet you."),
                WordSeed("Талархал", "Gratitude", "감사합니다", "Кам-са-хам-ни-да", "Баярлалаа", "Thank you (formal)", "도와주셔서 감사합니다.", "Тусалсанд баярлалаа.", "Thank you for helping."),
                WordSeed("Эелдэг үг", "Politeness", "죄송합니다", "Чүэ-сүн-хам-ни-да", "Уучлаарай", "I am sorry", "늦어서 죄송합니다.", "Хоцорсонд уучлаарай.", "I am sorry for being late."),
                WordSeed("Танилцуулга", "Introductions", "만나서 반가워요", "Ман-на-со пан-га-үо-ёо", "Танилцахад таатай байна", "Nice to meet you", "오늘 만나서 반가워요.", "Өнөөдөр танилцахад таатай байна.", "Nice to meet you today."),
                WordSeed("Хоол унд", "Food & Drink", "물 주세요", "Мүл жү-сэ-ёо", "Ус өгөөч", "Water, please", "여기 물 한 잔 주세요.", "Энд нэг аяга ус өгөөч.", "One glass of water here, please."),
                WordSeed("Хоол унд", "Food & Drink", "맛있어요", "Ма-ши-ссо-ёо", "Амттай байна", "It is delicious", "이 김치가 정말 맛있어요!", "Энэ кимчи үнэхээр амттай байна!", "This kimchi is really delicious!"),
                WordSeed("Худалдаа", "Shopping", "얼마예요?", "Ол-ма-е-ёо", "Хэд вэ?", "How much is it?", "이 가방 얼마예요?", "Энэ цүнх хэд вэ?", "How much is this bag?"),
                WordSeed("Аялал", "Travel", "어디예요?", "О-ди-е-ёо", "Хаана байгаа вэ?", "Where is it?", "지하철역이 어디예요?", "Метроны буудал хаана вэ?", "Where is the subway station?"),
                WordSeed("Хариулт", "Responses", "네, 알겠습니다", "Нэ, ал-гэ-ссим-ни-да", "Тийм ээ, ойлголоо", "Yes, I understand", "네, 지금 바로 가겠습니다.", "Тийм ээ, одоо шууд очлоо.", "Yes, I will go right now."),
                WordSeed("Салах ёс", "Farewells", "안녕히 가세요", "Ан-нён-хи ка-сэ-ёо", "Баяртай (явах хүнд)", "Goodbye (to someone leaving)", "조심히 안녕히 가세요!", "Болгоомжтой яваарай, баяртай!", "Go safely, goodbye!")
            )
        ),
        LangSeed(
            code = "ja",
            tipMn = "Япон хэлэнд өгүүлбэрийн төгсгөлд 'です (дэсү)' эсвэл 'ます (масү)' ашиглавал эелдэг сонсогдоно.",
            tipEn = "Ending Japanese sentences with 'です (desu)' or 'ます (masu)' keeps speech polite.",
            words = listOf(
                WordSeed("Мэндчилгээ", "Greetings", "おはようございます", "О-ха-ёо го-заи-масү", "Өглөөний мэнд", "Good morning (polite)", "先生、おはようございます。", "Багш аа, өглөөний мэнд.", "Good morning, teacher."),
                WordSeed("Талархал", "Gratitude", "ありがとうございます", "А-ри-га-тоо го-заи-масү", "Баярлалаа", "Thank you very much", "本当にありがとうございます。", "Үнэхээр их баярлалаа.", "Thank you very much indeed."),
                WordSeed("Эелдэг үг", "Politeness", "すみません", "Сү-ми-ма-сэн", "Уучлаарай / Өршөөгөөрэй", "Excuse me / Sorry", "すみません、駅はどこですか。", "Уучлаарай, өртөө хаана вэ?", "Excuse me, where is the station?"),
                WordSeed("Танилцуулга", "Introductions", "よろしくお願いします", "Ё-ро-ши-кү о-нэ-гай-ши-масү", "Сайхан танилцъя", "Pleased to meet you", "初めまして、よろしくお願いします。", "Анх танилцаж байна, сайхан нөхөрлөе.", "Nice to meet you for the first time."),
                WordSeed("Хоол унд", "Food & Drink", "お水をください", "О-ми-зү о кү-да-сай", "Ус өгнө үү", "Water, please", "すみません、お水をください。", "Уучлаарай, ус өгөөч.", "Excuse me, water please."),
                WordSeed("Хоол унд", "Food & Drink", "おいしいです", "О-и-шии дэсү", "Амттай байна", "It is delicious", "このラーメンはおいしいです。", "Энэ рамен амттай байна.", "This ramen is delicious."),
                WordSeed("Худалдаа", "Shopping", "いくらですか", "И-кү-ра дэсү ка", "Ямар үнэтэй вэ?", "How much is it?", "これはいくらですか。", "Энэ хэд вэ?", "How much is this?"),
                WordSeed("Аялал", "Travel", "どこですか", "До-ко дэсү ка", "Хаана байдаг вэ?", "Where is it?", "トイレはどこですか。", "Ариун цэврийн өрөө хаана вэ?", "Where is the restroom?"),
                WordSeed("Хариулт", "Responses", "わかりました", "Ва-ка-ри-ма-ши-та", "Ойлголоо", "I understand", "はい、よくわかりました。", "Тийм ээ, сайн ойлголоо.", "Yes, I understood well."),
                WordSeed("Салах ёс", "Farewells", "また明日", "Ма-та а-ши-та", "Маргааш уулзъя", "See you tomorrow", "じゃあ、また明日ね！", "За, маргааш уулзъя!", "Well then, see you tomorrow!")
            )
        ),
        LangSeed(
            code = "zh",
            tipMn = "Хятад хэл нь 4 үндсэн өнгөтэй тул үгийн утгыг өнгөөр нь ялгаж сонсох дадлага хийгээрэй.",
            tipEn = "Mandarin Chinese uses four main tones—matching tone contour changes word meaning.",
            words = listOf(
                WordSeed("Мэндчилгээ", "Greetings", "你好", "Ни хао", "Сайн байна уу", "Hello", "你好，很高兴认识你！", "Сайн уу, танилцсандаа баяртай байна!", "Hello, nice to meet you!"),
                WordSeed("Талархал", "Gratitude", "谢谢", "Шиэ шиэ", "Баярлалаа", "Thank you", "非常谢谢你的帮助。", "Тусалсанд маш их баярлалаа.", "Thank you very much for your help."),
                WordSeed("Эелдэг үг", "Politeness", "对不起", "Дүй бүү чи", "Уучлаарай", "I am sorry", "对不起，我迟到了。", "Уучлаарай, би хоцорчихлоо.", "Sorry, I am late."),
                WordSeed("Хариулт", "Responses", "没关系", "Мэй гуан ши", "Зүгээр ээ", "It's okay / No problem", "没关系，别担心。", "Зүгээр ээ, санаа бүү зов.", "No problem, don't worry."),
                WordSeed("Хоол унд", "Food & Drink", "请给我水", "Чин гэй во шүй", "Ус өгөөч", "Please give me water", "服务员，请给我一杯水。", "Зөөгч өө, нэг аяга ус өгөөч.", "Waiter, please give me a glass of water."),
                WordSeed("Хоол унд", "Food & Drink", "很好吃", "Хэн хао чи", "Маш амттай", "Very delicious", "中国菜很好吃。", "Хятад хоол маш амттай.", "Chinese food is very delicious."),
                WordSeed("Худалдаа", "Shopping", "多少钱", "Дүо шао чиэн", "Ямар үнэтэй вэ?", "How much does it cost?", "请问，这个多少钱？", "Уучлаарай, энэ хэд вэ?", "Excuse me, how much is this?"),
                WordSeed("Аялал", "Travel", "在哪里", "Зай на ли", "Хаана байдаг вэ?", "Where is it?", "地铁站在哪里？", "Метроны буудал хаана вэ?", "Where is the subway station?"),
                WordSeed("Тусламж", "Help", "请帮帮我", "Чин бан бан во", "Надад туслаач", "Please help me", "请问，你可以帮帮我吗？", "Уучлаарай, надад тусалж чадах уу?", "Excuse me, could you help me?"),
                WordSeed("Салах ёс", "Farewells", "再见", "Зай жиэн", "Баяртай", "Goodbye", "明天见，再见！", "Маргааш уулзъя, баяртай!", "See you tomorrow, goodbye!")
            )
        ),
        LangSeed(
            code = "de",
            tipMn = "Герман хэлэнд бүх нэр үг том үсгээр эхэлдэг бөгөөд 'Sie' хэлбэрээр хүндэтгэн харилцдаг.",
            tipEn = "All German nouns are capitalized, and 'Sie' is used for polite formal address.",
            words = listOf(
                WordSeed("Мэндчилгээ", "Greetings", "Guten Morgen", "Гүтэн Моргэн", "Өглөөний мэнд", "Good morning", "Guten Morgen, wie geht es Ihnen?", "Өглөөний мэнд, та сайн байна уу?", "Good morning, how are you?"),
                WordSeed("Талархал", "Gratitude", "Vielen Dank", "Фийлэн Данк", "Маш их баярлалаа", "Thank you very much", "Vielen Dank für Ihre Hilfe!", "Тусалсанд баярлалаа!", "Thank you very much for your help!"),
                WordSeed("Эелдэг үг", "Politeness", "Entschuldigung", "Энтшүлдигүнг", "Уучлаарай", "Excuse me", "Entschuldigung, wo ist der Bahnhof?", "Уучлаарай, галт тэрэгний буудал хаана вэ?", "Excuse me, where is the train station?"),
                WordSeed("Танилцуулга", "Introductions", "Freut mich", "Фройт мих", "Танилцахад таатай байна", "Nice to meet you", "Hallo, ich heiße Bat. Freut mich!", "Сайн уу, намайг Бат гэдэг. Таатай байна!", "Hello, my name is Bat. Nice to meet you!"),
                WordSeed("Хоол унд", "Food & Drink", "Wasser, bitte", "Вассар, биттэ", "Ус өгөөч", "Water, please", "Ein Glas Wasser, bitte.", "Нэг аяга ус өгөөч.", "A glass of water, please."),
                WordSeed("Хоол унд", "Food & Drink", "Es schmeckt gut", "Эс шмэкт гүүт", "Амттай байна", "It tastes good", "Das Essen schmeckt sehr gut!", "Хоол маш амттай байна!", "The food tastes very good!"),
                WordSeed("Худалдаа", "Shopping", "Wie viel kostet das?", "Вий фийл костэт дас", "Энэ ямар үнэтэй вэ?", "How much does this cost?", "Entschuldigung, wie viel kostet das?", "Уучлаарай, энэ хэд вэ?", "Excuse me, how much does this cost?"),
                WordSeed("Аялал", "Travel", "Wo ist das Hotel?", "Во ист дас хотэл", "Зочид буудал хаана вэ?", "Where is the hotel?", "Können Sie mir sagen, wo das Hotel ist?", "Зочид буудал хаана байгааг хэлж өгөх үү?", "Can you tell me where the hotel is?"),
                WordSeed("Хариулт", "Responses", "Ich verstehe", "Их фэрштээ-э", "Би ойлгож байна", "I understand", "Ja, ich verstehe alles.", "Тийм ээ, би бүгдийг ойлголоо.", "Yes, I understand everything."),
                WordSeed("Салах ёс", "Farewells", "Auf Wiedersehen", "Ауф Вийдэрзээ-эн", "Баяртай", "Goodbye (formal)", "Vielen Dank und auf Wiedersehen!", "Баярлалаа, баяртай!", "Thank you and goodbye!")
            )
        ),
        LangSeed(
            code = "fr",
            tipMn = "Франц хэлэнд уулзахдаа 'Bonjour', тусламж хүсэхдээ 'S'il vous plaît' гэх нь их эелдэг.",
            tipEn = "In France, always start conversations with 'Bonjour' before asking a question.",
            words = listOf(
                WordSeed("Мэндчилгээ", "Greetings", "Bonjour", "Бонжүр", "Өдрийн мэнд", "Hello / Good day", "Bonjour, comment allez-vous ?", "Сайн байна уу, та сайн уу?", "Hello, how are you?"),
                WordSeed("Талархал", "Gratitude", "Merci beaucoup", "Мэрси бокүү", "Маш их баярлалаа", "Thank you very much", "Merci beaucoup pour votre aide.", "Тусалсанд маш их баярлалаа.", "Thank you very much for your help."),
                WordSeed("Эелдэг үг", "Politeness", "Excusez-moi", "Экскүзэ мүа", "Уучлаарай", "Excuse me", "Excusez-moi, où est le métro ?", "Уучлаарай, метро хаана вэ?", "Excuse me, where is the metro?"),
                WordSeed("Танилцуулга", "Introductions", "Enchanté", "Аншантэ", "Танилцахад таатай байна", "Nice to meet you", "Je m'appelle Bat, enchanté.", "Намайг Бат гэдэг, таатай байна.", "My name is Bat, nice to meet you."),
                WordSeed("Хоол унд", "Food & Drink", "De l'eau, s'il vous plaît", "Дө лөү сил вү плэ", "Ус өгөөч", "Water, please", "Un verre d'eau, s'il vous plaît.", "Нэг аяга ус өгнө үү.", "A glass of water, please."),
                WordSeed("Хоол унд", "Food & Drink", "C'est délicieux", "Сэ дэлисиө", "Маш амттай байна", "It is delicious", "Ce croissant est délicieux !", "Энэ круассан маш амттай байна!", "This croissant is delicious!"),
                WordSeed("Худалдаа", "Shopping", "Combien ça coûte ?", "Комбиан са күүт", "Ямар үнэтэй вэ?", "How much is it?", "Pardon, combien ça coûte ?", "Уучлаарай, энэ хэд вэ?", "Pardon, how much does this cost?"),
                WordSeed("Аялал", "Travel", "Où est la gare ?", "Ү э ла гар", "Галт тэрэгний буудал хаана вэ?", "Where is the train station?", "Bonjour, où est la gare, s'il vous plaît ?", "Сайн байна уу, буудал хаана вэ?", "Hello, where is the train station, please?"),
                WordSeed("Хариулт", "Responses", "Je comprends", "Жө компран", "Би ойлгож байна", "I understand", "Oui, je comprends très bien.", "Тийм ээ, маш сайн ойлголоо.", "Yes, I understand very well."),
                WordSeed("Салах ёс", "Farewells", "Au revoir", "О рөвүар", "Баяртай", "Goodbye", "Bonne journée et au revoir !", "Өдрийг сайхан өнгөрүүлээрэй, баяртай!", "Have a nice day and goodbye!")
            )
        ),
        LangSeed(
            code = "ru",
            tipMn = "Орос хэлэнд танихгүй хүнд 'Вы' хэлбэрээр 'Здравствуйте', найздаа 'Привет' гэж мэндчилдэг.",
            tipEn = "Use 'Здравствуйте' for polite greetings and 'Привет' among friends.",
            words = listOf(
                WordSeed("Мэндчилгээ", "Greetings", "Здравствуйте", "Здравствүйтэ", "Сайн байна уу (хүндэтгэл)", "Hello (formal)", "Здравствуйте! Как ваши дела?", "Сайн байна уу! Таны ажил сайн уу?", "Hello! How are you?"),
                WordSeed("Мэндчилгээ", "Greetings", "Доброе утро", "Доброе үтро", "Өглөөний мэнд", "Good morning", "Доброе утро! Хорошего дня!", "Өглөөний мэнд! Өдрийг сайхан өнгөрүүлээрэй!", "Good morning! Have a great day!"),
                WordSeed("Талархал", "Gratitude", "Большое спасибо", "Большое спасибо", "Маш их баярлалаа", "Thank you very much", "Большое спасибо за помощь!", "Тусалсанд маш их баярлалаа!", "Thank you very much for your help!"),
                WordSeed("Эелдэг үг", "Politeness", "Извините, пожалуйста", "Извините, пожалуйста", "Уучлаарай", "Excuse me, please", "Извините, пожалуйста, где метро?", "Уучлаарай, метро хаана байдаг вэ?", "Excuse me, where is the metro?"),
                WordSeed("Танилцуулга", "Introductions", "Очень приятно", "Очень приятно", "Танилцахад таатай байна", "Nice to meet you", "Меня зовут Бат. Очень приятно!", "Намайг Бат гэдэг. Таатай байна!", "My name is Bat. Nice to meet you!"),
                WordSeed("Хоол унд", "Food & Drink", "Воду, пожалуйста", "Воду, пожалуйста", "Ус өгөөч", "Water, please", "Дайте, пожалуйста, стакан воды.", "Нэг аяга ус өгөөч.", "Please give me a glass of water."),
                WordSeed("Хоол унд", "Food & Drink", "Очень вкусно", "Очень вкуснo", "Маш амттай байна", "Very delicious", "Этот борщ очень вкусный!", "Энэ борщ маш амттай байна!", "This borscht is very delicious!"),
                WordSeed("Худалдаа", "Shopping", "Сколько это стоит?", "Сколько это стоит", "Энэ ямар үнэтэй вэ?", "How much does this cost?", "Скажите, сколько это стоит?", "Хэлээд өгөөч, энэ хэд вэ?", "Tell me, how much does this cost?"),
                WordSeed("Аялал", "Travel", "Где вокзал?", "Где вокзал", "Галт тэрэгний буудал хаана вэ?", "Where is the train station?", "Подскажите, пожалуйста, где вокзал?", "Зөвлөөд өгөөч, буудал хаана вэ?", "Could you tell me where the station is?"),
                WordSeed("Салах ёс", "Farewells", "До свидания", "До свидания", "Баяртай", "Goodbye", "Всего доброго, до свидания!", "Сайн сайхныг хүсье, баяртай!", "All the best, goodbye!")
            )
        ),
        LangSeed(
            code = "es",
            tipMn = "Испани хэлэнд асуух болон анхаарлын тэмдгийг өгүүлбэрийн эхэнд ч бас эсрэгээр нь (¿, ¡) тавьдаг.",
            tipEn = "Spanish places inverted punctuation (¿, ¡) at the start of questions and exclamations.",
            words = listOf(
                WordSeed("Мэндчилгээ", "Greetings", "Buenos días", "Бүэнос диас", "Өглөөний мэнд", "Good morning", "¡Buenos días! ¿Cómo está?", "Өглөөний мэнд! Та сайн байна уу?", "Good morning! How are you?"),
                WordSeed("Талархал", "Gratitude", "Muchas gracias", "Мүчас грасиас", "Маш их баярлалаа", "Thank you very much", "Muchas gracias por su ayuda.", "Тусалсанд маш их баярлалаа.", "Thank you very much for your help."),
                WordSeed("Эелдэг үг", "Politeness", "Disculpe", "Дискүлпэ", "Уучлаарай", "Excuse me", "Disculpe, ¿dónde está el baño?", "Уучлаарай, ариун цэврийн өрөө хаана вэ?", "Excuse me, where is the bathroom?"),
                WordSeed("Танилцуулга", "Introductions", "Mucho gusto", "Мүчо гүсто", "Танилцахад таатай байна", "Nice to meet you", "Me llamo Bat, mucho gusto.", "Намайг Бат гэдэг, таатай байна.", "My name is Bat, nice to meet you."),
                WordSeed("Хоол унд", "Food & Drink", "Agua, por favor", "Агүа, пор фавор", "Ус өгөөч", "Water, please", "Un vaso de agua, por favor.", "Нэг аяга ус өгөөч.", "A glass of water, please."),
                WordSeed("Хоол унд", "Food & Drink", "¡Qué rico!", "Кэ рико", "Ямар амттай юм бэ!", "How delicious!", "Esta paella está muy rica.", "Энэ паэлья үнэхээр амттай байна.", "This paella is very delicious."),
                WordSeed("Худалдаа", "Shopping", "¿Cuánto cuesta?", "Күанто күэста", "Ямар үнэтэй вэ?", "How much does it cost?", "Por favor, ¿cuánto cuesta esto?", "Уучлаарай, энэ хэд вэ?", "Please, how much does this cost?"),
                WordSeed("Аялал", "Travel", "¿Dónde está la estación?", "Дондэ эста ла эстасион", "Буудал хаана байна вэ?", "Where is the station?", "Disculpe, ¿dónde está la estación?", "Уучлаарай, буудал хаана вэ?", "Excuse me, where is the station?"),
                WordSeed("Хариулт", "Responses", "No entiendo", "Но энтиэндо", "Би ойлгохгүй байна", "I don't understand", "Lo siento, no entiendo bien.", "Уучлаарай, сайн ойлгосонгүй.", "Sorry, I don't understand well."),
                WordSeed("Салах ёс", "Farewells", "Hasta luego", "Аста лүэго", "Дараа уулзъя", "See you later", "¡Muchas gracias, hasta luego!", "Их баярлалаа, дараа уулзъя!", "Thank you very much, see you later!")
            )
        ),
        LangSeed(
            code = "tr",
            tipMn = "Түрк хэл нь монгол хэлтэй адил залгамал бүтэцтэй, өгүүлбэрийн дараалал (Эзэн бие + Тусагдахуун + Үйл үг) төстэй!",
            tipEn = "Turkish is agglutinative with Subject-Object-Verb word order and harmonious vowels.",
            words = listOf(
                WordSeed("Мэндчилгээ", "Greetings", "Merhaba", "Мэрхаба", "Сайн байна уу", "Hello", "Merhaba, nasılsınız?", "Сайн байна уу, та сайн уу?", "Hello, how are you?"),
                WordSeed("Талархал", "Gratitude", "Teşekkür ederim", "Тэшэккүр эдэрим", "Баярлалаа", "Thank you", "Yardımınız için teşekkür ederim.", "Тусалсанд баярлалаа.", "Thank you for your help."),
                WordSeed("Эелдэг үг", "Politeness", "Affedersiniz", "Аффэдэрсиниз", "Уучлаарай", "Excuse me", "Affedersiniz, durak nerede?", "Уучлаарай, буудал хаана вэ?", "Excuse me, where is the stop?"),
                WordSeed("Танилцуулга", "Introductions", "Memnun oldum", "Мэмнүн олдүм", "Танилцахад таатай байна", "Nice to meet you", "Benim adım Bat, memnun oldum.", "Миний нэр Бат, таатай байна.", "My name is Bat, nice to meet you."),
                WordSeed("Хоол унд", "Food & Drink", "Su lütfen", "Сү лүтфэн", "Ус өгөөч", "Water, please", "Bir bardak su alabilir miyim?", "Нэг аяга ус авч болох уу?", "May I have a glass of water?"),
                WordSeed("Хоол унд", "Food & Drink", "Çok lezzetli", "Чок лэззэтли", "Маш амттай", "Very delicious", "Bu yemek çok lezzetli!", "Энэ хоол маш амттай байна!", "This food is very delicious!"),
                WordSeed("Худалдаа", "Shopping", "Ne kadar?", "Нэ кадар", "Ямар үнэтэй вэ?", "How much?", "Bu ne kadar acaba?", "Энэ хэд бол?", "How much is this?"),
                WordSeed("Аялал", "Travel", "Nerede?", "Нэрэдэ", "Хаана вэ?", "Where is it?", "Tren istasyonu nerede?", "Галт тэрэгний буудал хаана вэ?", "Where is the train station?"),
                WordSeed("Хариулт", "Responses", "Anlıyorum", "Анлыёорүм", "Би ойлгож байна", "I understand", "Evet, şimdi çok iyi anlıyorum.", "Тийм ээ, одоо маш сайн ойлголоо.", "Yes, now I understand very well."),
                WordSeed("Салах ёс", "Farewells", "Görüşürüz", "Гөрүшүрүз", "Удахгүй уулзъя", "See you soon", "İyi günler, görüşürüz!", "Өдрийг сайхан өнгөрүүлээрэй, уулзъя!", "Have a good day, see you!")
            )
        ),
        LangSeed(
            code = "ar",
            tipMn = "Араб бичиг баруунаас зүүн чиглэлд бичигддэг бөгөөд 'السلام عليكم' нь бүх нийтийн хүндэтгэлтэй мэндчилгээ юм.",
            tipEn = "Arabic is written right-to-left; 'As-salāmu ʿalaykum' is a warm universal greeting.",
            words = listOf(
                WordSeed("Мэндчилгээ", "Greetings", "مرحبا", "Мархабан", "Сайн байна уу", "Hello", "مرحبا، كيف حالك؟", "Сайн уу, бие чинь сайн уу?", "Hello, how are you?"),
                WordSeed("Талархал", "Gratitude", "شكرا جزيلا", "Шүкран жазийлан", "Маш их баярлалаа", "Thank you very much", "شكرا جزيلا على مساعدتك.", "Тусалсанд маш их баярлалаа.", "Thank you very much for your help."),
                WordSeed("Эелдэг үг", "Politeness", "من فضلك", "Мин фадлик", "Гуйя / Таалал болгооч", "Please", "ماء من فضلك.", "Ус өгөөч, гуйя.", "Water, please."),
                WordSeed("Танилцуулга", "Introductions", "تشرفنا", "Ташаррафна", "Танилцахад таатай байна", "Nice to meet you", "اسمي بات، تشرفنا.", "Миний нэр Бат, таатай байна.", "My name is Bat, nice to meet you."),
                WordSeed("Хоол унд", "Food & Drink", "قهوة عربية", "Кахва арабия", "Араб кофе", "Arabic coffee", "أريد فنجان قهوة من فضلك.", "Нэг аяга кофе өгөөч.", "I would like a cup of coffee, please."),
                WordSeed("Хоол унд", "Food & Drink", "لذيذ جدا", "Лазийз жиддан", "Маш амттай", "Very delicious", "هذا الطعام لذيذ جدا!", "Энэ хоол маш амттай байна!", "This food is very delicious!"),
                WordSeed("Худалдаа", "Shopping", "بكم هذا؟", "Бикам хаза", "Энэ хэд вэ?", "How much is this?", "عفوا، بكم هذا؟", "Уучлаарай, энэ хэд вэ?", "Excuse me, how much is this?"),
                WordSeed("Аялал", "Travel", "أين المحطة؟", "Айна ал-махатта", "Буудал хаана вэ?", "Where is the station?", "من فضلك، أين محطة القطار؟", "Уучлаарай, галт тэрэгний буудал хаана вэ?", "Please, where is the train station?"),
                WordSeed("Хариулт", "Responses", "نعم، أفهم", "На'ам, афхам", "Тийм ээ, ойлголоо", "Yes, I understand", "نعم، أفهم جيدا.", "Тийм ээ, сайн ойлгож байна.", "Yes, I understand well."),
                WordSeed("Салах ёс", "Farewells", "مع السلامة", "Ма'а ас-саляма", "Амар амгалан яваарай (Баяртай)", "Goodbye (Go in peace)", "شكرا، مع السلامة!", "Баярлалаа, баяртай!", "Thank you, goodbye!")
            )
        ),
        LangSeed(
            code = "it",
            tipMn = "Итали хэл нь дуудагддаг шигээ бичигддэг тул эгшиг бүрийг тод дуудахад маш амархан сурдаг.",
            tipEn = "Italian is largely phonetic—pronounce every vowel clearly for natural sound.",
            words = listOf(
                WordSeed("Мэндчилгээ", "Greetings", "Buongiorno", "Буонжорно", "Өглөөний / Өдрийн мэнд", "Good morning / Good day", "Buongiorno! Come sta?", "Өдрийн мэнд! Та сайн байна уу?", "Good morning! How are you?"),
                WordSeed("Талархал", "Gratitude", "Grazie mille", "Грациэ миллэ", "Маш их баярлалаа", "Thank you very much", "Grazie mille per l'aiuto!", "Тусалсанд маш их баярлалаа!", "Thank you very much for the help!"),
                WordSeed("Эелдэг үг", "Politeness", "Mi scusi", "Ми скүзи", "Уучлаарай", "Excuse me (polite)", "Mi scusi, dov'è la stazione?", "Уучлаарай, буудал хаана вэ?", "Excuse me, where is the station?"),
                WordSeed("Танилцуулга", "Introductions", "Piacere", "Пиачэрэ", "Танилцахад таатай байна", "Nice to meet you", "Mi chiamo Bat, piacere!", "Намайг Бат гэдэг, таатай байна!", "My name is Bat, nice to meet you!"),
                WordSeed("Хоол унд", "Food & Drink", "Acqua, per favore", "Акүа, пэр фаворэ", "Ус өгөөч", "Water, please", "Una bottiglia d'acqua, per favore.", "Нэг шил ус өгөөч.", "A bottle of water, please."),
                WordSeed("Хоол унд", "Food & Drink", "È buonissimo!", "Э буониссимо", "Маш амттай байна!", "It's delicious!", "Questo gelato è buonissimo!", "Энэ зайрмаг үнэхээр амттай!", "This gelato is delicious!"),
                WordSeed("Худалдаа", "Shopping", "Quanto costa?", "Күанто коста", "Ямар үнэтэй вэ?", "How much does it cost?", "Scusi, quanto costa questo?", "Уучлаарай, энэ хэд вэ?", "Excuse me, how much is this?"),
                WordSeed("Аялал", "Travel", "Dov'è il centro?", "Дов-э ил чэнтро", "Төв хаана вэ?", "Where is the center?", "Mi scusi, dov'è il centro?", "Уучлаарай, хотын төв хаана вэ?", "Excuse me, where is the city center?"),
                WordSeed("Хариулт", "Responses", "Ho capito", "О капито", "Ойлголоо", "I understood", "Sì, ho capito tutto!", "Тийм ээ, бүгдийг ойлголоо!", "Yes, I understood everything!"),
                WordSeed("Салах ёс", "Farewells", "Arrivederci", "Арривэдэрчи", "Баяртай", "Goodbye", "Grazie e arrivederci!", "Баярлалаа, баяртай!", "Thank you and goodbye!")
            )
        ),
        LangSeed(
            code = "pt",
            tipMn = "Португал хэлэнд эрэгтэй хүн 'Obrigado', эмэгтэй хүн 'Obrigada' гэж талархлаа илэрхийлдэг.",
            tipEn = "In Portuguese, men say 'Obrigado' and women say 'Obrigada' to say thank you.",
            words = listOf(
                WordSeed("Мэндчилгээ", "Greetings", "Bom dia", "Бон жиа", "Өглөөний мэнд", "Good morning", "Bom dia! Tudo bem?", "Өглөөний мэнд! Бүх зүйл сайн уу?", "Good morning! Everything good?"),
                WordSeed("Талархал", "Gratitude", "Muito obrigado", "Мүйнто обригадо", "Маш их баярлалаа", "Thank you very much", "Muito obrigado pela ajuda!", "Тусалсанд баярлалаа!", "Thank you very much for the help!"),
                WordSeed("Эелдэг үг", "Politeness", "Com licença", "Кон лисэнса", "Уучлаарай / Зөвшөөрнө үү", "Excuse me", "Com licença, onde fica o metrô?", "Уучлаарай, метро хаана вэ?", "Excuse me, where is the metro?"),
                WordSeed("Танилцуулга", "Introductions", "Prazer em conhecer", "Празэр эн коньэсэр", "Танилцахад таатай байна", "Nice to meet you", "Eu sou Bat, muito prazer!", "Би Бат байна, таатай байна!", "I am Bat, nice to meet you!"),
                WordSeed("Хоол унд", "Food & Drink", "Água, por favor", "Агүа, пор фавор", "Ус өгөөч", "Water, please", "Quero um copo de água, por favor.", "Нэг аяга ус авъя.", "I'd like a glass of water, please."),
                WordSeed("Хоол унд", "Food & Drink", "Está delicioso", "Эшта дэлисиозо", "Маш амттай байна", "It is delicious", "Este prato está delicioso!", "Энэ хоол маш амттай байна!", "This dish is delicious!"),
                WordSeed("Худалдаа", "Shopping", "Quanto custa?", "Күанто күшта", "Энэ хэд вэ?", "How much does it cost?", "Por favor, quanto custa isto?", "Уучлаарай, энэ хэд вэ?", "Please, how much does this cost?"),
                WordSeed("Аялал", "Travel", "Onde fica a estação?", "Ондэ фика а эштасан", "Буудал хаана вэ?", "Where is the station?", "Sabe onde fica a estação?", "Буудал хаана байгааг мэдэх үү?", "Do you know where the station is?"),
                WordSeed("Хариулт", "Responses", "Eu entendo", "Эу энтэндо", "Би ойлгож байна", "I understand", "Sim, eu entendo bem.", "Тийм ээ, би сайн ойлгож байна.", "Yes, I understand well."),
                WordSeed("Салах ёс", "Farewells", "Até logo", "Атэ лого", "Удахгүй уулзъя", "See you later", "Obrigado e até logo!", "Баярлалаа, дараа уулзъя!", "Thank you and see you later!")
            )
        ),
        LangSeed(
            code = "kk",
            tipMn = "Казах хэл нь түрэг язгуурын хэл бөгөөд монгол хэлтэй олон ижил соёл, үг хэллэгтэй.",
            tipEn = "Kazakh is a Turkic language rich in hospitality phrases and nomadic heritage.",
            words = listOf(
                WordSeed("Мэндчилгээ", "Greetings", "Сәлеметсіз бе", "Сэлэмэтсиз бэ", "Сайн байна уу", "Hello (polite)", "Сәлеметсіз бе! Қалыңыз қалай?", "Сайн байна уу! Бие тань сайн уу?", "Hello! How are you?"),
                WordSeed("Талархал", "Gratitude", "Көп рақмет", "Көп рахмэт", "Маш их баярлалаа", "Thank you very much", "Көмегіңізге көп рақмет!", "Тусалсанд маш их баярлалаа!", "Thank you very much for your help!"),
                WordSeed("Эелдэг үг", "Politeness", "Кешіріңіз", "Кэшириниз", "Уучлаарай", "Excuse me / Sorry", "Кешіріңіз, вокзал қайда?", "Уучлаарай, буудал хаана вэ?", "Excuse me, where is the station?"),
                WordSeed("Танилцуулга", "Introductions", "Танысқаныма қуаныштымын", "Танысканыма куаныштымын", "Танилцахад таатай байна", "Nice to meet you", "Менің атым Бат, танысқаныма қуаныштымын.", "Миний нэр Бат, таатай байна.", "My name is Bat, nice to meet you."),
                WordSeed("Хоол унд", "Food & Drink", "Су беріңізші", "Сү бэринизши", "Ус өгөөч", "Please give me water", "Бір стақан су беріңізші.", "Нэг аяга ус өгөөч.", "Please give me a glass of water."),
                WordSeed("Хоол унд", "Food & Drink", "Өте дәмді", "Өтэ дэмди", "Маш амттай", "Very delicious", "Бұл шай өте дәмді екен!", "Энэ цай үнэхээр амттай юм!", "This tea is very delicious!"),
                WordSeed("Худалдаа", "Shopping", "Қанша тұрады?", "Ханша түрады", "Ямар үнэтэй вэ?", "How much does it cost?", "Мынау қанша тұрады?", "Энэ хэд вэ?", "How much does this cost?"),
                WordSeed("Аялал", "Travel", "Қайда орналасқан?", "Хайда орналасхан", "Хаана байрладаг вэ?", "Where is it located?", "Мұражай қайда орналасқан?", "Музей хаана байрладаг вэ?", "Where is the museum located?"),
                WordSeed("Хариулт", "Responses", "Түсіндім", "Түсиндим", "Ойлголоо", "I understood", "Иә, жақсы түсіндім.", "Тийм ээ, сайн ойлголоо.", "Yes, I understood well."),
                WordSeed("Салах ёс", "Farewells", "Сау болыңыз", "Сау болыныз", "Эрүүл энх байгаарай (Баяртай)", "Goodbye (polite)", "Рақмет, сау болыңыз!", "Баярлалаа, баяртай!", "Thank you, goodbye!")
            )
        ),
        LangSeed(
            code = "mn",
            tipMn = "Монгол хэлэнд хүнтэй анх уулзахдаа 'Сайн байна уу?' гэж мэндэлж, цай цүйгээр дайлах уламжлалтай.",
            tipEn = "Mongolian hospitality starts with 'Сайн байна уу?' and offering tea to guests.",
            words = listOf(
                WordSeed("Мэндчилгээ", "Greetings", "Сайн байна уу?", "Sain bain uu", "Сайн байна уу?", "Hello / How are you?", "Сайн байна уу, та сайн явж байна уу?", "Сайн байна уу, ажил төрөл сайн уу?", "Hello, are you doing well?"),
                WordSeed("Талархал", "Gratitude", "Маш их баярлалаа", "Mash ikh bayarlalaa", "Маш их баярлалаа", "Thank you very much", "Танд маш их баярлалаа!", "Танд маш их баярлалаа!", "Thank you very much!"),
                WordSeed("Эелдэг үг", "Politeness", "Уучлаарай", "Uuchlaarai", "Уучлаарай", "Excuse me / Sorry", "Уучлаарай, та надад туслахгүй юу?", "Уучлаарай, надад тусалж чадах уу?", "Excuse me, could you help me?"),
                WordSeed("Танилцуулга", "Introductions", "Танилцахад таатай байна", "Taniltsakhad taatai baina", "Танилцахад таатай байна", "Nice to meet you", "Намайг Бат гэдэг, танилцахад таатай байна.", "Намайг Бат гэдэг.", "My name is Bat, nice to meet you."),
                WordSeed("Хоол унд", "Food & Drink", "Сүүтэй цай", "Suutei tsai", "Сүүтэй цай", "Mongolian milk tea", "Халуун сүүтэй цай уугаарай.", "Халуун сүүтэй цай уугаарай.", "Please have some hot milk tea."),
                WordSeed("Хоол унд", "Food & Drink", "Маш амттай байна", "Mash amttai baina", "Маш амттай байна", "It is very delicious", "Энэ бууз үнэхээр амттай байна!", "Энэ бууз амттай байна!", "These buuz are really delicious!"),
                WordSeed("Худалдаа", "Shopping", "Энэ хэд вэ?", "Ene khed ve", "Энэ хэд вэ?", "How much is this?", "Уучлаарай, энэ малгай хэд вэ?", "Энэ малгай ямар үнэтэй вэ?", "Excuse me, how much is this hat?"),
                WordSeed("Аялал", "Travel", "Хаана байдаг вэ?", "Khaana baidag ve", "Хаана байдаг вэ?", "Where is it?", "Төв талбай хаана байдаг вэ?", "Төв талбай хаана байдаг вэ?", "Where is the central square?"),
                WordSeed("Хариулт", "Responses", "Тийм ээ, ойлголоо", "Tiim ee, oilgoloo", "Тийм ээ, ойлголоо", "Yes, I understand", "Тийм ээ, би сайн ойлголоо.", "Би сайн ойлголоо.", "Yes, I understood well."),
                WordSeed("Салах ёс", "Farewells", "Баяртай, дараа уулзъя", "Bayartai, daraa uulzya", "Баяртай, дараа уулзъя", "Goodbye, see you later", "Аян замдаа сайн яваарай, баяртай!", "Сайн яваарай, баяртай!", "Have a safe trip, goodbye!")
            )
        )
    ).associateBy { it.code }

    fun hasStarterCourse(languageCode: String): Boolean = seeds.containsKey(languageCode)

    fun starterSupportedCodes(): Set<String> = seeds.keys

    fun getStarterCourse(languageCode: String, uiLang: AppUiLanguage): GeneratedCoursePack? {
        val seed = seeds[languageCode] ?: return null
        val words = seed.words
        if (words.size < 10) return null

        val isEn = uiLang == AppUiLanguage.EN
        val lessonConfigs = listOf(
            Triple(
                if (isEn) "Offline Basics 1: Greetings & Courtesy" else "Офлайн 1: Мэндчилгээ ба Эелдэг үг",
                if (isEn) "Essential polite introductions offline" else "Эхний уулзалт ба талархлын үгс",
                words.subList(0, 4)
            ),
            Triple(
                if (isEn) "Offline Basics 2: Dining & Shopping" else "Офлайн 2: Хоол унд ба Худалдаа",
                if (isEn) "Order drinks and ask prices offline" else "Ус, хоол захиалах болон үнэ асуух",
                words.subList(4, 7) + words[1]
            ),
            Triple(
                if (isEn) "Offline Basics 3: Travel & Farewell" else "Офлайн 3: Аялал ба Харилцаа",
                if (isEn) "Directions, responses, and goodbyes" else "Зүг чиг асуух ба салах ёс",
                words.subList(7, 10) + words[0]
            )
        )

        val lessons = lessonConfigs.mapIndexed { lIdx, (title, subtitle, chunk) ->
            val order = lIdx + 1
            val w0 = chunk[0]
            val w1 = chunk[1]
            val w2 = chunk[2]
            val w3 = chunk[3]

            val distractors = words.filter { it.target != w0.target }.shuffled().take(3)
            val mcOptions = (listOf(if (isEn) w0.meaningEn else w0.meaningMn) +
                distractors.map { if (isEn) it.meaningEn else it.meaningMn }).distinct().take(4).shuffled()

            val listenDistractors = words.filter { it.target != w1.target }.shuffled().take(3)
            val listenOptions = (listOf(w1.target) + listenDistractors.map { it.target }).distinct().take(4).shuffled()

            val sentenceTokens = w2.target.split(" ").filter { it.isNotBlank() }
            val extraToken = words.firstOrNull { it.target != w2.target }?.target
                ?.split(" ")?.firstOrNull()?.takeIf { it !in sentenceTokens } ?: "…"
            val wordBank = if (sentenceTokens.size > 1) {
                (sentenceTokens + extraToken).shuffled()
            } else {
                listOf(w2.target, w0.target.split(" ").first(), w1.target.split(" ").first()).shuffled()
            }

            val exercises = listOf(
                LessonExercise(
                    id = "${languageCode}_off_l${order}_e1",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    promptMn = if (isEn) {
                        "Choose the correct meaning of '${w0.target}':"
                    } else {
                        "'${w0.target}' гэсэн хэллэгийн утгыг сонгоно уу:"
                    },
                    targetText = w0.target,
                    transliteration = w0.reading,
                    grammarNoteMn = if (isEn) w0.exampleEn else w0.exampleMn,
                    options = mcOptions,
                    correctAnswer = if (isEn) w0.meaningEn else w0.meaningMn
                ),
                LessonExercise(
                    id = "${languageCode}_off_l${order}_e2",
                    type = ExerciseType.LISTEN_CHOICE,
                    promptMn = if (isEn) {
                        "Listen and pick the phrase meaning '${w1.meaningEn}':"
                    } else {
                        "Сонсоод '${w1.meaningMn}' утгатай хэллэгийг сонгоно уу:"
                    },
                    targetText = w1.target,
                    transliteration = w1.reading,
                    grammarNoteMn = if (isEn) w1.exampleEn else w1.exampleMn,
                    options = listenOptions,
                    correctAnswer = w1.target
                ),
                LessonExercise(
                    id = "${languageCode}_off_l${order}_e3",
                    type = ExerciseType.SENTENCE_BUILD,
                    promptMn = if (isEn) {
                        "Arrange the phrase for '${w2.meaningEn}':"
                    } else {
                        "'${w2.meaningMn}' гэсэн хэллэгийг бүтээнэ үү:"
                    },
                    targetText = w2.target,
                    transliteration = w2.reading,
                    grammarNoteMn = if (isEn) w2.exampleEn else w2.exampleMn,
                    options = emptyList(),
                    correctAnswer = w2.target,
                    wordBank = wordBank
                ),
                LessonExercise(
                    id = "${languageCode}_off_l${order}_e4",
                    type = ExerciseType.SPEAK_CHECK,
                    promptMn = if (isEn) {
                        "Speak or type '${w3.target}' (${w3.meaningEn}):"
                    } else {
                        "'${w3.target}' (${w3.meaningMn}) гэж хэлээд шалгана уу:"
                    },
                    targetText = w3.target,
                    transliteration = w3.reading,
                    grammarNoteMn = if (isEn) w3.exampleEn else w3.exampleMn,
                    options = emptyList(),
                    correctAnswer = w3.target,
                    expectedSpeechText = w3.target
                )
            )

            LessonModule(
                id = "${languageCode}_off_lesson_$order",
                languageCode = languageCode,
                order = order,
                titleMn = title,
                subtitleMn = subtitle,
                xpReward = 25 + lIdx * 5,
                culturalTipMn = if (isEn) seed.tipEn else seed.tipMn,
                exercises = exercises
            )
        }

        val flashcards = words.mapIndexed { idx, w ->
            FlashcardItem(
                id = "${languageCode}_off_fc_${idx + 1}",
                languageCode = languageCode,
                categoryMn = if (isEn) w.categoryEn else w.categoryMn,
                targetWord = w.target,
                transliteration = w.reading,
                meaningMn = if (isEn) w.meaningEn else w.meaningMn,
                exampleTarget = w.exampleTarget,
                exampleMn = if (isEn) w.exampleEn else w.exampleMn
            )
        }

        return GeneratedCoursePack(
            languageCode = languageCode,
            lessons = lessons,
            flashcards = flashcards
        )
    }
}
