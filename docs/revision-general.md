# Revisión General de Kazita — Consolidación

Fecha: 2026-12-19  
Alcance: App Android (`app/`), reglas de Firestore (`firestore.rules`), pruebas (`app/src/test/`, `firestore.test.js`, `catalogo.test.mjs`), sitio web (`public/`) y workflows de GitHub Actions (`.github/workflows/`).  
Plan objetivo: **Firebase Spark** (sin Cloud Functions).  
Regla aplicada: sin cambios de comportamiento visible ni funciones nuevas; solo diagnóstico, correcciones seguras de bajo/medio riesgo, consolidación y pruebas.

---

## Resumen ejecutivo

- **Archivos Kotlin en `app/src/main/java`:** 35 (con archivos muy grandes: `KazitaViewModel.kt` 11.131 L, `KazitaFirestoreRepository.kt` 8.645 L, `KazitaModels.kt` 7.987 L, `SuperuserMasterScreen.kt` 7.641 L).
- **Warnings de compilación detectados (línea base):** 31 warnings (`w:`) en Kotlin (`compileDebugKotlin`).
- **Pruebas (línea base):**
  - Android unitarias: `KazitaAppTest.kt` (75 tests) + `KazitaUiLaunchTest.kt` (26 tests) = **101 tests**.
  - Reglas Firestore (emulador): `firestore.test.js` = **37 tests** (37/37 OK, pero aparece aviso de límite de 1000 expresiones en `firestore.rules:1667`).
  - Catálogo web: `catalogo.test.mjs` = **8 tests** (8/8 OK).
- **Hallazgos principales por severidad:**
  - **Crítico (1):** Límite de 1000 expresiones alcanzado en `firestore.rules:1667` al evaluar `update` en `stores/{storeId}/members/{memberId}`.
  - **Alto (3):** Brecha de suplantación en `team_notifications` (`SUPERUSER_DIRECT` no bloqueado a no-superusuarios), campos inmutables no protegidos en `update` de `hierarchy_requests`, y workflow `publish-apk.yml` sin gate de pruebas antes de publicar `Kazita.apk`.
  - **Medio (9):** Subcolecciones faltantes en `collectStoreDeletionPlan`, lecturas duplicadas al iniciar app (`fetch*` + `observe*`), migraciones de arranque en cada apertura, listeners sin `.limit(...)`, errores de Flow tragados con `.catch { }`, zonas horarias mezcladas en códigos cortos (`yyMMdd`), solapamiento de triggers entre `deploy-pages.yml` y `publish-apk.yml`, discrepancia de grupos en Firebase App Distribution (`vendedores-kazita` vs `kazita-tiendas`), e inconsistencias/legado en `firestore.rules` y `firebase-blueprint.json`.
  - **Bajo (6):** Código muerto/carpetas sobrantes (`functions/`, `server/`, `app/server/`, `web_download/`, `/index.html`, `legal/`, `scripts/`), dependencia sin uso (`androidx.navigation.compose`), 59 strings sin uso en `strings.xml`, literales de URL/versión repetidos, 329 `Text("...")` literales y `contentDescription = null` (319 ocurrencias).

---

## 1. Código duplicado o muerto

