const {
  UI_TEXT,
  LANGUAGES,
  BADGE_DEFINITIONS,
  MATH_TOPICS,
  MATH_FORMULAS,
  shuffleArray,
  generateMathSet
} = globalThis.NomadicLingoData;

function escapeHtml(str) {
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;');
}

const STORAGE_KEY = 'nomadiclingo_web_v1';

const defaultState = () => ({
  uiLang: 'mn',
  theme: 'system', // 'system' | 'light' | 'dark'
  activeSubject: 'en', // language code or 'math'
  tab: 'lessons', // 'lessons' | 'cards' | 'tutor' | 'profile'
  dailyGoalXp: 50,
  todayXp: 0,
  todayDate: todayKey(),
  totalXp: 0,
  streakDays: 1,
  lastOpenAt: Date.now(),
  reminderEnabled: false,
  lastNotifiedAt: 0,
  completedLessons: {}, // { [langCode]: [stageIndex, ...] }
  langXp: {}, // { [langCode]: xp }
  masteredWords: {}, // { `${langCode}:${wordIndex}`: true }
  reviewedWords: {}, // { `${langCode}:${wordIndex}`: true }
  seenBadges: []
});

function todayKey() {
  const d = new Date();
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
}

function loadState() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return defaultState();
    const parsed = JSON.parse(raw);
    const merged = { ...defaultState(), ...parsed };
    const today = todayKey();
    if (merged.todayDate !== today) {
      // Check consecutive day streak
      const prev = new Date(merged.todayDate);
      const curr = new Date(today);
      const diffDays = Math.round((curr - prev) / 86400000);
      if (diffDays === 1) {
        merged.streakDays = (merged.streakDays || 1) + 1;
      } else if (diffDays > 1) {
        merged.streakDays = 1;
      }
      merged.todayDate = today;
      merged.todayXp = 0;
    }
    return merged;
  } catch {
    return defaultState();
  }
}

let state = loadState();
let session = {
  quiz: null, // { kind: 'lang' | 'math', stageIdx?, questions, idx, selected, checked, correctCount }
  cardIndex: 0,
  cardFlipped: false,
  cardFilter: 'all',
  mathTopic: 'arithmetic',
  mathDifficulty: 'easy',
  chatHistory: [],
  badgeFilter: 'all'
};

function saveState() {
  state.lastOpenAt = Date.now();
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  } catch {
    // Ignore storage quota errors in restricted browsing modes
  }
}

function t() {
  return UI_TEXT[state.uiLang] || UI_TEXT.mn;
}

function getLang(code = state.activeSubject) {
  return LANGUAGES.find((l) => l.code === code) || LANGUAGES[0];
}

function speakText(text, locale = 'en-US') {
  if (!('speechSynthesis' in window) || !text) return;
  try {
    window.speechSynthesis.cancel();
    const utt = new SpeechSynthesisUtterance(text);
    utt.lang = locale;
    utt.rate = 0.92;
    window.speechSynthesis.speak(utt);
  } catch {
    // Graceful no-op on browsers without speech voices
  }
}

function awardXp(amount, langCode) {
  state.totalXp += amount;
  state.todayXp += amount;
  if (langCode) {
    state.langXp[langCode] = (state.langXp[langCode] || 0) + amount;
  }
  saveState();
  checkAndNotifyNewBadges();
}

function evaluateBadges() {
  const masteredCount = Object.keys(state.masteredWords).filter((k) => state.masteredWords[k]).length;
  const totalLessons = Object.entries(state.completedLessons)
    .filter(([code]) => code !== 'math')
    .reduce((sum, [, stages]) => sum + (Array.isArray(stages) ? stages.length : 0), 0);

  const activeLangSet = new Set();
  Object.entries(state.langXp).forEach(([code, xp]) => {
    if (code !== 'math' && xp > 0) activeLangSet.add(code);
  });
  Object.keys(state.reviewedWords).forEach((key) => {
    const code = key.split(':')[0];
    if (code && code !== 'math') activeLangSet.add(code);
  });

  return BADGE_DEFINITIONS.map((def) => {
    let current = 0;
    if (def.cat === 'vocab') current = masteredCount;
    else if (def.cat === 'streak') current = state.streakDays;
    else if (def.id === 'polyglot_2') current = activeLangSet.size;
    else if (def.id === 'xp_500') current = state.totalXp;
    else current = totalLessons;
    return {
      ...def,
      current,
      unlocked: current >= def.target,
      pct: Math.min(100, Math.round((current / def.target) * 100))
    };
  });
}

function showToast(msg) {
  const el = document.getElementById('toastBanner');
  if (!el) return;
  el.textContent = msg;
  el.classList.remove('hidden');
  clearTimeout(showToast._timer);
  showToast._timer = setTimeout(() => el.classList.add('hidden'), 3600);
}

function checkAndNotifyNewBadges() {
  const evaluated = evaluateBadges();
  const newly = evaluated.filter((b) => b.unlocked && !state.seenBadges.includes(b.id));
  if (newly.length > 0) {
    state.seenBadges = [...new Set([...state.seenBadges, ...newly.map((b) => b.id)])];
    saveState();
    const title = state.uiLang === 'en' ? newly[0].titleEn : newly[0].titleMn;
    showToast(t().newBadgeBanner(title));
  }
}

