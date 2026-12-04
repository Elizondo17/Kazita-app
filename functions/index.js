/**
 * ESTADO: NO DESPLEGADA (requiere plan Blaze de Firebase).
 * Este proyecto opera en el plan Spark (gratuito). Las funciones de limpieza,
 * avisos de vencimiento, alertas de stock bajo, encargos web y notificaciones
 * dentro de la app/locales funcionan 100% del lado cliente sin desplegar este módulo.
 */
/**
 * ESTADO: NO DESPLEGADA (requiere plan Blaze de Firebase).
 * Este proyecto opera en el plan Spark (gratuito). Las funciones de limpieza,
 * avisos de vencimiento, alertas de stock bajo, encargos web y notificaciones
 * dentro de la app/locales funcionan 100% del lado cliente sin desplegar este módulo.
 */
const { onDocumentCreated, onDocumentWritten } = require("firebase-functions/v2/firestore");
const { onSchedule } = require("firebase-functions/v2/scheduler");
const { onRequest } = require("firebase-functions/v2/https");
const admin = require("firebase-admin");
const crypto = require("crypto");

admin.initializeApp();

const DATABASE_ID = "ai-studio-android-kazita-d3b780b7-9680-4c9f-a355-0da21e62d983";
const SUPERUSER_EMAIL = "leonelizondo16@gmail.com";
const REGION = "us-central1";
const PUBLIC_PREORDER_HOURLY_LIMIT = 10;

function getDb() {
  return admin.firestore().databaseId === DATABASE_ID
    ? admin.firestore()
    : require("firebase-admin/firestore").getFirestore(admin.app(), DATABASE_ID);
}

async function getTokensByEmails(db, emails) {
  const normalized = [...new Set((emails || []).map((e) => String(e || "").trim().toLowerCase()).filter(Boolean))];
  if (normalized.length === 0) return [];
  const snap = await db.collection("user_fcm_tokens").get();
  const tokens = [];
  snap.forEach((doc) => {
    const data = doc.data() || {};
    const email = String(data.email || "").trim().toLowerCase();
    if (normalized.includes(email) && data.token) {
      tokens.push(String(data.token));
    }
  });
  return [...new Set(tokens)];
}

function sanitizeDocId(value) {
  return String(value || "").replace(/[^a-zA-Z0-9_-]/g, "_").slice(0, 100) || "empty";
}

async function sendFcmMulticast(tokens, title, body, channelId, extraData = {}) {
  const cleanTokens = [...new Set((tokens || []).filter(Boolean))];
  if (cleanTokens.length === 0) return 0;

  const message = {
    tokens: cleanTokens,
    notification: { title, body },
    data: {
      title: String(title),
      body: String(body),
      ...Object.fromEntries(Object.entries(extraData).map(([k, v]) => [k, String(v ?? "")])),
    },
    android: {
      priority: "high",
      notification: {
        channelId,
      },
    },
  };

  const response = await admin.messaging().sendEachForMulticast(message);
  return response.successCount;
}

function resolveProductAvailabilityStatus(prod, stockVal, minStockVal) {
  const stock = Number(stockVal ?? prod.stock ?? (prod.inStock === false ? 0 : 1));
  const minStock = Number(minStockVal ?? prod.minStock ?? 3);
  if (stock <= 0 || prod.inStock === false) {
    return prod.allowPreOrderWithoutStock === true ? "POR_ENCARGO" : "AGOTADO";
  }
  if (stock <= minStock) {
    return "POCO_STOCK";
  }
  return "DISPONIBLE";
}

function sanitizeWhatsappDigits(raw) {
  return String(raw || "").replace(/[^0-9]/g, "");
}

function normalizeFourDigitPin(raw) {
  const digits = String(raw || "").replace(/[^0-9]/g, "").slice(0, 4);
  return (digits || "1234").padStart(4, "0");
}

async function cleanupLegacyStoreDocument(db, storeSnap) {
  if (!storeSnap || !storeSnap.exists) return false;
  const store = storeSnap.data() || {};
  const hasShowStockQty = Object.prototype.hasOwnProperty.call(store, "showStockQuantityInCatalog");
  const hasPinCode = Object.prototype.hasOwnProperty.call(store, "pinCode");
  if (!hasShowStockQty && !hasPinCode) return false;

  const nowMs = Date.now();
  const batch = db.batch();
  const updates = {
    updatedAtMs: nowMs,
    updatedAt: admin.firestore.FieldValue.serverTimestamp(),
  };
  if (hasShowStockQty) {
    updates.showStockQuantityInCatalog = admin.firestore.FieldValue.delete();
  }
  if (hasPinCode) {
    const privateRef = storeSnap.ref.collection("private").doc("data");
    batch.set(privateRef, {
      pinCode: normalizeFourDigitPin(store.pinCode),
      updatedAtMs: nowMs,
      updatedAt: admin.firestore.FieldValue.serverTimestamp(),
    }, { merge: true });
    updates.pinCode = admin.firestore.FieldValue.delete();
  }
  batch.update(storeSnap.ref, updates);
  await batch.commit();
  return true;
}

