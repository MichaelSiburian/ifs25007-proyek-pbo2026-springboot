#!/usr/bin/env node
/**
 * Menjaga pemisahan fitur. Aturan:
 *  1. core/     tidak boleh mengimpor features/ atau app/
 *  2. features/ tidak boleh mengimpor app/
 *  3. fitur A hanya boleh mengimpor fitur B lewat "@/features/B" (index.js), bukan file internalnya
 *  4. fitur A tidak boleh mengimpor fitur B jika B bukan dependensi yang diizinkan (lihat ALLOWED)
 * Jalankan: npm run check:boundaries
 */
import { readdirSync, readFileSync, statSync } from 'node:fs';
import { join, relative } from 'node:path';

const SRC = new URL('../src/', import.meta.url).pathname;
// fitur -> fitur lain yang boleh dipakai (kosong = berdiri sendiri)
const ALLOWED = { landing: ['game'] };

const walk = (d) => readdirSync(d).flatMap((f) => {
  const p = join(d, f);
  return statSync(p).isDirectory() ? walk(p) : /\.(js|vue)$/.test(f) ? [p] : [];
});

const errors = [];
for (const file of walk(SRC)) {
  const rel = relative(SRC, file);
  const [area, feat] = rel.split('/');
  const text = readFileSync(file, 'utf8');
  for (const m of text.matchAll(/(?:from|import)\s+['"]@\/([^'"]+)['"]/g)) {
    const target = m[1];
    const [tArea, tFeat, tRest] = target.split('/');
    const fail = (msg) => errors.push(`${rel}: ${msg} (impor "@/${target}")`);
    if (area === 'core' && (tArea === 'features' || tArea === 'app')) fail('core tidak boleh bergantung pada features/app');
    if (area === 'features' && tArea === 'app') fail('fitur tidak boleh bergantung pada app');
    if (area === 'features' && tArea === 'features' && tFeat !== feat) {
      if (tRest) fail(`impor fitur lain harus lewat index ("@/features/${tFeat}")`);
      if (!(ALLOWED[feat] || []).includes(tFeat)) fail(`fitur "${feat}" tidak diizinkan memakai fitur "${tFeat}"`);
    }
  }
}
if (errors.length) { console.error('Pelanggaran batas modul:\n' + errors.map((e) => ' - ' + e).join('\n')); process.exit(1); }
console.log('Batas modul OK: core mandiri, fitur tidak saling bergantung.');
