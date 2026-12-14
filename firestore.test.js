const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_123";
const BOB_UID = "bob_student_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msAgo = 2000) {
  return new Date(Date.now() - msAgo);
}

function validAdmissionPayload(uid = ALICE_UID) {
  const ts = pastDate(5000);
  return {
    userId: uid,
    referenceCode: "BLISS-2026-4821",
    studentName: "Aarav Patel",
    dob: "14 May 2010",
    studentPhone: "9876543210",
    email: "aarav@example.com",
    currentSchool: "Junagadh High School",
    courseName: "Foundation Academic Program [Editable]",
    currentClass: "Class 10",
    preferredBatch: "Morning Batch",
    goals: "Strengthen mathematics concepts",
    guardianName: "Rajesh Patel",
    guardianPhone: "9876501234",
    address: "Near Reliance Mall, Junagadh, Gujarat",
    referralSource: "Google Maps / Search",
    status: "Submitted",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validTestSchedulePayload(uid = ALICE_UID) {
  const ts = pastDate(5000);
  return {
    userId: uid,
    title: "Weekly Concept Assessment",
    subject: "Mathematics",
    examDateLabel: "Saturday",
    timeSlot: "09:00 AM - 10:30 AM",
    syllabus: "Algebra and quadratic equations",
    completed: false,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validStudyNotePayload(uid = ALICE_UID) {
  const ts = pastDate(5000);
  return {
    userId: uid,
    title: "Core Formula Sheet",
    subject: "Mathematics",
    chapter: "Unit 1",
    contentBody: "Quadratic formula: x = (-b +- sqrt(b^2 - 4ac)) / 2a",
    fileTag: "Formula Bank",
    bookmarked: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validProgressPayload(uid = ALICE_UID) {
  const ts = pastDate(5000);
  return {
    userId: uid,
    subject: "Mathematics",
    testName: "Unit Test 1",
    scoreObtained: 44,
    maxScore: 50,
    dateLabel: "Week 1",
    remarks: "Strong performance on algebra",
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

test("Unauthenticated users cannot read or write any Bliss Academy collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("admissionApplications").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("admissionApplications")
      .doc("app_1")
      .set(validAdmissionPayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("testSchedules").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("studyNotes").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("progressRecords").get()
  );
});

test("AdmissionApplications: owner create, list, withdraw, terminal lock, and shadow/id field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("admissionApplications");

  // Empty list query matches Kotlin repository
  await assertSucceeds(col.get());

  // Valid create
  await assertSucceeds(col.doc("app_1").set(validAdmissionPayload(ALICE_UID)));

  // Reject extra @DocumentId 'id' field or ghost field
  await assertFails(
    col.doc("app_bad_id").set({ ...validAdmissionPayload(ALICE_UID), id: "app_bad_id" })
  );
  await assertFails(
    col.doc("app_ghost").set({ ...validAdmissionPayload(ALICE_UID), isAdmin: true })
  );

  // Reject future timestamp
  await assertFails(
    col.doc("app_future").set({
      ...validAdmissionPayload(ALICE_UID),
      createdAt: new Date(Date.now() + 60000),
    })
  );

  // Reject non-Submitted initial status
  await assertFails(
    col.doc("app_confirmed").set({
      ...validAdmissionPayload(ALICE_UID),
      status: "Confirmed",
    })
  );

  // Valid withdraw action
  await assertSucceeds(
    col.doc("app_1").update({
      status: "Withdrawn",
      updatedAt: pastDate(500),
    })
  );

  // Terminal state lock: cannot update once Withdrawn
  await assertFails(
    col.doc("app_1").update({
      status: "Submitted",
      updatedAt: pastDate(200),
    })
  );

  // Cross-user PII isolation check
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("admissionApplications").doc("app_1").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("admissionApplications").get()
  );
});

test("TestSchedules: owner CRUD, partial completion toggle, immutable createdAt, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("testSchedules");

  await assertSucceeds(col.get());
  await assertSucceeds(col.doc("test_1").set(validTestSchedulePayload(ALICE_UID)));

  // Partial update toggle completed (mirrors Kotlin repository)
  await assertSucceeds(
    col.doc("test_1").update({
      completed: true,
      updatedAt: pastDate(500),
    })
  );

  // Reject createdAt tamper
  await assertFails(
    col.doc("test_1").update({
      createdAt: pastDate(200),
      updatedAt: pastDate(200),
    })
  );

  // Cross-user isolation
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("testSchedules").doc("test_1").delete()
  );

  await assertSucceeds(col.doc("test_1").delete());
});

test("StudyNotes: owner CRUD, bookmark toggle, bounds validation, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("studyNotes");

  await assertSucceeds(col.get());
  await assertSucceeds(col.doc("note_1").set(validStudyNotePayload(ALICE_UID)));

  // Partial update toggle bookmark
  await assertSucceeds(
    col.doc("note_1").update({
      bookmarked: false,
      updatedAt: pastDate(500),
    })
  );

  // Reject too-short body
  await assertFails(
    col.doc("note_short").set({
      ...validStudyNotePayload(ALICE_UID),
      contentBody: "abc",
    })
  );

  // Cross-user isolation
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("studyNotes").doc("note_1").get()
  );

  await assertSucceeds(col.doc("note_1").delete());
});

test("ProgressRecords: owner CRUD, scoreObtained <= maxScore invariant, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("progressRecords");

  await assertSucceeds(col.get());
  await assertSucceeds(col.doc("prog_1").set(validProgressPayload(ALICE_UID)));

  // Reject scoreObtained > maxScore
  await assertFails(
    col.doc("prog_invalid").set({
      ...validProgressPayload(ALICE_UID),
      scoreObtained: 120,
      maxScore: 100,
    })
  );

  // Cross-user isolation
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("progressRecords").doc("prog_1").get()
  );

  await assertSucceeds(col.doc("prog_1").delete());
});