async function rebuildPublicCatalogForStore(db, storeId) {
  const storeSnap = await db.collection("stores").doc(storeId).get();
  const publicRef = db.collection("public_catalog").doc(storeId);
  if (!storeSnap.exists) {
    await publicRef.delete().catch(() => {});
    return;
  }

  const store = storeSnap.data() || {};
  await cleanupLegacyStoreDocument(db, storeSnap);
  const isUnblocked = store.active === true &&
    (Number(store.expiresAtMs || 0) === 0 || Date.now() <= Number(store.expiresAtMs));
  const isPublicEnabled = store.publicCatalogEnabled === true && isUnblocked;

  const storeCode = String(store.storeCode || "").trim().toUpperCase();
  if (storeCode) {
    await db.collection("store_codes").doc(storeCode).set({
      storeCode,
      storeId,
      storeName: String(store.name || "Kazita"),
      ownerEmails: Array.isArray(store.ownerEmails) ? store.ownerEmails : [String(store.ownerEmail || "").toLowerCase()],
      active: store.active === true,
      updatedAt: admin.firestore.FieldValue.serverTimestamp(),
    });
  }

  // Build sanitized seller map (NEVER expose seller email, uid, or private phone unless showContactInCatalog == true)
  const membersSnap = await db.collection("stores").doc(storeId).collection("members").get();
  const publicSellers = {};
  membersSnap.forEach((doc) => {
    const m = doc.data() || {};
    const code = String(m.sellerCode || m.catalogCode || "").trim().toUpperCase();
    if (m.active === true && m.enabled !== false && code) {
      publicSellers[code] = {
        sellerId: doc.id,
        name: String(m.name || "Vendedor"),
        sellerCode: code,
        waDigits: m.showContactInCatalog === true ? sanitizeWhatsappDigits(m.whatsappPhone) : "",
        active: true,
      };
    }
  });

  await publicRef.set({
    storeId,
    storeCode,
    name: String(store.name || "Kazita"),
    active: store.active === true,
    publicCatalogEnabled: isPublicEnabled,
    expiresAtMs: Number(store.expiresAtMs || 0),
    publicSellers,
    updatedAtMs: Date.now(),
    updatedAt: admin.firestore.FieldValue.serverTimestamp(),
  });

  // Sync visible items (NEVER include unitCost, commission, or fixedSellerProfit; stock is always visible)
  const productsSnap = await db.collection("stores").doc(storeId).collection("products").get();
  const batch = db.batch();
  for (const pDoc of productsSnap.docs) {
    const p = pDoc.data() || {};
    const privateSnap = await pDoc.ref.collection("private").doc("data").get();
    const priv = privateSnap.exists ? (privateSnap.data() || {}) : {};
    const stockVal = Number(p.stock ?? priv.stock ?? (p.inStock === false ? 0 : 1));
    const minStockVal = Number(p.minStock ?? priv.minStock ?? 3);
    const inStock = stockVal > 0 && p.inStock !== false;
    const itemRef = publicRef.collection("items").doc(pDoc.id);
    const isVisible = p.active !== false && p.visible !== false && isPublicEnabled;
    const itemPayload = {
      name: String(p.name || ""),
      category: String(p.category || "General"),
      photoUrl: String(p.photoUrl || "").startsWith("http") ? String(p.photoUrl) : "",
      detectedColors: Array.isArray(p.detectedColors) ? p.detectedColors.slice(0, 6) : [],
      salePrice: Number(p.salePrice || 0),
      stock: stockVal,
      inStock,
      availabilityStatus: resolveProductAvailabilityStatus(p, stockVal, minStockVal),
      allowPreOrderWithoutStock: p.allowPreOrderWithoutStock === true,
      preOrderDepositAmount: Number(p.preOrderDepositAmount || 0),
      visible: isVisible,
      updatedAtMs: Number(p.updatedAtMs || Date.now()),
      updatedAt: admin.firestore.FieldValue.serverTimestamp(),
    };
    batch.set(itemRef, itemPayload);
  }
  await batch.commit();
}

/**
 * FASE 1 & FASE 5:
 * Al crearse o actualizar codigoTienda en /solicitudes/{solicitudId}:
 *  - Si el codigoTienda coincide con una tienda activa, asocia targetStoreId y targetOwnerEmails,
 *    y notifica únicamente al dueño de esa tienda (no al superusuario).
 *  - Si no coincide con ninguna tienda, notifica a la bandeja del superusuario y por push FCM.
 */
