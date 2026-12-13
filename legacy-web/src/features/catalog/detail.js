import { A } from '@/core/assets';
import { U, it, me, src } from '@/core/db/selectors';
import { S, save } from '@/core/db/store';
import { likeCount, liked, ratingText } from '@/core/services/item-stats';
import { removeItem } from '@/core/services/moderation';
import { R, draw, go, tmp } from '@/core/router/nav';
import { IMG, av, st } from '@/core/ui/html';
import { hd, toast } from '@/core/ui/overlay';
import { $, esc } from '@/core/utils';

/* ---------- DETAIL ---------- */
R.detail = (p) => {
  const i = it(p.id);
  if (!i || (i.hidden && me().role != 'admin')) return hd('Barang tidak tersedia');
  const o = U(i.ow),
    mineI = i.ow == S.me,
    fav = (S.fav[S.me] || {})[i.id],
    k = i.kd >= 4.5 ? 'Sangat Bagus' : 'Bagus',
    hero = i.img == 'cam' ? A.camBig : src(i),
    ad = me().role == 'admin';
  tmp.z = 0;
  return `${hd(esc(i.name), `<span class="pill pgy">${i.cat}</span>`)}<div class="g2 rs" style="align-items:start;grid-template-columns:1.1fr 1fr"><div class="cd" style="padding:12px"><div style="height:min(460px,60vw);border-radius:12px;overflow:hidden;background:var(--in);display:flex;align-items:center;justify-content:center;position:relative">${hero ? `<img id="hz" src="${hero}" style="width:100%;height:100%;object-fit:cover;transition:.3s">` : `<span style="font-size:120px">${i.emo || '📦'}</span>`}<span onclick="favT(${i.id})" style="position:absolute;right:14px;top:10px;font-size:30px;cursor:pointer;color:#f5b400;text-shadow:0 1px 3px rgba(0,0,0,.4)">${fav ? '★' : '☆'}</span></div>${
    hero
      ? `<div class="row" style="margin-top:10px">${[
          ['', 1],
          ['scale(1.7);transform-origin:70% 62%', 2],
          ['scale(1.7);transform-origin:25% 40%', 3],
        ]
          .map(
            (z, n) =>
              `<div class="slot" style="height:70px" onclick="zoomT('${z[0]}')">${IMG(i.img == 'cam' ? 'camBig' : i.img, z[0].replace(/scale\([^)]*\)/, '').slice(0, 0))}</div>`,
          )
          .join('')}</div>`
      : ''
  }</div>
<div class="cd"><div class="row"><h2 style="flex:1;font-size:28px">${esc(i.name)}</h2><button class="btn bo bs" onclick="share(${i.id})">🔗 Bagikan</button></div><div style="margin:8px 0;font-weight:700">${st(i.st)} (${i.st}) · <span class="pill pb">${i.me}</span> · ${ratingText(i.id)}</div>${i.hidden ? `<div class="pill pr" style="margin-bottom:8px">Dihapus/ditangguhkan${i.del ? ': ' + esc(i.del.reason) : ''}</div>` : ''}<div class="row" style="margin:0 0 10px;gap:10px"><button class="btn ${liked(i.id) ? 'br' : 'bo'} bs" onclick="likeT(${i.id})">${liked(i.id) ? '❤️ Disukai' : '🤍 Suka'}</button><span class="sm">${likeCount(i.id) ? (likeCount(i.id) >= 3 ? '🔥 Digemari · ' : '') + likeCount(i.id) + ' orang menyukai barang ini' : 'Jadilah yang pertama menyukai barang ini'}</span></div>${(i.prodi || []).length ? `<div class="sm" style="margin-bottom:8px">Direkomendasikan untuk: ${i.prodi.map(esc).join(', ')}</div>` : ''}
<div class="row" style="margin:14px 0;padding:12px;background:var(--in);border-radius:12px">${av(o, 52)}<div style="flex:1"><div class="sm">Pemilik</div><b>${esc(o.name)}</b><div class="sm">${esc(o.prodi)} ${esc(o.ang)}</div></div>${mineI ? '' : `<button class="btn bo bs" onclick="openChat(${o.id})">💬 Chat</button>`}</div>
<b>Spesifikasi &amp; Kondisi</b><ul style="margin:6px 0 16px;padding-left:20px;line-height:1.7"><li>Kondisi Fisik: ${i.kd.toFixed(1)} / 5.0 (${k})</li>${i.me == 'Diberikan' ? '' : `<li>Batas Peminjaman: Maksimal ${i.max} Hari</li>`}<li>Deskripsi: ${esc(i.note)}</li></ul>
${ad ? '' : mineI ? `<div class="row" style="flex-wrap:wrap"><button class="btn bo" onclick="toggleItem(${i.id})">${i.st == 'Tersedia' ? 'Tandai tidak tersedia' : 'Tandai tersedia'}</button><button class="btn br" onclick="delItem(${i.id})">Hapus barang</button></div>` : `<button class="btn bg bw" style="padding:14px;font-size:17px" onclick="startBorrow(${i.id})">${i.me == 'Diberikan' ? 'Minta barang' : 'Pinjam'}</button>`}</div></div>`;
};
export function zoomT(s) {
  const e = $('#hz');
  if (e)
    e.style.cssText = 'width:100%;height:100%;object-fit:cover;transition:.3s;' + (s ? 'transform:' + s : '');
}
export function favT(id) {
  const f = (S.fav[S.me] = S.fav[S.me] || {});
  f[id] = !f[id];
  save();
  draw();
  toast(f[id] ? 'Ditambahkan ke favorit' : 'Dihapus dari favorit');
}
export function likeT(id) {
  if (it(id).ow == S.me) return toast('Kamu tidak bisa menyukai barang milikmu sendiri.');
  const f = (S.likes[S.me] = S.likes[S.me] || {});
  f[id] = !f[id];
  save();
  draw();
}
export function share(id) {
  const i = it(id),
    t = i.name + ' di DelShare — Share More. Waste Less.';
  if (navigator.share) navigator.share({ title: 'DelShare', text: t }).catch(() => {});
  else {
    try {
      navigator.clipboard.writeText(t);
    } catch (e) {}
    toast('Teks barang disalin');
  }
}
export function toggleItem(id) {
  const i = it(id);
  if (i.st == 'Diberikan') return toast('Barang sudah diberikan, status tidak dapat diubah.');
  i.st = i.st == 'Tersedia' ? 'Dipinjamkan' : 'Tersedia';
  save();
  draw();
  toast('Status barang diperbarui');
}
export function delItem(id) {
  if (!confirm('Hapus barang ini dari DelShare?')) return;
  removeItem(id, { by: S.me, reason: 'Dihapus oleh pemilik' });
  toast('Barang dihapus');
  go('search', { mine: 1 }, 1);
}
export function startBorrow(id) {
  const i = it(id);
  if (!i || i.hidden) return toast('Barang ini sudah tidak tersedia.');
  if (i.ow == S.me) return toast('Ini barang milikmu sendiri.');
  if (i.st == 'Diberikan') return toast('Barang ini sudah diberikan kepada orang lain.');
  if (
    S.loans.some(
      (l) =>
        l.itemId == id &&
        l.borrower == S.me &&
        ['Menunggu persetujuan', 'Disetujui', 'Sedang dipinjam'].includes(l.st),
    )
  )
    return toast('Kamu sudah mengajukan barang ini.');
  if (i.st == 'Dipinjamkan' && !confirm('Barang sedang dipinjam. Tetap ajukan permintaan untuk antrean?'))
    return;
  go('borrow', { id });
}
export function openChat(uid) {
  go('chat', { n: uid }, 1);
}
