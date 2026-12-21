import assert from 'node:assert/strict';
import fs from 'node:fs';
import test from 'node:test';
import vm from 'node:vm';

const html = fs.readFileSync(new URL('./public/catalogo.html', import.meta.url), 'utf8');
const sw = fs.readFileSync(new URL('./public/sw.js', import.meta.url), 'utf8');

function extractHelpers() {
  const match = html.match(/<script>([\s\S]*?)<\/script>/);
  assert.ok(match, 'catalogo.html must include inline script');
  const mod = { exports: {} };
  const ctx = vm.createContext({
    module: mod,
    exports: mod.exports,
    globalThis: {},
    console,
    Date,
    Math,
    Number,
    String,
    Array,
    Object,
    JSON
  });
  vm.runInContext(match[1], ctx);
  return ctx.module.exports;
}

const Helpers = extractHelpers();

test('catalogo.html + sw.js payload budget is well below 150 KB and preserves CI markers', () => {
  const htmlBytes = Buffer.byteLength(html, 'utf8');
  const swBytes = Buffer.byteLength(sw, 'utf8');
  assert.ok(htmlBytes + swBytes < 150 * 1024, `Expected <150KB, got ${htmlBytes + swBytes}`);
  assert.ok(html.includes('<span id="catalogVersionLabel">v2.2.0-spark</span>'));
  assert.ok(html.includes('<span id="catalogBuildLabel">2026-12-06</span>'));
});

test('catalogo.html uses single-doc public_catalog query, lazy images, SW, and zero public writes', () => {
  assert.ok(html.includes('collectionId: "public_catalog"'));
  assert.ok(html.includes('loading="lazy" decoding="async"'));
  assert.ok(html.includes('navigator.serviceWorker.register("./sw.js")'));
  assert.ok(sw.includes('stale-while-revalidate') || sw.includes('cache.match(req)'));
  assert.ok(!html.includes('method: "PATCH"') && !html.includes(':commit'));
  assert.ok(!html.includes('"orders"') && !html.includes('"clients"') && !html.includes('"sales"'));
});

test('filterCatalogItems filters by category and search query cleanly', () => {
  const items = [
    { id: '1', name: 'Gorra Verde', category: 'Gorras', visible: true, salePrice: 8000, stock: 5 },
    { id: '2', name: 'Remera Blanca', category: 'Remeras', visible: true, salePrice: 12000, stock: 2 },
    { id: '3', name: 'Oculta', category: 'Gorras', visible: false, salePrice: 5000, stock: 10 }
  ];
  assert.deepEqual(
    Helpers.filterCatalogItems(items, 'Gorras', '').map((i) => i.id),
    ['1']
  );
  assert.deepEqual(
    Helpers.filterCatalogItems(items, 'Todos', 'remera').map((i) => i.id),
    ['2']
  );
});

test('resolveItemStatus maps DISPONIBLE, POCO_STOCK, POR_ENCARGO and AGOTADO accurately', () => {
  assert.equal(Helpers.resolveItemStatus({ stock: 5, availabilityStatus: 'DISPONIBLE' }), 'DISPONIBLE');
  assert.equal(Helpers.resolveItemStatus({ stock: 1, availabilityStatus: 'POCO_STOCK' }), 'POCO_STOCK');
  assert.equal(Helpers.statusBadgeLabel('POCO_STOCK'), 'Últimas unidades');
  assert.equal(Helpers.resolveItemStatus({ stock: 0, allowPreOrderWithoutStock: true }), 'POR_ENCARGO');
  assert.equal(Helpers.statusBadgeLabel('POR_ENCARGO'), 'Por encargo');
  assert.equal(Helpers.resolveItemStatus({ stock: 0, allowPreOrderWithoutStock: false }), 'AGOTADO');
});

test('buildOrderWhatsappMessage uses Rioplatense bullets, code, note, total and omits roles', () => {
  const msg = Helpers.buildOrderWhatsappMessage(
    [{ qty: 2, name: 'Gorra Verde', subtotal: 16000 }],
    16000,
    'Lucía',
    '1144445555',
    'PROMO10',
    'Paso hoy',
    { name: 'Juan Pérez (Dueño)' },
    'Mi Tienda'
  );
  assert.ok(msg.includes('¡Hola Juan! Soy Lucía'));
  assert.ok(msg.includes('• 2 × Gorra Verde — $16.000'));
  assert.ok(msg.includes('Tel: 1144445555'));
  assert.ok(msg.includes('Código: PROMO10'));
  assert.ok(msg.includes('Nota: Paso hoy'));
  assert.ok(msg.includes('Total estimado: $16.000'));
  assert.ok(!msg.includes('Dueño'));
});

