const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE = "alice_uid_01";
const BOB = "bob_uid_02";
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users are denied all access", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE).get());
  await assertFails(unauth.collection("users").doc(ALICE).collection("activities").get());
  await assertFails(
    unauth.collection("users").doc(ALICE).collection("activities").doc("act1").set({
      userId: ALICE,
      dateKey: "2026-12-28",
      title: "Hack",
      category: "DSA",
      startMinute: 600,
      endMinute: 660,
      plannedMinutes: 60,
      actualMinutes: 0,
      priority: "HIGH",
      status: "PLANNED",
      commitmentType: "FLEXIBLE",
      aiPlanned: false,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("User profile create, partial update, cross-user denial, and immutable createdAt", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).set({
      userId: ALICE,
      fullName: "Bindu",
      email: "bindu@example.com",
      college: "State Engineering College",
      wakeTime: "06:30",
      sleepTime: "23:00",
      goals: ["DSA", "Academics"],
      themeMode: "LIGHT",
      onboardingDone: true,
      focusDurationMinutes: 45,
      breakDurationMinutes: 10,
      dailyFocusTargetMinutes: 240,
      remindersEnabled: true,
      focusCheckInsEnabled: true,
      reviewRemindersEnabled: true,
      aiApprovalRequired: true,
      aiUseHistory: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial update allowed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).update({
      themeMode: "DARK",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE).get());
  await assertFails(bobDb.collection("users").doc(ALICE).update({ fullName: "Intruder", updatedAt: new Date(Date.now() - 1000) }));

  // Shadow/ghost field denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt mutation denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Activities CRUD, time range validation, list scoping, and @DocumentId rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const bobDb = testEnv.authenticatedContext(BOB).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).collection("activities").doc("dsa_hashing").set({
      userId: ALICE,
      dateKey: "2026-12-28",
      title: "Java DSA - Hashing",
      category: "DSA",
      startMinute: 1140,
      endMinute: 1230,
      plannedMinutes: 90,
      actualMinutes: 0,
      priority: "HIGH",
      status: "PLANNED",
      commitmentType: "FLEXIBLE",
      aiPlanned: true,
      checklist: ["Watch lesson", "Write notes"],
      completedChecklist: [],
      subjectName: "Java & DSA",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Matching list query succeeds (even filtered by dateKey)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).collection("activities").where("dateKey", "==", "2026-12-28").get()
  );
  // Bob cannot list Alice's activities
  await assertFails(bobDb.collection("users").doc(ALICE).collection("activities").get());

  // Invalid time range (endMinute <= startMinute) denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE).collection("activities").doc("bad_time").set({
      userId: ALICE,
      dateKey: "2026-12-28",
      title: "Invalid",
      category: "DSA",
      startMinute: 800,
      endMinute: 700,
      plannedMinutes: 60,
      actualMinutes: 0,
      priority: "LOW",
      status: "PLANNED",
      commitmentType: "FLEXIBLE",
      aiPlanned: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Explicit @DocumentId 'id' key rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE).collection("activities").doc("with_id").set({
      id: "with_id",
      userId: ALICE,
      dateKey: "2026-12-28",
      title: "Bad ID key",
      category: "DSA",
      startMinute: 600,
      endMinute: 660,
      plannedMinutes: 60,
      actualMinutes: 0,
      priority: "LOW",
      status: "PLANNED",
      commitmentType: "FLEXIBLE",
      aiPlanned: false,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Proposals, FocusSessions, Distractions, Subjects, StudyRecords, and DailyReviews", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE).firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).collection("proposals").doc("prop1").set({
      userId: ALICE,
      dateKey: "2026-12-28",
      title: "Balanced DSA Day",
      explanation: "Fits around college hours.",
      status: "PENDING",
      items: [
        { title: "Java Hashing", startMinute: 1140, endMinute: 1230, category: "DSA" }
      ],
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).collection("focusSessions").doc("fs1").set({
      userId: ALICE,
      dateKey: "2026-12-28",
      activityId: "dsa_hashing",
      activityTitle: "Java DSA - Hashing",
      category: "DSA",
      startedAtMs: Date.now() - 60000,
      endedAtMs: Date.now() - 1000,
      durationMinutes: 25,
      status: "COMPLETED",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).collection("distractions").doc("d1").set({
      userId: ALICE,
      dateKey: "2026-12-28",
      category: "PHONE",
      durationMinutes: 15,
      reason: "Checked messages",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).collection("subjects").doc("sub1").set({
      userId: ALICE,
      name: "Java & DSA",
      priority: "HIGH",
      topicCount: 4,
      completedCount: 1,
      latestActivity: "Hashing basics",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).collection("studyRecords").doc("rec1").set({
      userId: ALICE,
      dateKey: "2026-12-28",
      subjectId: "sub1",
      subjectName: "Java & DSA",
      topicName: "Hashing",
      resourceName: "Kunal Kushwaha",
      plannedMinutes: 90,
      actualMinutes: 75,
      problemsSolved: 2,
      understandingRating: 4,
      revisionRequired: true,
      status: "LEARNING",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE).collection("dailyReviews").doc("2026-12-28").set({
      userId: ALICE,
      dateKey: "2026-12-28",
      completedReflection: "Finished Hashing video.",
      focusRating: "GOOD",
      dsaTimeEnough: "YES",
      aiGenerated: false,
      aiTomorrowSuggestions: ["Solve two Easy/Medium problems"],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Tampered future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE).collection("distractions").doc("d_future").set({
      userId: ALICE,
      dateKey: "2026-12-28",
      category: "PHONE",
      durationMinutes: 10,
      createdAt: new Date(Date.now() + 120000),
      updatedAt: new Date(Date.now() + 120000),
    })
  );
});
