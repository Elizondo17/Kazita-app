# Arquitectura de Kazita

Documento de referencia para la app Android Kazita (plan **Firebase Spark**, sin Cloud Functions), el catálogo web estático y los workflows de publicación.

---

## 1. Arquitectura y estructura

- **Android (`app/src/main/java/com/example/`):**
  - `data/model/KazitaModels.kt` — Modelos de dominio, motor único de precios (`resolveEffectivePriceForOffer`, `evaluateCartPricing`), comisiones (`resolveSaleCommission`), formateadores de fechas/códigos (`formatShortDate`, `formatDateTimeShort`, `formatTimeShort`, `formatShortCodeDateStamp`, `buildStorePaymentReceiptNumber`), cartel QR y recibos.
  - `data/repository/KazitaFirestoreRepository.kt` — Integración con Firebase Auth (Google vía Credential Manager) y Cloud Firestore con persistencia local y manejo de errores.
  - `data/repository/KazitaLocalSandboxStore.kt` — Persistencia local (DataStore / caché local offline).
  - `ui/viewmodel/KazitaViewModel.kt` — Estado unificado con `StateFlow` y suscripción a listeners de Firestore según rol y tienda activa.
  - `ui/screens/` — Pantallas Compose Material 3 (panel tienda, ventas, stock, promociones, devoluciones, comisiones, encargos/clientes, cierre del día, ajustes, cartel QR, plan bloqueado, panel superusuario).
  - `util/` — Generación de PDF/imágenes (`CatalogPdfGenerator`, `SaleReceiptGenerator`), ZXing QR local y utilidades de importación CSV/XLSX.
- **Web (`public/`):**
  - `index.html` — Página de descarga del APK y novedades públicas.
  - `catalogo.html` — Catálogo público conectado en lectura al documento único `public_catalog/{storeId}`, con enlaces cortos `/c/CODE` y redirección por `previousCodes`.
  - `sw.js` — Service worker para carga rápida.
- **Seguridad:**
  - `firestore.rules` — Reglas declarativas con validación estricta de esquema, roles y transiciones de estado.
  - `firestore.test.js` — Pruebas unitarias de reglas en emulador de Firestore.

---

## 2. Modelo de datos en Cloud Firestore

### Colecciones raíz

| Colección | Uso principal |
|---|---|
| `superusers/{uid}` | Listado de superusuarios verificados (`allow write: if false`). |
| `users/{uid}` | Perfil/acceso del usuario y vínculo a su tienda. |
| `owner_claims/{claimId}` | Índice de unicidad de dueño por correo normalizado. |
| `store_codes/{code}` | Mapeo de enlaces cortos permanentes `/c/CODE` hacia `storeId`. |
| `solicitudes/{id}` | Solicitudes de alta de tienda / acceso de equipo. |
| `hierarchy_requests/{id}` | Solicitudes de incorporación o rol hacia una tienda (campos inmutables protegidos en `update`). |
| `team_notifications/{id}` | Avisos globales o directos (`APP_UPDATE`, `SUPERUSER_GLOBAL`, `SUPERUSER_DIRECT`, `ACCESS_APPROVED`, `ACCESS_REJECTED` reservados para superusuario). |
| `superuser_inbox/{id}` | Bandeja operativa de superusuario. |
| `app_announcements/{id}` | Avisos de versión/mantenimiento evaluados por `versionCode` numérico. |
| `app_config/{docId}` | Configuración global: `kazita` (URL base pública), `contact`, `issuer`, `payment_info`, `plans`, `message_templates` (y `terms` latente). |
| `platform_store_notes/{storeId}` | Notas internas de superusuario por tienda. |
| `public_catalog/{storeId}` | Documento único público con `items`, `publicSellers`, `previousCodes`, `kazitaBrandHidden` y estado de vigencia. |

### Subcolecciones de `stores/{storeId}`

- `members/{memberId}` — Equipo de la tienda (rol, código de vendedor, contadores diarios cacheados, estado activo).
- `products/{productId}` y `products/{productId}/private/data` — Catálogo interno (precio, stock, ofertas) y costo privado (`unitCost`, oculto a vendedores).
- `clients/{clientId}` — Clientes, saldo a favor y contacto.
- `sales/{saleId}` y `sales/{saleId}/payments/{paymentId}` — Ventas con `promoId`/`promoDiscount` por línea y cobros parciales/anulaciones (`PAYMENT` / `VOID`).
- `pre_orders/{preOrderId}` — Encargos y señas.
- `promotions/{promoId}` — Combos fijos, llevá más pagá menos y precios por cantidad.
- `discount_codes/{codeId}` — Códigos de descuento.
- `returns/{returnId}` — Devoluciones y cambios inmutables (`update: false`).
- `commission_payouts/{payoutId}` — Liquidaciones de comisiones.
- `expenses/{expenseId}`, `cash_movements/{movementId}`, `cash_sessions/{sessionId}` — Gastos y caja (solo dueño/admin/superusuario).
- `daily/{dayKey}` — Resumen diario operativo.
- `audit_logs/{logId}` — Auditoría de acciones sensibles.
- `payments/{paymentId}` — Pagos de suscripción de la tienda (`R-aammdd-XXXX`, solo lectura para dueño/admin, escritura solo superusuario).
- `settings/poster` — Configuración compartida del cartel con QR.
- `stats/summary` — Resumen de salud operativa.
- `private/*` — Configuración privada de tienda.

