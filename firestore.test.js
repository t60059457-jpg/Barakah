const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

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

function pastDate(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
}

test("Unauthenticated user cannot read or write any Barakah collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("tasks").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("tasks").doc("t1").set({
      userId: ALICE_UID,
      title: "Hack",
      category: "KERJA",
      priority: "TINGGI",
      completed: false,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Cross-user isolation blocks Bob from reading or modifying Alice's data", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).collection("tasks").doc("t1").set({
      userId: ALICE_UID,
      title: "Murajaah Juz 30",
      category: "IBADAH",
      priority: "TINGGI",
      completed: false,
      createdAt: pastDate(10000),
      updatedAt: pastDate(10000),
    });
    await db.collection("users").doc(ALICE_UID).collection("transactions").doc("tx1").set({
      userId: ALICE_UID,
      title: "Sedekah Jumat",
      amount: 50000,
      txType: "EXPENSE",
      category: "SEDEKAH",
      dateKey: "2026-12-25",
      createdAt: pastDate(10000),
      updatedAt: pastDate(10000),
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tasks").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tasks").doc("t1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("tasks").doc("t1").update({ completed: true }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx1").delete());
});

test("Owner can create, list, update, and delete tasks aligned with Kotlin payloads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").set({
      userId: ALICE_UID,
      title: "Selesaikan laporan mingguan",
      description: "Kirim sebelum Ashar",
      category: "KERJA",
      priority: "TINGGI",
      dueDateKey: "2026-12-25",
      completed: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // List matches repository query (no extra filter needed on user-scoped subcollection)
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("tasks").get());

  // Partial update toggling completed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").update({
      completed: true,
      updatedAt: pastDate(1000),
    })
  );

  // Reject ghost field / @DocumentId id field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_2").set({
      id: "task_2",
      userId: ALICE_UID,
      title: "Invalid ID field",
      category: "KERJA",
      priority: "SEDANG",
      completed: false,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject future timestamp spoofing
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_3").set({
      userId: ALICE_UID,
      title: "Future time",
      category: "KERJA",
      priority: "SEDANG",
      completed: false,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("tasks").doc("task_1").delete());
});

test("Transactions, prayer logs, quran progress, dzikir, agenda, quiz, and gratitude rules match Kotlin", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = pastDate(5000);

  // User profile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Ahmad",
      cityId: "jakarta",
      dailyTaskGoal: 5,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(aliceDb.collection("users").get());

  // Transaction
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").set({
      userId: ALICE_UID,
      title: "Gaji Bulanan",
      amount: 8500000,
      txType: "INCOME",
      category: "GAJI",
      dateKey: "2026-12-25",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_bad").set({
      userId: ALICE_UID,
      title: "Negatif",
      amount: -5000,
      txType: "EXPENSE",
      category: "MAKAN",
      dateKey: "2026-12-25",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Prayer log
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("prayer_logs").doc("2026-12-25").set({
      userId: ALICE_UID,
      dateKey: "2026-12-25",
      subuh: true,
      dzuhur: true,
      ashar: false,
      maghrib: false,
      isya: false,
      dhuha: true,
      tahajud: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Quran progress
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quran_progress").doc("state").set({
      userId: ALICE_UID,
      lastSurahNumber: 1,
      lastSurahName: "Al-Fatihah",
      lastAyahNumber: 7,
      bookmarkedKeys: ["1:1", "2:255"],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Dzikir state
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("dzikir_state").doc("summary").set({
      userId: ALICE_UID,
      totalCount: 99,
      todayCount: 33,
      currentCount: 33,
      activePresetId: "subhanallah",
      todayDateKey: "2026-12-25",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Agenda event
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("agenda_events").doc("ev_1").set({
      userId: ALICE_UID,
      title: "Kajian Ba'da Maghrib",
      dateKey: "2026-12-25",
      startTime: "18:30",
      location: "Masjid Agung",
      category: "KAJIAN",
      reminderEnabled: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Quiz result (immutable once created)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quiz_results").doc("qr_1").set({
      userId: ALICE_UID,
      topicId: "fiqih_sholat",
      topicTitle: "Fiqih Sholat",
      correctCount: 5,
      totalQuestions: 5,
      xpEarned: 100,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("quiz_results").doc("qr_1").update({
      xpEarned: 999,
      updatedAt: pastDate(1000),
    })
  );

  // Gratitude note
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("gratitude_notes").doc("gn_1").set({
      userId: ALICE_UID,
      content: "Alhamdulillah pagi ini bisa sholat Subuh tepat waktu.",
      mood: "BERSYUKUR",
      dateKey: "2026-12-25",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});