exports.onSolicitudWritten = onDocumentWritten(
  {
    document: "solicitudes/{solicitudId}",
    database: DATABASE_ID,
    region: REGION,
  },
  async (event) => {
    const afterSnap = event.data && event.data.after;
    if (!afterSnap || !afterSnap.exists) return;
    const solicitud = afterSnap.data() || {};
    if (solicitud.estado && solicitud.estado !== "pendiente") return;

    const beforeData = event.data.before && event.data.before.exists ? (event.data.before.data() || {}) : null;
    const prevCode = beforeData ? String(beforeData.codigoTienda || "").trim().toUpperCase() : "";
    const nextCode = String(solicitud.codigoTienda || "").trim().toUpperCase();
    if (beforeData && prevCode === nextCode) return;

    const db = getDb();
    const correo = String(solicitud.correo || "").trim().toLowerCase();
    const nombre = String(solicitud.nombre || correo);

    let matchedStoreId = String(solicitud.targetStoreId || "").trim();
    let matchedOwnerEmails = Array.isArray(solicitud.targetOwnerEmails) ? solicitud.targetOwnerEmails : [];
    let matchedStoreName = "";

    if (nextCode) {
      const codeDoc = await db.collection("store_codes").doc(nextCode).get();
      if (codeDoc.exists && codeDoc.data().active === true) {
        matchedStoreId = String(codeDoc.data().storeId || "");
        matchedStoreName = String(codeDoc.data().storeName || "");
        matchedOwnerEmails = Array.isArray(codeDoc.data().ownerEmails) ? codeDoc.data().ownerEmails : [];
      } else {
        const storesByCode = await db.collection("stores").where("storeCode", "==", nextCode).limit(1).get();
        if (!storesByCode.empty) {
          const stDoc = storesByCode.docs[0];
          const st = stDoc.data() || {};
          if (st.active === true) {
            matchedStoreId = stDoc.id;
            matchedStoreName = String(st.name || "");
            matchedOwnerEmails = Array.isArray(st.ownerEmails) ? st.ownerEmails : [String(st.ownerEmail || "").toLowerCase()];
          }
        }
      }
    }

    if (matchedStoreId && matchedOwnerEmails.length > 0) {
      if (solicitud.targetStoreId !== matchedStoreId || (solicitud.targetOwnerEmails || []).length === 0) {
        await afterSnap.ref.update({
          targetStoreId: matchedStoreId,
          targetOwnerEmails: matchedOwnerEmails,
          updatedAt: admin.firestore.FieldValue.serverTimestamp(),
        });
      }

      const ownerTitle = `Nueva solicitud para ${matchedStoreName || "tu tienda"}`;
      const ownerBody = `${nombre} (${correo}) ingresó con tu código ${nextCode}. Apruébala en Configuración > Equipo.`;
      try {
        const ownerTokens = await getTokensByEmails(db, matchedOwnerEmails);
        await sendFcmMulticast(ownerTokens, ownerTitle, ownerBody, "kazita_requests", {
          type: "STORE_ACCESS_REQUEST",
          solicitudId: event.params.solicitudId,
          storeId: matchedStoreId,
        });
      } catch (err) {
        console.error("Error enviando push al dueño de la tienda:", err);
      }
      return;
    }

    // Aviso al superusuario y dueños sin matching por código se maneja en notifySolicitudCreated (onDocumentCreated).
  }
);

/**
 * AVISOS: Cloud Function v2 al CREAR solicitudes/{solicitudId}.
 * - Siempre escribe un aviso exacto para isValidSuperuserInbox en superuser_inbox.
 * - Siempre envía push FCM al token del superusuario en user_fcm_tokens.
 * - Si la solicitud trae targetStoreId, también envía push FCM a los dueños de esa tienda.
 * No escribe stores/{id}/members, stores/{id}/audit_logs ni users/{uid}; los usuarios/dueños sincronizan sus propios docs.
 */
