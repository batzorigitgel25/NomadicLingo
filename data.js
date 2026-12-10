// NomadicLingo Web Curriculum, Achievements, Math Generator & Bilingual Strings

const UI_TEXT = {
  mn: {
    brandSub: 'Хэл & Математикийн Вэб Платформ',
    navLessons: 'Хичээл',
    navCards: 'Флаш карт',
    navTutor: 'AI Багш',
    navProfile: 'Профайл',
    xpUnit: 'XP',
    streakDays: (n) => `${n} өдөр`,
    dailyGoalProgress: (done, goal) => `Өдрийн зорилго: ${done}/${goal} XP`,
    selectSubject: 'Суралцах хэл ба хичээл сонгох',
    languagesSection: 'Гадаад хэлнүүд',
    mathSubjectTitle: 'Математик',
    mathSubjectDesc: 'Тооцоолол, бутархай, алгебр ба геометр',
    stageLocked: 'Өмнөх хичээлийг дуусгаж нээнэ үү',
    stageUnlocked: 'Бэлэн — эхлэх',
    stageCompleted: 'Дууссан',
    startLesson: 'Хичээл эхлэх',
    redoLesson: 'Дахин давтах',
    listenBtn: 'Сонсох',
    checkAnswer: 'Шалгах',
    nextQuestion: 'Дараагийн дасгал',
    finishLesson: 'Хичээл дуусгах',
    correctToast: 'Зөв байна! Сайн байна!',
    wrongToast: (ans) => `Анхаараарай — Зөв хариу: ${ans}`,
    lessonCompleteTitle: 'Хичээл амжилттай дууслаа!',
    lessonCompleteSub: (xp, acc) => `+${xp} XP авлаа • Нарийвчлал ${acc}%`,
    backToPath: 'Зам руу буцах',
    flashcardTapFlip: 'Дарж утгыг нь харна уу',
    flashcardNeedReview: 'Дахин давтах',
    flashcardMastered: 'Цээжилсэн ✓',
    flashcardProgress: (mastered, total) => `Цээжилсэн үг: ${mastered}/${total}`,
    flashcardFilterAll: 'Бүгд',
    flashcardFilterLearning: 'Сурах',
    flashcardFilterMastered: 'Цээжилсэн',
    tutorWelcome: (langName, tip) =>
      `Сайн байна уу! Би таны ${langName} хэлний дасгалжуулагч багш байна.\n\nЗөвлөгөө: ${tip}\n\nДоорх бэлэн асуултаас сонгох эсвэл хүссэн асуултаа бичээрэй!`,
    tutorPlaceholder: 'Үг, өгүүлбэр эсвэл дүрэм асуух...',
    tutorSend: 'Илгээх',
    tutorPrompts: [
      'Өнөөдрийн дүрмийн зөвлөгөө',
      'Мэндчилгээ ба танилцуулга',
      'Хоол унд ба үнэ асуух',
      'Жижиг шалгалт авъя'
    ],
    mathTopicsTitle: 'Сэдэв сонгох',
    mathDiffTitle: 'Түвшин',
    mathStartPractice: '8 бодлого бодож эхлэх',
    mathFormulasTitle: 'Гол томьёо ба дүрмүүд',
    profileTitle: 'Суралцагчийн профайл',
    statTotalXp: 'Нийт XP',
    statStreak: 'Тасралтгүй өдөр',
    statMastered: 'Цээжилсэн үг',
    statLessons: 'Дууссан хичээл',
    badgesTitle: 'Амжилтын тэмдэгнүүд',
    badgesUnlockedCount: (u, t) => `${u}/${t} нээгдсэн`,
    badgeCatAll: 'Бүгд',
    badgeUnlockedLabel: 'Нээгдсэн',
    settingsTitle: 'Тохиргоо',
    settingsUiLang: 'Аппын хэл',
    settingsUiLangDesc: 'Заавар болон AI багшийн хэлийг солих',
    settingsTheme: 'Харагдах загвар (Theme)',
    settingsThemeSystem: 'Төхөөрөмжийн горим',
    settingsThemeLight: 'Цайвар',
    settingsThemeDark: 'Харанхуй',
    settingsDailyGoal: 'Өдрийн зорилтот XP',
    settingsSave: 'Хадгалах',
    settingsSaved: 'Хадгалагдлаа',
    settingsReminder: '24 цагийн давтлагын сануулга',
    settingsReminderDesc: 'Апп-д 24+ цаг ороогүй бол хөтөч дээр сануулга илгээнэ',
    settingsReset: 'Ахицыг тэглэх',
    settingsResetConfirm: 'Та бүх XP болон хичээлийн ахицаа устгах уу?',
    close: 'Хаах',
    grammarTipLabel: 'Хэлний онцлог',
    newBadgeBanner: (title) => `Шинэ тэмдэг нээгдлээ: ${title}!`,
    quizProgress: (i, n) => `Дасгал ${i} / ${n}`,
    chooseMeaningPrompt: 'Дараах үгийн зөв утгыг сонгоно уу:',
    chooseTargetPrompt: 'Дараах утгатай тохирох үгийг сонгоно уу:'
  },
  en: {
    brandSub: 'Language & Math Web Platform',
    navLessons: 'Lessons',
    navCards: 'Flashcards',
    navTutor: 'AI Tutor',
    navProfile: 'Profile',
    xpUnit: 'XP',
    streakDays: (n) => `${n}d streak`,
    dailyGoalProgress: (done, goal) => `Daily Goal: ${done}/${goal} XP`,
    selectSubject: 'Choose Language or Subject',
    languagesSection: 'World Languages',
    mathSubjectTitle: 'Mathematics',
    mathSubjectDesc: 'Arithmetic, fractions, algebra & geometry',
    stageLocked: 'Complete the previous lesson to unlock',
    stageUnlocked: 'Ready — Start',
    stageCompleted: 'Completed',
    startLesson: 'Start Lesson',
    redoLesson: 'Practice Again',
    listenBtn: 'Listen',
    checkAnswer: 'Check',
    nextQuestion: 'Next Question',
    finishLesson: 'Finish Lesson',
    correctToast: 'Correct! Well done!',
    wrongToast: (ans) => `Keep going — Correct answer: ${ans}`,
    lessonCompleteTitle: 'Lesson Complete!',
    lessonCompleteSub: (xp, acc) => `+${xp} XP earned • Accuracy ${acc}%`,
    backToPath: 'Back to Path',
    flashcardTapFlip: 'Tap card to reveal translation',
    flashcardNeedReview: 'Review Again',
    flashcardMastered: 'Mastered ✓',
    flashcardProgress: (mastered, total) => `Mastered: ${mastered}/${total} words`,
    flashcardFilterAll: 'All',
    flashcardFilterLearning: 'Learning',
    flashcardFilterMastered: 'Mastered',
    tutorWelcome: (langName, tip) =>
      `Hello! I am your interactive ${langName} study coach.\n\nTip: ${tip}\n\nPick a quick prompt below or type any phrase/question to practice!`,
    tutorPlaceholder: 'Ask for words, phrases, grammar, or a mini quiz...',
    tutorSend: 'Send',
    tutorPrompts: [
      "Today's grammar tip",
      'Greetings & introductions',
      'Food, drinks & prices',
      'Give me a quick quiz'
    ],
    mathTopicsTitle: 'Select Topic',
    mathDiffTitle: 'Difficulty',
    mathStartPractice: 'Start 8-Question Practice',
    mathFormulasTitle: 'Key Formulas & Rules',
    profileTitle: 'Learner Profile',
    statTotalXp: 'Total XP',
    statStreak: 'Day Streak',
    statMastered: 'Mastered Words',
    statLessons: 'Lessons Done',
    badgesTitle: 'Achievement Badges',
    badgesUnlockedCount: (u, t) => `${u}/${t} unlocked`,
    badgeCatAll: 'All',
    badgeUnlockedLabel: 'Unlocked',
    settingsTitle: 'Settings',
    settingsUiLang: 'App Language',
    settingsUiLangDesc: 'Switch instructions and tutor language',
    settingsTheme: 'Appearance Theme',
    settingsThemeSystem: 'Device Theme',
    settingsThemeLight: 'Light',
    settingsThemeDark: 'Dark',
    settingsDailyGoal: 'Daily XP Goal',
    settingsSave: 'Save',
    settingsSaved: 'Saved',
    settingsReminder: '24h Practice Reminder',
    settingsReminderDesc: 'Notify in browser if inactive for over 24 hours',
    settingsReset: 'Reset Progress',
    settingsResetConfirm: 'Reset all XP, badges, and lesson progress?',
    close: 'Close',
    grammarTipLabel: 'Grammar Insight',
    newBadgeBanner: (title) => `Badge Unlocked: ${title}!`,
    quizProgress: (i, n) => `Question ${i} / ${n}`,
    chooseMeaningPrompt: 'Select the matching translation:',
    chooseTargetPrompt: 'Choose the phrase that matches this meaning:'
  }
};