| Severidad | Archivo / línea | Hallazgo | Propuesta | Estado en Fase 2 |
|---|---|---|---|---|
| **Bajo** | `functions/index.js` (938 L), `functions/package.json` | Cloud Functions no desplegadas (requieren plan Blaze; proyecto es Spark). Encabezado comentado duplicado en L1–12. Sin referencias desde el resto del repo. | Eliminar carpeta o mover a `archive/`. | **Pendiente con propuesta** (se deja en repo para no borrar código histórico sin confirmación explícita; documentado). |
| **Bajo** | `server/sync_server.py` (234 L), `app/server/sync_server.py`, `cloud_data/sales_knowledge.json` | Servidor HTTP local legado de prototipo (`Access-Control-Allow-Origin: *`, `/api/sync/*`). Solo se referencia a sí mismo (`app/server/sync_server.py:9` apunta a `web_download`). | Eliminar ambos prototipos locales. | **Pendiente con propuesta** (requiere confirmación antes de borrar carpetas). |
| **Bajo** | `web_download/index.html` (263 L), `web_download/kazita-logo.png` | Copia vieja y desactualizada de `public/index.html` (543 L). No usada por `firebase.json` ni `deploy-pages.yml`. | Eliminar `web_download/`. | **Pendiente con propuesta**. |
| **Bajo** | `/index.html` (91 L) | Plantilla raíz vieja con placeholders `__RELEASE_APK_URL__`, `__APP_VERSION_NAME__`, `__APK_SHA256__`. Sin uso en Hosting/Pages. | Eliminar `/index.html`. | **Pendiente con propuesta**. |
| **Bajo** | `/legal/`, `/scripts/` | Directorios vacíos remanentes tras la eliminación de Términos y Política de Privacidad. | Eliminar directorios vacíos con `rmdir`. | **Corregido en Fase 2**. |
| **Bajo** | `app/build.gradle.kts:123` | `implementation(libs.androidx.navigation.compose)` tiene **0 usos** en `app/src/main/`. | Comentar dependencia para reducir tamaño de APK y tiempo de build. | **Corregido en Fase 2**. |
| **Bajo** | `app/src/main/res/values/strings.xml` | **59 strings sin uso** (ej.: `pending_review_whatsapp_message`, `store_expired_access_message`, `discount_code_*`, `social_post_*`, `offer_type_*`, `team_add_owner_button`). `res/drawable`: 4 archivos, **0 sin uso**. | Limpiar en tanda dedicada tras revisar referencias dinámicas (`getIdentifier`). | **Pendiente con propuesta**. |
| **Medio** | `KazitaFirestoreRepository.kt:3473` y `KazitaFirestoreRepository.kt:605, 5041, 5142, 5186` | Lectura legada a `public_catalog/{id}/items` y migraciones de arranque (`migrateProductsPrivateAndPublicCatalog`, `cleanupLegacyStoreFieldsForStore`, `cleanupLegacyStoreFieldsAsSuperuser`). | Retirar migraciones una vez confirmado que todas las tiendas fueron migradas, o persistir flag de migración completada en DataStore. | **Pendiente con propuesta** (evita romper tiendas viejas no abiertas recientemente). |
| **Medio** | `KazitaViewModel.kt:2664`, `KazitaFirestoreRepository.kt:763`, `PreOrdersScreen.kt:171–185` | El listener `observePublicCatalogOrders` sigue abierto para dueño/admin aunque `public_catalog/{id}/orders` tiene `allow create: if false`. Sin embargo, la UI (`PreOrdersScreen.kt:182–184`) todavía muestra `pendingWebOrders` si existieran pedidos históricos. | Mantener visible para pedidos históricos pero evaluar pasar de listener en vivo a carga única con límite (`limit(50)`). | **Pendiente con propuesta** (no se altera comportamiento actual de pedidos previos). |

---

## 2. Datos (Colecciones, campos e índices)

### Inventario de colecciones usadas vs. reglas y blueprint

- **Colecciones con reglas activas y uso actual:**
  - `superusers/{uid}` (solo lectura por el mismo usuario/reglas; `write: if false`).
  - `users/{uid}` (acceso por usuario y superusuario).
  - `owner_claims/{claimId}` (unicidad de dueño por correo normalizado).
  - `store_codes/{code}` (enlaces cortos permanentes `/c/CODE` + alias para `previousCodes`).
  - `solicitudes/{id}` (altas de tiendas/acceso).
  - `hierarchy_requests/{id}` (solicitudes de alta/rol en equipo).
  - `team_notifications/{id}` (avisos globales o directos).
  - `superuser_inbox/{id}` (bandeja de entrada de superusuario).
  - `app_announcements/{id}` (avisos de versión y mantenimiento).
  - `app_config/{docId}` (`kazita`, `contact`, `issuer`, `payment_info`, `plans`, `message_templates`).
  - `platform_store_notes/{storeId}` (notas privadas de superusuario por tienda).
  - `public_catalog/{storeId}` (documento único del catálogo público con `items`, `publicSellers`, `previousCodes`, `kazitaBrandHidden`, etc.).
  - `stores/{storeId}` y sus subcolecciones:
    - `members/{memberId}`
    - `products/{productId}` y `products/{productId}/private/data` (`unitCost`)
    - `clients/{clientId}`
    - `sales/{saleId}` y `sales/{saleId}/payments/{paymentId}`
    - `pre_orders/{preOrderId}`
    - `promotions/{promoId}`
    - `discount_codes/{codeId}`
    - `returns/{returnId}`
    - `commission_payouts/{payoutId}`
    - `expenses/{expenseId}`
    - `cash_movements/{movementId}`
    - `cash_sessions/{sessionId}`
    - `daily/{dayKey}`
    - `audit_logs/{logId}`
    - `payments/{paymentId}` (pagos de suscripción de la tienda al superusuario)
    - `settings/poster` (configuración del cartel con QR)
    - `stats/summary` (salud/resumen operativo)
    - `private/*` (configuración privada de tienda)

