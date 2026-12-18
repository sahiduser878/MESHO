const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_1001";
const BOB_UID = "bob_2002";
const ADMIN_UID = "admin_9001";
const OWNER_EMAIL = "sahid50534@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
}

function validUser(uid, displayCode = "MG1001", refCode = "ABC123") {
  const ts = pastDate(10000);
  return {
    userId: uid,
    displayCode,
    displayName: "Alice User",
    email: "alice@example.com",
    mobileNumber: "9876543210",
    referralCode: refCode,
    preferredLanguage: "en",
    privacyAccepted: true,
    profileCompleted: false,
    suspended: false,
    balancePoints: 0,
    todayEarnings: 0,
    todayPromotion: 0,
    totalEarned: 0,
    totalCommission: 0,
    approvedTasksToday: 0,
    streakDays: 0,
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("tasks").where("active", "==", true).get());
  await assertFails(unauth.collection("withdrawals").where("userId", "==", ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(validUser(ALICE_UID)));
});

test("User profile isolation and immutable balance protection", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();

  // Valid initial profile creation
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(validUser(ALICE_UID)));

  // Reject creating profile with fake starting balance
  await assertFails(
    bob.collection("users").doc(BOB_UID).set({
      ...validUser(BOB_UID, "MG2002", "XYZ789"),
      balancePoints: 50000,
    })
  );

  // Cross-user PII read denied
  await assertFails(bob.collection("users").doc(ALICE_UID).get());

  // Owner can update allowed profile fields only
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      mobileNumber: "9123456789",
      privacyAccepted: true,
      profileCompleted: true,
      preferredLanguage: "hi",
      updatedAt: pastDate(1000),
    })
  );

  // Owner cannot inflate balance or unsuspend self
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      balancePoints: 99999,
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      suspended: true,
      updatedAt: pastDate(500),
    })
  );

  // Regular user cannot list all users
  await assertFails(alice.collection("users").get());
});

test("Email spoofing rejected without email_verified=true", async () => {
  const spoofed = testEnv
    .authenticatedContext("spoof_1", { email: OWNER_EMAIL, email_verified: false })
    .firestore();
  await assertFails(spoofed.collection("users").get());

  const realAdmin = testEnv
    .authenticatedContext(ADMIN_UID, { email: OWNER_EMAIL, email_verified: true })
    .firestore();
  await assertSucceeds(realAdmin.collection("users").get());
});

