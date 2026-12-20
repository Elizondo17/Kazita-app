import assert from 'node:assert/strict';
import fs from 'node:fs';
import test from 'node:test';
import vm from 'node:vm';

const html = fs.readFileSync(new URL('./public/tarjeta.html', import.meta.url), 'utf8');

function extractHelpers() {
  const match = html.match(/<script>([\s\S]*?)<\/script>/);
  assert.ok(match, 'tarjeta.html must include inline script');
  const mod = { exports: {} };
  const ctx = vm.createContext({
    module: mod,
    exports: mod.exports,
    globalThis: {},
    console,
    Date,
    Intl,
    Math,
    Number,
    String,
    Array,
    Object,
    JSON,
    URL,
    encodeURIComponent
  });
  vm.runInContext(match[1], ctx);
  return ctx.module.exports;
}

const Helpers = extractHelpers();

test('tarjeta.html strictly avoids innerHTML and public writes', () => {
  assert.ok(!html.includes('.innerHTML'), 'tarjeta.html must never assign innerHTML');
  assert.ok(!html.includes('outerHTML'), 'tarjeta.html must never assign outerHTML');
  assert.ok(!html.includes('document.write'), 'tarjeta.html must never call document.write');
  assert.ok(!html.includes('method: "PATCH"') && !html.includes(':commit'));
  assert.ok(html.includes('collectionId: "public_profiles"'));
});

test('isSafeHttpsUrl strictly permits only valid https:// URLs', () => {
  assert.equal(Helpers.isSafeHttpsUrl('https://instagram.com/mitienda'), true);
  assert.equal(Helpers.isSafeHttpsUrl('http://insecure.example'), false);
  assert.equal(Helpers.isSafeHttpsUrl('javascript:alert(1)'), false);
  assert.equal(Helpers.isSafeHttpsUrl('data:text/html,<script>alert(1)</script>'), false);
  assert.equal(Helpers.isSafeHttpsUrl('https://bad host.com'), false);
  assert.equal(Helpers.isSafeHttpsUrl(''), false);
});

test('escapeText and safeColorHex sanitize dynamic text and hex values', () => {
  assert.equal(Helpers.escapeText('<script>"x"&\'y\'</script>'), '&lt;script&gt;&quot;x&quot;&amp;&#39;y&#39;&lt;/script&gt;');
  assert.equal(Helpers.safeColorHex('#064e3b', '#000000'), '#064E3B');
  assert.equal(Helpers.safeColorHex('red;background:url(x)', '#064E3B'), '#064E3B');
});

test('buildMapsSearchUrl builds safe Google Maps search link', () => {
  const url = Helpers.buildMapsSearchUrl('Av. Corrientes 1234, Buenos Aires');
  assert.ok(url.startsWith('https://www.google.com/maps/search/?api=1&query='));
  assert.ok(url.includes(encodeURIComponent('Av. Corrientes 1234, Buenos Aires')));
  assert.equal(Helpers.buildMapsSearchUrl('   '), '');
});

test('extractStoreCodeFromLocation and matchesProfileStoreCode handle /t/CODE and previousCodes', () => {
  assert.equal(Helpers.extractStoreCodeFromLocation('/t/msur24', ''), 'MSUR24');
  assert.equal(Helpers.extractStoreCodeFromLocation('/t/MSUR-24/', ''), 'MSUR-24');
  assert.equal(Helpers.extractStoreCodeFromLocation('/tarjeta.html', '?tienda=old01'), 'OLD01');
  assert.equal(Helpers.extractStoreCodeFromLocation('/otro', ''), '');

  const prof = { storeCode: 'NEW2026', previousCodes: ['OLD01', 'MSUR24'] };
  assert.equal(Helpers.matchesProfileStoreCode(prof, 'new2026'), true);
  assert.equal(Helpers.matchesProfileStoreCode(prof, 'OLD01'), true);
  assert.equal(Helpers.matchesProfileStoreCode(prof, 'MISSING'), false);
});

test('evaluateOpenStatus handles normal slots, multiple slots, closed days, and next opening day', () => {
  const hours = [
    { dayOfWeek: 1, closed: false, slots: [{ open: '09:00', close: '13:00' }, { open: '16:00', close: '20:00' }] },
    { dayOfWeek: 2, closed: true, slots: [] },
    { dayOfWeek: 3, closed: false, slots: [{ open: '10:00', close: '18:00' }] }
  ];
  // Monday 2026-12-14 10:30 America/Argentina/Buenos_Aires (-03:00) => 13:30 UTC
  const monMorning = Date.parse('2026-12-14T13:30:00Z');
  const r1 = Helpers.evaluateOpenStatus(hours, 'America/Argentina/Buenos_Aires', monMorning);
  assert.equal(r1.isOpen, true);
  assert.equal(r1.label, 'Abierto ahora · cierra a las 13:00');

  // Monday 2026-12-14 14:30 Buenos Aires => 17:30 UTC (between slots, opens 16:00)
  const monBreak = Date.parse('2026-12-14T17:30:00Z');
  const r2 = Helpers.evaluateOpenStatus(hours, 'America/Argentina/Buenos_Aires', monBreak);
  assert.equal(r2.isOpen, false);
  assert.ok(r2.label.includes('16:00'), `Expected 16:00 in "${r2.label}"`);

  // Tuesday 2026-12-15 11:00 Buenos Aires => 14:00 UTC (closed, opens Wednesday 10:00)
  const tue = Date.parse('2026-12-15T14:00:00Z');
  const r3 = Helpers.evaluateOpenStatus(hours, 'America/Argentina/Buenos_Aires', tue);
  assert.equal(r3.isOpen, false);
  assert.ok(r3.label.toLowerCase().includes('miércoles') || r3.label.includes('10:00'), `Got "${r3.label}"`);
});

test('evaluateOpenStatus handles overnight slots crossing midnight and different timezones', () => {
  const overnightHours = [
    { dayOfWeek: 5, closed: false, slots: [{ open: '22:00', close: '02:00' }] } // Friday night into Saturday morning
  ];
  // Saturday 2026-12-19 01:15 Buenos Aires (-03:00) => 04:15 UTC -> still open from Friday 22:00-02:00!
  const satEarlyBsAs = Date.parse('2026-12-19T04:15:00Z');
  const rBsAs = Helpers.evaluateOpenStatus(overnightHours, 'America/Argentina/Buenos_Aires', satEarlyBsAs);
  assert.equal(rBsAs.isOpen, true);
  assert.equal(rBsAs.label, 'Abierto ahora · cierra a las 02:00');

  // Same UTC instant in Europe/Madrid (+01:00) is Saturday 05:15 -> closed!
  const rMadrid = Helpers.evaluateOpenStatus(overnightHours, 'Europe/Madrid', satEarlyBsAs);
  assert.equal(rMadrid.isOpen, false);

  // Saturday 2026-12-19 02:30 Buenos Aires (-03:00) => 05:30 UTC -> closed!
  const satClosedBsAs = Date.parse('2026-12-19T05:30:00Z');
  const rClosed = Helpers.evaluateOpenStatus(overnightHours, 'America/Argentina/Buenos_Aires', satClosedBsAs);
  assert.equal(rClosed.isOpen, false);
});