### Hallazgos de datos y esquema

| Severidad | Archivo / línea | Hallazgo | Propuesta | Estado en Fase 2 |
|---|---|---|---|---|
| **Medio** | `firestore.rules:1595–1614` | Reglas latentes/legadas: `public_catalog/{id}/items` (`read: true`, `create/update: false`), `public_catalog/{id}/orders` (`create/update/delete: false`), `public_rate_limits/{bucketId}` (`read/write: false`). | Mantener hasta confirmar 0 documentos históricos y luego retirar `items`/`orders` si se deprecia la UI. | **Pendiente con propuesta**. |
| **Medio** | `firestore.rules:566, 577–578, 711–727, 2592–2602, 2671, 2692–2693` | Reglas latentes de `app_config/terms`, `canSelfAcceptTerms` y campos `termsAcceptedVersion`/`termsAcceptedAtMs` quedaron sin UI tras retirar Términos y Condiciones. | Evaluar retiro junto con el test #37 de `firestore.test.js` cuando se confirme que no volverá a usarse en el corto plazo. | **Pendiente con propuesta** (preserva compatibilidad con test #37 existente). |
| **Bajo** | `firestore.rules:496` | Campos legados `'pinCode'` y `'showStockQuantityInCatalog'` aún permitidos en `canManagerUpdateStoreAppearanceBody`. | Retirar tras confirmar que ninguna tienda instalada envía esos campos. | **Pendiente con propuesta**. |
| **Bajo** | `firebase-blueprint.json` | Desactualizado respecto a las colecciones más nuevas (`promotions`, `returns`, `commission_payouts`, `expenses`, `cash_movements`, `cash_sessions`, `settings/poster`, `stats/summary`, `platform_store_notes`, `app_config/issuer`, `app_config/payment_info`, `app_config/plans`, `app_config/message_templates`). | Sincronizar blueprint en próxima iteración o documentar en `docs/arquitectura.md`. | **Corregido en documentación** (`docs/arquitectura.md`). |
| **Bajo** | Raíz del repo | **No existe `firestore.indexes.json`**. Las consultas actuales (`fetchSalesInRange`, `fetchExpensesInRange`, `whereEqualTo` por `storeId` / `email` / `requestedByEmail`) usan campos simples cubiertos por índices automáticos de Firestore. | Crear `firestore.indexes.json` vacío o declarativo solo cuando se agreguen filtros compuestos (`where` + `orderBy` en campos distintos). | **Documentado** en `docs/arquitectura.md`. |

---

## 3. Reglas de seguridad (`firestore.rules`)

### Matriz de permisos por rol y colección