const LANGUAGES = [
  {
    code: 'en',
    flag: '🇬🇧',
    nameMn: 'Англи хэл',
    nameEn: 'English',
    nativeName: 'English',
    locale: 'en-US',
    tipMn: "Англи хэлэнд эелдэг хүсэлт хэлэхдээ 'Please' болон 'Thank you' үгийг тогтмол хэрэглэдэг.",
    tipEn: "English speakers frequently pair 'Please' and 'Thank you' to keep everyday conversations polite.",
    words: [
      { catMn: 'Мэндчилгээ', catEn: 'Greetings', target: 'Good morning', reading: 'Гүүд морнинг', mn: 'Өглөөний мэнд', en: 'Morning greeting', exTarget: 'Good morning, friend!', exMn: 'Өглөөний мэнд, найз аа!', exEn: 'Good morning, friend!' },
      { catMn: 'Талархал', catEn: 'Gratitude', target: 'Thank you very much', reading: 'Тэнк юү вэри мач', mn: 'Маш их баярлалаа', en: 'Expression of thanks', exTarget: 'Thank you very much for helping.', exMn: 'Тусалсанд маш их баярлалаа.', exEn: 'Thank you very much for helping.' },
      { catMn: 'Танилцуулга', catEn: 'Introductions', target: 'Nice to meet you', reading: 'Найс тү мийт юү', mn: 'Тантай танилцахад таатай байна', en: 'Polite first meeting phrase', exTarget: 'Hello, nice to meet you!', exMn: 'Сайн уу, танилцахад таатай байна!', exEn: 'Hello, nice to meet you!' },
      { catMn: 'Эелдэг үг', catEn: 'Politeness', target: 'Excuse me', reading: 'Экскюз ми', mn: 'Уучлаарай / Өршөөгөөрэй', en: 'Polite way to get attention', exTarget: 'Excuse me, is this seat free?', exMn: 'Уучлаарай, энэ суудал сул уу?', exEn: 'Excuse me, is this seat free?' },
      { catMn: 'Хоол унд', catEn: 'Food & Drink', target: 'Water, please', reading: 'Уотэр плийз', mn: 'Ус өгөөч', en: 'Ordering water politely', exTarget: 'Could I have some water, please?', exMn: 'Надад ус өгөөч?', exEn: 'Could I have some water, please?' },
      { catMn: 'Хоол унд', catEn: 'Food & Drink', target: 'A cup of coffee', reading: 'А кап оф кофи', mn: 'Нэг аяга кофе', en: 'Ordering coffee', exTarget: 'I would like a cup of coffee.', exMn: 'Би нэг аяга кофе авъя.', exEn: 'I would like a cup of coffee.' },
      { catMn: 'Худалдаа', catEn: 'Shopping', target: 'How much is this?', reading: 'Хау мач из дис', mn: 'Энэ хэд вэ?', en: 'Asking the price', exTarget: 'How much is this book?', exMn: 'Энэ ном ямар үнэтэй вэ?', exEn: 'How much is this book?' },
      { catMn: 'Аялал', catEn: 'Travel', target: 'Where is the station?', reading: 'Уэр из дэ стэйшн', mn: 'Буудал хаана байна вэ?', en: 'Asking for directions', exTarget: 'Excuse me, where is the train station?', exMn: 'Уучлаарай, галт тэрэгний буудал хаана вэ?', exEn: 'Excuse me, where is the train station?' },
      { catMn: 'Тусламж', catEn: 'Help', target: 'Can you help me?', reading: 'Кэн юү хэлп ми', mn: 'Та надад тусалж чадах уу?', en: 'Asking for help', exTarget: 'Please, can you help me find this?', exMn: 'Уучлаарай, энийг олоход туслаач?', exEn: 'Please, can you help me find this?' },
      { catMn: 'Салах ёс', catEn: 'Farewells', target: 'See you tomorrow', reading: 'Сий юү түморөү', mn: 'Маргааш уулзъя', en: 'Friendly goodbye', exTarget: 'Have a great day, see you tomorrow!', exMn: 'Өдрийг сайхан өнгөрүүлээрэй, маргааш уулзъя!', exEn: 'Have a great day, see you tomorrow!' }
    ]
  },
  {
    code: 'ko',
    flag: '🇰🇷',
    nameMn: 'Солонгос хэл',
    nameEn: 'Korean',
    nativeName: '한국어',
    locale: 'ko-KR',
    tipMn: "Солонгос хэлэнд хүндэтгэлийн '-요 (-ёо)' болон '-습니다 (-симнида)' төгсгөл маш чухал.",
    tipEn: "Korean relies on polite endings like '-요 (-yo)' and '-습니다 (-seumnida)' to show respect.",
    words: [
      { catMn: 'Мэндчилгээ', catEn: 'Greetings', target: '안녕하세요', reading: 'Ан-нён-ха-сэ-ёо', mn: 'Сайн байна уу', en: 'Hello (polite)', exTarget: '안녕하세요, 만나서 반갑습니다.', exMn: 'Сайн байна уу, уулзсандаа баяртай байна.', exEn: 'Hello, nice to meet you.' },
      { catMn: 'Талархал', catEn: 'Gratitude', target: '감사합니다', reading: 'Кам-са-хам-ни-да', mn: 'Баярлалаа', en: 'Thank you (formal)', exTarget: '도와주셔서 감사합니다.', exMn: 'Тусалсанд баярлалаа.', exEn: 'Thank you for helping.' },
      { catMn: 'Эелдэг үг', catEn: 'Politeness', target: '죄송합니다', reading: 'Чүэ-сүн-хам-ни-да', mn: 'Уучлаарай', en: 'I am sorry', exTarget: '늦어서 죄송합니다.', exMn: 'Хоцорсонд уучлаарай.', exEn: 'I am sorry for being late.' },
      { catMn: 'Танилцуулга', catEn: 'Introductions', target: '만나서 반가워요', reading: 'Ман-на-со пан-га-үо-ёо', mn: 'Танилцахад таатай байна', en: 'Nice to meet you', exTarget: '오늘 만나서 반가워요.', exMn: 'Өнөөдөр танилцахад таатай байна.', exEn: 'Nice to meet you today.' },
      { catMn: 'Хоол унд', catEn: 'Food & Drink', target: '물 주세요', reading: 'Мүл жү-сэ-ёо', mn: 'Ус өгөөч', en: 'Water, please', exTarget: '여기 물 한 잔 주세요.', exMn: 'Энд нэг аяга ус өгөөч.', exEn: 'One glass of water here, please.' },
      { catMn: 'Хоол унд', catEn: 'Food & Drink', target: '맛있어요', reading: 'Ма-ши-ссо-ёо', mn: 'Амттай байна', en: 'It is delicious', exTarget: '이 김치가 정말 맛있어요!', exMn: 'Энэ кимчи үнэхээр амттай байна!', exEn: 'This kimchi is really delicious!' },
      { catMn: 'Худалдаа', catEn: 'Shopping', target: '얼마예요?', reading: 'Ол-ма-е-ёо', mn: 'Хэд вэ?', en: 'How much is it?', exTarget: '이 가방 얼마예요?', exMn: 'Энэ цүнх хэд вэ?', exEn: 'How much is this bag?' },
      { catMn: 'Аялал', catEn: 'Travel', target: '어디예요?', reading: 'О-ди-е-ёо', mn: 'Хаана байгаа вэ?', en: 'Where is it?', exTarget: '지하철역이 어디예요?', exMn: 'Метроны буудал хаана вэ?', exEn: 'Where is the subway station?' },
      { catMn: 'Хариулт', catEn: 'Responses', target: '네, 알겠습니다', reading: 'Нэ, ал-гэ-ссим-ни-да', mn: 'Тийм ээ, ойлголоо', en: 'Yes, I understand', exTarget: '네, 지금 바로 가겠습니다.', exMn: 'Тийм ээ, одоо шууд очлоо.', exEn: 'Yes, I will go right now.' },
      { catMn: 'Салах ёс', catEn: 'Farewells', target: '안녕히 가세요', reading: 'Ан-нён-хи ка-сэ-ёо', mn: 'Баяртай (явах хүнд)', en: 'Goodbye', exTarget: '조심히 안녕히 가세요!', exMn: 'Болгоомжтой яваарай, баяртай!', exEn: 'Go safely, goodbye!' }
    ]
  },
  {
    code: 'ja',
    flag: '🇯🇵',
    nameMn: 'Япон хэл',
    nameEn: 'Japanese',
    nativeName: '日本語',
    locale: 'ja-JP',
    tipMn: "Япон хэлэнд өгүүлбэрийн төгсгөлд 'です (дэсү)' эсвэл 'ます (масү)' ашиглавал эелдэг сонсогдоно.",
    tipEn: "Ending Japanese sentences with 'です (desu)' or 'ます (masu)' keeps speech polite.",
    words: [
      { catMn: 'Мэндчилгээ', catEn: 'Greetings', target: 'おはようございます', reading: 'О-ха-ёо го-заи-масү', mn: 'Өглөөний мэнд', en: 'Good morning (polite)', exTarget: '先生、おはようございます。', exMn: 'Багш аа, өглөөний мэнд.', exEn: 'Good morning, teacher.' },
      { catMn: 'Талархал', catEn: 'Gratitude', target: 'ありがとうございます', reading: 'А-ри-га-тоо го-заи-масү', mn: 'Баярлалаа', en: 'Thank you very much', exTarget: '本当にありがとうございます。', exMn: 'Үнэхээр их баярлалаа.', exEn: 'Thank you very much indeed.' },
      { catMn: 'Эелдэг үг', catEn: 'Politeness', target: 'すみません', reading: 'Сү-ми-ма-сэн', mn: 'Уучлаарай / Өршөөгөөрэй', en: 'Excuse me / Sorry', exTarget: 'すみません、駅はどこですか。', exMn: 'Уучлаарай, өртөө хаана вэ?', exEn: 'Excuse me, where is the station?' },
      { catMn: 'Танилцуулга', catEn: 'Introductions', target: 'よろしくお願いします', reading: 'Ё-ро-ши-кү о-нэ-гай-ши-масү', mn: 'Сайхан танилцъя', en: 'Pleased to meet you', exTarget: '初めまして、よろしくお願いします。', exMn: 'Анх танилцаж байна, сайхан нөхөрлөе.', exEn: 'Nice to meet you.' },
      { catMn: 'Хоол унд', catEn: 'Food & Drink', target: 'お水をください', reading: 'О-ми-зү о кү-да-сай', mn: 'Ус өгнө үү', en: 'Water, please', exTarget: 'すみません、お水をください。', exMn: 'Уучлаарай, ус өгөөч.', exEn: 'Excuse me, water please.' },
      { catMn: 'Хоол унд', catEn: 'Food & Drink', target: 'おいしいです', reading: 'О-и-шии дэсү', mn: 'Амттай байна', en: 'It is delicious', exTarget: 'このラーメンはおいしいです。', exMn: 'Энэ рамен амттай байна.', exEn: 'This ramen is delicious.' },
      { catMn: 'Худалдаа', catEn: 'Shopping', target: 'いくらですか', reading: 'И-кү-ра дэсү ка', mn: 'Ямар үнэтэй вэ?', en: 'How much is it?', exTarget: 'これはいくらですか。', exMn: 'Энэ хэд вэ?', exEn: 'How much is this?' },
      { catMn: 'Аялал', catEn: 'Travel', target: 'どこですか', reading: 'До-ко дэсү ка', mn: 'Хаана байдаг вэ?', en: 'Where is it?', exTarget: 'トイレはどこですか。', exMn: 'Ариун цэврийн өрөө хаана вэ?', exEn: 'Where is the restroom?' },
      { catMn: 'Хариулт', catEn: 'Responses', target: 'わかりました', reading: 'Ва-ка-ри-ма-ши-та', mn: 'Ойлголоо', en: 'I understand', exTarget: 'はい、よくわかりました。', exMn: 'Тийм ээ, сайн ойлголоо.', exEn: 'Yes, I understood well.' },
      { catMn: 'Салах ёс', catEn: 'Farewells', target: 'また明日', reading: 'Ма-та а-ши-та', mn: 'Маргааш уулзъя', en: 'See you tomorrow', exTarget: 'じゃあ、また明日ね！', exMn: 'За, маргааш уулзъя!', exEn: 'See you tomorrow!' }
    ]
  },
  {
    code: 'zh',
    flag: '🇨🇳',
    nameMn: 'Хятад хэл',
    nameEn: 'Chinese (Mandarin)',
    nativeName: '中文',
    locale: 'zh-CN',
    tipMn: 'Хятад хэл нь 4 үндсэн өнгөтэй тул үгийн утгыг өнгөөр нь ялгаж сонсох дадлага хийгээрэй.',
    tipEn: 'Mandarin Chinese uses four main tones—matching tone contour changes word meaning.',
    words: [
      { catMn: 'Мэндчилгээ', catEn: 'Greetings', target: '你好', reading: 'Ни хао', mn: 'Сайн байна уу', en: 'Hello', exTarget: '你好，很高兴认识你！', exMn: 'Сайн уу, танилцсандаа баяртай байна!', exEn: 'Hello, nice to meet you!' },
      { catMn: 'Талархал', catEn: 'Gratitude', target: '谢谢', reading: 'Шиэ шиэ', mn: 'Баярлалаа', en: 'Thank you', exTarget: '非常谢谢你的帮助。', exMn: 'Тусалсанд маш их баярлалаа.', exEn: 'Thank you very much for your help.' },
      { catMn: 'Эелдэг үг', catEn: 'Politeness', target: '对不起', reading: 'Дүй бүү чи', mn: 'Уучлаарай', en: 'I am sorry', exTarget: '对不起，我迟到了。', exMn: 'Уучлаарай, би хоцорчихлоо.', exEn: 'Sorry, I am late.' },
      { catMn: 'Хариулт', catEn: 'Responses', target: '没关系', reading: 'Мэй гуан ши', mn: 'Зүгээр ээ', en: 'No problem', exTarget: '没关系，别担心。', exMn: 'Зүгээр ээ, санаа бүү зов.', exEn: 'No problem, don’t worry.' },
      { catMn: 'Хоол унд', catEn: 'Food & Drink', target: '请给我水', reading: 'Чин гэй во шүй', mn: 'Ус өгөөч', en: 'Please give me water', exTarget: '服务员，请给我一杯水。', exMn: 'Зөөгч өө, нэг аяга ус өгөөч.', exEn: 'Please give me a glass of water.' },
      { catMn: 'Хоол унд', catEn: 'Food & Drink', target: '很好吃', reading: 'Хэн хао чи', mn: 'Маш амттай', en: 'Very delicious', exTarget: '中国菜很好吃。', exMn: 'Хятад хоол маш амттай.', exEn: 'Chinese food is very delicious.' },
      { catMn: 'Худалдаа', catEn: 'Shopping', target: '多少钱', reading: 'Дүо шао чиэн', mn: 'Ямар үнэтэй вэ?', en: 'How much does it cost?', exTarget: '请问，这个多少钱？', exMn: 'Уучлаарай, энэ хэд вэ?', exEn: 'Excuse me, how much is this?' },
      { catMn: 'Аялал', catEn: 'Travel', target: '在哪里', reading: 'Зай на ли', mn: 'Хаана байдаг вэ?', en: 'Where is it?', exTarget: '地铁站在哪里？', exMn: 'Метроны буудал хаана вэ?', exEn: 'Where is the subway station?' },
      { catMn: 'Тусламж', catEn: 'Help', target: '请帮帮我', reading: 'Чин бан бан во', mn: 'Надад туслаач', en: 'Please help me', exTarget: '请问，你可以帮帮我吗？', exMn: 'Уучлаарай, надад туслах уу?', exEn: 'Excuse me, could you help me?' },
      { catMn: 'Салах ёс', catEn: 'Farewells', target: '再见', reading: 'Зай жиэн', mn: 'Баяртай', en: 'Goodbye', exTarget: '明天见，再见！', exMn: 'Маргааш уулзъя, баяртай!', exEn: 'See you tomorrow, goodbye!' }
    ]
  },
  {
    code: 'de',
    flag: '🇩🇪',
    nameMn: 'Герман хэл',
    nameEn: 'German',
    nativeName: 'Deutsch',
    locale: 'de-DE',
    tipMn: "Герман хэлэнд бүх нэр үг том үсгээр эхэлдэг бөгөөд 'Sie' хэлбэрээр хүндэтгэн харилцдаг.",
    tipEn: "All German nouns are capitalized, and 'Sie' is used for polite formal address.",
    words: [
      { catMn: 'Мэндчилгээ', catEn: 'Greetings', target: 'Guten Morgen', reading: 'Гүтэн Моргэн', mn: 'Өглөөний мэнд', en: 'Good morning', exTarget: 'Guten Morgen, wie geht es Ihnen?', exMn: 'Өглөөний мэнд, та сайн байна уу?', exEn: 'Good morning, how are you?' },
      { catMn: 'Талархал', catEn: 'Gratitude', target: 'Vielen Dank', reading: 'Фийлэн Данк', mn: 'Маш их баярлалаа', en: 'Thank you very much', exTarget: 'Vielen Dank für Ihre Hilfe!', exMn: 'Тусалсанд баярлалаа!', exEn: 'Thank you very much for your help!' },
      { catMn: 'Эелдэг үг', catEn: 'Politeness', target: 'Entschuldigung', reading: 'Энтшүлдигүнг', mn: 'Уучлаарай', en: 'Excuse me', exTarget: 'Entschuldigung, wo ist der Bahnhof?', exMn: 'Уучлаарай, буудал хаана вэ?', exEn: 'Excuse me, where is the station?' },
      { catMn: 'Танилцуулга', catEn: 'Introductions', target: 'Freut mich', reading: 'Фройт мих', mn: 'Танилцахад таатай байна', en: 'Nice to meet you', exTarget: 'Hallo, ich heiße Bat. Freut mich!', exMn: 'Сайн уу, намайг Бат гэдэг. Таатай байна!', exEn: 'Hello, my name is Bat!' },
      { catMn: 'Хоол унд', catEn: 'Food & Drink', target: 'Wasser, bitte', reading: 'Вассар, биттэ', mn: 'Ус өгөөч', en: 'Water, please', exTarget: 'Ein Glas Wasser, bitte.', exMn: 'Нэг аяга ус өгөөч.', exEn: 'A glass of water, please.' },
      { catMn: 'Хоол унд', catEn: 'Food & Drink', target: 'Es schmeckt gut', reading: 'Эс шмэкт гүүт', mn: 'Амттай байна', en: 'It tastes good', exTarget: 'Das Essen schmeckt sehr gut!', exMn: 'Хоол маш амттай байна!', exEn: 'The food tastes very good!' },
      { catMn: 'Худалдаа', catEn: 'Shopping', target: 'Wie viel kostet das?', reading: 'Вий фийл костэт дас', mn: 'Энэ ямар үнэтэй вэ?', en: 'How much is this?', exTarget: 'Entschuldigung, wie viel kostet das?', exMn: 'Уучлаарай, энэ хэд вэ?', exEn: 'Excuse me, how much is this?' },
      { catMn: 'Аялал', catEn: 'Travel', target: 'Wo ist das Hotel?', reading: 'Во ист дас хотэл', mn: 'Зочид буудал хаана вэ?', en: 'Where is the hotel?', exTarget: 'Wo ist das Hotel?', exMn: 'Зочид буудал хаана вэ?', exEn: 'Where is the hotel?' },
      { catMn: 'Хариулт', catEn: 'Responses', target: 'Ich verstehe', reading: 'Их фэрштээ-э', mn: 'Би ойлгож байна', en: 'I understand', exTarget: 'Ja, ich verstehe alles.', exMn: 'Тийм ээ, би бүгдийг ойлголоо.', exEn: 'Yes, I understand everything.' },
      { catMn: 'Салах ёс', catEn: 'Farewells', target: 'Auf Wiedersehen', reading: 'Ауф Вийдэрзээ-эн', mn: 'Баяртай', en: 'Goodbye', exTarget: 'Vielen Dank und auf Wiedersehen!', exMn: 'Баярлалаа, баяртай!', exEn: 'Thank you and goodbye!' }
    ]
  },
  {
    code: 'fr',
    flag: '🇫🇷',
    nameMn: 'Франц хэл',
    nameEn: 'French',
    nativeName: 'Français',
    locale: 'fr-FR',
    tipMn: "Франц хэлэнд уулзахдаа 'Bonjour', тусламж хүсэхдээ 'S'il vous plaît' гэх нь их эелдэг.",
    tipEn: "In France, always start conversations with 'Bonjour' before asking a question.",
    words: [
      { catMn: 'Мэндчилгээ', catEn: 'Greetings', target: 'Bonjour', reading: 'Бонжүр', mn: 'Өдрийн мэнд', en: 'Hello / Good day', exTarget: 'Bonjour, comment allez-vous ?', exMn: 'Сайн байна уу, та сайн уу?', exEn: 'Hello, how are you?' },
      { catMn: 'Талархал', catEn: 'Gratitude', target: 'Merci beaucoup', reading: 'Мэрси бокүү', mn: 'Маш их баярлалаа', en: 'Thank you very much', exTarget: 'Merci beaucoup pour votre aide.', exMn: 'Тусалсанд маш их баярлалаа.', exEn: 'Thank you very much for your help.' },
      { catMn: 'Эелдэг үг', catEn: 'Politeness', target: 'Excusez-moi', reading: 'Экскүзэ мүа', mn: 'Уучлаарай', en: 'Excuse me', exTarget: 'Excusez-moi, où est le métro ?', exMn: 'Уучлаарай, метро хаана вэ?', exEn: 'Excuse me, where is the metro?' },
      { catMn: 'Танилцуулга', catEn: 'Introductions', target: 'Enchanté', reading: 'Аншантэ', mn: 'Танилцахад таатай байна', en: 'Nice to meet you', exTarget: "Je m'appelle Bat, enchanté.", exMn: 'Намайг Бат гэдэг, таатай байна.', exEn: 'My name is Bat, nice to meet you.' },
      { catMn: 'Хоол унд', catEn: 'Food & Drink', target: "De l'eau, s'il vous plaît", reading: 'Дө лөү сил вү плэ', mn: 'Ус өгөөч', en: 'Water, please', exTarget: "Un verre d'eau, s'il vous plaît.", exMn: 'Нэг аяга ус өгнө үү.', exEn: 'A glass of water, please.' },
      { catMn: 'Хоол унд', catEn: 'Food & Drink', target: "C'est délicieux", reading: 'Сэ дэлисиө', mn: 'Маш амттай байна', en: 'It is delicious', exTarget: 'Ce croissant est délicieux !', exMn: 'Энэ круассан маш амттай байна!', exEn: 'This croissant is delicious!' },
      { catMn: 'Худалдаа', catEn: 'Shopping', target: 'Combien ça coûte ?', reading: 'Комбиан са күүт', mn: 'Ямар үнэтэй вэ?', en: 'How much is it?', exTarget: 'Pardon, combien ça coûte ?', exMn: 'Уучлаарай, энэ хэд вэ?', exEn: 'How much does this cost?' },
      { catMn: 'Аялал', catEn: 'Travel', target: 'Où est la gare ?', reading: 'Ү э ла гар', mn: 'Буудал хаана вэ?', en: 'Where is the station?', exTarget: "Où est la gare, s'il vous plaît ?", exMn: 'Буудал хаана вэ?', exEn: 'Where is the station, please?' },
      { catMn: 'Хариулт', catEn: 'Responses', target: 'Je comprends', reading: 'Жө компран', mn: 'Би ойлгож байна', en: 'I understand', exTarget: 'Oui, je comprends très bien.', exMn: 'Тийм ээ, маш сайн ойлголоо.', exEn: 'Yes, I understand very well.' },
      { catMn: 'Салах ёс', catEn: 'Farewells', target: 'Au revoir', reading: 'О рөвүар', mn: 'Баяртай', en: 'Goodbye', exTarget: 'Bonne journée et au revoir !', exMn: 'Өдрийг сайхан өнгөрүүлээрэй, баяртай!', exEn: 'Have a nice day and goodbye!' }
    ]
  },
  {
    code: 'ru',
    flag: '🇷🇺',
    nameMn: 'Орос хэл',
    nameEn: 'Russian',
    nativeName: 'Русский',
    locale: 'ru-RU',
    tipMn: "Орос хэлэнд танихгүй хүнд 'Здравствуйте', найздаа 'Привет' гэж мэндчилдэг.",
    tipEn: "Use 'Здравствуйте' for polite greetings and 'Привет' among friends.",
    words: [
      { catMn: 'Мэндчилгээ', catEn: 'Greetings', target: 'Здравствуйте', reading: 'Здравствүйтэ', mn: 'Сайн байна уу', en: 'Hello (formal)', exTarget: 'Здравствуйте! Как ваши дела?', exMn: 'Сайн байна уу! Ажил сайн уу?', exEn: 'Hello! How are you?' },
      { catMn: 'Мэндчилгээ', catEn: 'Greetings', target: 'Доброе утро', reading: 'Доброе үтро', mn: 'Өглөөний мэнд', en: 'Good morning', exTarget: 'Доброе утро! Хорошего дня!', exMn: 'Өглөөний мэнд! Сайхан өдөр байг!', exEn: 'Good morning! Have a nice day!' },
      { catMn: 'Талархал', catEn: 'Gratitude', target: 'Большое спасибо', reading: 'Большое спасибо', mn: 'Маш их баярлалаа', en: 'Thank you very much', exTarget: 'Большое спасибо за помощь!', exMn: 'Тусалсанд баярлалаа!', exEn: 'Thank you for your help!' },
      { catMn: 'Эелдэг үг', catEn: 'Politeness', target: 'Извините, пожалуйста', reading: 'Извините, пожалуйста', mn: 'Уучлаарай', en: 'Excuse me', exTarget: 'Извините, пожалуйста, где метро?', exMn: 'Уучлаарай, метро хаана вэ?', exEn: 'Excuse me, where is the metro?' },
      { catMn: 'Танилцуулга', catEn: 'Introductions', target: 'Очень приятно', reading: 'Очень приятно', mn: 'Танилцахад таатай байна', en: 'Nice to meet you', exTarget: 'Меня зовут Бат. Очень приятно!', exMn: 'Намайг Бат гэдэг. Таатай байна!', exEn: 'My name is Bat. Nice to meet you!' },
      { catMn: 'Хоол унд', catEn: 'Food & Drink', target: 'Воду, пожалуйста', reading: 'Воду, пожалуйста', mn: 'Ус өгөөч', en: 'Water, please', exTarget: 'Дайте, пожалуйста, стакан воды.', exMn: 'Нэг аяга ус өгөөч.', exEn: 'Please give me a glass of water.' },
      { catMn: 'Хоол унд', catEn: 'Food & Drink', target: 'Очень вкусно', reading: 'Очень вкуснo', mn: 'Маш амттай байна', en: 'Very delicious', exTarget: 'Этот борщ очень вкусный!', exMn: 'Энэ борщ маш амттай байна!', exEn: 'This borscht is very delicious!' },
      { catMn: 'Худалдаа', catEn: 'Shopping', target: 'Сколько это стоит?', reading: 'Сколько это стоит', mn: 'Энэ ямар үнэтэй вэ?', en: 'How much is this?', exTarget: 'Скажите, сколько это стоит?', exMn: 'Хэлээд өгөөч, энэ хэд вэ?', exEn: 'How much does this cost?' },
      { catMn: 'Аялал', catEn: 'Travel', target: 'Где вокзал?', reading: 'Где вокзал', mn: 'Буудал хаана вэ?', en: 'Where is the station?', exTarget: 'Подскажите, где вокзал?', exMn: 'Буудал хаана вэ?', exEn: 'Where is the station?' },
      { catMn: 'Салах ёс', catEn: 'Farewells', target: 'До свидания', reading: 'До свидания', mn: 'Баяртай', en: 'Goodbye', exTarget: 'Всего доброго, до свидания!', exMn: 'Сайн сайхныг хүсье, баяртай!', exEn: 'All the best, goodbye!' }
    ]
  },
  {
    code: 'es',
    flag: '🇪🇸',
    nameMn: 'Испани хэл',
    nameEn: 'Spanish',
    nativeName: 'Español',
    locale: 'es-ES',
    tipMn: 'Испани хэлэнд асуух болон анхаарлын тэмдгийг өгүүлбэрийн эхэнд ч бас эсрэгээр нь (¿, ¡) тавьдаг.',
    tipEn: 'Spanish places inverted punctuation (¿, ¡) at the start of questions and exclamations.',
    words: [
      { catMn: 'Мэндчилгээ', catEn: 'Greetings', target: 'Buenos días', reading: 'Бүэнос диас', mn: 'Өглөөний мэнд', en: 'Good morning', exTarget: '¡Buenos días! ¿Cómo está?', exMn: 'Өглөөний мэнд! Та сайн уу?', exEn: 'Good morning! How are you?' },
      { catMn: 'Талархал', catEn: 'Gratitude', target: 'Muchas gracias', reading: 'Мүчас грасиас', mn: 'Маш их баярлалаа', en: 'Thank you very much', exTarget: 'Muchas gracias por su ayuda.', exMn: 'Тусалсанд баярлалаа.', exEn: 'Thank you for your help.' },
      { catMn: 'Эелдэг үг', catEn: 'Politeness', target: 'Disculpe', reading: 'Дискүлпэ', mn: 'Уучлаарай', en: 'Excuse me', exTarget: 'Disculpe, ¿dónde está el baño?', exMn: 'Уучлаарай, ариун цэврийн өрөө хаана вэ?', exEn: 'Excuse me, where is the bathroom?' },
      { catMn: 'Танилцуулга', catEn: 'Introductions', target: 'Mucho gusto', reading: 'Мүчо гүсто', mn: 'Танилцахад таатай байна', en: 'Nice to meet you', exTarget: 'Me llamo Bat, mucho gusto.', exMn: 'Намайг Бат гэдэг, таатай байна.', exEn: 'My name is Bat, nice to meet you.' },
      { catMn: 'Хоол унд', catEn: 'Food & Drink', target: 'Agua, por favor', reading: 'Агүа, пор фавор', mn: 'Ус өгөөч', en: 'Water, please', exTarget: 'Un vaso de agua, por favor.', exMn: 'Нэг аяга ус өгөөч.', exEn: 'A glass of water, please.' },
      { catMn: 'Хоол унд', catEn: 'Food & Drink', target: '¡Qué rico!', reading: 'Кэ рико', mn: 'Ямар амттай юм бэ!', en: 'How delicious!', exTarget: 'Esta paella está muy rica.', exMn: 'Энэ хоол үнэхээр амттай байна.', exEn: 'This food is delicious.' },
      { catMn: 'Худалдаа', catEn: 'Shopping', target: '¿Cuánto cuesta?', reading: 'Күанто күэста', mn: 'Ямар үнэтэй вэ?', en: 'How much is it?', exTarget: 'Por favor, ¿cuánto cuesta esto?', exMn: 'Уучлаарай, энэ хэд вэ?', exEn: 'How much is this?' },
      { catMn: 'Аялал', catEn: 'Travel', target: '¿Dónde está la estación?', reading: 'Дондэ эста ла эстасион', mn: 'Буудал хаана вэ?', en: 'Where is the station?', exTarget: 'Disculpe, ¿dónde está la estación?', exMn: 'Уучлаарай, буудал хаана вэ?', exEn: 'Where is the station?' },
      { catMn: 'Хариулт', catEn: 'Responses', target: 'No entiendo', reading: 'Но энтиэндо', mn: 'Би ойлгохгүй байна', en: "I don't understand", exTarget: 'Lo siento, no entiendo bien.', exMn: 'Уучлаарай, сайн ойлгосонгүй.', exEn: "Sorry, I don't understand well." },
      { catMn: 'Салах ёс', catEn: 'Farewells', target: 'Hasta luego', reading: 'Аста лүэго', mn: 'Дараа уулзъя', en: 'See you later', exTarget: '¡Muchas gracias, hasta luego!', exMn: 'Их баярлалаа, дараа уулзъя!', exEn: 'Thank you, see you later!' }
    ]
  },
  {
    code: 'tr',
    flag: '🇹🇷',
    nameMn: 'Түрк хэл',
    nameEn: 'Turkish',
    nativeName: 'Türkçe',
    locale: 'tr-TR',
    tipMn: 'Түрк хэл нь монгол хэлтэй адил залгамал бүтэцтэй, өгүүлбэрийн дараалал төстэй!',
    tipEn: 'Turkish is agglutinative with Subject-Object-Verb word order and vowel harmony.',
    words: [
      { catMn: 'Мэндчилгээ', catEn: 'Greetings', target: 'Merhaba', reading: 'Мэрхаба', mn: 'Сайн байна уу', en: 'Hello', exTarget: 'Merhaba, nasılsınız?', exMn: 'Сайн байна уу, та сайн уу?', exEn: 'Hello, how are you?' },
      { catMn: 'Талархал', catEn: 'Gratitude', target: 'Teşekkür ederim', reading: 'Тэшэккүр эдэрим', mn: 'Баярлалаа', en: 'Thank you', exTarget: 'Yardımınız için teşekkür ederim.', exMn: 'Тусалсанд баярлалаа.', exEn: 'Thank you for your help.' },
      { catMn: 'Эелдэг үг', catEn: 'Politeness', target: 'Affedersiniz', reading: 'Аффэдэрсиниз', mn: 'Уучлаарай', en: 'Excuse me', exTarget: 'Affedersiniz, durak nerede?', exMn: 'Уучлаарай, буудал хаана вэ?', exEn: 'Excuse me, where is the stop?' },
      { catMn: 'Танилцуулга', catEn: 'Introductions', target: 'Memnun oldum', reading: 'Мэмнүн олдүм', mn: 'Танилцахад таатай байна', en: 'Nice to meet you', exTarget: 'Benim adım Bat, memnun oldum.', exMn: 'Миний нэр Бат, таатай байна.', exEn: 'My name is Bat, nice to meet you.' },
      { catMn: 'Хоол унд', catEn: 'Food & Drink', target: 'Su lütfen', reading: 'Сү лүтфэн', mn: 'Ус өгөөч', en: 'Water, please', exTarget: 'Bir bardak su alabilir miyim?', exMn: 'Нэг аяга ус авч болох уу?', exEn: 'May I have a glass of water?' },
      { catMn: 'Хоол унд', catEn: 'Food & Drink', target: 'Çok lezzetli', reading: 'Чок лэззэтли', mn: 'Маш амттай', en: 'Very delicious', exTarget: 'Bu yemek çok lezzetli!', exMn: 'Энэ хоол маш амттай байна!', exEn: 'This food is very delicious!' },
      { catMn: 'Худалдаа', catEn: 'Shopping', target: 'Ne kadar?', reading: 'Нэ кадар', mn: 'Ямар үнэтэй вэ?', en: 'How much?', exTarget: 'Bu ne kadar acaba?', exMn: 'Энэ хэд бол?', exEn: 'How much is this?' },
      { catMn: 'Аялал', catEn: 'Travel', target: 'Nerede?', reading: 'Нэрэдэ', mn: 'Хаана вэ?', en: 'Where is it?', exTarget: 'Tren istasyonu nerede?', exMn: 'Галт тэрэгний буудал хаана вэ?', exEn: 'Where is the train station?' },
      { catMn: 'Хариулт', catEn: 'Responses', target: 'Anlıyorum', reading: 'Анлыёорүм', mn: 'Би ойлгож байна', en: 'I understand', exTarget: 'Evet, şimdi çok iyi anlıyorum.', exMn: 'Тийм ээ, сайн ойлголоо.', exEn: 'Yes, I understand well.' },
      { catMn: 'Салах ёс', catEn: 'Farewells', target: 'Görüşürüz', reading: 'Гөрүшүрүз', mn: 'Удахгүй уулзъя', en: 'See you soon', exTarget: 'İyi günler, görüşürüz!', exMn: 'Сайхан өдөр байг, уулзъя!', exEn: 'Have a good day, see you!' }
    ]
  },
  {
    code: 'kk',
    flag: '🇰🇿',
    nameMn: 'Казах хэл',
    nameEn: 'Kazakh',
    nativeName: 'Қазақша',
    locale: 'kk-KZ',
    tipMn: 'Казах хэл нь түрэг язгуурын хэл бөгөөд монгол хэлтэй олон ижил соёл, үг хэллэгтэй.',
    tipEn: 'Kazakh is a Turkic language rich in hospitality phrases and nomadic heritage.',
    words: [
      { catMn: 'Мэндчилгээ', catEn: 'Greetings', target: 'Сәлеметсіз бе', reading: 'Сэлэмэтсиз бэ', mn: 'Сайн байна уу', en: 'Hello (polite)', exTarget: 'Сәлеметсіз бе! Қалыңыз қалай?', exMn: 'Сайн байна уу! Бие тань сайн уу?', exEn: 'Hello! How are you?' },
      { catMn: 'Талархал', catEn: 'Gratitude', target: 'Көп рақмет', reading: 'Көп рахмэт', mn: 'Маш их баярлалаа', en: 'Thank you very much', exTarget: 'Көмегіңізге көп рақмет!', exMn: 'Тусалсанд баярлалаа!', exEn: 'Thank you for your help!' },
      { catMn: 'Эелдэг үг', catEn: 'Politeness', target: 'Кешіріңіз', reading: 'Кэшириниз', mn: 'Уучлаарай', en: 'Excuse me', exTarget: 'Кешіріңіз, вокзал қайда?', exMn: 'Уучлаарай, буудал хаана вэ?', exEn: 'Excuse me, where is the station?' },
      { catMn: 'Танилцуулга', catEn: 'Introductions', target: 'Танысқаныма қуаныштымын', reading: 'Танысканыма куаныштымын', mn: 'Танилцахад таатай байна', en: 'Nice to meet you', exTarget: 'Менің атым Бат, танысқаныма қуаныштымын.', exMn: 'Миний нэр Бат, таатай байна.', exEn: 'My name is Bat, nice to meet you.' },
      { catMn: 'Хоол унд', catEn: 'Food & Drink', target: 'Су беріңізші', reading: 'Сү бэринизши', mn: 'Ус өгөөч', en: 'Water, please', exTarget: 'Бір стақан су беріңізші.', exMn: 'Нэг аяга ус өгөөч.', exEn: 'Please give me water.' },
      { catMn: 'Хоол унд', catEn: 'Food & Drink', target: 'Өте дәмді', reading: 'Өтэ дэмди', mn: 'Маш амттай', en: 'Very delicious', exTarget: 'Бұл шай өте дәмді екен!', exMn: 'Энэ цай маш амттай юм!', exEn: 'This tea is very delicious!' },
      { catMn: 'Худалдаа', catEn: 'Shopping', target: 'Қанша тұрады?', reading: 'Ханша түрады', mn: 'Ямар үнэтэй вэ?', en: 'How much is it?', exTarget: 'Мынау қанша тұрады?', exMn: 'Энэ хэд вэ?', exEn: 'How much does this cost?' },
      { catMn: 'Аялал', catEn: 'Travel', target: 'Қайда орналасқан?', reading: 'Хайда орналасхан', mn: 'Хаана байрладаг вэ?', en: 'Where is it?', exTarget: 'Мұражай қайда орналасқан?', exMn: 'Музей хаана байрладаг вэ?', exEn: 'Where is the museum?' },
      { catMn: 'Хариулт', catEn: 'Responses', target: 'Түсіндім', reading: 'Түсиндим', mn: 'Ойлголоо', en: 'I understood', exTarget: 'Иә, жақсы түсіндім.', exMn: 'Тийм ээ, сайн ойлголоо.', exEn: 'Yes, I understood well.' },
      { catMn: 'Салах ёс', catEn: 'Farewells', target: 'Сау болыңыз', reading: 'Сау болыныз', mn: 'Баяртай', en: 'Goodbye (polite)', exTarget: 'Рақмет, сау болыңыз!', exMn: 'Баярлалаа, баяртай!', exEn: 'Thank you, goodbye!' }
    ]
  },
  {
    code: 'mn',
    flag: '🇲🇳',
    nameMn: 'Монгол хэл',
    nameEn: 'Mongolian',
    nativeName: 'Монгол хэл',
    locale: 'mn-MN',
    tipMn: "Монгол хэлэнд хүнтэй анх уулзахдаа 'Сайн байна уу?' гэж мэндэлж, цай цүйгээр дайлах уламжлалтай.",
    tipEn: "Mongolian hospitality starts with 'Сайн байна уу?' and offering tea to guests.",
    words: [
      { catMn: 'Мэндчилгээ', catEn: 'Greetings', target: 'Сайн байна уу?', reading: 'Sain bain uu', mn: 'Сайн байна уу?', en: 'Hello / How are you?', exTarget: 'Сайн байна уу, та сайн явж байна уу?', exMn: 'Сайн байна уу?', exEn: 'Hello, are you doing well?' },
      { catMn: 'Талархал', catEn: 'Gratitude', target: 'Маш их баярлалаа', reading: 'Mash ikh bayarlalaa', mn: 'Маш их баярлалаа', en: 'Thank you very much', exTarget: 'Танд маш их баярлалаа!', exMn: 'Танд маш их баярлалаа!', exEn: 'Thank you very much!' },
      { catMn: 'Эелдэг үг', catEn: 'Politeness', target: 'Уучлаарай', reading: 'Uuchlaarai', mn: 'Уучлаарай', en: 'Excuse me / Sorry', exTarget: 'Уучлаарай, та надад туслахгүй юу?', exMn: 'Уучлаарай, тусалж чадах уу?', exEn: 'Excuse me, could you help me?' },
      { catMn: 'Танилцуулга', catEn: 'Introductions', target: 'Танилцахад таатай байна', reading: 'Taniltsakhad taatai baina', mn: 'Танилцахад таатай байна', en: 'Nice to meet you', exTarget: 'Намайг Бат гэдэг, танилцахад таатай байна.', exMn: 'Намайг Бат гэдэг.', exEn: 'My name is Bat, nice to meet you.' },
      { catMn: 'Хоол унд', catEn: 'Food & Drink', target: 'Сүүтэй цай', reading: 'Suutei tsai', mn: 'Сүүтэй цай', en: 'Mongolian milk tea', exTarget: 'Халуун сүүтэй цай уугаарай.', exMn: 'Халуун сүүтэй цай уугаарай.', exEn: 'Please have some hot milk tea.' },
      { catMn: 'Хоол унд', catEn: 'Food & Drink', target: 'Маш амттай байна', reading: 'Mash amttai baina', mn: 'Маш амттай байна', en: 'It is very delicious', exTarget: 'Энэ бууз үнэхээр амттай байна!', exMn: 'Энэ бууз үнэхээр амттай байна!', exEn: 'These buuz are really delicious!' },
      { catMn: 'Худалдаа', catEn: 'Shopping', target: 'Энэ хэд вэ?', reading: 'Ene khed ve', mn: 'Энэ хэд вэ?', en: 'How much is this?', exTarget: 'Уучлаарай, энэ малгай хэд вэ?', exMn: 'Энэ малгай хэд вэ?', exEn: 'Excuse me, how much is this hat?' },
      { catMn: 'Аялал', catEn: 'Travel', target: 'Хаана байдаг вэ?', reading: 'Khaana baidag ve', mn: 'Хаана байдаг вэ?', en: 'Where is it?', exTarget: 'Төв талбай хаана байдаг вэ?', exMn: 'Төв талбай хаана байдаг вэ?', exEn: 'Where is the central square?' },
      { catMn: 'Хариулт', catEn: 'Responses', target: 'Тийм ээ, ойлголоо', reading: 'Tiim ee, oilgoloo', mn: 'Тийм ээ, ойлголоо', en: 'Yes, I understand', exTarget: 'Тийм ээ, би сайн ойлголоо.', exMn: 'Би сайн ойлголоо.', exEn: 'Yes, I understood well.' },
      { catMn: 'Салах ёс', catEn: 'Farewells', target: 'Баяртай, дараа уулзъя', reading: 'Bayartai, daraa uulzya', mn: 'Баяртай, дараа уулзъя', en: 'Goodbye, see you later', exTarget: 'Аян замдаа сайн яваарай, баяртай!', exMn: 'Сайн яваарай, баяртай!', exEn: 'Have a safe trip, goodbye!' }
    ]
  }
];

