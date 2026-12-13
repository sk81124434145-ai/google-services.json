const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_root_001";
const ADMIN_EMAIL = "sk81124434145@gmail.com";
const ALICE_UID = "alice_user_123";
const BOB_UID = "bob_user_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(ms = 2000) {
  return new Date(Date.now() - ms);
}

function futureDate(ms = 86400000) {
  return new Date(Date.now() + ms);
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

test("Unauthenticated user: denied all reads and writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("access_keys").doc("PRED-2026-ALPHA").get());
  await assertFails(unauthDb.collection("access_keys").get());
  await assertFails(unauthDb.collection("admins").doc(ADMIN_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("game_history").get()
  );
});

test("Email spoofing: unverified admin email cannot create or list access keys", async () => {
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  await assertFails(spoofDb.collection("access_keys").get());
  await assertFails(
    spoofDb.collection("access_keys").doc("PRED-SPOOF-001").set({
      keyCode: "PRED-SPOOF-001",
      label: "Spoof",
      status: "ACTIVE",
      expiresAt: futureDate(),
      createdBy: "spoof_uid",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Single-owner lock: any other Google account is strictly denied admin access even if /admins/{uid} exists", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("admins").doc(ALICE_UID).set({
      email: "alice@gmail.com",
      displayName: "Alice",
      grantedBy: ADMIN_UID,
      createdAt: pastDate(),
    });
  });

  const otherGoogleDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@gmail.com",
    email_verified: true,
  }).firestore();

  await assertFails(otherGoogleDb.collection("access_keys").get());
  await assertFails(otherGoogleDb.collection("users").get());
  await assertFails(
    otherGoogleDb.collection("access_keys").doc("PRED-OTHER-001").set({
      keyCode: "PRED-OTHER-001",
      label: "Unauthorized",
      status: "ACTIVE",
      expiresAt: futureDate(),
      createdBy: ALICE_UID,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("Verified Admin: can create, list, expire, revoke, and delete access keys", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  const created = pastDate(5000);
  await assertSucceeds(
    adminDb.collection("access_keys").doc("PRED-2026-A1B2").set({
      keyCode: "PRED-2026-A1B2",
      label: "VIP Tester",
      status: "ACTIVE",
      expiresAt: futureDate(7 * 86400000),
      createdBy: ADMIN_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Admin can list all keys
  await assertSucceeds(adminDb.collection("access_keys").get());

  // Admin can manually expire key
  await assertSucceeds(
    adminDb.collection("access_keys").doc("PRED-2026-A1B2").update({
      status: "EXPIRED",
      expiresAt: pastDate(1000),
      updatedAt: pastDate(500),
    })
  );

  // Admin can revoke key
  await assertSucceeds(
    adminDb.collection("access_keys").doc("PRED-2026-A1B2").update({
      status: "REVOKED",
      updatedAt: pastDate(200),
    })
  );

  // Shadow update with ghost field rejected even for admin
  await assertFails(
    adminDb.collection("access_keys").doc("PRED-2026-A1B2").update({
      ghostField: true,
      updatedAt: pastDate(100),
    })
  );

  // Admin can delete key
  await assertSucceeds(adminDb.collection("access_keys").doc("PRED-2026-A1B2").delete());
});

test("Normal user: cannot list, create, revoke, or tamper with access keys; can verify/claim valid active key", async () => {
  const created = pastDate(10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("access_keys").doc("PRED-VALID-001").set({
      keyCode: "PRED-VALID-001",
      label: "Standard",
      status: "ACTIVE",
      expiresAt: futureDate(86400000),
      createdBy: ADMIN_UID,
      createdAt: created,
      updatedAt: created,
    });
    await db.collection("access_keys").doc("PRED-EXPIRED-01").set({
      keyCode: "PRED-EXPIRED-01",
      status: "ACTIVE",
      expiresAt: pastDate(60000),
      createdBy: ADMIN_UID,
      createdAt: created,
      updatedAt: created,
    });
    await db.collection("access_keys").doc("PRED-REVOKED-01").set({
      keyCode: "PRED-REVOKED-01",
      status: "REVOKED",
      expiresAt: futureDate(86400000),
      createdBy: ADMIN_UID,
      createdAt: created,
      updatedAt: created,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();

  // Normal user cannot list keys
  await assertFails(aliceDb.collection("access_keys").get());

  // Normal user cannot create keys
  await assertFails(
    aliceDb.collection("access_keys").doc("PRED-HACK-999").set({
      keyCode: "PRED-HACK-999",
      status: "ACTIVE",
      expiresAt: futureDate(),
      createdBy: ALICE_UID,
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Normal user can read a specific key by ID to verify it
  await assertSucceeds(aliceDb.collection("access_keys").doc("PRED-VALID-001").get());

  // Normal user can claim an ACTIVE, unexpired, unclaimed key
  await assertSucceeds(
    aliceDb.collection("access_keys").doc("PRED-VALID-001").update({
      claimedByUid: ALICE_UID,
      claimedDeviceName: "Google Pixel 9 Pro",
      updatedAt: pastDate(1000),
    })
  );

  // Another user (Bob) CANNOT hijack Alice's claimed key
  await assertFails(
    bobDb.collection("access_keys").doc("PRED-VALID-001").update({
      claimedByUid: BOB_UID,
      claimedDeviceName: "Samsung Galaxy S25",
      updatedAt: pastDate(500),
    })
  );

  // Normal user CANNOT claim an expired key
  await assertFails(
    aliceDb.collection("access_keys").doc("PRED-EXPIRED-01").update({
      claimedByUid: ALICE_UID,
      claimedDeviceName: "Google Pixel 9 Pro",
      updatedAt: pastDate(500),
    })
  );

  // Normal user CANNOT claim a revoked key or change its status back to ACTIVE
  await assertFails(
    aliceDb.collection("access_keys").doc("PRED-REVOKED-01").update({
      status: "ACTIVE",
      claimedByUid: ALICE_UID,
      updatedAt: pastDate(500),
    })
  );

  // Normal user CANNOT delete keys
  await assertFails(aliceDb.collection("access_keys").doc("PRED-VALID-001").delete());
});

test("User session and game history: owner CRUD works, cross-user access denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(5000);

  // Alice creates her session document
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Operator",
      activeKeyCode: "PRED-VALID-001",
      deviceName: "Google Pixel 9",
      deviceSupported: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Alice updates her session document
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      deviceName: "Google Pixel 9 Pro",
      updatedAt: pastDate(1000),
    })
  );

  // Bob cannot read or update Alice's session
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      deviceName: "Hijacked",
      updatedAt: pastDate(500),
    })
  );

  // Alice logs a sample/manual game history entry
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("game_history").doc("entry_001").set({
      gameId: "dragon_tiger",
      periodCode: "20261211-001",
      timerSeconds: 30,
      outcome: "BIG",
      resultNumber: 8,
      sourceType: "SAMPLE",
      note: "Demo round",
      createdAt: pastDate(1000),
    })
  );

  // Alice can list her own game history (matching Kotlin query)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("game_history")
      .where("gameId", "==", "dragon_tiger")
      .get()
  );

  // Bob cannot list or write Alice's game history
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("game_history").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("game_history").doc("entry_002").set({
      gameId: "bingo",
      periodCode: "20261211-002",
      timerSeconds: 60,
      outcome: "SMALL",
      resultNumber: 2,
      sourceType: "MANUAL",
      createdAt: pastDate(500),
    })
  );

  // Alice logs demo entries for new PREDICTOR 5.0 platforms (aviator_mode, club_91, manwin)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("game_history").doc("entry_aviator").set({
      gameId: "aviator_mode",
      periodCode: "20261212-101",
      timerSeconds: 30,
      outcome: "BIG",
      resultNumber: 9,
      sourceType: "SAMPLE",
      note: "Number prediction demo",
      createdAt: pastDate(1000),
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("game_history").doc("entry_club91").set({
      gameId: "club_91",
      periodCode: "20261212-102",
      timerSeconds: 60,
      outcome: "SMALL",
      resultNumber: 3,
      sourceType: "SAMPLE",
      note: "Big Small demo",
      createdAt: pastDate(900),
    })
  );

  // Reject unknown gameId
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("game_history").doc("entry_unknown_game").set({
      gameId: "unknown_platform_xyz",
      periodCode: "20261212-103",
      timerSeconds: 30,
      outcome: "BIG",
      resultNumber: 6,
      sourceType: "SAMPLE",
      createdAt: pastDate(800),
    })
  );

  // Reject invalid sourceType or out-of-range resultNumber
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("game_history").doc("entry_bad").set({
      gameId: "bingo",
      periodCode: "20261211-003",
      timerSeconds: 60,
      outcome: "BIG",
      resultNumber: 12,
      sourceType: "LIVE",
      createdAt: pastDate(500),
    })
  );
});