test('buildOrderWhatsappMessage appends discrete Ref: K1 line when product IDs and storeCode are supplied', () => {
  const msgWithDiscount = Helpers.buildOrderWhatsappMessage(
    [
      { id: 'prod_a1', qty: 2, name: 'Gorra Verde', subtotal: 16000 },
      { id: 'prod_b2', qty: 1, name: 'Remera Blanca', subtotal: 12000 }
    ],
    25200,
    'Lucía',
    '1144445555',
    'PROMO10',
    '',
    { name: 'Juan Pérez' },
    'Mi Tienda',
    'kaz01'
  );
  const lines = msgWithDiscount.split('\n');
  assert.equal(lines[lines.length - 1], 'Ref: K1·KAZ01·prod_a1×2·prod_b2×1·D:PROMO10');
  assert.ok(msgWithDiscount.includes('Tel: 1144445555'));

  const msgNoDiscount = Helpers.buildOrderWhatsappMessage(
    [{ id: 'prod_a1', qty: 3, name: 'Gorra Verde', subtotal: 24000 }],
    24000,
    '',
    '',
    '',
    '',
    null,
    'Mi Tienda',
    'KAZ01'
  );
  const noDiscountLines = msgNoDiscount.split('\n');
  assert.equal(noDiscountLines[noDiscountLines.length - 1], 'Ref: K1·KAZ01·prod_a1×3');
});

test('evaluateCatalogPricing matches app rules for 2x1, 2da 50%, combos, offers and upsells', () => {
  const gorra = { id: 'g1', name: 'Gorra', category: 'Gorras', salePrice: 8000, stock: 10, visible: true };
  const gorraBigOffer = { id: 'g2', name: 'Gorra Oferta', category: 'Gorras', salePrice: 2000, originalPrice: 8000, stock: 10, visible: true };
  const comboItem = {
    id: 'combo_c1',
    name: 'Kit Matero',
    category: 'Combos',
    salePrice: 24000,
    originalPrice: 30000,
    stock: 2,
    visible: true,
    isCombo: true,
    comboPromoId: 'c1',
    comboComponents: [{ productId: 't1', quantity: 1, productName: 'Termo' }]
  };
  const promo2x1 = {
    id: 'p1',
    name: '2x1 Gorras',
    typeRaw: 'BUY_X_PAY_Y',
    scopeRaw: 'CATEGORY',
    category: 'Gorras',
    buyQuantity: 2,
    payQuantity: 1,
    allowDiscountCode: false
  };
  const promoCombo = {
    id: 'c1',
    name: 'Kit Matero',
    typeRaw: 'COMBO',
    fixedPrice: 24000,
    allowDiscountCode: false
  };

  // 3 gorras with 2x1 => $16.000 + upsell "Agregá 1 más y pagás 2x1"
  const res1 = Helpers.evaluateCatalogPricing({ g1: 3 }, [gorra], [promo2x1], 1000);
  assert.equal(res1.promoDiscountTotal, 8000);
  assert.equal(res1.total, 16000);
  assert.equal(res1.allowDiscountCode, false);
  assert.ok(res1.upsellHints.some((h) => h.includes('2x1')));

  // Product offer ($2.000 each -> $4.000 for 2) beats 2x1 ($8.000 for 2), no stacking
  const res2 = Helpers.evaluateCatalogPricing({ g2: 2 }, [gorraBigOffer], [promo2x1], 1000);
  assert.equal(res2.promoDiscountTotal, 0);
  assert.equal(res2.total, 4000);

  // Combo item in cart includes savings summary in appliedPromotions and blocks code by default
  const res3 = Helpers.evaluateCatalogPricing({ combo_c1: 1 }, [comboItem], [promoCombo], 1000);
  assert.equal(res3.total, 24000);
  assert.equal(res3.allowDiscountCode, false);
  assert.ok(res3.appliedPromotions.some((p) => p.discountAmount === 6000));
});

