package com.example.data

import com.example.model.ExerciseType
import com.example.model.LessonExercise
import com.example.model.LessonModule

internal object CurriculumLessonsPart2 {
    val lessons: List<LessonModule> = listOf(
        // ==================== CHINESE (ZH) ====================
        LessonModule(
            id = "zh_greetings",
            languageCode = "zh",
            order = 1,
            titleMn = "Мэндчилгээ ба Тон",
            subtitleMn = "Ни хао ба үндсэн танилцуулга",
            xpReward = 25,
            culturalTipMn = "Хятад хэл нь 4 үндсэн өнгө (тон)-тэй. Ижил авиа ч өнгөнөөсөө хамаарч өөр утга илэрхийлдэг.",
            exercises = listOf(
                LessonExercise(
                    id = "zh_g_1",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    promptMn = "'你好' гэж ямар утгатай вэ?",
                    targetText = "你好",
                    transliteration = "Nǐ hǎo (Ни хао)",
                    grammarNoteMn = "Хамгийн энгийн бөгөөд түгээмэл 'Сайн байна уу?' мэндчилгээ.",
                    options = listOf("Сайн байна уу?", "Баяртай", "Баярлалаа", "Уучлаарай"),
                    correctAnswer = "Сайн байна уу?"
                ),
                LessonExercise(
                    id = "zh_g_2",
                    type = ExerciseType.LISTEN_CHOICE,
                    promptMn = "Дуудлагыг сонсоод зөв утгыг олно уу:",
                    targetText = "谢谢",
                    transliteration = "Xièxie (Шиэ шиэ)",
                    options = listOf("Баярлалаа", "Зүгээр дээ", "Өглөөний мэнд", "Сайн яваарай"),
                    correctAnswer = "Баярлалаа"
                ),
                LessonExercise(
                    id = "zh_g_3",
                    type = ExerciseType.SENTENCE_BUILD,
                    promptMn = "\"Би Монголоос ирсэн\" (我 是 蒙古人) өгүүлбэрийг угсарна уу:",
                    targetText = "我 是 蒙古人",
                    transliteration = "Wǒ shì Ménggǔrén (Во ши Монгүрэнь)",
                    wordBank = listOf("是", "我", "蒙古人", "中国人"),
                    correctAnswer = "我 是 蒙古人"
                ),
                LessonExercise(
                    id = "zh_g_4",
                    type = ExerciseType.SPEAK_CHECK,
                    promptMn = "'Сайн байна уу' гэж хятадаар дуудна уу:",
                    targetText = "你好",
                    transliteration = "Nǐ hǎo (Ни хао)",
                    correctAnswer = "你好",
                    expectedSpeechText = "你好"
                )
            )
        ),
        LessonModule(
            id = "zh_numbers",
            languageCode = "zh",
            order = 2,
            titleMn = "Хятад Тоо ба Цаг",
            subtitleMn = "Нэгээс арав хүртэл ба өнөөдөр/маргааш",
            xpReward = 25,
            culturalTipMn = "Хятадад 8 (bā / ба) нь хөгжин цэцэглэхийн бэлгэдэл тул их азтай тоонд тооцогддог.",
            exercises = listOf(
                LessonExercise(
                    id = "zh_n_1",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    promptMn = "'今天' гэж ямар утгатай үг вэ?",
                    targetText = "今天",
                    transliteration = "Jīntiān (Жинь тянь)",
                    options = listOf("Өнөөдөр", "Маргааш", "Өчигдөр", "Долоо хоног"),
                    correctAnswer = "Өнөөдөр"
                ),
                LessonExercise(
                    id = "zh_n_2",
                    type = ExerciseType.LISTEN_CHOICE,
                    promptMn = "Дуудлагыг сонсоод зөв өгүүлбэрийг сонгоно уу:",
                    targetText = "明天见",
                    transliteration = "Míngtiān jiàn (Мин тянь жянь)",
                    options = listOf("明天见", "再见", "早上好", "现在几点"),
                    correctAnswer = "明天见"
                ),
                LessonExercise(
                    id = "zh_n_3",
                    type = ExerciseType.SENTENCE_BUILD,
                    promptMn = "\"Одоо хэдэн цаг болж байна?\" (现在 几 点) өгүүлбэрийг бүтээнэ үү:",
                    targetText = "现在 几 点",
                    transliteration = "Xiànzài jǐ diǎn (Шяньзай жи дянь)",
                    wordBank = listOf("几", "现在", "点", "明天"),
                    correctAnswer = "现在 几 点"
                ),
                LessonExercise(
                    id = "zh_n_4",
                    type = ExerciseType.SPEAK_CHECK,
                    promptMn = "'Баяртай' гэж хэлж шалгана уу:",
                    targetText = "再见",
                    transliteration = "Zàijiàn (Зай жянь)",
                    correctAnswer = "再见",
                    expectedSpeechText = "再见"
                )
            )
        ),
        LessonModule(
            id = "zh_food",
            languageCode = "zh",
            order = 3,
            titleMn = "Цай ба Хоолны газар",
            subtitleMn = "Уух зүйл, хоол захиалах ба амт магтах",
            xpReward = 30,
            culturalTipMn = "Хятадад хоолны газарт халуун ус эсвэл цай үнэгүй авчрах нь элбэг байдаг.",
            exercises = listOf(
                LessonExercise(
                    id = "zh_f_1",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    promptMn = "'很好吃' ямар утгатай вэ?",
                    targetText = "很好吃",
                    transliteration = "Hěn hǎochī (Хэнь хаочы)",
                    options = listOf("Маш амттай", "Маш халуун", "Маш үнэтэй", "Маш их"),
                    correctAnswer = "Маш амттай"
                ),
                LessonExercise(
                    id = "zh_f_2",
                    type = ExerciseType.LISTEN_CHOICE,
                    promptMn = "Дуудлагыг сонсоод утгыг олно уу:",
                    targetText = "我要一杯茶",
                    transliteration = "Wǒ yào yī bēi chá (Во яо и бэй ча)",
                    options = listOf("Би нэг аяга цай авъя", "Би хоол идье", "Тооцоогоо хийе", "Цэс үзье"),
                    correctAnswer = "Би нэг аяга цай авъя"
                ),
                LessonExercise(
                    id = "zh_f_3",
                    type = ExerciseType.SENTENCE_BUILD,
                    promptMn = "\"Би ус уумаар байна\" (我 想 喝 水) өгүүлбэрийг угсарна уу:",
                    targetText = "我 想 喝 水",
                    transliteration = "Wǒ xiǎng hē shuǐ (Во шян хө шүй)",
                    wordBank = listOf("喝", "我", "水", "想", "茶"),
                    correctAnswer = "我 想 喝 水"
                ),
                LessonExercise(
                    id = "zh_f_4",
                    type = ExerciseType.SPEAK_CHECK,
                    promptMn = "'Маш амттай' гэж хэлж үзээрэй:",
                    targetText = "很好吃",
                    transliteration = "Hěn hǎochī (Хэнь хаочы)",
                    correctAnswer = "很好吃",
                    expectedSpeechText = "很好吃"
                )
            )
        ),
        LessonModule(
            id = "zh_travel",
            languageCode = "zh",
            order = 4,
            titleMn = "Аялал ба Худалдаа",
            subtitleMn = "Үнэ асуух ба газар олох",
            xpReward = 35,
            culturalTipMn = "Дэлгүүр, захад юмны үнэ асуухдаа '多少钱 (Дуошао чянь)' гэж асууна.",
            exercises = listOf(
                LessonExercise(
                    id = "zh_t_1",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    promptMn = "'多少钱？' гэж юу гэж асуудаг вэ?",
                    targetText = "多少钱？",
                    transliteration = "Duōshao qián? (Дуошао чянь?)",
                    options = listOf("Хэдэн төгрөг/юань вэ?", "Хаана байдаг вэ?", "Ямар нэртэй вэ?", "Хэзээ нээх вэ?"),
                    correctAnswer = "Хэдэн төгрөг/юань вэ?"
                ),
                LessonExercise(
                    id = "zh_t_2",
                    type = ExerciseType.SENTENCE_BUILD,
                    promptMn = "\"Уучлаарай, зочид буудал хаана вэ?\" өгүүлбэрийг угсарна уу:",
                    targetText = "请问 酒店 在 哪里",
                    transliteration = "Qǐngwèn jiǔdiàn zài nǎlǐ (Чинвэнь жюдянь зай нали)",
                    wordBank = listOf("酒店", "请问", "哪里", "在"),
                    correctAnswer = "请问 酒店 在 哪里"
                ),
                LessonExercise(
                    id = "zh_t_3",
                    type = ExerciseType.LISTEN_CHOICE,
                    promptMn = "Дуудлагыг сонсоод утгыг олно уу:",
                    targetText = "我不懂",
                    transliteration = "Wǒ bù dǒng (Во бү дүн)",
                    options = listOf("Би ойлгохгүй байна", "Би мэднэ", "Надад туслаач", "Баярлалаа"),
                    correctAnswer = "Би ойлгохгүй байна"
                ),
                LessonExercise(
                    id = "zh_t_4",
                    type = ExerciseType.SPEAK_CHECK,
                    promptMn = "'Уучлаарай / Асууя' гэдгийг дуудна уу:",
                    targetText = "请问",
                    transliteration = "Qǐngwèn (Чинвэнь)",
                    correctAnswer = "请问",
                    expectedSpeechText = "请问"
                )
            )
        ),

        // ==================== GERMAN (DE) ====================
        LessonModule(
            id = "de_greetings",
            languageCode = "de",
            order = 1,
            titleMn = "Герман Мэндчилгээ",
            subtitleMn = "Гутен Таг, Данке ба анхны танилцуулга",
            xpReward = 25,
            culturalTipMn = "Герман хэлэнд бүх нэр үг том үсгээр эхэлдэг (жишээ нь Name, Buch, Wasser)!",
            exercises = listOf(
                LessonExercise(
                    id = "de_g_1",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    promptMn = "'Guten Morgen!' гэж ямар утгатай вэ?",
                    targetText = "Guten Morgen!",
                    transliteration = "Гүтэн Моргэн",
                    options = listOf("Өглөөний мэнд!", "Шөнийн мэнд!", "Баяртай!", "Талархаж байна!"),
                    correctAnswer = "Өглөөний мэнд!"
                ),
                LessonExercise(
                    id = "de_g_2",
                    type = ExerciseType.LISTEN_CHOICE,
                    promptMn = "Сонсоод зөв утгыг олно уу:",
                    targetText = "Vielen Dank",
                    transliteration = "Фийлэн Данк",
                    options = listOf("Маш их баярлалаа", "Уучлаарай", "Сайн байна уу", "Хэр байна даа"),
                    correctAnswer = "Маш их баярлалаа"
                ),
                LessonExercise(
                    id = "de_g_3",
                    type = ExerciseType.SENTENCE_BUILD,
                    promptMn = "\"Намайг Сараа гэдэг\" өгүүлбэрийг бүтээнэ үү:",
                    targetText = "Ich heiße Saraa",
                    transliteration = "Ихь хайсэ Сараа",
                    grammarNoteMn = "'ß' үсгийг 'сс' гэж уншина.",
                    wordBank = listOf("heiße", "Ich", "Saraa", "bin"),
                    correctAnswer = "Ich heiße Saraa"
                ),
                LessonExercise(
                    id = "de_g_4",
                    type = ExerciseType.SPEAK_CHECK,
                    promptMn = "'Өдрийн мэнд' гэж германаар хэлнэ үү:",
                    targetText = "Guten Tag",
                    transliteration = "Гүтэн Таг",
                    correctAnswer = "Guten Tag",
                    expectedSpeechText = "Guten Tag"
                )
            )
        ),
        LessonModule(
            id = "de_numbers",
            languageCode = "de",
            order = 2,
            titleMn = "Тоо ба Өдөр",
            subtitleMn = "Герман тоо ба цаг асуух",
            xpReward = 25,
            culturalTipMn = "Германчууд цагийг ихэвчлэн маш нарийн баримталдаг бөгөөд 'Wie spät ist es?' гэж цаг асуудаг.",
            exercises = listOf(
                LessonExercise(
                    id = "de_n_1",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    promptMn = "'Heute' гэдэг нь ямар үг вэ?",
                    targetText = "Heute",
                    transliteration = "Хойтэ",
                    options = listOf("Өнөөдөр", "Маргааш", "Өчигдөр", "Долоо хоног"),
                    correctAnswer = "Өнөөдөр"
                ),
                LessonExercise(
                    id = "de_n_2",
                    type = ExerciseType.LISTEN_CHOICE,
                    promptMn = "Дуудлагыг сонсоод зөв өгүүлбэрийг сонгоно уу:",
                    targetText = "Bis morgen",
                    transliteration = "Бис моргэн",
                    options = listOf("Bis morgen", "Guten Abend", "Alles gut", "Auf Wiedersehen"),
                    correctAnswer = "Bis morgen"
                ),
                LessonExercise(
                    id = "de_n_3",
                    type = ExerciseType.SENTENCE_BUILD,
                    promptMn = "\"Одоо хэдэн цаг вэ?\" асуултыг угсарна уу:",
                    targetText = "Wie spät ist es",
                    transliteration = "Ви шпэйт ист эс",
                    wordBank = listOf("ist", "Wie", "es", "spät", "gut"),
                    correctAnswer = "Wie spät ist es"
                ),
                LessonExercise(
                    id = "de_n_4",
                    type = ExerciseType.SPEAK_CHECK,
                    promptMn = "'Баяртай' гэж хэлнэ үү:",
                    targetText = "Auf Wiedersehen",
                    transliteration = "Ауф Вийдерзээн",
                    correctAnswer = "Auf Wiedersehen",
                    expectedSpeechText = "Auf Wiedersehen"
                )
            )
        ),
        LessonModule(
            id = "de_food",
            languageCode = "de",
            order = 3,
            titleMn = "Талх ба Кафе",
            subtitleMn = "Берлиний кафе, зоогийн газарт захиалга өгөх",
            xpReward = 30,
            culturalTipMn = "Германд хоол идэхийн өмнө бие биедээ 'Guten Appetit!' (Сайхан хооллоорой) гэж ерөөдөг.",
            exercises = listOf(
                LessonExercise(
                    id = "de_f_1",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    promptMn = "'Die Rechnung, bitte' гэж юу гэсэн үг вэ?",
                    targetText = "Die Rechnung, bitte",
                    transliteration = "Ди Рэхьнунг, биттэ",
                    options = listOf("Тооцоогоо өгөөч", "Цэс авъя", "Ус өгөөч", "Амттай байна"),
                    correctAnswer = "Тооцоогоо өгөөч"
                ),
                LessonExercise(
                    id = "de_f_2",
                    type = ExerciseType.LISTEN_CHOICE,
                    promptMn = "Сонсоод зөв утгыг олно уу:",
                    targetText = "Ein Wasser, bitte",
                    transliteration = "Айн Вассер, биттэ",
                    options = listOf("Ус өгөөч", "Аяга цай авъя", "Талх өгөөч", "Баярлалаа"),
                    correctAnswer = "Ус өгөөч"
                ),
                LessonExercise(
                    id = "de_f_3",
                    type = ExerciseType.SENTENCE_BUILD,
                    promptMn = "\"Хоол маш амттай байна\" өгүүлбэрийг бүтээнэ үү:",
                    targetText = "Das Essen ist lecker",
                    transliteration = "Дас Эссэн ист лэккер",
                    wordBank = listOf("ist", "Das", "lecker", "Essen"),
                    correctAnswer = "Das Essen ist lecker"
                ),
                LessonExercise(
                    id = "de_f_4",
                    type = ExerciseType.SPEAK_CHECK,
                    promptMn = "'Баярлалаа, гуйя' буюу 'Нэг кофе, гуйя' гэж дуудаарай:",
                    targetText = "Einen Kaffee bitte",
                    transliteration = "Айнэн Каффэ биттэ",
                    correctAnswer = "Einen Kaffee bitte",
                    expectedSpeechText = "Einen Kaffee bitte"
                )
            )
        ),
        LessonModule(
            id = "de_travel",
            languageCode = "de",
            order = 4,
            titleMn = "Хот ба Тээвэр",
            subtitleMn = "Галт тэрэг, зам асуух ба тусламж хүсэх",
            xpReward = 35,
            culturalTipMn = "Танихгүй хүнээс асуухдаа 'Entschuldigung' (Уучлаарай) гэж эхлэх нь зөв соёл юм.",
            exercises = listOf(
                LessonExercise(
                    id = "de_t_1",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    promptMn = "'Wo ist der Bahnhof?' ямар утгатай вэ?",
                    targetText = "Wo ist der Bahnhof?",
                    transliteration = "Во ист дэр Банхоф?",
                    options = listOf("Галт тэрэгний буудал хаана вэ?", "Зочид буудал хаана вэ?", "Тасалбар хэд вэ?", "Хот ойрхон уу?"),
                    correctAnswer = "Галт тэрэгний буудал хаана вэ?"
                ),
                LessonExercise(
                    id = "de_t_2",
                    type = ExerciseType.SENTENCE_BUILD,
                    promptMn = "\"Уучлаарай, надад туслаач\" өгүүлбэрийг угсарна уу:",
                    targetText = "Entschuldigung helfen Sie mir",
                    transliteration = "Энтшульдигунг хэлфэн Зи мир",
                    wordBank = listOf("Sie", "Entschuldigung", "mir", "helfen"),
                    correctAnswer = "Entschuldigung helfen Sie mir"
                ),
                LessonExercise(
                    id = "de_t_3",
                    type = ExerciseType.LISTEN_CHOICE,
                    promptMn = "Дуудлагыг сонсоод зөв өгүүлбэрийг олно уу:",
                    targetText = "Gehen Sie geradeaus",
                    transliteration = "Гээн Зи гэрадэаус",
                    options = listOf("Gehen Sie geradeaus", "Nach links bitte", "Nach rechts bitte", "Ich brauche Hilfe"),
                    correctAnswer = "Gehen Sie geradeaus"
                ),
                LessonExercise(
                    id = "de_t_4",
                    type = ExerciseType.SPEAK_CHECK,
                    promptMn = "'Уучлаарай' гэж хэлж үзээрэй:",
                    targetText = "Entschuldigung",
                    transliteration = "Энтшульдигунг",
                    correctAnswer = "Entschuldigung",
                    expectedSpeechText = "Entschuldigung"
                )
            )
        ),

        // ==================== FRENCH (FR) ====================
        LessonModule(
            id = "fr_greetings",
            languageCode = "fr",
            order = 1,
            titleMn = "Франц Мэндчилгээ",
            subtitleMn = "Бонжур, Мерси ба эелдэг танилцуулга",
            xpReward = 25,
            culturalTipMn = "Францад дэлгүүр, кафе руу орохдоо заавал 'Bonjour' гэж мэндэлж байж яриагаа эхлүүлдэг уламжлалтай.",
            exercises = listOf(
                LessonExercise(
                    id = "fr_g_1",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    promptMn = "'Bonjour !' ямар утгатай вэ?",
                    targetText = "Bonjour !",
                    transliteration = "Бонжүр",
                    options = listOf("Сайн байна уу? / Өдрийн мэнд!", "Баяртай!", "Баярлалаа!", "Уучлаарай!"),
                    correctAnswer = "Сайн байна уу? / Өдрийн мэнд!"
                ),
                LessonExercise(
                    id = "fr_g_2",
                    type = ExerciseType.LISTEN_CHOICE,
                    promptMn = "Сонсоод зөв утгыг олно уу:",
                    targetText = "Merci beaucoup",
                    transliteration = "Мэрси бокүү",
                    options = listOf("Маш их баярлалаа", "Сайн яваарай", "Танилцсанд таатай байна", "Зүгээр дээ"),
                    correctAnswer = "Маш их баярлалаа"
                ),
                LessonExercise(
                    id = "fr_g_3",
                    type = ExerciseType.SENTENCE_BUILD,
                    promptMn = "\"Намайг Бат гэдэг\" өгүүлбэрийг угсарна уу:",
                    targetText = "Je m'appelle Bat",
                    transliteration = "Жө мапэл Бат",
                    wordBank = listOf("m'appelle", "Je", "Bat", "suis"),
                    correctAnswer = "Je m'appelle Bat"
                ),
                LessonExercise(
                    id = "fr_g_4",
                    type = ExerciseType.SPEAK_CHECK,
                    promptMn = "'Тантай танилцахад таатай байна' гэж дуудна уу:",
                    targetText = "Enchanté",
                    transliteration = "Оншантэ",
                    correctAnswer = "Enchanté",
                    expectedSpeechText = "Enchanté"
                )
            )
        ),
        LessonModule(
            id = "fr_numbers",
            languageCode = "fr",
            order = 2,
            titleMn = "Тоо ба Өдрийн цаг",
            subtitleMn = "Тоо тоолох ба өдөр тутмын хугацаа",
            xpReward = 25,
            culturalTipMn = "Франц хэлэнд үгийн төгсгөлийн ихэнх гийгүүлэгчийг уншдаггүй (жишээ нь 'trois' -> тхуа).",
            exercises = listOf(
                LessonExercise(
                    id = "fr_n_1",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    promptMn = "'Aujourd'hui' гэж ямар үг вэ?",
                    targetText = "Aujourd'hui",
                    transliteration = "Ожүрдүи",
                    options = listOf("Өнөөдөр", "Маргааш", "Өчигдөр", "Орой"),
                    correctAnswer = "Өнөөдөр"
                ),
                LessonExercise(
                    id = "fr_n_2",
                    type = ExerciseType.LISTEN_CHOICE,
                    promptMn = "Дуудлагыг сонсоод зөв өгүүлбэрийг олно уу:",
                    targetText = "À demain",
                    transliteration = "А дөмэн",
                    options = listOf("À demain", "Bonne nuit", "Bonjour", "Au revoir"),
                    correctAnswer = "À demain"
                ),
                LessonExercise(
                    id = "fr_n_3",
                    type = ExerciseType.SENTENCE_BUILD,
                    promptMn = "\"Одоо хэдэн цаг вэ?\" асуултыг бүтээнэ үү:",
                    targetText = "Quelle heure est-il",
                    transliteration = "Кэл өр эт-ил",
                    wordBank = listOf("heure", "Quelle", "est-il", "jour"),
                    correctAnswer = "Quelle heure est-il"
                ),
                LessonExercise(
                    id = "fr_n_4",
                    type = ExerciseType.SPEAK_CHECK,
                    promptMn = "'Баяртай' гэж дуудна уу:",
                    targetText = "Au revoir",
                    transliteration = "О рөвуар",
                    correctAnswer = "Au revoir",
                    expectedSpeechText = "Au revoir"
                )
            )
        ),
        LessonModule(
            id = "fr_food",
            languageCode = "fr",
            order = 3,
            titleMn = "Парисын Кафе ба Талх",
            subtitleMn = "Круассан, кофе захиалах ба талархах",
            xpReward = 30,
            culturalTipMn = "Захиалгын төгсгөлд заавал 's'il vous plaît' (гуйя / таалан соёрхоно уу) нэмээрэй.",
            exercises = listOf(
                LessonExercise(
                    id = "fr_f_1",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    promptMn = "'L'addition, s'il vous plaît' ямар утгатай вэ?",
                    targetText = "L'addition, s'il vous plaît",
                    transliteration = "Ладисион, сил вү плэ",
                    options = listOf("Тооцоогоо өгөөч", "Ус авъя", "Цэс өгөөч", "Маш амттай"),
                    correctAnswer = "Тооцоогоо өгөөч"
                ),
                LessonExercise(
                    id = "fr_f_2",
                    type = ExerciseType.LISTEN_CHOICE,
                    promptMn = "Дуудлагыг сонсоод зөв утгыг олно уу:",
                    targetText = "Un café, s'il vous plaît",
                    transliteration = "Ан кафэ, сил вү плэ",
                    options = listOf("Нэг кофе өгөөч", "Нэг аяга цай өгөөч", "Талх авъя", "Маш амттай байна"),
                    correctAnswer = "Нэг кофе өгөөч"
                ),
                LessonExercise(
                    id = "fr_f_3",
                    type = ExerciseType.SENTENCE_BUILD,
                    promptMn = "\"Энэ маш амттай\" өгүүлбэрийг бүтээнэ үү:",
                    targetText = "C'est très délicieux",
                    transliteration = "Сэ трэ дэлисиө",
                    wordBank = listOf("très", "C'est", "délicieux", "bon"),
                    correctAnswer = "C'est très délicieux"
                ),
                LessonExercise(
                    id = "fr_f_4",
                    type = ExerciseType.SPEAK_CHECK,
                    promptMn = "'Сайхан хооллоорой' гэж дуудна уу:",
                    targetText = "Bon appétit",
                    transliteration = "Бон апэти",
                    correctAnswer = "Bon appétit",
                    expectedSpeechText = "Bon appétit"
                )
            )
        ),
        LessonModule(
            id = "fr_travel",
            languageCode = "fr",
            order = 4,
            titleMn = "Парис ба Аялал",
            subtitleMn = "Музей, буудал, чиглэл асуух",
            xpReward = 35,
            culturalTipMn = "'Excusez-moi' гэж эелдэг уучлал гуйн хэн нэгнээс зам асууж болно.",
            exercises = listOf(
                LessonExercise(
                    id = "fr_t_1",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    promptMn = "'Où est le métro ?' ямар утгатай вэ?",
                    targetText = "Où est le métro ?",
                    transliteration = "Ү э лө мэтро?",
                    options = listOf("Метро хаана вэ?", "Тасалбар хэд вэ?", "Хот руу хэр хол вэ?", "Хэзээ явах вэ?"),
                    correctAnswer = "Метро хаана вэ?"
                ),
                LessonExercise(
                    id = "fr_t_2",
                    type = ExerciseType.SENTENCE_BUILD,
                    promptMn = "\"Уучлаарай, надад туслаач\" өгүүлбэрийг угсарна уу:",
                    targetText = "Excusez-moi aidez-moi s'il vous plaît",
                    transliteration = "Икскюзэ-муа эдэ-муа сил вү плэ",
                    wordBank = listOf("aidez-moi", "Excusez-moi", "plaît", "s'il vous"),
                    correctAnswer = "Excusez-moi aidez-moi s'il vous plaît"
                ),
                LessonExercise(
                    id = "fr_t_3",
                    type = ExerciseType.LISTEN_CHOICE,
                    promptMn = "Дуудлагыг сонсоод зөв өгүүлбэрийг сонгоно уу:",
                    targetText = "Allez tout droit",
                    transliteration = "Алэ тү друа",
                    options = listOf("Allez tout droit", "Tournez à gauche", "Tournez à droite", "Arrêtez ici"),
                    correctAnswer = "Allez tout droit"
                ),
                LessonExercise(
                    id = "fr_t_4",
                    type = ExerciseType.SPEAK_CHECK,
                    promptMn = "'Уучлаарай' гэж дуудна уу:",
                    targetText = "Excusez-moi",
                    transliteration = "Икскюзэ-муа",
                    correctAnswer = "Excusez-moi",
                    expectedSpeechText = "Excusez-moi"
                )
            )
        )
    )
}
