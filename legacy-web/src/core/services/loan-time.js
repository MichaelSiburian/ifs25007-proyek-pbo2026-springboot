import { today } from '@/core/utils';

/* --- sisa waktu pinjam --- */
export const SVGC =
  '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/></svg>';
export const dd = (a, b) => Math.round((new Date(a) - new Date(b)) / 864e5);
export function ltm(l) {
  if (l.st != 'Sedang dipinjam' || !l.end) return '';
  const d = dd(l.end, today()),
    bad = d < 0,
    t = bad ? 'Terlambat ' + -d + ' hari' : d == 0 ? 'Hari ini' : d + ' hari';
  return `<span class="ltm${bad ? ' lt-bad' : ''}" title="${bad ? 'Melewati batas kembali' : 'Sisa waktu peminjaman'}">${SVGC}${t}</span>`;
}
export function ldue() {
  return '';
}