| Colección / ruta | Público / sin login | Usuario autenticado sin tienda | Vendedor (`SELLER`) | Admin (`ADMIN`) | Dueño (`OWNER`) | Superusuario (`SUPER`) |
|---|---|---|---|---|---|---|
| `public_catalog/{storeId}` | `get` (público) | `get` | `get` | `get`/`write` (tienda activa) | `get`/`write` (tienda activa) | Completo |
| `store_codes/{code}` | `get` (público) | `get` | `get` | `get`/gestión código | `get`/gestión código | Completo |
| `app_config/{kazita,contact,issuer,payment_info,plans,message_templates,terms}` | `get` (según doc) | `get` | `get` | `get` | `get` | Completo |
| `stores/{id}` | Denegado | Denegado | `get` si activo | `get` + apariencia/config permitida (sin cupos/vencimiento) | `get` + apariencia/config permitida (sin cupos/vencimiento) | Completo |
| `stores/{id}/members/{m}` | Denegado | Denegado | `get`/`list` propio; self-update limitado (sin rol) | `get`/`list` todos; gestiona solo `SELLER` (sin cambiar rol) | `get`/`list` todos; gestiona `ADMIN`/`SELLER` | Completo |
| `stores/{id}/products/{p}` | Denegado | Denegado | `get`/`list` visibles; decremento stock en venta | Completo (según flags de tienda) | Completo | Completo |
| `stores/{id}/products/{p}/private/data` | Denegado | Denegado | **Denegado** (sin costos) | Lectura/escritura | Lectura/escritura | Completo |
| `stores/{id}/sales/{s}` | Denegado | Denegado | Propias (crear, actualizar pago propio, ver propias) | Todas | Todas | Completo |
| `stores/{id}/sales/{s}/payments/{p}` | Denegado | Denegado | Crear `PAYMENT` en venta propia | Crear `PAYMENT`/`VOID`, borrar | Crear `PAYMENT`/`VOID`, borrar | Completo |
| `stores/{id}/daily/{dayKey}` | Denegado | Denegado | Sin lectura; `create`/`update` resumen diario | Completo lectura/escritura | Completo lectura/escritura | Completo |
| `stores/{id}/pre_orders/{po}` | Denegado | Denegado | Propios / pool según reglas | Todos | Todos | Completo |
| `stores/{id}/clients/{c}` | Denegado | Denegado | Según alcance permitido | Todos | Todos | Completo |
| `stores/{id}/promotions`, `discount_codes` | Denegado | Denegado | Lectura | Completo | Completo | Completo |
| `stores/{id}/returns`, `commission_payouts` | Denegado | Denegado | Lectura/registro acotado | Completo | Completo | Completo |
| `stores/{id}/expenses`, `cash_movements`, `cash_sessions` | Denegado | Denegado | **Denegado** | Completo | Completo | Completo |
| `stores/{id}/payments/{payId}` | Denegado | Denegado | **Denegado** | **Solo lectura** | **Solo lectura** | Completo (escribe) |
| `stores/{id}/settings/poster` | Denegado | Denegado | Lectura | Lectura/escritura | Lectura/escritura | Completo |
| `stores/{id}/stats/summary`, `platform_store_notes` | Denegado | Denegado | Denegado | Según regla | Según regla | Completo |
| `hierarchy_requests/{id}` | Denegado | Crear propio (`PENDING`) | Crear propio / leer propio | Aprobar/rechazar de su tienda | Aprobar/rechazar de su tienda | Completo |
| `team_notifications/{id}` | Denegado | Crear `USER` (no tipos reservados) | Crear `USER` (no reservados) | Crear `USER` (no reservados) | Crear `USER` (no reservados) | Completo |
| `app_announcements/{id}` | `get`/`list` según regla | Lectura | Lectura | Lectura | Lectura | Completo |
| `solicitudes/{id}` | Denegado | Crear/ver propia | Crear/ver propia | Ver dirigidas a su tienda | Ver dirigidas a su tienda | Completo |
| `superuser_inbox/{id}`, `superusers/{uid}` | Denegado | Denegado | Denegado | Denegado | Denegado | Completo (`superusers` write: false) |

### Hallazgos de seguridad

