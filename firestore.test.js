const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_customer_1";
const BOB_UID = "bob_customer_2";
const ADMIN_EMAIL = "mpal99994@gmail.com";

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

test("Products: public read allowed, unauth/customer write denied, verified admin write allowed", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  const adminDb = testEnv.authenticatedContext("admin_1", { email: ADMIN_EMAIL, email_verified: true }).firestore();

  const productPayload = {
    nameEn: "Kaju Katli",
    nameHi: "काजू कतली",
    category: "SWEETS",
    pricingUnit: "PER_KG",
    pricePaise: 98000,
    inStock: true,
    updatedAt: new Date(Date.now() - 1000),
  };

  await assertSucceeds(unauthDb.collection("products").get());
  await assertFails(unauthDb.collection("products").doc("kaju_katli").set(productPayload));
  await assertFails(aliceDb.collection("products").doc("kaju_katli").set(productPayload));
  await assertFails(spoofAdminDb.collection("products").doc("kaju_katli").set(productPayload));
  await assertSucceeds(adminDb.collection("products").doc("kaju_katli").set(productPayload));
});

test("Orders: customer can create PENDING unverified order and list only own orders", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  const validOrder = {
    userId: ALICE_UID,
    orderNumber: "ASN-20261225-AB12",
    customerName: "Alice",
    customerPhone: "9876543210",
    deliveryMode: "DELIVERY",
    deliveryAddress: "12 MG Road",
    paymentMethod: "UPI",
    paymentVerified: false,
    status: "PENDING",
    subtotalPaise: 24500,
    packagingChargePaise: 0,
    deliveryChargePaise: 0,
    grandTotalPaise: 24500,
    itemsSummary: "Kaju Katli (250 g) - ₹245",
    createdAt: now,
    updatedAt: now,
  };

  await assertSucceeds(aliceDb.collection("orders").doc("order_1").set(validOrder));
  // Cannot spoof paymentVerified = true
  await assertFails(aliceDb.collection("orders").doc("order_bad_1").set({ ...validOrder, paymentVerified: true }));
  // Cannot mismatch grandTotalPaise
  await assertFails(aliceDb.collection("orders").doc("order_bad_2").set({ ...validOrder, grandTotalPaise: 100 }));
  // Owner query succeeds; unfiltered list fails
  await assertSucceeds(aliceDb.collection("orders").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("orders").get());
  // Cross-user read & update denied
  await assertFails(bobDb.collection("orders").doc("order_1").get());
  await assertFails(bobDb.collection("orders").doc("order_1").update({ status: "CANCELLED", updatedAt: new Date() }));
  // Owner can cancel pending order
  await assertSucceeds(aliceDb.collection("orders").doc("order_1").update({ status: "CANCELLED", updatedAt: new Date(Date.now() - 500) }));
});

test("User profiles & addresses: isolated per owner and blocks self-awarded loyalty points", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      name: "Alice",
      language: "EN",
      loyaltyPoints: 9999,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      name: "Alice",
      language: "EN",
      loyaltyPoints: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("addresses").doc("addr_1").set({
      label: "Home",
      recipientName: "Alice",
      phone: "9876543210",
      addressLine: "12 MG Road, Sector 5",
      updatedAt: now,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("addresses").get());
});
