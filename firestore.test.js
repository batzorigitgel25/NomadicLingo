const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_mn_01";
const BOB_UID = "bob_mn_02";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write any user collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("languageProgress").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Hacker",
      selectedLanguageCode: "es",
      totalXp: 0,
      streakDays: 0,
      lastPracticeDate: "2026-12-02",
      dailyGoalXp: 50,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Owner can switch among any world languages and add custom languages", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Бат-Эрдэнэ",
      selectedLanguageCode: "es",
      totalXp: 0,
      streakDays: 1,
      lastPracticeDate: "2026-12-02",
      dailyGoalXp: 50,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Switch to Swahili, set onboardingCompleted and proficiencyLevel
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      selectedLanguageCode: "sw",
      proficiencyLevel: "B1",
      onboardingCompleted: true,
      totalXp: 30,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid proficiencyLevel or non-bool onboardingCompleted
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      proficiencyLevel: "C9",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      onboardingCompleted: "yes",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject single-char or invalid uppercase/symbol language code
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      selectedLanguageCode: "x",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      selectedLanguageCode: "EN!",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // CustomLanguage create & list
  const customRef = aliceDb.collection("users").doc(ALICE_UID).collection("customLanguages").doc("custom_qu");
  await assertSucceeds(
    customRef.set({
      userId: ALICE_UID,
      languageCode: "custom_qu",
      nameMn: "Кечуа хэл",
      nativeName: "Runasimi",
      flagEmoji: "🇵🇪",
      localeTag: "qu-PE",
      regionMn: "Америк",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("customLanguages").get()
  );
});

test("Owner can manage LanguageProgress, VocabProgress, and TutorMessages for world languages", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  const langRef = aliceDb.collection("users").doc(ALICE_UID).collection("languageProgress").doc("ru");
  await assertSucceeds(
    langRef.set({
      userId: ALICE_UID,
      languageCode: "ru",
      xp: 25,
      completedLessonIds: ["ru_greetings"],
      lessonsCompletedCount: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  const vocabRef = aliceDb.collection("users").doc(ALICE_UID).collection("vocabProgress").doc("ar_fc_1");
  await assertSucceeds(
    vocabRef.set({
      userId: ALICE_UID,
      languageCode: "ar",
      mastery: "mastered",
      reviewCount: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  const msgRef = aliceDb.collection("users").doc(ALICE_UID).collection("tutorMessages").doc("msg_1");
  await assertSucceeds(
    msgRef.set({
      userId: ALICE_UID,
      languageCode: "tr",
      topicId: "cafe",
      role: "user",
      text: "Merhaba, bir kahve lütfen!",
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Cross-user access is strictly denied across all paths", async () => {
  const created = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Сараа",
      selectedLanguageCode: "it",
      totalXp: 100,
      streakDays: 3,
      lastPracticeDate: "2026-12-02",
      dailyGoalXp: 50,
      createdAt: created,
      updatedAt: created,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("customLanguages").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("languageProgress").get());
});
