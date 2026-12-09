package com.example.data

import com.example.model.PlacementQuestion
import com.example.model.ProficiencyLevel
import com.example.model.TargetLanguage
import com.example.ui.i18n.AppUiLanguage

object PlacementTestCatalog {

    fun questionsForLanguage(
        language: TargetLanguage,
        uiLang: AppUiLanguage
    ): List<PlacementQuestion> {
        val curated = curatedQuestions(language.code, uiLang)
        if (curated.isNotEmpty()) return curated

        val starter = OfflineStarterCourses.getStarterCourse(language.code, uiLang)
        if (starter != null && starter.flashcards.size >= 4) {
            return buildFromStarterFlashcards(language, starter.flashcards, uiLang)
        }

        return buildAdaptiveCheck(language, uiLang)
    }

    fun evaluateLevel(correctCount: Int, totalCount: Int): ProficiencyLevel {
        if (totalCount <= 0) return ProficiencyLevel.A1
        val ratio = correctCount.toFloat() / totalCount.toFloat()
        return when {
            ratio >= 0.9f -> ProficiencyLevel.B2
            ratio >= 0.7f -> ProficiencyLevel.B1
            ratio >= 0.4f -> ProficiencyLevel.A2
            else -> ProficiencyLevel.A1
        }
    }

    private fun q(
        id: String,
        level: ProficiencyLevel,
        promptMn: String,
        promptEn: String,
        snippet: String,
        optionsMn: List<String>,
        optionsEn: List<String>,
        correctIdx: Int,
        expMn: String,
        expEn: String,
        uiLang: AppUiLanguage,
        shuffleOptions: Boolean = true
    ): PlacementQuestion {
        val opts = if (uiLang == AppUiLanguage.EN) optionsEn else optionsMn
        val correct = opts[correctIdx]
        val finalOptions = if (shuffleOptions) opts.shuffled() else opts
        return PlacementQuestion(
            id = id,
            targetLevel = level,
            prompt = if (uiLang == AppUiLanguage.EN) promptEn else promptMn,
            targetSnippet = snippet,
            options = finalOptions,
            correctAnswer = correct,
            explanation = if (uiLang == AppUiLanguage.EN) expEn else expMn
        )
    }

