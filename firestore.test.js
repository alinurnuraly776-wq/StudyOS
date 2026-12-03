const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_1";
const BOB_UID = "bob_student_2";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

test("Unauthenticated users cannot read or write any StudyOS collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("notes").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("notes")
      .doc("note_1")
      .set({
        userId: ALICE_UID,
        title: "Test",
        content: "Body",
        subjectTag: "Алгебра",
        colorKey: "SKY",
        pinned: false,
        createdAt: past,
        updatedAt: past,
      })
  );
});

test("UserProfile: owner create, partial update, cross-user denial, shadow field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Алинур",
      selectedGrade: 8,
      totalPoints: 120,
      streakDays: 3,
      darkModeEnabled: false,
      soundEnabled: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      lastLessonId: "alg_1",
      lastSubjectId: "algebra",
      totalPoints: 150,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("StudyNotes: create, pin/edit update, list, delete, and reject invalid fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("notes")
      .doc("note_1")
      .set({
        userId: ALICE_UID,
        title: "Формула Виета",
        content: "x1 + x2 = -b/a, x1 * x2 = c/a",
        subjectTag: "Алгебра",
        colorKey: "VIOLET",
        pinned: true,
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").get()
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("notes")
      .doc("note_1")
      .update({
        pinned: false,
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("notes").get()
  );

  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("notes")
      .doc("note_bad_id")
      .set({
        id: "note_bad_id",
        userId: ALICE_UID,
        title: "Bad",
        content: "Has id field",
        subjectTag: "Алгебра",
        colorKey: "SKY",
        pinned: false,
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("notes")
      .doc("note_1")
      .delete()
  );
});

test("LessonProgress, QuizResults, Homework, CalcHistory: valid writes and security bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("lessonProgress")
      .doc("alg_linear")
      .set({
        userId: ALICE_UID,
        lessonId: "alg_linear",
        subjectId: "algebra",
        completed: true,
        practiceScore: 100,
        createdAt: past,
        updatedAt: past,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("quizResults")
      .doc("qr_1")
      .set({
        userId: ALICE_UID,
        subjectId: "algebra",
        subjectTitle: "Алгебра",
        topicTitle: "Квадратные уравнения",
        difficulty: "MEDIUM",
        grade: 8,
        score: 9,
        totalQuestions: 10,
        percentage: 90,
        pointsEarned: 135,
        createdAt: past,
        updatedAt: past,
      })
  );

  // Quiz results are immutable (no update allowed)
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("quizResults")
      .doc("qr_1")
      .update({
        score: 10,
        updatedAt: new Date(Date.now() - 500),
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("homework")
      .doc("hw_1")
      .set({
        userId: ALICE_UID,
        title: "Решить №145–148",
        subjectTitle: "Алгебра",
        dueDateLabel: "Завтра",
        priority: "HIGH",
        completed: false,
        createdAt: past,
        updatedAt: past,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("calcHistory")
      .doc("calc_1")
      .set({
        userId: ALICE_UID,
        expression: "(15 + 25) * 2",
        result: "80",
        createdAt: past,
        updatedAt: past,
      })
  );

  // Future timestamp tampering must fail
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("calcHistory")
      .doc("calc_future")
      .set({
        userId: ALICE_UID,
        expression: "2+2",
        result: "4",
        createdAt: new Date(Date.now() + 60000),
        updatedAt: new Date(Date.now() + 60000),
      })
  );
});