exports.notifySolicitudCreated = onDocumentCreated(
  {
    document: "solicitudes/{solicitudId}",
    database: DATABASE_ID,
    region: REGION,
  },
  async (event) => {
    const solicitud = event.data?.data() || {};
    const db = getDb();
    const solicitudId = String(event.params.solicitudId || event.id || "").trim();
    const correo = String(solicitud.correo || "").trim().toLowerCase();
    const nombre = String(solicitud.nombre || correo || "Solicitante").trim();
    const codigoTienda = String(solicitud.codigoTienda || "").trim().toUpperCase();
    let targetStoreId = String(solicitud.targetStoreId || "").trim();
    let targetOwnerEmails = Array.isArray(solicitud.targetOwnerEmails)
      ? solicitud.targetOwnerEmails.map((e) => String(e || "").trim().toLowerCase()).filter(Boolean)
      : [];
    let targetStoreName = "";

    // Resolver tienda si vino codigoTienda aunque targetStoreId esté vacío
    if ((!targetStoreId || targetOwnerEmails.length === 0) && codigoTienda) {
      const codeDoc = await db.collection("store_codes").doc(codigoTienda).get();
      if (codeDoc.exists && codeDoc.data().active === true) {
        targetStoreId = String(codeDoc.data().storeId || "");
        targetStoreName = String(codeDoc.data().storeName || "");
        targetOwnerEmails = Array.isArray(codeDoc.data().ownerEmails)
          ? codeDoc.data().ownerEmails.map((e) => String(e || "").trim().toLowerCase()).filter(Boolean)
          : [];
      } else {
        const storesByCode = await db.collection("stores").where("storeCode", "==", codigoTienda).limit(1).get();
        if (!storesByCode.empty) {
          const stDoc = storesByCode.docs[0];
          const st = stDoc.data() || {};
          if (st.active === true) {
            targetStoreId = stDoc.id;
            targetStoreName = String(st.name || "");
            targetOwnerEmails = [
              ...(Array.isArray(st.ownerEmails) ? st.ownerEmails : []),
              st.ownerEmail,
            ].map((e) => String(e || "").trim().toLowerCase()).filter(Boolean);
          }
        }
      }
      if (targetStoreId && targetOwnerEmails.length > 0 && event.data?.ref) {
        await event.data.ref.update({
          targetStoreId,
          targetOwnerEmails: [...new Set(targetOwnerEmails)],
          updatedAt: admin.firestore.FieldValue.serverTimestamp(),
        }).catch(() => {});
      }
    }

    const fcmData = {
      type: targetStoreId ? "STORE_ACCESS_REQUEST" : "NEW_REQUEST",
      solicitudId,
      storeId: targetStoreId,
    };

    // Si está dirigida a una tienda específica, notificar ÚNICAMENTE al dueño de esa tienda (no al superusuario).
    if (targetStoreId) {
      try {
        const storeSnap = await db.collection("stores").doc(targetStoreId).get();
        if (storeSnap.exists) {
          const store = storeSnap.data() || {};
          const owners = [
            ...(Array.isArray(store.ownerEmails) ? store.ownerEmails : []),
            store.ownerEmail,
            ...targetOwnerEmails,
          ]
            .map((e) => String(e || "").trim().toLowerCase())
            .filter(Boolean);
          const uniqueOwners = [...new Set(owners)];
          const ownerTitle = `Nueva solicitud para ${String(store.name || targetStoreName || "tu tienda").slice(0, 80)}`;
          const ownerBody = `${nombre} (${correo}) pidió acceso${codigoTienda ? ` con código "${codigoTienda}"` : ""}. Apruébala en Configuración > Equipo.`;
          const ownerTokens = await getTokensByEmails(db, uniqueOwners);
          await sendFcmMulticast(ownerTokens, ownerTitle, ownerBody, "kazita_requests", fcmData);
          return;
        }
      } catch (err) {
        console.error("Error avisando dueños de tienda targetStoreId:", targetStoreId, err);
      }
    }

    // Sin tienda asociada -> avisar al superusuario en superuser_inbox y push FCM.
    const title = "Nueva solicitud de acceso en Kazita";
    const body = codigoTienda
      ? `${nombre} (${correo}) pidió acceso con código "${codigoTienda}".`
      : `${nombre} (${correo}) pidió acceso para abrir tienda.`;

    const noticeId = `req_${sanitizeDocId(solicitudId).slice(0, 48)}_${crypto.createHash("sha256").update(solicitudId).digest("hex").slice(0, 24)}`;
    const inboxDoc = {
      type: "NEW_REQUEST",
      title: title.slice(0, 120),
      body: body.slice(0, 400),
      relatedId: solicitudId.slice(0, 120),
      relatedEmail: correo.slice(0, 120),
      read: false,
      createdAtMs: admin.firestore.Timestamp.now().toMillis(),
      createdAt: admin.firestore.FieldValue.serverTimestamp(),
    };

    try {
      await db.collection("superuser_inbox").doc(noticeId).set(inboxDoc);
    } catch (err) {
      console.error("Error guardando superuser_inbox para solicitud:", solicitudId, err);
      throw err;
    }

    try {
      const superTokens = await getTokensByEmails(db, [SUPERUSER_EMAIL]);
      await sendFcmMulticast(superTokens, title, body, "kazita_requests", fcmData);
    } catch (err) {
      console.error("Error enviando push FCM al superusuario:", err);
    }
  }
);

/**
 * FASE 6 & 6B:
 * Sincroniza catálogo público sanitizado al actualizar tienda, productos o integrantes.
 * Además:
 *  - Si un producto llega a stock <= minStock o 0 y no se envió alerta, envía push FCM a dueños/admins.
 *  - Si se repone sobre minStock, reinicia lowStockAlertSent = false.
 *  - Si un vendedor se desactiva o elimina, mueve sus encargos pendientes a Grupo General.
 */
exports.onStoreWrittenSyncPublic = onDocumentWritten(
  {
    document: "stores/{storeId}",
    database: DATABASE_ID,
    region: REGION,
  },
  async (event) => {
    await rebuildPublicCatalogForStore(getDb(), event.params.storeId);
  }
);

