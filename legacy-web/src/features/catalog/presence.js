import { S, save } from '@/core/db/store';
import { R } from '@/core/router/nav';
import { av } from '@/core/ui/html';
import { sheet } from '@/core/ui/overlay';
import { $, esc } from '@/core/utils';

/* --- pengguna aktif --- */
export const ONL = 3e5;
export function seenNow() {
  if (!S.me) return;
  (S.seen = S.seen || {})[S.me] = Date.now();
  save();
}
/* Online = benar-benar terlihat aktif (heartbeat) dalam 5 menit terakhir. Tidak ada data rekaan. */
export function isOn(u) {
  if (u.id == S.me) return true;
  const t = (S.seen || {})[u.id];
  return !!t && Date.now() - t < ONL;
}
export const stLab = (u) => (u.role == 'admin' ? 'Admin' : u.status || 'Mahasiswa'),
  stCls = (u) => (u.role == 'admin' ? 'ad' : /dosen/i.test(u.status || '') ? 'ds' : '');
const row = (u) =>
  `<div class="ur" style="cursor:default"><span class="uav">${av(u, 40)}<i></i></span><span style="min-width:0"><b>${esc(u.name)}${u.id == S.me ? ' (kamu)' : ''}</b><span class="ust ${stCls(u)}">${esc(stLab(u))}</span></span></div>`;
const online = () =>
  S.users.filter(isOn).sort((a, b) => (b.id == S.me) - (a.id == S.me) || a.name.localeCompare(b.name));
export function actHtml() {
  const l = online();
  return (
    `<h3 style="margin-bottom:8px">Pengguna aktif<span class="onc"><i class="od"></i>${l.length}</span></h3>` +
    (l.slice(0, 4).map(row).join('') || '<div class="sm">Tidak ada pengguna aktif.</div>') +
    (l.length > 4
      ? `<button class="btn bo bs bw" style="margin-top:8px" onclick="actMore()">Lihat lainnya (${l.length - 4})</button>`
      : '')
  );
}
export function actMore() {
  sheet(
    `<h3>Pengguna aktif (${online().length})</h3><div style="max-height:60vh;overflow:auto">${online().map(row).join('')}</div>`,
  );
}
R.home_ = () => {
  seenNow();
};
const beat = () => {
  if (!S.me || document.hidden) return;
  seenNow();
  const a = $('#act');
  a && (a.innerHTML = actHtml());
};
setInterval(beat, 20000);
document.addEventListener('visibilitychange', beat);
