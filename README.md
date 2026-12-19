# Kazita

Aplicación Android de gestión multi-tienda (Kotlin, Jetpack Compose, Material 3, Cloud Firestore en plan **Spark** sin Cloud Functions) y catálogo web estático con enlaces cortos (`/c/CODIGO`) y pedidos por WhatsApp.

## Estructura principal

- `app/` — App Android (`com.example` namespace, Jetpack Compose + ViewModel + Firebase Auth/Firestore + ZXing + DataStore).
- `public/` — Sitio web de descarga (`index.html`), catálogo público (`catalogo.html`), service worker (`sw.js`) y activos.
- `firestore.rules` — Reglas de seguridad de Cloud Firestore.
- `firestore.test.js` — Pruebas de reglas contra el emulador de Firestore.
- `catalogo.test.mjs` — Pruebas del catálogo web (incluye `/c/CODE` y redirección por `previousCodes`).
- `whats_new.json` — Novedades de versión (debe mantenerse idéntico a `app/src/main/assets/whats_new.json`).
- `.github/workflows/` — Compilación/publicación del APK (`publish-apk.yml`) y despliegue del sitio web (`deploy-pages.yml`).
- `docs/` — Documentación técnica:
  - [`docs/arquitectura.md`](docs/arquitectura.md)
  - [`docs/revision-general.md`](docs/revision-general.md)
  - [`docs/consumo-spark.md`](docs/consumo-spark.md)

## Comandos frecuentes

Compilar y probar la app Android:

```bash
./gradlew :app:compileDebugKotlin :app:assembleDebug :app:testDebugUnitTest
```

Probar el catálogo web:

```bash
node --test catalogo.test.mjs
```

Probar reglas de Firestore con el emulador:

```bash
firebase emulators:exec --only firestore --project demo-no-project "node --test firestore.test.js"
```

## Variables y secretos de publicación

En GitHub Actions (`publish-apk.yml`) se requieren:
- `DEBUG_KEYSTORE_BASE64` — firma verificada contra Firebase Auth (Google Sign-In).
- `GOOGLE_SERVICES_JSON` o `GOOGLE_SERVICES_B64` — configuración de Firebase.
- `FIREBASE_SERVICE_ACCOUNT` (opcional) — distribución en Firebase App Distribution.

En local (opcional): copiar `.env.example` a `.env` si se usan claves del Secrets Gradle Plugin. No versionar `debug.keystore`, `app/google-services.json` ni `.env`.

## Flujo de publicación

1. Un `push` a `main`/`master` dispara `publish-apk.yml`.
2. El job `verify` ejecuta `catalogo.test.mjs`, `firestore.test.js` (emulador) y `:app:testDebugUnitTest`. Si alguno falla, no se publica el APK.
3. Si todo pasa, `build-and-publish` compila `Kazita.apk`, publica el GitHub Release y dispara `deploy-pages.yml` para actualizar `version.json` y la web de descarga.
4. Los cambios limitados a `public/**`, `whats_new.json` o `deploy-pages.yml` despliegan GitHub Pages directamente sin recompilar el APK.
