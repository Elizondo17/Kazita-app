# Análisis de Consumo — Plan Firebase Spark

Fecha: 2026-12-19  
Límites gratuitos diarios de Cloud Firestore (plan Spark):
- **50.000 lecturas / día**
- **20.000 escrituras / día**
- **20.000 borrados / día**

---

## 1. Supuestos de referencia (tienda mediana)

- Productos: **100** (con `private/data` para costos)
- Miembros: **4** (1 dueño, 1 admin, 2 vendedores)
- Ventas diarias: **20** (con ~2 ítems cada una)
- Clientes: **60**
- Encargos activos: **10**
- Promociones/códigos: **10**
- Aperturas de app por dispositivo/día: **3** (dueño/admin) y **4** (vendedor)
- Publicaciones de catálogo/día: **1**

---

## 2. Lecturas y escrituras por flujo típico (Antes vs. Después de Fase 2)

| Flujo | Rol | Lecturas (Antes) | Lecturas (Después) | Escrituras | Notas |
|---|---|---:|---:|---:|---|
| **Abrir app (arranque frío, sin caché)** | Dueño / Admin | ~510–530 | ~508–528 | 0 | Ahorro de **2 lecturas** por apertura al quitar `fetchPublicBaseUrl()` y `fetchAppContactConfig()` duplicados antes de `observe*`. El resto viene de listeners (100 prod + 100 `private/data` + migración 200 + ventas/clientes/miembros/etc.). |
| **Abrir app (con caché Firestore persistente)** | Dueño / Admin | ~220–240 | ~218–238 | 0 | Las migraciones en memoria (`migratedStoreIds`) aún disparan lectura de `products` + `private/data` en cada arranque frío (**oportunidad mayor pendiente**). |
| **Abrir app (arranque frío)** | Vendedor | ~140–170 | ~138–168 | 0 | No lee `private/data`, `expenses`, `cash_*`, `payments` ni ejecuta migraciones. |
| **Registrar 1 venta (2 productos)** | Vendedor / Dueño | ~1–2 (re-lectura `private/data` por `updatedAtMs` en dueño/admin) | ~1–2 | 5–7 | 1 doc `sales`, 2 updates de stock en `products`, 1 update contador en `members`, 1 update en `daily`, +1 opcional `clients`/`discount_codes`. |
| **Publicar catálogo (doc único)** | Dueño / Admin | ~100 (cacheado en memoria) | ~100 (cacheado en memoria) | 1–2 | Escribe 1 doc `public_catalog/{storeId}` (+1 `store_codes` si cambió código). |
| **Abrir panel Superusuario** | Superusuario | ~250–600 (depende de N tiendas, solicitudes y bandeja) | ~200–450 | 0 | Se agregaron `.limit(...)` a `solicitudes` (150), `superuser_inbox` (100), `hierarchy_requests` (150) y `app_announcements` (50). |
| **Importar 100 productos (CSV/XLSX)** | Dueño / Admin | ~100 | ~100 | ~200 | 100 docs en `products` + 100 docs en `private/data` (en lotes). |

---

## 3. Listeners activos simultáneos

Por dispositivo de **dueño/admin** se mantienen **~20–23 listeners activos**:
- Globales (4): `app_config/kazita`, `app_config/contact`, `team_notifications`, `app_announcements`.
- De tienda (~16–19): `stores`, `members`, `products`, `sales`, `pre_orders`, `clients`, `discount_codes`, `promotions`, `returns`, `commission_payouts`, `audit_logs`, `public_catalog/{id}/orders` (legado), `expenses`, `cash_movements`, `cash_sessions`, `payments`, `settings/poster`, `stats/summary` (según rol/pantalla).

### Cambios aplicados en Fase 2
1. Eliminadas 2 lecturas redundantes por cada apertura de app (`KazitaViewModel.kt:2172, 2187`).
2. Agregados límites seguros en listeners globales/administrativos sin filtro compuesto (`KazitaFirestoreRepository.kt`):
   - `observeAllSolicitudes()`: `.orderBy("fechaMs", DESC).limit(150)`
   - `observeSuperuserInbox()`: `.orderBy("createdAtMs", DESC).limit(100)`
   - `observeAllHierarchyRequests()`: `.orderBy("createdAt", DESC).limit(150)`
   - `observeAnnouncements()`: `.orderBy("publishedAtMs", DESC).limit(50)`
   - (`observeMyHierarchyRequests` se dejó sin `.orderBy().limit()` para no exigir un índice compuesto en `requestedByEmail` + `createdAt`.)
3. Acotado el costo de evaluación de reglas en `firestore.rules` (`canSelfAcceptTerms` cortocircuitado cuando no cambian campos de términos) para evitar evaluar `exists`/`get` innecesarios.

### Optimizaciones mayores pendientes (propuestas, requieren cambio de esquema o persistencia)
1. **Evitar migraciones de arranque en cada sesión** (`KazitaViewModel.kt:2710–2719`): guardar en DataStore un `migratedStoreIds` persistente por tienda (o retirar la migración cuando todas las tiendas estén actualizadas). **Ahorro estimado:** ~200 lecturas por apertura fría de dueño/admin.
2. **Separar `costUpdatedAtMs` o consolidar costos en 1 doc privado por tienda** (`stores/{id}/private/costs`): elimina las N+1 lecturas a `products/{id}/private/data` en cada arranque frío y evita re-leer costos cuando solo cambia el stock por una venta. **Ahorro estimado:** ~100 lecturas por apertura fría + 1–2 lecturas por venta.
3. **Retirar o pasar a lectura única con límite el listener `observePublicCatalogOrders`**: hoy `public_catalog/{id}/orders` no acepta nuevas escrituras (`allow create: if false`). **Ahorro:** 1 listener activo menos por dispositivo dueño/admin.
4. **Debounce de `persistLocal()`**: evitar 12+ serializaciones JSON locales completas al arrancar (impacta CPU/batería, no cuota Firestore).

---

## 4. Capacidad estimada dentro del plan gratuito Spark

Estimación conservadora para un día hábil de una tienda mediana (1 dueño + 1 admin + 2 vendedores, 20 ventas/día, 1 publicación catálogo):

| Escenario | Lecturas / tienda / día | Escrituras / tienda / día | Máx. tiendas activas (por lecturas 50k) | Máx. tiendas activas (por escrituras 20k) | Cuello de botella |
|---|---:|---:|---:|---:|---|
| **Actual (tras Fase 2, arranque frío frecuente)** | ~2.600–3.200 | ~130–160 | **~15–19 tiendas** | ~125–150 tiendas | **Lecturas** (migraciones + N+1 `private/data`). |
| **Actual (con uso normal y caché persistente)** | ~1.400–1.800 | ~130–160 | **~27–35 tiendas** | ~125–150 tiendas | **Lecturas**. |
| **Potencial (aplicando pendientes 1 y 2)** | ~450–650 | ~130–160 | **~75–110 tiendas** | ~125–150 tiendas | **Lecturas** (margen amplio antes de Blaze). |

> Nota: si una tienda registra 100 ventas/día o realiza importaciones masivas frecuentes, su consumo diario aumenta proporcionalmente (~500–700 escrituras y ~150–300 lecturas adicionales por tienda/día).
