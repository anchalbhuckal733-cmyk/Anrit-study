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
const ADMIN_UID = "admin_anchal";
const ADMIN_EMAIL = "anchalbhuckal733@gmail.com";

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

test("Unauthenticated user: denied access to user subcollections, feedback, and catalog", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(unauthDb.collection("curated_news").where("published", "==", true).get());
  await assertFails(
    unauthDb.collection("feedback").doc("fb_1").set({
      userId: ALICE_UID,
      authorName: "Alice",
      category: "GENERAL",
      message: "Hello",
      status: "open",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Authenticated owner: bookmarks and planner CRUD succeed and reject cross-user or ghost fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("bm_1").set({
      type: "AI_ANSWER",
      title: "Newton's Laws",
      subtitle: "Physics Class 11",
      content: "Every body continues in its state of rest...",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookmarks").doc("bm_ghost").set({
      id: "bm_ghost",
      type: "AI_ANSWER",
      title: "Bad",
      subtitle: "Sub",
      content: "Body",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("planner").doc("task_1").set({
      title: "Revise HSSC CET Polity",
      subject: "Polity",
      examTag: "HSSC CET",
      targetMinutes: 45,
      done: false,
      scheduledDate: "2026-11-27",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("planner").doc("task_1").update({
      done: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("planner").doc("task_1").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Feedback: student can create & list own feedback; spoofed email rejected; verified admin can resolve", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const spoofedAdminDb = testEnv.authenticatedContext("spoof_1", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("feedback").doc("fb_1").set({
      userId: ALICE_UID,
      authorName: "Alice",
      category: "FEATURE",
      message: "Great 3D Haryana map!",
      status: "open",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("feedback").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("feedback").get());
  await assertFails(spoofedAdminDb.collection("feedback").get());
  await assertFails(
    aliceDb.collection("feedback").doc("fb_1").update({
      status: "resolved",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(adminDb.collection("feedback").get());
  await assertSucceeds(
    adminDb.collection("feedback").doc("fb_1").update({
      status: "resolved",
      adminReply: "Thank you for studying with ANRIT STUDY!",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Admin catalog: only verified admin can write; signed-in students can list published items only", async () => {
  const studentDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const now = new Date(Date.now() - 5000);

  await assertFails(
    studentDb.collection("study_materials").doc("mat_1").set({
      title: "Fake Note",
      examOrClass: "SSC",
      subject: "Maths",
      language: "EN",
      content: "Test",
      published: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("study_materials").doc("mat_1").set({
      title: "HSSC CET Haryana GK Master Note",
      examOrClass: "HSSC CET",
      subject: "Haryana GK",
      language: "BOTH",
      content: "Haryana was formed on 1 November 1966...",
      published: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(studentDb.collection("study_materials").where("published", "==", true).get());
  await assertFails(studentDb.collection("study_materials").get());
});