    private fun curatedQuestions(code: String, uiLang: AppUiLanguage): List<PlacementQuestion> =
        when (code) {
            "en" -> listOf(
                q(
                    "pl_en_1", ProficiencyLevel.A1,
                    "Дараах хэллэгийн утга аль нь вэ?", "What does this phrase mean?",
                    "Excuse me, where is the station?",
                    listOf("Уучлаарай, буудал хаана байна вэ?", "Надад нэг аяга кофе өгөөч", "Өнөөдөр цаг агаар сайхан байна", "Би маргааш ажиллахгүй"),
                    listOf("Asking directions to the station", "Ordering a cup of coffee", "Talking about sunny weather", "Saying you are off tomorrow"),
                    0,
                    "'Excuse me, where is...' нь зам асуух үндсэн хэллэг юм.",
                    "'Excuse me, where is...' is a basic phrase for asking directions.",
                    uiLang
                ),
                q(
                    "pl_en_2", ProficiencyLevel.A1,
                    "Өгүүлбэрийг зөв үгээр гүйцээнэ үү:", "Complete the sentence with the right word:",
                    "She ___ to school every morning.",
                    listOf("go", "goes", "going", "gone"),
                    listOf("go", "goes", "going", "gone"),
                    1,
                    "Одоо цагт 'He/She/It'-ийн дараа үйл үгэнд '-s/-es' (goes) залгадаг.",
                    "In simple present tense, 'he/she/it' takes '-es' -> 'goes'.",
                    uiLang
                ),
                q(
                    "pl_en_3", ProficiencyLevel.A2,
                    "Өчигдрийн үйл явдлыг илэрхийлэх зөв хэлбэр аль нь вэ?", "Choose the correct past tense form:",
                    "We ___ a great movie last night.",
                    listOf("watch", "watched", "will watch", "watching"),
                    listOf("watch", "watched", "will watch", "watching"),
                    1,
                    "'last night' гэдэг тул өнгөрсөн цагийн '-ed' (watched) хэлбэрийг сонгоно.",
                    "'Last night' indicates past tense, so 'watched' is correct.",
                    uiLang
                ),
                q(
                    "pl_en_4", ProficiencyLevel.B1,
                    "Агуулгад тохирох нөхцөлт өгүүлбэрийг сонгоно уу:", "Choose the grammatically natural continuation:",
                    "If I had more free time, I ___ another language.",
                    listOf("learn", "would learn", "learned", "am learning"),
                    listOf("learn", "would learn", "learned", "am learning"),
                    1,
                    "Хоёрдугаар төрлийн нөхцөлт өгүүлбэрт (If + past, ... would + verb) 'would learn' ашигладаг.",
                    "Second conditional pairs 'If + past simple' with 'would + base verb'.",
                    uiLang
                ),
                q(
                    "pl_en_5", ProficiencyLevel.B2,
                    "'To hit the nail on the head' хэллэгийн утга юу вэ?", "What does the idiom 'hit the nail on the head' mean?",
                    "Her analysis really hit the nail on the head.",
                    listOf("Яг гол онож зөв хэлэх", "Хэтэрхий их алдаа гаргах", "Яаралтай ажил хойшлуулах", "Барилгын ажил эхлүүлэх"),
                    listOf("Describe something accurately", "Make a careless mistake", "Postpone an urgent task", "Start physical construction"),
                    0,
                    "'Hit the nail on the head' гэдэг нь яг гол санааг онож зөв хэлэхийг илэрхийлнэ.",
                    "It means identifying the exact truth or cause accurately.",
                    uiLang
                )
            )
            "ko" -> listOf(
                q(
                    "pl_ko_1", ProficiencyLevel.A1,
                    "'감사합니다' гэж юу гэсэн үг вэ?", "What does '감사합니다' mean?",
                    "감사합니다",
                    listOf("Баярлалаа", "Уучлаарай", "Баяртай", "Хэд вэ?"),
                    listOf("Thank you", "I'm sorry", "Goodbye", "How much?"),
                    0,
                    "'감사합니다' (Кам-са-хам-ни-да) нь албан ёсны талархлын үг.",
                    "'감사합니다' (Gamsahamnida) is the polite way to say thank you.",
                    uiLang
                ),
                q(
                    "pl_ko_2", ProficiencyLevel.A1,
                    "Дараах өгүүлбэрийг орчуулна уу:", "Translate this phrase:",
                    "지하철역이 어디예요?",
                    listOf("Метроны буудал хаана вэ?", "Энэ кофе амттай байна", "Би Солонгост амьдардаг", "Ус өгөөч"),
                    listOf("Where is the subway station?", "This coffee is delicious", "I live in Korea", "Water, please"),
                    0,
                    "'어디예요?' нь 'хаана байгаа вэ?' гэж байрлал асуудаг.",
                    "'어디예요?' asks 'where is it?'.",
                    uiLang
                ),
                q(
                    "pl_ko_3", ProficiencyLevel.A2,
                    "Хоосон зайд тохирох нөхцөлийг сонгоно уу:", "Choose the right particle for the blank:",
                    "저는 도서관___ 공부해요.",
                    listOf("에서", "에게", "보다", "하고"),
                    listOf("에서", "에게", "보다", "하고"),
                    0,
                    "Үйл хөдлөл өрнөж буй газрыг илэрхийлэхэд '-에서' нөхцөл хэрэглэнэ.",
                    "Use '-에서' to mark the location where an action takes place.",
                    uiLang
                ),
                q(
                    "pl_ko_4", ProficiencyLevel.B1,
                    "Шалтгааныг зөв холбосон хэлбэр аль нь вэ?", "Which sentence correctly expresses reason ('because')?",
                    "비가 ___ 집에 있었어요.",
                    listOf("와서", "오면", "오지만", "오려고"),
                    listOf("와서", "오면", "오지만", "오려고"),
                    0,
                    "'-아/어서' (와서) нь шалтгаан ба дарааллыг илэрхийлдэг.",
                    "'-아/어서' ('와서') expresses 'because it rained'.",
                    uiLang
                ),
                q(
                    "pl_ko_5", ProficiencyLevel.B2,
                    "Дараах илэрхийллийн утга аль нь вэ?", "What does this expression mean?",
                    "눈이 높다",
                    listOf("Шаардлага, сонирхол өндөр байх", "Нойр хүрч ядрах", "Хараа муудах", "Гайхаж цочих"),
                    listOf("Having high standards / picky taste", "Feeling very sleepy", "Having poor eyesight", "Being startled"),
                    0,
                    "'눈이 높다' (нүд өндөр) нь гоо зүйн эсвэл сонголтын шаардлага өндөр гэсэн хэлц юм.",
                    "'눈이 높다' is a common idiom meaning having high standards.",
                    uiLang
                )
            )
            "ja" -> listOf(
                q(
                    "pl_ja_1", ProficiencyLevel.A1,
                    "'すみません' гэдэг үгийн үндсэн утга юу вэ?", "What is the main meaning of 'すみません'?",
                    "すみません",
                    listOf("Уучлаарай / Өршөөгөөрэй", "Өглөөний мэнд", "Маргааш уулзъя", "Маш их амттай"),
                    listOf("Excuse me / I'm sorry", "Good morning", "See you tomorrow", "Very delicious"),
                    0,
                    "'すみません' нь уучлал гуйх болон хүний анхаарал татахад хэрэглэгддэг.",
                    "'すみません' is used both for 'Excuse me' and 'I am sorry'.",
                    uiLang
                ),
                q(
                    "pl_ja_2", ProficiencyLevel.A1,
                    "Дараах асуултын утга аль нь вэ?", "What does this question ask?",
                    "これはいくらですか。",
                    listOf("Энэ хэд вэ?", "Таны нэр хэн бэ?", "Цаг хэд болж байна вэ?", "Өртөө хаана вэ?"),
                    listOf("How much is this?", "What is your name?", "What time is it?", "Where is the station?"),
                    0,
                    "'いくら' нь үнэ ханш асуух үг.",
                    "'いくら' (ikura) asks 'how much does it cost?'.",
                    uiLang
                ),
                q(
                    "pl_ja_3", ProficiencyLevel.A2,
                    "Чиглэл заах зөв нөхцөлийг сонгоно уу:", "Pick the correct particle:",
                    "明日、東京___行きます。",
                    listOf("へ", "を", "が", "や"),
                    listOf("へ", "を", "が", "や"),
                    0,
                    "Явах чиглэл илэрхийлэхэд 'へ' эсвэл 'に' нөхцөл хэрэглэдэг.",
                    "'へ' (or 'に') indicates destination of movement.",
                    uiLang
                ),
                q(
                    "pl_ja_4", ProficiencyLevel.B1,
                    "Зөөлөн зөвлөгөө өгөх хэлбэр аль нь вэ?", "Which form means 'you had better / should'?",
                    "もっと早く寝た___いいですよ。",
                    listOf("ほうが", "ことが", "ものが", "ために"),
                    listOf("ほうが", "ことが", "ものが", "ために"),
                    0,
                    "Өнгөрсөн цаг + 'ほうがいい' нь 'тэгсэн нь дээр' гэсэн зөвлөгөө юм.",
                    "'〜たほうがいい' expresses advice: 'you should...'.",
                    uiLang
                ),
                q(
                    "pl_ja_5", ProficiencyLevel.B2,
                    "Дараах хүндэтгэлийн хэллэг хэний үйлдлийг хүндэтгэж байна вэ?", "What polite register is used here?",
                    "社長はもうお帰りになりました。",
                    listOf("Захирлын явсныг хүндэтгэж хэлж байна (Сонкэйго)", "Өөрийнхөө үйлдлийг даруу хэлж байна", "Найздаа энгийнээр ярьж байна", "Ирээдүйн төлөвлөгөө ярьж байна"),
                    listOf("Honorific (Sonkeigo) showing respect for the boss's action", "Humble language about oneself", "Casual friend slang", "Future intention"),
                    0,
                    "'お + 動詞ます + になる' нь бусдын үйлдлийг хүндэтгэх (尊敬語) бүтэц юм.",
                    "'お〜になる' is classic Sonkeigo (respectful language).",
                    uiLang
                )
            )
            "zh" -> listOf(
                q(
                    "pl_zh_1", ProficiencyLevel.A1,
                    "'谢谢 (Xièxie)' ямар утгатай вэ?", "What does '谢谢 (Xièxie)' mean?",
                    "谢谢",
                    listOf("Баярлалаа", "Уучлаарай", "Баяртай", "Сайн байна уу"),
                    listOf("Thank you", "Sorry", "Goodbye", "Hello"),
                    0,
                    "'谢谢' нь талархал илэрхийлэх үндсэн үг.",
                    "'谢谢' means 'Thank you'.",
                    uiLang
                ),
                q(
                    "pl_zh_2", ProficiencyLevel.A1,
                    "Өгүүлбэрийг орчуулна уу:", "Translate this sentence:",
                    "这个多少钱？",
                    listOf("Энэ ямар үнэтэй вэ?", "Метро хаана вэ?", "Надад ус өгөөч", "Би ойлгохгүй байна"),
                    listOf("How much is this?", "Where is the subway?", "Give me water", "I don't understand"),
                    0,
                    "'多少钱' (дуо шао чиэн) нь 'хэдэн төгрөг / ямар үнэтэй вэ?' гэсэн утгатай.",
                    "'多少钱' asks 'how much money / how much does it cost?'.",
                    uiLang
                ),
                q(
                    "pl_zh_3", ProficiencyLevel.A2,
                    "Өнгөрсөн туршлагыг илэрхийлэх нөхцөл аль нь вэ?", "Pick the particle for past experience ('have done before'):",
                    "我去___北京。",
                    listOf("过", "着", "的", "吗"),
                    listOf("过", "着", "的", "吗"),
                    0,
                    "Үйл үгийн ард '过 (guò)' орвол өмнө нь хийж үзсэн туршлагыг заана.",
                    "'过 (guò)' after a verb expresses having experienced something.",
                    uiLang
                ),
                q(
                    "pl_zh_4", ProficiencyLevel.B1,
                    "'把' бүтэцтэй өгүүлбэрийн зөв дараалал аль нь вэ?", "Choose the word that fits the '把' construction:",
                    "请把门___。",
                    listOf("关上", "看", "是", "很"),
                    listOf("关上", "看", "是", "很"),
                    0,
                    "'把 + обьект + үйл үг + үр дүн' бүтцэд '关上' (хаах) яг тохирно.",
                    "'把 + object + verb complement' pairs naturally with '关上' (close it).",
                    uiLang
                ),
                q(
                    "pl_zh_5", ProficiencyLevel.B2,
                    "'马马虎虎' хэллэгийн утга юу вэ?", "What does '马马虎虎 (mǎmǎhūhū)' mean?",
                    "我的中文还马马虎虎。",
                    listOf("Дунд зэрэг / тийм ч сайн биш", "Маш гайхалтай төгс", "Огт мэдэхгүй", "Хэтэрхий хурдан"),
                    listOf("So-so / just okay", "Absolutely perfect", "Completely unknown", "Too fast"),
                    0,
                    "'马马虎虎' нь 'тийм ч сайн биш, дунд зэрэг' гэсэн түгээмэл зүйрлэл юм.",
                    "'马马虎虎' idiomatically means 'so-so' or 'passable'.",
                    uiLang
                )
            )
            "de" -> listOf(
                q(
                    "pl_de_1", ProficiencyLevel.A1,
                    "'Vielen Dank' ямар утгатай вэ?", "What does 'Vielen Dank' mean?",
                    "Vielen Dank!",
                    listOf("Маш их баярлалаа", "Өглөөний мэнд", "Уучлаарай", "Баяртай"),
                    listOf("Thank you very much", "Good morning", "Excuse me", "Goodbye"),
                    0,
                    "'Vielen Dank' нь талархлаа илэрхийлэх нийтлэг хэллэг.",
                    "'Vielen Dank' means 'Thank you very much'.",
                    uiLang
                ),
                q(
                    "pl_de_2", ProficiencyLevel.A1,
                    "Зөв артиклийг сонгоно уу:", "Choose the right definite article:",
                    "Wo ist ___ Bahnhof?",
                    listOf("der", "die", "das", "den"),
                    listOf("der", "die", "das", "den"),
                    0,
                    "'Bahnhof' эр хүйсийн нэр үг тул нэрлэхийн тийн ялгалд 'der Bahnhof' байна.",
                    "'Bahnhof' is masculine nominative -> 'der Bahnhof'.",
                    uiLang
                ),
                q(
                    "pl_de_3", ProficiencyLevel.A2,
                    "Зөв туслах үйл үгийг сонгоно уу:", "Choose the right auxiliary for Perfekt tense:",
                    "Ich ___ gestern nach Berlin gefahren.",
                    listOf("habe", "bin", "werde", "war"),
                    listOf("habe", "bin", "werde", "war"),
                    1,
                    "'fahren' зэрэг шилжилт хөдөлгөөний үйл үг 'sein' (ich bin gefahren) авдаг.",
                    "Motion verbs like 'fahren' form Perfekt with 'sein' -> 'bin gefahren'.",
                    uiLang
                ),
                q(
                    "pl_de_4", ProficiencyLevel.B1,
                    "'weil' холбоосны дараах үйл үгийн байрлал ямар байдаг вэ?", "Select the correct word order after 'weil':",
                    "Ich bleibe zu Hause, weil es heute stark ___.",
                    listOf("regnet", "ist regnen", "regnet es", "hat regnen"),
                    listOf("regnet", "ist regnen", "regnet es", "hat regnen"),
                    0,
                    "'weil' нь туслах өгүүлбэр үүсгэдэг тул хувирсан үйл үг өгүүлбэрийн төгсгөлд очно.",
                    "'weil' sends the conjugated verb to the end of the clause.",
                    uiLang
                ),
                q(
                    "pl_de_5", ProficiencyLevel.B2,
                    "Эелдэг таамаглал илэрхийлэх Konjunktiv II хэлбэр аль нь вэ?", "Choose the Konjunktiv II polite form:",
                    "___ Sie mir bitte kurz helfen?",
                    listOf("Könnten", "Können", "Konnten", "Werden"),
                    listOf("Könnten", "Können", "Konnten", "Werden"),
                    0,
                    "'Könnten Sie...' нь 'Та ... чадах болов уу?' гэсэн эелдэг хүсэлт юм.",
                    "'Könnten Sie...' is polite Konjunktiv II ('Could you possibly...').",
                    uiLang
                )
            )
            "fr" -> listOf(
                q(
                    "pl_fr_1", ProficiencyLevel.A1,
                    "'Merci beaucoup' юу гэсэн үг вэ?", "What does 'Merci beaucoup' mean?",
                    "Merci beaucoup",
                    listOf("Маш их баярлалаа", "Өглөөний мэнд", "Сайн байна уу", "Баяртай"),
                    listOf("Thank you very much", "Good morning", "How are you", "Goodbye"),
                    0,
                    "'Merci beaucoup' гэдэг нь 'Маш их баярлалаа'.",
                    "'Merci beaucoup' means 'Thank you very much'.",
                    uiLang
                ),
                q(
                    "pl_fr_2", ProficiencyLevel.A1,
                    "Дараах хэллэгийг орчуулна уу:", "Translate this phrase:",
                    "Où est la gare, s'il vous plaît ?",
                    listOf("Уучлаарай, галт тэрэгний буудал хаана вэ?", "Нэг кофе авъя", "Энэ ном үнэтэй юу?", "Би монголоос ирсэн"),
                    listOf("Where is the train station, please?", "I'd like a coffee", "Is this book expensive?", "I'm from Mongolia"),
                    0,
                    "'Où est la gare' нь буудал хаана байгааг асууж байна.",
                    "'Où est la gare' asks 'Where is the train station?'.",
                    uiLang
                ),
                q(
                    "pl_fr_3", ProficiencyLevel.A2,
                    "Өнгөрсөн цагийн зөв хэлбэрийг сонгоно уу:", "Choose the correct Passé Composé form:",
                    "Hier, nous ___ un bon film.",
                    listOf("avons vu", "sommes vu", "voyons", "verrons"),
                    listOf("avons vu", "sommes vu", "voyons", "verrons"),
                    0,
                    "'voir' үйл үг Passé composé-д 'avoir' (nous avons vu) авна.",
                    "'voir' uses auxiliary 'avoir' -> 'nous avons vu'.",
                    uiLang
                ),
                q(
                    "pl_fr_4", ProficiencyLevel.B1,
                    "Төлөөний үгийг зөв сонгоно уу:", "Pick the correct pronoun:",
                    "Tu penses souvent à tes vacances ? — Oui, j'___ pense !",
                    listOf("y", "en", "le", "lui"),
                    listOf("y", "en", "le", "lui"),
                    0,
                    "'penser à + зүйл'-ийг 'y' төлөөний үгээр орлуулдаг.",
                    "'y' replaces 'à + thing' ('penser à quelque chose').",
                    uiLang
                ),
                q(
                    "pl_fr_5", ProficiencyLevel.B2,
                    "Дараах өгүүлбэрт Subjonctif аль нь вэ?", "Pick the Subjonctif form after 'Il faut que':",
                    "Il faut que tu ___ plus souvent.",
                    listOf("fasses", "fais", "feras", "faisais"),
                    listOf("fasses", "fais", "feras", "faisais"),
                    0,
                    "'Il faut que'-ийн дараа Subjonctif ('que tu fasses') хэрэглэдэг.",
                    "'Il faut que' triggers Subjonctif -> 'que tu fasses'.",
                    uiLang
                )
            )
            "ru" -> listOf(
                q(
                    "pl_ru_1", ProficiencyLevel.A1,
                    "'Большое спасибо' ямар утгатай вэ?", "What does 'Большое спасибо' mean?",
                    "Большое спасибо!",
                    listOf("Маш их баярлалаа", "Уучлаарай", "Баяртай", "Өглөөний мэнд"),
                    listOf("Thank you very much", "Excuse me", "Goodbye", "Good morning"),
                    0,
                    "'Спасибо' гэдэг нь баярлалаа гэсэн үг.",
                    "'Большое спасибо' means 'Thank you very much'.",
                    uiLang
                ),
                q(
                    "pl_ru_2", ProficiencyLevel.A1,
                    "Байрлал асуусан хэллэг аль нь вэ?", "Translate this question:",
                    "Где находится станция?",
                    listOf("Буудал хаана байдаг вэ?", "Та хэдэн настай вэ?", "Энэ хэдэн рубль вэ?", "Цаг хэд вэ?"),
                    listOf("Where is the station located?", "How old are you?", "How much is this?", "What time is it?"),
                    0,
                    "'Где находится...' нь хаана байрладгийг асуудаг.",
                    "'Где находится...' asks 'Where is ... located?'.",
                    uiLang
                ),
                q(
                    "pl_ru_3", ProficiencyLevel.A2,
                    "Тохирох тийн ялгалыг сонгоно уу:", "Pick the correct case ending:",
                    "Я живу в ___ (Москва).",
                    listOf("Москве", "Москву", "Москвы", "Москвой"),
                    listOf("Москве", "Москву", "Москвы", "Москвой"),
                    0,
                    "Предложный падеж ('в чём / где?') дээр 'Москва' -> 'в Москве' болно.",
                    "Prepositional case after 'в' for location is 'в Москве'.",
                    uiLang
                ),
                q(
                    "pl_ru_4", ProficiencyLevel.B1,
                    "Дууссан үйлийг (совершенный вид) сонгоно уу:", "Choose the perfective verb for a single completed action:",
                    "Вчера я наконец ___ эту книгу до конца.",
                    listOf("прочитал", "читал", "читаю", "буду читать"),
                    listOf("прочитал", "читал", "читаю", "буду читать"),
                    0,
                    "'до конца' (дуустал нь) гэдэг тул төгссөн вид 'прочитал' зөв.",
                    "'прочитал' (perfective) indicates finishing the book completely.",
                    uiLang
                ),
                q(
                    "pl_ru_5", ProficiencyLevel.B2,
                    "Энэ зүйр үг ямар утгатай вэ?", "What does this expression mean?",
                    "Дело в шляпе!",
                    listOf("Бүх зүйл амжилттай бүтлээ", "Малгайгаа гээчихлээ", "Ажил удааширлаа", "Шийдвэр гаргахад хэцүү байна"),
                    listOf("It's in the bag / all set successfully", "Lost a hat", "Work got delayed", "Hard to decide"),
                    0,
                    "'Дело в шляпе' нь 'ажил бүтлээ, бүх юм ок' гэсэн орос хэлц юм.",
                    "'Дело в шляпе' idiomatically means 'It's in the bag / settled'.",
                    uiLang
                )
            )
            "es" -> listOf(
                q(
                    "pl_es_1", ProficiencyLevel.A1,
                    "'Muchas gracias' юу гэсэн үг вэ?", "What does 'Muchas gracias' mean?",
                    "Muchas gracias",
                    listOf("Маш их баярлалаа", "Сайн уу", "Уучлаарай", "Дараа уулзъя"),
                    listOf("Thank you very much", "Hello", "Excuse me", "See you later"),
                    0,
                    "'Gracias' нь талархлын үг.",
                    "'Muchas gracias' means 'Thank you very much'.",
                    uiLang
                ),
                q(
                    "pl_es_2", ProficiencyLevel.A2,
                    "'ser' ба 'estar' ялгаанаас зөвийг сонгоно уу:", "Pick between 'ser' and 'estar':",
                    "Madrid ___ en España.",
                    listOf("está", "es", "son", "tiene"),
                    listOf("está", "es", "son", "tiene"),
                    0,
                    "Газар зүйн байрлалыг заахад үргэлж 'estar' (está) хэрэглэнэ.",
                    "Geographic location always uses 'estar' -> 'Madrid está en España'.",
                    uiLang
                ),
                q(
                    "pl_es_3", ProficiencyLevel.A2,
                    "Хүсэлт эсвэл захиалгын хэллэг аль нь вэ?", "Translate:",
                    "¿Cuánto cuesta esto?",
                    listOf("Энэ ямар үнэтэй вэ?", "Та хаанаас ирсэн бэ?", "Ус өгөөч", "Цаг хэд вэ?"),
                    listOf("How much does this cost?", "Where are you from?", "Water please", "What time is it?"),
                    0,
                    "'¿Cuánto cuesta...?' нь үнэ асуух үндсэн хэлбэр.",
                    "'¿Cuánto cuesta?' asks 'How much does it cost?'.",
                    uiLang
                ),
                q(
                    "pl_es_4", ProficiencyLevel.B1,
                    "'por' ба 'para'-гаас тохирохыг сонгоно уу:", "Choose 'por' or 'para':",
                    "Estudio español ___ viajar por Sudamérica.",
                    listOf("para", "por", "con", "sin"),
                    listOf("para", "por", "con", "sin"),
                    0,
                    "Зорилго ('...ын тулд') илэрхийлэхэд 'para + үйл үг' ашиглана.",
                    "'para + infinitive' expresses purpose ('in order to travel').",
                    uiLang
                ),
                q(
                    "pl_es_5", ProficiencyLevel.B2,
                    "Subjuntivo хэлбэрийг сонгоно уу:", "Select the Subjuntivo verb:",
                    "Espero que ___ un buen viaje.",
                    listOf("tengas", "tienes", "tendrás", "tenías"),
                    listOf("tengas", "tienes", "tendrás", "tenías"),
                    0,
                    "'Espero que' гэх мэт хүсэл найдварын дараа Subjuntivo ('tengas') ордог.",
                    "'Espero que...' requires the subjunctive -> 'tengas'.",
                    uiLang
                )
            )
            "tr" -> listOf(
                q(
                    "pl_tr_1", ProficiencyLevel.A1,
                    "'Teşekkür ederim' ямар утгатай вэ?", "What does 'Teşekkür ederim' mean?",
                    "Teşekkür ederim",
                    listOf("Баярлалаа", "Уучлаарай", "Баяртай", "Сайн байна уу"),
                    listOf("Thank you", "I'm sorry", "Goodbye", "Hello"),
                    0,
                    "'Teşekkür ederim' нь талархал илэрхийлнэ.",
                    "'Teşekkür ederim' means 'Thank you'.",
                    uiLang
                ),
                q(
                    "pl_tr_2", ProficiencyLevel.A1,
                    "Өгүүлбэрийн утга аль нь вэ?", "Translate:",
                    "Bu ne kadar?",
                    listOf("Энэ хэд вэ?", "Хаана байдаг вэ?", "Таны нэр хэн бэ?", "Сайн яваарай"),
                    listOf("How much is this?", "Where is it?", "What's your name?", "Safe travels"),
                    0,
                    "'Ne kadar?' нь хэд вэ / ямар үнэтэй вэ гэж асуудаг.",
                    "'Ne kadar?' asks 'How much?'.",
                    uiLang
                ),
                q(
                    "pl_tr_3", ProficiencyLevel.A2,
                    "Эгшгийн зохицолд нийцэх нөхцөл аль нь вэ?", "Choose the vowel-harmony suffix ('in Istanbul'):",
                    "İstanbul'___ yaşıyorum.",
                    listOf("da", "de", "ta", "te"),
                    listOf("da", "de", "ta", "te"),
                    0,
                    "'u' арын эгшгийн дараа '-da' (İstanbul'da) залгана.",
                    "Back vowel 'u' pairs with '-da' -> İstanbul'da.",
                    uiLang
                ),
                q(
                    "pl_tr_4", ProficiencyLevel.B1,
                    "Ярианы чадварыг илэрхийлэх '-ebilmek' хэлбэр аль нь вэ?", "Pick the form meaning 'can / am able to speak':",
                    "Biraz Türkçe konuş___.",
                    listOf("abiliyorum", "uyorum", "madım", "acaksın"),
                    listOf("abiliyorum", "uyorum", "madım", "acaksın"),
                    0,
                    "'-abil/-ebil' дагавар нь чадамж ('чадаж байна') илэрхийлнэ.",
                    "'-abiliyorum' adds 'can / am able to'.",
                    uiLang
                ),
                q(
                    "pl_tr_5", ProficiencyLevel.B2,
                    "'-miş' цагийн онцгой утга юу вэ?", "What nuance does '-miş' carry here?",
                    "Dün çok kar yağmış.",
                    listOf("Өөрөө хараагүй, хүнээс сонссон буюу дараа нь мэдсэн мэдээ", "Маргааш заавал орох төлөвлөгөө", "Үргэлж давтагддаг зуршил", "Хүсэл мөрөөдөл"),
                    listOf("Reported/inferred past (heard about or noticed afterwards)", "Scheduled future", "Habitual present", "Wish/desire"),
                    0,
                    "Түрк хэлний '-miş' нь 'орсон гэнэ / орчихсон байна' гэсэн дам мэдээллийн өнгөтэй.",
                    "The Turkish '-mış/-miş' evidential past conveys hearsay or inference.",
                    uiLang
                )
            )
            else -> emptyList()
        }

