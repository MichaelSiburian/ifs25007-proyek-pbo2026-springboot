/**
 * Penghapusan barang yang bisa dipulihkan (soft delete) beserta dampaknya ke transaksi,
 * notifikasi, dan chat admin → pemilik. Dipakai oleh pemilik dan admin.
 */
import { U, it } from '@/core/db/selectors';
import { S, save } from '@/core/db/store';
import { nb } from '@/core/services/notify';
import { hm } from '@/core/utils';

const ACTIVE = ['Menunggu persetujuan', 'Disetujui', 'Sedang dipinjam'];
const key = (a, b) => [a, b].sort((x, y) => x - y).join('|');

export function removeItem(id, { by, reason }) {
  const i = it(id);
  if (!i || i.hidden) return;
  const admin = U(by).role === 'admin';
  i.hidden = 1;
  i.del = { by, at: Date.now(), reason: reason || '' };
  S.loans.forEach((l) => {
    if (l.itemId != id || !ACTIVE.includes(l.st)) return;
    l.susp = { prev: l.st };
    l.st = 'Dibatalkan';
    nb(
      l.borrower,
      'Transaksi dibatalkan',
      `${i.name} ${admin ? 'ditangguhkan admin' : 'dihapus pemiliknya'}, permintaanmu otomatis dibatalkan.`,
      '🚫',
    );
  });
  if (admin) {
    nb(i.ow, 'Barang ditangguhkan admin', `${i.name} ditangguhkan. Alasan: ${reason}`, '🚫', 'chat:' + by);
    const k = key(by, i.ow);
    const c = (S.chats[k] = S.chats[k] || { m: [], un: {} });
    c.m.push({
      f: by,
      x: `Barang "${i.name}" ditangguhkan. Alasan: ${reason}`,
      h: hm(),
      t: Date.now(),
      s: 1,
    });
    c.un[i.ow] = (c.un[i.ow] || 0) + 1;
  }
  save();
}

export function restoreItem(id, by) {
  const i = it(id);
  if (!i || !i.hidden) return;
  delete i.hidden;
  delete i.del;
  S.loans.forEach((l) => {
    if (l.itemId != id || !l.susp) return;
    l.st = l.susp.prev;
    delete l.susp;
    nb(
      l.borrower,
      'Transaksi dipulihkan',
      `${i.name} tersedia kembali, status permintaanmu dikembalikan.`,
      '♻️',
    );
  });
  nb(i.ow, 'Barang dipulihkan', `${i.name} kembali tampil di DelShare dengan status sebelumnya.`, '♻️');
  save();
}