function check24HourReminder() {
  if (!state.reminderEnabled) return;
  const hoursSinceOpen = (Date.now() - (state.lastOpenAt || Date.now())) / 3600000;
  const hoursSinceNotif = (Date.now() - (state.lastNotifiedAt || 0)) / 3600000;
  if (hoursSinceOpen >= 24 && hoursSinceNotif >= 20 && 'Notification' in window && Notification.permission === 'granted') {
    new Notification('NomadicLingo', {
      body:
        state.uiLang === 'en'
          ? 'Time for a quick 5-minute language or math lesson to keep your streak!'
          : 'Өдрийн 5 минутын хэл эсвэл математикийн дасгалаа хийж цуваагаа хадгалаарай!',
      icon: './icon.svg'
    });
    state.lastNotifiedAt = Date.now();
    saveState();
  }
}

function applyTheme() {
  document.documentElement.setAttribute('data-theme', state.theme);
  document.documentElement.setAttribute('lang', state.uiLang);
}

function renderChrome() {
  const tr = t();
  document.querySelectorAll('[data-i18n]').forEach((el) => {
    const key = el.getAttribute('data-i18n');
    if (typeof tr[key] === 'string') el.textContent = tr[key];
  });

  // Topbar subject pill
  const flagEl = document.getElementById('activeSubjectFlag');
  const nameEl = document.getElementById('activeSubjectName');
  if (state.activeSubject === 'math') {
    flagEl.textContent = '🧮';
    nameEl.textContent = tr.mathSubjectTitle;
  } else {
    const lang = getLang();
    flagEl.textContent = lang.flag;
    nameEl.textContent = state.uiLang === 'en' ? lang.nameEn : lang.nameMn;
  }

  document.getElementById('headerXp').textContent = state.totalXp;
  document.getElementById('headerStreak').textContent = state.streakDays;

  const navItems = [
    { id: 'lessons', icon: state.activeSubject === 'math' ? '🧮' : '🧭', label: tr.navLessons },
    { id: 'cards', icon: '🗂️', label: tr.navCards },
    { id: 'tutor', icon: '✨', label: tr.navTutor },
    { id: 'profile', icon: '🏆', label: tr.navProfile }
  ];

  const renderNavButtons = (targetId) => {
    const container = document.getElementById(targetId);
    container.innerHTML = navItems
      .map(
        (item) => `
      <button type="button" class="nav-item ${state.tab === item.id ? 'active' : ''}" data-tab="${item.id}">
        <span class="nav-icon">${item.icon}</span>
        <span>${item.label}</span>
      </button>`
      )
      .join('');
    container.querySelectorAll('[data-tab]').forEach((btn) => {
      btn.addEventListener('click', () => {
        state.tab = btn.getAttribute('data-tab');
        session.quiz = null;
        render();
      });
    });
  };
  renderNavButtons('railNav');
  renderNavButtons('bottomNav');

  const goalPct = Math.min(100, Math.round((state.todayXp / Math.max(1, state.dailyGoalXp)) * 100));
  document.getElementById('railGoalCard').innerHTML = `
    <div style="font-weight:700">${tr.dailyGoalProgress(state.todayXp, state.dailyGoalXp)}</div>
    <div class="progress-track"><div class="progress-fill" style="width:${goalPct}%"></div></div>
  `;
}

function buildStagesForLanguage(lang) {
  return [
    {
      idx: 0,
      titleMn: '1-р шат: Мэндчилгээ ба эелдэг үгс',
      titleEn: 'Stage 1: Greetings & Politeness',
      words: lang.words.slice(0, 4)
    },
    {
      idx: 1,
      titleMn: '2-р шат: Хоол унд ба худалдаа',
      titleEn: 'Stage 2: Food, Drink & Shopping',
      words: lang.words.slice(4, 7)
    },
    {
      idx: 2,
      titleMn: '3-р шат: Аялал ба чөлөөт яриа',
      titleEn: 'Stage 3: Travel & Daily Phrases',
      words: lang.words.slice(7, 10)
    }
  ];
}

function buildQuizForStage(lang, stageIdx) {
  const stages = buildStagesForLanguage(lang);
  const stage = stages[stageIdx];
  const allWords = lang.words;
  const qs = [];

  stage.words.forEach((word, i) => {
    const askTargetToNative = i % 2 === 0;
    const distractors = shuffleArray(allWords.filter((w) => w.target !== word.target)).slice(0, 3);
    if (askTargetToNative) {
      const correct = state.uiLang === 'en' ? word.en : word.mn;
      const options = shuffleArray([correct, ...distractors.map((d) => (state.uiLang === 'en' ? d.en : d.mn))]);
      qs.push({
        prompt: t().chooseMeaningPrompt,
        headline: word.target,
        reading: word.reading,
        speak: word.target,
        locale: lang.locale,
        options,
        answer: correct,
        explanation: `${word.target} (${word.reading}) — ${correct}\n${word.exTarget}`
      });
    } else {
      const correct = word.target;
      const options = shuffleArray([correct, ...distractors.map((d) => d.target)]);
      qs.push({
        prompt: t().chooseTargetPrompt,
        headline: state.uiLang === 'en' ? word.en : word.mn,
        reading: '',
        speak: word.target,
        locale: lang.locale,
        options,
        answer: correct,
        explanation: `${word.target} (${word.reading}) — ${state.uiLang === 'en' ? word.en : word.mn}`
      });
    }
  });

  return qs;
}

