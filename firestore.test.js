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
const ADMIN_UID = "admin_nexora_1";
const ADMIN_EMAIL = "zahidmarth40wb@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastTime(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

function futureTime(offsetMs = 60000) {
  return new Date(Date.now() + offsetMs);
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

test("Unauthenticated users are denied all reads and writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("courses").where("approvalStatus", "==", "APPROVED").get());
  await assertFails(unauthDb.collection("certificateRegistry").doc("NX-2026-0001").get());
  await assertFails(unauthDb.collection("supportTickets").where("userId", "==", ALICE_UID).get());
});

test("UserProfile: owner create/update works, role self-escalation and cross-user read fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const created = pastTime(10000);

  // Valid create mirroring Kotlin UserProfile map (no "id" key)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Khan",
      username: "alice_k",
      email: "alice@example.com",
      bio: "CS Learner",
      role: "STUDENT",
      planTier: "FREE",
      preferredLanguage: "English",
      darkModeEnabled: true,
      bookmarkedCourseIds: [],
      aiPromptCount: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredLanguage: "Urdu",
      bookmarkedCourseIds: ["course_ai_fundamentals"],
      aiPromptCount: 3,
      updatedAt: pastTime(1000),
    })
  );

  // Reject role self-escalation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
      updatedAt: pastTime(500),
    })
  );

  // Reject shadow field injection
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isVerified: true,
      updatedAt: pastTime(500),
    })
  );

  // Reject tampered future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      bio: "Future bio",
      updatedAt: futureTime(),
    })
  );

  // Reject cross-user PII read
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());

  // Reject spoofed unverified admin email
  const spoofAdminDb = testEnv.authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  await assertFails(spoofAdminDb.collection("users").doc(ALICE_UID).get());

  // Verified admin can read user profile
  const realAdminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  await assertSucceeds(realAdminDb.collection("users").doc(ALICE_UID).get());
});

test("Enrollments, QuizResults, Certificates, AI Conversations & Notifications: owner isolated", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const t0 = pastTime(10000);

  // Enrollment create & update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("enrollments").doc("course_web_dev").set({
      courseId: "course_web_dev",
      courseTitle: "Full-Stack Web Engineering",
      category: "Web Development",
      completedLessonIds: [],
      totalLessons: 4,
      progressPercent: 0,
      enrolledAt: t0,
      updatedAt: t0,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("enrollments").doc("course_web_dev").update({
      completedLessonIds: ["lesson_web_1"],
      progressPercent: 25,
      updatedAt: pastTime(1000),
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("enrollments").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("enrollments").get());

  // QuizResult create (immutable)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quizResults").doc("quiz_1").set({
      courseId: "course_web_dev",
      courseTitle: "Full-Stack Web Engineering",
      quizTitle: "Web Engineering Final Exam",
      score: 4,
      totalQuestions: 5,
      percent: 80,
      passed: true,
      durationSeconds: 180,
      createdAt: t0,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("quizResults").doc("quiz_1").update({ score: 5 })
  );

  // Certificate + CertificateRegistry single-doc verification (no list)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("certificates").doc("NX-2026-AB12").set({
      certificateCode: "NX-2026-AB12",
      studentName: "Alice Khan",
      courseId: "course_web_dev",
      courseTitle: "Full-Stack Web Engineering",
      instructorName: "Dr. Elena Vance",
      completionDateLabel: "Dec 13, 2026",
      issuedAt: t0,
    })
  );
  await assertSucceeds(
    aliceDb.collection("certificateRegistry").doc("NX-2026-AB12").set({
      ownerId: ALICE_UID,
      certificateCode: "NX-2026-AB12",
      studentName: "Alice Khan",
      courseTitle: "Full-Stack Web Engineering",
      completionDateLabel: "Dec 13, 2026",
      issuedAt: t0,
    })
  );
  await assertSucceeds(bobDb.collection("certificateRegistry").doc("NX-2026-AB12").get());
  await assertFails(bobDb.collection("certificateRegistry").get());

  // AI Conversation + Messages
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("aiConversations").doc("conv_1").set({
      title: "Explain Recursion",
      language: "English",
      subject: "Programming",
      courseContextTitle: "Full-Stack Web Engineering",
      lastMessagePreview: "How does recursion work?",
      messageCount: 1,
      createdAt: t0,
      updatedAt: t0,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("aiConversations").doc("conv_1").collection("messages").doc("msg_1").set({
      role: "user",
      text: "How does recursion work?",
      language: "English",
      createdAt: t0,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("aiConversations").get());

  // Notification
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1").set({
      title: "Welcome to Nexora",
      body: "Start exploring courses or ask Nexora AI Tutor.",
      category: "SYSTEM",
      read: false,
      createdAt: t0,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1").update({ read: true })
  );
});

test("Courses: instructor creation, filtered queries, and admin approval workflow", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const t0 = pastTime(10000);

  // Instructor creates PENDING course
  await assertSucceeds(
    aliceDb.collection("courses").doc("custom_py_101").set({
      authorId: ALICE_UID,
      authorName: "Alice Khan",
      title: "Python Data Algorithms",
      description: "Master data structures and problem solving in Python step-by-step.",
      category: "Programming",
      difficulty: "Intermediate",
      durationLabel: "6h 30m",
      lessonCount: 6,
      approvalStatus: "PENDING",
      objectives: ["Master recursion", "Analyze Big-O complexity"],
      createdAt: t0,
      updatedAt: t0,
    })
  );

  // Non-admin cannot self-approve course
  await assertFails(
    aliceDb.collection("courses").doc("custom_py_101").update({
      approvalStatus: "APPROVED",
      updatedAt: pastTime(1000),
    })
  );

  // Bob cannot see Alice's PENDING course or run unfiltered list
  await assertFails(bobDb.collection("courses").doc("custom_py_101").get());
  await assertFails(bobDb.collection("courses").get());

  // Alice can query her own courses
  await assertSucceeds(aliceDb.collection("courses").where("authorId", "==", ALICE_UID).get());

  // Admin approves course
  await assertSucceeds(
    adminDb.collection("courses").doc("custom_py_101").update({
      approvalStatus: "APPROVED",
      updatedAt: pastTime(500),
    })
  );

  // Bob can now query APPROVED courses
  await assertSucceeds(bobDb.collection("courses").where("approvalStatus", "==", "APPROVED").get());
});

test("SupportTickets: owner creates/lists own tickets; admin can resolve", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const t0 = pastTime(5000);

  await assertSucceeds(
    aliceDb.collection("supportTickets").doc("ticket_1").set({
      userId: ALICE_UID,
      senderName: "Alice Khan",
      senderEmail: "alice@example.com",
      topic: "Certificate Question",
      message: "How do I verify my course certificate code?",
      status: "OPEN",
      createdAt: t0,
      updatedAt: t0,
    })
  );

  await assertSucceeds(aliceDb.collection("supportTickets").where("userId", "==", ALICE_UID).get());
  await assertFails(bobDb.collection("supportTickets").doc("ticket_1").get());
  await assertFails(bobDb.collection("supportTickets").get());
  await assertSucceeds(
    adminDb.collection("supportTickets").doc("ticket_1").update({
      status: "RESOLVED",
      updatedAt: pastTime(500),
    })
  );
});