test('permanent /c/CODIGO links, previousCodes alias matching, and unavailable message', () => {
  assert.equal(Helpers.extractStoreCodeFromLocation('/c/msur24', ''), 'MSUR24');
  assert.equal(Helpers.extractStoreCodeFromLocation('/c/MSUR-24/', ''), 'MSUR-24');
  assert.equal(Helpers.extractStoreCodeFromLocation('/catalogo.html', '?tienda=abc123&v=sof'), 'ABC123');
  assert.equal(Helpers.extractStoreCodeFromLocation('/otro', ''), '');

  const primaryQuery = Helpers.buildCatalogQueryBody('storeCode', 'EQUAL', 'MSUR24');
  assert.equal(primaryQuery.structuredQuery.where.fieldFilter.field.fieldPath, 'storeCode');
  assert.equal(primaryQuery.structuredQuery.where.fieldFilter.op, 'EQUAL');
  assert.equal(primaryQuery.structuredQuery.where.fieldFilter.value.stringValue, 'MSUR24');

  const aliasQuery = Helpers.buildCatalogQueryBody('previousCodes', 'ARRAY_CONTAINS', 'OLD01');
  assert.equal(aliasQuery.structuredQuery.where.fieldFilter.field.fieldPath, 'previousCodes');
  assert.equal(aliasQuery.structuredQuery.where.fieldFilter.op, 'ARRAY_CONTAINS');
  assert.equal(aliasQuery.structuredQuery.where.fieldFilter.value.stringValue, 'OLD01');

  const snap = { storeCode: 'NEW2026', previousCodes: ['OLD01', 'MSUR24'] };
  assert.equal(Helpers.matchesCatalogStoreCode(snap, 'new2026'), true);
  assert.equal(Helpers.matchesCatalogStoreCode(snap, 'OLD01'), true);
  assert.equal(Helpers.matchesCatalogStoreCode(snap, 'UNKNOWN'), false);

  assert.equal(Helpers.unavailableMessage, 'Este catálogo ya no está disponible.');
});

test('buildWaitlistWhatsappMessage generates friendly message with Ref: K1W and no private fields', () => {
  const msg = Helpers.buildWaitlistWhatsappMessage(
    { id: 'prod_99', name: 'Campera Negra' },
    2,
    { name: 'Sofía Ruiz (Vendedor)' },
    'Moda Sur',
    'msur24'
  );
  assert.ok(msg.includes('¡Hola Sofía!'));
  assert.ok(!msg.includes('Vendedor'));
  assert.ok(msg.includes('*Campera Negra*'));
  assert.ok(msg.includes('sin stock'));
  const lines = msg.split('\n');
  assert.equal(lines[lines.length - 1], 'Ref: K1W·MSUR24·prod_99×2');
});

test('photo packs helpers, safe URL filtering, IndexedDB version check, retry and debug labels', () => {
  assert.equal(Helpers.isSafeHttpsPhotoUrl('https://cdn.example.com/p1.webp'), true);
  assert.equal(Helpers.isSafeHttpsPhotoUrl('http://insecure.example.com/p1.jpg'), false);
  assert.equal(Helpers.isSafeHttpsPhotoUrl('content://media/external/images/12'), false);
  assert.equal(Helpers.isSafeHttpsPhotoUrl('javascript:alert(1)'), false);

  const sampleDataUri = 'data:image/webp;base64,UklGRh4AAABXRUJQVlA4TBEAAAAvAAAAAAfQ//73v/+BiOh/AAA=';
  assert.equal(Helpers.isSafeDataImageUri(sampleDataUri), true);
  assert.equal(Helpers.isSafeDataImageUri('data:text/html;base64,PHNjcmlwdD4='), false);
  assert.equal(Helpers.isSafeDataImageUri('data:image/webp;base64,' + 'A'.repeat(72050)), false);

  // External https item
  assert.deepEqual(
    JSON.parse(JSON.stringify(Helpers.classifyPhotoSource({ photoUrl: 'https://cdn.example.com/a.jpg', photoRef: { pack: 'pack_001', key: 'p1', v: 'abc' } }))),
    { kind: 'EXTERNAL_URL', url: 'https://cdn.example.com/a.jpg' }
  );
  // Packed item with LQIP
  assert.deepEqual(
    JSON.parse(JSON.stringify(Helpers.classifyPhotoSource({ photoUrl: '', photoRef: { pack: 'pack_001', key: 'p1', v: 'v123' }, lqip: sampleDataUri }))),
    { kind: 'PACK', pack: 'pack_001', key: 'p1', v: 'v123', lqip: sampleDataUri }
  );
  // No photo item
  assert.deepEqual(
    JSON.parse(JSON.stringify(Helpers.classifyPhotoSource({ photoUrl: 'content://local/uri' }))),
    { kind: 'NONE' }
  );

  // IndexedDB version check
  const cachedPack = {
    photos: {
      p1: { data: sampleDataUri, v: 'v123', w: 480, h: 360 }
    }
  };
  assert.equal(Helpers.packEntryMatchesRef(cachedPack, { key: 'p1', v: 'v123' }), true);
  assert.equal(Helpers.packEntryMatchesRef(cachedPack, { key: 'p1', v: 'v999' }), false);
  assert.equal(Helpers.packEntryMatchesRef(cachedPack, { key: 'missing', v: 'v123' }), false);

  // ?debug=1 photo status labels
  assert.equal(Helpers.resolvePhotoDebugLabel({ status: 'none' }), 'sin foto');
  assert.equal(Helpers.resolvePhotoDebugLabel({ status: 'external' }), 'URL externa');
  assert.equal(Helpers.resolvePhotoDebugLabel({ status: 'pack', pack: 'pack_001' }), 'paquete (pack_001)');
  assert.equal(Helpers.resolvePhotoDebugLabel({ status: 'loading' }), 'cargando');
  assert.equal(Helpers.resolvePhotoDebugLabel({ status: 'error', reason: 'HTTP 404' }), 'falló la carga: HTTP 404');

  // Ensure HTML includes referrerpolicy, IntersectionObserver, IndexedDB, retry button, watermark canvas, debug photo list
  assert.ok(html.includes('referrerpolicy="no-referrer"'));
  assert.ok(html.includes('IntersectionObserver'));
  assert.ok(html.includes('kazita_photo_packs_v1'));
  assert.ok(html.includes('data-act="retry-photo"'));
  assert.ok(html.includes('Reintentar'));
  assert.ok(html.includes('watermarkEnabled === true'));
  assert.ok(html.includes('debug-photo-list'));
});