| Severidad | Archivo / línea | Hallazgo | Propuesta | Estado en Fase 2 |
|---|---|---|---|---|
| **Crítico** | `firestore.rules:1633, 1668` y `711–735` | El emulador reporta `Unable to evaluate the expression as the maximum of 1000 expressions to evaluate has been reached` cuando se rechazan actualizaciones en `stores/{storeId}` (`L1633`) y `members/{memberId}` (`L1668`) que recorren todas las ramas OR antes de fallar cerrado (`PERMISSION_DENIED`). | Se agregó cortocircuito en `canSelfAcceptTerms` (evita `exists`/`get` en updates normales de miembros). Como refactor estructural pendiente: dividir las ramas de validación por tipo de operación o retirar `canSelfAcceptTerms` cuando se elimine el soporte legado. | **Mitigado parcialmente en Fase 2** (pendiente refactor estructural). |
| **Alto** | `firestore.rules:2520–2529` | En `team_notifications`, los usuarios no-superusuario no podían crear `APP_UPDATE`, `SUPERUSER_GLOBAL`, `ACCESS_APPROVED` ni `ACCESS_REJECTED`, pero **`SUPERUSER_DIRECT` faltaba en la lista bloqueada**. Cualquier usuario autenticado podía crear un aviso `SUPERUSER_DIRECT` dirigido a cualquier correo. | Agregar `'SUPERUSER_DIRECT'` a la lista bloqueada para no-superusuarios y cubrir con prueba negativa en `firestore.test.js`. | **Corregido en Fase 2**. |
| **Alto** | `firestore.rules:2483–2491` | En `hierarchy_requests`, la regla `allow update` validaba el esquema y la transición `PENDING -> APPROVED/REJECTED`, pero **no impedía que un manager alterase campos inmutables** (`targetEmail`, `targetStoreId`, `requestType`, `requestedByUid`, `suggestedDays`, `maxDevices`, etc.) durante la resolución. | Restringir `diff().affectedKeys().hasOnly(['status', 'resolvedByEmail', 'approvedBy', 'approvedAtMs', 'updatedAt'])` (y no tocar identidad/alcance) y cubrir con prueba negativa. | **Corregido en Fase 2**. |
| **Medio** | `firestore.rules:1776–1785` | Un vendedor en su propia venta puede actualizar `amountPaid`/`balancePending`/`paymentStatusRaw` sin exigir atómicamente en reglas un doc correlativo en `sales/{id}/payments`. | Limitación conocida del plan Spark sin Cloud Functions; documentar en `docs/arquitectura.md` y mantener auditoría cliente. | **Pendiente con propuesta** (requiere Cloud Functions o rediseño de esquema). |
| **Medio** | `firestore.rules:1875–1880` | Cualquier miembro activo del equipo puede escribir `stores/{id}/daily/{dayKey}` (resumen diario). | Limitación aceptada de Spark para actualizar contadores diarios desde el cliente del vendedor. | **Pendiente con propuesta**. |
| **Medio** | `firestore.rules:666–677` | Un miembro puede auto-actualizar sus propios campos de visualización `todaySalesTotal` y `todayFixedProfitTotal` a cualquier número no negativo. | Aceptado como contador cacheado de UI; el cálculo real de cierre sale de `sales` y `returns`. | **Pendiente con propuesta**. |
| **Medio** | `firestore.rules:15–23` | `isSuper()` no exige `email_verified == true` en la rama `superusers/{uid}` (riesgo práctico muy bajo porque `superusers` tiene `allow write: if false`). Email bootstrap fijo `leonelizondo16@gmail.com` en reglas y `KazitaSampleData.kt:4`. | Añadir `request.auth.token.email_verified == true` en próxima ventana de reglas si todos los UID de superusers usan Google verificado. | **Pendiente con propuesta**. |
| **OK (verificado)** | `firestore.rules:483–514` y `app/src/main/` | `stores/{id}` bloquea a dueño/admin cambios de `maxOwners`, `maxAdmins`, `maxSellers`, `expiresAtMs`, `active`, `blockedReason`, `storeCode`, `kazitaBrandHidden`. Sin usos de `signInAnonymously`, `signInWithEmailAndPassword`, `FirebaseFirestore.getInstance()` sin parámetros ni `Firebase.firestore`. | Mantener cubierto por pruebas negativas. | **Verificado + reforzado con tests**. |

---

## 4. Consumo de plan Spark

Ver análisis completo con tablas antes/después y estimación de tiendas activas en [`docs/consumo-spark.md`](consumo-spark.md).

Resumen de hallazgos principales:
- **Medio:** `KazitaViewModel.kt:2171–2200` ejecutaba `fetchPublicBaseUrl()` + `observePublicBaseUrl()` y `fetchAppContactConfig()` + `observeAppContactConfig()` (2 lecturas duplicadas por cada apertura de app). **Corregido en Fase 2.**
- **Medio:** Listeners globales/administrativos sin `.limit(...)`: `observeAllSolicitudes`, `observeSuperuserInbox`, `observeAllHierarchyRequests`, `observeAnnouncements`. **Corregido en Fase 2** con `.orderBy(...).limit(...)` sobre campos obligatorios auto-indexados (se dejó `observeMyHierarchyRequests` sin `.orderBy` para no exigir índice compuesto).
- **Medio:** `observeProducts` (`KazitaFirestoreRepository.kt:639–677`) hace N+1 lecturas a `private/data` en arranque frío para dueño/admin y vuelve a leer `private/data` tras cualquier venta que incremente `updatedAtMs` del producto. **Pendiente con propuesta** (requiere separar `costUpdatedAtMs` o mover `unitCost` a un doc agregado por tienda).
- **Medio:** Migraciones en `KazitaViewModel.kt:2710–2719` (`migratedStoreIds` solo en memoria) disparan ~2N lecturas extra en cada arranque frío de dueño/admin. **Pendiente con propuesta** (persistir flag de migración en DataStore o retirar cuando se confirme migración global).