    private fun buildFromStarterFlashcards(
        language: TargetLanguage,
        cards: List<com.example.model.FlashcardItem>,
        uiLang: AppUiLanguage
    ): List<PlacementQuestion> {
        val sample = cards.take(4)
        val langName = if (uiLang == AppUiLanguage.EN) language.nativeName.ifBlank { language.nameMn } else language.nameMn
        val list = sample.mapIndexed { idx, card ->
            val distractors = cards
                .filter { it.id != card.id }
                .map { it.meaningMn }
                .distinct()
                .take(3)
            val options = (listOf(card.meaningMn) + distractors).distinct().shuffled()
            val level = when (idx) {
                0, 1 -> ProficiencyLevel.A1
                2 -> ProficiencyLevel.A2
                else -> ProficiencyLevel.B1
            }
            PlacementQuestion(
                id = "pl_starter_${language.code}_$idx",
                targetLevel = level,
                prompt = if (uiLang == AppUiLanguage.EN) {
                    "What does this $langName expression mean?"
                } else {
                    "$langName хэлний энэ хэллэгийн утга аль нь вэ?"
                },
                targetSnippet = "${card.targetWord} (${card.transliteration})",
                options = options,
                correctAnswer = card.meaningMn,
                explanation = if (uiLang == AppUiLanguage.EN) {
                    "Example: ${card.exampleTarget} — ${card.exampleMn}"
                } else {
                    "Жишээ: ${card.exampleTarget} — ${card.exampleMn}"
                }
            )
        }
        return list + buildAdaptiveCheck(language, uiLang).last()
    }