exports.onProductWrittenSyncAndAlert = onDocumentWritten(
  {
    document: "stores/{storeId}/products/{productId}",
    database: DATABASE_ID,
    region: REGION,
  },
  async (event) => {
    const db = getDb();
    const { storeId, productId } = event.params;
    const afterSnap = event.data && event.data.after;

    if (afterSnap && afterSnap.exists) {
      const p = afterSnap.data() || {};
      const privateSnap = await afterSnap.ref.collection("private").doc("data").get();
      const priv = privateSnap.exists ? (privateSnap.data() || {}) : {};
      const stock = Number(priv.stock ?? p.stock ?? (p.inStock === false ? 0 : 1));
      const minStock = Number(priv.minStock ?? p.minStock ?? 0);
      const alertSent = p.lowStockAlertSent === true;

      if (stock <= minStock && !alertSent && p.active !== false) {
        const storeSnap = await db.collection("stores").doc(storeId).get();
        const store = storeSnap.data() || {};
        if (store.active === true) {
          const managerEmails = [
            store.ownerEmail,
            ...(Array.isArray(store.ownerEmails) ? store.ownerEmails : []),
            ...(Array.isArray(store.adminEmails) ? store.adminEmails : []),
          ];
          const title = stock <= 0 ? `Agotado: ${p.name}` : `Poco stock: ${p.name}`;
          const body = stock <= 0
            ? `${p.name} llegó a 0 unidades en ${store.name || "tu tienda"}.`
            : `${p.name} tiene solo ${stock} u. (mínimo ${minStock}) en ${store.name || "tu tienda"}.`;

          try {
            const tokens = await getTokensByEmails(db, managerEmails);
            await sendFcmMulticast(tokens, title, body, "kazita_stock_alerts", {
              type: "LOW_STOCK_ALERT",
              storeId,
              productId,
            });
          } catch (err) {
            console.error("Error enviando alerta de faltante:", err);
          }
          await afterSnap.ref.update({ lowStockAlertSent: true });
        }
      } else if (stock > minStock && alertSent) {
        await afterSnap.ref.update({ lowStockAlertSent: false });
      }
    }

    await rebuildPublicCatalogForStore(db, storeId);
  }
);

exports.onProductPrivateWrittenSyncCatalog = onDocumentWritten(
  {
    document: "stores/{storeId}/products/{productId}/private/{docId}",
    database: DATABASE_ID,
    region: REGION,
  },
  async (event) => {
    await rebuildPublicCatalogForStore(getDb(), event.params.storeId);
  }
);

exports.onMemberWrittenSyncAndReassignPool = onDocumentWritten(
  {
    document: "stores/{storeId}/members/{memberId}",
    database: DATABASE_ID,
    region: REGION,
  },
  async (event) => {
    const db = getDb();
    const { storeId, memberId } = event.params;
    const beforeSnap = event.data && event.data.before;
    const afterSnap = event.data && event.data.after;
    const prev = beforeSnap && beforeSnap.exists ? beforeSnap.data() : null;
    const next = afterSnap && afterSnap.exists ? afterSnap.data() : null;

    const wasDeactivated = (prev && prev.active === true && next && next.active === false);
    const wasDeleted = (prev && !next);

    if (wasDeactivated || wasDeleted) {
      const poSnap = await db.collection("stores").doc(storeId).collection("pre_orders")
        .where("sellerId", "==", memberId)
        .get();
      const batch = db.batch();
      let movedCount = 0;
      poSnap.forEach((doc) => {
        const po = doc.data() || {};
        if (po.statusRaw !== "ENTREGADO") {
          movedCount++;
          batch.update(doc.ref, {
            vendedorId: "",
            sellerId: "GENERAL_POOL",
            sellerCode: "",
            sellerEmail: "general@kazita.local",
            sellerName: "Grupo General",
            reassignedBy: "SYSTEM_SELLER_DEACTIVATED",
            reassignedAtMs: Date.now(),
            updatedAtMs: Date.now(),
            updatedAt: admin.firestore.FieldValue.serverTimestamp(),
          });
        }
      });
      if (movedCount > 0) {
        const auditRef = db.collection("stores").doc(storeId).collection("audit_logs").doc();
        batch.set(auditRef, {
          storeId,
          actorUid: "SYSTEM",
          actorEmail: "system@kazita.local",
          actorRole: "SYSTEM",
          actionType: "SELLER_DEACTIVATED_POOL_MOVE",
          targetId: memberId,
          summary: `${movedCount} encargo(s) pendientes movidos al Grupo General tras desactivar/quitar a ${prev.name || memberId}.`,
          createdAtMs: Date.now(),
          createdAt: admin.firestore.FieldValue.serverTimestamp(),
        });
        await batch.commit();
      }
    }

    await rebuildPublicCatalogForStore(db, storeId);
  }
);

/**
 * FASE 6B:
 * Endpoint HTTPS público para encargos desde la página web pública del catálogo.
 * - La web pública NUNCA escribe directo en Firestore.
 * - Valida anti-spam (límite por IP/dispositivo y por hora), tienda activa/no vencida,
 *   catálogo público activo, producto visible que permite encargo sin stock y sellerCode activo.
 */