---

## 5. Robustez

| Severidad | Archivo / línea | Hallazgo | Propuesta | Estado en Fase 2 |
|---|---|---|---|---|
| **Medio** | `KazitaFirestoreRepository.kt:2671–2805` | `collectStoreDeletionPlan` **no borraba las subcolecciones** `daily`, `expenses`, `cash_movements`, `cash_sessions`, `returns`, `commission_payouts`, `settings`, ni `sales/*/payments`, dejando documentos huérfanos al eliminar una tienda desde el panel de Superusuario. | Incluir todas las subcolecciones faltantes en etapas ordenadas antes del borrado del documento raíz de la tienda. | **Corregido en Fase 2**. |
| **Medio** | `KazitaViewModel.kt` (L2178, 2194, 2213, 2230, 2241, 2246, 2260, 2268, 2305, 2323, 2350, 2500, 2516, 2590, 2598, 2606, 2614, 2622, 2630, 2638, 2646, 2655, 2665, 2688, 2696, 2704) | Bloques `.catch { }` vacíos que descartan silenciosamente errores de Firestore (permiso denegado, red, índices) sin siquiera registrar log. | Registrar aviso con `Log.w` (y propagar solo errores accionables sin romper la UX actual). | **Pendiente con propuesta** (el repositorio ya ejecuta `logFlowError` antes de relanzar). |
| **Medio** | `KazitaViewModel.kt:2511, 2579, 2593–2707` | Cada emisión de listener invoca `persistLocal()` inmediatamente (12+ escrituras completas de JSON local durante el arranque). | Agrupar/debouncer `persistLocal()` (ej. `300 ms`) en una iteración dedicada. | **Pendiente con propuesta**. |
| **Medio** | `MainActivity.kt` (L219, 224, 753, 754, 1723), `StoreDashboardScreen.kt` (L357, 532, 533, 555, 863), `SocialPostScreen.kt:421`, `AuthScreen.kt:322`, `SuperuserMasterScreen.kt:4336`, `DailyClosingScreen.kt:1340`, `StoreSettingsScreen.kt` (L245, 950, 1383), `KazitaViewModel.kt` (L726, 1090–1100), `PlanBlockedScreen.kt:218`, `KazitaLocalSandboxStore.kt:2099` | Usos de `!!` y casts sin `as?` (`as ClipboardManager`, casts de `combine`). | Reemplazar progresivamente por checks nulos seguros / `as?`. | **Pendiente con propuesta**. |
| **Bajo** | `KazitaViewModel.kt` (11.131 L), `KazitaFirestoreRepository.kt` (8.645 L), `KazitaModels.kt` (7.987 L), `SuperuserMasterScreen.kt` (7.641 L) | Archivos monolíticos muy por encima del umbral recomendado (500 L). | Modularizar por dominio (`PromotionsRepository`, `ReturnsRepository`, etc.) cuando se estabilicen los cambios. | **Pendiente con propuesta** (riesgo alto de refactor masivo en esta consolidación). |

---

## 6. Cálculos duplicados