function renderLessonsView(container) {
  if (state.activeSubject === 'math') {
    renderMathView(container);
    return;
  }

  const tr = t();
  const lang = getLang();

  if (session.quiz && session.quiz.kind === 'lang') {
    renderQuizRunner(container);
    return;
  }

  const stages = buildStagesForLanguage(lang);
  const completedSet = new Set(state.completedLessons[lang.code] || []);
  const tip = state.uiLang === 'en' ? lang.tipEn : lang.tipMn;
  const langName = state.uiLang === 'en' ? lang.nameEn : lang.nameMn;

  container.innerHTML = `
    <section class="hero-card">
      <h1 class="hero-title">${lang.flag} ${langName}</h1>
      <p class="hero-sub">${lang.nativeName} • ${tr.dailyGoalProgress(state.todayXp, state.dailyGoalXp)}</p>
      <div class="progress-track"><div class="progress-fill" style="width:${Math.min(100, Math.round((completedSet.size / stages.length) * 100))}%"></div></div>
      <div class="tip-box"><strong>${tr.grammarTipLabel}:</strong> ${tip}</div>
    </section>

    <div class="steppe-divider"></div>

    <section class="stages-grid">
      ${stages
        .map((st, idx) => {
          const isCompleted = completedSet.has(idx);
          const isUnlocked = idx === 0 || completedSet.has(idx - 1);
          const statusLabel = isCompleted ? tr.stageCompleted : isUnlocked ? tr.stageUnlocked : tr.stageLocked;
          return `
            <article class="stage-card ${isCompleted ? 'completed' : ''} ${!isUnlocked ? 'locked' : ''}">
              <div>
                <span class="stage-badge">${isCompleted ? '✓ ' : isUnlocked ? '🔓 ' : '🔒 '}${statusLabel}</span>
                <h2 style="margin:10px 0 6px;font-size:1.12rem">${state.uiLang === 'en' ? st.titleEn : st.titleMn}</h2>
                <div class="stage-words-preview">
                  ${st.words.map((w) => `<span class="word-pill">${w.target}</span>`).join('')}
                </div>
              </div>
              <div>
                <button type="button" class="btn ${isCompleted ? 'btn-secondary' : 'btn-primary'}" style="width:100%" data-start-stage="${idx}" ${!isUnlocked ? 'disabled' : ''}>
                  ${isCompleted ? tr.redoLesson : tr.startLesson}
                </button>
              </div>
            </article>
          `;
        })
        .join('')}
    </section>
  `;

  container.querySelectorAll('[data-start-stage]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const stageIdx = Number(btn.getAttribute('data-start-stage'));
      session.quiz = {
        kind: 'lang',
        langCode: lang.code,
        stageIdx,
        questions: buildQuizForStage(lang, stageIdx),
        idx: 0,
        selected: null,
        checked: false,
        correctCount: 0,
        finished: false
      };
      render();
    });
  });
}

function renderQuizRunner(container) {
  const tr = t();
  const qz = session.quiz;

  if (qz.finished) {
    const acc = Math.round((qz.correctCount / qz.questions.length) * 100);
    const earnedXp = Math.max(15, qz.correctCount * 10 + 10);
    container.innerHTML = `
      <section class="card" style="text-align:center;padding:34px 22px;max-width:560px;margin:16px auto;">
        <div style="font-size:3rem">🎉</div>
        <h1 style="margin:10px 0 6px">${tr.lessonCompleteTitle}</h1>
        <p class="hero-sub">${tr.lessonCompleteSub(earnedXp, acc)}</p>
        <div style="margin-top:22px;display:flex;gap:10px;justify-content:center;flex-wrap:wrap">
          <button type="button" class="btn btn-primary" id="finishBackBtn">${tr.backToPath}</button>
        </div>
      </section>
    `;
    document.getElementById('finishBackBtn').addEventListener('click', () => {
      session.quiz = null;
      render();
    });
    return;
  }

  const item = qz.questions[qz.idx];
  const progressPct = Math.round(((qz.idx + (qz.checked ? 1 : 0)) / qz.questions.length) * 100);

  container.innerHTML = `
    <div style="max-width:640px;margin:0 auto">
      <div style="display:flex;align-items:center;justify-content:space-between;gap:12px;margin-bottom:10px">
        <button type="button" class="btn btn-outline" id="quitQuizBtn">✕ ${tr.backToPath}</button>
        <strong>${tr.quizProgress(qz.idx + 1, qz.questions.length)}</strong>
      </div>
      <div class="progress-track"><div class="progress-fill" style="width:${progressPct}%"></div></div>

      <section class="card" style="margin-top:16px">
        <p style="margin:0 0 8px;color:var(--muted);font-weight:600">${item.prompt}</p>
        <div style="display:flex;align-items:center;justify-content:space-between;gap:10px;flex-wrap:wrap">
          <div>
            <h2 style="margin:0;font-size:1.45rem">${item.headline}</h2>
            ${item.reading ? `<div style="color:var(--muted);margin-top:4px">${item.reading}</div>` : ''}
          </div>
          ${
            item.speak
              ? `<button type="button" class="btn btn-secondary" id="quizSpeakBtn">🔊 ${tr.listenBtn}</button>`
              : ''
          }
        </div>

        <div class="quiz-options">
          ${item.options
            .map((opt) => {
              let cls = 'option-btn';
              if (qz.checked) {
                if (opt === item.answer) cls += ' correct';
                else if (opt === qz.selected) cls += ' wrong';
              } else if (opt === qz.selected) {
                cls += ' selected';
              }
              return `<button type="button" class="${cls}" data-opt="${encodeURIComponent(opt)}" ${qz.checked ? 'disabled' : ''}>${opt}</button>`;
            })
            .join('')}
        </div>

        ${
          qz.checked
            ? `<div class="feedback-box ${qz.selected === item.answer ? 'ok' : 'err'}">
                <div>${qz.selected === item.answer ? tr.correctToast : tr.wrongToast(item.answer)}</div>
                ${item.explanation ? `<div style="margin-top:6px;font-weight:500;font-size:0.9rem;white-space:pre-wrap">${item.explanation}</div>` : ''}
               </div>`
            : ''
        }

        <div style="margin-top:18px">
          ${
            !qz.checked
              ? `<button type="button" class="btn btn-primary" style="width:100%" id="checkQuizBtn" ${!qz.selected ? 'disabled' : ''}>${tr.checkAnswer}</button>`
              : `<button type="button" class="btn btn-jade" style="width:100%" id="nextQuizBtn">${
                  qz.idx + 1 < qz.questions.length ? tr.nextQuestion : tr.finishLesson
                }</button>`
          }
        </div>
      </section>
    </div>
  `;

  document.getElementById('quitQuizBtn').addEventListener('click', () => {
    session.quiz = null;
    render();
  });
  const speakBtn = document.getElementById('quizSpeakBtn');
  if (speakBtn) {
    speakBtn.addEventListener('click', () => speakText(item.speak, item.locale));
  }
  container.querySelectorAll('[data-opt]').forEach((btn) => {
    btn.addEventListener('click', () => {
      qz.selected = decodeURIComponent(btn.getAttribute('data-opt'));
      render();
    });
  });

  const checkBtn = document.getElementById('checkQuizBtn');
  if (checkBtn) {
    checkBtn.addEventListener('click', () => {
      qz.checked = true;
      if (qz.selected === item.answer) qz.correctCount++;
      render();
    });
  }

  const nextBtn = document.getElementById('nextQuizBtn');
  if (nextBtn) {
    nextBtn.addEventListener('click', () => {
      if (qz.idx + 1 < qz.questions.length) {
        qz.idx++;
        qz.selected = null;
        qz.checked = false;
      } else {
        qz.finished = true;
        const earnedXp = Math.max(15, qz.correctCount * 10 + 10);
        if (qz.kind === 'lang') {
          const prev = state.completedLessons[qz.langCode] || [];
          if (!prev.includes(qz.stageIdx)) {
            state.completedLessons[qz.langCode] = [...prev, qz.stageIdx];
          }
          awardXp(earnedXp, qz.langCode);
        } else {
          awardXp(earnedXp, 'math');
        }
      }
      render();
    });
  }
}