test('filterCatalogItems matches optional product description and HTML renders it escaped', () => {
  const items = [
    { id: '1', name: 'Remera Lisa', category: 'Indumentaria', description: 'Algodón peinado 100%, talle S al XL', visible: true, stock: 5, salePrice: 12000 },
    { id: '2', name: 'Taza Cerámica', category: 'Bazar', description: 'Apta microondas 350 ml', visible: true, stock: 3, salePrice: 6500 },
    { id: '3', name: 'Gorra', category: 'Accesorios', visible: true, stock: 2, salePrice: 9000 }
  ];

  const byMaterial = Helpers.filterCatalogItems(items, 'Todos', 'algodón');
  assert.deepEqual(byMaterial.map((i) => i.id), ['1']);

  const byCapacity = Helpers.filterCatalogItems(items, 'Todos', '350 ML');
  assert.deepEqual(byCapacity.map((i) => i.id), ['2']);

  const byCategoryAndDesc = Helpers.filterCatalogItems(items, 'Bazar', 'microondas');
  assert.deepEqual(byCategoryAndDesc.map((i) => i.id), ['2']);

  const noMatch = Helpers.filterCatalogItems(items, 'Indumentaria', 'microondas');
  assert.equal(noMatch.length, 0);

  assert.ok(html.includes('.prod-desc {'));
  assert.ok(html.includes('.detail-desc {'));
  assert.ok(html.includes("'<div class=\"prod-desc\">' + escapeHtml(descText) + '</div>'"));
  assert.ok(html.includes("'<div class=\"detail-desc\">' + escapeHtml(descText) + '</div>'"));
});

test('detail preview modal has subtotal confirm button, toast feedback, and vertical scroll', () => {
  assert.equal(Helpers.buildDetailConfirmLabel(1, 10000, false), 'Agregar al pedido - $10.000');
  assert.equal(Helpers.buildDetailConfirmLabel(2, 10000, false), 'Agregar al pedido - $20.000');
  assert.equal(Helpers.buildDetailConfirmLabel(3, 7500, true), 'Agregar al pedido - $22.500');
  assert.equal(Helpers.buildDetailConfirmLabel(0, 10000, true), 'Quitar del pedido');
  assert.equal(Helpers.buildDetailConfirmLabel(0, 10000, false), 'Confirmar y volver');

  assert.ok(html.includes('id="detailConfirmBtn"'));
  assert.ok(html.includes('data-act="detail-confirm"'));
  assert.ok(html.includes('data-act="detail-dec"'));
  assert.ok(html.includes('data-act="detail-inc"'));
  assert.ok(html.includes('id="catalogToast"'));
  assert.ok(html.includes('✓ Producto agregado al pedido'));
  assert.ok(html.includes('#detailBody {'));
  assert.ok(html.includes('overflow-y: auto;'));
  assert.ok(html.includes('max-height: 90dvh;'));
});