test("Task creation, active listing, and duplicate submission prevention", async () => {
  const admin = testEnv
    .authenticatedContext(ADMIN_UID, { email: OWNER_EMAIL, email_verified: true })
    .firestore();
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = pastDate(10000);

  await assertSucceeds(
    admin.collection("tasks").doc("task_001").set({
      taskCode: "MG-T001",
      title: "Visit Official Blog",
      category: "WEBSITE",
      description: "Open article and capture screenshot proof.",
      instructions: "Stay 30 seconds and take screenshot.",
      url: "https://example.com/article",
      rewardPoints: 15,
      dailyLimit: 100,
      assignmentType: "ALL",
      active: true,
      createdBy: ADMIN_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Non-admin cannot create tasks
  await assertFails(
    alice.collection("tasks").doc("task_hack").set({
      taskCode: "MG-HACK",
      title: "Fake Task",
      category: "WEBSITE",
      description: "Hack",
      url: "https://example.com",
      rewardPoints: 9999,
      assignmentType: "ALL",
      active: true,
      createdBy: ALICE_UID,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Aligned active task query succeeds; unfiltered query fails for regular user
  await assertSucceeds(alice.collection("tasks").where("active", "==", true).get());
  await assertFails(alice.collection("tasks").get());

  // Valid submission with composite ID alice_1001_task_001
  const subId = `${ALICE_UID}_task_001`;
  await assertSucceeds(
    alice.collection("taskSubmissions").doc(subId).set({
      transactionId: "TXN001",
      userId: ALICE_UID,
      userDisplayCode: "MG1001",
      taskId: "task_001",
      taskCode: "MG-T001",
      taskTitle: "Visit Official Blog",
      rewardPoints: 15,
      proofNote: "Completed",
      status: "PENDING",
      createdAt: pastDate(2000),
      updatedAt: pastDate(2000),
    })
  );

  // Tampered reward amount rejected
  await assertFails(
    alice.collection("taskSubmissions").doc(`${ALICE_UID}_task_002`).set({
      transactionId: "TXN002",
      userId: ALICE_UID,
      taskId: "task_001",
      taskTitle: "Visit Official Blog",
      rewardPoints: 999,
      status: "PENDING",
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );

  // User cannot self-approve
  await assertFails(
    alice.collection("taskSubmissions").doc(subId).update({
      status: "APPROVED",
      updatedAt: pastDate(500),
    })
  );

  // Admin can approve
  await assertSucceeds(
    admin.collection("taskSubmissions").doc(subId).update({
      status: "APPROVED",
      reviewedBy: ADMIN_UID,
      updatedAt: pastDate(500),
    })
  );
});

test("Withdrawals enforce minimum 12000 pts, balance check, and bank PII isolation", async () => {
  const ts = pastDate(10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).set({
      ...validUser(ALICE_UID),
      balancePoints: 15000,
    });
  });

  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();

  const wPayload = {
    withdrawalId: "WD1001",
    userId: ALICE_UID,
    userDisplayCode: "MG1001",
    method: "Bank Transfer",
    country: "India",
    bankName: "State Bank of India",
    accountHolderName: "Alice User",
    accountNumber: "123456789012",
    phoneNumber: "9876543210",
    ifscCode: "SBIN0001234",
    requestedPoints: 12000,
    feePoints: 200,
    payablePoints: 11800,
    inrAmount: 200,
    status: "PENDING",
    dateKey: "2026-12-18",
    createdAt: ts,
    updatedAt: ts,
  };

  await assertSucceeds(alice.collection("withdrawals").doc("WD1001").set(wPayload));
  await assertFails(bob.collection("withdrawals").doc("WD1001").get());
  await assertFails(
    alice.collection("withdrawals").doc("WD1002").set({
      ...wPayload,
      withdrawalId: "WD1002",
      requestedPoints: 6000, // below minimum 12000
    })
  );
});

test("Daily check-in requires 40 approved tasks today", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).set({
      ...validUser(ALICE_UID),
      approvedTasksToday: 25,
    });
    await ctx.firestore().collection("users").doc(BOB_UID).set({
      ...validUser(BOB_UID, "MG2002", "XYZ789"),
      approvedTasksToday: 40,
    });
  });

  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertFails(
    alice.collection("dailyCheckins").doc(`${ALICE_UID}_2026-12-18`).set({
      userId: ALICE_UID,
      dateKey: "2026-12-18",
      dayNumber: 1,
      approvedTasksCount: 25,
      rewardPoints: 60,
      status: "CLAIMED",
      createdAt: pastDate(1000),
    })
  );

  await assertSucceeds(
    bob.collection("dailyCheckins").doc(`${BOB_UID}_2026-12-18`).set({
      userId: BOB_UID,
      dateKey: "2026-12-18",
      dayNumber: 1,
      approvedTasksCount: 40,
      rewardPoints: 60,
      status: "CLAIMED",
      createdAt: pastDate(1000),
    })
  );
});

test("ReferralCodes lookup blocks list for non-admins and allows single get", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    alice.collection("referralCodes").doc("ABC123").set({
      userId: ALICE_UID,
      displayCode: "MG1001",
      createdAt: pastDate(1000),
    })
  );
  await assertSucceeds(bob.collection("referralCodes").doc("ABC123").get());
  await assertFails(bob.collection("referralCodes").get());
});