function renderMathView(container) {
  const tr = t();
  if (session.quiz && session.quiz.kind === 'math') {
    renderQuizRunner(container);
    return;
  }

  const diffs = [
    { id: 'easy', mn: 'Хялбар (+20 XP)', en: 'Easy (+20 XP)' },
    { id: 'medium', mn: 'Дунд (+30 XP)', en: 'Medium (+30 XP)' },
    { id: 'hard', mn: 'Ахисан (+40 XP)', en: 'Hard (+40 XP)' }
  ];

  container.innerHTML = `
    <section class="hero-card">
      <h1 class="hero-title">🧮 ${tr.mathSubjectTitle}</h1>
      <p class="hero-sub">${tr.mathSubjectDesc}</p>
    </section>

    <h3 style="margin:14px 0 10px">${tr.mathTopicsTitle}</h3>
    <div class="math-topics-grid">
      ${MATH_TOPICS.map(
        (tp) => `
        <button type="button" class="topic-card ${session.mathTopic === tp.id ? 'active' : ''}" data-mtopic="${tp.id}">
          <div style="font-size:1.5rem">${tp.emoji}</div>
          <div style="font-weight:800;margin-top:6px">${state.uiLang === 'en' ? tp.en : tp.mn}</div>
          <div style="font-size:0.82rem;opacity:0.85;margin-top:2px">${state.uiLang === 'en' ? tp.subEn : tp.subMn}</div>
        </button>
      `
      ).join('')}
    </div>

    <h3 style="margin:14px 0 8px">${tr.mathDiffTitle}</h3>
    <div class="chip-row">
      ${diffs
        .map(
          (d) => `<button type="button" class="chip ${session.mathDifficulty === d.id ? 'active' : ''}" data-mdiff="${d.id}">${
            state.uiLang === 'en' ? d.en : d.mn
          }</button>`
        )
        .join('')}
    </div>

    <button type="button" class="btn btn-primary" style="width:100%;margin:8px 0 18px" id="startMathBtn">
      ${tr.mathStartPractice}
    </button>

    <h3 style="margin:12px 0 10px">${tr.mathFormulasTitle}</h3>
    <div class="stages-grid">
      ${MATH_FORMULAS.map(
        (f) => `
        <article class="card">
          <div style="font-weight:800">${state.uiLang === 'en' ? f.titleEn : f.titleMn}</div>
          <div style="font-size:1.05rem;font-weight:700;color:var(--primary);margin:6px 0">${f.formula}</div>
          <div style="font-size:0.86rem;color:var(--muted)">Жишээ: ${f.ex}</div>
          <p style="margin:8px 0 0;font-size:0.88rem;line-height:1.45">${state.uiLang === 'en' ? f.en : f.mn}</p>
        </article>
      `
      ).join('')}
    </div>
  `;

  container.querySelectorAll('[data-mtopic]').forEach((btn) => {
    btn.addEventListener('click', () => {
      session.mathTopic = btn.getAttribute('data-mtopic');
      render();
    });
  });
  container.querySelectorAll('[data-mdiff]').forEach((btn) => {
    btn.addEventListener('click', () => {
      session.mathDifficulty = btn.getAttribute('data-mdiff');
      render();
    });
  });
  document.getElementById('startMathBtn').addEventListener('click', () => {
    const rawQs = generateMathSet(session.mathTopic, session.mathDifficulty, 8);
    session.quiz = {
      kind: 'math',
      questions: rawQs.map((q) => ({
        prompt: state.uiLang === 'en' ? q.qEn : q.qMn,
        headline: q.expr,
        reading: '',
        speak: '',
        locale: 'en-US',
        options: q.options,
        answer: q.answer,
        explanation: state.uiLang === 'en' ? q.expEn : q.expMn
      })),
      idx: 0,
      selected: null,
      checked: false,
      correctCount: 0,
      finished: false
    };
    render();
  });
}