test("Admin Connected Devices: admin can list /users and unbind key; normal users denied listing /users", async () => {
  const created = pastDate(8000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Operator",
      activeKeyCode: "PRED-VALID-001",
      deviceName: "Google Pixel 9 Pro",
      deviceSupported: true,
      createdAt: created,
      updatedAt: created,
    });
    await db.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob Operator",
      activeKeyCode: "",
      deviceName: "Samsung Galaxy S24",
      deviceSupported: true,
      createdAt: created,
      updatedAt: created,
    });
  });

  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  // Admin can list all connected devices ordered by updatedAt (mirrors Kotlin repository)
  await assertSucceeds(adminDb.collection("users").orderBy("updatedAt", "desc").get());

  // Admin can remove/block a device (triggers Device Not Supported on target device)
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      deviceBlocked: true,
      deviceSupported: false,
      updatedAt: pastDate(1200),
    })
  );

  // Blocked user CANNOT unblock themselves by modifying deviceBlocked
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      deviceBlocked: false,
      updatedAt: pastDate(1100),
    })
  );

  // Admin can grant permission again (unblocks device in real time)
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      deviceBlocked: false,
      deviceSupported: true,
      updatedAt: pastDate(1050),
    })
  );

  // Admin can unbind a revoked key from a connected user device
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      activeKeyCode: "",
      updatedAt: pastDate(1000),
    })
  );

  // Normal user CANNOT list /users (Connected Devices)
  await assertFails(aliceDb.collection("users").get());
  await assertFails(aliceDb.collection("users").orderBy("updatedAt", "desc").get());
});

