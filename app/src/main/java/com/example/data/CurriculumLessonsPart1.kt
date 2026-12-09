package com.example.data

import com.example.model.ExerciseType
import com.example.model.LessonExercise
import com.example.model.LessonModule

internal object CurriculumLessonsPart1 {
    val lessons: List<LessonModule> = listOf(
        // ==================== ENGLISH (EN) ====================
        LessonModule(
            id = "en_greetings",
            languageCode = "en",
            order = 1,
            titleMn = "Мэндчилгээ ба Танилцуулга",
            subtitleMn = "Анхны уулзалтад хэрэглэх үндсэн хэллэгүүд",
            xpReward = 25,
            culturalTipMn = "Англи хэлэнд өдрийн цагаас хамааран 'Good morning', 'Good afternoon' гэж мэндлэх нь илүү эелдэг сонсогддог.",
            exercises = listOf(
                LessonExercise(
                    id = "en_g_1",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    promptMn = "Доорх хэллэгийн монгол орчуулгыг сонгоно уу:",
                    targetText = "Nice to meet you!",
                    transliteration = "Найс тү мийт юү",
                    grammarNoteMn = "'Nice to meet you' нь анх удаа танилцах үед хэлдэг эелдэг мэндчилгээ юм.",
                    options = listOf("Тантай танилцахад таатай байна!", "Баяртай, дараа уулзъя!", "Уучлаарай, би явлаа", "Өглөөний мэнд!"),
                    correctAnswer = "Тантай танилцахад таатай байна!"
                ),
                LessonExercise(
                    id = "en_g_2",
                    type = ExerciseType.LISTEN_CHOICE,
                    promptMn = "Дуудлагыг сонсоод зөв англи өгүүлбэрийг олно уу:",
                    targetText = "How are you today?",
                    transliteration = "Хау ар юү түдэй",
                    grammarNoteMn = "'How are you?' гэдэгт ихэвчлэн 'I am fine, thank you' гэж хариулдаг.",
                    options = listOf("How are you today?", "Where are you from?", "What is your name?", "See you tomorrow!"),
                    correctAnswer = "How are you today?"
                ),
                LessonExercise(
                    id = "en_g_3",
                    type = ExerciseType.SENTENCE_BUILD,
                    promptMn = "\"Намайг Бат гэдэг\" гэсэн өгүүлбэрийг угсарна уу:",
                    targetText = "My name is Bat",
                    transliteration = "Май нэйм из Бат",
                    grammarNoteMn = "Англи хэлэнд үйл үг (is) нэр үгийн ард, утгын өмнө ордог.",
                    wordBank = listOf("Bat", "My", "is", "name", "are"),
                    correctAnswer = "My name is Bat"
                ),
                LessonExercise(
                    id = "en_g_4",
                    type = ExerciseType.SPEAK_CHECK,
                    promptMn = "Микрофон дээр дарж дараах өгүүлбэрийг чангаар уншина уу:",
                    targetText = "Hello, good morning",
                    transliteration = "Хэлөү, гүүд морнинг",
                    grammarNoteMn = "Өглөө 12 цагаас өмнө 'Good morning' гэж мэндэлнэ.",
                    correctAnswer = "Hello, good morning",
                    expectedSpeechText = "Hello good morning"
                )
            )
        ),
        LessonModule(
            id = "en_numbers",
            languageCode = "en",
            order = 2,
            titleMn = "Тоо ба Цаг хугацаа",
            subtitleMn = "Тоо тоолох, өдөр ба цаг асуух",
            xpReward = 25,
            culturalTipMn = "Англи хэлэнд цагийг 12 цагийн системээр 'AM' (өглөө) ба 'PM' (өдөр/орой) гэж ялгадаг.",
            exercises = listOf(
                LessonExercise(
                    id = "en_n_1",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    promptMn = "'What time is it?' гэж юу гэсэн үг вэ?",
                    targetText = "What time is it?",
                    transliteration = "Уот тайм из ит",
                    grammarNoteMn = "Цаг асуух хамгийн түгээмэл хэлбэр.",
                    options = listOf("Хэдэн цаг болж байна вэ?", "Өнөөдөр ямар өдөр вэ?", "Та хэдэн настай вэ?", "Үнэ нь хэд вэ?"),
                    correctAnswer = "Хэдэн цаг болж байна вэ?"
                ),
                LessonExercise(
                    id = "en_n_2",
                    type = ExerciseType.LISTEN_CHOICE,
                    promptMn = "Сонсоод зөв утгыг сонгоно уу:",
                    targetText = "See you tomorrow",
                    transliteration = "Сий юү түморроу",
                    options = listOf("Маргааш уулзъя", "Өчигдөр ирсэн", "Одоо явъя", "Өглөөний мэнд"),
                    correctAnswer = "Маргааш уулзъя"
                ),
                LessonExercise(
                    id = "en_n_3",
                    type = ExerciseType.SENTENCE_BUILD,
                    promptMn = "\"Одоо таван цаг болж байна\" гэдгийг бүтээнэ үү:",
                    targetText = "It is five o'clock",
                    transliteration = "Ит из файв о'клок",
                    wordBank = listOf("five", "It", "o'clock", "is", "ten"),
                    correctAnswer = "It is five o'clock"
                ),
                LessonExercise(
                    id = "en_n_4",
                    type = ExerciseType.SPEAK_CHECK,
                    promptMn = "Энэ хэллэгийг дуудан хэлж шалгана уу:",
                    targetText = "Today is Monday",
                    transliteration = "Түдэй из Мандэй",
                    correctAnswer = "Today is Monday",
                    expectedSpeechText = "Today is Monday"
                )
            )
        ),
        LessonModule(
            id = "en_food",
            languageCode = "en",
            order = 3,
            titleMn = "Кафе ба Хоол захиалах",
            subtitleMn = "Ресторан, кофенд эелдгээр захиалга өгөх",
            xpReward = 30,
            culturalTipMn = "Захиалга өгөхдөө 'I want...' гэхээсээ илүү 'I would like...' эсвэл 'Can I have...' гэвэл их эелдэг болдог.",
            exercises = listOf(
                LessonExercise(
                    id = "en_f_1",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    promptMn = "'The bill, please' ямар утгатай вэ?",
                    targetText = "The bill, please",
                    transliteration = "Дэ бил, плийз",
                    options = listOf("Тооцоогоо өгөөч", "Цэс авъя", "Ус уумаар байна", "Амттай байлаа"),
                    correctAnswer = "Тооцоогоо өгөөч"
                ),
                LessonExercise(
                    id = "en_f_2",
                    type = ExerciseType.LISTEN_CHOICE,
                    promptMn = "Сонсоод зөв өгүүлбэрийг сонгоно уу:",
                    targetText = "Can I have a coffee?",
                    transliteration = "Кэн ай хэв э кофи",
                    options = listOf("Can I have a coffee?", "Where is the bank?", "I like green tea.", "This is very spicy."),
                    correctAnswer = "Can I have a coffee?"
                ),
                LessonExercise(
                    id = "en_f_3",
                    type = ExerciseType.SENTENCE_BUILD,
                    promptMn = "\"Ус авах уу? / Би ус авъя\" — 'Аяга ус өгөөч' өгүүлбэрийг угсарна уу:",
                    targetText = "Water please thank you",
                    transliteration = "Уотэр плийз тэнк юү",
                    wordBank = listOf("please", "Water", "you", "thank", "coffee"),
                    correctAnswer = "Water please thank you"
                ),
                LessonExercise(
                    id = "en_f_4",
                    type = ExerciseType.SPEAK_CHECK,
                    promptMn = "Дараах өгүүлбэрийг чангаар уншина уу:",
                    targetText = "This food is delicious",
                    transliteration = "Дис фүүд из дилишэс",
                    correctAnswer = "This food is delicious",
                    expectedSpeechText = "This food is delicious"
                )
            )
        ),
        LessonModule(
            id = "en_travel",
            languageCode = "en",
            order = 4,
            titleMn = "Аялал ба Зам асуух",
            subtitleMn = "Буудал, онгоцны буудал, зүг чиг олох",
            xpReward = 35,
            culturalTipMn = "Танихгүй хүнээс зам асуухдаа эхлээд 'Excuse me' гэж анхаарлыг нь татах нь соёлтой байдаг.",
            exercises = listOf(
                LessonExercise(
                    id = "en_t_1",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    promptMn = "'Where is the train station?' гэж юу вэ?",
                    targetText = "Where is the train station?",
                    transliteration = "Уэйр из дэ трэйн стэйшн",
                    options = listOf("Галт тэрэгний буудал хаана вэ?", "Та хаашаа явах вэ?", "Зочид буудал ойрхон уу?", "Онгоц хэдэд нисэх вэ?"),
                    correctAnswer = "Галт тэрэгний буудал хаана вэ?"
                ),
                LessonExercise(
                    id = "en_t_2",
                    type = ExerciseType.SENTENCE_BUILD,
                    promptMn = "\"Уучлаарай, надад туслаач\" өгүүлбэрийг бүтээнэ үү:",
                    targetText = "Excuse me please help me",
                    transliteration = "Икскюз ми плийз хэлп ми",
                    wordBank = listOf("me", "Excuse", "help", "please", "me", "go"),
                    correctAnswer = "Excuse me please help me"
                ),
                LessonExercise(
                    id = "en_t_3",
                    type = ExerciseType.LISTEN_CHOICE,
                    promptMn = "Дуудлагыг сонсоод зөв чиглэлийг сонгоно уу:",
                    targetText = "Turn left at the corner",
                    transliteration = "Төрн лэфт эт дэ корнэр",
                    options = listOf("Turn left at the corner", "Go straight ahead", "Turn right here", "Stop at the hotel"),
                    correctAnswer = "Turn left at the corner"
                ),
                LessonExercise(
                    id = "en_t_4",
                    type = ExerciseType.SPEAK_CHECK,
                    promptMn = "Дараах өгүүлбэрийг дуудан хэлнэ үү:",
                    targetText = "I need a taxi",
                    transliteration = "Ай нийд э такси",
                    correctAnswer = "I need a taxi",
                    expectedSpeechText = "I need a taxi"
                )
            )
        ),

        // ==================== KOREAN (KO) ====================
        LessonModule(
            id = "ko_greetings",
            languageCode = "ko",
            order = 1,
            titleMn = "Сайн байна уу ба Хүндэтгэл",
            subtitleMn = "Солонгос хүнтэй эелдэг мэндлэх ба танилцах",
            xpReward = 25,
            culturalTipMn = "Солонгос хэлэнд нас болон албан тушаалаас хамаарч '-요 (ёо)' төгсгөлтэй хүндэтгэлийн хэлбэр заавал хэрэглэдэг.",
            exercises = listOf(
                LessonExercise(
                    id = "ko_g_1",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    promptMn = "Дараах хангыл үгийн утга юу вэ?",
                    targetText = "안녕하세요",
                    transliteration = "Ан-нёон-ха-сэ-ёо",
                    grammarNoteMn = "Өглөө, өдөр, орой хэдийд ч хэрэглэж болох эелдэг мэндчилгээ.",
                    options = listOf("Сайн байна уу?", "Баяртай", "Баярлалаа", "Уучлаарай"),
                    correctAnswer = "Сайн байна уу?"
                ),
                LessonExercise(
                    id = "ko_g_2",
                    type = ExerciseType.LISTEN_CHOICE,
                    promptMn = "Солонгос дуудлагыг сонсоод зөв утгыг олно уу:",
                    targetText = "감사합니다",
                    transliteration = "Кам-са-хам-ни-да",
                    grammarNoteMn = "Хамгийн түгээмэл, албан ёсны талархлын үг.",
                    options = listOf("Маш их баярлалаа", "Зүгээр дээ", "Танилцсанд баяртай байна", "Намайг уучлаарай"),
                    correctAnswer = "Маш их баярлалаа"
                ),
                LessonExercise(
                    id = "ko_g_3",
                    type = ExerciseType.SENTENCE_BUILD,
                    promptMn = "\"Би Монгол хүн\" (저는 몽골 사람이에요) өгүүлбэрийг угсарна уу:",
                    targetText = "저는 몽골 사람이에요",
                    transliteration = "Чо-нын Монгол са-рам-и-э-ёо",
                    grammarNoteMn = "Солонгос хэлний өгүүлбэрийн дараалал монгол хэлтэй яг адилхан (Эзэн бие + Нэр + Үйл үг)!",
                    wordBank = listOf("몽골", "저는", "사람이에요", "한국"),
                    correctAnswer = "저는 몽골 사람이에요"
                ),
                LessonExercise(
                    id = "ko_g_4",
                    type = ExerciseType.SPEAK_CHECK,
                    promptMn = "Микрофоноор солонгос мэндчилгээг хэлж шалгана уу:",
                    targetText = "안녕하세요",
                    transliteration = "Ан-нёон-ха-сэ-ёо",
                    correctAnswer = "안녕하세요",
                    expectedSpeechText = "안녕하세요"
                )
            )
        ),
        LessonModule(
            id = "ko_numbers",
            languageCode = "ko",
            order = 2,
            titleMn = "Тоо ба Өдөр тутам",
            subtitleMn = "Хятад гаралтай болон цэвэр солонгос тоо",
            xpReward = 25,
            culturalTipMn = "Солонгос хэлэнд цаг хэлэхэд цэвэр солонгос тоо (하나, 둘), минут болон мөнгө хэлэхэд ханз тоо (일, 이, 삼) хэрэглэдэг.",
            exercises = listOf(
                LessonExercise(
                    id = "ko_n_1",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    promptMn = "'오늘' гэдэг нь ямар утгатай вэ?",
                    targetText = "오늘",
                    transliteration = "У-ныл",
                    options = listOf("Өнөөдөр", "Маргааш", "Өчигдөр", "Өглөө"),
                    correctAnswer = "Өнөөдөр"
                ),
                LessonExercise(
                    id = "ko_n_2",
                    type = ExerciseType.LISTEN_CHOICE,
                    promptMn = "Сонсоод зөв солонгос үгийг сонгоно уу:",
                    targetText = "내일 만나요",
                    transliteration = "Нэ-ил ман-на-ёо",
                    options = listOf("내일 만나요", "오늘 가요", "어제 왔어요", "지금 자요"),
                    correctAnswer = "내일 만나요"
                ),
                LessonExercise(
                    id = "ko_n_3",
                    type = ExerciseType.SENTENCE_BUILD,
                    promptMn = "\"Өнөөдөр цаг агаар сайхан байна\" өгүүлбэрийг бүтээнэ үү:",
                    targetText = "오늘 날씨가 좋아요",
                    transliteration = "У-ныл нал-ши-га чу-а-ёо",
                    wordBank = listOf("날씨가", "오늘", "좋아요", "내일"),
                    correctAnswer = "오늘 날씨가 좋아요"
                ),
                LessonExercise(
                    id = "ko_n_4",
                    type = ExerciseType.SPEAK_CHECK,
                    promptMn = "'Маргааш уулзъя' гэж хэлж үзээрэй:",
                    targetText = "내일 만나요",
                    transliteration = "Нэ-ил ман-на-ёо",
                    correctAnswer = "내일 만나요",
                    expectedSpeechText = "내일 만나요"
                )
            )
        ),
        LessonModule(
            id = "ko_food",
            languageCode = "ko",
            order = 3,
            titleMn = "Хоол ба Кафе захиалга",
            subtitleMn = "Солонгос хоолны газарт захиалга өгөх",
            xpReward = 30,
            culturalTipMn = "'주세요 (чү-сэ-ёо)' гэдэг нь 'өгөөч' гэсэн маш хэрэгтэй эелдэг хүсэлт юм.",
            exercises = listOf(
                LessonExercise(
                    id = "ko_f_1",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    promptMn = "'물 주세요' гэж юу гэсэн үг вэ?",
                    targetText = "물 주세요",
                    transliteration = "Мүл чү-сэ-ёо",
                    options = listOf("Ус өгөөч", "Кофе ууя", "Тооцоо хийе", "Маш халуун ногоотой"),
                    correctAnswer = "Ус өгөөч"
                ),
                LessonExercise(
                    id = "ko_f_2",
                    type = ExerciseType.LISTEN_CHOICE,
                    promptMn = "Дуудлагыг сонсоод утгыг олно уу:",
                    targetText = "맛있어요",
                    transliteration = "Ма-ши-ссо-ёо",
                    options = listOf("Амттай байна", "Үнэтэй байна", "Хүйтэн байна", "Цадлаа"),
                    correctAnswer = "Амттай байна"
                ),
                LessonExercise(
                    id = "ko_f_3",
                    type = ExerciseType.SENTENCE_BUILD,
                    promptMn = "\"Нэг аяга кофе өгөөч\" өгүүлбэрийг угсарна уу:",
                    targetText = "커피 한 잔 주세요",
                    transliteration = "Ко-пи хан чан чү-сэ-ёо",
                    wordBank = listOf("한", "커피", "주세요", "잔", "물"),
                    correctAnswer = "커피 한 잔 주세요"
                ),
                LessonExercise(
                    id = "ko_f_4",
                    type = ExerciseType.SPEAK_CHECK,
                    promptMn = "'Амттай байна' гэж дуудна уу:",
                    targetText = "맛있어요",
                    transliteration = "Ма-ши-ссо-ёо",
                    correctAnswer = "맛있어요",
                    expectedSpeechText = "맛있어요"
                )
            )
        ),
        LessonModule(
            id = "ko_travel",
            languageCode = "ko",
            order = 4,
            titleMn = "Сөүл ба Зам асуух",
            subtitleMn = "Метро, буудал, дэлгүүрийн хаяг асуух",
            xpReward = 35,
            culturalTipMn = "Солонгост метроны буудлыг нэрийн ард '역 (ёок)' гэж нэрлэдэг.",
            exercises = listOf(
                LessonExercise(
                    id = "ko_t_1",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    promptMn = "'어디예요?' гэдэг нь ямар асуулт вэ?",
                    targetText = "어디예요?",
                    transliteration = "О-ди-е-ёо?",
                    options = listOf("Хаана вэ?", "Хэд вэ?", "Хэн бэ?", "Хэзээ вэ?"),
                    correctAnswer = "Хаана вэ?"
                ),
                LessonExercise(
                    id = "ko_t_2",
                    type = ExerciseType.SENTENCE_BUILD,
                    promptMn = "\"Метроны буудал хаана вэ?\" өгүүлбэрийг бүтээнэ үү:",
                    targetText = "지하철역이 어디예요",
                    transliteration = "Чи-ха-чоль-ёо-ги о-ди-е-ёо",
                    wordBank = listOf("어디예요", "지하철역이", "호텔이"),
                    correctAnswer = "지하철역이 어디예요"
                ),
                LessonExercise(
                    id = "ko_t_3",
                    type = ExerciseType.LISTEN_CHOICE,
                    promptMn = "Дуудлагыг сонсоод зөв хэллэгийг сонгоно уу:",
                    targetText = "얼마예요",
                    transliteration = "Ол-ма-е-ёо",
                    options = listOf("얼마예요", "어디예요", "뭐예요", "누구예요"),
                    correctAnswer = "얼마예요"
                ),
                LessonExercise(
                    id = "ko_t_4",
                    type = ExerciseType.SPEAK_CHECK,
                    promptMn = "'Энэ хэдэн төгрөг/вон вэ?' гэж асууж үзээрэй:",
                    targetText = "얼마예요",
                    transliteration = "Ол-ма-е-ёо",
                    correctAnswer = "얼마예요",
                    expectedSpeechText = "얼마예요"
                )
            )
        ),

        // ==================== JAPANESE (JA) ====================
        LessonModule(
            id = "ja_greetings",
            languageCode = "ja",
            order = 1,
            titleMn = "Япон Мэндчилгээ",
            subtitleMn = "Өглөө, өдөр, оройн мэнд ба талархал",
            xpReward = 25,
            culturalTipMn = "Япон хэлний өгүүлбэрийн бүтэц монгол хэлтэй тун ойр бөгөөд 'は (ва)' нь сэдвийг заадаг туслах үг юм.",
            exercises = listOf(
                LessonExercise(
                    id = "ja_g_1",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    promptMn = "'こんにちは' ямар утгатай вэ?",
                    targetText = "こんにちは",
                    transliteration = "Кон-ни-чи-ва",
                    options = listOf("Сайн байна уу? (Өдөр)", "Баяртай", "Сайхан амраарай", "Уучлаарай"),
                    correctAnswer = "Сайн байна уу? (Өдөр)"
                ),
                LessonExercise(
                    id = "ja_g_2",
                    type = ExerciseType.LISTEN_CHOICE,
                    promptMn = "Сонсоод зөв утгыг олно уу:",
                    targetText = "ありがとうございます",
                    transliteration = "А-ри-га-тоо го-зай-мас",
                    options = listOf("Маш их баярлалаа", "Өглөөний мэнд", "Танилцсанд таатай байна", "Зүгээр дээ"),
                    correctAnswer = "Маш их баярлалаа"
                ),
                LessonExercise(
                    id = "ja_g_3",
                    type = ExerciseType.SENTENCE_BUILD,
                    promptMn = "\"Би оюутан\" (わたし は がくせい です) өгүүлбэрийг угсарна уу:",
                    targetText = "わたし は がくせい です",
                    transliteration = "Ва-та-ши ва га-кү-сэй дэс",
                    wordBank = listOf("は", "わたし", "です", "がくせい", "せんせい"),
                    correctAnswer = "わたし は がくせい です"
                ),
                LessonExercise(
                    id = "ja_g_4",
                    type = ExerciseType.SPEAK_CHECK,
                    promptMn = "Өглөөний мэндийг дуудан хэлж шалгана уу:",
                    targetText = "おはようございます",
                    transliteration = "О-ха-ёо го-зай-мас",
                    correctAnswer = "おはようございます",
                    expectedSpeechText = "おはようございます"
                )
            )
        ),
        LessonModule(
            id = "ja_numbers",
            languageCode = "ja",
            order = 2,
            titleMn = "Тоо ба Өдрийн үгс",
            subtitleMn = "1-ээс 10 хүртэлх тоо ба цаг хугацаа",
            xpReward = 25,
            culturalTipMn = "Японд тоо хэлэхэд 1 (ичи), 2 (ни), 3 (сан) гэж дууддаг ба цагт 'じ (жи)' залгана.",
            exercises = listOf(
                LessonExercise(
                    id = "ja_n_1",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    promptMn = "'いま なんじ ですか' гэж юу гэж асууж байна вэ?",
                    targetText = "いま なんじ ですか",
                    transliteration = "И-ма нан-жи дэс ка",
                    options = listOf("Одоо хэдэн цаг болж байна вэ?", "Өнөөдөр ямар өдөр вэ?", "Та хаанаас ирсэн бэ?", "Энэ юу вэ?"),
                    correctAnswer = "Одоо хэдэн цаг болж байна вэ?"
                ),
                LessonExercise(
                    id = "ja_n_2",
                    type = ExerciseType.LISTEN_CHOICE,
                    promptMn = "Дуудлагыг сонсоод утгыг сонгоно уу:",
                    targetText = "あした またね",
                    transliteration = "А-ши-та ма-та-нэ",
                    options = listOf("Маргааш уулзъя", "Өчигдөр байсан", "Би завгүй байна", "Сайн яваарай"),
                    correctAnswer = "Маргааш уулзъя"
                ),
                LessonExercise(
                    id = "ja_n_3",
                    type = ExerciseType.SENTENCE_BUILD,
                    promptMn = "\"Өнөөдөр сайхан өдөр\" (きょう は いい ひ です) угсарна уу:",
                    targetText = "きょう は いい ひ です",
                    transliteration = "Кёо ва ии хи дэс",
                    wordBank = listOf("は", "きょう", "ひ", "いい", "です"),
                    correctAnswer = "きょう は いい ひ です"
                ),
                LessonExercise(
                    id = "ja_n_4",
                    type = ExerciseType.SPEAK_CHECK,
                    promptMn = "'Үнэхээр баярлалаа' эсвэл 'Одоо' гэдгийг хэлж үзээрэй:",
                    targetText = "ありがとう",
                    transliteration = "А-ри-га-тоо",
                    correctAnswer = "ありがとう",
                    expectedSpeechText = "ありがとう"
                )
            )
        ),
        LessonModule(
            id = "ja_food",
            languageCode = "ja",
            order = 3,
            titleMn = "Ресторан ба Хоол",
            subtitleMn = "Итадакимас ба захиалга өгөх",
            xpReward = 30,
            culturalTipMn = "Японд хоол идэхийн өмнө 'いただきます (Итадакимас)', идсэний дараа 'ごちそうさま (Гочисоосама)' гэж талархдаг.",
            exercises = listOf(
                LessonExercise(
                    id = "ja_f_1",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    promptMn = "'おいしいです' ямар утгатай вэ?",
                    targetText = "おいしいです",
                    transliteration = "Ой-ший дэс",
                    options = listOf("Амттай байна", "Халуун байна", "Давстай байна", "Уучлаарай"),
                    correctAnswer = "Амттай байна"
                ),
                LessonExercise(
                    id = "ja_f_2",
                    type = ExerciseType.LISTEN_CHOICE,
                    promptMn = "Сонсоод зөв утгыг олно уу:",
                    targetText = "おみず を ください",
                    transliteration = "О-ми-зү о кү-да-сай",
                    options = listOf("Ус өгөөч", "Цэс өгөөч", "Халбага өгөөч", "Тооцоо хийе"),
                    correctAnswer = "Ус өгөөч"
                ),
                LessonExercise(
                    id = "ja_f_3",
                    type = ExerciseType.SENTENCE_BUILD,
                    promptMn = "\"Сүши амттай\" (すし は おいしい です) өгүүлбэрийг бүтээнэ үү:",
                    targetText = "すし は おいしい です",
                    transliteration = "Сү-ши ва ой-ший дэс",
                    wordBank = listOf("は", "すし", "です", "おいしい"),
                    correctAnswer = "すし は おいしい です"
                ),
                LessonExercise(
                    id = "ja_f_4",
                    type = ExerciseType.SPEAK_CHECK,
                    promptMn = "Энэ үгийг дуудан хэлж шалгана уу:",
                    targetText = "おいしいです",
                    transliteration = "Ой-ший дэс",
                    correctAnswer = "おいしいです",
                    expectedSpeechText = "おいしいです"
                )
            )
        ),
        LessonModule(
            id = "ja_travel",
            languageCode = "ja",
            order = 4,
            titleMn = "Токио ба Аялал",
            subtitleMn = "Уучлаарай гэж зам болон үнэ асуух",
            xpReward = 35,
            culturalTipMn = "'すみません (Сүмимасэн)' нь уучлаарай, мөн зөөгч/хүмүүсийг дуудах үед 'Уучлаарай' гэсэн утгаар аль алинд нь ашиглагддаг.",
            exercises = listOf(
                LessonExercise(
                    id = "ja_t_1",
                    type = ExerciseType.MULTIPLE_CHOICE,
                    promptMn = "'えき は どこ ですか' ямар утгатай вэ?",
                    targetText = "えき は どこ ですか",
                    transliteration = "Э-ки ва до-ко дэс ка",
                    options = listOf("Галт тэрэгний буудал хаана вэ?", "Зочид буудал хэд вэ?", "Автобус хэзээ ирэх вэ?", "Та хаачих гэж байна?"),
                    correctAnswer = "Галт тэрэгний буудал хаана вэ?"
                ),
                LessonExercise(
                    id = "ja_t_2",
                    type = ExerciseType.SENTENCE_BUILD,
                    promptMn = "\"Уучлаарай, энэ хэд вэ?\" өгүүлбэрийг угсарна уу:",
                    targetText = "すみません これ は いくらですか",
                    transliteration = "Сү-ми-ма-сэн ко-рэ ва и-кү-ра дэс ка",
                    wordBank = listOf("これ", "すみません", "は", "いくらですか"),
                    correctAnswer = "すみません これ は いくらですか"
                ),
                LessonExercise(
                    id = "ja_t_3",
                    type = ExerciseType.LISTEN_CHOICE,
                    promptMn = "Дуудлагыг сонсоод зөв өгүүлбэрийг сонгоно уу:",
                    targetText = "まっすぐ いってください",
                    transliteration = "Мас-сү-гү ит-тэ кү-да-сай",
                    options = listOf("まっすぐ いってください", "みぎ に まがってください", "ひだり に まがってください", "ここで とまってください"),
                    correctAnswer = "まっすぐ いってください"
                ),
                LessonExercise(
                    id = "ja_t_4",
                    type = ExerciseType.SPEAK_CHECK,
                    promptMn = "'Уучлаарай' гэж хэлж шалгана уу:",
                    targetText = "すみません",
                    transliteration = "Сү-ми-ма-сэн",
                    correctAnswer = "すみません",
                    expectedSpeechText = "すみません"
                )
            )
        )
    )
}