function renderFlashcardsView(container) {
  const tr = t();
  const lang = getLang();
  const words = lang.words.map((w, idx) => ({
    ...w,
    idx,
    key: `${lang.code}:${idx}`,
    mastered: !!state.masteredWords[`${lang.code}:${idx}`]
  }));

  const masteredTotal = words.filter((w) => w.mastered).length;
  const filtered = words.filter((w) => {
    if (session.cardFilter === 'learning') return !w.mastered;
    if (session.cardFilter === 'mastered') return w.mastered;
    return true;
  });

  const deck = filtered.length > 0 ? filtered : words;
  if (session.cardIndex >= deck.length) session.cardIndex = 0;
  const current = deck[session.cardIndex];

  container.innerHTML = `
    <div style="max-width:600px;margin:0 auto">
      <section class="hero-card">
        <h1 class="hero-title">🗂️ ${lang.flag} ${state.uiLang === 'en' ? lang.nameEn : lang.nameMn} — ${tr.navCards}</h1>
        <p class="hero-sub">${tr.flashcardProgress(masteredTotal, words.length)}</p>
        <div class="progress-track"><div class="progress-fill" style="width:${Math.round((masteredTotal / words.length) * 100)}%"></div></div>
      </section>

      <div class="chip-row">
        <button type="button" class="chip ${session.cardFilter === 'all' ? 'active' : ''}" data-cfilter="all">${tr.flashcardFilterAll} (${words.length})</button>
        <button type="button" class="chip ${session.cardFilter === 'learning' ? 'active' : ''}" data-cfilter="learning">${tr.flashcardFilterLearning} (${words.length - masteredTotal})</button>
        <button type="button" class="chip ${session.cardFilter === 'mastered' ? 'active' : ''}" data-cfilter="mastered">${tr.flashcardFilterMastered} (${masteredTotal})</button>
      </div>

      <div class="flashcard-stage">
        <div class="flashcard-inner" id="flashcardBox" role="button" tabindex="0">
          <span class="stage-badge">${state.uiLang === 'en' ? current.catEn : current.catMn} • ${session.cardIndex + 1}/${deck.length}</span>
          <div class="fc-target">${current.target}</div>
          <div class="fc-reading">${current.reading}</div>
          ${
            session.cardFlipped
              ? `<div class="fc-meaning">${state.uiLang === 'en' ? current.en : current.mn}</div>
                 <p style="margin:10px 0 0;color:var(--muted);font-size:0.9rem">${current.exTarget}<br/>${
                  state.uiLang === 'en' ? current.exEn : current.exMn
                }</p>`
              : `<p style="margin:10px 0 0;color:var(--muted);font-size:0.9rem">${tr.flashcardTapFlip}</p>`
          }
        </div>
      </div>

      <div style="display:flex;gap:10px;flex-wrap:wrap;justify-content:center">
        <button type="button" class="btn btn-secondary" id="fcPrevBtn">◀</button>
        <button type="button" class="btn btn-secondary" id="fcSpeakBtn">🔊 ${tr.listenBtn}</button>
        <button type="button" class="btn btn-outline" id="fcReviewBtn">${tr.flashcardNeedReview}</button>
        <button type="button" class="btn btn-jade" id="fcMasterBtn">${tr.flashcardMastered}</button>
        <button type="button" class="btn btn-secondary" id="fcNextBtn">▶</button>
      </div>
    </div>
  `;

  container.querySelectorAll('[data-cfilter]').forEach((btn) => {
    btn.addEventListener('click', () => {
      session.cardFilter = btn.getAttribute('data-cfilter');
      session.cardIndex = 0;
      session.cardFlipped = false;
      render();
    });
  });

  document.getElementById('flashcardBox').addEventListener('click', () => {
    session.cardFlipped = !session.cardFlipped;
    render();
  });
  document.getElementById('fcSpeakBtn').addEventListener('click', () => speakText(current.target, lang.locale));
  document.getElementById('fcPrevBtn').addEventListener('click', () => {
    session.cardIndex = (session.cardIndex - 1 + deck.length) % deck.length;
    session.cardFlipped = false;
    render();
  });
  document.getElementById('fcNextBtn').addEventListener('click', () => {
    session.cardIndex = (session.cardIndex + 1) % deck.length;
    session.cardFlipped = false;
    render();
  });
  document.getElementById('fcReviewBtn').addEventListener('click', () => {
    delete state.masteredWords[current.key];
    state.reviewedWords[current.key] = true;
    saveState();
    session.cardIndex = (session.cardIndex + 1) % deck.length;
    session.cardFlipped = false;
    render();
  });
  document.getElementById('fcMasterBtn').addEventListener('click', () => {
    const wasMastered = !!state.masteredWords[current.key];
    state.masteredWords[current.key] = true;
    state.reviewedWords[current.key] = true;
    if (!wasMastered) awardXp(5, lang.code);
    else saveState();
    session.cardIndex = (session.cardIndex + 1) % deck.length;
    session.cardFlipped = false;
    render();
  });
}