const BADGE_DEFINITIONS = [
  { id: 'vocab_1', cat: 'vocab', tier: 'bronze', icon: '✨', titleMn: 'Анхны үг', titleEn: 'First Word', descMn: 'Эхний 1 үгийг флаш картаар бүрэн цээжлэх', descEn: 'Master your very first vocabulary word', target: 1 },
  { id: 'vocab_10', cat: 'vocab', tier: 'bronze', icon: '📘', titleMn: '10 үг сурсан', titleEn: '10 Words Learned', descMn: '10 үгийг бүрэн цээжилж үгсийн сангаа эхлүүлэх', descEn: 'Master 10 vocabulary words with flashcards', target: 10 },
  { id: 'vocab_25', cat: 'vocab', tier: 'silver', icon: '📚', titleMn: '25 үгийн сан', titleEn: '25 Words Collector', descMn: '25 үгийг цээжилж өдөр тутмын ярианд бэлэн болох', descEn: 'Master 25 words across your flashcard decks', target: 25 },
  { id: 'vocab_50', cat: 'vocab', tier: 'gold', icon: '🏅', titleMn: '50 үгийн баатар', titleEn: '50 Words Hero', descMn: '50 үгийг амжилттай цээжлэн баталгаажуулах', descEn: 'Master 50 vocabulary words in your decks', target: 50 },
  { id: 'vocab_100', cat: 'vocab', tier: 'emerald', icon: '💎', titleMn: '100 үг сурсан', titleEn: '100 Words Learned', descMn: '100 шинэ үгийг бүрэн цээжилж дээд амжилт тогтоох', descEn: 'Reach the 100 mastered vocabulary words milestone', target: 100 },
  { id: 'streak_3', cat: 'streak', tier: 'bronze', icon: '🔥', titleMn: '3 өдрийн цуваа', titleEn: '3-Day Streak', descMn: '3 өдөр дараалан хичээл хийж дадал хэвшүүлэх', descEn: 'Practice for 3 consecutive days', target: 3 },
  { id: 'streak_7', cat: 'streak', tier: 'gold', icon: '⚡', titleMn: '7 өдрийн цуваа', titleEn: '7-Day Streak', descMn: 'Бүтэн долоо хоног алгасалгүй давтах', descEn: 'Maintain a full 7-day learning streak', target: 7 },
  { id: 'streak_30', cat: 'streak', tier: 'emerald', icon: '👑', titleMn: '30 өдрийн тууштай', titleEn: '30-Day Legend', descMn: 'Сарын турш тасралтгүй өдөр бүр суралцах', descEn: 'Keep learning every day for 30 days straight', target: 30 },
  { id: 'lesson_1', cat: 'mastery', tier: 'bronze', icon: '🎯', titleMn: 'Анхны хичээл', titleEn: 'First Lesson', descMn: 'Эхний хичээлийг амжилттай дуусгах', descEn: 'Complete your first interactive lesson', target: 1 },
  { id: 'lesson_10', cat: 'mastery', tier: 'silver', icon: '🗺️', titleMn: '10 хичээлийн зам', titleEn: '10 Lessons Done', descMn: 'Нийт 10 хичээлийг амжилттай давах', descEn: 'Complete 10 lessons across languages', target: 10 },
  { id: 'polyglot_2', cat: 'mastery', tier: 'gold', icon: '🌐', titleMn: 'Олон хэлтэн', titleEn: 'Polyglot Spark', descMn: '2 ба түүнээс олон хэл дээр дасгал хийх', descEn: 'Earn XP or review cards in 2+ languages', target: 2 },
  { id: 'xp_500', cat: 'mastery', tier: 'emerald', icon: '🏆', titleMn: '500 XP Аянчин', titleEn: '500 XP Voyager', descMn: 'Нийт 500 оноо (XP) цуглуулах', descEn: 'Collect 500 total XP across your journey', target: 500 }
];

