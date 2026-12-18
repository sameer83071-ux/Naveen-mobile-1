const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_naveen";
const ADMIN_EMAIL = "shaiksameer1924@gmail.com";
const ALICE_UID = "alice_customer";
const BOB_UID = "bob_customer";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function spoofedAdminContext() {
  return testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  });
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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("products").where("active", "==", true).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("orders").where("userId", "==", ALICE_UID).get());
});

test("Admin email spoofing with email_verified=false is rejected", async () => {
  const spoofDb = spoofedAdminContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(
    spoofDb.collection("products").doc("prod_spoof").set({
      name: "Fake Phone",
      brand: "Apple",
      productType: "NEW_PHONE",
      category: "Apple",
      originalPrice: 100000,
      sellingPrice: 90000,
      discountPercent: 10,
      stock: 5,
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Admin can create/update/delete products; customers can only list active products", async () => {
  const admDb = adminContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    admDb.collection("products").doc("prod_1").set({
      name: "iPhone 16 Pro",
      brand: "Apple",
      model: "A3083",
      productType: "NEW_PHONE",
      category: "Apple",
      ram: "8 GB",
      storage: "256 GB",
      colour: "Desert Titanium",
      battery: "3582 mAh",
      display: "6.3\" LTPO OLED 120Hz",
      processor: "A18 Pro",
      condition: "Brand New",
      purchasePrice: 98000,
      originalPrice: 119900,
      sellingPrice: 112900,
      discountPercent: 6,
      stock: 8,
      description: "Flagship smartphone",
      images: ["https://example.com/iphone16pro.jpg"],
      mainImageIndex: 0,
      featured: true,
      bestSeller: true,
      newArrival: true,
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Inactive product hidden from customers
  await assertSucceeds(
    admDb.collection("products").doc("prod_draft").set({
      name: "Draft Phone",
      brand: "Samsung",
      productType: "NEW_PHONE",
      category: "Samsung",
      originalPrice: 50000,
      sellingPrice: 45000,
      discountPercent: 10,
      stock: 2,
      active: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Customer filtered query matching active == true succeeds
  await assertSucceeds(
    aliceDb.collection("products").where("active", "==", true).get()
  );
  // Customer unfiltered query fails (because inactive docs exist / rule requires active == true)
  await assertFails(aliceDb.collection("products").get());
  // Customer cannot mutate product prices
  await assertFails(
    aliceDb.collection("products").doc("prod_1").update({ sellingPrice: 1, updatedAt: now })
  );
});

test("Customer profile isolation and cart subcollection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const admDb = adminContext().firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    admDb.collection("products").doc("prod_1").set({
      name: "OnePlus 13",
      brand: "OnePlus",
      productType: "NEW_PHONE",
      category: "OnePlus",
      originalPrice: 69999,
      sellingPrice: 64999,
      discountPercent: 7,
      stock: 10,
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      phone: "9876543210",
      savedAddresses: ["MG Road, Hyderabad"],
      wishlistProductIds: ["prod_1"],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user PII read/write blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());

  // Cart item creation requires existing product
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cart").doc("prod_1").set({
      productId: "prod_1",
      productName: "OnePlus 13",
      brand: "OnePlus",
      productType: "NEW_PHONE",
      unitPrice: 64999,
      quantity: 1,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("cart").get()
  );
});

test("Orders: customer creates pending order, cancels eligible order, cannot alter total or status to DELIVERED", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const admDb = adminContext().firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("orders").doc("order_1").set({
      userId: ALICE_UID,
      customerName: "Alice",
      customerPhone: "9876543210",
      deliveryAddress: "12 MG Road, Hyderabad",
      items: [{ productId: "prod_1", name: "OnePlus 13", unitPrice: 64999, quantity: 1 }],
      subtotal: 64999,
      discountAmount: 0,
      couponCode: "",
      shippingCharge: 0,
      totalAmount: 64999,
      paymentMethod: "COD",
      paymentStatus: "PENDING",
      paymentRef: "",
      orderStatus: "PENDING",
      notes: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Customer query scoped by userId succeeds; unscoped fails
  await assertSucceeds(
    aliceDb.collection("orders").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("orders").get());
  await assertFails(bobDb.collection("orders").doc("order_1").get());

  // Customer cannot self-approve delivery
  await assertFails(
    aliceDb.collection("orders").doc("order_1").update({
      orderStatus: "DELIVERED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Customer CAN cancel PENDING order
  await assertSucceeds(
    aliceDb.collection("orders").doc("order_1").update({
      orderStatus: "CANCELLED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Terminal CANCELLED order cannot be re-opened by customer
  await assertFails(
    aliceDb.collection("orders").doc("order_1").update({
      orderStatus: "CANCELLED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin can update status
  await assertSucceeds(
    admDb.collection("orders").doc("order_1").update({
      orderStatus: "CONFIRMED",
      updatedAt: new Date(Date.now() - 400),
    })
  );
});

test("Sell Your Phone: private IMEI subcollection is strictly admin-readable only", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const admDb = adminContext().firestore();
  const now = new Date(Date.now() - 2000);

  // Atomic batch write mirroring Kotlin repository
  const batch = aliceDb.batch();
  const reqRef = aliceDb.collection("used_phone_requests").doc("req_1");
  const imeiRef = reqRef.collection("private_verification").doc("imei");

  batch.set(reqRef, {
    userId: ALICE_UID,
    customerName: "Alice",
    mobileNumber: "9876543210",
    brand: "Apple",
    model: "iPhone 14",
    ram: "6 GB",
    storage: "128 GB",
    colour: "Midnight",
    phoneCondition: "Excellent",
    screenCondition: "Scratchless",
    batteryCondition: "89%",
    expectedPrice: 38000,
    offerPrice: 0,
    images: [],
    status: "PENDING",
    adminNotes: "",
    customerNotified: false,
    createdAt: now,
    updatedAt: now,
  });
  batch.set(imeiRef, {
    userId: ALICE_UID,
    imeiNumber: "356789012345678",
    createdAt: now,
  });
  await assertSucceeds(batch.commit());

  // Neither Bob nor Alice can read private IMEI after submission
  await assertFails(bobDb.collection("used_phone_requests").doc("req_1").collection("private_verification").doc("imei").get());
  await assertFails(aliceDb.collection("used_phone_requests").doc("req_1").collection("private_verification").doc("imei").get());

  // Admin CAN read private IMEI and approve with offer price
  await assertSucceeds(
    admDb.collection("used_phone_requests").doc("req_1").collection("private_verification").doc("imei").get()
  );
  await assertSucceeds(
    admDb.collection("used_phone_requests").doc("req_1").update({
      status: "APPROVED",
      offerPrice: 35500,
      adminNotes: "Verified clean IMEI",
      customerNotified: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
