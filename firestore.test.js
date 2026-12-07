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

test("Unauthenticated user cannot read or write any DAVE Farm data", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("batches").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("batches").doc("b_1").set({
      userId: ALICE_UID,
      name: "Holstein Herd",
      category: "DAIRY",
      quantity: 12,
      unit: "Cows",
      healthStatus: "HEALTHY",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can create and partially update UserProfile, while rejecting ghost fields and tampering", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      farmName: "DAVE Green Pastures",
      ownerName: "Dave",
      location: "Johor, Malaysia",
      language: "EN",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      farmName: "DAVE Integrated Farm",
      language: "BN",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject createdAt overwrite
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Owner can manage FarmBatch, YieldLog, and LedgerEntry subcollections", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);

  // Create Batch (no id field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("batches").doc("batch_1").set({
      userId: ALICE_UID,
      name: "Shed A Dairy",
      category: "DAIRY",
      quantity: 20,
      unit: "Cows",
      healthStatus: "HEALTHY",
      notes: "Morning grazing",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Partial Batch update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("batches").doc("batch_1").update({
      quantity: 22,
      healthStatus: "ATTENTION",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid category or extra `id` field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("batches").doc("batch_2").set({
      id: "batch_2",
      userId: ALICE_UID,
      name: "Bad Batch",
      category: "DAIRY",
      quantity: 5,
      unit: "Cows",
      healthStatus: "HEALTHY",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Create YieldLog
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("yields").doc("yield_1").set({
      userId: ALICE_UID,
      batchId: "batch_1",
      batchName: "Shed A Dairy",
      category: "DAIRY",
      amount: 145.5,
      unit: "Liters",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Create LedgerEntry
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("ledger").doc("entry_1").set({
      userId: ALICE_UID,
      title: "Fresh Milk Sale",
      entryType: "INCOME",
      category: "DAIRY",
      amountMYR: 640.0,
      partyName: "Kampung Fresh Mart",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("ledger").doc("entry_2").set({
      userId: ALICE_UID,
      title: "Future Entry",
      entryType: "EXPENSE",
      category: "FEED",
      amountMYR: 120.0,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Subcollection list queries succeed for owner
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("batches").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("yields").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("ledger").get());
});

test("Cross-user isolation: Bob cannot read or write Alice's farm records", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    const now = new Date(Date.now() - 10000);
    await db.collection("users").doc(ALICE_UID).collection("batches").doc("alice_b1").set({
      userId: ALICE_UID,
      name: "Alice Pond",
      category: "AQUACULTURE",
      quantity: 500,
      unit: "Fish",
      healthStatus: "HEALTHY",
      createdAt: now,
      updatedAt: now,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("batches").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("batches").doc("alice_b1").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("batches").doc("alice_b1").update({
      name: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("batches").doc("alice_b1").delete());
});
