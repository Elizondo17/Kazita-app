import assert from 'node:assert/strict';
import fs from 'node:fs';
import test from 'node:test';
import vm from 'node:vm';

const html = fs.readFileSync(new URL('./public/404.html', import.meta.url), 'utf8');
const swJs = fs.readFileSync(new URL('./public/sw.js', import.meta.url), 'utf8');
const deployWorkflow = fs.readFileSync(new URL('./.github/workflows/deploy-pages.yml', import.meta.url), 'utf8');

function extractHelpers() {
  const match = html.match(/<script>([\s\S]*?)<\/script>/);
  assert.ok(match, '404.html must include inline script');
  const mod = { exports: {} };
  const ctx = vm.createContext({
    module: mod,
    exports: mod.exports,
    globalThis: {},
    console,
    encodeURIComponent,
    decodeURIComponent
  });
  vm.runInContext(match[1], ctx);
  return ctx.module.exports;
}

const Helpers = extractHelpers();

test('404.html avoids innerHTML and redirects strictly to relative Kazita pages', () => {
  assert.ok(!html.includes('.innerHTML'), '404.html must never use innerHTML');
  assert.ok(html.includes('root.location.replace(target.url)'));
});

test('resolveRedirectTarget maps /c/CODE and /t/CODE with and without GitHub Pages prefix', () => {
  const catGh = JSON.parse(JSON.stringify(Helpers.resolveRedirectTarget('/Kazita-app/c/MSUR24', '')));
  assert.equal(catGh.kind, 'CATALOG');
  assert.equal(catGh.storeCode, 'MSUR24');
  assert.equal(catGh.url, '/Kazita-app/catalogo.html?tienda=MSUR24');

  const catWithParams = JSON.parse(JSON.stringify(
    Helpers.resolveRedirectTarget('/c/msur-24/', '?v=sof&cat=Ropa&q=gorra&debug=1&evil=drop')
  ));
  assert.equal(catWithParams.kind, 'CATALOG');
  assert.equal(catWithParams.storeCode, 'MSUR-24');
  assert.equal(catWithParams.url, '/catalogo.html?tienda=MSUR-24&v=sof&cat=Ropa&q=gorra&debug=1');

  const cardGh = JSON.parse(JSON.stringify(Helpers.resolveRedirectTarget('/Kazita-app/t/card01', '')));
  assert.equal(cardGh.kind, 'CARD');
  assert.equal(cardGh.storeCode, 'CARD01');
  assert.equal(cardGh.url, '/Kazita-app/tarjeta.html?tienda=CARD01');

  const cardRoot = JSON.parse(JSON.stringify(Helpers.resolveRedirectTarget('/t/CARD-9/', '')));
  assert.equal(cardRoot.kind, 'CARD');
  assert.equal(cardRoot.url, '/tarjeta.html?tienda=CARD-9');

  const catalogRoot = JSON.parse(JSON.stringify(Helpers.resolveRedirectTarget('/Kazita-app/catalogo', '?tienda=kz8m4p&v=luc')));
  assert.equal(catalogRoot.kind, 'CATALOG_ROOT');
  assert.equal(catalogRoot.url, '/Kazita-app/catalogo.html?tienda=KZ8M4P&v=luc');
});

test('resolveRedirectTarget rejects invalid codes, traversal, and unknown paths', () => {
  const tooShort = Helpers.resolveRedirectTarget('/Kazita-app/c/ab', '');
  assert.equal(tooShort.kind, 'NOT_FOUND');
  assert.equal(tooShort.url, '/Kazita-app/index.html');

  const tooLong = Helpers.resolveRedirectTarget('/c/ABCDEFGHIJKLMN', '');
  assert.equal(tooLong.kind, 'NOT_FOUND');
  assert.equal(tooLong.url, '/index.html');

  const xss = Helpers.resolveRedirectTarget('/c/<script>', '?v=1');
  assert.equal(xss.kind, 'NOT_FOUND');
  assert.equal(xss.url, '/index.html');

  const traversal = Helpers.resolveRedirectTarget('/Kazita-app/c/../../evil', '');
  assert.equal(traversal.kind, 'NOT_FOUND');
  assert.equal(traversal.url, '/Kazita-app/index.html');

  const random = Helpers.resolveRedirectTarget('/Kazita-app/algo-que-no-existe', '');
  assert.equal(random.kind, 'NOT_FOUND');
  assert.equal(random.url, '/Kazita-app/index.html');
});

test('sw.js bumps shell cache version and deploy-pages.yml verifies 404.html', () => {
  assert.ok(swJs.includes('kazita-catalog-shell-v2'));
  assert.ok(swJs.includes('./tarjeta.html'));
  assert.ok(deployWorkflow.includes('./public/404.html'));
});
