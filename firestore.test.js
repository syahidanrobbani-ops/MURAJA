const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_hafiz_1";
const BOB_UID = "bob_hafiz_2";
const VALID_HASH = "a".repeat(64);

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Ahmad Hafiz",
    gender: "MALE",
    passwordHash: VALID_HASH,
    xp: 0,
    level: 1,
    coins: 0,
    currentStreak: 0,
    bestStreak: 0,
    dailyStreak: 0,
    bestDailyStreak: 0,
    lastPracticeDate: "",
    totalAyatMemorized: 0,
    totalSurahCompleted: 0,
    skinToneId: "tone_3",
    equippedOutfitId: "koko_putih",
    equippedHeadwearId: "peci_hitam",
    equippedAccessoryId: "none",
    ownedItemIds: ["koko_putih", "peci_hitam"],
    completedSurahIds: [],
    unlockedAchievementIds: [],
    createdAt: ts,
    updatedAt: ts,
  };
}

function validLeaderboard(uid, ts) {
  return {
    userId: uid,
    displayName: "Ahmad Hafiz",
    gender: "MALE",
    level: 1,
    xp: 20,
    totalAyatMemorized: 10,
    totalSurahCompleted: 1,
    skinToneId: "tone_3",
    equippedOutfitId: "koko_putih",
    equippedHeadwearId: "peci_hitam",
    equippedAccessoryId: "none",
    publicEntry: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));
  await assertFails(unauth.collection("leaderboard").where("publicEntry", "==", true).get());
});

test("Owner can create and update UserProfile, while cross-user and ghost-field writes fail", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created)));

  // Partial progress update succeeds
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      xp: 15,
      level: 1,
      coins: 5,
      currentStreak: 5,
      bestStreak: 5,
      dailyStreak: 1,
      bestDailyStreak: 1,
      lastPracticeDate: "2026-11-26",
      totalAyatMemorized: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt mutation fails
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Ghost field injection fails
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      xp: 999,
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read & write fail
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("users").doc(ALICE_UID).update({ coins: 9999, updatedAt: new Date(Date.now() - 500) }));
});

test("Owner-scoped mistakes and surah_progress subcollections enforce schema & isolation", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 3000);

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("mistakes").doc("78_4").set({
      surahNumber: 78,
      surahName: "An-Naba",
      ayahNumber: 4,
      previousAyahArabic: "الَّذِي هُمْ فِيهِ مُخْتَلِفُونَ",
      correctAyahArabic: "كَلَّا سَيَعْلَمُونَ",
      correctAyahTranslation: "Sekali-kali tidak; kelak mereka akan mengetahui.",
      wrongCount: 1,
      resolved: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("mistakes").doc("78_4").update({
      resolved: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).collection("mistakes").get());
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("mistakes").get());

  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("surah_progress").doc("78").set({
      surahNumber: 78,
      juzNumber: 30,
      highestAyahPassed: 10,
      totalAyahs: 40,
      flawlessCompleted: false,
      bestCombo: 5,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertFails(bob.collection("users").doc(ALICE_UID).collection("surah_progress").get());
});

test("Leaderboard enforces publicEntry filter on list and owner-only writes", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  await assertSucceeds(alice.collection("leaderboard").doc(ALICE_UID).set(validLeaderboard(ALICE_UID, ts)));

  // Filtered query matching Kotlin repository succeeds
  await assertSucceeds(bob.collection("leaderboard").where("publicEntry", "==", true).get());

  // Unfiltered list query fails
  await assertFails(bob.collection("leaderboard").get());

  // Cross-user leaderboard modification fails
  await assertFails(bob.collection("leaderboard").doc(ALICE_UID).update({ xp: 99999, updatedAt: new Date(Date.now() - 500) }));

  // Future timestamp rejected
  await assertFails(
    bob.collection("leaderboard").doc(BOB_UID).set(validLeaderboard(BOB_UID, new Date(Date.now() + 60000)))
  );
});
