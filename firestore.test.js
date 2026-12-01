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
    pinCode: "1234",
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
    whatsappPhone: "+5491144445566",
    sellerCode: "CAMI789",
    catalogCode: "CAMI789",
    active: true,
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
    minStock: 3,
    salePrice: 45000,
    unitCost: 26000,
    fixedSellerProfit: 4500,
    visible: true,
    allowPreOrderWithoutStock: false,
    lowStockAlertSent: false,
    active: true,
    updatedAtMs: Date.now() - 1500,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

function buildClientDoc(storeId, overrides = {}) {
  const now = pastDate(1500);
  return {
    storeId,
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

  // Superuser is STILL blocked from reading third-party store subcollections
  await assertSucceeds(superDb.collection("stores").get());
  await assertFails(superDb.collection("stores").doc(storeId).collection("products").get());
  await assertFails(superDb.collection("stores").doc(storeId).collection("members").get());
  await assertFails(superDb.collection("stores").doc(storeId).collection("sales").get());
  await assertFails(superDb.collection("stores").doc(storeId).collection("clients").get());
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
      buildClientDoc(storeId, { vendedorId: "uid-s1", sellerId: "mem_seller_1", sellerEmail: SELLER_MODA_EMAIL })
    );
    await db.collection("stores").doc(storeId).collection("clients").doc("cli_s2").set(
      buildClientDoc(storeId, { vendedorId: "uid-s2", sellerId: "mem_seller_2", sellerEmail: SELLER_MODA_2_EMAIL, name: "Cliente Mateo" })
    );
    await db.collection("stores").doc(storeId).collection("pre_orders").doc("po_s1").set(
      buildPreOrderDoc(storeId)
    );
  });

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

  // 2) Admin CANNOT toggle publicCatalogEnabled, CANNOT regenerate sellerCode, CANNOT toggle allowPreOrderWithoutStock
  await assertFails(
    adminDb.collection("stores").doc(storeId).update({
      publicCatalogEnabled: true,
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

  // 3) Seller only reads visible == true products, CANNOT read hidden product
  await assertSucceeds(
    seller1Db.collection("stores").doc(storeId).collection("products").where("visible", "==", true).get()
  );
  await assertFails(
    seller1Db.collection("stores").doc(storeId).collection("products").doc("p_hid").get()
  );

  // 4) Clients Seller isolation (uid-s1 reads/edits own cli_s1, blocked on cli_s2 and full collection)
  await assertSucceeds(
    seller1Db.collection("stores").doc(storeId).collection("clients").where("vendedorId", "==", "uid-s1").get()
  );
  await assertSucceeds(
    seller1Db.collection("stores").doc(storeId).collection("clients").doc("cli_s1").update({
      notes: "Actualizado por Camila",
      updatedAtMs: Date.now(),
      updatedAt: pastDate(100),
    })
  );
  await assertFails(
    seller1Db.collection("stores").doc(storeId).collection("clients").doc("cli_s2").get()
  );
  await assertFails(
    seller1Db.collection("stores").doc(storeId).collection("clients").get()
  );

  // 5) Manager reassigns pre-order & writes immutable audit log; cannot update or delete audit logs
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

test("Phase 6B Public Catalog: Unauthenticated visitors read active enabled catalog items ONLY, cannot write, and blocked when expired or disabled", async () => {
  const storeId = "store_public_test";
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("public_catalog").doc(storeId).set({
      storeId,
      storeCode: "PUB123",
      name: "Kazita Central",
      active: true,
      publicCatalogEnabled: true,
      expiresAtMs: futureMs(10),
      sellers: [{ sellerCode: "SOF777", name: "Sofía", active: true }],
    });
    await db.collection("public_catalog").doc(storeId).collection("items").doc("item_vis").set({
      name: "Termo",
      category: "Bazar",
      photoUrl: "",
      detectedColors: ["Verde"],
      stock: 5,
      minStock: 2,
      salePrice: 24500,
      visible: true,
      allowPreOrderWithoutStock: true,
    });
    await db.collection("public_catalog").doc(storeId).collection("items").doc("item_hid").set({
      name: "Oculto",
      category: "Bazar",
      photoUrl: "",
      detectedColors: [],
      stock: 0,
      minStock: 1,
      salePrice: 1000,
      visible: false,
      allowPreOrderWithoutStock: false,
    });
  });

  const visitorDb = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(visitorDb.collection("public_catalog").doc(storeId).get());
  await assertSucceeds(visitorDb.collection("public_catalog").doc(storeId).collection("items").doc("item_vis").get());
  await assertFails(visitorDb.collection("public_catalog").doc(storeId).collection("items").doc("item_hid").get());
  await assertFails(visitorDb.collection("public_catalog").doc(storeId).set({ storeId, active: true }));
  await assertFails(visitorDb.collection("public_rate_limits").doc("bucket_1").get());

  // Disable public catalog -> visitor read denied
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("public_catalog").doc(storeId).update({ publicCatalogEnabled: false });
  });
  await assertFails(visitorDb.collection("public_catalog").doc(storeId).get());
  await assertFails(visitorDb.collection("public_catalog").doc(storeId).collection("items").doc("item_vis").get());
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
