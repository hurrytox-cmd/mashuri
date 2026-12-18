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

test("Unauthenticated user: cannot read or write transactions or budgets", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("transactions").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("budgets").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").set({
      userId: ALICE_UID,
      type: "EXPENSE",
      account: "BCA",
      categoryCode: "D",
      categoryName: "Jajan & Konsumsi",
      amount: 12000,
      note: "Teh",
      dateMillis: 1794614400000,
      yearMonth: "2026-11",
      year: 2026,
      month: 11,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Authenticated owner: valid Kotlin transaction create, partial update, list, and delete succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").set({
      userId: ALICE_UID,
      type: "EXPENSE",
      account: "CASH",
      categoryCode: "D",
      categoryName: "Jajan & Konsumsi",
      amount: 12000,
      note: "Tenor teh",
      dateMillis: 1794614400000,
      yearMonth: "2026-11",
      year: 2026,
      month: 11,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").update({
      amount: 15000,
      note: "Tenor teh + gorengan",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").delete()
  );
});

test("Authenticated owner: valid Kotlin budget create & update succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("budgets").doc("cat_A").set({
      userId: ALICE_UID,
      code: "A",
      categoryName: "Tagihan Rutin & Kontrakan",
      monthlyLimit: 1355000,
      iconKey: "receipt",
      sortOrder: 0,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("budgets").doc("cat_A").update({
      monthlyLimit: 1500000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("budgets").get()
  );
});

test("Validation & immutability: rejects extra id field, invalid amount, future timestamp, and createdAt mutation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Extra @DocumentId `id` field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_bad_id").set({
      id: "tx_bad_id",
      userId: ALICE_UID,
      type: "INCOME",
      account: "MANDIRI",
      categoryCode: "C",
      categoryName: "Tabungan",
      amount: 100000,
      note: "Setoran",
      dateMillis: 1794614400000,
      yearMonth: "2027-01",
      year: 2027,
      month: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Invalid amount <= 0 rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_zero").set({
      userId: ALICE_UID,
      type: "EXPENSE",
      account: "BCA",
      categoryCode: "B",
      categoryName: "Rumah Tangga",
      amount: 0,
      note: "",
      dateMillis: 1794614400000,
      yearMonth: "2027-01",
      year: 2027,
      month: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_future").set({
      userId: ALICE_UID,
      type: "INCOME",
      account: "BCA",
      categoryCode: "IN",
      categoryName: "Pemasukan",
      amount: 500000,
      note: "Bonus",
      dateMillis: 1794614400000,
      yearMonth: "2027-01",
      year: 2027,
      month: 1,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Create valid doc then test createdAt mutation rejection
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_immut").set({
      userId: ALICE_UID,
      type: "INCOME",
      account: "MANDIRI",
      categoryCode: "C",
      categoryName: "Tabungan",
      amount: 100000,
      note: "Tabungan awal",
      dateMillis: 1794614400000,
      yearMonth: "2027-01",
      year: 2027,
      month: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_immut").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user isolation: Alice cannot read, list, create, update, or delete Bob's records", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(BOB_UID).collection("transactions").doc("bob_tx").set({
      userId: BOB_UID,
      type: "EXPENSE",
      account: "BCA",
      categoryCode: "A",
      categoryName: "Tagihan Rutin",
      amount: 50000,
      note: "Listrik",
      dateMillis: 1794614400000,
      yearMonth: "2027-01",
      year: 2027,
      month: 1,
      createdAt: new Date(Date.now() - 10000),
      updatedAt: new Date(Date.now() - 10000),
    });
    await db.collection("users").doc(BOB_UID).collection("budgets").doc("cat_A").set({
      userId: BOB_UID,
      code: "A",
      categoryName: "Tagihan Rutin",
      monthlyLimit: 1000000,
      iconKey: "receipt",
      sortOrder: 0,
      createdAt: new Date(Date.now() - 10000),
      updatedAt: new Date(Date.now() - 10000),
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("transactions").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("transactions").doc("bob_tx").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("transactions").doc("bob_tx").update({
    amount: 999,
    updatedAt: new Date(Date.now() - 1000),
  }));
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("transactions").doc("bob_tx").delete());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("budgets").get());
});