const MATH_TOPICS = [
  { id: 'arithmetic', emoji: '➕', mn: 'Тооцоолол', en: 'Arithmetic', subMn: 'Нэмэх, хасах, үржих, хуваах', subEn: 'Add, subtract, multiply, divide' },
  { id: 'fractions', emoji: '➗', mn: 'Бутархай ба %', en: 'Fractions & %', subMn: 'Хувь, энгийн ба аравтын бутархай', subEn: 'Percentages, fractions & decimals' },
  { id: 'algebra', emoji: '✖️', mn: 'Алгебр', en: 'Algebra', subMn: 'Шугаман тэгшитгэл, квадрат, язгуур', subEn: 'Equations, squares & roots' },
  { id: 'geometry', emoji: '📐', mn: 'Геометр', en: 'Geometry', subMn: 'Талбай, периметр, өнцөг, Пифагор', subEn: 'Area, perimeter, angles & Pythagoras' }
];

const MATH_FORMULAS = [
  { topic: 'arithmetic', titleMn: 'Үйлдлийн дараалал', titleEn: 'Order of Operations', formula: '( ) → aⁿ → × / ÷ → + / -', ex: '4 + 3 × 5 = 19', mn: 'Эхлээд хаалт, дараа нь зэрэг ба үржих/хуваах, эцэст нь нэмэх/хасах.', en: 'Parentheses first, then powers, multiplication/division, then addition/subtraction.' },
  { topic: 'fractions', titleMn: 'Хувь олох томьёо', titleEn: 'Percentage Formula', formula: 'p% of N = (p ÷ 100) × N', ex: '25% of 80 = 20', mn: '25% = 1/4, 50% = 1/2 тул цээжээр хурдан бодож болно.', en: '25% = 1/4 and 50% = 1/2 make quick mental shortcuts.' },
  { topic: 'algebra', titleMn: 'Шугаман тэгшитгэл', titleEn: 'Linear Equation', formula: 'ax + b = c → x = (c - b) / a', ex: '3x + 4 = 19 → x = 5', mn: 'Тогтмол тоог нөгөө тал руу эсрэг тэмдгээр шилжүүлж хуваана.', en: 'Move the constant to the opposite side and divide by a.' },
  { topic: 'geometry', titleMn: 'Пифагорын теорем', titleEn: 'Pythagorean Theorem', formula: 'a² + b² = c²', ex: '3² + 4² = 5² (25)', mn: 'Тэгш өнцөгт гурвалжны катетуудын квадратын нийлбэр гипотенузын квадраттай тэнцүү.', en: 'Sum of squared legs equals the squared hypotenuse.' }
];

