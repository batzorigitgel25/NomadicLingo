# NomadicLingo

> **Language:** [English](#english) · [Монгол](#монгол)

---

## English

**NomadicLingo** is a cross-platform **Android (Phone & Tablet)** and **Web (PWA)** learning app for mastering world languages and mathematics, designed for both **English-speaking (US/Global)** and **Mongolian-speaking** learners.

### Key Features

- **Step-by-Step Language Path:** Lessons unlock stage-by-stage as you complete each level, with randomized quiz answer choices on every attempt.
- **Multilingual Curriculum:** Learn English, Korean, Japanese, Mandarin Chinese, German, French, Russian, Spanish, Turkish, Arabic, Italian, Portuguese, Kazakh, Mongolian, and custom/AI-expanded world languages.
- **Mathematics Practice:** Interactive formula cards and randomized problem sets across Arithmetic, Fractions & Percentages, Algebra, and Geometry (`Easy`, `Medium`, and `Hard` tiers).
- **Flashcards & Audio Pronunciation:** Flip cards with native text-to-speech (`TTS`), review tracking, and word mastery counts.
- **AI Tutor (Online & Offline):** Powered by Gemini when connected, with an automatic offline curriculum coach when internet or cloud services are unavailable.
- **12 Achievement Badges:** Earn milestone medals across Vocabulary (`First Word`, `100 Words Learned`), Streaks (`3-Day Streak`, `7-Day Streak`, `30-Day Legend`), and Mastery (`First Lesson`, `10 Lessons Done`, `Polyglot Spark`, `500 XP Voyager`).
- **24-Hour Smart Study Reminders:** Automatically notifies learners if they haven't practiced for over 24 hours.
- **Customization:** Switch between **Light**, **Dark**, and **Device Theme**, toggle **EN / MN** interface language anytime, and customize your daily XP goal inside Settings.
- **Broad Device Compatibility:** Runs smoothly on **Android 9.0 (`minSdk = 28`) and higher** across phones, large tablets, non-GMS devices (such as HarmonyOS), and modern web browsers.

### Project Structure

```text
├── app/                         # Android app (Kotlin + Jetpack Compose + Material 3)
├── web/                         # Responsive Web App / PWA (HTML/CSS/JS)
├── .github/workflows/
│   ├── build-apk.yml            # Builds Debug/Beta APK and publishes GitHub Release
│   └── deploy-web.yml           # Deploys web/ to GitHub Pages & gh-pages branch
├── firebase.json & firestore.rules
└── build.gradle.kts
```

### Build & Run (Android)

- **Requirements:** Android 9.0 (`API 28`)+, JDK 17.
- Build a debug APK locally:
  ```bash
  ./gradlew :app:assembleDebug
  ```
- Run unit tests:
  ```bash
  ./gradlew :app:testDebugUnitTest --tests "com.example.ExampleUnitTest"
  ```
- **GitHub Actions APK:** Pushing to `main` or `master` runs `.github/workflows/build-apk.yml` and attaches `NomadicLingo-beta-apk` (`v1.0.0-beta.1`) under **Actions** and **Releases**.

### Web Version (Website / PWA)

The `web/` directory runs completely dependency-free on mobile, tablet, and desktop browsers:

- **GitHub Pages Deployment:** Pushing updates `.github/workflows/deploy-web.yml`, publishes to the `gh-pages` branch, and uploads the `NomadicLingo-website` artifact. Enable **Settings → Pages → GitHub Actions** or **Deploy from a branch (`gh-pages` / root)** on a public repository to go live.
- **Local Preview:** Open `web/index.html` directly in your browser or run:
  ```bash
  python3 -m http.server 8080 --directory web
  ```

---

## Монгол

**NomadicLingo** нь монгол болон англи хэл дээр гадаад хэл, математик суралцах **Android (Утас & Таблет)** болон **Вэб (PWA)** хосолсон сургалтын платформ юм.

### Гол боломжууд

- **Шат дараалсан хичээлүүд:** Шат бүр өмнөхөө давсны дараа нээгдэнэ; хариултын сонголтууд давтлага бүрт санамсаргүй дарааллаар солигдоно.
- **Олон хэлний сан:** Англи, Солонгос, Япон, Хятад, Герман, Франц, Орос, Испани, Түрк, Араб, Итали, Португал, Казах, Монгол болон нэмэлт хэлнүүд.
- **Математикийн дадлага:** Тооцоолол, Бутархай ба %, Алгебр, Геометрийн томьёо болон Хялбар / Дунд / Ахисан түвшний бодлогууд.
- **Флаш карт ба Дуудлага:** Үгсийг эргүүлж харах, дуудлага сонсох (`TTS`) болон цээжилсэн үгээ тэмдэглэх систем.
- **AI Багш:** Онлайн болон офлайн горимд дүрэм, хэллэг тайлбарлаж жижиг шалгалт авах ухаалаг туслах.
- **12 Амжилтын тэмдэг:** `Анхны үг`, `100 үг сурсан`, `7 өдрийн цуваа`, `30 өдрийн тууштай`, `500 XP Аянчин` зэрэг медалиуд.
- **24 цагийн сануулга:** Апп-д 24 цагаас дээш хугацаанд ороогүй үед давтлагын мэдэгдэл илгээнэ.
- **Тохиргоо & Загвар:** **Цайвар (Light)**, **Харанхуй (Dark)** болон **Төхөөрөмжийн горим (Device theme)**, `MN / EN` хэл солих, өдрийн зорилтот XP тохируулах.
- **Утас, Таблет ба GMS-гүй төхөөрөмж дэмжлэг:** Android 9 (`API 28`)-аас дээш утас, таблет болон Google Play Services-гүй (жишээ нь HarmonyOS) төхөөрөмж дээр ч локал горимоор шууд нээгдэж ажиллана.

### Android APK ба Вэб ажиллуулах

- Локалаар APK бэлтгэх: `./gradlew :app:assembleDebug`
- Шалгалт хийх: `./gradlew :app:testDebugUnitTest --tests "com.example.ExampleUnitTest"`
- Вэб хувилбарыг локалаар асаах: `python3 -m http.server 8080 --directory web` (эсвэл `web/index.html` файлыг шууд нээх)
- GitHub Actions нь `NomadicLingo-beta-apk` (`build-apk.yml`) болон `NomadicLingo-website` (`deploy-web.yml`) хувилбаруудыг автоматаар үүсгэнэ.
