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
