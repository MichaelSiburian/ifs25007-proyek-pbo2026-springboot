/**
 * Navigasi + registri tampilan.
 *
 * - `R`   : registri tampilan. Tiap fitur mengisi R.<namaRute> = (params) => 'HTML'
 *           (dan opsional R.<namaRute>_ = hook setelah render).
 * - `go`, `back`, `draw` : API navigasi yang dipakai semua fitur. Di balik layar memakai Vue Router,
 *           sehingga tombol Back/Forward browser dan URL (#/rute) bekerja.
 * - `guard` : aturan akses (login, admin) — dipakai Vue Router dan renderer.
 */
import { me } from '@/core/db/selectors';

export const R = {};
export const PUB = []; // rute publik (diisi dari meta.public pada routes fitur)
const ADMIN = []; // rute khusus admin
const SHARED = []; // rute yang boleh dibuka admin & user (profil, dll.)
export const tmp = {}; // state sementara tampilan aktif
export const TM = []; // timer yang dibatalkan saat pindah rute
export const cur = { r: 'landing', p: {} }; // rute aktif + parameternya
export const hooks = { afterRender: [], afterFrame: [] };

let router = null;
let redraw = () => {};
export const bindRouter = (r) => {
  router = r;
};
export const bindRenderer = (fn) => {
  redraw = fn;
};

export function registerRoutes(list) {
  for (const { name, meta = {} } of list) {
    if (meta.public) PUB.push(name);
    if (meta.admin) ADMIN.push(name);
    if (meta.shared) SHARED.push(name);
  }
}

export const homeFor = (u) => (u && u.role === 'admin' ? 'adash' : 'home');

/** Mengembalikan nama rute tujuan pengganti bila akses ditolak, atau null bila boleh. */
export function guard(name) {
  const u = me();
  if (u && PUB.includes(name)) return homeFor(u);
  if (!u && !PUB.includes(name)) return 'landing';
  if (u && u.role !== 'admin' && ADMIN.includes(name)) return homeFor(u);
  if (u && u.role === 'admin' && !ADMIN.includes(name) && !SHARED.includes(name)) return 'adash';
  return null;
}

export const clearTimers = () => {
  TM.forEach(clearTimeout);
  TM.length = 0;
};

export function go(r, p = {}, rep) {
  clearTimers();
  cur.r = r;
  cur.p = p;
  const loc = { name: r, state: { p } };
  return (rep ? router.replace(loc) : router.push(loc)).then((failure) => {
    if (failure) redraw(); // rute sama -> tetap render ulang dengan parameter baru
  });
}

export function back() {
  clearTimers();
  if (window.history.state && window.history.state.back) router.back();
  else go(homeFor(me()), {}, 1);
}

export const draw = () => redraw();
export const resetNav = () => go('landing', {}, 1);