| Severidad | Archivo / línea | Hallazgo | Propuesta | Estado en Fase 2 |
|---|---|---|---|---|
| **Medio** | `KazitaModels.kt:780` (`shortReceiptCode`), `7280` (`shortReturnCode`), `7616` (`shortPayoutCode`) vs `5886` (`buildStorePaymentReceiptNumber`) | Tres funciones duplicaban `SimpleDateFormat("yyMMdd", Locale.US)` usando la **zona horaria del dispositivo**, mientras `buildStorePaymentReceiptNumber` usa explícitamente `America/Argentina/Buenos_Aires`. | Centralizar el formateo de fecha corta `yyMMdd` en un helper único `formatShortCodeDateStamp(...)` en `KazitaModels.kt`. | **Corregido en Fase 2** (se conserva `Locale.US` y zona por defecto en los 3 códigos existentes para no alterar comportamiento actual, y se documenta unificación de TZ a `America/Argentina/Buenos_Aires` como decisión pendiente). |
| **Bajo** | `SuperuserMasterScreen.kt:4311, 4797` y `StoreDashboardScreen.kt:1029` | Instancian `SimpleDateFormat("dd/MM/yyyy", es-AR)` y `SimpleDateFormat("HH:mm", default)` inline en lugar de reutilizar helpers centralizados. | Reutilizar `formatShortDate` (`KazitaModels.kt:1181`) y un helper `formatTimeShort` en `KazitaModels.kt`. | **Corregido en Fase 2**. |
| **OK (centralizado)** | `KazitaModels.kt:480, 620, 2871, 7292` | Precio efectivo de ofertas/promos/códigos (`resolveEffectivePriceForOffer`, `evaluateCartPricing`) y comisiones (`resolveSaleCommission`) ya están centralizados en `KazitaModels.kt`. | Mantener cubiertos por pruebas de caracterización. | **Verificado**. |

---

## 7. Configuración, recursos y accesibilidad

| Severidad | Archivo / línea | Hallazgo | Propuesta | Estado en Fase 2 |
|---|---|---|---|---|
| **Medio** | `app/build.gradle.kts:71` vs `.github/workflows/publish-apk.yml:211` | Grupo de Firebase App Distribution inconsistente: `"vendedores-kazita"` en Gradle vs `"kazita-tiendas"` en GitHub Actions. | Unificar el nombre del grupo real usado en Firebase Console. | **Pendiente con propuesta** (no se asume cuál grupo existe en consola). |
| **Bajo** | `KazitaSampleData.kt:11`, `KazitaViewModel.kt:4234`, `public/index.html:402,482`, `publish-apk.yml:181`, `deploy-pages.yml:305` | URL base `https://elizondo17.github.io/Kazita-app/` repetida en varios archivos. | Referenciar `KazitaSampleData.DEFAULT_HOSTING_BASE_URL` en Kotlin (verificado) y documentar la fuente única en `docs/arquitectura.md`. | **Documentado / verificado**. |
| **Bajo** | `app/build.gradle.kts:22`, `deploy-pages.yml:78,83`, `AppAnnouncementOverlay.kt:1031,1034`, `public/catalogo.html:728,778` | Versión `1.4.0` (fallback) y etiqueta `v2.2.0-spark` del catálogo web repetidas manualmente. | Derivar versión de `BuildConfig.VERSION_NAME` / `resolve_version.py` cuando se editen esos archivos. | **Pendiente con propuesta**. |
| **Bajo** | `app/src/main/java/` | ~329 literales `Text("...")` fuera de `strings.xml` y 319 ocurrencias de `contentDescription = null`. **0** violaciones detectadas de botones/íconos `<48.dp`. | Migrar textos visibles a `strings.xml` de forma incremental por pantalla y revisar accesibilidad de íconos accionables. | **Pendiente con propuesta**. |
| **Bajo** | Compilador Kotlin (`compileDebugKotlin`) | 31 warnings (`w:`) de deprecación/condiciones redundantes distribuidos en 12 archivos (`KazitaFirestoreRepository`, `KazitaExpiryCheckWorker`, `KazitaFirebaseMessagingService`, `KazitaSharedComponents`, `DailyClosingScreen`, `NewSaleScreen`, `PlanBlockedScreen`, `StockManagementScreen`, `StoreDashboardScreen`, `StoreSettingsScreen`, `SuperuserMasterScreen`, `KazitaViewModel`). | Resolver warnings de deprecación por lotes pequeños (ver conteo exacto antes/después en el resumen final). | **Pendiente con propuesta** (evita cambios amplios de UI en esta consolidación). |

---

## 8. Workflows de GitHub Actions

