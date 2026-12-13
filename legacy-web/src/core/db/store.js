import { seed } from '@/core/db/seed';
import { toast } from '@/core/ui/overlay';

export let S;
try {
  S = JSON.parse(localStorage.getItem('delshare2'));
} catch (e) {}
if (!S || S.v !== 2) S = seed();
/* migrasi: data rating/like nyata menggantikan rating bawaan */
S.ratings = S.ratings || [];
S.likes = S.likes || {};
S.items.forEach((i) => {
  delete i.rt;
});
/* migrasi: pesan lama tanpa cap waktu (t) diberi tanggal agar pemisah Hari ini/Kemarin/tanggal benar */
(() => {
  const off = { '1|4': 1, '1|2': 2 };
  let ch = 0;
  Object.entries(S.chats || {}).forEach(([k, v]) => {
    let i = 0;
    (v.m || []).forEach((x) => {
      if (!x.t) {
        const d = new Date();
        d.setDate(d.getDate() - (off[k] || 0));
        const p = (x.h || '00:00').split(':');
        d.setHours(+p[0] || 0, +p[1] || 0, i++, 0);
        x.t = d.getTime();
        ch = 1;
      }
    });
  });
  if (ch)
    try {
      localStorage.setItem('delshare2', JSON.stringify(S));
    } catch (e) {}
})();
export const save = () => {
  try {
    localStorage.setItem('delshare2', JSON.stringify(S));
    return true;
  } catch (e) {
    try {
      toast('Penyimpanan browser penuh. Hapus beberapa foto/lampiran lama.');
    } catch (_) {}
    return false;
  }
};

export const setState = (n) => {
  S = n;
};
export const resetState = () => {
  S = seed();
};
