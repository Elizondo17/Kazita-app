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

  // 1) Owner CAN toggle publicCatalogEnabled, regenerate sellerCode, and toggle allowPreOrderWithoutStock
  await assertSucceeds(
    ownerDb.collection("stores").doc(storeId).update({
      publicCatalogEnabled: false,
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

  // 2) Admin CAN toggle publicCatalogEnabled, CANNOT set removed showStockQuantityInCatalog, CANNOT regenerate sellerCode or toggle allowPreOrderWithoutStock; Seller CANNOT toggle publicCatalogEnabled
  await assertSucceeds(
    adminDb.collection("stores").doc(storeId).update({
      publicCatalogEnabled: true,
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
      publicCatalogEnabled: false,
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
  // Owner/Admin CAN delete product + private/data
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
  await assertSucceeds(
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
  // Owner & Admin can read & delete any client
  await assertSucceeds(ownerDb.collection("stores").doc(storeId).collection("clients").get());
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

test("Phase 6B Public Catalog: Public read (no login), manager-only write, and bounded unauthenticated orders creation", async () => {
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
      publicSellers: {
        SOF777: { name: "Sofía", sellerCode: "SOF777", whatsappPhone: "" },
      },
      updatedAtMs: Date.now() - 1000,
      updatedAt: pastDate(1000),
    });
    await db.collection("public_catalog").doc(storeId).collection("items").doc("item_vis").set({
      name: "Termo",
      category: "Bazar",
      photoUrl: "",
      detectedColors: ["Verde"],
      salePrice: 24500,
      stock: 6,
      inStock: true,
      availabilityStatus: "DISPONIBLE",
      visible: true,
      allowPreOrderWithoutStock: true,
      preOrderDepositAmount: 5000,
      updatedAtMs: Date.now() - 1000,
      updatedAt: pastDate(1000),
    });
  });

  const visitorDb = testEnv.unauthenticatedContext().firestore();
  const ownerDb = testEnv.authenticatedContext("uid-owner", { email: OWNER_MODA_EMAIL, email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext("uid-admin", { email: ADMIN_MODA_EMAIL, email_verified: true }).firestore();
  const sellerDb = testEnv.authenticatedContext("uid-s1", { email: SELLER_MODA_EMAIL, email_verified: true }).firestore();

  // Unauthenticated read succeeds without login
  await assertSucceeds(visitorDb.collection("public_catalog").doc(storeId).get());
  await assertSucceeds(visitorDb.collection("public_catalog").doc(storeId).collection("items").get());

  // Only Owner/Admin/Super can write public_catalog; Visitor and Seller fail
  await assertFails(visitorDb.collection("public_catalog").doc(storeId).set({ storeId, active: true }));
  await assertFails(sellerDb.collection("public_catalog").doc(storeId).update({ publicCatalogEnabled: false }));
  await assertSucceeds(
    adminDb.collection("public_catalog").doc(storeId).update({
      publicCatalogEnabled: true,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(200),
    })
  );
  await assertSucceeds(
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

  // Bounded unauthenticated order create succeeds when catalog is enabled
  const validOrder = {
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
  };
  const orderRef = visitorDb.collection("public_catalog").doc(storeId).collection("orders").doc("pub_order_1");
  await assertSucceeds(orderRef.set(validOrder));

  // Unauthenticated read, update, delete on orders MUST fail
  await assertFails(orderRef.get());
  await assertFails(visitorDb.collection("public_catalog").doc(storeId).collection("orders").get());
  await assertFails(orderRef.update({ statusRaw: "ENTREGADO" }));
  await assertFails(orderRef.delete());

  // Invalid / oversized / spoofed status order fails
  await assertFails(
    visitorDb.collection("public_catalog").doc(storeId).collection("orders").doc("pub_order_bad_1").set({
      ...validOrder,
      statusRaw: "ENTREGADO",
    })
  );
  await assertFails(
    visitorDb.collection("public_catalog").doc(storeId).collection("orders").doc("pub_order_bad_2").set({
      ...validOrder,
      quantity: 500,
    })
  );
  await assertFails(
    visitorDb.collection("public_catalog").doc(storeId).collection("orders").doc("pub_order_bad_3").set({
      ...validOrder,
      extraHackField: true,
    })
  );

  // Store Owner & Admin CAN read orders; Seller CANNOT read or update/delete orders
  await assertSucceeds(ownerDb.collection("public_catalog").doc(storeId).collection("orders").doc("pub_order_1").get());
  await assertSucceeds(adminDb.collection("public_catalog").doc(storeId).collection("orders").get());
  await assertFails(sellerDb.collection("public_catalog").doc(storeId).collection("orders").get());
  await assertFails(ownerDb.collection("public_catalog").doc(storeId).collection("orders").doc("pub_order_1").delete());

  // Disable publicCatalogEnabled -> public order create denied, while catalog metadata read stays true
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("public_catalog").doc(storeId).update({ publicCatalogEnabled: false });
  });
  await assertSucceeds(visitorDb.collection("public_catalog").doc(storeId).get());
  await assertFails(
    visitorDb.collection("public_catalog").doc(storeId).collection("orders").doc("pub_order_disabled").set(validOrder)
  );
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

  // Owner CANNOT create another OWNER in members
  const ownerBatchDenied = ownerDb.batch();
  ownerBatchDenied.update(ownerDb.collection("stores").doc(storeId), {
    ownerEmails: [OWNER_MODA_EMAIL, CO_OWNER_MODA_EMAIL],
    memberEmails: [OWNER_MODA_EMAIL, SELLER_MODA_EMAIL, CO_OWNER_MODA_EMAIL],
    currentOwnersCount: 2,
    updatedAtMs: Date.now(),
    updatedAt: pastDate(100),
  });
  ownerBatchDenied.set(ownerDb.collection("stores").doc(storeId).collection("members").doc("mem_co_owner"),
    buildMemberDoc(storeId, { uid: "", email: CO_OWNER_MODA_EMAIL, roleRaw: "OWNER", sellerCode: "OWN9999", catalogCode: "OWN9999" })
  );
  await assertFails(ownerBatchDenied.commit());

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

test("Public Catalog creation, optional preOrderDepositAmount, private pinCode isolation, and Superuser single-batch cleanup", async () => {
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

  const pubPayload = (storeId, storeCode, name, enabled) => ({
    storeId,
    storeCode,
    name,
    active: true,
    publicCatalogEnabled: enabled,
    expiresAtMs: futureMs(30),
    publicSellers: {
      CAMI789: { sellerId: "mem_s1", name: "Camila", waDigits: "" },
    },
    updatedAtMs: Date.now(),
    updatedAt: pastDate(100),
  });
  const itemPayloadWithDeposit = {
    name: "Mate Acero",
    category: "Bazar",
    photoUrl: "",
    detectedColors: ["Verde"],
    salePrice: 24500,
    stock: 4,
    inStock: true,
    availabilityStatus: "DISPONIBLE",
    visible: true,
    allowPreOrderWithoutStock: true,
    preOrderDepositAmount: 5000,
    updatedAtMs: Date.now(),
    updatedAt: pastDate(100),
  };
  const itemPayloadWithoutDeposit = {
    name: "Termo Clásico",
    category: "Bazar",
    photoUrl: "",
    detectedColors: ["Negro"],
    salePrice: 31000,
    stock: 2,
    inStock: true,
    availabilityStatus: "POCO_STOCK",
    visible: true,
    allowPreOrderWithoutStock: false,
    updatedAtMs: Date.now(),
    updatedAt: pastDate(100),
  };

  // 1) OWNER/ADMIN CANNOT write or delete showStockQuantityInCatalog or pinCode on stores/{storeId}
  await assertFails(
    ownerDb.collection("stores").doc(legacyStoreId).update({
      publicCatalogEnabled: true,
      showStockQuantityInCatalog: FieldValue.delete(),
      updatedAtMs: Date.now(),
      updatedAt: pastDate(100),
    })
  );
  await assertFails(
    ownerDb.collection("stores").doc(freshStoreId).update({
      pinCode: "9999",
      updatedAtMs: Date.now(),
      updatedAt: pastDate(100),
    })
  );

  // 2) Legacy store doc with showStockQuantityInCatalog + pinCode fails OWNER update until Superuser cleans it in 1 batch
  await assertFails(
    ownerDb.collection("stores").doc(legacyStoreId).update({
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

  // 4) After cleanup, OWNER activates public catalog on legacyStoreId WITHOUT touching showStockQuantityInCatalog or pinCode
  const ownerBatch = ownerDb.batch();
  ownerBatch.update(ownerDb.collection("stores").doc(legacyStoreId), {
    publicCatalogEnabled: true,
    updatedAtMs: Date.now(),
    updatedAt: pastDate(100),
  });
  ownerBatch.set(
    ownerDb.collection("public_catalog").doc(legacyStoreId),
    pubPayload(legacyStoreId, "LEG123", "Tienda Legacy", true)
  );
  ownerBatch.set(
    ownerDb.collection("public_catalog").doc(legacyStoreId).collection("items").doc("prod_mate_1"),
    itemPayloadWithDeposit
  );
  ownerBatch.set(
    ownerDb.collection("public_catalog").doc(legacyStoreId).collection("items").doc("prod_termo_2"),
    itemPayloadWithoutDeposit
  );
  await assertSucceeds(ownerBatch.commit());

  // Negative preOrderDepositAmount still fails
  await assertFails(
    ownerDb.collection("public_catalog").doc(legacyStoreId).collection("items").doc("prod_bad").set({
      ...itemPayloadWithDeposit,
      preOrderDepositAmount: -1,
    })
  );

  // 5) ADMIN activates public catalog on freshStoreId cleanly
  const adminBatch = adminDb.batch();
  adminBatch.update(adminDb.collection("stores").doc(freshStoreId), {
    publicCatalogEnabled: true,
    updatedAtMs: Date.now(),
    updatedAt: pastDate(100),
  });
  adminBatch.set(
    adminDb.collection("public_catalog").doc(freshStoreId),
    pubPayload(freshStoreId, "FRSH45", "Tienda Nueva", true)
  );
  adminBatch.set(
    adminDb.collection("public_catalog").doc(freshStoreId).collection("items").doc("prod_nuevo_1"),
    itemPayloadWithoutDeposit
  );
  await assertSucceeds(adminBatch.commit());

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

  // 7) SELLER CANNOT activate or create public_catalog
  const sellerBatch = sellerDb.batch();
  sellerBatch.update(sellerDb.collection("stores").doc(freshStoreId), {
    publicCatalogEnabled: false,
    updatedAtMs: Date.now(),
    updatedAt: pastDate(50),
  });
  sellerBatch.set(
    sellerDb.collection("public_catalog").doc(freshStoreId),
    pubPayload(freshStoreId, "FRSH45", "Tienda Nueva", false)
  );
  await assertFails(sellerBatch.commit());
});

test("Spark mode: numeric legacy pinCode cleanup, team_notifications ALL vs USER rules, and direct public web orders", async () => {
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
      publicSellers: {},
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

  // Subsequent owner update works cleanly without touching removed legacy fields
  await assertSucceeds(
    ownerDb.collection("stores").doc(numPinStoreId).update({
      publicCatalogEnabled: true,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(40),
    })
  );

  // team_notifications: seller reads ALL broadcast + own USER doc, can mark own USER read remotely, cannot mutate shared ALL doc
  await assertSucceeds(sellerDb.collection("team_notifications").doc("tn_all_spark").get());
  await assertFails(sellerDb.collection("team_notifications").doc("tn_all_spark").update({ read: true }));
  await assertSucceeds(sellerDb.collection("team_notifications").doc("tn_seller_direct").get());
  await assertSucceeds(sellerDb.collection("team_notifications").doc("tn_seller_direct").update({ read: true }));

  // Public catalog web writes directly to public_catalog/{storeId}/orders without Cloud Functions
  await assertSucceeds(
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

test("Spark mode: numeric legacy pinCode cleanup, team_notifications ALL vs USER rules, and direct public web orders", async () => {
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
      publicSellers: {},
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

  // Subsequent owner update works cleanly without touching removed legacy fields
  await assertSucceeds(
    ownerDb.collection("stores").doc(numPinStoreId).update({
      publicCatalogEnabled: true,
      updatedAtMs: Date.now(),
      updatedAt: pastDate(40),
    })
  );

  // team_notifications: seller reads ALL broadcast + own USER doc, can mark own USER read remotely, cannot mutate shared ALL doc
  await assertSucceeds(sellerDb.collection("team_notifications").doc("tn_all_spark").get());
  await assertFails(sellerDb.collection("team_notifications").doc("tn_all_spark").update({ read: true }));
  await assertSucceeds(sellerDb.collection("team_notifications").doc("tn_seller_direct").get());
  await assertSucceeds(sellerDb.collection("team_notifications").doc("tn_seller_direct").update({ read: true }));

  // Public catalog web writes directly to public_catalog/{storeId}/orders without Cloud Functions
  await assertSucceeds(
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