exports.createPublicPreOrder = onRequest(
  {
    region: REGION,
    cors: true,
  },
  async (req, res) => {
    if (req.method === "OPTIONS") {
      res.status(204).send("");
      return;
    }
    if (req.method !== "POST") {
      res.status(405).json({ error: "Método no permitido." });
      return;
    }

    const db = getDb();
    try {
      const payload = req.body || {};
      const storeCode = String(payload.storeCode || "").trim().toUpperCase();
      const productId = String(payload.productId || "").trim();
      const quantity = Math.max(1, Math.min(50, parseInt(payload.quantity || 1, 10) || 1));
      const customerName = String(payload.customerName || "").trim().slice(0, 80);
      const customerPhone = String(payload.customerPhone || "").trim().slice(0, 30);
      const rawSellerCode = String(payload.sellerCode || "").trim().toUpperCase();
      const notes = String(payload.notes || "").trim().slice(0, 260);
      const clientHint = String(payload.deviceId || req.headers["x-forwarded-for"] || req.ip || "anon");

      if (!storeCode || !productId || customerName.length < 2 || sanitizeWhatsappDigits(customerPhone).length < 8) {
        res.status(400).json({ error: "Completa código de tienda, producto, nombre y WhatsApp válido." });
        return;
      }

      // Anti-spam hourly rate limit per device/IP
      const hourBucket = Math.floor(Date.now() / 3_600_000);
      const ipHash = crypto.createHash("sha256").update(`${clientHint}|${storeCode}`).digest("hex").slice(0, 20);
      const limitRef = db.collection("public_rate_limits").doc(`${hourBucket}_${ipHash}`);
      const rateAllowed = await db.runTransaction(async (tx) => {
        const snap = await tx.get(limitRef);
        const count = snap.exists ? Number(snap.data().count || 0) : 0;
        if (count >= PUBLIC_PREORDER_HOURLY_LIMIT) return false;
        tx.set(limitRef, {
          count: count + 1,
          updatedAtMs: Date.now(),
        }, { merge: true });
        return true;
      });
      if (!rateAllowed) {
        res.status(429).json({ error: "Demasiados encargos enviados en la última hora. Intenta más tarde." });
        return;
      }

      // Resolve store
      const codeSnap = await db.collection("store_codes").doc(storeCode).get();
      if (!codeSnap.exists) {
        res.status(404).json({ error: "Tienda no encontrada." });
        return;
      }
      const storeId = String(codeSnap.data().storeId || "");
      const storeSnap = await db.collection("stores").doc(storeId).get();
      if (!storeSnap.exists) {
        res.status(404).json({ error: "Tienda no encontrada." });
        return;
      }
      const store = storeSnap.data() || {};
      const now = Date.now();
      if (store.active !== true || (Number(store.expiresAtMs || 0) > 0 && now > Number(store.expiresAtMs))) {
        res.status(403).json({ error: "La tienda está vencida o suspendida." });
        return;
      }
      if (store.publicCatalogEnabled !== true) {
        res.status(403).json({ error: "El catálogo público de esta tienda está desactivado." });
        return;
      }

      // Validate product
      const productSnap = await db.collection("stores").doc(storeId).collection("products").doc(productId).get();
      if (!productSnap.exists) {
        res.status(404).json({ error: "Producto no disponible." });
        return;
      }
      const product = productSnap.data() || {};
      if (product.active === false || product.visible === false || product.allowPreOrderWithoutStock !== true) {
        res.status(400).json({ error: "Este producto no permite encargos en este momento." });
        return;
      }

      // Resolve seller (or Grupo General if sellerCode is blank)
      let assignedMember = null;
      if (rawSellerCode) {
        const membersSnap = await db.collection("stores").doc(storeId).collection("members").where("active", "==", true).get();
        membersSnap.forEach((doc) => {
          const m = doc.data() || {};
          const mCode = String(m.sellerCode || m.catalogCode || "").trim().toUpperCase();
          if (mCode === rawSellerCode) {
            assignedMember = { id: doc.id, ...m };
          }
        });
        if (!assignedMember) {
          res.status(400).json({ error: "El código de vendedor ingresado no existe o ya no está activo." });
          return;
        }
      }

      const vendedorId = assignedMember ? String(assignedMember.uid || "") : "";
      const sellerId = assignedMember ? assignedMember.id : "GENERAL_POOL";
      const sellerEmail = assignedMember ? String(assignedMember.email || "general@kazita.local").toLowerCase() : "general@kazita.local";
      const sellerName = assignedMember ? String(assignedMember.name || "Vendedor") : "Grupo General";
      const sellerWhatsapp = assignedMember ? String(assignedMember.whatsappPhone || "") : "";

      const totalOrderAmount = Number(product.salePrice || 0) * quantity;
      const preOrderRef = db.collection("stores").doc(storeId).collection("pre_orders").doc(`po_${crypto.randomUUID().slice(0, 10)}`);
      const clientId = `cli_${crypto.createHash("sha1").update(`${storeId}|${sanitizeWhatsappDigits(customerPhone)}|${sellerId}`).digest("hex").slice(0, 12)}`;
      const clientRef = db.collection("stores").doc(storeId).collection("clients").doc(clientId);

      const notePrefix = "Encargo web público (requiere previa seña).";
      const combinedNotes = notes ? `${notePrefix} ${notes}`.slice(0, 300) : notePrefix;

      await db.runTransaction(async (tx) => {
        const existingClient = await tx.get(clientRef);
        const prevCount = existingClient.exists ? Number(existingClient.data().preOrderCount || 0) : 0;

        tx.set(preOrderRef, {
          storeId,
          productId,
          productName: String(product.name || ""),
          quantity,
          unitPrice: Number(product.salePrice || 0),
          fixedSellerProfitPerUnit: Number(product.fixedSellerProfit || 0),
          customerName,
          customerPhone,
          depositAmount: 0,
          totalOrderAmount,
          vendedorId,
          sellerId,
          sellerCode: rawSellerCode,
          sellerEmail,
          sellerName,
          sellerWhatsapp,
          statusRaw: "PENDIENTE_SENA",
          sourceRaw: "PUBLIC_WEB",
          reassignedBy: "",
          reassignedAtMs: 0,
          notes: combinedNotes,
          createdAtMs: now,
          updatedAtMs: now,
          createdAt: admin.firestore.FieldValue.serverTimestamp(),
          updatedAt: admin.firestore.FieldValue.serverTimestamp(),
        });

        tx.set(clientRef, {
          storeId,
          createdBy: vendedorId,
          vendedorId,
          sellerId,
          sellerEmail,
          sellerName,
          name: customerName,
          contact: customerPhone,
          notes: notes.slice(0, 300),
          preOrderCount: prevCount + 1,
          lastOrderAtMs: now,
          reassignedBy: "",
          reassignedAtMs: 0,
          createdAtMs: existingClient.exists ? Number(existingClient.data().createdAtMs || now) : now,
          updatedAtMs: now,
          createdAt: existingClient.exists ? existingClient.data().createdAt : admin.firestore.FieldValue.serverTimestamp(),
          updatedAt: admin.firestore.FieldValue.serverTimestamp(),
        });
      });

      // Notify assigned seller (or store managers if Grupo General)
      try {
        const notifyEmails = assignedMember
          ? [assignedMember.email]
          : [store.ownerEmail, ...(Array.isArray(store.ownerEmails) ? store.ownerEmails : []), ...(Array.isArray(store.adminEmails) ? store.adminEmails : [])];
        const tokens = await getTokensByEmails(db, notifyEmails);
        const title = assignedMember ? "Nuevo encargo desde tu catálogo" : "Nuevo encargo en Grupo General";
        const body = `${customerName} encargó ${quantity}x ${product.name} (requiere previa seña).`;
        await sendFcmMulticast(tokens, title, body, "kazita_preorders", {
          type: "PUBLIC_PREORDER",
          storeId,
          preOrderId: preOrderRef.id,
        });
      } catch (pushErr) {
        console.error("Error enviando push de encargo web:", pushErr);
      }

      res.status(200).json({
        ok: true,
        preOrderId: preOrderRef.id,
        sellerName,
        requiresDepositNote: "Recuerda coordinar la seña previa con el vendedor para confirmar tu encargo.",
      });
    } catch (err) {
      console.error("Error en createPublicPreOrder:", err);
      res.status(500).json({ error: "No se pudo registrar el encargo." });
    }
  }
);

