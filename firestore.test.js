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
const ADMIN_UID = "admin_user_99";
const ADMIN_EMAIL = "upadhyayraj2006@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msAgo = 2000) {
  return new Date(Date.now() - msAgo);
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

function validProfile(uid) {
  const now = pastDate();
  return {
    userId: uid,
    displayName: "Aarav Verma",
    email: "aarav@example.com",
    board: "UP_BOARD",
    studentClass: "CLASS_12",
    stream: "SCIENCE_PCM",
    subjects: ["Physics", "Chemistry", "Mathematics", "English", "Hindi"],
    preferredLanguage: "hi",
    studyGoal: "Score 95% in UP Board Class 12 Science",
    examDate: "2027-02-24",
    dailyStudyMinutes: 180,
    totalStudyMinutes: 0,
    testsCompleted: 0,
    createdAt: now,
    updatedAt: now,
  };
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));
  await assertFails(db.collection("users").doc(ALICE_UID).collection("mistakes").get());
  await assertFails(db.collection("curatedContent").where("published", "==", true).get());
  await assertFails(db.collection("feedback").get());
});

test("Student profile: owner create, partial update, shadow-field block, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Partial update preserving createdAt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredLanguage: "en",
      dailyStudyMinutes: 240,
      updatedAt: pastDate(500),
    })
  );

  // Reject ghost/privilege escalation field (Shadow Update test)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: pastDate(500),
    })
  );

  // Reject mutating createdAt
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: pastDate(100),
      updatedAt: pastDate(100),
    })
  );

  // Reject future timestamp
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      ...validProfile(BOB_UID),
      createdAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user isolation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked", updatedAt: pastDate(500) }));
  await assertFails(aliceDb.collection("users").get());
});

test("Mistake notebook: owner CRUD succeeds, @DocumentId 'id' rejected, cross-user blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate();

  const mistakePayload = {
    userId: ALICE_UID,
    subject: "Physics",
    chapter: "Electrostatics",
    category: "IMPORTANT_FORMULA",
    title: "Gauss Law",
    questionText: "State Gauss Law in electrostatics.",
    solutionNotes: "Total electric flux through a closed surface equals q_enclosed / epsilon_0.",
    formula: "Phi = q / epsilon_0",
    mastered: false,
    reviewCount: 0,
    createdAt: now,
    updatedAt: now,
  };

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("mistakes").doc("m_1").set(mistakePayload));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("mistakes").get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("mistakes").doc("m_1").update({
      mastered: true,
      reviewCount: 1,
      updatedAt: pastDate(500),
    })
  );

  // Reject extra 'id' field (must never mix @DocumentId with map 'id')
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("mistakes").doc("m_2").set({
      id: "m_2",
      ...mistakePayload,
    })
  );

  // Cross-user denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("mistakes").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("mistakes").doc("m_1").delete());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("mistakes").doc("m_1").delete());
});

test("Study tasks, mock tests, paper analyses, and chat sessions mirror Kotlin payloads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate();

  // Study Task
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("studyTasks").doc("t_1").set({
      userId: ALICE_UID,
      planTitle: "UP Board 30-Day Physics Plan",
      dayLabel: "Day 1",
      subject: "Physics",
      chapter: "Ray Optics",
      taskDescription: "Revise lens maker formula and solve 5 numericals.",
      taskType: "REVISION",
      durationMinutes: 45,
      completed: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("studyTasks").doc("t_1").update({
      completed: true,
      updatedAt: pastDate(500),
    })
  );

  // Mock Test Result
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("mockTests").doc("mt_1").set({
      userId: ALICE_UID,
      subject: "Chemistry",
      chapter: "Electrochemistry",
      testType: "CHAPTER_WISE",
      contentSource: "AI_GENERATED",
      totalQuestions: 5,
      correctCount: 4,
      scorePercent: 80,
      durationSeconds: 320,
      summaryNotes: "Strong on Nernst equation, review Kohlrausch law.",
      createdAt: now,
    })
  );
  // Immutable mock test update fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("mockTests").doc("mt_1").update({ scorePercent: 100 })
  );

  // Paper Analysis
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("paperAnalyses").doc("pa_1").set({
      userId: ALICE_UID,
      subject: "Mathematics",
      paperTitle: "UP Board 2024 Set 1",
      sourceType: "TEXT",
      paperCount: 1,
      verifiedStatsAvailable: false,
      reportSummary: "AI-estimated chapter distribution based on 1 uploaded paper.",
      topChapters: ["Integrals", "Matrices", "Differential Equations"],
      createdAt: now,
    })
  );

  // Tutor Message
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chatSessions").doc("cs_1").set({
      userId: ALICE_UID,
      subject: "Physics",
      mode: "TEXT_TUTOR",
      language: "hi",
      question: "ओम का नियम क्या है?",
      answer: "ओम के नियम के अनुसार V = IR...",
      createdAt: now,
    })
  );

  // Cross-user isolation on all subcollections
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("studyTasks").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("mockTests").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("paperAnalyses").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("chatSessions").get());
});

test("Feedback & Admin Curated Content: RBAC, verified email spoofing guard, and query alignment", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  const realAdminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const now = pastDate();

  // Ordinary student submits feedback (OPEN only)
  await assertSucceeds(
    aliceDb.collection("feedback").doc("fb_1").set({
      userId: ALICE_UID,
      category: "CONTENT_ERROR",
      message: "Please verify formula sign in Chapter 3.",
      status: "OPEN",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Filtered feedback query for owner succeeds; unfiltered fails
  await assertSucceeds(aliceDb.collection("feedback").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("feedback").get());

  // Ordinary student cannot moderate feedback status
  await assertFails(aliceDb.collection("feedback").doc("fb_1").update({ status: "RESOLVED", updatedAt: pastDate(500) }));

  // Unverified spoofed admin email cannot moderate or publish curated content
  await assertFails(spoofAdminDb.collection("feedback").doc("fb_1").update({ status: "RESOLVED", updatedAt: pastDate(500) }));
  await assertFails(
    spoofAdminDb.collection("curatedContent").doc("cc_1").set({
      contentType: "CHAPTER",
      board: "UP_BOARD",
      studentClass: "CLASS_12",
      subject: "Physics",
      title: "Alternating Current",
      body: "Verified syllabus notes.",
      published: true,
      createdBy: "spoof_uid",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Verified admin can moderate feedback and publish curated content
  await assertSucceeds(realAdminDb.collection("feedback").doc("fb_1").update({ status: "RESOLVED", updatedAt: pastDate(500) }));
  await assertSucceeds(
    realAdminDb.collection("curatedContent").doc("cc_1").set({
      contentType: "CHAPTER",
      board: "UP_BOARD",
      studentClass: "CLASS_12",
      subject: "Physics",
      title: "Alternating Current",
      body: "Verified UP Board Class 12 AC syllabus notes.",
      year: 2025,
      published: true,
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Ordinary student can read published curated content via filtered query, cannot write or read drafts
  await assertSucceeds(aliceDb.collection("curatedContent").where("published", "==", true).get());
  await assertFails(aliceDb.collection("curatedContent").get());
  await assertFails(aliceDb.collection("curatedContent").doc("cc_1").delete());

  // Ordinary student cannot grant themselves admin access
  await assertFails(aliceDb.collection("admins").doc(ALICE_UID).set({ email: "alice@example.com", grantedAt: now }));
});