| Severidad | Archivo / línea | Hallazgo | Propuesta | Estado en Fase 2 |
|---|---|---|---|---|
| **Alto** | `.github/workflows/publish-apk.yml:130–145` | Publica `Kazita.apk` en Releases **sin ejecutar pruebas unitarias (`:app:testDebugUnitTest`), pruebas del catálogo web (`catalogo.test.mjs`) ni pruebas de reglas en emulador**. | Agregar job/paso previo de pruebas bloqueante antes de compilar y publicar el Release. | **Corregido en Fase 2**. |
| **Medio** | `.github/workflows/publish-apk.yml:4–9, 166–174` y `.github/workflows/deploy-pages.yml:4–8` | Ambos workflows se disparan en cada `push` a `main`/`master`, y `publish-apk.yml` además ejecuta `gh workflow run deploy-pages.yml`, produciendo despliegues duplicados/concurrentes de GitHub Pages. | Limitar `on.push.paths` en `deploy-pages.yml` a `public/**`, `whats_new.json` y el propio workflow; así los push de código Android solo despliegan Pages al finalizar `publish-apk.yml` (con el APK ya publicado). | **Corregido en Fase 2**. |
| **Bajo** | `.github/workflows/publish-apk.yml:206` | Paso de Firebase App Distribution tiene `continue-on-error: true` (fallo silencioso si vencen credenciales). | Mantener aviso explícito o verificar en resumen de GitHub Actions. | **Documentado**. |

---

## 9. Verificación extremo a extremo de funciones existentes

Estado basado en lectura de código y cobertura automatizada ejecutada localmente:

| Funcionalidad | Estado | Evidencia verificada |
|---|---|---|
| Promociones y combos (`stores/{id}/promotions`) | **OK** | `evaluateCartPricing` en `KazitaModels.kt:2871`, test #71 en `KazitaAppTest.kt` + pruebas de caracterización. |
| Devoluciones y cambios (`stores/{id}/returns`) | **OK** | Reparto proporcional de `promoDiscount`, reducción de deuda primero, saldo a favor y cambio; test #72 en `KazitaAppTest.kt`. |
| Liquidación de comisiones (`stores/{id}/commission_payouts`) | **OK** | Snapshot + legado + devoluciones post-liquidación sin doble conteo; test #73 en `KazitaAppTest.kt`. |
| Pedido WhatsApp a venta | **OK** | Parser multi-ítem, ref, descuentos, stock y atribución de vendedor; test #70 en `KazitaAppTest.kt`. |
| Publicaciones / collage con marca (`kazitaBrandHidden`) | **OK** | `CatalogPdfGenerator.kt:74, 273, 887, 1111`, test #52 en `KazitaAppTest.kt`. |
| Limpiar pendientes (encargos y ventas incompletas) | **OK** | Test #53 en `KazitaAppTest.kt`. |
| Avisos y versión desde panel Superusuario | **OK** | Comparación numérica estricta de `versionCode` y persistencia de descarte por usuario; tests #61–#62 en `KazitaAppTest.kt`. |
| Novedades (`whats_new.json`) | **OK** | Copia raíz y `app/src/main/assets/whats_new.json` idénticas byte a byte; tests #54–#60 en `KazitaAppTest.kt`. |
| Importación masiva de productos (CSV/XLSX) | **OK** | Tests #63–#67 en `KazitaAppTest.kt`. |
| Alertas, salud y alta guiada de tiendas (Superusuario) | **OK** | Tests #68–#69 en `KazitaAppTest.kt`. **Corrección aplicada:** `collectStoreDeletionPlan` ahora borra todas las subcolecciones nuevas. |
| Cartel con QR para imprimir (`stores/{id}/settings/poster`) | **OK** | Matriz determinística ZXing Q, URL estable `/c/CODE`; test #74 en `KazitaAppTest.kt`. |
| Recibos de pago y datos de cobro (`payments`, `issuer`, `payment_info`) | **OK** | Recibo `R-aammdd-XXXX`, solo lectura para dueño/admin, escritura solo superusuario; test #75 en `KazitaAppTest.kt` y test #37 en `firestore.test.js`. (Términos y Política de Privacidad fueron removidos en el turno previo.) |
| Sitio web Hosting/Pages con enlaces cortos y `previousCodes` | **OK** | `public/catalogo.html` + `catalogo.test.mjs` (8/8 OK, incluye redirección `previousCodes`). |