function generateTutorReply(inputText) {
  const lang = getLang();
  const isEn = state.uiLang === 'en';
  const q = inputText.toLowerCase();

  // Check if user asks for matching vocabulary
  const matched = lang.words.find(
    (w) =>
      q.includes(w.mn.toLowerCase()) ||
      q.includes(w.en.toLowerCase()) ||
      q.includes(w.target.toLowerCase()) ||
      q.includes(w.catMn.toLowerCase()) ||
      q.includes(w.catEn.toLowerCase())
  );
  if (matched) {
    return isEn
      ? `Here is a useful phrase in ${lang.nameEn}:\n• "${matched.target}" (${matched.reading})\n• Meaning: ${matched.en}\n• Example: ${matched.exTarget} → ${matched.exEn}`
      : `${lang.nameMn} хэл дээрх хэрэгцээтэй хэллэг:\n• "${matched.target}" (${matched.reading})\n• Утга: ${matched.mn}\n• Жишээ: ${matched.exTarget}\n→ ${matched.exMn}`;
  }

  if (q.includes('дүрэм') || q.includes('grammar') || q.includes('tip') || q.includes('зөвлөгөө')) {
    return isEn ? `Grammar insight for ${lang.nameEn}:\n${lang.tipEn}` : `${lang.nameMn} хэлний дүрмийн зөвлөгөө:\n${lang.tipMn}`;
  }

  if (q.includes('шалгалт') || q.includes('quiz')) {
    const pick = lang.words[Math.floor(Math.random() * lang.words.length)];
    return isEn
      ? `Mini Quiz! How do you say "${pick.en}" in ${lang.nameEn}?\n\n(Hint: ${pick.reading}) — Reply with your guess or check: "${pick.target}"`
      : `Мини шалгалт! "${pick.mn}" гэдгийг ${lang.nameMn} хэлээр юу гэдэг вэ?\n\n(Сануулга: ${pick.reading}) → Зөв хэлбэр: "${pick.target}"`;
  }

  if (q.includes('хоол') || q.includes('үнэ') || q.includes('food') || q.includes('price')) {
    const subset = lang.words.filter((w) => w.catEn === 'Food & Drink' || w.catEn === 'Shopping');
    const lines = subset.map((w) => `• ${w.target} (${w.reading}) = ${isEn ? w.en : w.mn}`).join('\n');
    return isEn ? `Food & Shopping phrases:\n${lines}` : `Хоол унд ба худалдааны хэллэгүүд:\n${lines}`;
  }

  const sample = lang.words.slice(0, 3).map((w) => `• ${w.target} (${w.reading}) — ${isEn ? w.en : w.mn}`).join('\n');
  return isEn
    ? `Great question! Here are 3 essential ${lang.nameEn} expressions you can practice today:\n${sample}\n\nTip: ${lang.tipEn}`
    : `Сайн асуулт байна! Өнөөдөр давтаж болох 3 чухал ${lang.nameMn} хэллэг:\n${sample}\n\nЗөвлөгөө: ${lang.tipMn}`;
}

function renderTutorView(container) {
  const tr = t();
  const lang = getLang();
  const langName = state.uiLang === 'en' ? lang.nameEn : lang.nameMn;
  const tip = state.uiLang === 'en' ? lang.tipEn : lang.tipMn;

  if (session.chatHistory.length === 0 || session.chatLang !== lang.code) {
    session.chatLang = lang.code;
    session.chatHistory = [{ role: 'bot', text: tr.tutorWelcome(langName, tip) }];
  }

  container.innerHTML = `
    <div style="max-width:680px;margin:0 auto">
      <section class="hero-card">
        <h1 class="hero-title">✨ ${tr.navTutor} — ${lang.flag} ${langName}</h1>
        <p class="hero-sub">${tr.grammarTipLabel}: ${tip}</p>
      </section>

      <div class="chip-row">
        ${tr.tutorPrompts
          .map((p) => `<button type="button" class="chip" data-tprompt="${encodeURIComponent(p)}">${p}</button>`)
          .join('')}
      </div>

      <div class="chat-window" id="chatWindow">
        ${session.chatHistory
          .map((m) => `<div class="chat-msg ${m.role}">${escapeHtml(m.text)}</div>`)
          .join('')}
      </div>

      <form class="chat-form" id="chatForm">
        <input type="text" class="text-input" id="chatInput" placeholder="${tr.tutorPlaceholder}" autocomplete="off" />
        <button type="submit" class="btn btn-primary">${tr.tutorSend}</button>
      </form>
    </div>
  `;

  const chatWin = document.getElementById('chatWindow');
  chatWin.scrollTop = chatWin.scrollHeight;

  const submitMessage = (msg) => {
    const clean = msg.trim();
    if (!clean) return;
    session.chatHistory.push({ role: 'user', text: clean });
    session.chatHistory.push({ role: 'bot', text: generateTutorReply(clean) });
    awardXp(5, lang.code);
    render();
  };

  container.querySelectorAll('[data-tprompt]').forEach((btn) => {
    btn.addEventListener('click', () => submitMessage(decodeURIComponent(btn.getAttribute('data-tprompt'))));
  });

  document.getElementById('chatForm').addEventListener('submit', (e) => {
    e.preventDefault();
    const input = document.getElementById('chatInput');
    submitMessage(input.value);
  });
}

