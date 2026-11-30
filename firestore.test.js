const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const SUPERUSER_EMAIL = "leonelizondo16@gmail.com";
const OWNER_MODA_EMAIL = "dueno.moda@gmail.com";
const SELLER_MODA_EMAIL = "vendedor.moda@gmail.com";
const INTRUDER_EMAIL = "intruso@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msOffset = 1000) {
  return new Date(Date.now() - msOffset);
}

function buildStoreDoc(overrides = {}) {
  const now = pastDate(2000);
  return {
    name: "Moda Sur",
    ownerEmail: OWNER_MODA_EMAIL,
    ownerName: "Carla Dueña",
    ownerUid: "uid-owner-moda",
    active: true,
    maxAdmins: 2,
    maxSellers: 4,
    currentAdminsCount: 1,
    currentSellersCount: 1,
    memberEmails: [OWNER_MODA_EMAIL, SELLER_MODA_EMAIL],
    logoPresetId: "boutique_bag",
    customLogoUri: "",
    paletteId: "modelo_5",
    primaryColorHex: 0xff064e3b,
    accentColorHex: 0xfff97316,
    useLogoColors: false,
    pinCode: "1234",
    createdAtMs: Date.now() - 5000,
    updatedAtMs: Date.now() - 2000,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function buildProductDoc(storeId, overrides = {}) {
  const now = pastDate(1500);
  return {
    storeId,
    name: "Campera Urbana",
    category: "Indumentaria",
    stock: 8,
    minStock: 3,
    salePrice: 45000,
    unitCost: 26000,
    fixedSellerProfit: 4500,
    active: true,
    updatedAtMs: Date.now() - 1500,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

let testEnv;

before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules: fs.readFileSync("firestore.rules", "utf8"),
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

test("Unauthenticated users cannot read or write stores or subcollections", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("stores").doc("store_moda").set(buildStoreDoc());
  });
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("stores").doc("store_moda").get());
  await assertFails(unauthDb.collection("stores").doc("store_hack").set(buildStoreDoc()));
  await assertFails(
    unauthDb.collection("stores").doc("store_moda").collection("products").get()
  );
});

test("Superuser manages store directory & quotas, but is BLOCKED from reading/writing third-party store products, sales, pre_orders, and members", async () => {
  const superDb = testEnv
    .authenticatedContext("uid-super", {
      email: SUPERUSER_EMAIL,
      email_verified: true,
    })
    .firestore();

  const ownStoreId = "store_kazita_central";
  const thirdPartyStoreId = "store_moda_sur";

  // Superuser creates own store and third-party store
  await assertSucceeds(
    superDb.collection("stores").doc(ownStoreId).set(
      buildStoreDoc({
        name: "Kazita Central",
        ownerEmail: SUPERUSER_EMAIL,
        ownerName: "Leo Elizondo",
        ownerUid: "uid-super",
        memberEmails: [SUPERUSER_EMAIL],
      })
    )
  );
  await assertSucceeds(
    superDb.collection("stores").doc(thirdPartyStoreId).set(buildStoreDoc())
  );

  // Seed a product and sale inside third-party store and own store
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db
      .collection("stores")
      .doc(thirdPartyStoreId)
      .collection("products")
      .doc("prod_moda_1")
      .set(buildProductDoc(thirdPartyStoreId));
    await db
      .collection("stores")
      .doc(thirdPartyStoreId)
      .collection("sales")
      .doc("sale_moda_1")
      .set({
        storeId: thirdPartyStoreId,
        sellerId: "mem_1",
        sellerName: "Lucas",
        itemsSummary: "1x Campera Urbana",
        totalAmount: 45000,
        sellerProfitEarned: 4500,
        createdAtMs: Date.now() - 1000,
        createdAt: pastDate(1000),
        updatedAt: pastDate(1000),
      });
  });

  // Superuser CAN list store directory metadata and adjust quotas/active status
  await assertSucceeds(superDb.collection("stores").get());
  await assertSucceeds(
    superDb.collection("stores").doc(thirdPartyStoreId).update({
      active: true,
      maxAdmins: 3,
      maxSellers: 8,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(500),
    })
  );

  // Superuser CANNOT edit third-party brand or read/write third-party operational data (Privacy-First)
  await assertFails(
    superDb.collection("stores").doc(thirdPartyStoreId).update({
      name: "Hackeado",
      updatedAtMs: Date.now(),
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    superDb.collection("stores").doc(thirdPartyStoreId).collection("products").get()
  );
  await assertFails(
    superDb
      .collection("stores")
      .doc(thirdPartyStoreId)
      .collection("products")
      .doc("prod_moda_1")
      .get()
  );
  await assertFails(
    superDb.collection("stores").doc(thirdPartyStoreId).collection("sales").get()
  );
  await assertFails(
    superDb.collection("stores").doc(thirdPartyStoreId).collection("pre_orders").get()
  );
  await assertFails(
    superDb.collection("stores").doc(thirdPartyStoreId).collection("members").get()
  );

  // Superuser CAN manage products inside their OWN store
  await assertSucceeds(
    superDb
      .collection("stores")
      .doc(ownStoreId)
      .collection("products")
      .doc("prod_own_1")
      .set(buildProductDoc(ownStoreId))
  );
  await assertSucceeds(
    superDb.collection("stores").doc(ownStoreId).collection("products").get()
  );
});