/**
 * FASE 2:
 * Función programada diaria que revisa el vencimiento de cada tienda activa.
 */
exports.checkExpiringStoresDaily = onSchedule(
  {
    schedule: "every day 09:00",
    timeZone: "America/Argentina/Buenos_Aires",
    region: REGION,
  },
  async () => {
    const db = getDb();
    const nowMs = Date.now();
    const DAY_MS = 86_400_000;
    const storesSnap = await db.collection("stores").where("active", "==", true).get();

    for (const storeDoc of storesSnap.docs) {
      await cleanupLegacyStoreDocument(db, storeDoc).catch((err) => {
        console.error(`Error limpiando campos legados en tienda ${storeDoc.id}:`, err);
      });
      const store = storeDoc.data() || {};
      const expiresAtMs = Number(store.expiresAtMs || 0);
      if (expiresAtMs <= 0) continue;

      const msLeft = expiresAtMs - nowMs;
      const daysLeft = Math.ceil(msLeft / DAY_MS);
      if (daysLeft < 0 || daysLeft > 5) continue;

      const isFiveDayWindow = daysLeft <= 5 && daysLeft > 3 && Number(store.expiryNotice5dSentForMs || 0) !== expiresAtMs;
      const isThreeDayWindow = daysLeft <= 3 && daysLeft >= 0 && Number(store.expiryNotice3dSentForMs || 0) !== expiresAtMs;

      if (!isFiveDayWindow && !isThreeDayWindow) continue;

      const milestoneDays = isThreeDayWindow ? 3 : 5;
      const managerEmails = [
        store.ownerEmail,
        ...(Array.isArray(store.ownerEmails) ? store.ownerEmails : []),
        ...(Array.isArray(store.adminEmails) ? store.adminEmails : []),
      ];

      const storeTitle = `Vencimiento próximo en ${store.name}`;
      const storeBody = `Faltan ${daysLeft} día(s) para el vencimiento de tu plan en Kazita. Contacta al soporte para renovar.`;
      const superTitle = `Tienda por vencer (${milestoneDays}d): ${store.name}`;
      const superBody = `A ${store.name} (${store.ownerEmail}) le quedan ${daysLeft} día(s) de uso.`;

      try {
        const managerTokens = await getTokensByEmails(db, managerEmails);
        await sendFcmMulticast(managerTokens, storeTitle, storeBody, "kazita_expiry", {
          type: "STORE_EXPIRY",
          storeId: storeDoc.id,
          daysLeft,
        });

        await db.collection("superuser_inbox").doc(`exp_${storeDoc.id}_${milestoneDays}d_${expiresAtMs}`).set({
          type: "STORE_EXPIRING",
          title: superTitle,
          body: superBody,
          relatedId: storeDoc.id,
          relatedEmail: String(store.ownerEmail || ""),
          read: false,
          createdAtMs: nowMs,
          createdAt: admin.firestore.FieldValue.serverTimestamp(),
        });

        const superTokens = await getTokensByEmails(db, [SUPERUSER_EMAIL]);
        if (superTokens.length > 0) {
          await sendFcmMulticast(superTokens, superTitle, superBody, "kazita_expiry", {
            type: "STORE_EXPIRING",
            storeId: storeDoc.id,
            daysLeft,
          });
        }

        const updatePayload = isThreeDayWindow
          ? { expiryNotice3dSentForMs: expiresAtMs, updatedAt: admin.firestore.FieldValue.serverTimestamp() }
          : { expiryNotice5dSentForMs: expiresAtMs, updatedAt: admin.firestore.FieldValue.serverTimestamp() };
        await storeDoc.ref.update(updatePayload);
      } catch (err) {
        console.error(`Error procesando vencimiento de tienda ${storeDoc.id}:`, err);
      }
    }
  }
);