function renderProfileView(container) {
  const tr = t();
  const badges = evaluateBadges();
  const unlockedCount = badges.filter((b) => b.unlocked).length;
  const masteredCount = Object.keys(state.masteredWords).filter((k) => state.masteredWords[k]).length;
  const lessonsCount = Object.entries(state.completedLessons)
    .filter(([code]) => code !== 'math')
    .reduce((sum, [, arr]) => sum + arr.length, 0);

  const visibleBadges = badges.filter((b) => session.badgeFilter === 'all' || b.cat === session.badgeFilter);

  container.innerHTML = `
    <section class="hero-card">
      <h1 class="hero-title">👤 ${tr.profileTitle}</h1>
      <p class="hero-sub">${tr.dailyGoalProgress(state.todayXp, state.dailyGoalXp)}</p>
      <div class="progress-track"><div class="progress-fill" style="width:${Math.min(100, Math.round((state.todayXp / Math.max(1, state.dailyGoalXp)) * 100))}%"></div></div>
    </section>

    <section class="stats-grid">
      <div class="stat-card">
        <span class="stat-value">⚡ ${state.totalXp}</span>
        <span class="stat-label">${tr.statTotalXp}</span>
      </div>
      <div class="stat-card">
        <span class="stat-value">🔥 ${state.streakDays}</span>
        <span class="stat-label">${tr.statStreak}</span>
      </div>
      <div class="stat-card">
        <span class="stat-value">🗂️ ${masteredCount}</span>
        <span class="stat-label">${tr.statMastered}</span>
      </div>
      <div class="stat-card">
        <span class="stat-value">🎯 ${lessonsCount}</span>
        <span class="stat-label">${tr.statLessons}</span>
      </div>
    </section>

    <div style="display:flex;align-items:center;justify-content:space-between;flex-wrap:wrap;gap:8px;margin-bottom:8px">
      <h2 style="margin:0;font-size:1.2rem">🏅 ${tr.badgesTitle}</h2>
      <span class="stage-badge">${tr.badgesUnlockedCount(unlockedCount, badges.length)}</span>
    </div>

    <div class="chip-row">
      <button type="button" class="chip ${session.badgeFilter === 'all' ? 'active' : ''}" data-bcat="all">${tr.badgeCatAll}</button>
      <button type="button" class="chip ${session.badgeFilter === 'vocab' ? 'active' : ''}" data-bcat="vocab">${state.uiLang === 'en' ? 'Vocabulary' : 'Үгсийн сан'}</button>
      <button type="button" class="chip ${session.badgeFilter === 'streak' ? 'active' : ''}" data-bcat="streak">${state.uiLang === 'en' ? 'Streaks' : 'Цуваа'}</button>
      <button type="button" class="chip ${session.badgeFilter === 'mastery' ? 'active' : ''}" data-bcat="mastery">${state.uiLang === 'en' ? 'Lessons & XP' : 'Хичээл & XP'}</button>
    </div>

    <section class="badges-grid">
      ${visibleBadges
        .map(
          (b) => `
        <article class="badge-card ${b.unlocked ? 'unlocked' : 'locked'}">
          <div class="badge-icon-wrap">${b.icon}</div>
          <div style="flex:1;min-width:0">
            <div style="display:flex;align-items:center;justify-content:space-between;gap:6px">
              <strong>${state.uiLang === 'en' ? b.titleEn : b.titleMn}</strong>
              <span style="font-size:0.78rem;font-weight:700;color:${b.unlocked ? 'var(--jade)' : 'var(--muted)'}">
                ${b.unlocked ? `✓ ${tr.badgeUnlockedLabel}` : `${Math.min(b.current, b.target)}/${b.target}`}
              </span>
            </div>
            <p style="margin:4px 0 6px;font-size:0.84rem;color:var(--muted)">${state.uiLang === 'en' ? b.descEn : b.descMn}</p>
            <div class="progress-track" style="height:6px;margin-top:0">
              <div class="progress-fill" style="width:${b.pct}%"></div>
            </div>
          </div>
        </article>
      `
        )
        .join('')}
    </section>
  `;

  container.querySelectorAll('[data-bcat]').forEach((btn) => {
    btn.addEventListener('click', () => {
      session.badgeFilter = btn.getAttribute('data-bcat');
      render();
    });
  });
}

function openSubjectModal() {
  const tr = t();
  document.getElementById('subjectModalTitle').textContent = tr.selectSubject;
  const body = document.getElementById('subjectModalBody');
  body.innerHTML = `
    <p style="margin:0 0 10px;font-weight:700;color:var(--muted)">${tr.languagesSection}</p>
    <div class="subject-grid">
      ${LANGUAGES.map(
        (l) => `
        <button type="button" class="subject-tile ${state.activeSubject === l.code ? 'active' : ''}" data-pick-subj="${l.code}">
          <span style="font-size:1.35rem">${l.flag}</span>
          <div>
            <div>${state.uiLang === 'en' ? l.nameEn : l.nameMn}</div>
            <div style="font-size:0.76rem;opacity:0.75">${l.nativeName}</div>
          </div>
        </button>
      `
      ).join('')}
    </div>

    <div class="steppe-divider"></div>
    <button type="button" class="subject-tile ${state.activeSubject === 'math' ? 'active' : ''}" style="width:100%" data-pick-subj="math">
      <span style="font-size:1.5rem">🧮</span>
      <div>
        <div>${tr.mathSubjectTitle}</div>
        <div style="font-size:0.78rem;opacity:0.8">${tr.mathSubjectDesc}</div>
      </div>
    </button>
  `;

  body.querySelectorAll('[data-pick-subj]').forEach((btn) => {
    btn.addEventListener('click', () => {
      state.activeSubject = btn.getAttribute('data-pick-subj');
      session.quiz = null;
      session.cardIndex = 0;
      session.cardFlipped = false;
      if (state.activeSubject === 'math') state.tab = 'lessons';
      saveState();
      closeModal('subjectModal');
      render();
    });
  });

  document.getElementById('subjectModal').classList.remove('hidden');
}