test("Store owner & seller operate within their own store, enforce seat quotas, and remain isolated from other stores", async () => {
  const storeId = "store_moda_sur";
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("stores").doc(storeId).set(buildStoreDoc());
  });

  const ownerDb = testEnv
    .authenticatedContext("uid-owner-moda", {
      email: OWNER_MODA_EMAIL,
      email_verified: true,
    })
    .firestore();
  const sellerDb = testEnv
    .authenticatedContext("uid-seller-moda", {
      email: SELLER_MODA_EMAIL,
      email_verified: true,
    })
    .firestore();
  const intruderDb = testEnv
    .authenticatedContext("uid-intruder", {
      email: INTRUDER_EMAIL,
      email_verified: true,
    })
    .firestore();

  // Owner updates brand settings & PIN within rules
  await assertSucceeds(
    ownerDb.collection("stores").doc(storeId).update({
      name: "Moda Sur Oficial",
      paletteId: "vino_dorado",
      primaryColorHex: 0xff881337,
      accentColorHex: 0xfffb923c,
      pinCode: "5678",
      updatedAtMs: Date.now(),
      updatedAt: pastDate(500),
    })
  );

  // Owner CANNOT raise own maxSellers quota or exceed quota
  await assertFails(
    ownerDb.collection("stores").doc(storeId).update({
      maxSellers: 99,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(400),
    })
  );
  await assertFails(
    ownerDb.collection("stores").doc(storeId).update({
      currentSellersCount: 5, // exceeds maxSellers = 4
      updatedAtMs: Date.now(),
      updatedAt: pastDate(400),
    })
  );

  // Owner creates product; Seller reads product, records immutable sale, and creates pre-order
  await assertSucceeds(
    ownerDb
      .collection("stores")
      .doc(storeId)
      .collection("products")
      .doc("prod_1")
      .set(buildProductDoc(storeId))
  );
  await assertSucceeds(
    sellerDb.collection("stores").doc(storeId).collection("products").get()
  );
  await assertSucceeds(
    sellerDb
      .collection("stores")
      .doc(storeId)
      .collection("sales")
      .doc("sale_1")
      .set({
        storeId,
        sellerId: "mem_seller_1",
        sellerName: "Camila",
        itemsSummary: "1x Campera Urbana",
        totalAmount: 45000,
        sellerProfitEarned: 4500,
        createdAtMs: Date.now() - 500,
        createdAt: pastDate(500),
        updatedAt: pastDate(500),
      })
  );

  // Sales cannot be modified or deleted once recorded
  await assertFails(
    sellerDb
      .collection("stores")
      .doc(storeId)
      .collection("sales")
      .doc("sale_1")
      .update({ totalAmount: 1, updatedAt: pastDate(100) })
  );
  await assertFails(
    ownerDb.collection("stores").doc(storeId).collection("sales").doc("sale_1").delete()
  );

  // Seller creates and updates pre-order deposit
  await assertSucceeds(
    sellerDb
      .collection("stores")
      .doc(storeId)
      .collection("pre_orders")
      .doc("po_1")
      .set({
        storeId,
        productId: "prod_1",
        productName: "Campera Urbana",
        quantity: 1,
        unitPrice: 45000,
        fixedSellerProfitPerUnit: 4500,
        customerName: "Martín Paz",
        customerPhone: "+5491155551122",
        depositAmount: 10000,
        totalOrderAmount: 45000,
        sellerId: "mem_seller_1",
        sellerName: "Camila",
        sellerWhatsapp: "+5491144445566",
        statusRaw: "SENADO_EN_CONSULTA",
        notes: "Talle M",
        createdAtMs: Date.now() - 500,
        updatedAtMs: Date.now() - 500,
        createdAt: pastDate(500),
        updatedAt: pastDate(500),
      })
  );

  // Intruder cannot read store or any subcollection
  await assertFails(intruderDb.collection("stores").doc(storeId).get());
  await assertFails(
    intruderDb.collection("stores").doc(storeId).collection("products").get()
  );
  await assertFails(
    intruderDb.collection("stores").doc(storeId).collection("pre_orders").get()
  );
});