/**
 * FASE 4:
 * Push FCM para avisos de versión / comunicados.
 */
exports.onAppAnnouncementWritten = onDocumentWritten(
  {
    document: "app_announcements/{announcementId}",
    database: DATABASE_ID,
    region: REGION,
  },
  async (event) => {
    const afterSnap = event.data && event.data.after;
    if (!afterSnap || !afterSnap.exists) return;
    const data = afterSnap.data() || {};
    if (data.active !== true) return;

    const level = String(data.levelRaw || "INFORMATIVO");
    const title = String(data.title || (level === "OBLIGATORIA" ? "Actualización obligatoria de Kazita" : "Nuevo aviso de Kazita"));
    const body = String(data.message || "Revisa la nueva versión disponible de Kazita.");
    const scope = String(data.targetScope || "ALL");
    const targetStoreId = String(data.targetStoreId || "").trim();

    try {
      const topic = scope === "STORE" && targetStoreId ? `kazita_store_${targetStoreId}` : "kazita_all_stores";
      await admin.messaging().send({
        topic,
        notification: { title, body },
        data: {
          type: "APP_ANNOUNCEMENT",
          announcementId: event.params.announcementId,
          levelRaw: level,
          downloadUrl: String(data.downloadUrl || ""),
        },
        android: {
          priority: "high",
          notification: {
            channelId: "kazita_announcements",
          },
        },
      });
    } catch (err) {
      console.error("Error enviando push de aviso/actualización:", err);
    }
  }
);

exports.cleanupLegacyStoreFields = onRequest(
  {
    region: REGION,
    cors: false,
  },
  async (req, res) => {
    if (req.method !== "POST") {
      res.status(405).json({ error: "Método no permitido." });
      return;
    }
    try {
      const authHeader = String(req.headers.authorization || "");
      const idToken = authHeader.startsWith("Bearer ") ? authHeader.slice(7).trim() : "";
      if (!idToken) {
        res.status(401).json({ error: "Token requerido." });
        return;
      }
      const decoded = await admin.auth().verifyIdToken(idToken);
      const callerEmail = String(decoded.email || "").trim().toLowerCase();
      const db = getDb();
      const superSnap = await db.collection("superusers").doc(decoded.uid).get();
      if (callerEmail !== SUPERUSER_EMAIL && !superSnap.exists) {
        res.status(403).json({ error: "Solo el superusuario puede ejecutar la limpieza." });
        return;
      }
      const storesSnap = await db.collection("stores").get();
      let cleanedCount = 0;
      for (const storeDoc of storesSnap.docs) {
        if (await cleanupLegacyStoreDocument(db, storeDoc)) {
          cleanedCount++;
        }
      }
      res.status(200).json({ ok: true, cleanedStores: cleanedCount });
    } catch (err) {
      console.error("Error en cleanupLegacyStoreFields:", err);
      res.status(500).json({ error: "Error limpiando tiendas existentes." });
    }
  }
);
