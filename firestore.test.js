const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");

const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const SUPERUSER_EMAIL = "leonelizondo16@gmail.com";
const OWNER_MODA_EMAIL = "dueno.moda@gmail.com";
const CO_OWNER_MODA_EMAIL = "codueno.moda@gmail.com";
const ADMIN_MODA_EMAIL = "admin.moda@gmail.com";
const SELLER_MODA_EMAIL = "vendedor.moda@gmail.com";
const SELLER_MODA_2_EMAIL = "vendedor2.moda@gmail.com";
const APPLICANT_EMAIL = "nuevo.emprendedor@gmail.com";
const INTRUDER_EMAIL = "intruso@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(msOffset = 1000) {
  return new Date(Date.now() - msOffset);
}

function futureMs(days = 30) {
  return Date.now() + days * 86_400_000;
}

function emailToClaimId(email) {
  // Mismo esquema que emailToClaimDocId en Android: @ y . -> _, ID ^[a-zA-Z0-9_-]{5,260}$.
  const normalized = String(email || "").trim().toLowerCase();
  const sanitized = normalized
    .replace(/@/g, "_")
    .replace(/\./g, "_")
    .replace(/[^a-z0-9_-]/g, "_");
  return "oc_" + sanitized;
}

function buildStoreDoc(overrides = {}) {
  const now = pastDate(2000);
  return {
    name: "Moda Sur",
    storeCode: "MS4K9R",
    ownerEmail: OWNER_MODA_EMAIL,
    ownerName: "Carla Dueña",
    ownerUid: "uid-owner-moda",
    active: true,
    publicCatalogEnabled: true,
    maxOwners: 2,
    maxAdmins: 2,
    maxSellers: 3,
    currentOwnersCount: 1,
    currentAdminsCount: 1,
    currentSellersCount: 1,
    ownerEmails: [OWNER_MODA_EMAIL],
    adminEmails: [ADMIN_MODA_EMAIL],
    sellerEmails: [SELLER_MODA_EMAIL],
    memberEmails: [OWNER_MODA_EMAIL, ADMIN_MODA_EMAIL, SELLER_MODA_EMAIL],
    expiresAtMs: futureMs(30),
    expiryNotice5dSentForMs: 0,
    expiryNotice3dSentForMs: 0,
    logoPresetId: "boutique_bag",
    customLogoUri: "",
    paletteId: "modelo_5",
    primaryColorHex: 0xff064e3b,
    accentColorHex: 0xfff97316,
    useLogoColors: false,
    createdAtMs: Date.now() - 5000,
    updatedAtMs: Date.now() - 2000,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function buildMemberDoc(storeId, overrides = {}) {
  const now = pastDate(1500);
  return {
    storeId,
    uid: "uid-s1",
    name: "Camila Vendedora",
    email: SELLER_MODA_EMAIL,
    roleRaw: "SELLER",
    whatsappPhone: "5491144445566",
    showContactInCatalog: false,
    hideProfitInUi: false,
    sellerCode: "CAMI789",
    catalogCode: "CAMI789",
    active: true,
    enabled: true,
    todaySalesTotal: 0,
    todayFixedProfitTotal: 0,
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
    photoUrl: "",
    detectedColors: ["Verde", "Negro"],
    stock: 8,
    inStock: true,
    minStock: 3,
    salePrice: 45000,
    commission: {
      type: "FIXED",
      value: 4500,
      enabled: true,
    },
    fixedSellerProfit: 4500,
    visible: true,
    allowPreOrderWithoutStock: false,
    preOrderDepositAmount: 0,
    lowStockAlertSent: false,
    active: true,
    updatedAtMs: Date.now() - 1500,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function buildProductPrivateDoc(overrides = {}) {
  return {
    unitCost: 26000,
    updatedAtMs: Date.now() - 1500,
    updatedAt: pastDate(1500),
    ...overrides,
  };
}

function buildClientDoc(storeId, overrides = {}) {
  const now = pastDate(1500);
  return {
    storeId,
    createdBy: "uid-s1",
    vendedorId: "uid-s1",
    sellerId: "mem_seller_1",
    sellerEmail: SELLER_MODA_EMAIL,
    sellerName: "Camila",
    name: "Lucía Fernández",
    contact: "+5491133334444",
    notes: "Cliente frecuente",
    preOrderCount: 1,
    lastOrderAtMs: Date.now() - 1500,
    reassignedBy: "",
    reassignedAtMs: 0,
    createdAtMs: Date.now() - 2000,
    updatedAtMs: Date.now() - 1500,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function buildPreOrderDoc(storeId, overrides = {}) {
  const now = pastDate(1500);
  return {
    storeId,
    productId: "p1",
    productName: "Campera Urbana",
    quantity: 1,
    unitPrice: 45000,
    fixedSellerProfitPerUnit: 4500,
    customerName: "Lucía Fernández",
    customerPhone: "+5491133334444",
    depositAmount: 15000,
    totalOrderAmount: 45000,
    vendedorId: "uid-s1",
    sellerId: "mem_seller_1",
    sellerCode: "CAMI789",
    sellerEmail: SELLER_MODA_EMAIL,
    sellerName: "Camila",
    sellerWhatsapp: "+5491144445566",
    statusRaw: "SENADO_EN_CONSULTA",
    sourceRaw: "APP",
    reassignedBy: "",
    reassignedAtMs: 0,
    notes: "Talle M",
    createdAtMs: Date.now() - 2000,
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

test("Unauthenticated users cannot read or write private collections", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("stores").doc("store_moda").set(buildStoreDoc());
  });
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("stores").doc("store_moda").get());
  await assertFails(unauthDb.collection("solicitudes").get());
  await assertFails(unauthDb.collection("app_announcements").get());
  await assertFails(unauthDb.collection("superuser_inbox").get());
  await assertFails(unauthDb.collection("users").doc("uid-owner").get());
  await assertFails(unauthDb.collection("store_codes").doc("MS4K9R").get());
});

test("Phase 1 & 5: Solicitudes, targeted store Owner routing, Superuser Inbox, and privacy boundary", async () => {
  const applicantDb = testEnv
    .authenticatedContext("uid-applicant", { email: APPLICANT_EMAIL, email_verified: true })
    .firestore();
  const intruderDb = testEnv
    .authenticatedContext("uid-intruder", { email: INTRUDER_EMAIL, email_verified: true })
    .firestore();
  const superDb = testEnv
    .authenticatedContext("uid-super", { email: SUPERUSER_EMAIL, email_verified: true })
    .firestore();
  const ownerDb = testEnv
    .authenticatedContext("uid-owner", { email: OWNER_MODA_EMAIL, email_verified: true })
    .firestore();

  const storeId = "store_moda";
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set(buildStoreDoc());
    await db.collection("stores").doc(storeId).collection("products").doc("p1").set(buildProductDoc(storeId));
    await db.collection("store_codes").doc("MS4K9R").set({
      storeCode: "MS4K9R",
      storeId,
      storeName: "Moda Sur",
      ownerEmails: [OWNER_MODA_EMAIL],
      active: true,
      updatedAt: pastDate(1000),
    });
  });

  // Signed-in user can look up a single store_code document, cannot list store_codes
  await assertSucceeds(applicantDb.collection("store_codes").doc("MS4K9R").get());
  await assertFails(applicantDb.collection("store_codes").get());

  const now = pastDate(1000);
  const solRef = applicantDb.collection("solicitudes").doc("sol_uid_applicant");

  // Applicant creates pending solicitud targeted to Moda Sur via storeCode
  await assertSucceeds(
    solRef.set({
      correo: APPLICANT_EMAIL,
      nombre: "Emprendedor Nuevo",
      uid: "uid-applicant",
      codigoTienda: "MS4K9R",
      targetStoreId: storeId,
      targetOwnerEmails: [OWNER_MODA_EMAIL],
      estado: "pendiente",
      assignedStoreId: "",
      motivoRechazo: "",
      fechaMs: Date.now() - 1000,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Applicant can read their own solicitud, cannot approve themselves
  await assertSucceeds(solRef.get());
  await assertFails(solRef.update({ estado: "aprobada", updatedAt: pastDate(200) }));

  // Targeted Store Owner CAN read and approve solicitud for their store
  await assertSucceeds(
    ownerDb.collection("solicitudes").where("targetOwnerEmails", "array-contains", OWNER_MODA_EMAIL).get()
  );
  await assertSucceeds(
    ownerDb.collection("solicitudes").doc("sol_uid_applicant").update({
      estado: "aprobada",
      assignedStoreId: storeId,
      motivoRechazo: "",
      updatedAt: pastDate(200),
    })
  );

  // Intruder cannot read another person's solicitud or superuser inbox
  await assertFails(intruderDb.collection("solicitudes").doc("sol_uid_applicant").get());
  await assertFails(intruderDb.collection("superuser_inbox").get());

  // Superuser (via bootstrap or superusers/{uid}) tiene acceso completo en stores y subcolecciones
  await assertSucceeds(superDb.collection("stores").get());
  await assertSucceeds(superDb.collection("stores").doc(storeId).collection("products").get());
  await assertSucceeds(superDb.collection("stores").doc(storeId).collection("members").get());
  await assertSucceeds(superDb.collection("stores").doc(storeId).collection("sales").get());
  await assertSucceeds(superDb.collection("stores").doc(storeId).collection("clients").get());
});

test("Phase 2, 3, 6B & 6: Owner/Admin/Seller permissions, quotas, sellerCode, publicCatalogEnabled, allowPreOrderWithoutStock, visible, clients, and audit_logs", async () => {
  const storeId = "store_moda_sur";
  const secondStoreId = "store_otro_dueno";

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set(buildStoreDoc());
    await db.collection("owner_claims").doc(emailToClaimId(OWNER_MODA_EMAIL)).set({
      email: OWNER_MODA_EMAIL,
      storeId,
      createdAt: pastDate(2000),
      updatedAt: pastDate(2000),
    });
    await db.collection("stores").doc(secondStoreId).set(
      buildStoreDoc({
        name: "Otra Tienda",
        storeCode: "OTR999",
        ownerEmail: "otro@gmail.com",
        ownerEmails: ["otro@gmail.com"],
        adminEmails: [],
        sellerEmails: [],
        memberEmails: ["otro@gmail.com"],
        currentAdminsCount: 0,
        currentSellersCount: 0,
      })
    );
    await db.collection("stores").doc(storeId).collection("members").doc("mem_admin").set(
      buildMemberDoc(storeId, { uid: "uid-admin", name: "Ana Admin", email: ADMIN_MODA_EMAIL, roleRaw: "ADMIN", sellerCode: "ADM1234", catalogCode: "ADM1234" })
    );
    await db.collection("stores").doc(storeId).collection("members").doc("mem_seller_1").set(
      buildMemberDoc(storeId, { uid: "uid-s1", name: "Camila", email: SELLER_MODA_EMAIL, roleRaw: "SELLER", sellerCode: "CAMI789", catalogCode: "CAMI789" })
    );
    await db.collection("stores").doc(storeId).collection("members").doc("mem_seller_2").set(
      buildMemberDoc(storeId, { uid: "uid-s2", name: "Mateo", email: SELLER_MODA_2_EMAIL, roleRaw: "SELLER", sellerCode: "MATE456", catalogCode: "MATE456" })
    );
    await db.collection("stores").doc(storeId).collection("products").doc("p_vis").set(
      buildProductDoc(storeId, { name: "Remera Visible", visible: true, allowPreOrderWithoutStock: false })
    );
    await db.collection("stores").doc(storeId).collection("products").doc("p_hid").set(
      buildProductDoc(storeId, { name: "Producto Oculto", visible: false, allowPreOrderWithoutStock: false })
    );
    await db.collection("stores").doc(storeId).collection("clients").doc("cli_s1").set(
      buildClientDoc(storeId, { createdBy: "uid-s1", vendedorId: "uid-s1", sellerId: "mem_seller_1", sellerEmail: SELLER_MODA_EMAIL })
    );
    await db.collection("stores").doc(storeId).collection("clients").doc("cli_s2").set(
      buildClientDoc(storeId, { createdBy: "uid-s2", vendedorId: "uid-s2", sellerId: "mem_seller_2", sellerEmail: SELLER_MODA_2_EMAIL, name: "Cliente Mateo" })
    );
    await db.collection("stores").doc(storeId).collection("pre_orders").doc("po_s1").set(
      buildPreOrderDoc(storeId)
    );
  });

  const superDb = testEnv.authenticatedContext("uid-super", { email: SUPERUSER_EMAIL, email_verified: true }).firestore();
  const ownerDb = testEnv.authenticatedContext("uid-owner", { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext("uid-admin", { email: ADMIN_MODA_EMAIL, email_verified: true }).firestore();
  const seller1Db = testEnv.authenticatedContext("uid-s1", { email: SELLER_MODA_EMAIL, email_verified: true }).firestore();

  // 1) Owner CAN edit store name independently, regenerate sellerCode, and toggle allowPreOrderWithoutStock
  await assertSucceeds(
    ownerDb.collection("stores").doc(storeId).update({
      name: "Moda Sur Centro",
      updatedAtMs: Date.now(),
      updatedAt: pastDate(200),
    })
  );
  await assertSucceeds(
    ownerDb.collection("stores").doc(storeId).collection("members").doc("mem_seller_1").update({
      sellerCode: "NEWCODE",
      catalogCode: "NEWCODE",
      updatedAt: pastDate(200),
    })
  );
  await assertSucceeds(
    ownerDb.collection("stores").doc(storeId).collection("products").doc("p_vis").update({
      allowPreOrderWithoutStock: true,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(200),
    })
  );

  // 2) Admin CAN edit store logoPresetId, CANNOT set removed showStockQuantityInCatalog or publicCatalogEnabled, CANNOT regenerate sellerCode or toggle allowPreOrderWithoutStock; Seller CANNOT edit store
  await assertSucceeds(
    adminDb.collection("stores").doc(storeId).update({
      logoPresetId: "kazita_boutique",
      updatedAtMs: Date.now(),
      updatedAt: pastDate(150),
    })
  );
  await assertFails(
    adminDb.collection("stores").doc(storeId).update({
      showStockQuantityInCatalog: false,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(150),
    })
  );
  await assertFails(
    seller1Db.collection("stores").doc(storeId).update({
      name: "Intento Vendedor",
      updatedAtMs: Date.now(),
      updatedAt: pastDate(150),
    })
  );
  await assertFails(
    adminDb.collection("stores").doc(storeId).collection("members").doc("mem_seller_1").update({
      sellerCode: "HACK999",
      catalogCode: "HACK999",
      updatedAt: pastDate(150),
    })
  );
  await assertFails(
    adminDb.collection("stores").doc(storeId).collection("products").doc("p_vis").update({
      allowPreOrderWithoutStock: false,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(150),
    })
  );

  // 2b) Sensitive private/data (unitCost ONLY — NO stock) is readable/writable ONLY by OWNER/ADMIN/SUPERUSER, NEVER SELLER
  const visPrivRef = ownerDb.collection("stores").doc(storeId).collection("products").doc("p_vis").collection("private").doc("data");
  await assertSucceeds(visPrivRef.set(buildProductPrivateDoc({ unitCost: 19500 })));
  await assertFails(visPrivRef.set({ unitCost: 19500, stock: 12, updatedAtMs: Date.now(), updatedAt: pastDate(100) }));
  await assertSucceeds(
    adminDb.collection("stores").doc(storeId).collection("products").doc("p_vis").collection("private").doc("data").get()
  );
  await assertFails(
    seller1Db.collection("stores").doc(storeId).collection("products").doc("p_vis").collection("private").doc("data").get()
  );
  await assertFails(
    seller1Db.collection("stores").doc(storeId).collection("products").doc("p_vis").collection("private").doc("data").set(
      buildProductPrivateDoc({ unitCost: 1 })
    )
  );

  // 2c) Seller CAN update own optional whatsappPhone (including empty), showContactInCatalog, and hideProfitInUi; blocked > 20 chars or changing role
  await assertSucceeds(
    seller1Db.collection("stores").doc(storeId).collection("members").doc("mem_seller_1").update({
      whatsappPhone: "",
      showContactInCatalog: true,
      hideProfitInUi: true,
      updatedAt: pastDate(120),
    })
  );
  await assertFails(
    seller1Db.collection("stores").doc(storeId).collection("members").doc("mem_seller_1").update({
      whatsappPhone: "123456789012345678901", // 21 chars > 20
      updatedAt: pastDate(110),
    })
  );
  await assertFails(
    seller1Db.collection("stores").doc(storeId).collection("members").doc("mem_seller_1").update({
      roleRaw: "ADMIN",
      updatedAt: pastDate(110),
    })
  );

  // 3) Seller only reads visible == true products (with exact stock & commission), CANNOT write commission, delete product, or read hidden product
  await assertSucceeds(
    seller1Db.collection("stores").doc(storeId).collection("products").where("visible", "==", true).get()
  );
  await assertFails(
    seller1Db.collection("stores").doc(storeId).collection("products").doc("p_hid").get()
  );
  await assertFails(
    seller1Db.collection("stores").doc(storeId).collection("products").doc("p_vis").update({
      commission: { type: "FIXED", value: 99999, enabled: true },
      updatedAtMs: Date.now(),
      updatedAt: pastDate(110),
    })
  );
  await assertFails(
    seller1Db.collection("stores").doc(storeId).collection("products").doc("p_vis").delete()
  );
  // Owner/Admin CANNOT hard-delete non-trashed product; must soft-delete first
  await assertFails(
    adminDb.collection("stores").doc(storeId).collection("products").doc("p_hid").delete()
  );
  await assertSucceeds(
    adminDb.collection("stores").doc(storeId).collection("products").doc("p_hid").update({
      deleted: true,
      deletedAtMs: Date.now(),
      deletedBy: ADMIN_MODA_EMAIL,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(100),
    })
  );
  await assertSucceeds(
    adminDb.collection("stores").doc(storeId).collection("products").doc("p_hid").delete()
  );

  // 4) Clients Seller isolation by createdBy (uid-s1 creates optional-phone client, reads/edits/deletes own cli_s1, blocked on cli_s2 and full collection)
  await assertSucceeds(
    seller1Db.collection("stores").doc(storeId).collection("clients").where("createdBy", "==", "uid-s1").get()
  );
  await assertSucceeds(
    seller1Db.collection("stores").doc(storeId).collection("clients").doc("cli_s1_opt").set(
      buildClientDoc(storeId, { createdBy: "uid-s1", vendedorId: "uid-s1", contact: "", notes: "" })
    )
  );
  await assertFails(
    seller1Db.collection("stores").doc(storeId).collection("clients").doc("cli_spoof").set(
      buildClientDoc(storeId, { createdBy: "uid-s2", vendedorId: "uid-s1" })
    )
  );
  await assertSucceeds(
    seller1Db.collection("stores").doc(storeId).collection("clients").doc("cli_s1").update({
      notes: "Actualizado por Camila",
      updatedAtMs: Date.now(),
      updatedAt: pastDate(100),
    })
  );
  // Seller CANNOT delete even their own client (moves to Papelera require owner/admin)
  await assertFails(
    seller1Db.collection("stores").doc(storeId).collection("clients").doc("cli_s1_opt").delete()
  );
  await assertFails(
    seller1Db.collection("stores").doc(storeId).collection("clients").doc("cli_s2").get()
  );
  await assertFails(
    seller1Db.collection("stores").doc(storeId).collection("clients").doc("cli_s2").delete()
  );
  await assertFails(
    seller1Db.collection("stores").doc(storeId).collection("clients").get()
  );
  // Owner & Admin can read any client and delete only after soft-deleting to Papelera
  await assertSucceeds(ownerDb.collection("stores").doc(storeId).collection("clients").get());
  await assertFails(adminDb.collection("stores").doc(storeId).collection("clients").doc("cli_s2").delete());
  await assertSucceeds(
    adminDb.collection("stores").doc(storeId).collection("clients").doc("cli_s2").update({
      deleted: true,
      deletedAtMs: Date.now(),
      deletedBy: ADMIN_MODA_EMAIL,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(90),
    })
  );
  await assertSucceeds(adminDb.collection("stores").doc(storeId).collection("clients").doc("cli_s2").delete());

  // 5) Manager reassigns pre-order & writes immutable audit log; ONLY Superuser can read audit_logs
  await assertSucceeds(
    adminDb.collection("stores").doc(storeId).collection("pre_orders").doc("po_s1").update({
      vendedorId: "uid-s2",
      sellerId: "mem_seller_2",
      sellerCode: "MATE456",
      sellerEmail: SELLER_MODA_2_EMAIL,
      sellerName: "Mateo",
      reassignedBy: ADMIN_MODA_EMAIL,
      reassignedAtMs: Date.now(),
      updatedAtMs: Date.now(),
      updatedAt: pastDate(100),
    })
  );
  const auditRef = adminDb.collection("stores").doc(storeId).collection("audit_logs").doc("aud_1");
  await assertSucceeds(
    auditRef.set({
      storeId,
      actorUid: "uid-admin",
      actorEmail: ADMIN_MODA_EMAIL,
      actorRole: "ADMIN",
      actionType: "PREORDER_REASSIGNED",
      targetId: "po_s1",
      summary: "Reasignado a Mateo",
      createdAtMs: Date.now(),
      createdAt: pastDate(100),
    })
  );
  await assertFails(auditRef.update({ summary: "Manipulado" }));
  await assertFails(auditRef.delete());
  await assertFails(seller1Db.collection("stores").doc(storeId).collection("audit_logs").get());
  await assertFails(adminDb.collection("stores").doc(storeId).collection("audit_logs").get());
  await assertFails(ownerDb.collection("stores").doc(storeId).collection("audit_logs").get());
  await assertSucceeds(superDb.collection("stores").doc(storeId).collection("audit_logs").get());

  // 6) /users/{uid} verified sync + privilege escalation prevention
  await assertSucceeds(
    seller1Db.collection("users").doc("uid-s1").set({
      uid: "uid-s1",
      email: SELLER_MODA_EMAIL,
      storeId,
      roleRaw: "SELLER",
      memberId: "mem_seller_1",
      active: true,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(100),
    })
  );
  await assertFails(
    seller1Db.collection("users").doc("uid-s1").set({
      uid: "uid-s1",
      email: SELLER_MODA_EMAIL,
      storeId,
      roleRaw: "OWNER",
      memberId: "mem_seller_1",
      active: true,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(100),
    })
  );
});

test("Phase 6B Public Catalog: Spark single-doc public read, manager-only publish, legacy items read-only, and orders disabled for public", async () => {
  const storeId = "store_public_test";
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set(
      buildStoreDoc({
        storeCode: "PUB123",
        name: "Kazita Central",
        publicCatalogEnabled: true,
      })
    );
    await db.collection("stores").doc(storeId).collection("members").doc("mem_s1").set(
      buildMemberDoc(storeId, { uid: "uid-s1", email: SELLER_MODA_EMAIL, roleRaw: "SELLER", sellerCode: "SOF777" })
    );
    await db.collection("public_catalog").doc(storeId).set({
      storeId,
      storeCode: "PUB123",
      name: "Kazita Central",
      active: true,
      publicCatalogEnabled: true,
      expiresAtMs: futureMs(10),
      ownerWhatsapp: "5491144445566",
      publicSellers: {
        SOF777: { name: "Sofía", sellerId: "mem_s1", waDigits: "" },
      },
      items: [
        {
          id: "item_vis",
          name: "Termo",
          category: "Bazar",
          photoUrl: "",
          salePrice: 24500,
          stock: 6,
          availabilityStatus: "DISPONIBLE",
        },
      ],
      updatedAtMs: Date.now() - 1000,
      updatedAt: pastDate(1000),
    });
    // Legacy subcollection item kept for read-compatibility + cleanup tests
    await db.collection("public_catalog").doc(storeId).collection("items").doc("item_vis").set({
      name: "Termo",
      category: "Bazar",
      photoUrl: "",
      salePrice: 24500,
      stock: 6,
      inStock: true,
      availabilityStatus: "DISPONIBLE",
      visible: true,
      updatedAtMs: Date.now() - 1000,
      updatedAt: pastDate(1000),
    });
    await db.collection("public_catalog").doc(storeId).collection("orders").doc("pub_order_hist").set({
      storeId,
      storeCode: "PUB123",
      productId: "item_vis",
      productName: "Termo",
      quantity: 2,
      unitPrice: 24500,
      customerName: "Lucía Gómez",
      customerPhone: "5491155551234",
      sellerCode: "SOF777",
      notes: "Histórico",
      statusRaw: "PENDIENTE",
      sourceRaw: "PUBLIC_WEB",
      createdAtMs: Date.now() - 500,
      createdAt: pastDate(500),
    });
  });

  const visitorDb = testEnv.unauthenticatedContext().firestore();
  const ownerDb = testEnv.authenticatedContext("uid-owner", { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext("uid-admin", { email: ADMIN_MODA_EMAIL, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-s1", { email: SELLER_MODA_EMAIL, email_verified: true }).firestore();

  // Unauthenticated read succeeds on single doc AND legacy /items
  await assertSucceeds(visitorDb.collection("public_catalog").doc(storeId).get());
  await assertSucceeds(visitorDb.collection("public_catalog").doc(storeId).collection("items").get());

  // Only Owner/Admin/Super can write public_catalog/{storeId}; Visitor and Seller fail
  await assertFails(visitorDb.collection("public_catalog").doc(storeId).set({ storeId, active: true }));
  await assertFails(sellerDb.collection("public_catalog").doc(storeId).update({ publicCatalogEnabled: false }));
  await assertSucceeds(
    adminDb.collection("public_catalog").doc(storeId).update({
      publicCatalogEnabled: true,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(200),
    })
  );

  // Sensitive fields (unitCost, commission, fixedSellerProfit) are rejected inside public_catalog items
  await assertFails(
    ownerDb.collection("public_catalog").doc(storeId).update({
      items: [
        {
          id: "item_bad",
          name: "Termo",
          category: "Bazar",
          photoUrl: "",
          salePrice: 24500,
          stock: 6,
          availabilityStatus: "DISPONIBLE",
          unitCost: 10000,
        },
      ],
      updatedAtMs: Date.now(),
      updatedAt: pastDate(180),
    })
  );

  // Legacy /items create/update MUST fail; delete succeeds only for store manager cleanup
  await assertFails(
    ownerDb.collection("public_catalog").doc(storeId).collection("items").doc("item_new").set({
      name: "Mate",
      salePrice: 12000,
      stock: 5,
    })
  );
  await assertFails(
    ownerDb.collection("public_catalog").doc(storeId).collection("items").doc("item_vis").update({
      stock: 5,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(150),
    })
  );
  await assertSucceeds(
    adminDb.collection("public_catalog").doc(storeId).collection("items").doc("item_vis").delete()
  );
  await assertFails(visitorDb.collection("public_rate_limits").doc("bucket_1").get());

  // Public orders creation is disabled (checkout moved to WhatsApp)
  const orderRef = visitorDb.collection("public_catalog").doc(storeId).collection("orders").doc("pub_order_1");
  await assertFails(
    orderRef.set({
      storeId,
      storeCode: "PUB123",
      productId: "item_vis",
      productName: "Termo",
      quantity: 2,
      unitPrice: 24500,
      customerName: "Lucía Gómez",
      customerPhone: "5491155551234",
      sellerCode: "SOF777",
      notes: "Retiro tarde",
      statusRaw: "PENDIENTE",
      sourceRaw: "PUBLIC_WEB",
      createdAtMs: Date.now() - 500,
      createdAt: pastDate(500),
    })
  );
  await assertFails(orderRef.get());
  await assertFails(visitorDb.collection("public_catalog").doc(storeId).collection("orders").get());

  // Store Owner & Admin CAN still read historical orders; Seller CANNOT read or delete
  await assertSucceeds(ownerDb.collection("public_catalog").doc(storeId).collection("orders").doc("pub_order_hist").get());
  await assertSucceeds(adminDb.collection("public_catalog").doc(storeId).collection("orders").get());
  await assertFails(sellerDb.collection("public_catalog").doc(storeId).collection("orders").get());
  await assertFails(ownerDb.collection("public_catalog").doc(storeId).collection("orders").doc("pub_order_hist").delete());
});

test("Phase 4: App announcements can be read by signed-in users and written ONLY by Superuser", async () => {
  const superDb = testEnv.authenticatedContext("uid-super", { email: SUPERUSER_EMAIL, email_verified: true }).firestore();
  const ownerDb = testEnv.authenticatedContext("uid-owner", { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();

  const announcementPayload = {
    active: true,
    levelRaw: "OBLIGATORIA",
    targetScope: "ALL",
    targetStoreId: "",
    recommendedVersionName: "2.0.0",
    recommendedVersionCode: 20,
    minimumVersionName: "2.0.0",
    minimumVersionCode: 20,
    title: "Actualización obligatoria",
    message: "Debes actualizar Kazita para continuar.",
    downloadUrl: "https://elizondo17.github.io/Kazita-app/",
    publishedAtMs: Date.now() - 1000,
    createdAt: pastDate(1000),
    updatedAt: pastDate(1000),
  };

  await assertFails(ownerDb.collection("app_announcements").doc("current").set(announcementPayload));
  await assertSucceeds(superDb.collection("app_announcements").doc("current").set(announcementPayload));
  await assertSucceeds(ownerDb.collection("app_announcements").doc("current").get());
});

test("Superuser atomic batch creates store + store_code + owner_claim + approves solicitud, and approved Owner self-seeds initial member doc", async () => {
  const superDb = testEnv.authenticatedContext("uid-super", { email: SUPERUSER_EMAIL, email_verified: true }).firestore();
  const applicantDb = testEnv.authenticatedContext("uid-applicant", { email: APPLICANT_EMAIL, email_verified: true }).firestore();

  const solRef = applicantDb.collection("solicitudes").doc("sol_uid_applicant");
  const now = pastDate(2000);
  await assertSucceeds(
    solRef.set({
      correo: APPLICANT_EMAIL,
      nombre: "Emprendedor Nuevo",
      uid: "uid-applicant",
      codigoTienda: "",
      targetStoreId: "",
      targetOwnerEmails: [],
      estado: "pendiente",
      assignedStoreId: "",
      motivoRechazo: "",
      fechaMs: Date.now() - 2000,
      createdAt: now,
      updatedAt: now,
    })
  );

  const newStoreId = "store_atomic_1";
  const newStoreCode = "AT9M2K";
  const claimId = emailToClaimId(APPLICANT_EMAIL);
  const batch = superDb.batch();
  batch.set(
    superDb.collection("stores").doc(newStoreId),
    buildStoreDoc({
      name: "Emprendimiento Atomic",
      storeCode: newStoreCode,
      ownerEmail: APPLICANT_EMAIL,
      ownerName: "Emprendedor Nuevo",
      ownerUid: "uid-applicant",
      publicCatalogEnabled: false,
      currentAdminsCount: 0,
      currentSellersCount: 0,
      ownerEmails: [APPLICANT_EMAIL],
      adminEmails: [],
      sellerEmails: [],
      memberEmails: [APPLICANT_EMAIL],
    })
  );
  batch.set(superDb.collection("store_codes").doc(newStoreCode), {
    storeCode: newStoreCode,
    storeId: newStoreId,
    storeName: "Emprendimiento Atomic",
    ownerEmails: [APPLICANT_EMAIL],
    active: true,
    updatedAt: pastDate(1000),
  });
  batch.set(superDb.collection("owner_claims").doc(claimId), {
    email: APPLICANT_EMAIL,
    storeId: newStoreId,
    createdAt: pastDate(1000),
    updatedAt: pastDate(1000),
  });
  batch.update(superDb.collection("solicitudes").doc("sol_uid_applicant"), {
    estado: "aprobada",
    assignedStoreId: newStoreId,
    motivoRechazo: "",
    updatedAt: pastDate(500),
  });

  await assertSucceeds(batch.commit());

  // Superuser (isSuper) CAN pre-create store member docs on stores it provisions
  await assertSucceeds(
    superDb.collection("stores").doc(newStoreId).collection("members").doc("mem_owner_by_super").set(
      buildMemberDoc(newStoreId, { uid: "uid-applicant", email: APPLICANT_EMAIL, roleRaw: "OWNER", enabled: true })
    )
  );

  // Newly approved Owner CAN self-seed their own initial StoreMember doc (uid & email must match auth)
  await assertSucceeds(
    applicantDb.collection("stores").doc(newStoreId).collection("members").doc("mem_uid_applicant").set(
      buildMemberDoc(newStoreId, {
        uid: "uid-applicant",
        name: "Emprendedor Nuevo",
        email: APPLICANT_EMAIL,
        roleRaw: "OWNER",
        whatsappPhone: "",
        sellerCode: "EMP7890",
        catalogCode: "EMP7890",
      })
    )
  );

  // Escalation blocked: non-owner cannot self-seed as OWNER into another store
  const intruderDb = testEnv.authenticatedContext("uid-intruder", { email: INTRUDER_EMAIL, email_verified: true }).firestore();
  await assertFails(
    intruderDb.collection("stores").doc(newStoreId).collection("members").doc("mem_intruder").set(
      buildMemberDoc(newStoreId, { uid: "uid-intruder", email: INTRUDER_EMAIL, roleRaw: "OWNER" })
    )
  );
});

test("Products preOrderDepositAmount, private/data separation, commission, and app_config/kazita rules", async () => {
  const storeId = "store_deposit_test";
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set(buildStoreDoc());
  });

  const superDb = testEnv.authenticatedContext("uid-super", { email: SUPERUSER_EMAIL, email_verified: true }).firestore();
  const ownerDb = testEnv.authenticatedContext("uid-owner", { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext("uid-admin", { email: ADMIN_MODA_EMAIL, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-s1", { email: SELLER_MODA_EMAIL, email_verified: true }).firestore();
  const visitorDb = testEnv.unauthenticatedContext().firestore();

  // Owner creates product + private/data with unitCost ONLY (stock lives on product)
  const prodRef = ownerDb.collection("stores").doc(storeId).collection("products").doc("prod_dep_1");
  await assertSucceeds(
    prodRef.set(
      buildProductDoc(storeId, {
        stock: 5,
        inStock: true,
        allowPreOrderWithoutStock: true,
        preOrderDepositAmount: 15000,
        commission: { type: "PERCENT", value: 20, enabled: true },
        fixedSellerProfit: 3600,
      })
    )
  );
  await assertSucceeds(
    prodRef.collection("private").doc("data").set(buildProductPrivateDoc({ unitCost: 18000 }))
  );

  // Admin can update unitCost in private/data and product stock, Seller CANNOT read private/data or modify product
  await assertSucceeds(
    adminDb.collection("stores").doc(storeId).collection("products").doc("prod_dep_1").collection("private").doc("data").update({
      unitCost: 19000,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(100),
    })
  );
  await assertSucceeds(
    adminDb.collection("stores").doc(storeId).collection("products").doc("prod_dep_1").update({
      stock: 4,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(100),
    })
  );
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("products").doc("prod_dep_1").collection("private").doc("data").get()
  );
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("products").doc("prod_dep_1").update({
      preOrderDepositAmount: 1,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(100),
    })
  );
  await assertSucceeds(
    sellerDb.collection("stores").doc(storeId).collection("sales").doc("sale_by_seller").set({
      storeId,
      sellerId: "mem_seller_1",
      sellerEmail: SELLER_MODA_EMAIL,
      sellerName: "Camila",
      itemsSummary: "1x Campera Urbana",
      totalAmount: 45000,
      sellerProfitEarned: 3600,
      createdAtMs: Date.now(),
      createdAt: pastDate(100),
      updatedAt: pastDate(100),
    })
  );

  // app_config/kazita: Superuser-only write with https:// validation, public read
  const configPayload = {
    publicBaseUrl: "https://elizondo17.github.io/Kazita-app/",
    updatedAtMs: Date.now(),
    updatedAt: pastDate(200),
  };
  await assertFails(ownerDb.collection("app_config").doc("kazita").set(configPayload));
  await assertFails(superDb.collection("app_config").doc("other_doc").set(configPayload));
  await assertFails(
    superDb.collection("app_config").doc("kazita").set({
      ...configPayload,
      publicBaseUrl: "http://insecure.example.com/",
    })
  );
  await assertSucceeds(superDb.collection("app_config").doc("kazita").set(configPayload));
  await assertSucceeds(visitorDb.collection("app_config").doc("kazita").get());
  await assertSucceeds(ownerDb.collection("app_config").doc("kazita").get());
});

test("Superusers doc read-only self-check grants isSuper() and blocks client writes", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("superusers").doc("uid-super-doc").set({
      email: "delegado.super@gmail.com",
      active: true,
    });
  });

  const superDocDb = testEnv
    .authenticatedContext("uid-super-doc", { email: "delegado.super@gmail.com", email_verified: true })
    .firestore();
  const otherDb = testEnv
    .authenticatedContext("uid-other", { email: "otro@gmail.com", email_verified: true })
    .firestore();

  await assertSucceeds(superDocDb.collection("superusers").doc("uid-super-doc").get());
  await assertFails(otherDb.collection("superusers").doc("uid-super-doc").get());
  await assertFails(superDocDb.collection("superusers").doc("uid-super-doc").set({ active: false }));
  await assertFails(otherDb.collection("superusers").doc("uid-other").set({ active: true }));

  // uid-super-doc passes isSuper() and can create/update stores with quotas and validity
  await assertSucceeds(superDocDb.collection("stores").doc("store_by_doc_super").set(buildStoreDoc()));
});

test("Quotas, Store validity lock, Owner vs Admin member permissions, hierarchy_requests, and team_notifications", async () => {
  const storeId = "store_quotas_rules";
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set(
      buildStoreDoc({
        maxOwners: 2,
        maxAdmins: 1,
        maxSellers: 2,
        currentOwnersCount: 1,
        currentAdminsCount: 0,
        currentSellersCount: 1,
        ownerEmails: [OWNER_MODA_EMAIL],
        adminEmails: [],
        sellerEmails: [SELLER_MODA_EMAIL],
        memberEmails: [OWNER_MODA_EMAIL, SELLER_MODA_EMAIL],
      })
    );
    await db.collection("stores").doc(storeId).collection("members").doc("mem_owner").set(
      buildMemberDoc(storeId, {
        uid: "uid-owner",
        name: "Carla Dueña",
        email: OWNER_MODA_EMAIL,
        roleRaw: "OWNER",
        sellerCode: "OWN1234",
        catalogCode: "OWN1234",
      })
    );
    await db.collection("stores").doc(storeId).collection("members").doc("mem_seller_1").set(
      buildMemberDoc(storeId, {
        uid: "uid-s1",
        name: "Camila",
        email: SELLER_MODA_EMAIL,
        roleRaw: "SELLER",
      })
    );
  });

  const superDb = testEnv.authenticatedContext("uid-super", { email: SUPERUSER_EMAIL, email_verified: true }).firestore();
  const ownerDb = testEnv.authenticatedContext("uid-owner", { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const requesterDb = testEnv.authenticatedContext("uid-req", { email: APPLICANT_EMAIL, email_verified: true }).firestore();
  const intruderDb = testEnv.authenticatedContext("uid-intruder", { email: INTRUDER_EMAIL, email_verified: true }).firestore();

  // Owner CANNOT change maxAdmins, maxSellers, or validity fields (expiresAtMs / notice flags)
  await assertFails(
    ownerDb.collection("stores").doc(storeId).update({
      maxAdmins: 5,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(100),
    })
  );
  await assertFails(
    ownerDb.collection("stores").doc(storeId).update({
      expiresAtMs: futureMs(90),
      updatedAtMs: Date.now(),
      updatedAt: pastDate(100),
    })
  );

  // Superuser CAN update maxAdmins, maxSellers, expiresAtMs, expiryNotice5dSentForMs, expiryNotice3dSentForMs
  await assertSucceeds(
    superDb.collection("stores").doc(storeId).update({
      maxAdmins: 1,
      maxSellers: 2,
      expiresAtMs: futureMs(60),
      expiryNotice5dSentForMs: 0,
      expiryNotice3dSentForMs: 0,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(100),
    })
  );

  // Admin CANNOT create an OWNER in members (even if quota allows)
  const adminDbQuota = testEnv.authenticatedContext("uid-admin-quota", { email: ADMIN_MODA_EMAIL, email_verified: true }).firestore();
  await assertFails(
    adminDbQuota.collection("stores").doc(storeId).collection("members").doc("mem_co_owner").set(
      buildMemberDoc(storeId, { uid: "", email: CO_OWNER_MODA_EMAIL, roleRaw: "OWNER", sellerCode: "OWN9999", catalogCode: "OWN9999" })
    )
  );

  // Requester creates hierarchy_request (PENDING), reads own, CANNOT self-approve
  const reqRef = requesterDb.collection("hierarchy_requests").doc("hr_test_1");
  await assertSucceeds(
    reqRef.set({
      id: "hr_test_1",
      requestType: "NEW_SUB_USER",
      requestedParentEmail: OWNER_MODA_EMAIL,
      requestedParentName: "Carla Dueña",
      targetEmail: APPLICANT_EMAIL,
      targetUsername: "Nuevo Admin",
      targetStoreId: storeId,
      suggestedDays: 30,
      maxDevices: 1,
      notes: "Quiero ser admin",
      requestedByUid: "uid-req",
      requestedByEmail: APPLICANT_EMAIL,
      status: "PENDING",
      resolvedByEmail: "",
      approvedBy: "",
      approvedAtMs: 0,
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );
  await assertSucceeds(reqRef.get());
  await assertFails(reqRef.update({ status: "APPROVED", updatedAt: pastDate(100) }));
  await assertFails(intruderDb.collection("hierarchy_requests").doc("hr_test_1").get());

  // Owner runs approveHierarchyRequestAndEnable atomic batch: PENDING->APPROVED + ADMIN member (quota 0->1) + team_notification
  const approveBatch = ownerDb.batch();
  approveBatch.update(ownerDb.collection("hierarchy_requests").doc("hr_test_1"), {
    status: "APPROVED",
    resolvedByEmail: OWNER_MODA_EMAIL,
    approvedBy: "uid-owner",
    approvedAtMs: Date.now(),
    updatedAt: pastDate(100),
  });
  approveBatch.update(ownerDb.collection("stores").doc(storeId), {
    adminEmails: [APPLICANT_EMAIL],
    memberEmails: [OWNER_MODA_EMAIL, APPLICANT_EMAIL, SELLER_MODA_EMAIL],
    currentAdminsCount: 1,
    updatedAtMs: Date.now(),
    updatedAt: pastDate(100),
  });
  approveBatch.set(
    ownerDb.collection("stores").doc(storeId).collection("members").doc("mem_admin_req"),
    buildMemberDoc(storeId, {
      uid: "uid-req",
      name: "Nuevo Admin",
      email: APPLICANT_EMAIL,
      roleRaw: "ADMIN",
      sellerCode: "ADM7777",
      catalogCode: "ADM7777",
      enabled: true,
    })
  );
  approveBatch.set(
    ownerDb.collection("team_notifications").doc("tn_hr_1"),
    {
      id: "tn_hr_1",
      type: "ASSIGNED_CONTACT",
      priority: "IMPORTANT",
      targetMode: "USER",
      targetEmail: APPLICANT_EMAIL,
      senderEmail: OWNER_MODA_EMAIL,
      senderName: "Carla Dueña",
      senderUid: "uid-owner",
      title: "Acceso aprobado",
      body: "Tu rol fue habilitado.",
      read: false,
      createdAtMs: Date.now(),
      createdAt: pastDate(100),
    }
  );
  await assertSucceeds(approveBatch.commit());

  // Admin quota is now 1/1 -> Owner CANNOT add a second ADMIN
  const adminOverQuotaBatch = ownerDb.batch();
  adminOverQuotaBatch.update(ownerDb.collection("stores").doc(storeId), {
    adminEmails: [APPLICANT_EMAIL, ADMIN_MODA_EMAIL],
    memberEmails: [OWNER_MODA_EMAIL, APPLICANT_EMAIL, ADMIN_MODA_EMAIL, SELLER_MODA_EMAIL],
    currentAdminsCount: 2,
    updatedAtMs: Date.now(),
    updatedAt: pastDate(50),
  });
  adminOverQuotaBatch.set(
    ownerDb.collection("stores").doc(storeId).collection("members").doc("mem_admin_2"),
    buildMemberDoc(storeId, { uid: "", email: ADMIN_MODA_EMAIL, roleRaw: "ADMIN", sellerCode: "ADM8888", catalogCode: "ADM8888" })
  );
  await assertFails(adminOverQuotaBatch.commit());

  // Newly approved ADMIN CAN add SELLER (quota 1->2), CANNOT remove ADMIN
  const newAdminDb = testEnv.authenticatedContext("uid-req", { email: APPLICANT_EMAIL, email_verified: true }).firestore();
  const sellerBatch = newAdminDb.batch();
  sellerBatch.update(newAdminDb.collection("stores").doc(storeId), {
    sellerEmails: [SELLER_MODA_EMAIL, SELLER_MODA_2_EMAIL],
    memberEmails: [OWNER_MODA_EMAIL, APPLICANT_EMAIL, SELLER_MODA_EMAIL, SELLER_MODA_2_EMAIL],
    currentSellersCount: 2,
    updatedAtMs: Date.now(),
    updatedAt: pastDate(50),
  });
  sellerBatch.set(
    newAdminDb.collection("stores").doc(storeId).collection("members").doc("mem_seller_2"),
    buildMemberDoc(storeId, { uid: "uid-s2", email: SELLER_MODA_2_EMAIL, roleRaw: "SELLER", sellerCode: "SEL9999", catalogCode: "SEL9999" })
  );
  await assertSucceeds(sellerBatch.commit());

  // Seller removes own cannot, Admin removing Owner fails, Owner removing Admin (-1) succeeds
  await assertFails(newAdminDb.collection("stores").doc(storeId).collection("members").doc("mem_owner").delete());
  const ownerDelAdminBatch = ownerDb.batch();
  ownerDelAdminBatch.update(ownerDb.collection("stores").doc(storeId), {
    adminEmails: [],
    memberEmails: [OWNER_MODA_EMAIL, SELLER_MODA_EMAIL, SELLER_MODA_2_EMAIL],
    currentAdminsCount: 0,
    updatedAtMs: Date.now(),
    updatedAt: pastDate(30),
  });
  ownerDelAdminBatch.delete(ownerDb.collection("stores").doc(storeId).collection("members").doc("mem_admin_req"));
  await assertSucceeds(ownerDelAdminBatch.commit());

  // team_notifications: target user can read and update ONLY 'read'; intruder denied
  await assertSucceeds(requesterDb.collection("team_notifications").doc("tn_hr_1").get());
  await assertFails(intruderDb.collection("team_notifications").doc("tn_hr_1").get());
  await assertFails(requesterDb.collection("team_notifications").doc("tn_hr_1").update({ title: "Hack", read: true }));
  await assertSucceeds(requesterDb.collection("team_notifications").doc("tn_hr_1").update({ read: true }));
});

test("Public Catalog single-doc publish, private pinCode isolation, and Superuser single-batch cleanup", async () => {
  const path = require("path");
  const rutDir = path.dirname(require.resolve("@firebase/rules-unit-testing"));
  const firebaseCompatMod = require(require.resolve("firebase/compat/app", { paths: [rutDir] }));
  const firebaseCompat = firebaseCompatMod.default || firebaseCompatMod;
  require(require.resolve("firebase/compat/firestore", { paths: [rutDir] }));
  const FieldValue = firebaseCompat.firestore.FieldValue;
  const legacyStoreId = "store_legacy_pub";
  const freshStoreId = "store_fresh_pub";

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(legacyStoreId).set({
      ...buildStoreDoc({
        storeCode: "LEG123",
        name: "Tienda Legacy",
        publicCatalogEnabled: false,
      }),
      pinCode: "4321",
      showStockQuantityInCatalog: true,
    });
    await db.collection("stores").doc(freshStoreId).set(
      buildStoreDoc({
        storeCode: "FRSH45",
        name: "Tienda Nueva",
        publicCatalogEnabled: false,
      })
    );
  });

  const superDb = testEnv.authenticatedContext("uid-super", { email: SUPERUSER_EMAIL, email_verified: true }).firestore();
  const ownerDb = testEnv.authenticatedContext("uid-owner", { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext("uid-admin", { email: ADMIN_MODA_EMAIL, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-s1", { email: SELLER_MODA_EMAIL, email_verified: true }).firestore();

  const singleDocPayload = (storeId, storeCode, name, enabled, itemsOverride) => ({
    storeId,
    storeCode,
    name,
    active: true,
    publicCatalogEnabled: enabled,
    expiresAtMs: futureMs(30),
    ownerWhatsapp: "5491144445566",
    publicSellers: {
      CAMI789: { sellerId: "mem_s1", name: "Camila", waDigits: "" },
    },
    items: itemsOverride || [
      {
        id: "prod_mate_1",
        name: "Mate Acero",
        category: "Bazar",
        photoUrl: "",
        salePrice: 24500,
        stock: 4,
        availabilityStatus: "DISPONIBLE",
      },
      {
        id: "prod_termo_2",
        name: "Termo Clásico",
        category: "Bazar",
        photoUrl: "",
        salePrice: 31000,
        stock: 2,
        availabilityStatus: "POCO_STOCK",
      },
    ],
    updatedAtMs: Date.now(),
    updatedAt: pastDate(100),
  });

  // 1) OWNER/ADMIN CANNOT set/restore showStockQuantityInCatalog or pinCode on stores/{storeId}
  await assertFails(
    ownerDb.collection("stores").doc(freshStoreId).update({
      pinCode: "9999",
      updatedAtMs: Date.now(),
      updatedAt: pastDate(100),
    })
  );
  await assertFails(
    adminDb.collection("stores").doc(freshStoreId).update({
      showStockQuantityInCatalog: true,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(100),
    })
  );

  // 2) OWNER/ADMIN CANNOT write publicCatalogEnabled directly on stores (el catálogo siempre está activo)
  await assertFails(
    ownerDb.collection("stores").doc(freshStoreId).update({
      publicCatalogEnabled: true,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(100),
    })
  );

  // 3) Superuser single-batch cleanup removes showStockQuantityInCatalog + pinCode from stores and moves pinCode to stores/{id}/private/data
  const cleanupBatch = superDb.batch();
  cleanupBatch.set(
    superDb.collection("stores").doc(legacyStoreId).collection("private").doc("data"),
    { pinCode: "4321", updatedAtMs: Date.now(), updatedAt: pastDate(100) }
  );
  cleanupBatch.update(superDb.collection("stores").doc(legacyStoreId), {
    showStockQuantityInCatalog: FieldValue.delete(),
    pinCode: FieldValue.delete(),
    updatedAtMs: Date.now(),
    updatedAt: pastDate(100),
  });
  await assertSucceeds(cleanupBatch.commit());

  // 4) OWNER publishes single-doc public catalog directly (1 write to public_catalog/{storeId}, sin tocar stores)
  await assertSucceeds(
    ownerDb.collection("public_catalog").doc(legacyStoreId).set(
      singleDocPayload(legacyStoreId, "LEG123", "Tienda Legacy", true)
    )
  );

  // 5) ADMIN publishes single-doc public catalog on freshStoreId cleanly
  await assertSucceeds(
    adminDb.collection("public_catalog").doc(freshStoreId).set(
      singleDocPayload(freshStoreId, "FRSH45", "Tienda Nueva", true)
    )
  );

  // Negative stock or sensitive field in items[0] fails
  await assertFails(
    ownerDb.collection("public_catalog").doc(freshStoreId).set(
      singleDocPayload(freshStoreId, "FRSH45", "Tienda Nueva", true, [
        {
          id: "prod_bad",
          name: "Mate",
          category: "Bazar",
          photoUrl: "",
          salePrice: 15000,
          stock: -1,
          availabilityStatus: "AGOTADO",
        },
      ])
    )
  );

  // 6) Private store pinCode in stores/{storeId}/private/data: OWNER/ADMIN read & write, SELLER DENIED
  await assertSucceeds(
    ownerDb.collection("stores").doc(legacyStoreId).collection("private").doc("data").get()
  );
  await assertSucceeds(
    adminDb.collection("stores").doc(legacyStoreId).collection("private").doc("data").update({
      pinCode: "5678",
      updatedAtMs: Date.now(),
      updatedAt: pastDate(90),
    })
  );
  await assertFails(
    sellerDb.collection("stores").doc(legacyStoreId).collection("private").doc("data").get()
  );
  await assertFails(
    sellerDb.collection("stores").doc(legacyStoreId).collection("private").doc("data").set({
      pinCode: "0000",
      updatedAtMs: Date.now(),
      updatedAt: pastDate(90),
    })
  );

  // 7) SELLER CANNOT activate or publish public_catalog
  await assertFails(
    sellerDb.collection("public_catalog").doc(freshStoreId).set(
      singleDocPayload(freshStoreId, "FRSH45", "Tienda Nueva", false)
    )
  );
});

test("Spark mode: numeric legacy pinCode cleanup, team_notifications ALL vs USER rules, and disabled public orders", async () => {
  const path = require("path");
  const rutDir = path.dirname(require.resolve("@firebase/rules-unit-testing"));
  const firebaseCompatMod = require(require.resolve("firebase/compat/app", { paths: [rutDir] }));
  const firebaseCompat = firebaseCompatMod.default || firebaseCompatMod;
  require(require.resolve("firebase/compat/firestore", { paths: [rutDir] }));
  const FieldValue = firebaseCompat.firestore.FieldValue;

  const numPinStoreId = "store_num_pin";
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(numPinStoreId).set({
      ...buildStoreDoc({
        storeCode: "NUM432",
        name: "Tienda Pin Numérico",
        publicCatalogEnabled: true,
      }),
      pinCode: 4321,
      showStockQuantityInCatalog: false,
    });
    await db.collection("public_catalog").doc(numPinStoreId).set({
      storeId: numPinStoreId,
      storeCode: "NUM432",
      name: "Tienda Pin Numérico",
      active: true,
      publicCatalogEnabled: true,
      expiresAtMs: futureMs(30),
      ownerWhatsapp: "",
      publicSellers: {},
      items: [],
      updatedAtMs: Date.now(),
      updatedAt: pastDate(60),
    });
    await db.collection("team_notifications").doc("tn_all_spark").set({
      type: "SUPERUSER_DIRECT",
      priority: "IMPORTANT",
      targetMode: "ALL",
      targetEmail: "",
      senderEmail: SUPERUSER_EMAIL,
      senderName: "Kazita",
      senderUid: "uid-super",
      title: "Aviso Spark global",
      body: "Todo funciona sin Cloud Functions",
      actionUrl: "",
      requiredVersionCode: 0,
      read: false,
      createdAtMs: Date.now(),
      createdAt: pastDate(60),
    });
    await db.collection("team_notifications").doc("tn_seller_direct").set({
      type: "SUPERUSER_DIRECT",
      priority: "INFO",
      targetMode: "USER",
      targetEmail: SELLER_MODA_EMAIL,
      senderEmail: SUPERUSER_EMAIL,
      senderName: "Kazita",
      senderUid: "uid-super",
      title: "Aviso directo vendedor",
      body: "Mensaje puntual",
      actionUrl: "",
      requiredVersionCode: 0,
      read: false,
      createdAtMs: Date.now(),
      createdAt: pastDate(60),
    });
  });

  const superDb = testEnv.authenticatedContext("uid-super", { email: SUPERUSER_EMAIL, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-s1", { email: SELLER_MODA_EMAIL, email_verified: true }).firestore();
  const ownerDb = testEnv.authenticatedContext("uid-owner", { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const anonDb = testEnv.unauthenticatedContext().firestore();

  // Superuser migrates numeric legacy pinCode -> 4-char string in stores/{id}/private/data and strips legacy store fields
  const cleanBatch = superDb.batch();
  cleanBatch.set(
    superDb.collection("stores").doc(numPinStoreId).collection("private").doc("data"),
    { pinCode: "4321", updatedAtMs: Date.now(), updatedAt: pastDate(50) }
  );
  cleanBatch.update(superDb.collection("stores").doc(numPinStoreId), {
    pinCode: FieldValue.delete(),
    showStockQuantityInCatalog: FieldValue.delete(),
    updatedAtMs: Date.now(),
    updatedAt: pastDate(50),
  });
  await assertSucceeds(cleanBatch.commit());

  // Subsequent owner partial update (store name) works cleanly without touching removed legacy fields
  await assertSucceeds(
    ownerDb.collection("stores").doc(numPinStoreId).update({
      name: "Tienda Pin Limpia",
      updatedAtMs: Date.now(),
      updatedAt: pastDate(40),
    })
  );

  // team_notifications: seller reads ALL broadcast + own USER doc, can mark own USER read remotely, cannot mutate shared ALL doc
  await assertSucceeds(sellerDb.collection("team_notifications").doc("tn_all_spark").get());
  await assertFails(sellerDb.collection("team_notifications").doc("tn_all_spark").update({ read: true }));
  await assertSucceeds(sellerDb.collection("team_notifications").doc("tn_seller_direct").get());
  await assertSucceeds(sellerDb.collection("team_notifications").doc("tn_seller_direct").update({ read: true }));

  // Public catalog web cannot write public_catalog/{storeId}/orders (checkout goes directly via WhatsApp)
  await assertFails(
    anonDb.collection("public_catalog").doc(numPinStoreId).collection("orders").doc("pub_order_spark_1").set({
      storeId: numPinStoreId,
      storeCode: "NUM432",
      productId: "prod_1",
      productName: "Mate",
      quantity: 2,
      unitPrice: 12000,
      customerName: "Cliente Web",
      customerPhone: "5491155551234",
      sellerCode: "",
      notes: "Sin envío",
      statusRaw: "PENDIENTE",
      sourceRaw: "PUBLIC_WEB",
      createdAtMs: Date.now(),
      createdAt: pastDate(40),
    })
  );
});

test("Member whatsappPhone self-update works for OWNER, ADMIN, SELLER, and legacy member docs missing newer fields", async () => {
  const storeId = "store_legacy_members";
  const legacySellerEmail = "Legacy.Seller@Gmail.com";
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set(
      buildStoreDoc({
        storeCode: "MEM999",
        sellerEmails: [legacySellerEmail.toLowerCase()],
        currentSellersCount: 1,
        memberEmails: [OWNER_MODA_EMAIL, ADMIN_MODA_EMAIL, legacySellerEmail.toLowerCase()],
      })
    );
    // Owner with standard doc
    await db.collection("stores").doc(storeId).collection("members").doc("mem_owner").set(
      buildMemberDoc(storeId, { uid: "uid-owner", email: OWNER_MODA_EMAIL, roleRaw: "OWNER", sellerCode: "OWN001" })
    );
    // Admin with legacy doc (missing createdAt, sellerCode, todaySalesTotal, empty uid)
    await db.collection("stores").doc(storeId).collection("members").doc("mem_admin_old").set({
      storeId,
      uid: "",
      name: "Admin Antiguo",
      email: ADMIN_MODA_EMAIL,
      roleRaw: "ADMIN",
      whatsappPhone: "",
      active: true,
      enabled: true,
    });
    // Seller with legacy doc (mixed-case email, missing createdAt/catalogCode/todaySalesTotal, empty uid)
    await db.collection("stores").doc(storeId).collection("members").doc("mem_seller_old").set({
      storeId,
      uid: "",
      name: "Vendedor Antiguo",
      email: legacySellerEmail,
      roleRaw: "SELLER",
      whatsappPhone: "",
      active: true,
      enabled: true,
    });
  });

  const ownerDb = testEnv.authenticatedContext("uid-owner", { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext("uid-admin-old", { email: ADMIN_MODA_EMAIL, email_verified: true }).firestore();
  const legacySellerDb = testEnv
    .authenticatedContext("uid-seller-old", { email: legacySellerEmail.toLowerCase(), email_verified: true })
    .firestore();

  // Owner updates own whatsappPhone
  await assertSucceeds(
    ownerDb.collection("stores").doc(storeId).collection("members").doc("mem_owner").update({
      uid: "uid-owner",
      whatsappPhone: "5491144441111",
      showContactInCatalog: true,
      hideProfitInUi: false,
      updatedAt: pastDate(50),
    })
  );

  // Legacy Admin updates own whatsappPhone even without createdAt/sellerCode/todaySalesTotal
  await assertSucceeds(
    adminDb.collection("stores").doc(storeId).collection("members").doc("mem_admin_old").update({
      uid: "uid-admin-old",
      whatsappPhone: "5491155552222",
      showContactInCatalog: true,
      hideProfitInUi: false,
      updatedAt: pastDate(50),
    })
  );

  // Legacy Seller (mixed-case email + missing newer fields) reads & updates own whatsappPhone
  await assertSucceeds(
    legacySellerDb.collection("stores").doc(storeId).collection("members").doc("mem_seller_old").get()
  );
  await assertSucceeds(
    legacySellerDb.collection("stores").doc(storeId).collection("members").doc("mem_seller_old").update({
      uid: "uid-seller-old",
      whatsappPhone: "5491166663333",
      showContactInCatalog: true,
      hideProfitInUi: true,
      updatedAt: pastDate(50),
    })
  );

  // Seller still CANNOT modify roleRaw or another member's whatsappPhone
  await assertFails(
    legacySellerDb.collection("stores").doc(storeId).collection("members").doc("mem_seller_old").update({
      roleRaw: "ADMIN",
      updatedAt: pastDate(40),
    })
  );
  await assertFails(
    legacySellerDb.collection("stores").doc(storeId).collection("members").doc("mem_owner").update({
      whatsappPhone: "5491100000000",
      updatedAt: pastDate(40),
    })
  );
});

test("Realistic legacy docs (missing optional fields, extra legacy fields, over-quota, mixed-case emails): independent partial updates and deletes succeed without PERMISSION_DENIED", async () => {
  const path = require("path");
  const rutDir = path.dirname(require.resolve("@firebase/rules-unit-testing"));
  const firebaseCompatMod = require(require.resolve("firebase/compat/app", { paths: [rutDir] }));
  const firebaseCompat = firebaseCompatMod.default || firebaseCompatMod;
  require(require.resolve("firebase/compat/firestore", { paths: [rutDir] }));
  const FieldValue = firebaseCompat.firestore.FieldValue;

  const storeId = "store_malformed_real";
  const mixedOwnerEmail = "Dueno.Real@Gmail.com";
  const mixedAdminEmail = "Admin.Real@Gmail.com";
  const mixedSellerEmail = "Vendedor.Real@Gmail.com";
  const secondSellerEmail = "Vendedor2.Real@Gmail.com";

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    // Tienda realista legada: faltan ownerUid/createdAt/useLogoColors/expiryNotice*,
    // tiene campos extra/legados (pinCode, showStockQuantityInCatalog, customExtraField),
    // correos con mayúsculas, y contadores desfasados + sobre-cupo legado (3 > maxSellers 2)
    await db.collection("stores").doc(storeId).set({
      name: "Tienda Legada Real",
      storeCode: "REAL99",
      ownerEmail: mixedOwnerEmail,
      ownerName: "Dueño Real",
      active: true,
      maxOwners: 1,
      maxAdmins: 1,
      maxSellers: 2,
      currentOwnersCount: 2, // desfasado respecto a ownerEmails (1)
      currentAdminsCount: 1,
      currentSellersCount: 3, // sobre cupo legado (3 > maxSellers 2)
      ownerEmails: [mixedOwnerEmail],
      adminEmails: [mixedAdminEmail],
      sellerEmails: [mixedSellerEmail, secondSellerEmail],
      memberEmails: [mixedOwnerEmail, mixedAdminEmail, mixedSellerEmail, secondSellerEmail],
      expiresAtMs: 0,
      pinCode: "7788",
      showStockQuantityInCatalog: false,
      customExtraField: "legacy-metadata-v1",
      updatedAtMs: Date.now() - 10000,
    });

    // Miembros legados: sin createdAt/sellerCode/todaySalesTotal, usando `role` en minúscula en vez de `roleRaw`, correos con mayúsculas
    await db.collection("stores").doc(storeId).collection("members").doc("mem_owner_real").set({
      storeId,
      name: "Dueño Real",
      email: mixedOwnerEmail,
      role: "owner",
      active: true,
    });
    await db.collection("stores").doc(storeId).collection("members").doc("mem_admin_real").set({
      storeId,
      name: "Admin Real",
      email: mixedAdminEmail,
      roleRaw: "ADMIN",
      active: true,
    });
    await db.collection("stores").doc(storeId).collection("members").doc("mem_seller_1").set({
      storeId,
      name: "Vendedor Uno",
      email: mixedSellerEmail,
      role: "seller",
      active: true,
    });
    await db.collection("stores").doc(storeId).collection("members").doc("mem_seller_2").set({
      storeId,
      name: "Vendedor Dos",
      email: secondSellerEmail,
      roleRaw: "SELLER",
      active: true,
    });
  });

  const superDb = testEnv.authenticatedContext("uid-super", { email: SUPERUSER_EMAIL, email_verified: true }).firestore();
  const ownerDb = testEnv.authenticatedContext("uid-own-r", { email: mixedOwnerEmail.toLowerCase(), email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext("uid-adm-r", { email: mixedAdminEmail.toLowerCase(), email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-sel-r", { email: mixedSellerEmail.toLowerCase(), email_verified: true }).firestore();

  // (a) Cambiar whatsappPhone (partial update) funciona para OWNER, ADMIN, SELLER y Superuser
  //     incluso con emails en mayúsculas, campos legados y faltantes en el miembro
  await assertSucceeds(
    ownerDb.collection("stores").doc(storeId).collection("members").doc("mem_owner_real").update({
      uid: "uid-own-r",
      whatsappPhone: "5491111111111",
      updatedAtMs: Date.now(),
      updatedAt: pastDate(30),
    })
  );
  await assertSucceeds(
    adminDb.collection("stores").doc(storeId).collection("members").doc("mem_admin_real").update({
      uid: "uid-adm-r",
      whatsappPhone: "5491122222222",
      updatedAtMs: Date.now(),
      updatedAt: pastDate(30),
    })
  );
  await assertSucceeds(
    sellerDb.collection("stores").doc(storeId).collection("members").doc("mem_seller_1").update({
      uid: "uid-sel-r",
      whatsappPhone: "5491133333333",
      updatedAtMs: Date.now(),
      updatedAt: pastDate(30),
    })
  );

  // (b) OWNER limpia campos legados en 1 batch (sin depender del Superuser)
  const ownerCleanup = ownerDb.batch();
  ownerCleanup.set(
    ownerDb.collection("stores").doc(storeId).collection("private").doc("data"),
    { pinCode: "7788", updatedAtMs: Date.now(), updatedAt: pastDate(30) },
    { merge: true }
  );
  ownerCleanup.update(ownerDb.collection("stores").doc(storeId), {
    pinCode: FieldValue.delete(),
    showStockQuantityInCatalog: FieldValue.delete(),
    updatedAtMs: Date.now(),
    updatedAt: pastDate(30),
  });
  await assertSucceeds(ownerCleanup.commit());

  // (c) Ediciones independientes de tienda (nombre, logo, paleta+colores) funcionan con doc legado/incompleto
  await assertSucceeds(
    ownerDb.collection("stores").doc(storeId).update({
      name: "Tienda Legada Editada",
      updatedAtMs: Date.now(),
      updatedAt: pastDate(25),
    })
  );
  await assertSucceeds(
    adminDb.collection("stores").doc(storeId).update({
      logoPresetId: "kazita_boutique",
      customLogoUri: "",
      updatedAtMs: Date.now(),
      updatedAt: pastDate(25),
    })
  );
  await assertSucceeds(
    ownerDb.collection("stores").doc(storeId).update({
      paletteId: "modelo_2",
      primaryColorHex: 0xFF1E3A8A,
      accentColorHex: 0xFF0EA5E9,
      useLogoColors: false,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(25),
    })
  );
  // SELLER NO puede editar tienda ni cuotas
  await assertFails(
    sellerDb.collection("stores").doc(storeId).update({
      name: "Hack Seller",
      updatedAtMs: Date.now(),
      updatedAt: pastDate(25),
    })
  );
  // OWNER/ADMIN NO pueden cambiar cupos/vencimiento (solo Superuser)
  await assertFails(
    ownerDb.collection("stores").doc(storeId).update({
      maxSellers: 99,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(25),
    })
  );
  await assertSucceeds(
    superDb.collection("stores").doc(storeId).update({
      maxSellers: 5,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(25),
    })
  );

  // (d) Eliminar vendedor en transacción (sobre-cupo previo, role:'seller' en minúscula, email mixto) funciona para OWNER/ADMIN
  const ownerDelSellerBatch = ownerDb.batch();
  ownerDelSellerBatch.delete(ownerDb.collection("stores").doc(storeId).collection("members").doc("mem_seller_1"));
  ownerDelSellerBatch.update(ownerDb.collection("stores").doc(storeId), {
    currentSellersCount: 2,
    sellerEmails: [secondSellerEmail],
    memberEmails: [mixedOwnerEmail, mixedAdminEmail, secondSellerEmail],
    updatedAtMs: Date.now(),
    updatedAt: pastDate(20),
  });
  await assertSucceeds(ownerDelSellerBatch.commit());

  const adminDelSellerBatch = adminDb.batch();
  adminDelSellerBatch.delete(adminDb.collection("stores").doc(storeId).collection("members").doc("mem_seller_2"));
  adminDelSellerBatch.update(adminDb.collection("stores").doc(storeId), {
    currentSellersCount: 1,
    sellerEmails: [],
    memberEmails: [mixedOwnerEmail, mixedAdminEmail],
    updatedAtMs: Date.now(),
    updatedAt: pastDate(15),
  });
  await assertSucceeds(adminDelSellerBatch.commit());

  // (e) Publicar catálogo único sin switch publicCatalogEnabled en store ni en payload
  await assertSucceeds(
    ownerDb.collection("public_catalog").doc(storeId).set({
      storeId,
      storeCode: "REAL99",
      name: "Tienda Legada Editada",
      active: true,
      expiresAtMs: 0,
      ownerWhatsapp: "5491111111111",
      publicSellers: {},
      items: [
        {
          id: "prod_1",
          name: "Gorra",
          category: "Ropa",
          photoUrl: "",
          salePrice: 15000,
          stock: 6,
          availabilityStatus: "DISPONIBLE",
        },
      ],
      updatedAtMs: Date.now(),
      updatedAt: pastDate(10),
    })
  );
  // Rechaza costo/stockValue en public_catalog
  await assertFails(
    ownerDb.collection("public_catalog").doc(storeId).set({
      storeId,
      storeCode: "REAL99",
      name: "Tienda Legada Editada",
      active: true,
      expiresAtMs: 0,
      ownerWhatsapp: "5491111111111",
      publicSellers: {},
      items: [
        {
          id: "prod_1",
          name: "Gorra",
          category: "Ropa",
          photoUrl: "",
          salePrice: 15000,
          stock: 6,
          unitCost: 8000,
          availabilityStatus: "DISPONIBLE",
        },
      ],
      updatedAtMs: Date.now(),
      updatedAt: pastDate(10),
    })
  );
  // SELLER nunca escribe public_catalog
  await assertFails(
    sellerDb.collection("public_catalog").doc(storeId).set({
      storeId,
      storeCode: "REAL99",
      name: "Hack",
      active: true,
      expiresAtMs: 0,
      ownerWhatsapp: "",
      publicSellers: {},
      items: [],
      updatedAtMs: Date.now(),
      updatedAt: pastDate(10),
    })
  );
});

test("Part A E2E: owner publishes single-doc catalog with visible/allowPreOrderWithoutStock and unauthenticated client reads it", async () => {
  const storeId = "store_pub_e2e_a";
  const ownerEmail = "owner.pub.a@gmail.com";
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set({
      name: "Kazita Pub Test",
      storeCode: "PUB99A",
      ownerEmail,
      ownerName: "Owner Pub",
      active: true,
      maxOwners: 2,
      maxAdmins: 2,
      maxSellers: 5,
      currentOwnersCount: 1,
      currentAdminsCount: 0,
      currentSellersCount: 0,
      ownerEmails: [ownerEmail],
      adminEmails: [],
      sellerEmails: [],
      memberEmails: [ownerEmail],
      expiresAtMs: 0,
      updatedAtMs: Date.now() - 5000,
    });
  });

  const ownerDb = testEnv.authenticatedContext("uid-own-pub-a", { email: ownerEmail, email_verified: true }).firestore();
  const anonDb = testEnv.unauthenticatedContext().firestore();

  await assertSucceeds(
    ownerDb.collection("public_catalog").doc(storeId).set({
      storeId,
      storeCode: "PUB99A",
      name: "Kazita Pub Test",
      active: true,
      publicCatalogEnabled: true,
      expiresAtMs: 0,
      ownerWhatsapp: "5491155550001",
      publicSellers: {
        "KAZ-ADMIN": {
          sellerId: "mem_owner_pub_a",
          name: "Leo Elizondo (Dueño)",
          roleLabel: "Dueño",
          waDigits: "5491155550001",
        },
      },
      items: [
        {
          id: "prod_vis_1",
          name: "Termo 1L",
          category: "Bazar",
          photoUrl: "",
          salePrice: 32500,
          stock: 10,
          availabilityStatus: "DISPONIBLE",
          visible: true,
          allowPreOrderWithoutStock: false,
        },
        {
          id: "prod_vis_2",
          name: "Zapatillas Runner",
          category: "Calzado",
          photoUrl: "",
          salePrice: 64000,
          stock: 0,
          availabilityStatus: "POR_ENCARGO",
          visible: true,
          allowPreOrderWithoutStock: true,
        },
        {
          id: "prod_vis_3_agotado",
          name: "Lámpara LED",
          category: "Hogar",
          photoUrl: "",
          salePrice: 18500,
          stock: 0,
          availabilityStatus: "AGOTADO",
          visible: true,
          allowPreOrderWithoutStock: false,
        },
      ],
      updatedAtMs: Date.now(),
      updatedAt: pastDate(10),
    })
  );

  // Unauthenticated public reader fetches single doc by storeId & by storeCode query
  const pubSnap = await assertSucceeds(anonDb.collection("public_catalog").doc(storeId).get());
  assert.equal(pubSnap.exists, true);
  const pubData = pubSnap.data();
  assert.equal(pubData.items.length, 3);
  assert.equal(pubData.items[0].visible, true);
  assert.equal(pubData.items[1].allowPreOrderWithoutStock, true);
  assert.equal(pubData.items[2].stock, 0);
  assert.equal(pubData.items[2].availabilityStatus, "AGOTADO");
  assert.equal(pubData.items[2].visible, true);
  assert.equal(pubData.publicSellers["KAZ-ADMIN"].name, "Leo Elizondo (Dueño)");

  const byCode = await assertSucceeds(
    anonDb.collection("public_catalog").where("storeCode", "==", "PUB99A").limit(1).get()
  );
  assert.equal(byCode.empty, false);
});

test("Part C E2E: deleting SELLER works even on expired store with desynced counters, over-quota, legacy fields, and mixed-case emails", async () => {
  const storeId = "store_kazita_central_legacy_c";
  const mixedOwnerEmail = "Leo.Owner.C@Gmail.com";
  const mixedAdminEmail = "Laura.Admin.C@Gmail.com";
  const camilaEmail = "Camila.Ventas@Gmail.com";
  const sofiaEmail = "Sofia.Ventas@Gmail.com";

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set({
      name: "Kazita Central Legacy",
      storeCode: "KZ8M4C",
      ownerEmail: mixedOwnerEmail,
      ownerName: "Leo",
      active: true,
      maxOwners: 1,
      maxAdmins: 1,
      maxSellers: 1,
      // Desynced counters & over-quota + expired store + legacy fields
      currentOwnersCount: 1,
      currentAdminsCount: 2,
      currentSellersCount: 4,
      ownerEmails: [mixedOwnerEmail],
      adminEmails: [mixedAdminEmail],
      sellerEmails: [camilaEmail, sofiaEmail],
      memberEmails: [mixedOwnerEmail, mixedAdminEmail, camilaEmail, sofiaEmail],
      expiresAtMs: Date.now() - 86_400_000, // expired store
      pinCode: "1234",
      showStockQuantityInCatalog: true,
      updatedAtMs: Date.now() - 20000,
    });
    await db.collection("stores").doc(storeId).collection("members").doc("mem_camila").set({
      storeId,
      name: "Camila Rojas",
      email: camilaEmail,
      role: "seller",
      active: true,
    });
    await db.collection("stores").doc(storeId).collection("members").doc("mem_sofia").set({
      storeId,
      name: "Sofía Paredes",
      email: sofiaEmail,
      roleRaw: "SELLER",
      active: true,
    });
  });

  const ownerDb = testEnv.authenticatedContext("uid-leo-c", { email: mixedOwnerEmail.toLowerCase(), email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext("uid-laura-c", { email: mixedAdminEmail.toLowerCase(), email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-sofia-c", { email: sofiaEmail.toLowerCase(), email_verified: true }).firestore();

  // SELLER cannot delete another seller
  const sellerAttempt = sellerDb.batch();
  sellerAttempt.delete(sellerDb.collection("stores").doc(storeId).collection("members").doc("mem_camila"));
  sellerAttempt.update(sellerDb.collection("stores").doc(storeId), {
    currentSellersCount: 1,
    sellerEmails: [sofiaEmail.toLowerCase()],
    memberEmails: [mixedOwnerEmail.toLowerCase(), mixedAdminEmail.toLowerCase(), sofiaEmail.toLowerCase()],
    updatedAtMs: Date.now(),
    updatedAt: pastDate(10),
  });
  await assertFails(sellerAttempt.commit());

  // OWNER deletes mem_camila and heals desynced counter (4 -> 1 = remaining list size) on expired store
  const ownerDel = ownerDb.batch();
  ownerDel.delete(ownerDb.collection("stores").doc(storeId).collection("members").doc("mem_camila"));
  ownerDel.update(ownerDb.collection("stores").doc(storeId), {
    currentSellersCount: 1,
    sellerEmails: [sofiaEmail.toLowerCase()],
    memberEmails: [mixedOwnerEmail.toLowerCase(), mixedAdminEmail.toLowerCase(), sofiaEmail.toLowerCase()],
    updatedAtMs: Date.now(),
    updatedAt: pastDate(10),
  });
  await assertSucceeds(ownerDel.commit());

  // ADMIN deletes remaining SELLER mem_sofia (1 -> 0) even on expired store
  const adminDel = adminDb.batch();
  adminDel.delete(adminDb.collection("stores").doc(storeId).collection("members").doc("mem_sofia"));
  adminDel.update(adminDb.collection("stores").doc(storeId), {
    currentSellersCount: 0,
    sellerEmails: [],
    memberEmails: [mixedOwnerEmail.toLowerCase(), mixedAdminEmail.toLowerCase()],
    updatedAtMs: Date.now(),
    updatedAt: pastDate(5),
  });
  await assertSucceeds(adminDel.commit());
});

test("Brand-new storeless user solicitud flow (get non-existent sol_{uid} -> set -> superuser pending query) and app_config/contact rules", async () => {
  const uidNew = "uid-brand-new-user";
  const newEmail = "nuevo.emprendedor@gmail.com";
  const solId = `sol_${uidNew}`;

  const superDb = testEnv
    .authenticatedContext("uid-super", { email: SUPERUSER_EMAIL, email_verified: true })
    .firestore();
  const newUserDb = testEnv
    .authenticatedContext(uidNew, { email: newEmail, email_verified: true })
    .firestore();
  const intruderDb = testEnv
    .authenticatedContext("uid-intruder", { email: "intruso@gmail.com", email_verified: true })
    .firestore();
  const visitorDb = testEnv.unauthenticatedContext().firestore();

  // Signed-in storeless user can get non-existent app_config/contact (before superuser configures it); visitor cannot
  await assertSucceeds(newUserDb.collection("app_config").doc("contact").get());
  await assertFails(visitorDb.collection("app_config").doc("contact").get());

  // Previously failed with PERMISSION_DENIED because resource was null on docRef.get() in ensureOrGetMySolicitud
  const mySolRef = newUserDb.collection("solicitudes").doc(solId);
  await assertSucceeds(mySolRef.get());
  await assertFails(intruderDb.collection("solicitudes").doc(solId).get());

  const now = pastDate(1000);
  await assertSucceeds(
    mySolRef.set({
      correo: newEmail,
      nombre: "Emprendedor Sin Tienda",
      uid: uidNew,
      codigoTienda: "",
      targetStoreId: "",
      targetOwnerEmails: [],
      estado: "pendiente",
      assignedStoreId: "",
      motivoRechazo: "",
      fechaMs: Date.now() - 1000,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Applicant can re-read via direct get or filtered list ("Verificar estado"), cannot self-approve
  await assertSucceeds(mySolRef.get());
  await assertSucceeds(
    newUserDb.collection("solicitudes").where("correo", "==", newEmail).get()
  );
  await assertFails(mySolRef.update({ estado: "aprobada", updatedAt: pastDate(200) }));

  // Superuser lightweight WorkManager query (estado == 'pendiente' + limit) sees the brand-new request
  const pendingSnap = await assertSucceeds(
    superDb.collection("solicitudes").where("estado", "==", "pendiente").limit(25).get()
  );
  assert.ok(pendingSnap.docs.some((d) => d.id === solId && d.data().correo === newEmail));

  // app_config/contact: writable ONLY by superuser with valid phone digits or empty string; readable by any signed-in user
  const invalidContact = {
    superuserWhatsapp: "+54 9 11",
    updatedAtMs: Date.now(),
    updatedAt: pastDate(200),
  };
  const validContact = {
    superuserWhatsapp: "5491155551234",
    updatedAtMs: Date.now(),
    updatedAt: pastDate(200),
  };
  await assertFails(newUserDb.collection("app_config").doc("contact").set(validContact));
  await assertFails(intruderDb.collection("app_config").doc("contact").set(validContact));
  await assertFails(superDb.collection("app_config").doc("contact").set(invalidContact));
  await assertSucceeds(superDb.collection("app_config").doc("contact").set(validContact));
  const contactSnap = await assertSucceeds(newUserDb.collection("app_config").doc("contact").get());
  assert.equal(contactSnap.data().superuserWhatsapp, "5491155551234");
  await assertFails(visitorDb.collection("app_config").doc("contact").get());

  // Superuser can clear WhatsApp to empty string
  await assertSucceeds(
    superDb.collection("app_config").doc("contact").set({
      superuserWhatsapp: "",
      updatedAtMs: Date.now(),
      updatedAt: pastDate(100),
    })
  );
});

test("Superuser ONLY can archive/restore store and delete complete store (subcollections + store_codes + public_catalog + owner_claims + users) while owner/admin/seller are denied", async () => {
  const storeId = "store_archive_delete";
  const storeCode = "DEL999";

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set(
      buildStoreDoc({
        name: "Tienda Borrable",
        storeCode,
      })
    );
    await db.collection("stores").doc(storeId).collection("private").doc("data").set({
      pinCode: "1234",
      updatedAtMs: Date.now() - 1000,
      updatedAt: pastDate(1000),
    });
    await db.collection("stores").doc(storeId).collection("members").doc("mem_owner").set(
      buildMemberDoc(storeId, { uid: "uid-owner", name: "Carla Dueña", email: OWNER_MODA_EMAIL, roleRaw: "OWNER", sellerCode: "OWN1234", catalogCode: "OWN1234" })
    );
    await db.collection("stores").doc(storeId).collection("members").doc("mem_admin").set(
      buildMemberDoc(storeId, { uid: "uid-admin", name: "Ana Admin", email: ADMIN_MODA_EMAIL, roleRaw: "ADMIN", sellerCode: "ADM1234", catalogCode: "ADM1234" })
    );
    await db.collection("stores").doc(storeId).collection("members").doc("mem_seller").set(
      buildMemberDoc(storeId, { uid: "uid-s1", name: "Camila", email: SELLER_MODA_EMAIL, roleRaw: "SELLER", sellerCode: "CAM1234", catalogCode: "CAM1234" })
    );
    await db.collection("stores").doc(storeId).collection("products").doc("p1").set(
      buildProductDoc(storeId, { name: "Cartera" })
    );
    await db.collection("stores").doc(storeId).collection("products").doc("p1").collection("private").doc("data").set(
      buildProductPrivateDoc({ unitCost: 15000 })
    );
    await db.collection("stores").doc(storeId).collection("clients").doc("cli1").set(
      buildClientDoc(storeId)
    );
    await db.collection("stores").doc(storeId).collection("sales").doc("sale1").set({
      storeId,
      sellerId: "mem_seller",
      sellerEmail: SELLER_MODA_EMAIL,
      sellerName: "Camila",
      itemsSummary: "1x Cartera",
      totalAmount: 45000,
      sellerProfitEarned: 4500,
      createdAtMs: Date.now() - 1000,
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    });
    await db.collection("stores").doc(storeId).collection("pre_orders").doc("po1").set(
      buildPreOrderDoc(storeId)
    );
    await db.collection("stores").doc(storeId).collection("audit_logs").doc("aud1").set({
      storeId,
      actorUid: "uid-owner",
      actorEmail: OWNER_MODA_EMAIL,
      actorRole: "OWNER",
      actionType: "CREATED",
      targetId: storeId,
      summary: "Inicio tienda",
      createdAtMs: Date.now() - 1000,
      createdAt: pastDate(1000),
    });
    await db.collection("store_codes").doc(storeCode).set({
      storeCode,
      storeId,
      storeName: "Tienda Borrable",
      ownerEmails: [OWNER_MODA_EMAIL],
      active: true,
      updatedAt: pastDate(1000),
    });
    await db.collection("public_catalog").doc(storeId).set({
      storeId,
      storeCode,
      name: "Tienda Borrable",
      active: true,
      publicCatalogEnabled: true,
      expiresAtMs: futureMs(10),
      ownerWhatsapp: "5491144445566",
      publicSellers: {},
      items: [],
      updatedAtMs: Date.now() - 1000,
      updatedAt: pastDate(1000),
    });
    await db.collection("public_catalog").doc(storeId).collection("items").doc("legacy_item").set({
      name: "Item legado",
      salePrice: 1000,
    });
    await db.collection("public_catalog").doc(storeId).collection("orders").doc("legacy_order").set({
      storeId,
      customerName: "Cliente Web",
    });
    await db.collection("owner_claims").doc(emailToClaimId(OWNER_MODA_EMAIL)).set({
      email: OWNER_MODA_EMAIL,
      storeId,
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    });
    await db.collection("users").doc("uid-owner").set({
      uid: "uid-owner",
      email: OWNER_MODA_EMAIL,
      storeId,
      roleRaw: "OWNER",
      memberId: "mem_owner",
      active: true,
      updatedAtMs: Date.now() - 1000,
      updatedAt: pastDate(1000),
    });
    await db.collection("users").doc("uid-s1").set({
      uid: "uid-s1",
      email: SELLER_MODA_EMAIL,
      storeId,
      roleRaw: "SELLER",
      memberId: "mem_seller",
      active: true,
      updatedAtMs: Date.now() - 1000,
      updatedAt: pastDate(1000),
    });
  });

  const superDb = testEnv.authenticatedContext("uid-super", { email: SUPERUSER_EMAIL, email_verified: true }).firestore();
  const ownerDb = testEnv.authenticatedContext("uid-owner", { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext("uid-admin", { email: ADMIN_MODA_EMAIL, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-s1", { email: SELLER_MODA_EMAIL, email_verified: true }).firestore();

  // 1) Owner, Admin, Seller CANNOT archive (update active=false) or restore or delete store/sales/audit/store_codes/users
  await assertFails(ownerDb.collection("stores").doc(storeId).update({ active: false, updatedAtMs: Date.now(), updatedAt: pastDate(100) }));
  await assertFails(adminDb.collection("stores").doc(storeId).update({ active: false, updatedAtMs: Date.now(), updatedAt: pastDate(100) }));
  await assertFails(sellerDb.collection("stores").doc(storeId).update({ active: false, updatedAtMs: Date.now(), updatedAt: pastDate(100) }));

  await assertFails(ownerDb.collection("stores").doc(storeId).delete());
  await assertFails(adminDb.collection("stores").doc(storeId).delete());
  await assertFails(sellerDb.collection("stores").doc(storeId).delete());
  await assertFails(sellerDb.collection("stores").doc(storeId).collection("sales").doc("sale1").delete());
  await assertFails(ownerDb.collection("stores").doc(storeId).collection("audit_logs").doc("aud1").delete());
  await assertFails(ownerDb.collection("store_codes").doc(storeCode).delete());
  await assertFails(ownerDb.collection("store_codes").get());
  await assertFails(ownerDb.collection("users").doc("uid-s1").delete());
  await assertFails(ownerDb.collection("owner_claims").doc(emailToClaimId(OWNER_MODA_EMAIL)).delete());

  // 2) Superuser archives store via partial update (active -> false) + updates public_catalog & store_codes
  await assertSucceeds(
    superDb.collection("stores").doc(storeId).update({
      active: false,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(80),
    })
  );
  await assertSucceeds(
    superDb.collection("public_catalog").doc(storeId).update({
      active: false,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(80),
    })
  );
  await assertSucceeds(
    superDb.collection("store_codes").doc(storeCode).update({
      active: false,
      updatedAt: pastDate(80),
    })
  );

  // While archived, Owner/Admin/Seller are blocked from store subcollections, while public_catalog stays readable with active=false
  await assertFails(ownerDb.collection("stores").doc(storeId).collection("products").get());
  await assertFails(adminDb.collection("stores").doc(storeId).collection("sales").get());
  await assertFails(sellerDb.collection("stores").doc(storeId).collection("clients").where("createdBy", "==", "uid-s1").get());
  const pubArchived = await assertSucceeds(testEnv.unauthenticatedContext().firestore().collection("public_catalog").doc(storeId).get());
  assert.equal(pubArchived.data().active, false);

  // Non-super still CANNOT reactivate (active -> true)
  await assertFails(ownerDb.collection("stores").doc(storeId).update({ active: true, updatedAtMs: Date.now(), updatedAt: pastDate(60) }));

  // 3) Superuser restores store (active -> true) -> Owner/Admin regain access with data intact
  await assertSucceeds(
    superDb.collection("stores").doc(storeId).update({
      active: true,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(50),
    })
  );
  await assertSucceeds(
    superDb.collection("public_catalog").doc(storeId).update({
      active: true,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(50),
    })
  );
  await assertSucceeds(
    superDb.collection("store_codes").doc(storeCode).update({
      active: true,
      updatedAt: pastDate(50),
    })
  );
  const restoredProds = await assertSucceeds(ownerDb.collection("stores").doc(storeId).collection("products").get());
  assert.equal(restoredProds.docs.length, 1);

  // 4) Superuser deletes complete store in staged independent batches (no get/getAfter dependency on store)
  const batchSub = superDb.batch();
  batchSub.delete(superDb.collection("stores").doc(storeId).collection("products").doc("p1").collection("private").doc("data"));
  batchSub.delete(superDb.collection("stores").doc(storeId).collection("products").doc("p1"));
  batchSub.delete(superDb.collection("stores").doc(storeId).collection("members").doc("mem_owner"));
  batchSub.delete(superDb.collection("stores").doc(storeId).collection("members").doc("mem_admin"));
  batchSub.delete(superDb.collection("stores").doc(storeId).collection("members").doc("mem_seller"));
  batchSub.delete(superDb.collection("stores").doc(storeId).collection("clients").doc("cli1"));
  batchSub.delete(superDb.collection("stores").doc(storeId).collection("sales").doc("sale1"));
  batchSub.delete(superDb.collection("stores").doc(storeId).collection("pre_orders").doc("po1"));
  batchSub.delete(superDb.collection("stores").doc(storeId).collection("audit_logs").doc("aud1"));
  batchSub.delete(superDb.collection("stores").doc(storeId).collection("private").doc("data"));
  await assertSucceeds(batchSub.commit());

  // Global references: store_codes, public_catalog (+ subcollections), owner_claims, users
  const matchingCodes = await assertSucceeds(superDb.collection("store_codes").where("storeId", "==", storeId).get());
  assert.equal(matchingCodes.docs.length, 1);
  const matchingUsers = await assertSucceeds(superDb.collection("users").where("storeId", "==", storeId).get());
  assert.equal(matchingUsers.docs.length, 2);

  const batchRefs = superDb.batch();
  batchRefs.delete(superDb.collection("public_catalog").doc(storeId).collection("items").doc("legacy_item"));
  batchRefs.delete(superDb.collection("public_catalog").doc(storeId).collection("orders").doc("legacy_order"));
  batchRefs.delete(superDb.collection("public_catalog").doc(storeId));
  matchingCodes.docs.forEach((d) => batchRefs.delete(d.ref));
  batchRefs.delete(superDb.collection("owner_claims").doc(emailToClaimId(OWNER_MODA_EMAIL)));
  matchingUsers.docs.forEach((d) => batchRefs.delete(d.ref));
  await assertSucceeds(batchRefs.commit());

  // Finally delete the store document itself
  await assertSucceeds(superDb.collection("stores").doc(storeId).delete());
  const gone = await superDb.collection("stores").doc(storeId).get();
  assert.equal(gone.exists, false);
});

test("Direct member onboarding: new Seller & Admin enter store immediately, claim uid, and existing pending solicitud resolves safely", async () => {
  const OWNER_EMAIL = "owner.directo@gmail.com";
  const ADMIN_EMAIL = "admin.directo@gmail.com";
  const NEW_SELLER_EMAIL = "vendedor.nuevo@gmail.com";
  const PENDING_SELLER_EMAIL = "vendedor.pendiente@gmail.com";
  const SPOOFER_EMAIL = "intruso@gmail.com";

  const superDb = testEnv.authenticatedContext("uid-super", { email: SUPERUSER_EMAIL, email_verified: true }).firestore();
  const ownerDb = testEnv.authenticatedContext("uid-owner-d", { email: OWNER_EMAIL, email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext("uid-admin-d", { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const newSellerDb = testEnv.authenticatedContext("uid-seller-new", { email: NEW_SELLER_EMAIL, email_verified: true }).firestore();
  const pendingSellerDb = testEnv.authenticatedContext("uid-seller-pend", { email: PENDING_SELLER_EMAIL, email_verified: true }).firestore();
  const spooferDb = testEnv.authenticatedContext("uid-spoofer", { email: SPOOFER_EMAIL, email_verified: true }).firestore();

  const storeId = "store_directo";
  const nowMs = Date.now();

  await assertSucceeds(
    superDb.collection("stores").doc(storeId).set({
      name: "Tienda Directa",
      ownerEmail: OWNER_EMAIL,
      ownerName: "Dueño Directo",
      ownerUid: "uid-owner-d",
      ownerEmails: [OWNER_EMAIL],
      adminEmails: [],
      sellerEmails: [],
      memberEmails: [OWNER_EMAIL],
      maxOwners: 2,
      maxAdmins: 3,
      maxSellers: 5,
      currentOwnersCount: 1,
      currentAdminsCount: 0,
      currentSellersCount: 0,
      storeCode: "DIRECT",
      logoPresetId: "kazita_emerald",
      customLogoUri: "",
      paletteId: "esmeralda_coral",
      primaryColorHex: 0xFF1E5643,
      accentColorHex: 0xFFFF6D42,
      useLogoColors: false,
      active: true,
      expiresAtMs: Date.now() + 30 * 86400000,
      expiryNotice5dSentForMs: 0,
      expiryNotice3dSentForMs: 0,
      createdAtMs: nowMs,
      updatedAtMs: nowMs,
      createdAt: pastDate(1000),
      updatedAt: pastDate(900),
    })
  );

  // Pendiente solicitud submitted BEFORE being added by Owner/Admin (untargeted + without code)
  await assertSucceeds(
    pendingSellerDb.collection("solicitudes").doc("sol_uid-seller-pend").set({
      correo: PENDING_SELLER_EMAIL,
      nombre: "Seba Pendiente",
      uid: "uid-seller-pend",
      codigoTienda: "",
      targetStoreId: "",
      targetOwnerEmails: [],
      estado: "pendiente",
      assignedStoreId: "",
      motivoRechazo: "",
      fechaMs: nowMs,
      createdAt: pastDate(800),
      updatedAt: pastDate(800),
    })
  );

  // Spoofer/pending user CANNOT self-approve solicitud before being added to store memberEmails
  await assertFails(
    pendingSellerDb.collection("solicitudes").doc("sol_uid-seller-pend").update({
      estado: "aprobada",
      assignedStoreId: storeId,
      motivoRechazo: "",
      updatedAt: pastDate(700),
    })
  );

  // 1) Owner adds brand-new Admin by email (with uid = "")
  const txAdminBatch = ownerDb.batch();
  txAdminBatch.set(ownerDb.collection("stores").doc(storeId).collection("members").doc("mem_admin_d"), {
    storeId,
    uid: "",
    name: "Lucia Admin",
    email: ADMIN_EMAIL,
    roleRaw: "ADMIN",
    whatsappPhone: "5491155550001",
    showContactInCatalog: false,
    hideProfitInUi: false,
    sellerCode: "ADMD001",
    catalogCode: "ADMD001",
    active: true,
    enabled: true,
    todaySalesTotal: 0,
    todayFixedProfitTotal: 0,
    createdAt: pastDate(600),
    updatedAt: pastDate(600),
  });
  txAdminBatch.update(ownerDb.collection("stores").doc(storeId), {
    adminEmails: [ADMIN_EMAIL],
    currentAdminsCount: 1,
    memberEmails: [OWNER_EMAIL, ADMIN_EMAIL],
    updatedAtMs: nowMs,
    updatedAt: pastDate(600),
  });
  await assertSucceeds(txAdminBatch.commit());

  // 2) Newly added Admin enters directly (reads store, claims uid on member doc, syncs users/{uid}, adds both Sellers)
  const adminStoresSnap = await assertSucceeds(
    adminDb.collection("stores").where("memberEmails", "array-contains", ADMIN_EMAIL).get()
  );
  assert.equal(adminStoresSnap.docs.length, 1);
  assert.equal(adminStoresSnap.docs[0].id, storeId);

  await assertSucceeds(
    adminDb.collection("stores").doc(storeId).collection("members").doc("mem_admin_d").update({
      uid: "uid-admin-d",
      updatedAtMs: nowMs,
      updatedAt: pastDate(500),
    })
  );
  await assertSucceeds(
    adminDb.collection("users").doc("uid-admin-d").set({
      uid: "uid-admin-d",
      email: ADMIN_EMAIL,
      storeId,
      roleRaw: "ADMIN",
      memberId: "mem_admin_d",
      active: true,
      updatedAtMs: nowMs,
      updatedAt: pastDate(500),
    })
  );

  // Admin adds brand-new Seller (never requested access) and pending-solicitud Seller
  const txSeller1Batch = adminDb.batch();
  txSeller1Batch.set(adminDb.collection("stores").doc(storeId).collection("members").doc("mem_seller_new"), {
    storeId,
    uid: "",
    name: "Ana Nueva",
    email: NEW_SELLER_EMAIL,
    roleRaw: "SELLER",
    whatsappPhone: "",
    showContactInCatalog: false,
    hideProfitInUi: false,
    sellerCode: "SELN001",
    catalogCode: "SELN001",
    active: true,
    enabled: true,
    todaySalesTotal: 0,
    todayFixedProfitTotal: 0,
    createdAt: pastDate(450),
    updatedAt: pastDate(450),
  });
  txSeller1Batch.update(adminDb.collection("stores").doc(storeId), {
    sellerEmails: [NEW_SELLER_EMAIL],
    currentSellersCount: 1,
    memberEmails: [OWNER_EMAIL, ADMIN_EMAIL, NEW_SELLER_EMAIL],
    updatedAtMs: nowMs,
    updatedAt: pastDate(450),
  });
  await assertSucceeds(txSeller1Batch.commit());

  const txSeller2Batch = adminDb.batch();
  txSeller2Batch.set(adminDb.collection("stores").doc(storeId).collection("members").doc("mem_seller_pend"), {
    storeId,
    uid: "",
    name: "Seba Pendiente",
    email: PENDING_SELLER_EMAIL,
    roleRaw: "SELLER",
    whatsappPhone: "",
    showContactInCatalog: false,
    hideProfitInUi: false,
    sellerCode: "SELP002",
    catalogCode: "SELP002",
    active: true,
    enabled: true,
    todaySalesTotal: 0,
    todayFixedProfitTotal: 0,
    createdAt: pastDate(400),
    updatedAt: pastDate(400),
  });
  txSeller2Batch.update(adminDb.collection("stores").doc(storeId), {
    sellerEmails: [NEW_SELLER_EMAIL, PENDING_SELLER_EMAIL],
    currentSellersCount: 2,
    memberEmails: [OWNER_EMAIL, ADMIN_EMAIL, NEW_SELLER_EMAIL, PENDING_SELLER_EMAIL],
    updatedAtMs: nowMs,
    updatedAt: pastDate(400),
  });
  await assertSucceeds(txSeller2Batch.commit());

  // 3) Brand-new Seller locates store directly, reads own member doc, claims uid, syncs users/{uid}, stays restricted to SELLER permissions
  const newSellerStores = await assertSucceeds(
    newSellerDb.collection("stores").where("memberEmails", "array-contains", NEW_SELLER_EMAIL).get()
  );
  assert.equal(newSellerStores.docs.length, 1);

  const newSellerOwnMember = await assertSucceeds(
    newSellerDb.collection("stores").doc(storeId).collection("members").where("email", "==", NEW_SELLER_EMAIL).get()
  );
  assert.equal(newSellerOwnMember.docs.length, 1);
  assert.equal(newSellerOwnMember.docs[0].data().roleRaw, "SELLER");

  await assertSucceeds(
    newSellerDb.collection("stores").doc(storeId).collection("members").doc("mem_seller_new").update({
      uid: "uid-seller-new",
      updatedAtMs: nowMs,
      updatedAt: pastDate(300),
    })
  );
  await assertSucceeds(
    newSellerDb.collection("users").doc("uid-seller-new").set({
      uid: "uid-seller-new",
      email: NEW_SELLER_EMAIL,
      storeId,
      roleRaw: "SELLER",
      memberId: "mem_seller_new",
      active: true,
      updatedAtMs: nowMs,
      updatedAt: pastDate(300),
    })
  );
  // Seller CANNOT escalate to ADMIN or read all store members
  await assertFails(
    newSellerDb.collection("users").doc("uid-seller-new").set({
      uid: "uid-seller-new",
      email: NEW_SELLER_EMAIL,
      storeId,
      roleRaw: "ADMIN",
      memberId: "mem_seller_new",
      active: true,
      updatedAtMs: nowMs,
      updatedAt: pastDate(290),
    })
  );
  await assertFails(newSellerDb.collection("stores").doc(storeId).collection("members").get());

  // 4) Seller with prior pending solicitud locates store AND safely resolves own solicitud to aprobada
  const pendStores = await assertSucceeds(
    pendingSellerDb.collection("stores").where("memberEmails", "array-contains", PENDING_SELLER_EMAIL).get()
  );
  assert.equal(pendStores.docs.length, 1);
  await assertSucceeds(
    pendingSellerDb.collection("solicitudes").doc("sol_uid-seller-pend").update({
      estado: "aprobada",
      assignedStoreId: storeId,
      motivoRechazo: "",
      updatedAt: pastDate(250),
    })
  );

  // Spoofer still cannot read store or resolve a solicitud to that store
  const spooferStores = await assertSucceeds(
    spooferDb.collection("stores").where("memberEmails", "array-contains", SPOOFER_EMAIL).get()
  );
  assert.equal(spooferStores.docs.length, 0);
  await assertSucceeds(
    spooferDb.collection("solicitudes").doc("sol_uid-spoofer").set({
      correo: SPOOFER_EMAIL,
      nombre: "Intruso",
      uid: "uid-spoofer",
      codigoTienda: "",
      targetStoreId: "",
      targetOwnerEmails: [],
      estado: "pendiente",
      assignedStoreId: "",
      motivoRechazo: "",
      fechaMs: nowMs,
      createdAt: pastDate(200),
      updatedAt: pastDate(200),
    })
  );
  await assertFails(
    spooferDb.collection("solicitudes").doc("sol_uid-spoofer").update({
      estado: "aprobada",
      assignedStoreId: storeId,
      motivoRechazo: "",
      updatedAt: pastDate(150),
    })
  );
});

test("Part A3/A5: store_b1388beb inspection, private subcollection list & permanent deletion work for bootstrap AND superusers/{uid} even if root missing, denied for team", async () => {
  const storeId = "store_b1388beb";
  const nowMs = Date.now() - 2000;
  const altSuperUid = "uid-alt-super";
  const altSuperEmail = "altsuper@gmail.com";

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("superusers").doc(altSuperUid).set({
      email: altSuperEmail,
      createdAtMs: nowMs,
    });
    await db.collection("stores").doc(storeId).set(
      buildStoreDoc({
        storeCode: "B1388B",
        ownerEmail: OWNER_MODA_EMAIL,
        ownerEmails: [OWNER_MODA_EMAIL],
        adminEmails: [ADMIN_MODA_EMAIL],
        sellerEmails: [SELLER_MODA_EMAIL],
        memberEmails: [OWNER_MODA_EMAIL, ADMIN_MODA_EMAIL, SELLER_MODA_EMAIL],
      })
    );
    await db.collection("stores").doc(storeId).collection("private").doc("data").set({
      pinCode: "1234",
      updatedAtMs: nowMs,
      updatedAt: pastDate(1000),
    });
    await db.collection("stores").doc(storeId).collection("members").doc("mem_owner_b").set(
      buildMemberDoc(storeId, { uid: "uid-owner-b", name: "Carla", email: OWNER_MODA_EMAIL, roleRaw: "OWNER", sellerCode: "OWNB01", catalogCode: "OWNB01" })
    );
    await db.collection("stores").doc(storeId).collection("products").doc("prod_b1").set(buildProductDoc(storeId));
    await db.collection("stores").doc(storeId).collection("products").doc("prod_b1").collection("private").doc("data").set(
      buildProductPrivateDoc()
    );
    await db.collection("stores").doc(storeId).collection("payments").doc("pay_b1").set({
      storeId,
      amount: 15000,
      paidAtMs: nowMs,
      days: 30,
      newExpiresAtMs: futureMs(30),
      note: "Alta inicial",
      recordedByUid: "uid-super",
      recordedByEmail: SUPERUSER_EMAIL,
      createdAt: pastDate(1000),
    });
    await db.collection("store_codes").doc("B1388B").set({
      storeCode: "B1388B",
      storeId,
      storeName: "Moda Sur",
      ownerEmails: [OWNER_MODA_EMAIL],
      active: true,
      updatedAt: pastDate(1000),
    });
    await db.collection("public_catalog").doc(storeId).set({
      storeId,
      storeCode: "B1388B",
      name: "Moda Sur",
      active: true,
      blockedReason: "",
      publicCatalogEnabled: true,
      expiresAtMs: futureMs(30),
      publicSellers: {},
      ownerWhatsapp: "",
      items: [],
      updatedAtMs: nowMs,
      updatedAt: pastDate(1000),
    });
    await db.collection("owner_claims").doc(emailToClaimId(OWNER_MODA_EMAIL)).set({
      email: OWNER_MODA_EMAIL,
      storeId,
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    });
    await db.collection("users").doc("uid-owner-b").set({
      uid: "uid-owner-b",
      email: OWNER_MODA_EMAIL,
      storeId,
      roleRaw: "OWNER",
      memberId: "mem_owner_b",
      active: true,
      updatedAtMs: nowMs,
      updatedAt: pastDate(1000),
    });
  });

  const bootstrapSuperDb = testEnv.authenticatedContext("uid-super", { email: SUPERUSER_EMAIL, email_verified: true }).firestore();
  const docSuperDb = testEnv.authenticatedContext(altSuperUid, { email: altSuperEmail, email_verified: true }).firestore();
  const ownerDb = testEnv.authenticatedContext("uid-owner-b", { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext("uid-admin-b", { email: ADMIN_MODA_EMAIL, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-seller-b", { email: SELLER_MODA_EMAIL, email_verified: true }).firestore();

  // Both bootstrap superuser and superusers/{uid} superuser can get store, list private & product private, and delete store
  for (const sDb of [bootstrapSuperDb, docSuperDb]) {
    const storeSnap = await assertSucceeds(sDb.collection("stores").doc(storeId).get());
    assert.equal(storeSnap.exists, true);
    const privList = await assertSucceeds(sDb.collection("stores").doc(storeId).collection("private").get());
    assert.equal(privList.docs.length, 1);
    const prodPrivList = await assertSucceeds(
      sDb.collection("stores").doc(storeId).collection("products").doc("prod_b1").collection("private").get()
    );
    assert.equal(prodPrivList.docs.length, 1);
    const payList = await assertSucceeds(sDb.collection("stores").doc(storeId).collection("payments").get());
    assert.equal(payList.docs.length, 1);
  }

  // Owner / Admin / Seller CANNOT list private collections, delete stores, or delete payments
  await assertFails(ownerDb.collection("stores").doc(storeId).collection("private").get());
  await assertFails(ownerDb.collection("stores").doc(storeId).collection("products").doc("prod_b1").collection("private").get());
  await assertFails(ownerDb.collection("stores").doc(storeId).delete());
  await assertFails(adminDb.collection("stores").doc(storeId).delete());
  await assertFails(sellerDb.collection("stores").doc(storeId).delete());
  await assertFails(ownerDb.collection("stores").doc(storeId).collection("payments").doc("pay_b1").delete());

  // Full deletion succeeds for docSuperDb (superusers/{uid})
  const delBatch = docSuperDb.batch();
  delBatch.delete(docSuperDb.collection("stores").doc(storeId).collection("products").doc("prod_b1").collection("private").doc("data"));
  delBatch.delete(docSuperDb.collection("stores").doc(storeId).collection("products").doc("prod_b1"));
  delBatch.delete(docSuperDb.collection("stores").doc(storeId).collection("members").doc("mem_owner_b"));
  delBatch.delete(docSuperDb.collection("stores").doc(storeId).collection("private").doc("data"));
  delBatch.delete(docSuperDb.collection("stores").doc(storeId).collection("payments").doc("pay_b1"));
  delBatch.delete(docSuperDb.collection("store_codes").doc("B1388B"));
  delBatch.delete(docSuperDb.collection("public_catalog").doc(storeId));
  delBatch.delete(docSuperDb.collection("owner_claims").doc(emailToClaimId(OWNER_MODA_EMAIL)));
  delBatch.delete(docSuperDb.collection("users").doc("uid-owner-b"));
  delBatch.delete(docSuperDb.collection("stores").doc(storeId));
  await assertSucceeds(delBatch.commit());

  // Even when root stores/store_b1388beb is ALREADY missing, superuser can inspect get (returns !exists) and clean orphaned subcollections
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("stores").doc(storeId).collection("private").doc("data").set({
      pinCode: "5678",
      updatedAtMs: nowMs,
      updatedAt: pastDate(500),
    });
  });
  const missingRootSnap = await assertSucceeds(bootstrapSuperDb.collection("stores").doc(storeId).get());
  assert.equal(missingRootSnap.exists, false);
  await assertSucceeds(bootstrapSuperDb.collection("stores").doc(storeId).collection("private").doc("data").delete());
  await assertSucceeds(bootstrapSuperDb.collection("stores").doc(storeId).delete());
});

test("Part B5/B6: Payment blocking, atomic payment batch, blocked store rules, and immutable payments security", async () => {
  const storeId = "store_pay_test";
  const nowMs = Date.now() - 2000;

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set(
      buildStoreDoc({
        storeCode: "PAY100",
        expiresAtMs: nowMs + 3 * 86_400_000,
      })
    );
    await db.collection("store_codes").doc("PAY100").set({
      storeCode: "PAY100",
      storeId,
      storeName: "Moda Sur",
      ownerEmails: [OWNER_MODA_EMAIL],
      active: true,
      updatedAt: pastDate(1000),
    });
    await db.collection("public_catalog").doc(storeId).set({
      storeId,
      storeCode: "PAY100",
      name: "Moda Sur",
      active: true,
      blockedReason: "",
      publicCatalogEnabled: true,
      expiresAtMs: nowMs + 3 * 86_400_000,
      publicSellers: {},
      ownerWhatsapp: "",
      items: [],
      updatedAtMs: nowMs,
      updatedAt: pastDate(1000),
    });
    await db.collection("app_config").doc("contact").set({
      superuserWhatsapp: "5491199887766",
      updatedAtMs: nowMs,
      updatedAt: pastDate(1000),
    });
  });

  const superDb = testEnv.authenticatedContext("uid-super", { email: SUPERUSER_EMAIL, email_verified: true }).firestore();
  const ownerDb = testEnv.authenticatedContext("uid-owner", { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext("uid-admin", { email: ADMIN_MODA_EMAIL, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-s1", { email: SELLER_MODA_EMAIL, email_verified: true }).firestore();

  // Owner/Admin/Seller CANNOT modify blockedReason, expiresAtMs, active, or lastPayment fields
  for (const userDb of [ownerDb, adminDb, sellerDb]) {
    await assertFails(
      userDb.collection("stores").doc(storeId).update({
        active: false,
        blockedReason: "PAYMENT",
        updatedAtMs: Date.now(),
        updatedAt: pastDate(100),
      })
    );
    await assertFails(
      userDb.collection("stores").doc(storeId).update({
        expiresAtMs: futureMs(365),
        updatedAtMs: Date.now(),
        updatedAt: pastDate(100),
      })
    );
    await assertFails(
      userDb.collection("stores").doc(storeId).collection("payments").doc("pay_spoof").set({
        storeId,
        amount: 50000,
        paidAtMs: Date.now(),
        days: 30,
        newExpiresAtMs: futureMs(30),
        note: "Pago falso",
        recordedByUid: "uid-owner",
        recordedByEmail: OWNER_MODA_EMAIL,
        createdAt: pastDate(100),
      })
    );
    if (userDb === sellerDb) {
      await assertFails(userDb.collection("stores").doc(storeId).collection("payments").get());
    } else {
      await assertSucceeds(userDb.collection("stores").doc(storeId).collection("payments").get());
    }
  }

  // Superuser blocks store for payment (stores/{id} + public_catalog/{id} + store_codes/{code})
  const blockedAt = Date.now() - 500;
  await assertSucceeds(
    superDb.collection("stores").doc(storeId).update({
      active: false,
      blockedReason: "PAYMENT",
      blockedAtMs: blockedAt,
      blockMessage: "Falta abonar cuota de abril",
      updatedAtMs: blockedAt,
      updatedAt: pastDate(200),
    })
  );
  await assertSucceeds(
    superDb.collection("public_catalog").doc(storeId).update({
      active: false,
      blockedReason: "PAYMENT",
      updatedAtMs: blockedAt,
      updatedAt: pastDate(200),
    })
  );
  await assertSucceeds(
    superDb.collection("store_codes").doc("PAY100").update({
      active: false,
      updatedAt: pastDate(200),
    })
  );

  // Blocked Owner & Seller CAN read their store doc (to display blocked screen + custom message) & app_config/contact
  const blockedSnap = await assertSucceeds(ownerDb.collection("stores").doc(storeId).get());
  assert.equal(blockedSnap.data().blockedReason, "PAYMENT");
  assert.equal(blockedSnap.data().blockMessage, "Falta abonar cuota de abril");
  await assertSucceeds(sellerDb.collection("stores").doc(storeId).get());
  await assertSucceeds(ownerDb.collection("app_config").doc("contact").get());

  // Blocked Owner/Admin/Seller CANNOT create/write products, sales, or edit store appearance while blocked
  await assertFails(ownerDb.collection("stores").doc(storeId).collection("products").doc("p_blocked").set(buildProductDoc(storeId)));
  await assertFails(
    ownerDb.collection("stores").doc(storeId).update({
      name: "Moda Sur Hack",
      updatedAtMs: Date.now(),
      updatedAt: pastDate(100),
    })
  );
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("sales").doc("sale_blocked").set({
      storeId,
      sellerId: "mem_s1",
      sellerEmail: SELLER_MODA_EMAIL,
      sellerName: "Camila",
      itemsSummary: "1x Campera",
      totalAmount: 45000,
      sellerProfitEarned: 4500,
      createdAtMs: Date.now(),
      createdAt: pastDate(100),
      updatedAt: pastDate(100),
    })
  );

  // Superuser registers payment in an ATOMIC batch: store update + payments/{paymentId} + platform_audit_logs/{logId}
  const paidAtMs = Date.now() - 100;
  const newExpiresAtMs = futureMs(30);
  const payBatch = superDb.batch();
  payBatch.update(superDb.collection("stores").doc(storeId), {
    active: true,
    blockedReason: "",
    blockedAtMs: 0,
    blockMessage: "",
    expiresAtMs: newExpiresAtMs,
    expiryNotice5dSentForMs: 0,
    expiryNotice3dSentForMs: 0,
    lastPaymentAtMs: paidAtMs,
    lastPaymentAmount: 25000,
    updatedAtMs: paidAtMs,
    updatedAt: pastDate(50),
  });
  payBatch.set(superDb.collection("stores").doc(storeId).collection("payments").doc("pay_001"), {
    storeId,
    amount: 25000,
    paidAtMs,
    days: 30,
    newExpiresAtMs,
    note: "Transferencia abril",
    recordedByUid: "uid-super",
    recordedByEmail: SUPERUSER_EMAIL,
    createdAt: pastDate(50),
  });
  payBatch.set(superDb.collection("platform_audit_logs").doc("aud_pay_001"), {
    storeId: "PLATFORM",
    actorUid: "uid-super",
    actorEmail: SUPERUSER_EMAIL,
    actorRole: "SUPERUSER",
    actionType: "PAYMENT_RECORDED",
    targetId: storeId,
    summary: "Pago registrado $25.000 (+30 días)",
    createdAtMs: paidAtMs,
    createdAt: pastDate(50),
  });
  await assertSucceeds(payBatch.commit());

  // Superuser & active Owner read payment history (read-only); Seller cannot read and even Superuser cannot update immutable payment doc
  const paymentsSnap = await assertSucceeds(superDb.collection("stores").doc(storeId).collection("payments").get());
  assert.equal(paymentsSnap.docs.length, 1);
  assert.equal(paymentsSnap.docs[0].data().amount, 25000);
  await assertSucceeds(ownerDb.collection("stores").doc(storeId).collection("payments").doc("pay_001").get());
  await assertFails(sellerDb.collection("stores").doc(storeId).collection("payments").doc("pay_001").get());
  await assertFails(
    superDb.collection("stores").doc(storeId).collection("payments").doc("pay_001").update({ amount: 30000 })
  );

  // Synced public catalog restored + Owner can write again once unblocked/paid
  await assertSucceeds(
    superDb.collection("public_catalog").doc(storeId).update({
      active: true,
      blockedReason: "",
      expiresAtMs: newExpiresAtMs,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(20),
    })
  );
  await assertSucceeds(ownerDb.collection("stores").doc(storeId).collection("products").doc("p_ok").set(buildProductDoc(storeId)));
});

test("Superuser 3-step solicitud approval & rejection (new-user + legacy + retry + ACCESS_APPROVED/ACCESS_REJECTED) and unrelated role denials", async () => {
  const newOwnerEmail = "gonzalezacelena@gmail.com";
  const newOwnerUid = "uid-elena-new";
  const newStoreId = "store_d7c9b823";
  const newStoreCode = "3KZ9PF";
  const memberId = "mem_8fbb1fd4";
  const claimId = emailToClaimId(newOwnerEmail);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc("store_other").set(buildStoreDoc({ storeCode: "OTR111" }));
    await db.collection("stores").doc("store_other").collection("members").doc("mem_owner_other").set(
      buildMemberDoc("store_other", { uid: "uid-owner", email: OWNER_MODA_EMAIL, roleRaw: "OWNER" })
    );
    await db.collection("stores").doc("store_other").collection("members").doc("mem_admin_other").set(
      buildMemberDoc("store_other", { uid: "uid-admin", email: ADMIN_MODA_EMAIL, roleRaw: "ADMIN" })
    );
    // Legacy solicitud missing createdAt/targetStoreId/codigoTienda
    await db.collection("solicitudes").doc("sol_legacy_no_created").set({
      correo: "legacy.user@gmail.com",
      nombre: "Legacy User",
      uid: "uid-legacy-1",
      estado: "pendiente",
      assignedStoreId: "",
      motivoRechazo: "",
      fechaMs: Date.now() - 50000,
    });
    await db.collection("solicitudes").doc("sol_reject_1").set({
      correo: APPLICANT_EMAIL,
      nombre: "Postulante Rechazo",
      uid: "uid-applicant-rej",
      codigoTienda: "",
      targetStoreId: "",
      targetOwnerEmails: [],
      estado: "pendiente",
      assignedStoreId: "",
      motivoRechazo: "",
      fechaMs: Date.now() - 4000,
      createdAt: pastDate(4000),
      updatedAt: pastDate(4000),
    });
  });

  const superDb = testEnv.authenticatedContext("uid-super", { email: SUPERUSER_EMAIL, email_verified: true }).firestore();
  const elenaDb = testEnv.authenticatedContext(newOwnerUid, { email: newOwnerEmail, email_verified: true }).firestore();
  const ownerDb = testEnv.authenticatedContext("uid-owner", { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext("uid-admin", { email: ADMIN_MODA_EMAIL, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-s1", { email: SELLER_MODA_EMAIL, email_verified: true }).firestore();

  // 1) New user creates real solicitud matching KazitaFirestoreRepository.ensureOrGetMySolicitud
  const elenaSolRef = elenaDb.collection("solicitudes").doc(`sol_${newOwnerUid}`);
  await assertSucceeds(
    elenaSolRef.set({
      correo: newOwnerEmail,
      nombre: "Elena González",
      uid: newOwnerUid,
      codigoTienda: "",
      targetStoreId: "",
      targetOwnerEmails: [],
      estado: "pendiente",
      assignedStoreId: "",
      motivoRechazo: "",
      fechaMs: Date.now() - 1000,
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );

  // Unrelated Owner / Admin / Seller CANNOT approve or reject general solicitud or create ACCESS_* notifications
  for (const deniedDb of [ownerDb, adminDb, sellerDb]) {
    await assertFails(
      deniedDb.collection("solicitudes").doc(`sol_${newOwnerUid}`).update({
        estado: "aprobada",
        assignedStoreId: "store_other",
        motivoRechazo: "",
        updatedAt: pastDate(100),
      })
    );
    await assertFails(
      deniedDb.collection("solicitudes").doc("sol_reject_1").update({
        estado: "rechazada",
        assignedStoreId: "",
        motivoRechazo: "No permitido",
        updatedAt: pastDate(100),
      })
    );
    await assertFails(
      deniedDb.collection("team_notifications").doc("ntf_forged_approved").set({
        id: "ntf_forged_approved",
        type: "ACCESS_APPROVED",
        priority: "IMPORTANT",
        targetMode: "USER",
        targetEmail: newOwnerEmail,
        senderEmail: OWNER_MODA_EMAIL,
        senderName: "Hacker",
        senderUid: "uid-owner",
        title: "Acceso aprobado",
        body: "Forjado",
        read: false,
        createdAtMs: Date.now(),
        createdAt: pastDate(100),
      })
    );
    await assertFails(
      deniedDb.collection("team_notifications").doc("ntf_forged_rejected").set({
        id: "ntf_forged_rejected",
        type: "ACCESS_REJECTED",
        priority: "IMPORTANT",
        targetMode: "USER",
        targetEmail: APPLICANT_EMAIL,
        senderEmail: ADMIN_MODA_EMAIL,
        senderName: "Hacker",
        senderUid: "uid-admin",
        title: "Acceso rechazado",
        body: "Forjado",
        read: false,
        createdAtMs: Date.now(),
        createdAt: pastDate(100),
      })
    );
  }

  // 2) Superuser Paso 1: 5-doc atomic store provisioning batch (stores + private + members + store_codes + owner_claims)
  const step1Batch = superDb.batch();
  step1Batch.set(
    superDb.collection("stores").doc(newStoreId),
    buildStoreDoc({
      name: "Kazita Elena",
      storeCode: newStoreCode,
      ownerEmail: newOwnerEmail,
      ownerName: "Elena González",
      ownerUid: newOwnerUid,
      currentAdminsCount: 0,
      currentSellersCount: 0,
      ownerEmails: [newOwnerEmail],
      adminEmails: [],
      sellerEmails: [],
      memberEmails: [newOwnerEmail],
    })
  );
  step1Batch.set(superDb.collection("stores").doc(newStoreId).collection("private").doc("data"), {
    pinCode: "1234",
    updatedAtMs: Date.now(),
    updatedAt: pastDate(100),
  });
  step1Batch.set(
    superDb.collection("stores").doc(newStoreId).collection("members").doc(memberId),
    buildMemberDoc(newStoreId, {
      uid: newOwnerUid,
      name: "Elena González",
      email: newOwnerEmail,
      roleRaw: "OWNER",
      whatsappPhone: "",
      sellerCode: "ELN1234",
      catalogCode: "ELN1234",
    })
  );
  step1Batch.set(superDb.collection("store_codes").doc(newStoreCode), {
    storeCode: newStoreCode,
    storeId: newStoreId,
    storeName: "Kazita Elena",
    ownerEmails: [newOwnerEmail],
    active: true,
    updatedAt: pastDate(100),
  });
  step1Batch.set(superDb.collection("owner_claims").doc(claimId), {
    email: newOwnerEmail,
    storeId: newStoreId,
    createdAt: pastDate(100),
    updatedAt: pastDate(100),
  });
  await assertSucceeds(step1Batch.commit());

  // owner_claims retry for same email + storeId succeeds; hijacking to different storeId fails
  await assertSucceeds(
    superDb.collection("owner_claims").doc(claimId).set({
      email: newOwnerEmail,
      storeId: newStoreId,
      createdAt: pastDate(50),
      updatedAt: pastDate(50),
    })
  );
  await assertFails(
    superDb.collection("owner_claims").doc(claimId).update({
      storeId: "store_hijacked",
      updatedAt: pastDate(10),
    })
  );

  // 3) Superuser Paso 2: partial update on solicitudes (only estado, assignedStoreId, motivoRechazo, updatedAt)
  await assertSucceeds(
    superDb.collection("solicitudes").doc(`sol_${newOwnerUid}`).update({
      estado: "aprobada",
      assignedStoreId: newStoreId,
      motivoRechazo: "",
      updatedAt: pastDate(50),
    })
  );
  // Also works on legacy doc missing createdAt
  await assertSucceeds(
    superDb.collection("solicitudes").doc("sol_legacy_no_created").update({
      estado: "rechazada",
      assignedStoreId: "",
      motivoRechazo: "Solicitud antigua cerrada",
      updatedAt: pastDate(50),
    })
  );
  // Attempting to alter disallowed fields (correo) fails
  await assertFails(
    superDb.collection("solicitudes").doc(`sol_${newOwnerUid}`).update({
      correo: "otro@gmail.com",
      estado: "aprobada",
      updatedAt: pastDate(20),
    })
  );

  // 4) Superuser Paso 3: ACCESS_APPROVED notification (target user can read it)
  await assertSucceeds(
    superDb.collection("team_notifications").doc("ntf_d06c_approved").set({
      id: "ntf_d06c_approved",
      type: "ACCESS_APPROVED",
      priority: "IMPORTANT",
      targetMode: "USER",
      targetEmail: newOwnerEmail,
      senderEmail: SUPERUSER_EMAIL,
      senderName: "Kazita",
      senderUid: "uid-super",
      title: "Tu tienda está lista",
      body: "Ya aprobamos 'Kazita Elena' (código 3KZ9PF).",
      read: false,
      createdAtMs: Date.now(),
      createdAt: pastDate(50),
    })
  );
  await assertSucceeds(elenaDb.collection("team_notifications").doc("ntf_d06c_approved").get());

  // 5) Superuser rejection Paso 1 + Paso 2 (ACCESS_REJECTED)
  await assertSucceeds(
    superDb.collection("solicitudes").doc("sol_reject_1").update({
      estado: "rechazada",
      assignedStoreId: "",
      motivoRechazo: "Falta nombre del emprendimiento",
      updatedAt: pastDate(50),
    })
  );
  await assertSucceeds(
    superDb.collection("team_notifications").doc("ntf_d06c_rejected").set({
      id: "ntf_d06c_rejected",
      type: "ACCESS_REJECTED",
      priority: "IMPORTANT",
      targetMode: "USER",
      targetEmail: APPLICANT_EMAIL,
      senderEmail: SUPERUSER_EMAIL,
      senderName: "Kazita",
      senderUid: "uid-super",
      title: "Solicitud de acceso rechazada",
      body: "Tu solicitud no fue aprobada: Falta nombre del emprendimiento",
      read: false,
      createdAtMs: Date.now(),
      createdAt: pastDate(50),
    })
  );
});

test("Workstream B: Multi-owner add within maxOwners, primary-only removal, Superuser primary switch, role blocks & direct login", async () => {
  const storeId = "store_multi_owner";
  const storeCode = "MO9Z4K";
  const THIRD_OWNER_EMAIL = "tercer.dueno@gmail.com";
  const FOURTH_OWNER_EMAIL = "cuarto.dueno@gmail.com";

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set(
      buildStoreDoc({
        name: "Casa Multi",
        storeCode,
        ownerEmail: OWNER_MODA_EMAIL,
        ownerName: "Carla Principal",
        ownerUid: "uid-owner-moda",
        maxOwners: 3,
        maxAdmins: 2,
        maxSellers: 3,
        currentOwnersCount: 2,
        currentAdminsCount: 1,
        currentSellersCount: 1,
        ownerEmails: [OWNER_MODA_EMAIL, CO_OWNER_MODA_EMAIL],
        adminEmails: [ADMIN_MODA_EMAIL],
        sellerEmails: [SELLER_MODA_EMAIL],
        memberEmails: [OWNER_MODA_EMAIL, CO_OWNER_MODA_EMAIL, ADMIN_MODA_EMAIL, SELLER_MODA_EMAIL],
      })
    );
    await db.collection("store_codes").doc(storeCode).set({
      storeCode,
      storeId,
      storeName: "Casa Multi",
      ownerEmails: [OWNER_MODA_EMAIL, CO_OWNER_MODA_EMAIL],
      active: true,
      updatedAt: pastDate(2000),
    });
    await db.collection("stores").doc(storeId).collection("members").doc("mem_p").set(
      buildMemberDoc(storeId, {
        uid: "uid-owner-moda",
        name: "Carla Principal",
        email: OWNER_MODA_EMAIL,
        roleRaw: "OWNER",
        sellerCode: "CARL111",
        catalogCode: "CARL111",
      })
    );
    await db.collection("stores").doc(storeId).collection("members").doc("mem_co").set(
      buildMemberDoc(storeId, {
        uid: "uid-co-owner",
        name: "Sofia Codueña",
        email: CO_OWNER_MODA_EMAIL,
        roleRaw: "OWNER",
        sellerCode: "SOFI222",
        catalogCode: "SOFI222",
      })
    );
    await db.collection("owner_claims").doc(emailToClaimId(OWNER_MODA_EMAIL)).set({
      email: OWNER_MODA_EMAIL,
      storeId,
      createdAt: pastDate(2000),
      updatedAt: pastDate(2000),
    });
    await db.collection("owner_claims").doc(emailToClaimId(CO_OWNER_MODA_EMAIL)).set({
      email: CO_OWNER_MODA_EMAIL,
      storeId,
      createdAt: pastDate(2000),
      updatedAt: pastDate(2000),
    });
    // Pending solicitud for THIRD_OWNER_EMAIL prior to being added as co-owner
    await db.collection("solicitudes").doc("sol_uid-third-owner").set({
      uid: "uid-third-owner",
      correo: THIRD_OWNER_EMAIL,
      nombre: "Luciano Tercer",
      codigoTienda: "",
      targetStoreId: "",
      targetOwnerEmails: [],
      estado: "pendiente",
      motivoRechazo: "",
      assignedStoreId: "",
      fechaMs: Date.now() - 3000,
      createdAt: pastDate(3000),
      updatedAt: pastDate(3000),
    });
  });

  const superDb = testEnv.authenticatedContext("uid-super", { email: SUPERUSER_EMAIL, email_verified: true }).firestore();
  const primaryDb = testEnv.authenticatedContext("uid-owner-moda", { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const coOwnerDb = testEnv.authenticatedContext("uid-co-owner", { email: CO_OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const thirdOwnerDb = testEnv.authenticatedContext("uid-third-owner", { email: THIRD_OWNER_EMAIL, email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext("uid-admin-moda", { email: ADMIN_MODA_EMAIL, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-seller-moda", { email: SELLER_MODA_EMAIL, email_verified: true }).firestore();

  const storeRef = (db) => db.collection("stores").doc(storeId);
  const codeRef = (db) => db.collection("store_codes").doc(storeCode);
  const thirdClaimRef = (db) => db.collection("owner_claims").doc(emailToClaimId(THIRD_OWNER_EMAIL));

  // 7) Admin & Seller CANNOT create OWNER member or update ownerEmails/owner_claims/store_codes
  for (const deniedDb of [adminDb, sellerDb]) {
    const badBatch = deniedDb.batch();
    badBatch.set(storeRef(deniedDb).collection("members").doc("mem_bad_owner"), buildMemberDoc(storeId, {
      uid: "",
      name: "Intento Owner",
      email: THIRD_OWNER_EMAIL,
      roleRaw: "OWNER",
      sellerCode: "INTR001",
      catalogCode: "INTR001",
    }));
    badBatch.update(storeRef(deniedDb), {
      ownerEmails: [OWNER_MODA_EMAIL, CO_OWNER_MODA_EMAIL, THIRD_OWNER_EMAIL],
      memberEmails: [OWNER_MODA_EMAIL, CO_OWNER_MODA_EMAIL, THIRD_OWNER_EMAIL, ADMIN_MODA_EMAIL, SELLER_MODA_EMAIL],
      currentOwnersCount: 3,
      updatedAt: pastDate(100),
    });
    await assertFails(badBatch.commit());
    await assertFails(thirdClaimRef(deniedDb).set({
      email: THIRD_OWNER_EMAIL,
      storeId,
      createdAt: pastDate(100),
      updatedAt: pastDate(100),
    }));
    await assertFails(codeRef(deniedDb).update({
      ownerEmails: [OWNER_MODA_EMAIL, CO_OWNER_MODA_EMAIL, THIRD_OWNER_EMAIL],
      updatedAt: pastDate(100),
    }));
  }

  // 1) Co-owner (non-primary) adds 3rd owner when maxOwners = 3 (batch: store + member + owner_claim + store_code)
  const addThirdBatch = coOwnerDb.batch();
  addThirdBatch.update(storeRef(coOwnerDb), {
    ownerEmails: [OWNER_MODA_EMAIL, CO_OWNER_MODA_EMAIL, THIRD_OWNER_EMAIL],
    memberEmails: [OWNER_MODA_EMAIL, CO_OWNER_MODA_EMAIL, THIRD_OWNER_EMAIL, ADMIN_MODA_EMAIL, SELLER_MODA_EMAIL],
    currentOwnersCount: 3,
    updatedAtMs: Date.now() - 100,
    updatedAt: pastDate(100),
  });
  addThirdBatch.set(storeRef(coOwnerDb).collection("members").doc("mem_third"), buildMemberDoc(storeId, {
    uid: "",
    name: "Luciano Tercer",
    email: THIRD_OWNER_EMAIL,
    roleRaw: "OWNER",
    sellerCode: "LUCI333",
    catalogCode: "LUCI333",
  }));
  addThirdBatch.set(thirdClaimRef(coOwnerDb), {
    email: THIRD_OWNER_EMAIL,
    storeId,
    createdAt: pastDate(100),
    updatedAt: pastDate(100),
  });
  addThirdBatch.update(codeRef(coOwnerDb), {
    ownerEmails: [OWNER_MODA_EMAIL, CO_OWNER_MODA_EMAIL, THIRD_OWNER_EMAIL],
    updatedAt: pastDate(100),
  });
  await assertSucceeds(addThirdBatch.commit());

  // Idempotent owner_claim update for SAME store succeeds
  await assertSucceeds(
    thirdClaimRef(coOwnerDb).set({
      email: THIRD_OWNER_EMAIL,
      storeId,
      createdAt: pastDate(90),
      updatedAt: pastDate(90),
    })
  );

  // 2) Adding 4th owner when ownerEmails.size == maxOwners (3) FAILS (PERMISSION_DENIED)
  const overQuotaBatch = primaryDb.batch();
  overQuotaBatch.update(storeRef(primaryDb), {
    ownerEmails: [OWNER_MODA_EMAIL, CO_OWNER_MODA_EMAIL, THIRD_OWNER_EMAIL, FOURTH_OWNER_EMAIL],
    memberEmails: [OWNER_MODA_EMAIL, CO_OWNER_MODA_EMAIL, THIRD_OWNER_EMAIL, FOURTH_OWNER_EMAIL, ADMIN_MODA_EMAIL, SELLER_MODA_EMAIL],
    currentOwnersCount: 4,
    updatedAtMs: Date.now() - 80,
    updatedAt: pastDate(80),
  });
  overQuotaBatch.set(storeRef(primaryDb).collection("members").doc("mem_fourth"), buildMemberDoc(storeId, {
    uid: "",
    name: "Cuarto Bloqueado",
    email: FOURTH_OWNER_EMAIL,
    roleRaw: "OWNER",
    sellerCode: "CUAR444",
    catalogCode: "CUAR444",
  }));
  await assertFails(overQuotaBatch.commit());

  // 8) Newly added co-owner reads store, creates users/{uid} with roleRaw = OWNER, and resolves own pending solicitud
  const fetchedStore = await assertSucceeds(storeRef(thirdOwnerDb).get());
  assert.equal(fetchedStore.exists, true);
  await assertSucceeds(
    thirdOwnerDb.collection("users").doc("uid-third-owner").set({
      uid: "uid-third-owner",
      email: THIRD_OWNER_EMAIL,
      storeId,
      roleRaw: "OWNER",
      memberId: "mem_third",
      active: true,
      updatedAtMs: Date.now() - 70,
      updatedAt: pastDate(70),
    })
  );
  await assertSucceeds(
    thirdOwnerDb.collection("solicitudes").doc("sol_uid-third-owner").update({
      estado: "aprobada",
      assignedStoreId: storeId,
      motivoRechazo: "",
      updatedAt: pastDate(70),
    })
  );

  // 5) Non-primary co-owner CANNOT remove any owner or alter ownerEmail/ownerName/ownerUid
  const coRemoveBatch = coOwnerDb.batch();
  coRemoveBatch.delete(storeRef(coOwnerDb).collection("members").doc("mem_third"));
  coRemoveBatch.update(storeRef(coOwnerDb), {
    ownerEmails: [OWNER_MODA_EMAIL, CO_OWNER_MODA_EMAIL],
    memberEmails: [OWNER_MODA_EMAIL, CO_OWNER_MODA_EMAIL, ADMIN_MODA_EMAIL, SELLER_MODA_EMAIL],
    currentOwnersCount: 2,
    updatedAt: pastDate(60),
  });
  await assertFails(coRemoveBatch.commit());
  await assertFails(
    storeRef(coOwnerDb).update({
      ownerEmail: CO_OWNER_MODA_EMAIL,
      ownerName: "Sofia Principal",
      ownerUid: "uid-co-owner",
      updatedAt: pastDate(60),
    })
  );

  // 4) Primary owner CANNOT remove self (members delete & stores update dropping ownerEmail fail)
  const selfRemoveBatch = primaryDb.batch();
  selfRemoveBatch.delete(storeRef(primaryDb).collection("members").doc("mem_p"));
  selfRemoveBatch.update(storeRef(primaryDb), {
    ownerEmails: [CO_OWNER_MODA_EMAIL, THIRD_OWNER_EMAIL],
    memberEmails: [CO_OWNER_MODA_EMAIL, THIRD_OWNER_EMAIL, ADMIN_MODA_EMAIL, SELLER_MODA_EMAIL],
    currentOwnersCount: 2,
    updatedAt: pastDate(55),
  });
  await assertFails(selfRemoveBatch.commit());

  // 3) Primary owner removes co-owner mem_third (store + member delete + claim delete + store_code sync)
  const primaryRemoveBatch = primaryDb.batch();
  primaryRemoveBatch.delete(storeRef(primaryDb).collection("members").doc("mem_third"));
  primaryRemoveBatch.update(storeRef(primaryDb), {
    ownerEmails: [OWNER_MODA_EMAIL, CO_OWNER_MODA_EMAIL],
    memberEmails: [OWNER_MODA_EMAIL, CO_OWNER_MODA_EMAIL, ADMIN_MODA_EMAIL, SELLER_MODA_EMAIL],
    currentOwnersCount: 2,
    updatedAtMs: Date.now() - 50,
    updatedAt: pastDate(50),
  });
  primaryRemoveBatch.delete(thirdClaimRef(primaryDb));
  primaryRemoveBatch.update(codeRef(primaryDb), {
    ownerEmails: [OWNER_MODA_EMAIL, CO_OWNER_MODA_EMAIL],
    updatedAt: pastDate(50),
  });
  await assertSucceeds(primaryRemoveBatch.commit());

  // 6) Superuser changes ownerEmail/ownerName/ownerUid, writes PRIMARY_OWNER_CHANGED audit, removes previous primary with simultaneous replacement -> CANNOT leave 0 owners
  await assertSucceeds(
    storeRef(superDb).update({
      ownerEmail: CO_OWNER_MODA_EMAIL,
      ownerName: "Sofia Codueña",
      ownerUid: "uid-co-owner",
      updatedAtMs: Date.now() - 40,
      updatedAt: pastDate(40),
    })
  );
  await assertSucceeds(
    superDb.collection("platform_audit_logs").doc("audit_primary_switch").set({
      storeId: "PLATFORM",
      actorUid: "uid-super",
      actorEmail: SUPERUSER_EMAIL,
      actorRole: "SUPERUSER",
      actionType: "PRIMARY_OWNER_CHANGED",
      targetId: storeId,
      summary: "Dueño principal cambiado a Sofia Codueña.",
      createdAtMs: Date.now() - 35,
      createdAt: pastDate(35),
    })
  );

  // Removing primary without keeping at least 1 owner MUST fail
  await assertFails(
    storeRef(superDb).update({
      ownerEmails: [],
      memberEmails: [ADMIN_MODA_EMAIL, SELLER_MODA_EMAIL],
      currentOwnersCount: 0,
      updatedAt: pastDate(30),
    })
  );

  // Superuser removes CO_OWNER_MODA_EMAIL (current primary) while promoting OWNER_MODA_EMAIL back to primary simultaneously
  const superRemovePrimaryBatch = superDb.batch();
  superRemovePrimaryBatch.delete(storeRef(superDb).collection("members").doc("mem_co"));
  superRemovePrimaryBatch.update(storeRef(superDb), {
    ownerEmail: OWNER_MODA_EMAIL,
    ownerName: "Carla Principal",
    ownerUid: "uid-owner-moda",
    ownerEmails: [OWNER_MODA_EMAIL],
    memberEmails: [OWNER_MODA_EMAIL, ADMIN_MODA_EMAIL, SELLER_MODA_EMAIL],
    currentOwnersCount: 1,
    updatedAtMs: Date.now() - 20,
    updatedAt: pastDate(20),
  });
  superRemovePrimaryBatch.delete(superDb.collection("owner_claims").doc(emailToClaimId(CO_OWNER_MODA_EMAIL)));
  superRemovePrimaryBatch.update(codeRef(superDb), {
    ownerEmails: [OWNER_MODA_EMAIL],
    updatedAt: pastDate(20),
  });
  await assertSucceeds(superRemovePrimaryBatch.commit());
  await assertSucceeds(
    superDb.collection("platform_audit_logs").doc("audit_owner_removed").set({
      storeId: "PLATFORM",
      actorUid: "uid-super",
      actorEmail: SUPERUSER_EMAIL,
      actorRole: "SUPERUSER",
      actionType: "OWNER_REMOVED",
      targetId: storeId,
      summary: "Dueño codueno.moda@gmail.com quitado.",
      createdAtMs: Date.now() - 10,
      createdAt: pastDate(10),
    })
  );
});

test("Workstreams A/B/C/D: extended sales without costs, partial stock decrements, collections, manager-only voids, creditBalance & daily summaries", async () => {
  const storeId = "store_credit_closing";
  const ownerDb = testEnv
    .authenticatedContext("uid-owner", { email: OWNER_MODA_EMAIL, email_verified: true })
    .firestore();
  const sellerDb = testEnv
    .authenticatedContext("uid-s1", { email: SELLER_MODA_EMAIL, email_verified: true })
    .firestore();
  const seller2Db = testEnv
    .authenticatedContext("uid-s2", { email: SELLER_MODA_2_EMAIL, email_verified: true })
    .firestore();

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set(
      buildStoreDoc({
        sellerEmails: [SELLER_MODA_EMAIL, SELLER_MODA_2_EMAIL],
        memberEmails: [OWNER_MODA_EMAIL, ADMIN_MODA_EMAIL, SELLER_MODA_EMAIL, SELLER_MODA_2_EMAIL],
        currentSellersCount: 2,
      })
    );
    await db.collection("stores").doc(storeId).collection("products").doc("prod_1").set(
      buildProductDoc(storeId, { stock: 2, inStock: true })
    );
    await db.collection("stores").doc(storeId).collection("clients").doc("cli_s1").set(
      buildClientDoc(storeId, {
        createdBy: "uid-s1",
        vendedorId: "uid-s1",
        sellerId: "mem_s1",
        sellerEmail: SELLER_MODA_EMAIL,
        creditBalance: 0,
      })
    );
  });

  const now = pastDate(500);
  const nowMs = Date.now() - 500;
  const dayKey = "20261209";

  // 1) Sale containing unitCost or costo inside doc or lineItems MUST FAIL
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("sales").doc("sale_leak_cost").set({
      storeId,
      sellerId: "mem_s1",
      sellerEmail: SELLER_MODA_EMAIL,
      sellerName: "Camila",
      itemsSummary: "1x Campera",
      lineItems: [{ productId: "prod_1", productName: "Campera", quantity: 1, unitPrice: 45000, subtotal: 45000, unitCost: 20000 }],
      totalAmount: 45000,
      paymentMethodRaw: "EFECTIVO",
      paymentStatusRaw: "PAGADA",
      amountPaid: 45000,
      balancePending: 0,
      clientId: "",
      clientName: "",
      clientPhone: "",
      sellerProfitEarned: 4500,
      createdAtMs: nowMs,
      updatedAtMs: nowMs,
      createdAt: now,
      updatedAt: now,
    })
  );

  // 2) Seller completes partial/credit sale batch atomically:
  //    decrement stock (2 -> 0 without inStock), create sale, increment client.creditBalance (+30000), upsert daily/{dayKey}
  const saleBatch = sellerDb.batch();
  const prodRef = sellerDb.collection("stores").doc(storeId).collection("products").doc("prod_1");
  const saleRef = sellerDb.collection("stores").doc(storeId).collection("sales").doc("sale_parcial_1");
  const clientRef = sellerDb.collection("stores").doc(storeId).collection("clients").doc("cli_s1");
  const dailyRef = sellerDb.collection("stores").doc(storeId).collection("daily").doc(dayKey);

  saleBatch.update(prodRef, { stock: 0, updatedAtMs: nowMs, updatedAt: now });
  saleBatch.update(clientRef, { creditBalance: 30000, lastOrderAtMs: nowMs, updatedAtMs: nowMs, updatedAt: now });
  saleBatch.set(dailyRef, {
    storeId,
    dayKey,
    salesCount: 1,
    totalSold: 45000,
    totalCollected: 15000,
    totalCreditCreated: 30000,
    updatedAtMs: nowMs,
    updatedAt: now,
  }, { merge: true });
  saleBatch.set(saleRef, {
    storeId,
    sellerId: "mem_s1",
    sellerEmail: SELLER_MODA_EMAIL,
    sellerName: "Camila",
    itemsSummary: "1x Campera",
    lineItems: [{ productId: "prod_1", productName: "Campera", quantity: 1, unitPrice: 45000, subtotal: 45000 }],
    totalAmount: 45000,
    paymentMethodRaw: "TRANSFERENCIA",
    paymentStatusRaw: "PARCIAL",
    amountPaid: 15000,
    balancePending: 30000,
    clientId: "cli_s1",
    clientName: "Lucía Fernández",
    clientPhone: "+5491133334444",
    sellerProfitEarned: 4500,
    createdAtMs: nowMs,
    updatedAtMs: nowMs,
    createdAt: now,
    updatedAt: now,
  });
  await assertSucceeds(saleBatch.commit());

  // Negative stock increment MUST FAIL
  await assertFails(
    ownerDb.collection("stores").doc(storeId).collection("products").doc("prod_1").update({
      stock: -1,
      updatedAtMs: nowMs,
      updatedAt: now,
    })
  );

  // 3) Seller CANNOT read stores/{storeId}/daily; Owner CAN read daily
  await assertFails(sellerDb.collection("stores").doc(storeId).collection("daily").doc(dayKey).get());
  await assertFails(sellerDb.collection("stores").doc(storeId).collection("daily").get());
  await assertSucceeds(ownerDb.collection("stores").doc(storeId).collection("daily").doc(dayKey).get());

  // 4) Seller records collection PAYMENT in sales/sale_parcial_1/payments and updates sale & client
  const collectNow = pastDate(250);
  const collectNowMs = Date.now() - 250;
  const payRef = saleRef.collection("payments").doc("pay_01");
  const collectBatch = sellerDb.batch();
  collectBatch.set(payRef, {
    storeId,
    saleId: "sale_parcial_1",
    clientId: "cli_s1",
    saleSellerEmail: SELLER_MODA_EMAIL,
    entryType: "PAYMENT",
    amount: 10000,
    paymentMethodRaw: "EFECTIVO",
    note: "Segundo abono",
    voidedPaymentId: "",
    recordedByUid: "uid-s1",
    recordedByEmail: SELLER_MODA_EMAIL,
    recordedByName: "Camila",
    createdAtMs: collectNowMs,
    createdAt: collectNow,
  });
  collectBatch.update(saleRef, {
    amountPaid: 25000,
    balancePending: 20000,
    paymentStatusRaw: "PARCIAL",
    updatedAtMs: collectNowMs,
    updatedAt: collectNow,
  });
  collectBatch.update(clientRef, {
    creditBalance: 20000,
    updatedAtMs: collectNowMs,
    updatedAt: collectNow,
  });
  await assertSucceeds(collectBatch.commit());

  // Seller 1 CAN list own payments (scoped by saleSellerEmail == authEmail()); Seller 2 CANNOT
  await assertSucceeds(
    sellerDb.collection("stores").doc(storeId).collection("sales").doc("sale_parcial_1").collection("payments")
      .where("saleSellerEmail", "==", SELLER_MODA_EMAIL)
      .get()
  );
  await assertFails(
    seller2Db.collection("stores").doc(storeId).collection("sales").doc("sale_parcial_1").collection("payments")
      .where("saleSellerEmail", "==", SELLER_MODA_EMAIL)
      .get()
  );

  // 4b) Seller 1 & Owner can attach client metadata/phone on Seller 1's sale; Seller 2 cannot and totalAmount stays immutable
  await assertSucceeds(
    sellerDb.collection("stores").doc(storeId).collection("sales").doc("sale_parcial_1").update({
      clientId: "cli_s1",
      clientName: "Lucía Fernández",
      clientPhone: "+5491144445555",
      updatedAtMs: collectNowMs,
      updatedAt: collectNow,
    })
  );
  await assertFails(
    seller2Db.collection("stores").doc(storeId).collection("sales").doc("sale_parcial_1").update({
      clientId: "cli_s1",
      clientName: "Intruso",
      clientPhone: "+5491100001111",
      updatedAtMs: collectNowMs,
      updatedAt: collectNow,
    })
  );
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("sales").doc("sale_parcial_1").update({
      clientId: "cli_s1",
      totalAmount: 1,
      updatedAtMs: collectNowMs,
      updatedAt: collectNow,
    })
  );

  // 5) Seller CANNOT create VOID entry on payments (strictly OWNER/ADMIN/SUPERUSER only)
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("sales").doc("sale_parcial_1").collection("payments").doc("void_attempt").set({
      storeId,
      saleId: "sale_parcial_1",
      clientId: "cli_s1",
      saleSellerEmail: SELLER_MODA_EMAIL,
      entryType: "VOID",
      amount: 10000,
      paymentMethodRaw: "EFECTIVO",
      note: "Intento de vendedor",
      voidedPaymentId: "pay_01",
      recordedByUid: "uid-s1",
      recordedByEmail: SELLER_MODA_EMAIL,
      recordedByName: "Camila",
      createdAtMs: collectNowMs,
      createdAt: collectNow,
    })
  );

  // 6) Payments are append-only: neither Seller nor Owner can update or delete an existing payment directly
  await assertFails(
    ownerDb.collection("stores").doc(storeId).collection("sales").doc("sale_parcial_1").collection("payments").doc("pay_01").update({
      amount: 5000,
    })
  );

  // 7) Owner CAN create compensating VOID record and restore sale & client balance
  const voidNow = pastDate(100);
  const voidNowMs = Date.now() - 100;
  const voidBatch = ownerDb.batch();
  const ownerSaleRef = ownerDb.collection("stores").doc(storeId).collection("sales").doc("sale_parcial_1");
  const ownerClientRef = ownerDb.collection("stores").doc(storeId).collection("clients").doc("cli_s1");
  voidBatch.set(ownerSaleRef.collection("payments").doc("void_01"), {
    storeId,
    saleId: "sale_parcial_1",
    clientId: "cli_s1",
    saleSellerEmail: SELLER_MODA_EMAIL,
    entryType: "VOID",
    amount: 10000,
    paymentMethodRaw: "EFECTIVO",
    note: "Error de carga",
    voidedPaymentId: "pay_01",
    recordedByUid: "uid-owner",
    recordedByEmail: OWNER_MODA_EMAIL,
    recordedByName: "Carla Dueña",
    createdAtMs: voidNowMs,
    createdAt: voidNow,
  });
  voidBatch.update(ownerSaleRef, {
    amountPaid: 15000,
    balancePending: 30000,
    paymentStatusRaw: "PARCIAL",
    updatedAtMs: voidNowMs,
    updatedAt: voidNow,
  });
  voidBatch.update(ownerClientRef, {
    creditBalance: 30000,
    updatedAtMs: voidNowMs,
    updatedAt: voidNow,
  });
  await assertSucceeds(voidBatch.commit());
});

// ==================== WORKSTREAM B & C: OFERTAS Y CÓDIGOS DE DESCUENTO ====================

function buildDiscountCodeDoc(storeId, overrides = {}) {
  const now = pastDate(1500);
  return {
    storeId,
    typeRaw: "PERCENT",
    value: 15,
    active: true,
    startsAtMs: 0,
    endsAtMs: futureMs(10),
    maxUses: 2,
    usedCount: 0,
    minPurchase: 10000,
    scopeRaw: "ALL",
    productIds: [],
    allowStacking: false,
    createdAtMs: Date.now() - 1500,
    updatedAtMs: Date.now() - 1500,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

test("Product offers: owner & admin create/partial-update/clear; seller blocked; public_catalog forbids unitCost", async () => {
  const storeId = "store_offers";
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set(buildStoreDoc());
    await db.collection("stores").doc(storeId).collection("products").doc("prod_base").set(
      buildProductDoc(storeId)
    );
  });

  const ownerDb = testEnv.authenticatedContext("uid-owner-moda", {
    email: OWNER_MODA_EMAIL,
    email_verified: true,
  }).firestore();
  const adminDb = testEnv.authenticatedContext("uid-admin-moda", {
    email: ADMIN_MODA_EMAIL,
    email_verified: true,
  }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-seller-moda", {
    email: SELLER_MODA_EMAIL,
    email_verified: true,
  }).firestore();

  const prodRefOwner = ownerDb.collection("stores").doc(storeId).collection("products");

  // 1) Owner can create product with valid PERCENT offer; invalid offer (>=100%) or >= salePrice fails
  await assertSucceeds(
    prodRefOwner.doc("prod_pct").set(
      buildProductDoc(storeId, {
        offer: { type: "PERCENT", value: 20, endsAtMs: futureMs(5), label: "VERANO" },
      })
    )
  );
  await assertFails(
    prodRefOwner.doc("prod_bad_pct").set(
      buildProductDoc(storeId, {
        offer: { type: "PERCENT", value: 100, endsAtMs: 0, label: "INVALID" },
      })
    )
  );
  await assertFails(
    prodRefOwner.doc("prod_bad_promo").set(
      buildProductDoc(storeId, {
        salePrice: 45000,
        offer: { type: "PROMO_PRICE", value: 45000, endsAtMs: 0, label: "INVALID" },
      })
    )
  );

  // 2) Admin can partially update offer and clear it; Seller is denied offer update
  const offerNow = pastDate(200);
  const offerNowMs = Date.now() - 200;
  await assertSucceeds(
    adminDb.collection("stores").doc(storeId).collection("products").doc("prod_base").update({
      offer: { type: "FIXED_AMOUNT", value: 5000, endsAtMs: futureMs(3), label: "LIQUIDACIÓN" },
      updatedAtMs: offerNowMs,
      updatedAt: offerNow,
    })
  );
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("products").doc("prod_base").update({
      offer: { type: "PERCENT", value: 10, endsAtMs: 0, label: "HACK" },
      updatedAtMs: offerNowMs,
      updatedAt: offerNow,
    })
  );
  // Owner can remove offer using FieldValue.delete()
  const path = require("path");
  const rutDir = path.dirname(require.resolve("@firebase/rules-unit-testing"));
  const firebaseCompatMod = require(require.resolve("firebase/compat/app", { paths: [rutDir] }));
  const firebaseCompat = firebaseCompatMod.default || firebaseCompatMod;
  require(require.resolve("firebase/compat/firestore", { paths: [rutDir] }));
  const FieldValue = firebaseCompat.firestore.FieldValue;
  await assertSucceeds(
    ownerDb.collection("stores").doc(storeId).collection("products").doc("prod_base").update({
      offer: FieldValue.delete(),
      updatedAtMs: Date.now() - 100,
      updatedAt: pastDate(100),
    })
  );

  // 3) Seller atomic stock decrement still succeeds
  await assertSucceeds(
    sellerDb.collection("stores").doc(storeId).collection("products").doc("prod_base").update({
      stock: 7,
      inStock: true,
      updatedAtMs: Date.now() - 50,
      updatedAt: pastDate(50),
    })
  );

  // 4) public_catalog accepts offer metadata without unitCost and rejects unitCost
  const pubRef = ownerDb.collection("public_catalog").doc(storeId);
  await assertSucceeds(
    pubRef.set({
      storeId,
      storeCode: "MS4K9R",
      name: "Moda Sur",
      active: true,
      publicCatalogEnabled: true,
      expiresAtMs: futureMs(30),
      publicSellers: {},
      ownerWhatsapp: "5491144445566",
      items: [
        {
          id: "prod_pct",
          name: "Campera Urbana",
          salePrice: 36000,
          originalPrice: 45000,
          offerLabel: "VERANO",
          offerEndsAtMs: futureMs(5),
          stock: 8,
          availabilityStatus: "DISPONIBLE",
        },
      ],
      updatedAtMs: Date.now() - 100,
      updatedAt: pastDate(100),
    })
  );
  await assertFails(
    pubRef.set({
      storeId,
      storeCode: "MS4K9R",
      name: "Moda Sur",
      active: true,
      publicCatalogEnabled: true,
      expiresAtMs: futureMs(30),
      publicSellers: {},
      ownerWhatsapp: "5491144445566",
      items: [
        {
          id: "prod_pct",
          name: "Campera Urbana",
          salePrice: 36000,
          originalPrice: 45000,
          unitCost: 26000,
          stock: 8,
          availabilityStatus: "DISPONIBLE",
        },
      ],
      updatedAtMs: Date.now() - 100,
      updatedAt: pastDate(100),
    })
  );
});

test("Discount codes: manager CRUD + seller atomic checkout increment + paused/expired/limit guards", async () => {
  const storeId = "store_discounts";
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set(buildStoreDoc());
    await db.collection("stores").doc(storeId).collection("products").doc("prod_1").set(
      buildProductDoc(storeId, { stock: 10, salePrice: 20000 })
    );
  });

  const ownerDb = testEnv.authenticatedContext("uid-owner-moda", {
    email: OWNER_MODA_EMAIL,
    email_verified: true,
  }).firestore();
  const adminDb = testEnv.authenticatedContext("uid-admin-moda", {
    email: ADMIN_MODA_EMAIL,
    email_verified: true,
  }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-seller-moda", {
    email: SELLER_MODA_EMAIL,
    email_verified: true,
  }).firestore();

  // 1) Invalid code ID format rejected; valid 4..12 alphanumeric succeeds for Owner & Admin, denied for Seller
  await assertFails(
    ownerDb.collection("stores").doc(storeId).collection("discount_codes").doc("AB1").set(
      buildDiscountCodeDoc(storeId)
    )
  );
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("discount_codes").doc("VERANO15").set(
      buildDiscountCodeDoc(storeId)
    )
  );
  await assertSucceeds(
    ownerDb.collection("stores").doc(storeId).collection("discount_codes").doc("VERANO15").set(
      buildDiscountCodeDoc(storeId, { maxUses: 1 })
    )
  );
  await assertSucceeds(
    adminDb.collection("stores").doc(storeId).collection("discount_codes").doc("FIJO2000").set(
      buildDiscountCodeDoc(storeId, { typeRaw: "FIXED", value: 2000, maxUses: 5 })
    )
  );

  // 2) Seller can read/list active codes
  await assertSucceeds(
    sellerDb.collection("stores").doc(storeId).collection("discount_codes").get()
  );

  // 3) Seller cannot update discount value or toggle active, nor skip usedCount increment
  const badNow = pastDate(200);
  const badNowMs = Date.now() - 200;
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("discount_codes").doc("VERANO15").update({
      active: false,
      updatedAtMs: badNowMs,
      updatedAt: badNow,
    })
  );
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("discount_codes").doc("VERANO15").update({
      usedCount: 2,
      updatedAtMs: badNowMs,
      updatedAt: badNow,
    })
  );

  // 4) Seller atomic sale batch with discountCode increments usedCount (0 -> 1) and writes sale
  const saleNow = pastDate(150);
  const saleNowMs = Date.now() - 150;
  const dayKey = "20261210";
  const batch = sellerDb.batch();
  batch.update(sellerDb.collection("stores").doc(storeId).collection("products").doc("prod_1"), {
    stock: 9,
    inStock: true,
    updatedAtMs: saleNowMs,
    updatedAt: saleNow,
  });
  batch.set(sellerDb.collection("stores").doc(storeId).collection("sales").doc("sale_dc_1"), {
    storeId,
    sellerId: "mem_seller_1",
    sellerEmail: SELLER_MODA_EMAIL,
    sellerName: "Camila Vendedora",
    itemsSummary: "1 x Campera Urbana",
    lineItems: [
      {
        productId: "prod_1",
        productName: "Campera Urbana",
        quantity: 1,
        unitPrice: 20000,
        subtotal: 20000,
      },
    ],
    totalAmount: 17000,
    paymentMethodRaw: "EFECTIVO",
    paymentStatusRaw: "PAGADA",
    amountPaid: 17000,
    balancePending: 0,
    clientId: "",
    clientName: "",
    clientPhone: "",
    discountCode: "VERANO15",
    discountAmount: 3000,
    sellerProfitEarned: 3825,
    createdAtMs: saleNowMs,
    updatedAtMs: saleNowMs,
    createdAt: saleNow,
    updatedAt: saleNow,
  });
  batch.set(sellerDb.collection("stores").doc(storeId).collection("daily").doc(dayKey), {
    storeId,
    dayKey,
    salesCount: 1,
    totalSold: 17000,
    totalCollected: 17000,
    totalCreditCreated: 0,
    collectionsRecovered: 0,
    updatedAtMs: saleNowMs,
    updatedAt: saleNow,
  });
  batch.update(sellerDb.collection("stores").doc(storeId).collection("discount_codes").doc("VERANO15"), {
    usedCount: 1,
    updatedAtMs: saleNowMs,
    updatedAt: saleNow,
  });
  await assertSucceeds(batch.commit());

  // 5) maxUses reached (1 / 1) blocks second redemption
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("discount_codes").doc("VERANO15").update({
      usedCount: 2,
      updatedAtMs: Date.now() - 100,
      updatedAt: pastDate(100),
    })
  );

  // 6) Admin pauses FIJO2000 -> Seller redemption fails while paused
  await assertSucceeds(
    adminDb.collection("stores").doc(storeId).collection("discount_codes").doc("FIJO2000").update({
      active: false,
      updatedAtMs: Date.now() - 80,
      updatedAt: pastDate(80),
    })
  );
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("discount_codes").doc("FIJO2000").update({
      usedCount: 1,
      updatedAtMs: Date.now() - 60,
      updatedAt: pastDate(60),
    })
  );

  // 7) Expired code also blocks redemption, and sale with unitCost fails
  await assertSucceeds(
    ownerDb.collection("stores").doc(storeId).collection("discount_codes").doc("VENCIDO9").set(
      buildDiscountCodeDoc(storeId, {
        startsAtMs: Date.now() - 200_000,
        endsAtMs: Date.now() - 60_000,
      })
    )
  );
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("discount_codes").doc("VENCIDO9").update({
      usedCount: 1,
      updatedAtMs: Date.now() - 40,
      updatedAt: pastDate(40),
    })
  );
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("sales").doc("sale_leak").set({
      storeId,
      sellerId: "mem_seller_1",
      sellerEmail: SELLER_MODA_EMAIL,
      sellerName: "Camila Vendedora",
      itemsSummary: "1 x Campera",
      totalAmount: 17000,
      discountCode: "VERANO15",
      discountAmount: 3000,
      unitCost: 10000,
      sellerProfitEarned: 3825,
      createdAtMs: saleNowMs,
      createdAt: saleNow,
      updatedAt: saleNow,
    })
  );

  // 8) Seller cannot delete discount code; Owner must soft-delete before permanent delete
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("discount_codes").doc("VERANO15").delete()
  );
  await assertFails(
    ownerDb.collection("stores").doc(storeId).collection("discount_codes").doc("VERANO15").delete()
  );
  await assertSucceeds(
    ownerDb.collection("stores").doc(storeId).collection("discount_codes").doc("VERANO15").update({
      deleted: true,
      deletedAtMs: Date.now(),
      deletedBy: OWNER_MODA_EMAIL,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(50),
    })
  );
  await assertSucceeds(
    ownerDb.collection("stores").doc(storeId).collection("discount_codes").doc("VERANO15").delete()
  );
});

test("Fase 1: Active member self-update of own name & primary-owner-only ownerName update", async () => {
  const storeId = "store_self_name";
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set(
      buildStoreDoc({
        ownerEmail: OWNER_MODA_EMAIL,
        ownerName: "Carla Principal",
        ownerEmails: [OWNER_MODA_EMAIL, CO_OWNER_MODA_EMAIL],
        adminEmails: [],
        sellerEmails: [SELLER_MODA_EMAIL],
        memberEmails: [OWNER_MODA_EMAIL, CO_OWNER_MODA_EMAIL, SELLER_MODA_EMAIL],
      })
    );
    await db.collection("stores").doc(storeId).collection("members").doc("mem_s1").set(
      buildMemberDoc(storeId, {
        uid: "uid-s1",
        name: "Camila (Vendedora)",
        email: SELLER_MODA_EMAIL,
        roleRaw: "SELLER",
      })
    );
  });

  const primaryOwnerDb = testEnv.authenticatedContext("uid-owner", { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const coOwnerDb = testEnv.authenticatedContext("uid-co", { email: CO_OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-s1", { email: SELLER_MODA_EMAIL, email_verified: true }).firestore();

  // Seller CAN update own clean name (2..60 chars), CANNOT include roleRaw or invalid length
  await assertSucceeds(
    sellerDb.collection("stores").doc(storeId).collection("members").doc("mem_s1").update({
      name: "Camila Gómez",
      updatedAtMs: Date.now(),
      updatedAt: pastDate(100),
    })
  );
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("members").doc("mem_s1").update({
      name: "Camila",
      roleRaw: "ADMIN",
      updatedAt: pastDate(90),
    })
  );
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("members").doc("mem_s1").update({
      name: "A",
      updatedAt: pastDate(80),
    })
  );

  // Primary owner CAN update ownerName; co-owner & seller CANNOT update ownerName via that branch
  await assertSucceeds(
    primaryOwnerDb.collection("stores").doc(storeId).update({
      ownerName: "Carla Nueva",
      updatedAtMs: Date.now(),
      updatedAt: pastDate(70),
    })
  );
  await assertFails(
    coOwnerDb.collection("stores").doc(storeId).update({
      ownerName: "CoDueño Intruso",
      updatedAtMs: Date.now(),
      updatedAt: pastDate(60),
    })
  );
  await assertFails(
    sellerDb.collection("stores").doc(storeId).update({
      ownerName: "Vendedor Intruso",
      updatedAtMs: Date.now(),
      updatedAt: pastDate(50),
    })
  );
});

test("Fase 6: Client reactivation/purchase stats rules, manager-only expenses/cashbox/sessions, and public_catalog read-only boundary", async () => {
  const storeId = "store_fase6_rules";
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set(buildStoreDoc());
    await db.collection("stores").doc(storeId).collection("clients").doc("cli_s1").set(
      buildClientDoc(storeId, {
        createdBy: "uid-s1",
        vendedorId: "uid-s1",
        sellerId: "mem_seller_1",
        sellerEmail: SELLER_MODA_EMAIL,
      })
    );
    await db.collection("stores").doc(storeId).collection("clients").doc("cli_s2").set(
      buildClientDoc(storeId, {
        createdBy: "uid-s2",
        vendedorId: "uid-s2",
        sellerId: "mem_seller_2",
        sellerEmail: SELLER_MODA_2_EMAIL,
        name: "Cliente Otro Vendedor",
      })
    );
    await db.collection("public_catalog").doc(storeId).set({
      storeId,
      storeCode: "MS4K9R",
      name: "Moda Sur",
      active: true,
      publicCatalogEnabled: true,
      expiresAtMs: futureMs(10),
      ownerWhatsapp: "5491144445566",
      publicSellers: {},
      items: [],
      updatedAtMs: Date.now() - 1000,
      updatedAt: pastDate(1000),
    });
  });

  const visitorDb = testEnv.unauthenticatedContext().firestore();
  const ownerDb = testEnv.authenticatedContext("uid-owner", { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext("uid-admin", { email: ADMIN_MODA_EMAIL, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-s1", { email: SELLER_MODA_EMAIL, email_verified: true }).firestore();

  // 1) Public catalog: unauthenticated read allowed, unauthenticated write denied
  await assertSucceeds(visitorDb.collection("public_catalog").doc(storeId).get());
  await assertFails(
    visitorDb.collection("public_catalog").doc(storeId).update({
      name: "Hack Publico",
      updatedAtMs: Date.now(),
      updatedAt: pastDate(100),
    })
  );

  // 2) Client reactivation mark-contacted & purchase stats: Seller allowed ONLY on own client, Manager allowed on any
  await assertSucceeds(
    sellerDb.collection("stores").doc(storeId).collection("clients").doc("cli_s1").update({
      lastContactedAtMs: Date.now() - 100,
      updatedAtMs: Date.now() - 100,
      updatedAt: pastDate(100),
    })
  );
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("clients").doc("cli_s2").update({
      lastContactedAtMs: Date.now() - 100,
      updatedAtMs: Date.now() - 100,
      updatedAt: pastDate(100),
    })
  );
  await assertSucceeds(
    adminDb.collection("stores").doc(storeId).collection("clients").doc("cli_s2").update({
      lastPurchaseAtMs: Date.now() - 100,
      purchaseCount: 2,
      totalSpent: 90000,
      lastProductName: "Campera Urbana",
      lastOrderAtMs: Date.now() - 100,
      updatedAtMs: Date.now() - 100,
      updatedAt: pastDate(100),
    })
  );

  // 3) Expenses: Seller completely denied read & write; Owner & Admin allowed to create, update, read, delete
  const expRefOwner = ownerDb.collection("stores").doc(storeId).collection("expenses").doc("exp_1");
  const expPayload = {
    storeId,
    amount: 25000,
    categoryRaw: "ALQUILER",
    paymentMethodRaw: "EFECTIVO",
    expenseDateMs: Date.now() - 1000,
    note: "Alquiler local abril",
    recordedByUid: "uid-owner",
    recordedByEmail: OWNER_MODA_EMAIL,
    recordedByName: "Carla Dueña",
    createdAtMs: Date.now() - 1000,
    updatedAtMs: Date.now() - 1000,
    createdAt: pastDate(1000),
    updatedAt: pastDate(1000),
  };
  await assertSucceeds(expRefOwner.set(expPayload));
  await assertSucceeds(
    adminDb.collection("stores").doc(storeId).collection("expenses").doc("exp_1").update({
      amount: 26500,
      categoryRaw: "ALQUILER",
      paymentMethodRaw: "EFECTIVO",
      expenseDateMs: Date.now() - 900,
      note: "Alquiler ajustado",
      updatedAtMs: Date.now() - 500,
      updatedAt: pastDate(500),
    })
  );
  await assertSucceeds(adminDb.collection("stores").doc(storeId).collection("expenses").get());
  await assertFails(sellerDb.collection("stores").doc(storeId).collection("expenses").get());
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("expenses").doc("exp_seller").set({
      ...expPayload,
      recordedByUid: "uid-s1",
      recordedByEmail: SELLER_MODA_EMAIL,
      recordedByName: "Camila",
    })
  );
  await assertFails(
    ownerDb.collection("stores").doc(storeId).collection("expenses").doc("exp_bad").set({
      ...expPayload,
      amount: 0,
    })
  );
  await assertFails(ownerDb.collection("stores").doc(storeId).collection("expenses").doc("exp_1").delete());
  await assertSucceeds(
    ownerDb.collection("stores").doc(storeId).collection("expenses").doc("exp_1").update({
      deleted: true,
      deletedAtMs: Date.now(),
      deletedBy: OWNER_MODA_EMAIL,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(50),
    })
  );
  await assertSucceeds(ownerDb.collection("stores").doc(storeId).collection("expenses").doc("exp_1").delete());

  // 4) Cash sessions: Owner opens, Admin adds movement & closes; Seller denied; closed session immutable
  const sessRef = ownerDb.collection("stores").doc(storeId).collection("cash_sessions").doc("cash_1");
  await assertSucceeds(
    sessRef.set({
      storeId,
      statusRaw: "OPEN",
      openingCash: 10000,
      closingCountedCash: 0,
      expectedCashAtClose: 0,
      cashDifference: 0,
      discrepancyNote: "",
      openedByUid: "uid-owner",
      openedByEmail: OWNER_MODA_EMAIL,
      openedByName: "Carla Dueña",
      closedByUid: "",
      closedByEmail: "",
      closedByName: "",
      openedAtMs: Date.now() - 2000,
      closedAtMs: 0,
      updatedAtMs: Date.now() - 2000,
      createdAt: pastDate(2000),
      updatedAt: pastDate(2000),
    })
  );

  const movPayload = {
    storeId,
    sessionId: "cash_1",
    typeRaw: "RETIRO",
    amount: 2000,
    note: "Viáticos flete",
    recordedByUid: "uid-admin",
    recordedByEmail: ADMIN_MODA_EMAIL,
    recordedByName: "Ana Admin",
    createdAtMs: Date.now() - 1000,
    createdAt: pastDate(1000),
  };
  await assertSucceeds(adminDb.collection("stores").doc(storeId).collection("cash_movements").doc("mov_1").set(movPayload));
  await assertFails(adminDb.collection("stores").doc(storeId).collection("cash_movements").doc("mov_1").update({ note: "Alterado" }));
  await assertFails(sellerDb.collection("stores").doc(storeId).collection("cash_movements").get());
  await assertFails(sellerDb.collection("stores").doc(storeId).collection("cash_sessions").get());
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("cash_movements").doc("mov_s1").set({
      ...movPayload,
      recordedByUid: "uid-s1",
      recordedByEmail: SELLER_MODA_EMAIL,
    })
  );

  await assertSucceeds(
    adminDb.collection("stores").doc(storeId).collection("cash_sessions").doc("cash_1").update({
      statusRaw: "CLOSED",
      closingCountedCash: 8000,
      expectedCashAtClose: 8000,
      cashDifference: 0,
      discrepancyNote: "Caja exacta",
      closedByUid: "uid-admin",
      closedByEmail: ADMIN_MODA_EMAIL,
      closedByName: "Ana Admin",
      closedAtMs: Date.now() - 200,
      updatedAtMs: Date.now() - 200,
      updatedAt: pastDate(200),
    })
  );
  await assertFails(
    ownerDb.collection("stores").doc(storeId).collection("cash_sessions").doc("cash_1").update({
      closingCountedCash: 9000,
      updatedAtMs: Date.now() - 50,
      updatedAt: pastDate(50),
    })
  );
});

test("Part G & H: Manager-only cleanup of pre_orders/sales/payments, stock return, client stats adjustment, platform audit log, and kazitaBrandHidden", async () => {
  const storeId = "store_cleanup_g";
  const otherStoreId = "store_other_g";
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set(buildStoreDoc({ kazitaBrandHidden: false }));
    await db.collection("stores").doc(otherStoreId).set(
      buildStoreDoc({
        name: "Otra Tienda",
        storeCode: "OTR888",
        ownerEmail: CO_OWNER_MODA_EMAIL,
        ownerEmails: [CO_OWNER_MODA_EMAIL],
        adminEmails: [],
        sellerEmails: [],
        memberEmails: [CO_OWNER_MODA_EMAIL],
        currentAdminsCount: 0,
        currentSellersCount: 0,
      })
    );
    await db.collection("stores").doc(storeId).collection("products").doc("prod_1").set(
      buildProductDoc(storeId, { stock: 4, inStock: true, visible: true })
    );
    await db.collection("stores").doc(storeId).collection("clients").doc("cli_1").set(
      buildClientDoc(storeId, {
        creditBalance: 15000,
        purchaseCount: 3,
        totalSpent: 90000,
      })
    );
    await db.collection("stores").doc(storeId).collection("pre_orders").doc("po_clean_1").set(
      buildPreOrderDoc(storeId, { statusRaw: "PENDIENTE_SENA", depositAmount: 5000 })
    );
    await db.collection("stores").doc(storeId).collection("sales").doc("sale_clean_1").set({
      storeId,
      sellerId: "mem_seller_1",
      sellerEmail: SELLER_MODA_EMAIL,
      sellerName: "Camila",
      itemsSummary: "2 x Campera Urbana",
      totalAmount: 45000,
      paymentMethodRaw: "EFECTIVO",
      paymentStatusRaw: "PARCIAL",
      amountPaid: 30000,
      balancePending: 15000,
      clientId: "cli_1",
      clientName: "Lucía Fernández",
      clientPhone: "+5491133334444",
      sellerProfitEarned: 4500,
      createdAtMs: Date.now() - 2000,
      updatedAtMs: Date.now() - 2000,
      createdAt: pastDate(2000),
      updatedAt: pastDate(2000),
    });
    await db.collection("stores").doc(storeId).collection("sales").doc("sale_clean_1").collection("payments").doc("pay_1").set({
      storeId,
      saleId: "sale_clean_1",
      clientId: "cli_1",
      saleSellerEmail: SELLER_MODA_EMAIL,
      entryType: "PAYMENT",
      amount: 30000,
      paymentMethodRaw: "EFECTIVO",
      note: "Seña inicial",
      voidedPaymentId: "",
      recordedByUid: "uid-owner",
      recordedByEmail: OWNER_MODA_EMAIL,
      recordedByName: "Carla Dueña",
      createdAtMs: Date.now() - 1800,
      createdAt: pastDate(1800),
    });
  });

  const superDb = testEnv.authenticatedContext("uid-super", { email: SUPERUSER_EMAIL, email_verified: true }).firestore();
  const ownerDb = testEnv.authenticatedContext("uid-owner", { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext("uid-admin", { email: ADMIN_MODA_EMAIL, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-s1", { email: SELLER_MODA_EMAIL, email_verified: true }).firestore();
  const otherOwnerDb = testEnv.authenticatedContext("uid-other-owner", { email: CO_OWNER_MODA_EMAIL, email_verified: true }).firestore();

  // 1) Seller & cross-store manager are DENIED deleting pre_orders, sales, payments, incrementing stock, or logging cleanup
  await assertFails(sellerDb.collection("stores").doc(storeId).collection("pre_orders").doc("po_clean_1").delete());
  await assertFails(sellerDb.collection("stores").doc(storeId).collection("sales").doc("sale_clean_1").delete());
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("sales").doc("sale_clean_1").collection("payments").doc("pay_1").delete()
  );
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("products").doc("prod_1").update({
      stock: 6,
      inStock: true,
      updatedAtMs: Date.now() - 100,
      updatedAt: pastDate(100),
    })
  );
  await assertFails(
    sellerDb.collection("platform_audit_logs").doc("paud_seller").set({
      storeId: "PLATFORM",
      actorUid: "uid-s1",
      actorEmail: SELLER_MODA_EMAIL,
      actorRole: "SELLER",
      actionType: "CLEANUP_PENDING_ITEMS",
      targetId: storeId,
      summary: "Intento de limpieza por vendedor",
      createdAtMs: Date.now() - 100,
      createdAt: pastDate(100),
    })
  );
  await assertFails(otherOwnerDb.collection("stores").doc(storeId).collection("sales").doc("sale_clean_1").delete());
  await assertFails(
    otherOwnerDb.collection("platform_audit_logs").doc("paud_cross").set({
      storeId: "PLATFORM",
      actorUid: "uid-other-owner",
      actorEmail: CO_OWNER_MODA_EMAIL,
      actorRole: "OWNER",
      actionType: "CLEANUP_PENDING_ITEMS",
      targetId: storeId,
      summary: "Intento cruzado de otra tienda",
      createdAtMs: Date.now() - 100,
      createdAt: pastDate(100),
    })
  );

  // 2) Admin CAN soft-delete pre-order to Papelera & emit CLEANUP_PENDING_ITEMS platform audit log, but CANNOT hard-delete non-trashed doc or read platform logs
  await assertFails(adminDb.collection("stores").doc(storeId).collection("pre_orders").doc("po_clean_1").delete());
  await assertSucceeds(
    adminDb.collection("stores").doc(storeId).collection("pre_orders").doc("po_clean_1").update({
      deleted: true,
      deletedAtMs: Date.now() - 95,
      deletedBy: ADMIN_MODA_EMAIL,
      updatedAtMs: Date.now() - 95,
      updatedAt: pastDate(95),
    })
  );
  await assertSucceeds(
    adminDb.collection("platform_audit_logs").doc("paud_admin_ok").set({
      storeId: "PLATFORM",
      actorUid: "uid-admin",
      actorEmail: ADMIN_MODA_EMAIL,
      actorRole: "ADMIN",
      actionType: "CLEANUP_PENDING_ITEMS",
      targetId: storeId,
      summary: "Limpieza de pendientes: 1 encargo por admin.moda@gmail.com",
      createdAtMs: Date.now() - 90,
      createdAt: pastDate(90),
    })
  );
  await assertFails(
    adminDb.collection("platform_audit_logs").doc("paud_admin_bad").set({
      storeId: "PLATFORM",
      actorUid: "uid-admin",
      actorEmail: ADMIN_MODA_EMAIL,
      actorRole: "ADMIN",
      actionType: "STORE_DELETED",
      targetId: storeId,
      summary: "Acción no autorizada",
      createdAtMs: Date.now() - 80,
      createdAt: pastDate(80),
    })
  );
  await assertFails(adminDb.collection("platform_audit_logs").get());

  // 3) Owner CAN soft-delete sale (preserving payments subcollection), return stock (> previous), and decrement client balance/purchaseCount/totalSpent atomically
  const now = pastDate(50);
  const nowMs = Date.now() - 50;
  const cleanupBatch = ownerDb.batch();
  cleanupBatch.update(ownerDb.collection("stores").doc(storeId).collection("sales").doc("sale_clean_1"), {
    deleted: true,
    deletedAtMs: nowMs,
    deletedBy: OWNER_MODA_EMAIL,
    effectsReverted: {
      stockRestored: { prod_1: 1 },
      clientId: "cli_1",
      clientCreditSubtracted: 25000,
      clientPurchaseCountSubtracted: 1,
      clientTotalSpentSubtracted: 25000,
      summary: "Stock devuelto (+1 u.) · Saldo cliente ajustado",
    },
    effectsSummary: "Stock devuelto (+1 u.) · Saldo cliente ajustado",
    updatedAtMs: nowMs,
    updatedAt: now,
  });
  cleanupBatch.update(ownerDb.collection("stores").doc(storeId).collection("products").doc("prod_1"), {
    stock: 6,
    inStock: true,
    updatedAtMs: nowMs,
    updatedAt: now,
  });
  cleanupBatch.update(ownerDb.collection("stores").doc(storeId).collection("clients").doc("cli_1"), {
    creditBalance: 0,
    purchaseCount: 2,
    totalSpent: 45000,
    updatedAtMs: nowMs,
    updatedAt: now,
  });
  await assertSucceeds(cleanupBatch.commit());
  // Now that sale_clean_1 has deleted == true, Owner can permanently delete its payment subdoc and the sale doc
  const purgeBatch = ownerDb.batch();
  purgeBatch.delete(
    ownerDb.collection("stores").doc(storeId).collection("sales").doc("sale_clean_1").collection("payments").doc("pay_1")
  );
  purgeBatch.delete(ownerDb.collection("stores").doc(storeId).collection("sales").doc("sale_clean_1"));
  await assertSucceeds(purgeBatch.commit());

  // 4) Superuser CAN toggle kazitaBrandHidden and read platform_audit_logs; Owner CANNOT change kazitaBrandHidden
  await assertFails(
    ownerDb.collection("stores").doc(storeId).update({
      kazitaBrandHidden: true,
      updatedAtMs: Date.now() - 30,
      updatedAt: pastDate(30),
    })
  );
  await assertSucceeds(
    superDb.collection("stores").doc(storeId).update({
      kazitaBrandHidden: true,
      updatedAtMs: Date.now() - 20,
      updatedAt: pastDate(20),
    })
  );
  await assertSucceeds(superDb.collection("platform_audit_logs").get());
});

test("Superuser announcement lifecycle: OWNERS_ADMINS scope, toggle active, delete, and app_config bounds", async () => {
  const superDb = testEnv.authenticatedContext("uid-super", { email: SUPERUSER_EMAIL, email_verified: true }).firestore();
  const ownerDb = testEnv.authenticatedContext("uid-owner", { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-seller", { email: SELLER_MODA_EMAIL, email_verified: true }).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  const annRef = superDb.collection("app_announcements").doc("ann_1734000000000");
  const payload = {
    active: true,
    levelRaw: "RECOMENDADA",
    targetScope: "OWNERS_ADMINS",
    targetStoreId: "",
    recommendedVersionName: "1.4.0",
    recommendedVersionCode: 40,
    minimumVersionName: "1.3.0",
    minimumVersionCode: 34,
    title: "Nueva versión 1.4.0",
    message: "Actualizá Kazita para sumar avisos mejorados.",
    downloadUrl: "https://elizondo17.github.io/Kazita-app/",
    publishedAtMs: Date.now() - 2000,
    createdAt: pastDate(2000),
    updatedAt: pastDate(2000),
  };

  // Unauthenticated cannot read or write announcements
  await assertFails(unauthDb.collection("app_announcements").get());
  await assertFails(unauthDb.collection("app_announcements").doc("ann_unauth").set(payload));

  // Non-superusers cannot create, update, or delete announcements
  await assertFails(ownerDb.collection("app_announcements").doc("ann_owner").set(payload));
  await assertFails(sellerDb.collection("app_announcements").doc("ann_seller").set(payload));

  // Superuser can create with OWNERS_ADMINS scope; invalid targetScope is rejected
  await assertSucceeds(annRef.set(payload));
  await assertFails(
    superDb.collection("app_announcements").doc("ann_bad_scope").set({
      ...payload,
      targetScope: "SUPERUSER_ONLY",
    })
  );

  // Superuser can toggle active & delete; owner/seller can read but NOT toggle or delete
  await assertSucceeds(ownerDb.collection("app_announcements").doc("ann_1734000000000").get());
  await assertSucceeds(sellerDb.collection("app_announcements").get());
  await assertFails(ownerDb.collection("app_announcements").doc("ann_1734000000000").update({ active: false, updatedAt: pastDate(500) }));
  await assertFails(ownerDb.collection("app_announcements").doc("ann_1734000000000").delete());

  await assertSucceeds(annRef.update({ active: false, updatedAt: pastDate(500) }));
  await assertSucceeds(annRef.update({ active: true, updatedAt: pastDate(300) }));
  await assertSucceeds(annRef.delete());

  // app_config/kazita readable publicly, app_config/contact readable by signed-in, writable ONLY by superuser
  await assertSucceeds(
    superDb.collection("app_config").doc("kazita").set({
      publicBaseUrl: "https://elizondo17.github.io/Kazita-app",
      updatedAtMs: Date.now() - 500,
      updatedAt: pastDate(500),
    })
  );
  await assertSucceeds(
    superDb.collection("app_config").doc("contact").set({
      superuserWhatsapp: "5491155551234",
      updatedAtMs: Date.now() - 500,
      updatedAt: pastDate(500),
    })
  );
  await assertSucceeds(unauthDb.collection("app_config").doc("kazita").get());
  await assertFails(unauthDb.collection("app_config").doc("contact").get());
  await assertSucceeds(sellerDb.collection("app_config").doc("contact").get());
  await assertFails(
    ownerDb.collection("app_config").doc("kazita").set({
      publicBaseUrl: "https://evil.example.com",
      updatedAtMs: Date.now() - 100,
      updatedAt: pastDate(100),
    })
  );
});

test("Users/{uid}: authenticated user can update own lastReadAnnouncementId without privilege escalation, and sync merge preserves access", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("stores").doc("store_moda").set(buildStoreDoc());
  });
  const sellerDb = testEnv.authenticatedContext("uid-seller", { email: SELLER_MODA_EMAIL, email_verified: true }).firestore();
  const ownerDb = testEnv.authenticatedContext("uid-owner", { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();

  const sellerRef = sellerDb.collection("users").doc("uid-seller");
  await assertSucceeds(
    sellerRef.set(
      {
        uid: "uid-seller",
        email: SELLER_MODA_EMAIL,
        storeId: "store_moda",
        roleRaw: "SELLER",
        memberId: "mem_seller",
        active: true,
        updatedAtMs: Date.now() - 1000,
        updatedAt: pastDate(1000),
      },
      { merge: true }
    )
  );

  // Own read-tracking update succeeds (mirrors KazitaFirestoreRepository.markAnnouncementReadInUserDoc)
  await assertSucceeds(
    sellerRef.update({
      lastReadAnnouncementId: "ann_1734000000000::v40::1734000000000",
      lastReadAnnouncementAtMs: Date.now() - 500,
      updatedAtMs: Date.now() - 500,
      updatedAt: pastDate(500),
    })
  );

  // Subsequent syncUserAccessDoc(..., SetOptions.merge()) still validates & succeeds
  await assertSucceeds(
    sellerRef.set(
      {
        uid: "uid-seller",
        email: SELLER_MODA_EMAIL,
        storeId: "store_moda",
        roleRaw: "SELLER",
        memberId: "mem_seller",
        active: true,
        updatedAtMs: Date.now() - 200,
        updatedAt: pastDate(200),
      },
      { merge: true }
    )
  );

  // Cannot escalate roleRaw or change storeId via partial read update
  await assertFails(
    sellerRef.update({
      lastReadAnnouncementId: "ann_2",
      lastReadAnnouncementAtMs: Date.now() - 100,
      roleRaw: "OWNER",
      updatedAtMs: Date.now() - 100,
      updatedAt: pastDate(100),
    })
  );

  // Another user cannot update seller's lastReadAnnouncementId
  await assertFails(
    ownerDb.collection("users").doc("uid-seller").update({
      lastReadAnnouncementId: "hijacked",
      lastReadAnnouncementAtMs: Date.now() - 100,
      updatedAtMs: Date.now() - 100,
      updatedAt: pastDate(100),
    })
  );
});

test("Bulk CSV/XLSX product import: OWNER/ADMIN batch create/update with importId, ADMIN preOrder guard, SELLER denied, and undo delete", async () => {
  const storeId = "store_moda";
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set(buildStoreDoc());
    await db.collection("stores").doc(storeId).collection("members").doc("m_owner").set({
      storeId,
      uid: "uid-owner",
      name: "Dueña Moda",
      email: OWNER_MODA_EMAIL,
      roleRaw: "OWNER",
      active: true,
      enabled: true,
      createdAt: pastDate(5000),
      updatedAt: pastDate(5000),
    });
    await db.collection("stores").doc(storeId).collection("members").doc("m_admin").set({
      storeId,
      uid: "uid-admin",
      name: "Admin Moda",
      email: ADMIN_MODA_EMAIL,
      roleRaw: "ADMIN",
      active: true,
      enabled: true,
      createdAt: pastDate(5000),
      updatedAt: pastDate(5000),
    });
    await db.collection("stores").doc(storeId).collection("members").doc("m_seller").set({
      storeId,
      uid: "uid-seller",
      name: "Vendedor Moda",
      email: SELLER_MODA_EMAIL,
      roleRaw: "SELLER",
      active: true,
      enabled: true,
      createdAt: pastDate(5000),
      updatedAt: pastDate(5000),
    });
  });

  const ownerDb = testEnv.authenticatedContext("uid-owner", { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext("uid-admin", { email: ADMIN_MODA_EMAIL, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-seller", { email: SELLER_MODA_EMAIL, email_verified: true }).firestore();

  // 1) SELLER is strictly denied from creating products or private/data via import
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("products").doc("prod_imp_seller").set({
      ...buildProductDoc(storeId),
      importId: "imp_test_1",
    })
  );
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("products").doc("prod_imp_seller").collection("private").doc("data").set({
      unitCost: 5000,
      updatedAtMs: Date.now() - 100,
      updatedAt: pastDate(100),
    })
  );

  // 2) OWNER can batch create products with importId + private/data unitCost
  const ownerBatch = ownerDb.batch();
  const ownerProdRef = ownerDb.collection("stores").doc(storeId).collection("products").doc("prod_imp_owner_1");
  ownerBatch.set(ownerProdRef, {
    ...buildProductDoc(storeId),
    allowPreOrderWithoutStock: true,
    importId: "imp_test_owner",
  });
  ownerBatch.set(ownerProdRef.collection("private").doc("data"), {
    unitCost: 7200,
    updatedAtMs: Date.now() - 100,
    updatedAt: pastDate(100),
  });
  await assertSucceeds(ownerBatch.commit());

  // 3) ADMIN cannot enable allowPreOrderWithoutStock on create, CAN batch import with false
  await assertFails(
    adminDb.collection("stores").doc(storeId).collection("products").doc("prod_imp_admin_bad").set({
      ...buildProductDoc(storeId),
      allowPreOrderWithoutStock: true,
      importId: "imp_test_admin",
    })
  );
  const adminBatch = adminDb.batch();
  const adminProdRef = adminDb.collection("stores").doc(storeId).collection("products").doc("prod_imp_admin_ok");
  adminBatch.set(adminProdRef, {
    ...buildProductDoc(storeId),
    allowPreOrderWithoutStock: false,
    importId: "imp_test_admin",
  });
  adminBatch.set(adminProdRef.collection("private").doc("data"), {
    unitCost: 4500,
    updatedAtMs: Date.now() - 100,
    updatedAt: pastDate(100),
  });
  await assertSucceeds(adminBatch.commit());

  // 4) Reject excessively long importId (> 80 chars)
  await assertFails(
    ownerDb.collection("stores").doc(storeId).collection("products").doc("prod_imp_long").set({
      ...buildProductDoc(storeId),
      importId: "x".repeat(81),
    })
  );

  // 5) Undo import: SELLER cannot delete; OWNER soft-deletes to Papelera first, then can purge product + private/data
  await assertFails(sellerDb.collection("stores").doc(storeId).collection("products").doc("prod_imp_owner_1").delete());
  await assertFails(ownerProdRef.collection("private").doc("data").delete());
  await assertSucceeds(
    ownerProdRef.update({
      deleted: true,
      deletedAtMs: Date.now() - 50,
      deletedBy: OWNER_MODA_EMAIL,
      updatedAtMs: Date.now() - 50,
      updatedAt: pastDate(50),
    })
  );
  const undoBatch = ownerDb.batch();
  undoBatch.delete(ownerProdRef.collection("private").doc("data"));
  undoBatch.delete(ownerProdRef);
  await assertSucceeds(undoBatch.commit());
});

test("Superuser Pro C/D/E: stats/summary telemetry & pruning, platform_store_notes, app_config/plans and message_templates", async () => {
  const path = require("path");
  const rutDir = path.dirname(require.resolve("@firebase/rules-unit-testing"));
  const firebaseCompatMod = require(require.resolve("firebase/compat/app", { paths: [rutDir] }));
  const firebaseCompat = firebaseCompatMod.default || firebaseCompatMod;
  const FieldValue = firebaseCompat.firestore.FieldValue;

  const storeId = "store_su_pro_stats";
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set(
      buildStoreDoc({
        ownerEmails: [OWNER_MODA_EMAIL],
        adminEmails: [ADMIN_MODA_EMAIL],
        sellerEmails: [SELLER_MODA_EMAIL],
        memberEmails: [OWNER_MODA_EMAIL, ADMIN_MODA_EMAIL, SELLER_MODA_EMAIL],
        currentOwnersCount: 1,
        currentAdminsCount: 1,
        currentSellersCount: 1,
      })
    );
  });

  const superDb = testEnv.authenticatedContext("uid-super", { email: SUPERUSER_EMAIL, email_verified: true }).firestore();
  const ownerDb = testEnv.authenticatedContext("uid-owner", { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext("uid-admin", { email: ADMIN_MODA_EMAIL, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-s1", { email: SELLER_MODA_EMAIL, email_verified: true }).firestore();
  const intruderDb = testEnv.authenticatedContext("uid-intruder", { email: INTRUDER_EMAIL, email_verified: true }).firestore();

  const sellerStatsRef = sellerDb.collection("stores").doc(storeId).collection("stats").doc("summary");
  const ownerStatsRef = ownerDb.collection("stores").doc(storeId).collection("stats").doc("summary");
  const adminStatsRef = adminDb.collection("stores").doc(storeId).collection("stats").doc("summary");
  const superStatsRef = superDb.collection("stores").doc(storeId).collection("stats").doc("summary");

  // 1) Seller creates stats/summary on first sale using FieldValue.increment
  await assertSucceeds(
    sellerStatsRef.set(
      {
        lastActivityAtMs: Date.now() - 100,
        lastSaleAtMs: Date.now() - 100,
        lastDayKey: "20261215",
        updatedAtMs: Date.now() - 100,
        updatedAt: pastDate(100),
        days: {
          "20261215": {
            count: FieldValue.increment(1),
            total: FieldValue.increment(25000),
          },
        },
      },
      { merge: true }
    )
  );

  // 2) Seller CANNOT read stats/summary; Owner, Admin, Superuser CAN
  await assertFails(sellerStatsRef.get());
  await assertSucceeds(ownerStatsRef.get());
  await assertSucceeds(adminStatsRef.get());
  await assertSucceeds(superStatsRef.get());

  // 3) Seller records second sale increment on same day
  await assertSucceeds(
    sellerStatsRef.set(
      {
        lastActivityAtMs: Date.now() - 50,
        lastSaleAtMs: Date.now() - 50,
        lastDayKey: "20261215",
        updatedAtMs: Date.now() - 50,
        updatedAt: pastDate(50),
        days: {
          "20261215": {
            count: FieldValue.increment(1),
            total: FieldValue.increment(10000),
          },
        },
      },
      { merge: true }
    )
  );

  // 4) Seller CANNOT decrement day count or total
  await assertFails(
    sellerStatsRef.set(
      {
        lastActivityAtMs: Date.now(),
        lastDayKey: "20261215",
        updatedAtMs: Date.now(),
        updatedAt: pastDate(10),
        days: {
          "20261215": {
            count: 1,
            total: 1000,
          },
        },
      },
      { merge: true }
    )
  );

  // 5) Seller updates ONLY their own members[uid-s1] heartbeat; touching another uid fails
  await assertSucceeds(
    sellerStatsRef.set(
      {
        lastActivityAtMs: Date.now() - 20,
        updatedAtMs: Date.now() - 20,
        updatedAt: pastDate(20),
        members: {
          "uid-s1": {
            v: 40,
            vn: "1.3.36",
            seen: Date.now() - 20,
          },
        },
      },
      { merge: true }
    )
  );
  await assertFails(
    sellerStatsRef.set(
      {
        lastActivityAtMs: Date.now() - 10,
        updatedAtMs: Date.now() - 10,
        updatedAt: pastDate(10),
        members: {
          "uid-owner": {
            v: 1,
            vn: "0.0.1",
            seen: Date.now() - 10,
          },
        },
      },
      { merge: true }
    )
  );

  // 6) Seed a >14d stale dayKey and verify OWNER/ADMIN can delete it, while SELLER CANNOT
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("stores").doc(storeId).collection("stats").doc("summary").set(
      {
        days: {
          "20261101": { count: 2, total: 5000 },
        },
      },
      { merge: true }
    );
  });
  await assertFails(
    sellerStatsRef.update({
      "days.20261101": FieldValue.delete(),
      updatedAtMs: Date.now(),
      updatedAt: pastDate(5),
    })
  );
  await assertSucceeds(
    adminStatsRef.update({
      "days.20261101": FieldValue.delete(),
      updatedAtMs: Date.now(),
      updatedAt: pastDate(5),
    })
  );

  // 7) platform_store_notes: Superuser only (read + write)
  const notePayload = {
    notes: "Cliente VIP, paga del 1 al 5.",
    contactName: "Carla Méndez",
    contactPhone: "5491155551234",
    contactEmail: OWNER_MODA_EMAIL,
    nextContactAtMs: Date.now() + 86400000,
    nextContactNote: "Llamar por renovación",
    tags: ["VIP", "Puntual"],
    updatedAtMs: Date.now() - 10,
    updatedAt: pastDate(10),
  };
  await assertFails(ownerDb.collection("platform_store_notes").doc(storeId).set(notePayload));
  await assertSucceeds(superDb.collection("platform_store_notes").doc(storeId).set(notePayload));
  await assertFails(ownerDb.collection("platform_store_notes").doc(storeId).get());
  await assertFails(sellerDb.collection("platform_store_notes").doc(storeId).get());
  await assertFails(intruderDb.collection("platform_store_notes").doc(storeId).get());
  await assertSucceeds(superDb.collection("platform_store_notes").doc(storeId).get());

  // 8) app_config/plans and app_config/message_templates: Superuser only (read + write)
  const plansPayload = {
    plans: [
      { id: "basico", name: "Básico", maxOwners: 1, maxAdmins: 1, maxSellers: 3, durationDays: 30 },
    ],
    updatedAtMs: Date.now() - 10,
    updatedAt: pastDate(10),
  };
  await assertFails(ownerDb.collection("app_config").doc("plans").set(plansPayload));
  await assertSucceeds(superDb.collection("app_config").doc("plans").set(plansPayload));
  await assertFails(ownerDb.collection("app_config").doc("plans").get());
  await assertSucceeds(superDb.collection("app_config").doc("plans").get());

  const templatesPayload = {
    welcome: "¡Hola {dueno}! Bienvenida a {tienda}",
    paymentReminder: "Hola {dueno}, renovación {tienda} {fecha} {monto}",
    expiringSoon: "Hola {dueno}, vence {fecha}",
    newVersion: "Nueva versión {enlace}",
    paymentBlocked: "Tienda pausada {fecha}",
    updatedAtMs: Date.now() - 10,
    updatedAt: pastDate(10),
  };
  await assertFails(ownerDb.collection("app_config").doc("message_templates").set(templatesPayload));
  await assertSucceeds(superDb.collection("app_config").doc("message_templates").set(templatesPayload));
  await assertFails(ownerDb.collection("app_config").doc("message_templates").get());
  await assertSucceeds(superDb.collection("app_config").doc("message_templates").get());
});

test("WhatsApp order source and sourceRef fields on sales and pre_orders pass validation when valid and reject invalid values", async () => {
  const storeId = "store_wa_rules_1";
  const ownerUid = "uid_wa_owner";
  const ownerEmail = "waowner@gmail.com";
  const sellerUid = "uid_wa_seller";
  const sellerEmail = "waseller@gmail.com";

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set(
      buildStoreDoc({
        id: storeId,
        storeCode: "WARULES",
        ownerUid,
        ownerEmail,
        ownerEmails: [ownerEmail],
        adminEmails: [],
        sellerEmails: [sellerEmail],
        memberEmails: [ownerEmail, sellerEmail],
      })
    );
    await db.collection("stores").doc(storeId).collection("members").doc("mem_owner").set(
      buildMemberDoc(storeId, {
        uid: ownerUid,
        email: ownerEmail,
        name: "Owner WA",
        roleRaw: "OWNER",
        active: true,
      })
    );
    await db.collection("stores").doc(storeId).collection("members").doc("mem_seller").set(
      buildMemberDoc(storeId, {
        uid: sellerUid,
        email: sellerEmail,
        name: "Seller WA",
        roleRaw: "SELLER",
        active: true,
      })
    );
  });

  const ownerDb = testEnv.authenticatedContext(ownerUid, { email: ownerEmail, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext(sellerUid, { email: sellerEmail, email_verified: true }).firestore();

  const validSaleBase = {
    storeId,
    sellerId: "mem_seller",
    sellerEmail,
    sellerName: "Seller WA",
    itemsSummary: "2x Gorra Verde",
    totalAmount: 16000,
    sellerProfitEarned: 1600,
    createdAtMs: Date.now() - 10,
    updatedAtMs: Date.now() - 10,
    createdAt: pastDate(10),
    updatedAt: pastDate(10),
  };

  // Valid sale with source = "WHATSAPP" and sourceRef
  await assertSucceeds(
    sellerDb.collection("stores").doc(storeId).collection("sales").doc("sale_wa_valid").set({
      ...validSaleBase,
      source: "WHATSAPP",
      sourceRef: "wa_0123456789abcdef0123456789abcdef",
    })
  );

  // Oversized source (>32) or non-string sourceRef must fail
  await assertFails(
    ownerDb.collection("stores").doc(storeId).collection("sales").doc("sale_wa_bad_source").set({
      ...validSaleBase,
      source: "X".repeat(33),
    })
  );
  await assertFails(
    ownerDb.collection("stores").doc(storeId).collection("sales").doc("sale_wa_bad_ref").set({
      ...validSaleBase,
      source: "WHATSAPP",
      sourceRef: 12345,
    })
  );

  const validPreOrderBase = {
    ...buildPreOrderDoc(storeId, {
      vendedorId: sellerUid,
      sellerId: "mem_seller",
      sellerEmail,
      sellerName: "Seller WA",
      sourceRaw: "WHATSAPP",
    }),
    createdAt: pastDate(10),
    updatedAt: pastDate(10),
  };

  // Valid pre_order with sourceRaw = "WHATSAPP", source = "WHATSAPP", and sourceRef
  await assertSucceeds(
    sellerDb.collection("stores").doc(storeId).collection("pre_orders").doc("po_wa_valid").set({
      ...validPreOrderBase,
      source: "WHATSAPP",
      sourceRef: "wa_abcdef0123456789abcdef0123456789",
    })
  );

  // Oversized sourceRef (>120) must fail
  await assertFails(
    ownerDb.collection("stores").doc(storeId).collection("pre_orders").doc("po_wa_bad_ref").set({
      ...validPreOrderBase,
      source: "WHATSAPP",
      sourceRef: "wa_" + "a".repeat(120),
    })
  );
});

test("Promotions CRUD, seller usedCount increment, combo public_catalog, and manager-only partial sale returns", async () => {
  const storeId = "store_promos_rules_1";
  const ownerUid = "uid_pr_owner";
  const ownerEmail = "prowner@gmail.com";
  const adminUid = "uid_pr_admin";
  const adminEmail = "pradmin@gmail.com";
  const sellerUid = "uid_pr_seller";
  const sellerEmail = "prseller@gmail.com";
  const intruderUid = "uid_pr_intruder";
  const intruderEmail = "printruder@gmail.com";

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set(
      buildStoreDoc({
        id: storeId,
        storeCode: "PROMOR1",
        ownerUid,
        ownerEmail,
        ownerEmails: [ownerEmail],
        adminEmails: [adminEmail],
        sellerEmails: [sellerEmail],
        memberEmails: [ownerEmail, adminEmail, sellerEmail],
      })
    );
    await db.collection("stores").doc(storeId).collection("members").doc("mem_owner").set(
      buildMemberDoc(storeId, { uid: ownerUid, email: ownerEmail, roleRaw: "OWNER", active: true })
    );
    await db.collection("stores").doc(storeId).collection("members").doc("mem_admin").set(
      buildMemberDoc(storeId, { uid: adminUid, email: adminEmail, roleRaw: "ADMIN", active: true })
    );
    await db.collection("stores").doc(storeId).collection("members").doc("mem_seller").set(
      buildMemberDoc(storeId, { uid: sellerUid, email: sellerEmail, roleRaw: "SELLER", active: true })
    );
    await db.collection("stores").doc(storeId).collection("sales").doc("sale_ret_1").set({
      storeId,
      sellerId: "mem_seller",
      sellerEmail,
      sellerName: "Seller",
      itemsSummary: "2x Gorra",
      totalAmount: 16000,
      sellerProfitEarned: 1600,
      promoDiscountAmount: 0,
      promoSummary: "",
      lineItems: [
        { productId: "p1", productName: "Gorra", quantity: 2, unitPrice: 8000, subtotal: 16000, promoId: "", promoDiscount: 0 },
      ],
      createdAtMs: Date.now() - 10,
      updatedAtMs: Date.now() - 10,
      createdAt: pastDate(10),
      updatedAt: pastDate(10),
    });
  });

  const ownerDb = testEnv.authenticatedContext(ownerUid, { email: ownerEmail, email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext(adminUid, { email: adminEmail, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext(sellerUid, { email: sellerEmail, email_verified: true }).firestore();
  const intruderDb = testEnv.authenticatedContext(intruderUid, { email: intruderEmail, email_verified: true }).firestore();

  const promoDoc = {
    storeId,
    name: "2x1 en Gorras",
    typeRaw: "BUY_X_PAY_Y",
    scopeRaw: "CATEGORY",
    productIds: [],
    category: "Gorras",
    comboItems: [],
    buyQuantity: 2,
    payQuantity: 1,
    fixedPrice: 0,
    secondUnitDiscountPercent: 50,
    active: true,
    startsAtMs: 0,
    endsAtMs: 0,
    maxUses: 5,
    usedCount: 0,
    allowDiscountCode: false,
    createdAtMs: Date.now() - 10,
    updatedAtMs: Date.now() - 10,
    createdAt: pastDate(10),
    updatedAt: pastDate(10),
  };

  // Owner & Admin can create/update/delete promotions; Seller and Intruder CANNOT create/delete
  const promoRef = ownerDb.collection("stores").doc(storeId).collection("promotions").doc("promo_2x1");
  await assertSucceeds(promoRef.set(promoDoc));
  await assertFails(sellerDb.collection("stores").doc(storeId).collection("promotions").doc("promo_s").set(promoDoc));
  await assertFails(intruderDb.collection("stores").doc(storeId).collection("promotions").doc("promo_i").set(promoDoc));
  await assertSucceeds(sellerDb.collection("stores").doc(storeId).collection("promotions").doc("promo_2x1").get());
  await assertFails(intruderDb.collection("stores").doc(storeId).collection("promotions").doc("promo_2x1").get());

  // Seller CAN increment usedCount by 1 within maxUses, CANNOT edit rule/name or exceed maxUses
  await assertSucceeds(
    sellerDb.collection("stores").doc(storeId).collection("promotions").doc("promo_2x1").update({
      usedCount: 1,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(5),
    })
  );
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("promotions").doc("promo_2x1").update({
      usedCount: 2,
      name: "Hack",
      updatedAtMs: Date.now(),
      updatedAt: pastDate(5),
    })
  );
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("promotions").doc("promo_2x1").update({
      usedCount: 6,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(5),
    })
  );
  await assertSucceeds(
    adminDb.collection("stores").doc(storeId).collection("promotions").doc("promo_2x1").update({
      active: false,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(5),
    })
  );
  await assertFails(sellerDb.collection("stores").doc(storeId).collection("promotions").doc("promo_2x1").delete());

  // Manager CAN apply partial return on sale; Seller CANNOT update sale
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("sales").doc("sale_ret_1").update({
      totalAmount: 8000,
      sellerProfitEarned: 800,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(5),
    })
  );
  await assertSucceeds(
    ownerDb.collection("stores").doc(storeId).collection("sales").doc("sale_ret_1").update({
      itemsSummary: "1x Gorra",
      totalAmount: 8000,
      sellerProfitEarned: 800,
      promoDiscountAmount: 0,
      promoSummary: "",
      lineItems: [
        { productId: "p1", productName: "Gorra", quantity: 1, unitPrice: 8000, subtotal: 8000, promoId: "", promoDiscount: 0 },
      ],
      updatedAtMs: Date.now(),
      updatedAt: pastDate(5),
    })
  );

  // Public catalog single-doc with promotions + COMBO item passes rules
  await assertSucceeds(
    ownerDb.collection("public_catalog").doc(storeId).set({
      storeId,
      storeCode: "PROMOR1",
      name: "Promo Shop",
      active: true,
      blockedReason: "",
      publicCatalogEnabled: true,
      expiresAtMs: 0,
      ownerWhatsapp: "",
      publicSellers: {},
      items: [
        {
          id: "combo_c1",
          name: "Kit Matero",
          category: "Combos",
          photoUrl: "",
          salePrice: 24000,
          stock: 3,
          availabilityStatus: "DISPONIBLE",
          visible: true,
          allowPreOrderWithoutStock: false,
          isCombo: true,
          comboPromoId: "c1",
          comboComponents: [{ productId: "p1", quantity: 1, productName: "Gorra" }],
          promoTag: "COMBO",
        },
      ],
      promotions: [
        {
          id: "promo_2x1",
          name: "2x1 en Gorras",
          typeRaw: "BUY_X_PAY_Y",
          scopeRaw: "CATEGORY",
          productIds: [],
          category: "Gorras",
          comboItems: [],
          buyQuantity: 2,
          payQuantity: 1,
          fixedPrice: 0,
          secondUnitDiscountPercent: 50,
          startsAtMs: 0,
          endsAtMs: 0,
          maxUses: 5,
          usedCount: 1,
          allowDiscountCode: false,
        },
      ],
      updatedAtMs: Date.now(),
      updatedAt: pastDate(5),
    })
  );
});

test("Returns & exchanges rules, sellersCanRegisterReturns toggle, stock increments, and commission payouts", async () => {
  const storeId = "store_returns_comm_1";
  const ownerUid = "uid_rc_owner";
  const ownerEmail = "rcowner@gmail.com";
  const sellerUid = "uid_rc_seller";
  const sellerEmail = "rcseller@gmail.com";
  const otherSellerUid = "uid_rc_seller2";
  const otherSellerEmail = "rcseller2@gmail.com";
  const intruderUid = "uid_rc_intruder";
  const intruderEmail = "rcintruder@gmail.com";

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set({
      ...buildStoreDoc({
        id: storeId,
        storeCode: "RETC1",
        ownerUid,
        ownerEmail,
        ownerEmails: [ownerEmail],
        sellerEmails: [sellerEmail, otherSellerEmail],
        memberEmails: [ownerEmail, sellerEmail, otherSellerEmail],
      }),
      sellersCanRegisterReturns: false,
      returnWindowDays: 30,
    });
    await db.collection("stores").doc(storeId).collection("members").doc("mem_owner").set(
      buildMemberDoc(storeId, { uid: ownerUid, email: ownerEmail, roleRaw: "OWNER", active: true })
    );
    await db.collection("stores").doc(storeId).collection("members").doc("mem_seller").set(
      buildMemberDoc(storeId, { uid: sellerUid, email: sellerEmail, roleRaw: "SELLER", active: true })
    );
    await db.collection("stores").doc(storeId).collection("members").doc("mem_seller2").set(
      buildMemberDoc(storeId, { uid: otherSellerUid, email: otherSellerEmail, roleRaw: "SELLER", active: true })
    );
    await db.collection("stores").doc(storeId).collection("products").doc("prod_rc_1").set({
      storeId,
      name: "Buzo Classic",
      category: "Ropa",
      salePrice: 12000,
      stock: 5,
      inStock: true,
      visible: true,
      active: true,
      allowPreOrderWithoutStock: false,
      createdAtMs: Date.now() - 10,
      updatedAtMs: Date.now() - 10,
      createdAt: pastDate(10),
      updatedAt: pastDate(10),
    });
    await db.collection("stores").doc(storeId).collection("sales").doc("sale_rc_1").set({
      storeId,
      sellerId: "mem_seller",
      sellerEmail,
      sellerName: "Seller 1",
      itemsSummary: "2x Buzo Classic",
      totalAmount: 24000,
      sellerProfitEarned: 2400,
      commissionTotal: 2400,
      hasCommissionSnapshot: true,
      returnedTotal: 0,
      returnStatusRaw: "NINGUNA",
      balancePending: 0,
      paymentStatusRaw: "PAGADA",
      lineItems: [
        {
          productId: "prod_rc_1",
          productName: "Buzo Classic",
          quantity: 2,
          returnedQuantity: 0,
          unitPrice: 12000,
          subtotal: 24000,
          commissionAmount: 2400,
          promoId: "",
          promoDiscount: 0,
        },
      ],
      createdAtMs: Date.now() - 10,
      updatedAtMs: Date.now() - 10,
      createdAt: pastDate(10),
      updatedAt: pastDate(10),
    });
  });

  const ownerDb = testEnv.authenticatedContext(ownerUid, { email: ownerEmail, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext(sellerUid, { email: sellerEmail, email_verified: true }).firestore();
  const otherSellerDb = testEnv.authenticatedContext(otherSellerUid, { email: otherSellerEmail, email_verified: true }).firestore();
  const intruderDb = testEnv.authenticatedContext(intruderUid, { email: intruderEmail, email_verified: true }).firestore();

  const buildValidReturn = (overrides = {}) => ({
    storeId,
    saleId: "sale_rc_1",
    saleReceiptCode: "V-0001",
    sellerId: "mem_seller",
    sellerEmail,
    sellerName: "Seller 1",
    clientId: "",
    clientName: "",
    clientPhone: "",
    lines: [
      {
        lineIndex: 0,
        productId: "prod_rc_1",
        productName: "Buzo Classic",
        quantity: 1,
        unitPricePaid: 12000,
        paidSubtotal: 12000,
        commissionReversed: 1200,
        returnToStock: true,
      },
    ],
    exchangeLines: [],
    totalReturnedAmount: 12000,
    exchangeTotalAmount: 0,
    netDifference: -12000,
    receivableReductionAmount: 0,
    storeCreditGranted: 0,
    cashRefundAmount: 12000,
    customerChargeAmount: 0,
    resolutionRaw: "REEMBOLSO",
    paymentMethodRaw: "EFECTIVO",
    reasonRaw: "TALLE",
    reasonNote: "",
    returnToStock: true,
    commissionReversed: 1200,
    exceededReturnWindow: false,
    recordedByUid: ownerUid,
    recordedByEmail: ownerEmail,
    recordedByName: "Owner",
    createdAtMs: Date.now() - 5,
    createdAt: pastDate(5),
    ...overrides,
  });

  // 1) Seller CANNOT create return while sellersCanRegisterReturns == false
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("returns").doc("ret_s_blocked").set(
      buildValidReturn({ recordedByUid: sellerUid, recordedByEmail: sellerEmail, recordedByName: "Seller 1" })
    )
  );

  // 2) Return quantity exceeding sold quantity must FAIL even for owner
  await assertFails(
    ownerDb.collection("stores").doc(storeId).collection("returns").doc("ret_over_qty").set(
      buildValidReturn({
        lines: [
          {
            lineIndex: 0,
            productId: "prod_rc_1",
            productName: "Buzo Classic",
            quantity: 3,
            unitPricePaid: 12000,
            paidSubtotal: 36000,
            commissionReversed: 3600,
            returnToStock: true,
          },
        ],
        totalReturnedAmount: 36000,
        cashRefundAmount: 36000,
      })
    )
  );

  // 3) Owner creates valid return -> succeeds, cannot be updated or deleted by owner/seller
  await assertSucceeds(
    ownerDb.collection("stores").doc(storeId).collection("returns").doc("ret_o_1").set(buildValidReturn())
  );
  await assertFails(
    ownerDb.collection("stores").doc(storeId).collection("returns").doc("ret_o_1").update({ reasonNote: "Edit" })
  );
  await assertFails(
    ownerDb.collection("stores").doc(storeId).collection("returns").doc("ret_o_1").delete()
  );

  // Owner updates sale returnedTotal/returnStatusRaw and increments stock upward
  await assertSucceeds(
    ownerDb.collection("stores").doc(storeId).collection("sales").doc("sale_rc_1").update({
      lineItems: [
        {
          productId: "prod_rc_1",
          productName: "Buzo Classic",
          quantity: 2,
          returnedQuantity: 1,
          unitPrice: 12000,
          subtotal: 24000,
          commissionAmount: 2400,
          promoId: "",
          promoDiscount: 0,
        },
      ],
      returnedTotal: 12000,
      returnStatusRaw: "PARCIAL",
      updatedAtMs: Date.now() - 2,
      updatedAt: pastDate(2),
    })
  );
  await assertSucceeds(
    ownerDb.collection("stores").doc(storeId).collection("products").doc("prod_rc_1").update({
      stock: 6,
      inStock: true,
      updatedAtMs: Date.now() - 2,
      updatedAt: pastDate(2),
    })
  );

  // 4) Enable sellersCanRegisterReturns == true -> Seller can return own remaining unit, NOT another seller's
  await assertSucceeds(
    ownerDb.collection("stores").doc(storeId).update({
      sellersCanRegisterReturns: true,
      returnWindowDays: 15,
      updatedAtMs: Date.now() - 1,
      updatedAt: pastDate(1),
    })
  );
  await assertFails(
    otherSellerDb.collection("stores").doc(storeId).collection("returns").doc("ret_s2_denied").set(
      buildValidReturn({ recordedByUid: otherSellerUid, recordedByEmail: otherSellerEmail, recordedByName: "Seller 2" })
    )
  );
  await assertSucceeds(
    sellerDb.collection("stores").doc(storeId).collection("returns").doc("ret_s_ok").set(
      buildValidReturn({ recordedByUid: sellerUid, recordedByEmail: sellerEmail, recordedByName: "Seller 1" })
    )
  );

  // 5) Commission payout rules: only manager creates, never updated/deleted by non-super, seller reads only own
  const payoutDoc = {
    storeId,
    sellerId: "mem_seller",
    sellerEmail,
    sellerName: "Seller 1",
    periodStartMs: Date.now() - 86400000,
    periodEndMs: Date.now(),
    periodLabel: "Este mes",
    saleIds: ["sale_rc_1"],
    returnIds: ["ret_o_1"],
    grossCommission: 2400,
    returnsDeduction: 1200,
    netAmount: 1200,
    paymentMethodRaw: "EFECTIVO",
    note: "",
    paidAtMs: Date.now() - 1,
    recordedByUid: ownerUid,
    recordedByEmail: ownerEmail,
    recordedByName: "Owner",
    createdAtMs: Date.now() - 1,
    createdAt: pastDate(1),
  };
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("commission_payouts").doc("cpay_s_bad").set({
      ...payoutDoc,
      recordedByUid: sellerUid,
      recordedByEmail: sellerEmail,
    })
  );
  await assertSucceeds(
    ownerDb.collection("stores").doc(storeId).collection("commission_payouts").doc("cpay_1").set(payoutDoc)
  );
  await assertSucceeds(
    sellerDb.collection("stores").doc(storeId).collection("commission_payouts").doc("cpay_1").get()
  );
  await assertFails(
    otherSellerDb.collection("stores").doc(storeId).collection("commission_payouts").doc("cpay_1").get()
  );
  await assertFails(
    intruderDb.collection("stores").doc(storeId).collection("commission_payouts").doc("cpay_1").get()
  );
  await assertFails(
    ownerDb.collection("stores").doc(storeId).collection("commission_payouts").doc("cpay_1").update({ note: "edit" })
  );
  await assertFails(
    ownerDb.collection("stores").doc(storeId).collection("commission_payouts").doc("cpay_1").delete()
  );

  // Mark sale commission settled once -> succeeds; second time -> fails
  await assertSucceeds(
    ownerDb.collection("stores").doc(storeId).collection("sales").doc("sale_rc_1").update({
      commissionPayoutId: "cpay_1",
      commissionPaidAtMs: Date.now() - 1,
      updatedAtMs: Date.now() - 1,
      updatedAt: pastDate(1),
    })
  );
  await assertFails(
    ownerDb.collection("stores").doc(storeId).collection("sales").doc("sale_rc_1").update({
      commissionPayoutId: "cpay_2",
      commissionPaidAtMs: Date.now(),
      updatedAtMs: Date.now(),
      updatedAt: pastDate(1),
    })
  );
});

test("qr_poster_settings_and_public_catalog_previous_codes", async () => {
  const storeId = "store_poster_1";
  const ownerEmail = "owner_poster@example.com";
  const sellerEmail = "seller_poster@example.com";
  const superEmail = SUPERUSER_EMAIL;

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set({
      name: "Moda Poster",
      storeCode: "MPOST1",
      active: true,
      ownerEmail,
      ownerName: "Owner Poster",
      ownerEmails: [ownerEmail],
      adminEmails: [],
      sellerEmails: [sellerEmail],
      memberEmails: [ownerEmail, sellerEmail],
      maxOwners: 2,
      maxAdmins: 2,
      maxSellers: 5,
      expiresAtMs: Date.now() + 86_400_000 * 30,
      createdAt: pastDate(5),
      updatedAt: pastDate(5),
    });
    await db.collection("stores").doc(storeId).collection("members").doc("mem_owner").set({
      storeId,
      uid: "owner_poster_uid",
      name: "Owner Poster",
      email: ownerEmail,
      roleRaw: "OWNER",
      whatsappPhone: "",
      sellerCode: "OWN1",
      catalogCode: "OWN1",
      active: true,
      enabled: true,
      todaySalesTotal: 0,
      todayFixedProfitTotal: 0,
      createdAt: pastDate(5),
      updatedAt: pastDate(5),
    });
    await db.collection("stores").doc(storeId).collection("members").doc("mem_seller").set({
      storeId,
      uid: "seller_poster_uid",
      name: "Seller Poster",
      email: sellerEmail,
      roleRaw: "SELLER",
      whatsappPhone: "",
      sellerCode: "SEL1",
      catalogCode: "SEL1",
      active: true,
      enabled: true,
      todaySalesTotal: 0,
      todayFixedProfitTotal: 0,
      createdAt: pastDate(5),
      updatedAt: pastDate(5),
    });
    await db.collection("public_catalog").doc(storeId).set({
      storeId,
      storeCode: "MPOST1",
      name: "Moda Poster",
      active: true,
      expiresAtMs: Date.now() + 86_400_000 * 30,
      publicSellers: [],
      ownerWhatsapp: "",
      items: [],
      updatedAtMs: Date.now() - 1000,
      updatedAt: pastDate(1),
    });
  });

  const ownerDb = testEnv.authenticatedContext("owner_poster_uid", { email: ownerEmail, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("seller_poster_uid", { email: sellerEmail, email_verified: true }).firestore();
  const intruderDb = testEnv.authenticatedContext("intruder_poster_uid", { email: "intruder@example.com", email_verified: true }).firestore();
  const superDb = testEnv.authenticatedContext("super_poster_uid", { email: superEmail, email_verified: true }).firestore();

  const posterRef = (db) => db.collection("stores").doc(storeId).collection("settings").doc("poster");
  const validPoster = {
    storeId,
    headline: "Mirá nuestro catálogo",
    formatRaw: "A4",
    orientationRaw: "VERTICAL",
    styleRaw: "CLASICO",
    showWhatsapp: true,
    whatsappPhone: "5491112345678",
    customNote: "Lun a Vie 9 a 19",
    showWhatsappQr: false,
    updatedAtMs: Date.now() - 1000,
    updatedAt: pastDate(1),
  };

  // Seller cannot write poster settings; owner can
  await assertFails(posterRef(sellerDb).set(validPoster));
  await assertFails(posterRef(intruderDb).set(validPoster));
  await assertSucceeds(posterRef(ownerDb).set(validPoster));

  // Seller and owner can read poster settings; intruder cannot
  await assertSucceeds(posterRef(ownerDb).get());
  await assertSucceeds(posterRef(sellerDb).get());
  await assertFails(posterRef(intruderDb).get());

  // Invalid style / extra field / oversized note rejected
  await assertFails(posterRef(ownerDb).set({ ...validPoster, styleRaw: "NEON" }));
  await assertFails(posterRef(ownerDb).set({ ...validPoster, extraField: true }));
  await assertFails(posterRef(ownerDb).set({ ...validPoster, customNote: "x".repeat(121) }));

  // Superuser can update storeCode and preserve previousCodes (<= 5 valid codes)
  await assertSucceeds(
    superDb.collection("public_catalog").doc(storeId).update({
      storeCode: "MPOST2",
      previousCodes: ["MPOST1", "OLD01", "OLD02", "OLD03", "OLD04"],
      updatedAtMs: Date.now() - 500,
      updatedAt: pastDate(1),
    })
  );
  // > 5 previousCodes rejected
  await assertFails(
    superDb.collection("public_catalog").doc(storeId).update({
      previousCodes: ["C1111", "C2222", "C3333", "C4444", "C5555", "C6666"],
      updatedAtMs: Date.now() - 400,
      updatedAt: pastDate(1),
    })
  );
  // Non-super cannot change storeCode via partial update on store
  await assertFails(
    ownerDb.collection("stores").doc(storeId).update({
      storeCode: "HACK99",
      updatedAtMs: Date.now() - 300,
      updatedAt: pastDate(1),
    })
  );
  // Superuser CAN update storeCode on store doc
  await assertSucceeds(
    superDb.collection("stores").doc(storeId).update({
      storeCode: "MPOST2",
      updatedAtMs: Date.now() - 200,
      updatedAt: pastDate(1),
    })
  );
});

test("Payment receipts, terms & conditions acceptance, issuer config, and payment_info rules", async () => {
  const storeId = "store_receipts_terms";
  const ownerEmail = "owner.terms@example.com";
  const adminEmail = "admin.terms@example.com";
  const sellerEmail = "seller.terms@example.com";
  const superEmail = SUPERUSER_EMAIL;

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set({
      name: "Moda Terms",
      storeCode: "MTERM1",
      ownerEmail,
      ownerName: "Lucía",
      active: true,
      maxOwners: 2,
      maxAdmins: 2,
      maxSellers: 5,
      currentOwnersCount: 1,
      currentAdminsCount: 1,
      currentSellersCount: 1,
      ownerEmails: [ownerEmail],
      adminEmails: [adminEmail],
      sellerEmails: [sellerEmail],
      memberEmails: [ownerEmail, adminEmail, sellerEmail],
      expiresAtMs: Date.now() + 86_400_000 * 30,
      updatedAtMs: Date.now() - 1000,
      updatedAt: pastDate(1),
    });
    await db.collection("stores").doc(storeId).collection("members").doc("mem_owner_t").set({
      storeId,
      uid: "uid_owner_t",
      name: "Lucía",
      email: ownerEmail,
      roleRaw: "OWNER",
      whatsappPhone: "",
      showContactInCatalog: false,
      hideProfitInUi: false,
      sellerCode: "OWNT1",
      catalogCode: "OWNT1",
      active: true,
      enabled: true,
      todaySalesTotal: 0,
      todayFixedProfitTotal: 0,
      createdAt: pastDate(5),
      updatedAt: pastDate(5),
    });
    await db.collection("stores").doc(storeId).collection("members").doc("mem_admin_t").set({
      storeId,
      uid: "uid_admin_t",
      name: "Ana",
      email: adminEmail,
      roleRaw: "ADMIN",
      whatsappPhone: "",
      showContactInCatalog: false,
      hideProfitInUi: false,
      sellerCode: "ADMT1",
      catalogCode: "ADMT1",
      active: true,
      enabled: true,
      todaySalesTotal: 0,
      todayFixedProfitTotal: 0,
      createdAt: pastDate(5),
      updatedAt: pastDate(5),
    });
    await db.collection("stores").doc(storeId).collection("members").doc("mem_seller_t").set({
      storeId,
      uid: "uid_seller_t",
      name: "Sofía",
      email: sellerEmail,
      roleRaw: "SELLER",
      whatsappPhone: "",
      showContactInCatalog: false,
      hideProfitInUi: false,
      sellerCode: "SELT1",
      catalogCode: "SELT1",
      active: true,
      enabled: true,
      todaySalesTotal: 0,
      todayFixedProfitTotal: 0,
      createdAt: pastDate(5),
      updatedAt: pastDate(5),
    });
  });

  const anonDb = testEnv.unauthenticatedContext().firestore();
  const superDb = testEnv.authenticatedContext("uid_super_t", { email: superEmail, email_verified: true }).firestore();
  const ownerDb = testEnv.authenticatedContext("uid_owner_t", { email: ownerEmail, email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext("uid_admin_t", { email: adminEmail, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid_seller_t", { email: sellerEmail, email_verified: true }).firestore();

  // 1) app_config/issuer: superuser writes, signed-in reads, anon cannot read
  const issuerDoc = { name: "Kazita Servicios", contact: "soporte@kazita.test", updatedAtMs: Date.now() - 500, updatedAt: pastDate(1) };
  await assertFails(ownerDb.collection("app_config").doc("issuer").set(issuerDoc));
  await assertSucceeds(superDb.collection("app_config").doc("issuer").set(issuerDoc));
  await assertSucceeds(ownerDb.collection("app_config").doc("issuer").get());
  await assertFails(anonDb.collection("app_config").doc("issuer").get());

  // 2) app_config/payment_info: strictly superuser read & write
  const payInfoDoc = {
    alias: "kazita.pagos",
    cbuCvu: "0000003100012345678901",
    holderName: "Kazita",
    bankName: "Mercado Pago",
    paymentLink: "https://mpago.la/test",
    showOnBlockedScreen: false,
    updatedAtMs: Date.now() - 500,
    updatedAt: pastDate(1),
  };
  await assertFails(ownerDb.collection("app_config").doc("payment_info").set(payInfoDoc));
  await assertSucceeds(superDb.collection("app_config").doc("payment_info").set(payInfoDoc));
  await assertSucceeds(superDb.collection("app_config").doc("payment_info").get());
  await assertFails(ownerDb.collection("app_config").doc("payment_info").get());
  await assertFails(adminDb.collection("app_config").doc("payment_info").get());
  await assertFails(sellerDb.collection("app_config").doc("payment_info").get());
  await assertFails(anonDb.collection("app_config").doc("payment_info").get());

  // 3) app_config/contact accepts optional paymentAlias & https:// paymentLink, rejects http://
  await assertSucceeds(
    superDb.collection("app_config").doc("contact").set({
      superuserWhatsapp: "5491155551234",
      paymentAlias: "kazita.pagos",
      paymentLink: "https://mpago.la/test",
      updatedAtMs: Date.now() - 400,
      updatedAt: pastDate(1),
    })
  );
  await assertFails(
    superDb.collection("app_config").doc("contact").set({
      superuserWhatsapp: "5491155551234",
      paymentAlias: "kazita.pagos",
      paymentLink: "http://insecure.example.com",
      updatedAtMs: Date.now() - 300,
      updatedAt: pastDate(1),
    })
  );

  // 4) stores/{storeId}/payments: superuser creates; owner & admin read-only; seller denied
  const paymentPayload = {
    storeId,
    amount: 25000,
    paidAtMs: Date.now() - 1000,
    days: 30,
    newExpiresAtMs: Date.now() + 86_400_000 * 30,
    note: "Renovación",
    recordedByUid: "uid_super_t",
    recordedByEmail: superEmail,
    createdAt: pastDate(1),
    receiptNumber: "R-261218-AB23",
    storeName: "Moda Terms",
    ownerName: "Lucía",
    concept: "Renovación de plan",
    periodStartMs: Date.now() - 1000,
    periodEndMs: Date.now() + 86_400_000 * 30,
    paymentMethod: "Transferencia",
    issuerName: "Kazita Servicios",
    issuerContact: "soporte@kazita.test",
    kazitaBrandHidden: false,
  };
  await assertFails(ownerDb.collection("stores").doc(storeId).collection("payments").doc("pay_1").set(paymentPayload));
  await assertSucceeds(superDb.collection("stores").doc(storeId).collection("payments").doc("pay_1").set(paymentPayload));
  await assertSucceeds(ownerDb.collection("stores").doc(storeId).collection("payments").doc("pay_1").get());
  await assertSucceeds(ownerDb.collection("stores").doc(storeId).collection("payments").get());
  await assertSucceeds(adminDb.collection("stores").doc(storeId).collection("payments").get());
  await assertFails(sellerDb.collection("stores").doc(storeId).collection("payments").doc("pay_1").get());
  await assertFails(sellerDb.collection("stores").doc(storeId).collection("payments").get());
  await assertFails(ownerDb.collection("stores").doc(storeId).collection("payments").doc("pay_1").delete());

  // 5) app_config/terms: public read (unauth get), superuser-only write
  const termsV2 = {
    version: 2,
    title: "Términos y condiciones",
    body: "Texto vigente versión 2. {{LEY_APLICABLE}} {{CONTACTO}}",
    updatedAtMs: Date.now() - 500,
    updatedAt: pastDate(1),
  };
  await assertFails(ownerDb.collection("app_config").doc("terms").set(termsV2));
  await assertSucceeds(superDb.collection("app_config").doc("terms").set(termsV2));
  await assertSucceeds(anonDb.collection("app_config").doc("terms").get());
  await assertSucceeds(ownerDb.collection("app_config").doc("terms").get());

  // 6) Self-acceptance of terms on own active OWNER/ADMIN member doc matching exact published version
  await assertSucceeds(
    ownerDb.collection("stores").doc(storeId).collection("members").doc("mem_owner_t").update({
      termsAcceptedVersion: 2,
      termsAcceptedAtMs: Date.now() - 100,
      updatedAtMs: Date.now() - 100,
      updatedAt: pastDate(1),
    })
  );
  // Wrong version rejected
  await assertFails(
    adminDb.collection("stores").doc(storeId).collection("members").doc("mem_admin_t").update({
      termsAcceptedVersion: 1,
      termsAcceptedAtMs: Date.now() - 100,
      updatedAtMs: Date.now() - 100,
      updatedAt: pastDate(1),
    })
  );
  // Admin accepts exact version 2 -> succeeds
  await assertSucceeds(
    adminDb.collection("stores").doc(storeId).collection("members").doc("mem_admin_t").update({
      termsAcceptedVersion: 2,
      termsAcceptedAtMs: Date.now() - 100,
      updatedAtMs: Date.now() - 100,
      updatedAt: pastDate(1),
    })
  );
  // Seller cannot use terms self-accept branch
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("members").doc("mem_seller_t").update({
      termsAcceptedVersion: 2,
      termsAcceptedAtMs: Date.now() - 100,
      updatedAtMs: Date.now() - 100,
      updatedAt: pastDate(1),
    })
  );
  // Owner cannot accept terms on another member's doc via self-accept
  await assertFails(
    ownerDb.collection("stores").doc(storeId).collection("members").doc("mem_admin_t").update({
      termsAcceptedVersion: 2,
      termsAcceptedAtMs: Date.now() - 100,
      updatedAtMs: Date.now() - 100,
      updatedAt: pastDate(1),
    })
  );
});

test("Negative privilege-escalation checks: roles, quotas, expiry, private reads, SUPERUSER_DIRECT, and hierarchy_requests immutability", async () => {
  const storeId = "store_escalation_guard";
  const ownerEmail = "owner.esc@example.com";
  const adminEmail = "admin.esc@example.com";
  const sellerEmail = "seller.esc@example.com";
  const intruderEmail = "intruder.esc@example.com";

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set(
      buildStoreDoc(storeId, {
        ownerEmail,
        ownerEmails: [ownerEmail],
        adminEmails: [adminEmail],
        sellerEmails: [sellerEmail],
        memberEmails: [ownerEmail, adminEmail, sellerEmail],
        maxOwners: 1,
        maxAdmins: 1,
        maxSellers: 2,
        currentOwnersCount: 1,
        currentAdminsCount: 1,
        currentSellersCount: 1,
        expiresAtMs: futureMs(30),
        active: true,
      })
    );
    await db.collection("stores").doc(storeId).collection("members").doc("mem_owner_esc").set(
      buildMemberDoc(storeId, { uid: "uid-owner-esc", email: ownerEmail, roleRaw: "OWNER", sellerCode: "ESCOWN1", catalogCode: "ESCOWN1" })
    );
    await db.collection("stores").doc(storeId).collection("members").doc("mem_admin_esc").set(
      buildMemberDoc(storeId, { uid: "uid-admin-esc", email: adminEmail, roleRaw: "ADMIN", sellerCode: "ESCADM1", catalogCode: "ESCADM1" })
    );
    await db.collection("stores").doc(storeId).collection("members").doc("mem_seller_esc").set(
      buildMemberDoc(storeId, { uid: "uid-seller-esc", email: sellerEmail, roleRaw: "SELLER", sellerCode: "ESCSEL1", catalogCode: "ESCSEL1" })
    );
    await db.collection("stores").doc(storeId).collection("products").doc("prod_esc_1").set(
      buildProductDoc(storeId, { id: "prod_esc_1", name: "Producto Protegido", stock: 5, visible: true })
    );
    await db.collection("stores").doc(storeId).collection("products").doc("prod_esc_1").collection("private").doc("data").set({
      unitCost: 1200,
      updatedAtMs: Date.now() - 500,
      updatedAt: pastDate(5),
    });
    await db.collection("stores").doc(storeId).collection("expenses").doc("exp_esc_1").set({
      id: "exp_esc_1",
      storeId,
      concept: "Alquiler",
      categoryRaw: "LOCAL",
      amount: 100000,
      paymentMethodRaw: "TRANSFERENCIA",
      createdAtMs: Date.now() - 500,
      createdAt: pastDate(5),
      recordedByEmail: ownerEmail,
    });
    await db.collection("stores").doc(storeId).collection("cash_movements").doc("cm_esc_1").set({
      id: "cm_esc_1",
      storeId,
      typeRaw: "RETIRO",
      amount: 5000,
      note: "Retiro",
      createdAtMs: Date.now() - 500,
      createdAt: pastDate(5),
      recordedByEmail: ownerEmail,
    });
    await db.collection("stores").doc(storeId).collection("cash_sessions").doc("cs_esc_1").set({
      id: "cs_esc_1",
      storeId,
      openingAmount: 10000,
      openedAtMs: Date.now() - 500,
      openedByEmail: ownerEmail,
      closed: false,
      createdAtMs: Date.now() - 500,
      createdAt: pastDate(5),
    });
    await db.collection("stores").doc(storeId).collection("payments").doc("pay_esc_1").set({
      id: "pay_esc_1",
      storeId,
      amount: 25000,
      paidAtMs: Date.now() - 500,
      days: 30,
      newExpiresAtMs: futureMs(60),
      paymentMethod: "TRANSFERENCIA",
      note: "Renovación",
      recordedByUid: "uid-super",
      recordedByEmail: SUPERUSER_EMAIL,
      receiptNumber: "R-261219-ESC1",
      periodStartMs: Date.now() - 500,
      storeNameSnapshot: "Tienda Esc",
      ownerNameSnapshot: "Dueño Esc",
      ownerEmailSnapshot: ownerEmail,
      concept: "Renovación de plan",
      createdAt: pastDate(5),
    });
    await db.collection("hierarchy_requests").doc("hr_esc_1").set({
      id: "hr_esc_1",
      requestType: "NEW_SUB_USER",
      requestedParentEmail: ownerEmail,
      requestedParentName: "Dueño Esc",
      targetEmail: intruderEmail,
      targetUsername: "Solicitante",
      targetStoreId: storeId,
      suggestedDays: 30,
      maxDevices: 1,
      notes: "Pedido inicial",
      requestedByUid: "uid-intruder-esc",
      requestedByEmail: intruderEmail,
      status: "PENDING",
      resolvedByEmail: "",
      approvedBy: "",
      approvedAtMs: 0,
      createdAt: pastDate(50),
      updatedAt: pastDate(50),
    });
  });

  const ownerDb = testEnv.authenticatedContext("uid-owner-esc", { email: ownerEmail, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-seller-esc", { email: sellerEmail, email_verified: true }).firestore();
  const intruderDb = testEnv.authenticatedContext("uid-intruder-esc", { email: intruderEmail, email_verified: true }).firestore();

  // 1) Seller cannot escalate own role or alter admin member
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("members").doc("mem_seller_esc").update({
      roleRaw: "ADMIN",
      updatedAtMs: Date.now() - 100,
      updatedAt: pastDate(1),
    })
  );
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("members").doc("mem_seller_esc").update({
      roleRaw: "OWNER",
      updatedAtMs: Date.now() - 100,
      updatedAt: pastDate(1),
    })
  );

  // 2) Owner cannot tamper with quotas, expiry, active flag, or blockedReason
  await assertFails(
    ownerDb.collection("stores").doc(storeId).update({
      maxSellers: 99,
      updatedAtMs: Date.now() - 100,
      updatedAt: pastDate(1),
    })
  );
  await assertFails(
    ownerDb.collection("stores").doc(storeId).update({
      maxAdmins: 99,
      updatedAtMs: Date.now() - 100,
      updatedAt: pastDate(1),
    })
  );
  await assertFails(
    ownerDb.collection("stores").doc(storeId).update({
      maxOwners: 99,
      updatedAtMs: Date.now() - 100,
      updatedAt: pastDate(1),
    })
  );
  await assertFails(
    ownerDb.collection("stores").doc(storeId).update({
      expiresAtMs: futureMs(365),
      updatedAtMs: Date.now() - 100,
      updatedAt: pastDate(1),
    })
  );
  await assertFails(
    ownerDb.collection("stores").doc(storeId).update({
      active: false,
      updatedAtMs: Date.now() - 100,
      updatedAt: pastDate(1),
    })
  );
  await assertFails(
    ownerDb.collection("stores").doc(storeId).update({
      blockedReason: "FORCED",
      updatedAtMs: Date.now() - 100,
      updatedAt: pastDate(1),
    })
  );

  // 3) Seller cannot read costs, expenses, cashbox, or subscription payments
  await assertFails(
    sellerDb.collection("stores").doc(storeId).collection("products").doc("prod_esc_1").collection("private").doc("data").get()
  );
  await assertFails(sellerDb.collection("stores").doc(storeId).collection("expenses").get());
  await assertFails(sellerDb.collection("stores").doc(storeId).collection("cash_movements").get());
  await assertFails(sellerDb.collection("stores").doc(storeId).collection("cash_sessions").get());
  await assertFails(sellerDb.collection("stores").doc(storeId).collection("payments").get());

  // 4) Non-superuser cannot spoof SUPERUSER_DIRECT notification
  await assertFails(
    intruderDb.collection("team_notifications").doc("tn_spoof_direct").set({
      id: "tn_spoof_direct",
      type: "SUPERUSER_DIRECT",
      priority: "URGENT",
      targetMode: "USER",
      targetEmail: ownerEmail,
      senderEmail: intruderEmail,
      senderName: "Soporte falso",
      senderUid: "uid-intruder-esc",
      title: "Aviso falso",
      body: "Tu tienda fue bloqueada",
      read: false,
      createdAtMs: Date.now() - 100,
      createdAt: pastDate(1),
    })
  );

  // 5) Manager cannot alter immutable fields when approving/rejecting hierarchy_requests
  await assertFails(
    ownerDb.collection("hierarchy_requests").doc("hr_esc_1").update({
      status: "APPROVED",
      resolvedByEmail: ownerEmail,
      approvedBy: "uid-owner-esc",
      approvedAtMs: Date.now() - 100,
      targetEmail: "otro@example.com",
      updatedAt: pastDate(1),
    })
  );
  await assertFails(
    ownerDb.collection("hierarchy_requests").doc("hr_esc_1").update({
      status: "APPROVED",
      resolvedByEmail: ownerEmail,
      approvedBy: "uid-owner-esc",
      approvedAtMs: Date.now() - 100,
      suggestedDays: 3650,
      updatedAt: pastDate(1),
    })
  );

  // 6) Non-superuser cannot write store payments or app_announcements
  await assertFails(
    ownerDb.collection("stores").doc(storeId).collection("payments").doc("pay_esc_fake").set({
      id: "pay_esc_fake",
      storeId,
      amount: 1,
      paidAtMs: Date.now() - 100,
      days: 365,
      newExpiresAtMs: futureMs(365),
      paymentMethod: "EFECTIVO",
      note: "fake",
      recordedByUid: "uid-owner-esc",
      recordedByEmail: ownerEmail,
      createdAt: pastDate(1),
    })
  );
  await assertFails(
    ownerDb.collection("app_announcements").doc("ann_esc_fake").set({
      id: "ann_esc_fake",
      title: "Fake update",
      message: "Install fake",
      typeRaw: "INFORMATIVE",
      minVersionCode: 999,
      downloadUrl: "https://evil.example",
      active: true,
      publishedAtMs: Date.now() - 100,
      createdAt: pastDate(1),
    })
  );
});

test("Waitlist rules: team creates ESPERANDO, manager reads/updates all, seller only own, validation enforced", async () => {
  const storeId = "store_wl_test";
  const ownerEmail = "wl-owner@kazita.test";
  const sellerAEmail = "wl-sellera@kazita.test";
  const sellerBEmail = "wl-sellerb@kazita.test";

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set(buildStoreDoc({
      id: storeId,
      name: "Tienda WL",
      storeCode: "WLTEST1",
      ownerEmail,
      ownerUid: "uid-wl-owner",
      ownerEmails: [ownerEmail],
      adminEmails: [],
      sellerEmails: [sellerAEmail, sellerBEmail],
      memberEmails: [ownerEmail, sellerAEmail, sellerBEmail],
      currentOwnersCount: 1,
      currentAdminsCount: 0,
      currentSellersCount: 2,
      maxSellers: 5,
      maxAdmins: 2,
    }));
    await db.collection("stores").doc(storeId).collection("members").doc("m_owner").set({
      id: "m_owner", storeId, uid: "uid-wl-owner", email: ownerEmail, displayName: "Dueña", roleRaw: "OWNER", active: true, updatedAt: pastDate(10),
    });
    await db.collection("stores").doc(storeId).collection("members").doc("m_sa").set({
      id: "m_sa", storeId, uid: "uid-wl-sa", email: sellerAEmail, displayName: "Vend A", roleRaw: "SELLER", active: true, updatedAt: pastDate(10),
    });
    await db.collection("stores").doc(storeId).collection("members").doc("m_sb").set({
      id: "m_sb", storeId, uid: "uid-wl-sb", email: sellerBEmail, displayName: "Vend B", roleRaw: "SELLER", active: true, updatedAt: pastDate(10),
    });
  });

  const ownerDb = testEnv.authenticatedContext("uid-wl-owner", { email: ownerEmail, email_verified: true }).firestore();
  const sellerADb = testEnv.authenticatedContext("uid-wl-sa", { email: sellerAEmail, email_verified: true }).firestore();
  const sellerBDb = testEnv.authenticatedContext("uid-wl-sb", { email: sellerBEmail, email_verified: true }).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  const makeEntry = (id, uid, email, overrides = {}) => ({
    id,
    storeId,
    productId: "prod_1",
    productNameSnapshot: "Gorra Verde",
    clientId: "",
    customerName: "Lucía",
    customerPhone: "+5491155551234",
    quantity: 1,
    statusRaw: "ESPERANDO",
    note: "",
    createdAtMs: Date.now() - 500,
    notifiedAtMs: 0,
    updatedAtMs: Date.now() - 500,
    recordedByUid: uid,
    recordedByEmail: email,
    recordedByName: "Tester",
    createdAt: pastDate(5),
    updatedAt: pastDate(5),
    ...overrides,
  });

  // Seller A creates own ESPERANDO entry
  await assertSucceeds(
    sellerADb.collection("stores").doc(storeId).collection("waitlist").doc("wl_a1").set(
      makeEntry("wl_a1", "uid-wl-sa", sellerAEmail)
    )
  );
  // Cannot create directly as AVISADO
  await assertFails(
    sellerADb.collection("stores").doc(storeId).collection("waitlist").doc("wl_bad_st").set(
      makeEntry("wl_bad_st", "uid-wl-sa", sellerAEmail, { statusRaw: "AVISADO" })
    )
  );
  // Invalid phone rejected
  await assertFails(
    sellerADb.collection("stores").doc(storeId).collection("waitlist").doc("wl_bad_ph").set(
      makeEntry("wl_bad_ph", "uid-wl-sa", sellerAEmail, { customerPhone: "abc!" })
    )
  );
  // Unauth cannot read
  await assertFails(unauthDb.collection("stores").doc(storeId).collection("waitlist").doc("wl_a1").get());
  // Owner reads and updates any entry
  await assertSucceeds(ownerDb.collection("stores").doc(storeId).collection("waitlist").doc("wl_a1").get());
  await assertSucceeds(
    ownerDb.collection("stores").doc(storeId).collection("waitlist").doc("wl_a1").update({
      statusRaw: "AVISADO",
      notifiedAtMs: Date.now() - 100,
      updatedAtMs: Date.now() - 100,
      updatedAt: pastDate(1),
    })
  );
  // Seller A reads and updates own, Seller B cannot read or update Seller A's entry
  await assertSucceeds(sellerADb.collection("stores").doc(storeId).collection("waitlist").doc("wl_a1").get());
  await assertSucceeds(
    sellerADb.collection("stores").doc(storeId).collection("waitlist").doc("wl_a1").update({
      statusRaw: "COMPRO",
      updatedAtMs: Date.now() - 50,
      updatedAt: pastDate(1),
    })
  );
  await assertFails(sellerBDb.collection("stores").doc(storeId).collection("waitlist").doc("wl_a1").get());
  await assertFails(
    sellerBDb.collection("stores").doc(storeId).collection("waitlist").doc("wl_a1").update({
      statusRaw: "COMPRO",
      updatedAtMs: Date.now() - 100,
      updatedAt: pastDate(1),
    })
  );
});

test("Public profiles rules: public read, manager-only write, https & size & no-extra-field validation", async () => {
  const storeId = "store_prof_test";
  const ownerEmail = "prof-owner@kazita.test";
  const sellerEmail = "prof-seller@kazita.test";

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set(buildStoreDoc({
      id: storeId,
      name: "Tienda Card",
      storeCode: "CARD01",
      ownerEmail,
      ownerUid: "uid-prof-owner",
      ownerEmails: [ownerEmail],
      adminEmails: [],
      sellerEmails: [sellerEmail],
      memberEmails: [ownerEmail, sellerEmail],
      currentOwnersCount: 1,
      currentAdminsCount: 0,
      currentSellersCount: 1,
      maxSellers: 5,
      maxAdmins: 2,
    }));
    await db.collection("stores").doc(storeId).collection("members").doc("m_owner").set({
      id: "m_owner", storeId, uid: "uid-prof-owner", email: ownerEmail, displayName: "Dueña", roleRaw: "OWNER", active: true, updatedAt: pastDate(10),
    });
    await db.collection("stores").doc(storeId).collection("members").doc("m_seller").set({
      id: "m_seller", storeId, uid: "uid-prof-seller", email: sellerEmail, displayName: "Vend", roleRaw: "SELLER", active: true, updatedAt: pastDate(10),
    });
  });

  const ownerDb = testEnv.authenticatedContext("uid-prof-owner", { email: ownerEmail, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-prof-seller", { email: sellerEmail, email_verified: true }).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  const makeProfile = (overrides = {}) => ({
    storeId,
    storeCode: "CARD01",
    previousCodes: [],
    published: true,
    storeName: "Tienda Card",
    tagline: "Moda urbana en Palermo",
    logoUrl: "",
    primaryColorHex: "#064E3B",
    accentColorHex: "#10B981",
    whatsappPhone: "5491155551234",
    instagramUrl: "https://instagram.com/tiendacard",
    facebookUrl: "",
    tiktokUrl: "",
    websiteUrl: "https://tiendacard.example",
    address: "Av. Santa Fe 1234",
    timeZoneId: "America/Argentina/Buenos_Aires",
    hours: [],
    paymentMethods: ["Efectivo", "Transferencia"],
    reviewsUrl: "",
    featuredProducts: [],
    kazitaBrandHidden: false,
    active: true,
    expiresAtMs: futureMs(30),
    updatedAtMs: Date.now() - 100,
    updatedAt: pastDate(1),
    ...overrides,
  });

  // Seller cannot write
  await assertFails(sellerDb.collection("public_profiles").doc(storeId).set(makeProfile()));
  // Owner creates valid profile
  await assertSucceeds(ownerDb.collection("public_profiles").doc(storeId).set(makeProfile()));
  // Unauthenticated public read succeeds
  await assertSucceeds(unauthDb.collection("public_profiles").doc(storeId).get());
  // Non-https link rejected
  await assertFails(ownerDb.collection("public_profiles").doc(storeId).set(makeProfile({ instagramUrl: "javascript:alert(1)" })));
  await assertFails(ownerDb.collection("public_profiles").doc(storeId).set(makeProfile({ websiteUrl: "http://insecure.example" })));
  // Tagline > 160 rejected
  await assertFails(ownerDb.collection("public_profiles").doc(storeId).set(makeProfile({ tagline: "x".repeat(161) })));
  // Featured products > 6 rejected
  await assertFails(ownerDb.collection("public_profiles").doc(storeId).set(makeProfile({
    featuredProducts: [1, 2, 3, 4, 5, 6, 7].map((i) => ({ productId: `p${i}`, name: `P${i}`, price: 100, photoUrl: "" })),
  })));
  // Private/cost extra field rejected
  await assertFails(ownerDb.collection("public_profiles").doc(storeId).set(makeProfile({ unitCost: 500 })));
});

test("41. public_photos packs allow public read, manager-only writes, enforce 12-photo and 700KB limits, and public_catalog validates photoRef/lqip/watermarkEnabled", async () => {
  const storeId = "store_photos_test";
  const ownerEmail = "owner.photos@gmail.com";
  const sellerEmail = "seller.photos@gmail.com";

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set(buildStoreDoc({
      id: storeId,
      name: "Tienda Fotos",
      storeCode: "FOTOS1",
      ownerEmail,
      ownerUid: "uid-photo-owner",
      ownerEmails: [ownerEmail],
      adminEmails: [],
      sellerEmails: [sellerEmail],
      memberEmails: [ownerEmail, sellerEmail],
      currentOwnersCount: 1,
      currentAdminsCount: 0,
      currentSellersCount: 1,
      maxSellers: 5,
      maxAdmins: 2,
    }));
    await db.collection("stores").doc(storeId).collection("members").doc("m_owner").set({
      id: "m_owner", storeId, uid: "uid-photo-owner", email: ownerEmail, displayName: "Dueña", roleRaw: "OWNER", active: true, updatedAt: pastDate(10),
    });
    await db.collection("stores").doc(storeId).collection("members").doc("m_seller").set({
      id: "m_seller", storeId, uid: "uid-photo-seller", email: sellerEmail, displayName: "Vend", roleRaw: "SELLER", active: true, updatedAt: pastDate(10),
    });
  });

  const ownerDb = testEnv.authenticatedContext("uid-photo-owner", { email: ownerEmail, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-photo-seller", { email: sellerEmail, email_verified: true }).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();

  const tinyWebp = "data:image/webp;base64,UklGRh4AAABXRUJQVlA4TBEAAAAvAAAAAAfQ//73v/+BiOh/AAA=";
  const buildPhotosMap = (count, dataUri = tinyWebp) => {
    const map = {};
    for (let i = 1; i <= count; i++) {
      map[`p_${i}`] = { data: dataUri, v: `v${i}`, w: 480, h: 360 };
    }
    return map;
  };
  const makePack = (count, overrides = {}) => ({
    storeId,
    packId: "pack_001",
    photos: buildPhotosMap(count),
    totalBytes: count * 200,
    updatedAtMs: Date.now() - 100,
    updatedAt: pastDate(1),
    ...overrides,
  });

  const packRef = (db) => db.collection("public_photos").doc(storeId).collection("packs").doc("pack_001");

  // Seller cannot create
  await assertFails(packRef(sellerDb).set(makePack(1)));
  // Owner creates full 12-photo pack (also verifies Firestore rules stay under 1000-expression cap)
  await assertSucceeds(packRef(ownerDb).set(makePack(12)));
  // Unauthenticated public read succeeds
  await assertSucceeds(packRef(unauthDb).get());
  // 13 photos rejected
  await assertFails(packRef(ownerDb).set(makePack(13)));
  // totalBytes >= 700000 rejected
  await assertFails(packRef(ownerDb).set(makePack(1, { totalBytes: 700000 })));
  // Oversized single data URI (> 72000 chars) rejected
  await assertFails(packRef(ownerDb).set(makePack(1, {
    photos: buildPhotosMap(1, "data:image/webp;base64," + "A".repeat(72001)),
  })));
  // Extra unauthorized key rejected
  await assertFails(packRef(ownerDb).set(makePack(1, { secretNote: "nope" })));
  // Seller cannot delete
  await assertFails(packRef(sellerDb).delete());

  // public_catalog validates optional photoRef, lqip, and watermarkEnabled
  const makeCatalog = (itemOverrides = {}, docOverrides = {}) => ({
    storeId,
    storeCode: "FOTOS1",
    name: "Tienda Fotos",
    active: true,
    expiresAtMs: futureMs(30),
    ownerWhatsapp: "5491155551234",
    publicSellers: {},
    watermarkEnabled: true,
    items: [
      {
        id: "p_1",
        name: "Remera",
        category: "Ropa",
        photoUrl: "",
        salePrice: 12000,
        stock: 5,
        availabilityStatus: "DISPONIBLE",
        photoRef: { pack: "pack_001", key: "p_1", v: "v1" },
        lqip: tinyWebp,
        ...itemOverrides,
      },
    ],
    updatedAtMs: Date.now() - 100,
    updatedAt: pastDate(1),
    ...docOverrides,
  });

  await assertSucceeds(ownerDb.collection("public_catalog").doc(storeId).set(makeCatalog()));
  // Invalid lqip rejected
  await assertFails(ownerDb.collection("public_catalog").doc(storeId).set(makeCatalog({ lqip: "javascript:alert(1)" })));
  // Invalid photoRef extra key rejected
  await assertFails(ownerDb.collection("public_catalog").doc(storeId).set(makeCatalog({
    photoRef: { pack: "pack_001", key: "p_1", v: "v1", extra: "bad" },
  })));
  // Owner can delete pack
  await assertSucceeds(packRef(ownerDb).delete());
});

test("42. Optional product description (<= 300 chars) stays backwards compatible in products and public_catalog", async () => {
  const storeId = "store_desc_test";
  const ownerEmail = "owner.desc@gmail.com";

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set(buildStoreDoc({
      id: storeId,
      name: "Tienda Desc",
      storeCode: "DESCP1",
      ownerEmail,
      ownerUid: "uid-desc-owner",
      ownerEmails: [ownerEmail],
      adminEmails: [],
      sellerEmails: [],
      memberEmails: [ownerEmail],
      currentOwnersCount: 1,
      currentAdminsCount: 0,
      currentSellersCount: 0,
      maxSellers: 5,
      maxAdmins: 2,
    }));
    await db.collection("stores").doc(storeId).collection("members").doc("m_owner").set({
      id: "m_owner", storeId, uid: "uid-desc-owner", email: ownerEmail, displayName: "Dueño", roleRaw: "OWNER", active: true, updatedAt: pastDate(10),
    });
  });

  const ownerDb = testEnv.authenticatedContext("uid-desc-owner", { email: ownerEmail, email_verified: true }).firestore();
  const baseProduct = (overrides = {}) => ({
    storeId,
    name: "Termo Acero",
    category: "Bazar",
    photoUrl: "",
    detectedColors: [],
    stock: 10,
    inStock: true,
    minStock: 2,
    salePrice: 35000,
    commission: { type: "FIXED", value: 0, enabled: false },
    fixedSellerProfit: 0,
    visible: true,
    allowPreOrderWithoutStock: false,
    lowStockAlertSent: false,
    active: true,
    updatedAtMs: Date.now() - 100,
    createdAt: pastDate(1),
    updatedAt: pastDate(1),
    ...overrides,
  });

  const prodRef = (id) => ownerDb.collection("stores").doc(storeId).collection("products").doc(id);
  await assertSucceeds(prodRef("p_no_desc").set(baseProduct()));
  await assertSucceeds(prodRef("p_ok_desc").set(baseProduct({ description: "Doble pared térmica 1 litro. ".repeat(10).trim() })));
  await assertSucceeds(prodRef("p_exact_300").set(baseProduct({ description: "a".repeat(300) })));
  await assertFails(prodRef("p_too_long").set(baseProduct({ description: "a".repeat(301) })));
  await assertFails(prodRef("p_bad_type").set(baseProduct({ description: 12345 })));

  const makeCatalog = (itemOverrides = {}) => ({
    storeId,
    storeCode: "DESCP1",
    name: "Tienda Desc",
    active: true,
    expiresAtMs: futureMs(30),
    ownerWhatsapp: "5491155551234",
    publicSellers: {},
    items: [
      {
        id: "p_1",
        name: "Termo Acero",
        category: "Bazar",
        photoUrl: "",
        salePrice: 35000,
        stock: 10,
        availabilityStatus: "DISPONIBLE",
        ...itemOverrides,
      },
    ],
    updatedAtMs: Date.now() - 100,
    updatedAt: pastDate(1),
  });

  const pubRef = ownerDb.collection("public_catalog").doc(storeId);
  await assertSucceeds(pubRef.set(makeCatalog()));
  await assertSucceeds(pubRef.set(makeCatalog({ description: "b".repeat(300) })));
  await assertFails(pubRef.set(makeCatalog({ description: "b".repeat(301) })));
  await assertFails(pubRef.set(makeCatalog({ description: ["no"] })));
});

test("43. Papelera de recuperación (30 días): soft-delete, restore, hard-delete guard, subdocs, and type validation", async () => {
  const path = require("path");
  const rutDir = path.dirname(require.resolve("@firebase/rules-unit-testing"));
  const firebaseCompatMod = require(require.resolve("firebase/compat/app", { paths: [rutDir] }));
  const firebaseCompat = firebaseCompatMod.default || firebaseCompatMod;
  require(require.resolve("firebase/compat/firestore", { paths: [rutDir] }));
  const FieldValue = firebaseCompat.firestore.FieldValue;

  const storeId = "store_trash_test";
  const nowMs = Date.now() - 1000;
  const now = pastDate(1000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set(buildStoreDoc());
    await db.collection("stores").doc(storeId).collection("members").doc("mem_admin").set(
      buildMemberDoc(storeId, { uid: "uid-admin", name: "Ana Admin", email: ADMIN_MODA_EMAIL, roleRaw: "ADMIN", sellerCode: "ADM123", catalogCode: "ADM123" })
    );
    await db.collection("stores").doc(storeId).collection("members").doc("mem_seller_1").set(
      buildMemberDoc(storeId, { uid: "uid-s1", name: "Camila", email: SELLER_MODA_EMAIL, roleRaw: "SELLER", sellerCode: "CAMI78", catalogCode: "CAMI78" })
    );
    await db.collection("stores").doc(storeId).collection("products").doc("p_tr").set(buildProductDoc(storeId));
    await db.collection("stores").doc(storeId).collection("products").doc("p_tr").collection("private").doc("data").set(buildProductPrivateDoc());
    await db.collection("stores").doc(storeId).collection("clients").doc("c_tr").set(buildClientDoc(storeId));
    await db.collection("stores").doc(storeId).collection("pre_orders").doc("po_tr").set(buildPreOrderDoc(storeId));
    await db.collection("stores").doc(storeId).collection("sales").doc("s_tr").set({
      storeId,
      sellerId: "mem_seller_1",
      sellerEmail: SELLER_MODA_EMAIL,
      sellerName: "Camila",
      itemsSummary: "1x Campera",
      totalAmount: 45000,
      sellerProfitEarned: 4500,
      createdAtMs: nowMs,
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("stores").doc(storeId).collection("sales").doc("s_tr").collection("payments").doc("pay_tr").set({
      storeId,
      saleId: "s_tr",
      amount: 10000,
      paymentMethodRaw: "EFECTIVO",
      recordedByUid: "uid-owner",
      recordedByEmail: OWNER_MODA_EMAIL,
      recordedByName: "Carla Dueña",
      createdAtMs: nowMs,
      createdAt: now,
    });
    await db.collection("stores").doc(storeId).collection("discount_codes").doc("TRASH10").set({
      storeId,
      code: "TRASH10",
      discountTypeRaw: "PERCENT",
      discountValue: 10,
      active: true,
      usageCount: 0,
      createdAtMs: nowMs,
      updatedAtMs: nowMs,
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("stores").doc(storeId).collection("promotions").doc("promo_tr").set({
      storeId,
      name: "Promo 2x1",
      promoTypeRaw: "BUY_X_GET_Y",
      active: true,
      productIds: ["p_tr"],
      buyQty: 2,
      payQty: 1,
      bundlePrice: 0,
      discountPercent: 0,
      comboItems: [],
      priority: 1,
      validFromMs: 0,
      validUntilMs: 0,
      createdAtMs: nowMs,
      updatedAtMs: nowMs,
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("stores").doc(storeId).collection("expenses").doc("exp_tr").set({
      storeId,
      title: "Bolsa kraft",
      categoryRaw: "EMPAQUE",
      amount: 5000,
      paymentMethodRaw: "EFECTIVO",
      notes: "",
      recordedByUid: "uid-owner",
      recordedByEmail: OWNER_MODA_EMAIL,
      recordedByName: "Carla Dueña",
      expenseDateMs: nowMs,
      createdAtMs: nowMs,
      updatedAtMs: nowMs,
      createdAt: now,
      updatedAt: now,
    });
  });

  const superDb = testEnv.authenticatedContext("uid-super", { email: SUPERUSER_EMAIL, email_verified: true }).firestore();
  const ownerDb = testEnv.authenticatedContext("uid-owner", { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext("uid-admin", { email: ADMIN_MODA_EMAIL, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-s1", { email: SELLER_MODA_EMAIL, email_verified: true }).firestore();

  const targets = [
    ["products", "p_tr"],
    ["clients", "c_tr"],
    ["pre_orders", "po_tr"],
    ["sales", "s_tr"],
    ["discount_codes", "TRASH10"],
    ["promotions", "promo_tr"],
    ["expenses", "exp_tr"],
  ];

  // 1) Seller CANNOT soft-delete, restore, or hard-delete any of the 7 collections
  for (const [col, id] of targets) {
    const ref = sellerDb.collection("stores").doc(storeId).collection(col).doc(id);
    await assertFails(ref.update({
      deleted: true,
      deletedAtMs: Date.now(),
      deletedBy: SELLER_MODA_EMAIL,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(50),
    }));
    await assertFails(ref.delete());
  }

  // 2) Invalid trash field types/values are rejected for Owner/Admin
  const prodOwnerRef = ownerDb.collection("stores").doc(storeId).collection("products").doc("p_tr");
  await assertFails(prodOwnerRef.update({ deleted: "yes", updatedAtMs: Date.now(), updatedAt: pastDate(50) }));
  await assertFails(prodOwnerRef.update({ deleted: true, deletedAtMs: 0, deletedBy: OWNER_MODA_EMAIL, updatedAtMs: Date.now(), updatedAt: pastDate(50) }));
  await assertFails(prodOwnerRef.update({ deleted: true, deletedAtMs: -5, deletedBy: OWNER_MODA_EMAIL, updatedAtMs: Date.now(), updatedAt: pastDate(50) }));
  await assertFails(prodOwnerRef.update({
    deleted: true,
    deletedAtMs: Date.now(),
    deletedBy: OWNER_MODA_EMAIL,
    effectsSummary: "x".repeat(241),
    updatedAtMs: Date.now(),
    updatedAt: pastDate(50),
  }));
  await assertFails(prodOwnerRef.update({
    deleted: true,
    deletedAtMs: Date.now(),
    deletedBy: OWNER_MODA_EMAIL,
    effectsReverted: { unknownKey: true },
    updatedAtMs: Date.now(),
    updatedAt: pastDate(50),
  }));

  // 3) Owner/Admin CANNOT hard-delete non-trashed docs or their subdocs
  for (const [col, id] of targets) {
    await assertFails(ownerDb.collection("stores").doc(storeId).collection(col).doc(id).delete());
    await assertFails(adminDb.collection("stores").doc(storeId).collection(col).doc(id).delete());
  }
  await assertFails(prodOwnerRef.collection("private").doc("data").delete());
  await assertFails(ownerDb.collection("stores").doc(storeId).collection("sales").doc("s_tr").collection("payments").doc("pay_tr").delete());

  // 4) Owner and Admin CAN soft-delete all 7 collections (including effectsReverted + effectsSummary), restore with FieldValue.delete(), then soft-delete again
  for (let i = 0; i < targets.length; i++) {
    const [col, id] = targets[i];
    const actorDb = i % 2 === 0 ? ownerDb : adminDb;
    const actorEmail = i % 2 === 0 ? OWNER_MODA_EMAIL : ADMIN_MODA_EMAIL;
    const ref = actorDb.collection("stores").doc(storeId).collection(col).doc(id);
    const effectsPayload = col === "sales"
      ? {
          stockRestored: { p_tr: 1 },
          clientId: "c_tr",
          clientCreditSubtracted: 10000,
          clientPurchaseCountSubtracted: 1,
          clientTotalSpentSubtracted: 45000,
          summary: "Stock devuelto (+1 u.)",
        }
      : col === "pre_orders"
      ? {
          depositDisposition: "RETURN_TO_CLIENT",
          depositAmount: 15000,
          summary: "Seña devuelta ($15.000)",
        }
      : null;
    const updatePayload = {
      deleted: true,
      deletedAtMs: Date.now(),
      deletedBy: actorEmail,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(50),
    };
    if (effectsPayload) {
      updatePayload.effectsReverted = effectsPayload;
      updatePayload.effectsSummary = effectsPayload.summary;
    }
    await assertSucceeds(ref.update(updatePayload));
    // Seller CANNOT restore
    await assertFails(
      sellerDb.collection("stores").doc(storeId).collection(col).doc(id).update({
        deleted: false,
        deletedAtMs: 0,
        deletedBy: "",
        effectsReverted: FieldValue.delete(),
        effectsSummary: FieldValue.delete(),
        updatedAtMs: Date.now(),
        updatedAt: pastDate(40),
      })
    );
    // Owner/Admin CAN restore using FieldValue.delete()
    await assertSucceeds(ref.update({
      deleted: false,
      deletedAtMs: 0,
      deletedBy: "",
      effectsReverted: FieldValue.delete(),
      effectsSummary: FieldValue.delete(),
      updatedAtMs: Date.now(),
      updatedAt: pastDate(30),
    }));
    // Non-trashed again -> hard-delete rejected again
    await assertFails(ref.delete());
    // Soft-delete again for permanent delete verification
    await assertSucceeds(ref.update({
      deleted: true,
      deletedAtMs: Date.now(),
      deletedBy: actorEmail,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(20),
    }));
  }

  // 5) Once soft-deleted, Owner/Admin CAN delete subdocs and parent docs for all 7 collections
  await assertSucceeds(ownerDb.collection("stores").doc(storeId).collection("products").doc("p_tr").collection("private").doc("data").delete());
  await assertSucceeds(adminDb.collection("stores").doc(storeId).collection("sales").doc("s_tr").collection("payments").doc("pay_tr").delete());
  for (const [col, id] of targets) {
    await assertSucceeds(adminDb.collection("stores").doc(storeId).collection(col).doc(id).delete());
  }

  // 6) Superuser CAN hard-delete non-trashed doc directly
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("stores").doc(storeId).collection("expenses").doc("exp_super").set({
      storeId,
      title: "Prueba super",
      categoryRaw: "OTRO",
      amount: 1000,
      paymentMethodRaw: "EFECTIVO",
      notes: "",
      recordedByUid: "uid-owner",
      recordedByEmail: OWNER_MODA_EMAIL,
      recordedByName: "Carla Dueña",
      expenseDateMs: nowMs,
      createdAtMs: nowMs,
      updatedAtMs: nowMs,
      createdAt: now,
      updatedAt: now,
    });
  });
  await assertSucceeds(superDb.collection("stores").doc(storeId).collection("expenses").doc("exp_super").delete());
});

test("44. Branding settings (stores/{id}/settings/branding) & public_catalog publicLogo/watermark rules", async () => {
  const storeId = "store_branding_test";
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set(buildStoreDoc());
    await db.collection("stores").doc(storeId).collection("members").doc("mem_admin").set(
      buildMemberDoc(storeId, { uid: "uid-admin", name: "Ana Admin", email: ADMIN_MODA_EMAIL, roleRaw: "ADMIN", sellerCode: "ADM123", catalogCode: "ADM123" })
    );
    await db.collection("stores").doc(storeId).collection("members").doc("mem_seller_1").set(
      buildMemberDoc(storeId, { uid: "uid-s1", name: "Camila", email: SELLER_MODA_EMAIL, roleRaw: "SELLER", sellerCode: "CAMI78", catalogCode: "CAMI78" })
    );
  });
  const ownerDb = testEnv.authenticatedContext("uid-owner", { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext("uid-admin", { email: ADMIN_MODA_EMAIL, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-s1", { email: SELLER_MODA_EMAIL, email_verified: true }).firestore();
  const outsiderDb = testEnv.authenticatedContext("uid-outsider", { email: "intruso.branding@gmail.com", email_verified: true }).firestore();
  const superDb = testEnv.authenticatedContext("uid-super", { email: SUPERUSER_EMAIL, email_verified: true }).firestore();

  const validBranding = (overrides = {}) => ({
    storeId,
    modeRaw: "LOGO_AND_NAME",
    customPhrase: "Hecho con amor",
    headerLogoUri: "",
    watermarkLogoUri: "",
    fillerLogoUri: "",
    colorVariantRaw: "AUTO",
    autoCropMargins: true,
    removeWhiteBg: true,
    whiteBgThreshold: 245,
    shapeRaw: "HANG_TAG",
    backgroundRaw: "GLASS",
    borderColorModeRaw: "STORE_PRIMARY",
    borderWidthPx: 2,
    softShadow: true,
    innerPaddingPercent: 10,
    applyShapeToHeader: true,
    posXPercent: 92,
    posYPercent: 8,
    sizePercent: 16,
    opacityPercent: 80,
    scopeRaw: "BOTH",
    centerSealSizePercent: 22,
    centerSealXPercent: 50,
    centerSealYPercent: 50,
    fillEmptyWithBrand: true,
    presetRaw: "HANG_TAG",
    applyToSocialPosts: true,
    applyToPdfCatalog: true,
    applyToWebCatalog: true,
    updatedAtMs: Date.now(),
    updatedAt: pastDate(100),
    ...overrides,
  });

  const ref = (db) => db.collection("stores").doc(storeId).collection("settings").doc("branding");

  // Seller CANNOT create or update branding
  await assertFails(ref(sellerDb).set(validBranding()));
  // Outsider CANNOT read or write branding
  await assertFails(ref(outsiderDb).get());
  await assertFails(ref(outsiderDb).set(validBranding()));

  // Invalid phrase > 40 chars rejected
  await assertFails(ref(ownerDb).set(validBranding({ customPhrase: "x".repeat(41) })));
  // Invalid whiteBgThreshold rejected
  await assertFails(ref(ownerDb).set(validBranding({ whiteBgThreshold: 120 })));
  // Invalid sizePercent rejected
  await assertFails(ref(ownerDb).set(validBranding({ sizePercent: 80 })));
  // Invalid opacityPercent rejected
  await assertFails(ref(ownerDb).set(validBranding({ opacityPercent: 5 })));
  // Invalid shape rejected
  await assertFails(ref(ownerDb).set(validBranding({ shapeRaw: "STAR" })));

  // Owner creates valid branding, Admin updates, Seller can read
  await assertSucceeds(ref(ownerDb).set(validBranding()));
  await assertSucceeds(ref(adminDb).update({ sizePercent: 20, presetRaw: "CUSTOM", updatedAt: pastDate(50) }));
  await assertSucceeds(ref(sellerDb).get());
  // Owner/Admin/Seller cannot delete branding; only Superuser can
  await assertFails(ref(ownerDb).delete());
  await assertFails(ref(sellerDb).delete());

  // public_catalog accepts optional publicLogo (data URI <= 42k) and watermark map
  const catRef = (db) => db.collection("public_catalog").doc(storeId);
  const baseCatalog = (extra = {}) => ({
    storeId,
    storeCode: "MODA01",
    name: "Tienda Moda",
    active: true,
    publicCatalogEnabled: true,
    expiresAtMs: Date.now() + 86400000,
    publicSellers: {},
    ownerWhatsapp: "5491112345678",
    items: [],
    watermarkEnabled: true,
    updatedAtMs: Date.now(),
    updatedAt: pastDate(20),
    ...extra,
  });

  // Invalid publicLogo scheme rejected
  await assertFails(catRef(ownerDb).set(baseCatalog({ publicLogo: "javascript:alert(1)" })));
  // Invalid watermark enum rejected
  await assertFails(catRef(ownerDb).set(baseCatalog({ watermark: { shape: "TRIANGLE" } })));
  // Valid publicLogo + watermark accepted
  await assertSucceeds(catRef(ownerDb).set(baseCatalog({
    publicLogo: "data:image/png;base64,iVBORw0KGgo=",
    watermark: {
      enabled: true,
      mode: "LOGO",
      phrase: "",
      colorVariant: "AUTO",
      shape: "CIRCLE",
      background: "WHITE",
      borderColorMode: "STORE_PRIMARY",
      borderWidthPx: 2,
      softShadow: true,
      innerPaddingPercent: 10,
      posX: 92,
      posY: 8,
      size: 16,
      opacity: 80,
      preset: "ROUND_SEAL",
    },
  })));

  await assertSucceeds(ref(superDb).delete());
});

test("45. Installment plan validation and seller/manager permissions on sales", async () => {
  const storeId = "store_moda";
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("stores").doc(storeId).set(buildStoreDoc(storeId));
    await db.collection("stores").doc(storeId).collection("sales").doc("s_inst").set({
      storeId,
      sellerId: "mem_seller",
      sellerEmail: SELLER_MODA_EMAIL,
      sellerName: "Camila",
      itemsSummary: "1x Tapado",
      totalAmount: 10000,
      amountPaid: 0,
      balancePending: 10000,
      paymentStatusRaw: "PENDIENTE",
      sellerProfitEarned: 1000,
      createdAtMs: Date.now() - 5000,
      createdAt: pastDate(5000),
      updatedAt: pastDate(5000),
    });
  });

  const ownerDb = testEnv.authenticatedContext("uid-owner", { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-s1", { email: SELLER_MODA_EMAIL, email_verified: true }).firestore();
  const otherSellerDb = testEnv.authenticatedContext("uid-s2", { email: "otro@moda.com", email_verified: true }).firestore();
  const saleRef = (db) => db.collection("stores").doc(storeId).collection("sales").doc("s_inst");

  const now = Date.now();
  const validPlan = (extra = {}) => ({
    count: 2,
    frequencyRaw: "MONTHLY",
    downPayment: 0,
    surchargeAmount: 0,
    firstDueAtMs: now + 86400000,
    items: [
      { number: 1, dueAtMs: now + 86400000, amount: 5000 },
      { number: 2, dueAtMs: now + 86400000 * 31, amount: 5000 },
    ],
    createdAtMs: now,
    createdBy: SELLER_MODA_EMAIL,
    ...extra,
  });

  // Invalid sum rejected
  await assertFails(saleRef(sellerDb).update({
    installmentPlan: validPlan({ items: [{ number: 1, dueAtMs: now + 86400000, amount: 4000 }, { number: 2, dueAtMs: now + 86400000 * 31, amount: 4000 }] }),
    updatedAtMs: now,
    updatedAt: pastDate(100),
  }));
  // Non-increasing due dates rejected
  await assertFails(saleRef(sellerDb).update({
    installmentPlan: validPlan({ items: [{ number: 1, dueAtMs: now + 86400000 * 10, amount: 5000 }, { number: 2, dueAtMs: now + 86400000 * 5, amount: 5000 }] }),
    updatedAtMs: now,
    updatedAt: pastDate(100),
  }));
  // Another seller denied
  await assertFails(saleRef(otherSellerDb).update({
    installmentPlan: validPlan(),
    updatedAtMs: now,
    updatedAt: pastDate(100),
  }));
  // Own seller creates valid plan before collections
  await assertSucceeds(saleRef(sellerDb).update({
    installmentPlan: validPlan(),
    updatedAtMs: now,
    updatedAt: pastDate(100),
  }));
  // Seller cannot overwrite existing plan; Owner can
  await assertFails(saleRef(sellerDb).update({
    installmentPlan: validPlan({ surchargeAmount: 500, items: [{ number: 1, dueAtMs: now + 86400000, amount: 5250 }, { number: 2, dueAtMs: now + 86400000 * 31, amount: 5250 }] }),
    updatedAtMs: now + 10,
    updatedAt: pastDate(50),
  }));
  await assertSucceeds(saleRef(ownerDb).update({
    installmentPlan: validPlan({ surchargeAmount: 500, items: [{ number: 1, dueAtMs: now + 86400000, amount: 5250 }, { number: 2, dueAtMs: now + 86400000 * 31, amount: 5250 }] }),
    updatedAtMs: now + 20,
    updatedAt: pastDate(20),
  }));
});

test("46. Store settings/paymentInfo enforces member read and manager-only write", async () => {
  const storeId = "store_moda";
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("stores").doc(storeId).set(buildStoreDoc(storeId));
  });

  const ownerDb = testEnv.authenticatedContext("uid-owner", { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-s1", { email: SELLER_MODA_EMAIL, email_verified: true }).firestore();
  const anonDb = testEnv.unauthenticatedContext().firestore();
  const ref = (db) => db.collection("stores").doc(storeId).collection("settings").doc("paymentInfo");

  const valid = (extra = {}) => ({
    storeId,
    alias: "kazita.moda.mp",
    holderName: "Ana Dueña",
    bankName: "Mercado Pago",
    cbuCvu: "0000003100012345678901",
    mercadoPagoLink: "https://mpago.la/abc123",
    qrImageUri: "",
    updatedAtMs: Date.now(),
    updatedAt: pastDate(50),
    ...extra,
  });

  // Insecure non-https link rejected
  await assertFails(ref(ownerDb).set(valid({ mercadoPagoLink: "http://evil.example" })));
  // Seller cannot write
  await assertFails(ref(sellerDb).set(valid()));
  // Owner creates; Seller reads; Anon denied
  await assertSucceeds(ref(ownerDb).set(valid()));
  await assertSucceeds(ref(sellerDb).get());
  await assertFails(ref(anonDb).get());
});

test("47. Gift cards block unauthorized read, seller void, over-redeem, expired/voided, and double redeem", async () => {
  const storeId = "store_moda";
  const code = "9K4M2P7X8R";
  const expiredCode = "8H3N5Q7W9Z";
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("stores").doc(storeId).set(buildStoreDoc(storeId));
  });

  const ownerDb = testEnv.authenticatedContext("uid-owner", { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-s1", { email: SELLER_MODA_EMAIL, email_verified: true }).firestore();
  const anonDb = testEnv.unauthenticatedContext().firestore();
  const cardRef = (db, c = code) => db.collection("stores").doc(storeId).collection("gift_cards").doc(c);
  const redRef = (db, c, rId) => cardRef(db, c).collection("redemptions").doc(rId);

  const now = Date.now();
  const cardDoc = (extra = {}) => ({
    storeId,
    amount: 10000,
    balance: 10000,
    expiresAtMs: now + 86400000 * 30,
    statusRaw: "ACTIVE",
    originSaleId: "sale_gc_1",
    buyerName: "Lucía",
    recipientName: "Sofía",
    createdByUid: "uid-s1",
    createdByEmail: SELLER_MODA_EMAIL,
    createdByName: "Camila",
    createdAtMs: now,
    updatedAtMs: now,
    createdAt: pastDate(50),
    updatedAt: pastDate(50),
    ...extra,
  });

  // Seller creates valid gift card
  await assertSucceeds(cardRef(sellerDb).set(cardDoc()));
  // Outsider / public cannot read
  await assertFails(cardRef(anonDb).get());
  // Member can read
  await assertSucceeds(cardRef(sellerDb).get());
  // Seller CANNOT void
  await assertFails(cardRef(sellerDb).update({
    statusRaw: "VOIDED",
    voidedAtMs: now,
    voidedBy: SELLER_MODA_EMAIL,
    voidReason: "Intento vendedor",
    updatedAtMs: now,
    updatedAt: pastDate(20),
  }));

  // Direct balance decrease WITHOUT matching redemption doc is rejected
  await assertFails(cardRef(sellerDb).update({
    balance: 5000,
    statusRaw: "ACTIVE",
    lastRedemptionId: "red_missing",
    updatedAtMs: now,
    updatedAt: pastDate(20),
  }));

  // Atomic redemption of 4000 leaves 6000
  const batch1 = sellerDb.batch();
  batch1.update(cardRef(sellerDb), {
    balance: 6000,
    statusRaw: "ACTIVE",
    lastRedemptionId: "red_1",
    updatedAtMs: now + 10,
    updatedAt: pastDate(10),
  });
  batch1.set(redRef(sellerDb, code, "red_1"), {
    storeId,
    code,
    saleId: "s_1",
    amount: 4000,
    balanceAfter: 6000,
    redeemedByUid: "uid-s1",
    redeemedByEmail: SELLER_MODA_EMAIL,
    redeemedByName: "Camila",
    createdAtMs: now + 10,
    createdAt: pastDate(10),
  });
  await assertSucceeds(batch1.commit());

  // Reusing same redemptionId ("double redeem") rejected
  const batchDup = sellerDb.batch();
  batchDup.update(cardRef(sellerDb), {
    balance: 2000,
    statusRaw: "ACTIVE",
    lastRedemptionId: "red_1",
    updatedAtMs: now + 20,
    updatedAt: pastDate(5),
  });
  batchDup.set(redRef(sellerDb, code, "red_1"), {
    storeId,
    code,
    saleId: "s_dup",
    amount: 4000,
    balanceAfter: 2000,
    redeemedByUid: "uid-s1",
    redeemedByEmail: SELLER_MODA_EMAIL,
    redeemedByName: "Camila",
    createdAtMs: now + 20,
    createdAt: pastDate(5),
  });
  await assertFails(batchDup.commit());

  // Redeem > remaining balance (negative balance) rejected
  const batchOver = sellerDb.batch();
  batchOver.update(cardRef(sellerDb), {
    balance: -100,
    statusRaw: "USED",
    lastRedemptionId: "red_over",
    updatedAtMs: now + 20,
    updatedAt: pastDate(5),
  });
  batchOver.set(redRef(sellerDb, code, "red_over"), {
    storeId,
    code,
    saleId: "s_over",
    amount: 6100,
    balanceAfter: -100,
    redeemedByUid: "uid-s1",
    redeemedByEmail: SELLER_MODA_EMAIL,
    redeemedByName: "Camila",
    createdAtMs: now + 20,
    createdAt: pastDate(5),
  });
  await assertFails(batchOver.commit());

  // Expired gift card cannot be redeemed
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("stores").doc(storeId).collection("gift_cards").doc(expiredCode).set(
      cardDoc({ expiresAtMs: now - 86400000 })
    );
  });
  const batchExp = sellerDb.batch();
  batchExp.update(cardRef(sellerDb, expiredCode), {
    balance: 0,
    statusRaw: "USED",
    lastRedemptionId: "red_exp",
    updatedAtMs: now,
    updatedAt: pastDate(5),
  });
  batchExp.set(redRef(sellerDb, expiredCode, "red_exp"), {
    storeId,
    code: expiredCode,
    saleId: "s_exp",
    amount: 10000,
    balanceAfter: 0,
    redeemedByUid: "uid-s1",
    redeemedByEmail: SELLER_MODA_EMAIL,
    redeemedByName: "Camila",
    createdAtMs: now,
    createdAt: pastDate(5),
  });
  await assertFails(batchExp.commit());

  // Owner voids active card; subsequent redeem rejected
  await assertSucceeds(cardRef(ownerDb).update({
    statusRaw: "VOIDED",
    voidedAtMs: now + 50,
    voidedBy: OWNER_MODA_EMAIL,
    voidReason: "Error de carga",
    updatedAtMs: now + 50,
    updatedAt: pastDate(5),
  }));
  const batchVoid = sellerDb.batch();
  batchVoid.update(cardRef(sellerDb), {
    balance: 0,
    statusRaw: "USED",
    lastRedemptionId: "red_after_void",
    updatedAtMs: now + 60,
    updatedAt: pastDate(2),
  });
  batchVoid.set(redRef(sellerDb, code, "red_after_void"), {
    storeId,
    code,
    saleId: "s_void",
    amount: 6000,
    balanceAfter: 0,
    redeemedByUid: "uid-s1",
    redeemedByEmail: SELLER_MODA_EMAIL,
    redeemedByName: "Camila",
    createdAtMs: now + 60,
    createdAt: pastDate(2),
  });
  await assertFails(batchVoid.commit());
});

test("48. Product variants: manager CRUD, private cost isolation, concurrent multi-variant sale, negative stock & delta guards", async () => {
  const storeId = "store_variants_sec";
  const productId = "prod_remera_v1";
  const varM = "v_negro_m";
  const varL = "v_negro_l";
  const now = Date.now() - 1000;
  const ownerDb = testEnv.authenticatedContext("uid-v-owner", { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-v-seller", { email: SELLER_MODA_EMAIL, email_verified: true }).firestore();

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    await adminDb.collection("stores").doc(storeId).set({
      ...buildStoreDoc(storeId),
      adminEmails: [],
      sellerEmails: [SELLER_MODA_EMAIL],
      memberEmails: [OWNER_MODA_EMAIL, SELLER_MODA_EMAIL],
      currentAdminsCount: 0,
      currentSellersCount: 1,
      sellersCanRegisterReturns: false,
    });
    await adminDb.collection("stores").doc(storeId).collection("products").doc(productId).set({
      storeId,
      name: "Remera Oversize",
      category: "Indumentaria",
      photoUrl: "",
      detectedColors: [],
      stock: 10,
      inStock: true,
      minStock: 2,
      salePrice: 18500,
      commission: { type: "FIXED", value: 0, enabled: false },
      fixedSellerProfit: 0,
      visible: true,
      allowPreOrderWithoutStock: false,
      lowStockAlertSent: false,
      active: true,
      hasVariants: true,
      variantAttributes: [{ name: "Talle", values: ["M", "L"] }, { name: "Color", values: ["Negro"] }],
      variantCount: 2,
      updatedAtMs: now,
      createdAt: pastDate(60),
      updatedAt: pastDate(60),
    });
  });

  const prodRef = (db) => db.collection("stores").doc(storeId).collection("products").doc(productId);
  const varRef = (db, vid) => prodRef(db).collection("variants").doc(vid);
  const baseVariant = (vid, talle, stock) => ({
    storeId,
    productId,
    attrs: { Talle: talle, Color: "Negro" },
    label: `Negro · ${talle}`,
    stock,
    visible: true,
    photoUrl: "",
    deleted: false,
    deletedAtMs: 0,
    deletedBy: "",
    updatedAtMs: now,
    updatedAt: pastDate(30),
  });

  // Owner creates 2 variants and private cost override
  await assertSucceeds(varRef(ownerDb, varM).set(baseVariant(varM, "M", 5)));
  await assertSucceeds(varRef(ownerDb, varL).set(baseVariant(varL, "L", 5)));
  await assertSucceeds(
    varRef(ownerDb, varM).collection("private").doc("cost").set({
      unitCost: 9500,
      updatedAtMs: now,
      updatedAt: pastDate(30),
    })
  );

  // Public variant doc forbids unitCost/cost
  await assertFails(
    varRef(ownerDb, "v_bad_cost").set({ ...baseVariant("v_bad_cost", "XL", 2), unitCost: 9000 })
  );

  // Seller can read visible variants, CANNOT read private/cost
  await assertSucceeds(varRef(sellerDb, varM).get());
  await assertFails(varRef(sellerDb, varM).collection("private").doc("cost").get());

  // Seller can sell 2 variants atomically in the same batch (5->4, 5->4, product 10->8)
  const saleBatch = sellerDb.batch();
  saleBatch.update(varRef(sellerDb, varM), { stock: 4, updatedAtMs: now + 10, updatedAt: pastDate(10) });
  saleBatch.update(varRef(sellerDb, varL), { stock: 4, updatedAtMs: now + 10, updatedAt: pastDate(10) });
  saleBatch.update(prodRef(sellerDb), { stock: 8, inStock: true, updatedAtMs: now + 10, updatedAt: pastDate(10) });
  await assertSucceeds(saleBatch.commit());

  // Seller CANNOT decrement variant into negative stock
  const negBatch = sellerDb.batch();
  negBatch.update(varRef(sellerDb, varM), { stock: -1, updatedAtMs: now + 20, updatedAt: pastDate(5) });
  negBatch.update(prodRef(sellerDb), { stock: 3, inStock: true, updatedAtMs: now + 20, updatedAt: pastDate(5) });
  await assertFails(negBatch.commit());

  // Seller CANNOT edit variant price or visible
  await assertFails(
    varRef(sellerDb, varM).update({ priceOverride: 100, updatedAtMs: now + 30, updatedAt: pastDate(5) })
  );
  await assertFails(
    varRef(sellerDb, varM).update({ visible: false, updatedAtMs: now + 30, updatedAt: pastDate(5) })
  );

  // Seller CANNOT decrement variant by 2 while only reducing parent product by 1
  const mismatchBatch = sellerDb.batch();
  mismatchBatch.update(varRef(sellerDb, varM), { stock: 2, updatedAtMs: now + 40, updatedAt: pastDate(2) });
  mismatchBatch.update(prodRef(sellerDb), { stock: 7, inStock: true, updatedAtMs: now + 40, updatedAt: pastDate(2) });
  await assertFails(mismatchBatch.commit());
});

test('49. Payment methods settings, sale adjustment bounds, and public_catalog paymentBenefits', async () => {
  const storeId = 'store_moda';
  const now = Date.now();

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection('stores').doc(storeId).set(buildStoreDoc(storeId));
  });

  const ownerDb = testEnv.authenticatedContext('uid-owner', { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext('uid-s1', { email: SELLER_MODA_EMAIL, email_verified: true }).firestore();
  const pmRef = (db) => db.doc(`stores/${storeId}/settings/paymentMethods`);

  const validMethods = [
    {
      id: 'EFECTIVO',
      name: 'Efectivo',
      baseMethodRaw: 'EFECTIVO',
      enabled: true,
      adjustmentTypeRaw: 'DISCOUNT',
      percent: 10,
      minPurchase: 0,
      label: '10% off en efectivo',
      stackableWithPromos: true,
    },
    {
      id: 'CREDITO',
      name: 'Credito',
      baseMethodRaw: 'TARJETA',
      enabled: true,
      adjustmentTypeRaw: 'SURCHARGE',
      percent: 15,
      minPurchase: 0,
      label: '15% recargo credito',
      stackableWithPromos: true,
    },
  ];
  const validDoc = {
    storeId,
    methods: validMethods,
    includeAdjustmentInCommission: false,
    receiptBankInfoVisibilityRaw: 'ONLY_IF_BALANCE_PENDING',
    updatedAtMs: now,
    updatedAt: pastDate(2),
  };

  // Owner can save valid paymentMethods
  await assertSucceeds(pmRef(ownerDb).set(validDoc));
  // Seller can read, CANNOT write
  await assertSucceeds(pmRef(sellerDb).get());
  await assertFails(pmRef(sellerDb).set(validDoc));
  // Reject percent > 50
  await assertFails(
    pmRef(ownerDb).set({
      ...validDoc,
      methods: [{ ...validMethods[0], percent: 55 }],
    })
  );
  // Reject > 10 methods
  await assertFails(
    pmRef(ownerDb).set({
      ...validDoc,
      methods: Array.from({ length: 11 }, (_, idx) => ({ ...validMethods[0], id: `M${idx}` })),
    })
  );

  // Valid sale with 10% cash discount (10000 - 1000 = 9000)
  const baseSale = {
    storeId,
    sellerId: 'm_s1',
    sellerEmail: SELLER_MODA_EMAIL,
    sellerName: 'Vende PM',
    itemsSummary: '1x Remera',
    paymentMethodRaw: 'EFECTIVO',
    paymentStatusRaw: 'PAGADA',
    sellerProfitEarned: 500,
    createdAtMs: now,
    updatedAtMs: now,
    createdAt: pastDate(2),
    updatedAt: pastDate(2),
  };
  await assertSucceeds(
    ownerDb.doc(`stores/${storeId}/sales/s_ok`).set({
      ...baseSale,
      totalAmount: 9000,
      amountPaid: 9000,
      balancePending: 0,
      paymentMethodId: 'EFECTIVO',
      paymentMethodLabel: 'Efectivo',
      paymentAdjustment: -1000,
    })
  );
  // Reject sale discount exceeding configured 10% (base 10000, adj -2500 = 25%)
  await assertFails(
    ownerDb.doc(`stores/${storeId}/sales/s_bad_disc`).set({
      ...baseSale,
      totalAmount: 7500,
      amountPaid: 7500,
      balancePending: 0,
      paymentMethodId: 'EFECTIVO',
      paymentMethodLabel: 'Efectivo',
      paymentAdjustment: -2500,
    })
  );

  // public_catalog paymentBenefits <= 6 allowed, > 6 denied
  const basePub = {
    storeId,
    storeCode: 'MODA01',
    name: 'Tienda PM',
    active: true,
    expiresAtMs: now + 86400000,
    publicSellers: {},
    ownerWhatsapp: '',
    items: [],
    updatedAtMs: now,
    updatedAt: pastDate(2),
  };
  const benefit = { id: 'EFECTIVO', method: 'Efectivo', type: 'DISCOUNT', percent: 10, label: '10% off efectivo' };
  await assertSucceeds(ownerDb.doc(`public_catalog/${storeId}`).set({ ...basePub, paymentBenefits: [benefit] }));
  await assertFails(
    ownerDb.doc(`public_catalog/${storeId}`).set({
      ...basePub,
      paymentBenefits: Array.from({ length: 7 }, () => benefit),
    })
  );
});