function openSettingsModal() {
  const tr = t();
  document.getElementById('settingsModalTitle').textContent = tr.settingsTitle;
  const body = document.getElementById('settingsModalBody');
  const goalPresets = [50, 100, 250, 500];

  body.innerHTML = `
    <div class="settings-row">
      <div style="font-weight:700">${tr.settingsUiLang}</div>
      <div style="font-size:0.84rem;color:var(--muted);margin-bottom:8px">${tr.settingsUiLangDesc}</div>
      <div class="chip-row" style="margin:0">
        <button type="button" class="chip ${state.uiLang === 'mn' ? 'active' : ''}" data-set-lang="mn">🇲🇳 Монгол</button>
        <button type="button" class="chip ${state.uiLang === 'en' ? 'active' : ''}" data-set-lang="en">🇬🇧 English</button>
      </div>
    </div>

    <div class="settings-row">
      <div style="font-weight:700;margin-bottom:8px">${tr.settingsTheme}</div>
      <div class="chip-row" style="margin:0">
        <button type="button" class="chip ${state.theme === 'system' ? 'active' : ''}" data-set-theme="system">📱 ${tr.settingsThemeSystem}</button>
        <button type="button" class="chip ${state.theme === 'light' ? 'active' : ''}" data-set-theme="light">☀️ ${tr.settingsThemeLight}</button>
        <button type="button" class="chip ${state.theme === 'dark' ? 'active' : ''}" data-set-theme="dark">🌙 ${tr.settingsThemeDark}</button>
      </div>
    </div>

    <div class="settings-row">
      <div style="font-weight:700;margin-bottom:8px">${tr.settingsDailyGoal}</div>
      <div class="chip-row" style="margin-top:0">
        ${goalPresets
          .map((g) => `<button type="button" class="chip ${state.dailyGoalXp === g ? 'active' : ''}" data-goal-preset="${g}">${g} XP</button>`)
          .join('')}
      </div>
      <div style="display:flex;gap:8px">
        <input type="number" id="customGoalInput" class="text-input" min="10" max="5000" value="${state.dailyGoalXp}" />
        <button type="button" class="btn btn-primary" id="saveGoalBtn">${tr.settingsSave}</button>
      </div>
    </div>

    <div class="settings-row">
      <div style="display:flex;align-items:center;justify-content:space-between;gap:12px">
        <div>
          <div style="font-weight:700">${tr.settingsReminder}</div>
          <div style="font-size:0.84rem;color:var(--muted)">${tr.settingsReminderDesc}</div>
        </div>
        <button type="button" class="btn ${state.reminderEnabled ? 'btn-jade' : 'btn-outline'}" id="toggleReminderBtn">
          ${state.reminderEnabled ? 'ON' : 'OFF'}
        </button>
      </div>
    </div>

    <div class="settings-row" style="padding-bottom:0">
      <button type="button" class="btn btn-outline" style="width:100%;color:var(--danger);border-color:var(--danger)" id="resetAllBtn">
        ${tr.settingsReset}
      </button>
    </div>
  `;

  body.querySelectorAll('[data-set-lang]').forEach((btn) => {
    btn.addEventListener('click', () => {
      state.uiLang = btn.getAttribute('data-set-lang');
      saveState();
      openSettingsModal();
      render();
    });
  });

  body.querySelectorAll('[data-set-theme]').forEach((btn) => {
    btn.addEventListener('click', () => {
      state.theme = btn.getAttribute('data-set-theme');
      saveState();
      applyTheme();
      openSettingsModal();
    });
  });

  body.querySelectorAll('[data-goal-preset]').forEach((btn) => {
    btn.addEventListener('click', () => {
      state.dailyGoalXp = Number(btn.getAttribute('data-goal-preset'));
      saveState();
      openSettingsModal();
      render();
    });
  });

  document.getElementById('saveGoalBtn').addEventListener('click', () => {
    const val = Math.max(10, Math.min(5000, Number(document.getElementById('customGoalInput').value) || 50));
    state.dailyGoalXp = val;
    saveState();
    showToast(tr.settingsSaved);
    openSettingsModal();
    render();
  });

  document.getElementById('toggleReminderBtn').addEventListener('click', async () => {
    if (!state.reminderEnabled && 'Notification' in window && Notification.permission === 'default') {
      try {
        await Notification.requestPermission();
      } catch {
        // Ignore denied notification permission
      }
    }
    state.reminderEnabled = !state.reminderEnabled;
    saveState();
    openSettingsModal();
  });

  document.getElementById('resetAllBtn').addEventListener('click', () => {
    if (window.confirm(tr.settingsResetConfirm)) {
      localStorage.removeItem(STORAGE_KEY);
      state = defaultState();
      session.quiz = null;
      session.chatHistory = [];
      closeModal('settingsModal');
      applyTheme();
      render();
    }
  });

  document.getElementById('settingsModal').classList.remove('hidden');
}

function closeModal(id) {
  document.getElementById(id).classList.add('hidden');
}

function render() {
  applyTheme();
  renderChrome();
  const main = document.getElementById('mainContent');
  if (state.tab === 'lessons') renderLessonsView(main);
  else if (state.tab === 'cards') renderFlashcardsView(main);
  else if (state.tab === 'tutor') renderTutorView(main);
  else renderProfileView(main);
}

// Event Wiring
document.getElementById('subjectPickerBtn').addEventListener('click', openSubjectModal);
document.getElementById('settingsBtn').addEventListener('click', openSettingsModal);

document.querySelectorAll('[data-close-modal]').forEach((btn) => {
  btn.addEventListener('click', () => closeModal(btn.getAttribute('data-close-modal')));
});
document.querySelectorAll('.modal-backdrop').forEach((bg) => {
  bg.addEventListener('click', (e) => {
    if (e.target === bg) bg.classList.add('hidden');
  });
});

if ('serviceWorker' in navigator && location.protocol.startsWith('http')) {
  window.addEventListener('load', () => {
    navigator.serviceWorker.register('./sw.js').catch(() => {});
  });
}

check24HourReminder();
saveState();
render();