function shuffleArray(list) {
  const arr = [...list];
  for (let i = arr.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [arr[i], arr[j]] = [arr[j], arr[i]];
  }
  return arr;
}

function randInt(min, max) {
  return Math.floor(Math.random() * (max - min + 1)) + min;
}

function intOptions(correct) {
  const set = new Set([correct]);
  const offsets = shuffleArray([-6, -4, -2, -1, 1, 2, 4, 6, 8, 10]);
  for (const off of offsets) {
    if (set.size >= 4) break;
    const val = correct + off;
    if (val >= 0 || correct < 0) set.add(val);
  }
  let extra = 3;
  while (set.size < 4) {
    set.add(correct + extra);
    extra += 3;
  }
  return shuffleArray([...set]).map(String);
}

function generateMathSet(topic, difficulty, count = 8) {
  const questions = [];
  for (let i = 0; i < count; i++) {
    const kind = i % 3;
    if (topic === 'arithmetic') {
      const mult = difficulty === 'easy' ? 1 : difficulty === 'medium' ? 2 : 4;
      if (kind === 0) {
        const a = randInt(10 * mult, 45 * mult);
        const b = randInt(8 * mult, 35 * mult);
        const ans = a + b;
        questions.push({
          expr: `${a} + ${b} = ?`,
          qMn: 'Нийлбэрийг олно уу:',
          qEn: 'Calculate the sum:',
          options: intOptions(ans),
          answer: String(ans),
          expMn: `${a} + ${b} = ${ans}.`,
          expEn: `${a} + ${b} = ${ans}.`
        });
      } else if (kind === 1) {
        const a = randInt(3 * mult, 11 + mult * 2);
        const b = randInt(3, 9 + mult);
        const c = difficulty === 'easy' ? 0 : randInt(4, 15);
        const ans = c + a * b;
        questions.push({
          expr: c === 0 ? `${a} × ${b} = ?` : `${c} + ${a} × ${b} = ?`,
          qMn: 'Илэрхийллийн утгыг олно уу:',
          qEn: 'Evaluate the expression:',
          options: intOptions(ans),
          answer: String(ans),
          expMn: c === 0 ? `${a} × ${b} = ${ans}.` : `Эхлээд ${a} × ${b} = ${a * b}, дараа нь ${c} + ${a * b} = ${ans}.`,
          expEn: c === 0 ? `${a} × ${b} = ${ans}.` : `Multiply first: ${a} × ${b} = ${a * b}, then add ${c} = ${ans}.`
        });
      } else {
        const b = randInt(3, 8 + mult);
        const q = randInt(4, 11 + mult * 2);
        const a = b * q;
        questions.push({
          expr: `${a} ÷ ${b} = ?`,
          qMn: 'Ногдворыг олно уу:',
          qEn: 'Divide to find the answer:',
          options: intOptions(q),
          answer: String(q),
          expMn: `${b} × ${q} = ${a} тул хариу нь ${q}.`,
          expEn: `Since ${b} × ${q} = ${a}, the answer is ${q}.`
        });
      }
    } else if (topic === 'fractions') {
      if (kind === 0) {
        const pctList = difficulty === 'easy' ? [10, 25, 50] : difficulty === 'medium' ? [15, 20, 30, 75] : [15, 35, 45, 60];
        const pct = pctList[randInt(0, pctList.length - 1)];
        const baseList = [40, 60, 80, 100, 120, 200];
        const base = baseList[randInt(0, baseList.length - 1)];
        const ans = Math.round((pct * base) / 100);
        questions.push({
          expr: `${pct}% of ${base} = ?`,
          qMn: 'Тооны хувийг олно уу:',
          qEn: 'Find the percentage:',
          options: intOptions(ans),
          answer: String(ans),
          expMn: `(${pct} ÷ 100) × ${base} = ${ans}.`,
          expEn: `(${pct} ÷ 100) × ${base} = ${ans}.`
        });
      } else if (kind === 1) {
        const denom = [4, 5, 7, 8, 9][randInt(0, 4)];
        const a = randInt(1, denom - 2);
        const b = randInt(1, denom - a);
        const ans = `${a + b}/${denom}`;
        const opts = shuffleArray([...new Set([ans, `${a + b + 1}/${denom}`, `${Math.max(1, a + b - 1)}/${denom}`, `${a + b}/${denom + 1}`])]);
        questions.push({
          expr: `${a}/${denom} + ${b}/${denom} = ?`,
          qMn: 'Бутархайг нэмнэ үү:',
          qEn: 'Add the fractions:',
          options: opts.slice(0, 4),
          answer: ans,
          expMn: `Хуваарь ижил тул (${a} + ${b})/${denom} = ${ans}.`,
          expEn: `Common denominator ${denom}: (${a} + ${b})/${denom} = ${ans}.`
        });
      } else {
        const price = [100, 120, 150, 200][randInt(0, 3)];
        const disc = difficulty === 'easy' ? 10 : difficulty === 'medium' ? 20 : 30;
        const finalP = price - (price * disc) / 100;
        questions.push({
          expr: `${price} - ${disc}% = ?`,
          qMn: `${price}₮ үнэтэй бараа ${disc}% хямдарвал хэд болох вэ?`,
          qEn: `A ${price} item is ${disc}% off. Final price?`,
          options: intOptions(finalP),
          answer: String(finalP),
          expMn: `${disc}% хямдрал = ${(price * disc) / 100}. Үлдэх үнэ = ${finalP}.`,
          expEn: `Discount is ${(price * disc) / 100}, so final price = ${finalP}.`
        });
      }
    } else if (topic === 'algebra') {
      if (kind === 0) {
        const a = difficulty === 'easy' ? 1 : randInt(2, difficulty === 'medium' ? 6 : 9);
        const x = randInt(3, 14);
        const b = randInt(2, 16);
        const c = a * x + b;
        questions.push({
          expr: a === 1 ? `x + ${b} = ${c}` : `${a}x + ${b} = ${c}`,
          qMn: 'x-ийн утгыг олно уу:',
          qEn: 'Solve for x:',
          options: intOptions(x),
          answer: String(x),
          expMn: a === 1 ? `x = ${c} - ${b} = ${x}.` : `${a}x = ${c - b}, тиймээс x = ${x}.`,
          expEn: a === 1 ? `x = ${c} - ${b} = ${x}.` : `${a}x = ${c - b}, so x = ${x}.`
        });
      } else if (kind === 1) {
        const n = randInt(4, difficulty === 'easy' ? 10 : 15);
        const sq = n * n;
        questions.push({
          expr: difficulty === 'hard' ? `√${sq} + 5 = ?` : `${n}² = ?`,
          qMn: 'Утгыг олно уу:',
          qEn: 'Evaluate:',
          options: intOptions(difficulty === 'hard' ? n + 5 : sq),
          answer: String(difficulty === 'hard' ? n + 5 : sq),
          expMn: difficulty === 'hard' ? `√${sq} = ${n}, ${n} + 5 = ${n + 5}.` : `${n} × ${n} = ${sq}.`,
          expEn: difficulty === 'hard' ? `√${sq} = ${n}, ${n} + 5 = ${n + 5}.` : `${n} × ${n} = ${sq}.`
        });
      } else {
        const a = randInt(2, 7);
        const x = randInt(4, 13);
        const b = randInt(2, 9);
        const c = a * x - b;
        questions.push({
          expr: `${a}x - ${b} = ${c}`,
          qMn: 'Тэгшитгэл бодож x-ийг олно уу:',
          qEn: 'Solve for x:',
          options: intOptions(x),
          answer: String(x),
          expMn: `${a}x = ${c + b} → x = ${x}.`,
          expEn: `${a}x = ${c + b} → x = ${x}.`
        });
      }
    } else {
      // Geometry
      if (kind === 0) {
        const a = randInt(4, difficulty === 'easy' ? 12 : 18);
        const b = randInt(3, 12);
        const area = a * b;
        questions.push({
          expr: `a = ${a}, b = ${b} → S = ?`,
          qMn: 'Тэгш өнцөгтийн талбайг олно уу:',
          qEn: 'Find the area of the rectangle:',
          options: intOptions(area),
          answer: String(area),
          expMn: `S = a × b = ${a} × ${b} = ${area}.`,
          expEn: `Area S = ${a} × ${b} = ${area}.`
        });
      } else if (kind === 1) {
        const a1 = randInt(35, 75);
        const a2 = randInt(40, 75);
        const a3 = 180 - a1 - a2;
        const opts = intOptions(a3).map((v) => `${v}°`);
        questions.push({
          expr: `∠A = ${a1}°, ∠B = ${a2}°, ∠C = ?`,
          qMn: 'Гурвалжны гурав дахь өнцгийг олно уу:',
          qEn: 'Find the missing angle:',
          options: opts,
          answer: `${a3}°`,
          expMn: `180° - ${a1}° - ${a2}° = ${a3}°.`,
          expEn: `180° - ${a1}° - ${a2}° = ${a3}°.`,
        });
      } else {
        const triples = [[3, 4, 5], [6, 8, 10], [5, 12, 13], [8, 15, 17]];
        const t = triples[randInt(0, triples.length - 1)];
        questions.push({
          expr: `a = ${t[0]}, b = ${t[1]} → c = ?`,
          qMn: 'Тэгш өнцөгт гурвалжны гипотенуз c-г олно уу:',
          qEn: 'Find hypotenuse c:',
          options: intOptions(t[2]),
          answer: String(t[2]),
          expMn: `${t[0]}² + ${t[1]}² = ${t[2]}² → c = ${t[2]}.`,
          expEn: `${t[0]}² + ${t[1]}² = ${t[2]}² → c = ${t[2]}.`
        });
      }
    }
  }
  return questions;
}

globalThis.NomadicLingoData = {
  UI_TEXT,
  LANGUAGES,
  BADGE_DEFINITIONS,
  MATH_TOPICS,
  MATH_FORMULAS,
  shuffleArray,
  generateMathSet
};