    private fun buildAdaptiveCheck(
        language: TargetLanguage,
        uiLang: AppUiLanguage
    ): List<PlacementQuestion> {
        val name = if (uiLang == AppUiLanguage.EN) language.nativeName.ifBlank { language.nameMn } else language.nameMn
        return listOf(
            q(
                "pl_gen_${language.code}_1", ProficiencyLevel.A1,
                "$name-ийн цагаан толгой болон суурь дуудлагатай хэр танил вэ?",
                "How familiar are you with the script & sounds of $name?",
                "${language.flagEmoji} $name",
                listOf("Би анх удаа сурч эхэлж байна", "Үндсэн үсэг, дуудлагыг гадарлана", "Амархан уншиж, дуудаж чадна", "Төрөлх түвшинд чөлөөтэй уншдаг"),
                listOf("Brand new to it", "Know a few letters/sounds", "Can read basic words", "Read fluently"),
                2,
                "Асуулт бүр таны одоогийн түвшинг нарийн тодорхойлоход тусална.",
                "Each answer helps tailor your starting point.",
                uiLang,
                shuffleOptions = false
            ),
            q(
                "pl_gen_${language.code}_2", ProficiencyLevel.A1,
                "Та $name дээр мэндлэх, талархах, зам асуух чадвартай юу?",
                "Can you greet people, say thanks, and ask simple directions in $name?",
                "A1 • Core Phrases",
                listOf("Үгүй ээ, дөнгөж эхэлж байна", "Тийм, 5-10 суурь үг мэднэ", "Тийм, өдөр тутмын мэндчилгээг сайн мэднэ", "Бүрэн чөлөөтэй ашигладаг"),
                listOf("Not yet, just starting", "Only a handful of words", "Yes, comfortable with daily basics", "Yes, completely effortlessly"),
                2,
                "Суурь үг хэллэгээ бататгаад шууд дадлага руу орж болно.",
                "Daily greetings form the A1-A2 foundation.",
                uiLang,
                shuffleOptions = false
            ),
            q(
                "pl_gen_${language.code}_3", ProficiencyLevel.A2,
                "Кафе эсвэл дэлгүүрт өгүүлбэрээр захиалга өгч чадах уу?",
                "Can you order food or shop using full sentences in $name?",
                "A2 • Everyday Situations",
                listOf("Огт чадахгүй", "Ганц нэг үгээр ойлгуулна", "Богино өгүүлбэрээр захиалж чадна", "Ямар ч нөхцөлд чөлөөтэй ярилцана"),
                listOf("Not yet", "Only single words", "Yes, with simple short sentences", "Fluently in any setting"),
                2,
                "Өдөр тутмын энгийн харилцаа нь A2 түвшний гол шалгуур юм.",
                "Ordering and shopping in full phrases marks Elementary (A2).",
                uiLang,
                shuffleOptions = false
            ),
            q(
                "pl_gen_${language.code}_4", ProficiencyLevel.B1,
                "Өнгөрсөн, одоо, ирээдүй цагаар богино түүх ярьж чадах уу?",
                "Can you describe past experiences and future plans in $name?",
                "B1 • Grammar & Stories",
                listOf("Үгүй, цагийн хувиргал мэдэхгүй", "Зөвхөн одоо цагаар л ярьдаг", "Тийм, гол санаагаа ойлгомжтой илэрхийлдэг", "Нарийн дүрмээр уран ярьдаг"),
                listOf("No, haven't learned tenses", "Only present tense", "Yes, I can share stories clearly", "Yes, with rich nuance"),
                2,
                "Өнгөрсөн ба ирээдүй цагийг чөлөөтэй ашиглах нь B1 дунд шат юм.",
                "Handling tenses comfortably corresponds to Intermediate (B1).",
                uiLang,
                shuffleOptions = false
            ),
            q(
                "pl_gen_${language.code}_5", ProficiencyLevel.B2,
                "Та $name хэлээр мэдээ унших эсвэл чөлөөт яриа өрнүүлэх үү?",
                "Can you follow news articles or hold extended debates in $name?",
                "B2 • Fluency",
                listOf("Хараахан чадахгүй", "Маш удаан уншвал ойлгоно", "Ихэнх санааг ойлгож ярилцаж чадна", "Чөлөөтэй уншиж, мэтгэлцдэг"),
                listOf("Not yet", "Only very slowly with help", "Yes, I follow most topics well", "Fluently and naturally"),
                2,
                "Таны хариултад тулгуурлан хамгийн тохиромжтой шатыг санал болголоо.",
                "Your assessment calibrates the best starting point for your studies.",
                uiLang,
                shuffleOptions = false
            )
        )
    }
}
