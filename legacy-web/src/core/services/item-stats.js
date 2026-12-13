/**
 * Statistik barang yang dihitung dari data nyata (bukan angka bawaan):
 * - rating   : rata-rata bintang dari peminjam/penerima yang transaksinya sudah selesai
 * - like     : jumlah pengguna yang menyukai barang
 */
import { S } from '@/core/db/store';

export const rating = (id) => {
  const r = (S.ratings || []).filter((x) => x.itemId == id);
  return { n: r.length, avg: r.length ? r.reduce((a, x) => a + x.stars, 0) / r.length : 0 };
};
export const ratingText = (id) => {
  const r = rating(id);
  return r.n ? `⭐ ${r.avg.toFixed(1)} (${r.n})` : 'Belum ada rating';
};
export const likeCount = (id) => Object.values(S.likes || {}).filter((m) => m && m[id]).length;
export const liked = (id) => !!((S.likes || {})[S.me] || {})[id];