### Índices

Actualmente no se requiere `firestore.indexes.json` porque las consultas en producción filtran u ordenan por un único campo auto-indexado por Firestore (`fechaMs`, `createdAtMs`, `createdAt`, `publishedAtMs`, `storeId`, `email`, `requestedByEmail`). Si se agrega un `whereEqualTo` combinado con `orderBy` en otro campo, declarar el índice compuesto en `firestore.indexes.json`.

---

## 3. Roles y permisos (resumen)

| Capacidad | Superusuario | Dueño | Admin | Vendedor |
|---|:-:|:-:|:-:|:-:|
| Panel maestro, alta/bloqueo/borrado de tiendas, pagos y recibos | Sí | No | No | No |
| Leer sus pagos/recibos de suscripción | Sí | Sí | Sí | No |
| Gestionar cupos, vencimiento, `kazitaBrandHidden` | Sí | No | No | No |
| Gestionar `ADMIN` y `SELLER` | Sí | Sí | Solo `SELLER` (sin cambiar rol) | No |
| Ver costos (`private/data`), gastos y caja | Sí | Sí | Sí | No |
| Registrar ventas y encargos propios | Sí | Sí | Sí | Sí |
| Configurar cartel QR (`settings/poster`) | Sí | Sí | Sí | Solo lectura |
| Ver catálogo público y compartir QR | Sí | Sí | Sí | Sí |

Para el detalle por colección ver [`docs/revision-general.md`](revision-general.md#3-reglas-de-seguridad-firestorerules).

---

## 4. Proceso de release, despliegue y rollback

### Workflows

- `.github/workflows/publish-apk.yml`:
  1. `verify`: ejecuta `node --test catalogo.test.mjs`, pruebas de `firestore.rules` en emulador (`firestore.test.js`) y `./gradlew :app:testDebugUnitTest`. Bloquea el release ante cualquier falla.
  2. `build-and-publish` (`needs: verify`): verifica la firma SHA-1 de `debug.keystore`, genera `app/google-services.json`, compila `:app:assembleDebug`, publica el GitHub Release (`Kazita.apk`) y dispara `deploy-pages.yml`.
- `.github/workflows/deploy-pages.yml`:
  - Se dispara manualmente (`workflow_dispatch`), desde `publish-apk.yml`, o ante cambios en `public/**`, `whats_new.json` o el propio workflow.
  - Genera `public/version.json`, actualiza novedades públicas en `public/index.html` y publica en GitHub Pages.

### Secretos requeridos en GitHub

- `DEBUG_KEYSTORE_BASE64` — Debe coincidir con la huella registrada en Firebase Auth para no romper Google Sign-In.
- `GOOGLE_SERVICES_JSON` (o `GOOGLE_SERVICES_B64`).
- `FIREBASE_SERVICE_ACCOUNT` (opcional, para Firebase App Distribution).

### Despliegue de reglas

Desde entorno autenticado con Firebase CLI:

```bash
firebase deploy --only firestore:rules
```

Ejecutar siempre antes `firestore.test.js` contra el emulador.

### Rollback

- **APK:** marcar el release anterior como *latest* en GitHub Releases (o publicar un patch con `workflow_dispatch` en `publish-apk.yml`) y volver a disparar `deploy-pages.yml` para actualizar `version.json`.
- **Sitio web:** revertir el commit en `public/` o re-ejecutar un run previo de `deploy-pages.yml`.
- **Reglas de Firestore:** revertir `firestore.rules` a la versión anterior verificada, correr `firestore.test.js` y volver a desplegar con `firebase deploy --only firestore:rules`.

---

## 5. Límites conocidos

- **Plan Spark (sin Cloud Functions):** toda lógica de negocio (cálculos, resúmenes diarios, contadores de cupo, sincronización del catálogo público) se ejecuta desde el cliente con validación estricta en `firestore.rules`.
- **Límite de 1000 expresiones en reglas:** `firestore.rules` en `members/{memberId}` llegó a rozar este límite; `canSelfAcceptTerms` se cortocircuitó en Fase 2 para evitar evaluaciones innecesarias.
- **Consumo diario Spark:** el cuello de botella actual son las **lecturas** en arranques fríos (ver [`docs/consumo-spark.md`](consumo-spark.md)).
- **Coherencia atómica en Spark:** actualizaciones de `amountPaid`/`balancePending` en ventas propias del vendedor y resúmenes diarios (`daily/{dayKey}`) dependen del cliente al no existir triggers de servidor.
- **App Distribution:** revisar discrepancia entre grupo en `app/build.gradle.kts:71` (`vendedores-kazita`) y `publish-apk.yml:211` (`kazita-tiendas`).
- **URL base de hosting:** `https://elizondo17.github.io/Kazita-app/` está como fallback por defecto en `KazitaSampleData.kt` y se puede sobreescribir en vivo desde `app_config/kazita`.
