import { U } from '@/core/db/selectors';
import { S, save } from '@/core/db/store';
import { R, draw, go, tmp } from '@/core/router/nav';
import { removeItem, restoreItem } from '@/core/services/moderation';
import { nb } from '@/core/services/notify';
import { score } from '@/core/services/score';
import { av, st } from '@/core/ui/html';
import { closeSh, fail, sheet, toast, val } from '@/core/ui/overlay';
import { esc, fd } from '@/core/utils';

/* ---------- ADMIN ---------- */
export const stc = (a, b, c) =>
  `<div class="cd"><div class="sm">${a}</div><div style="font-size:34px;font-weight:800">${b}</div><div class="sm">${c || ''}</div></div>`;
R.adash = () => {
  const u = S.users.filter((x) => x.role == 'user'),
    op = S.reports.filter((r) => r.st != 'Selesai');
  return `<h1 style="font-size:26px;margin-bottom:14px">Dashboard Admin</h1><div class="g4">${stc('Pengguna', u.length, 'mahasiswa terdaftar')}${stc('Barang', S.items.filter((i) => !i.hidden).length, S.items.filter((i) => i.hidden).length + ' dihapus')}${stc('Transaksi aktif', S.loans.filter((l) => ['Disetujui', 'Sedang dipinjam'].includes(l.st)).length, S.loans.filter((l) => l.st == 'Selesai').length + ' selesai')}${stc('Laporan terbuka', op.length, S.reports.length + ' total')}</div><div class="cd" style="margin-top:16px"><div class="row"><h3 style="flex:1">Laporan terbaru</h3><a onclick="go('areports')">Kelola →</a></div>${
    S.reports.length
      ? `<table><tr><th>Pelapor</th><th>Jenis</th><th>Barang</th><th>Tanggal</th><th>Status</th></tr>${S.reports
          .slice(0, 5)
          .map(
            (r) =>
              `<tr onclick="go('areports')" style="cursor:pointer"><td>${esc(U(r.uid).name)}</td><td>${r.j}</td><td>${esc(r.b)}</td><td>${fd(r.day)}</td><td>${r.st}</td></tr>`,
          )
          .join('')}</table>`
      : '<div class="sm">Belum ada laporan.</div>'
  }</div>`;
};
R.areports = () =>
  `<h1 style="font-size:24px;margin-bottom:14px">Laporan masalah</h1>${S.reports.length ? S.reports.map((r) => `<div class="cd" style="margin-bottom:12px"><div class="row" style="flex-wrap:wrap"><b style="flex:1">${r.j}: ${esc(r.b)}</b><span class="pill ${r.st == 'Selesai' ? 'pg' : r.st == 'Ditinjau' ? 'pb' : 'py'}">${r.st}</span></div><div class="sm">Pelapor: ${esc(U(r.uid).name)} (${esc(U(r.uid).nim)}) · ${fd(r.d)} · ${esc(r.l)}</div><p>${esc(r.k)}</p>${r.p.length ? `<div class="row">${r.p.map((x) => `<img src="${x}" style="width:90px;height:70px;object-fit:cover;border-radius:8px">`).join('')}</div>` : ''}${r.res ? `<div class="sm" style="margin-top:6px">Catatan admin: ${esc(r.res)}</div>` : ''}${r.st != 'Selesai' ? `<div class="row" style="margin-top:10px;flex-wrap:wrap">${r.st == 'Diterima' ? `<button class="btn bb bs" onclick="rep(${r.id},'Ditinjau')">Mulai tinjau</button>` : ''}<button class="btn bg bs" onclick="repDone(${r.id})">Selesaikan</button></div>` : ''}</div>`).join('') : '<div class="cd c sm" style="padding:40px">Belum ada laporan.</div>'}`;
export function rep(id, s, res) {
  const r = S.reports.find((x) => x.id == id);
  r.st = s;
  if (res) r.res = res;
  nb(
    r.uid,
    'Laporan ' + s.toLowerCase(),
    'Laporan ' +
      r.j.toLowerCase() +
      ' ' +
      r.b +
      ' kini berstatus ' +
      s +
      '.' +
      (res ? ' Catatan: ' + res : ''),
    s == 'Selesai' ? '✅' : '📝',
  );
  save();
  draw();
  toast('Status laporan diperbarui');
}
export function repDone(id) {
  sheet(
    `<h3>Selesaikan laporan</h3><label class="l" style="margin-top:0">Hasil &amp; tindak lanjut</label><textarea class="in" id="rr" rows="4"></textarea><div class="er" id="rre"></div><button class="btn bg bw" onclick="if(!val('rr').trim())return fail('rre','Isi hasil dan tindak lanjut.');closeSh();rep(${id},'Selesai',val('rr').trim())">Simpan &amp; tandai selesai</button>`,
  );
}
R.ausers = () =>
  `<h1 style="font-size:24px;margin-bottom:14px">Pengguna</h1><div class="cd" style="overflow:auto"><table><tr><th>Nama</th><th>NIM</th><th>Prodi</th><th>Email</th><th>Poin sem.</th><th>Status</th><th></th></tr>${S.users
    .filter((u) => u.role == 'user')
    .map(
      (u) =>
        `<tr><td><div class="row">${av(u, 30)}${esc(u.name)}</div></td><td>${esc(u.nim)}</td><td>${esc(u.prodi)}</td><td>${esc(u.email)}</td><td>${score(u.id).s.pts}</td><td>${u.blocked ? '<span class="pill pr">Nonaktif</span>' : '<span class="pill pg">Aktif</span>'}</td><td><button class="btn bo bs" onclick="const u=U(${u.id});u.blocked=!u.blocked;save();draw()">${u.blocked ? 'Aktifkan' : 'Nonaktifkan'}</button></td></tr>`,
    )
    .join('')}</table></div>`;
R.aitems = () => {
  const tr = tmp.aiv == 'del',
    L = S.items.filter((i) => (tr ? i.hidden : !i.hidden)),
    nd = S.items.filter((i) => i.hidden).length;
  return `<h1 style="font-size:24px;margin-bottom:14px">Barang</h1><div class="row" style="margin-bottom:12px"><span class="chip ${tr ? '' : 'on'}" onclick="tmp.aiv='';draw()">Aktif</span><span class="chip ${tr ? 'on' : ''}" onclick="tmp.aiv='del';draw()">Dihapus (${nd})</span></div><div class="cd" style="overflow:auto">${
    L.length
      ? `<table><tr><th>Barang</th><th>Kategori</th><th>Pemilik</th><th>${tr ? 'Dihapus oleh · alasan' : 'Metode'}</th><th>Status</th><th></th></tr>${L.map(
          (i) =>
            `<tr><td>${esc(i.name)}</td><td>${i.cat}</td><td>${esc(U(i.ow).name)}</td><td>${tr ? esc(i.del ? U(i.del.by).name + ' · ' + i.del.reason + ' · ' + fd(new Date(i.del.at).toISOString().slice(0, 10)) : '-') : i.me}</td><td>${st(i.st)} ${i.st}</td><td><div class="row" style="flex-wrap:nowrap"><button class="btn bo bs" onclick="adminChat(${i.ow})">Hubungi</button>${tr ? `<button class="btn bg bs" onclick="adminRestore(${i.id})">Pulihkan</button>` : `<button class="btn br bs" onclick="adminRemove(${i.id})">Hapus</button>`}</div></td></tr>`,
        ).join('')}</table>`
      : `<div class="sm" style="padding:16px">${tr ? 'Tidak ada barang yang dihapus.' : 'Belum ada barang.'}</div>`
  }</div>`;
};
export function adminRemove(id) {
  sheet(
    `<h3>Hapus / tangguhkan barang</h3><div class="sm">Pemilik akan diberi tahu lewat notifikasi dan chat. Transaksi aktif otomatis dibatalkan dan dapat dipulihkan.</div><label class="l">Alasan<i>*</i></label><textarea class="in" id="rmr" rows="3"></textarea><div class="er" id="rme"></div><button class="btn br bw" onclick="adminRemoveOk(${id})">Hapus barang</button>`,
  );
}
export function adminRemoveOk(id) {
  const r = val('rmr').trim();
  if (!r) return fail('rme', 'Alasan wajib diisi.');
  closeSh();
  removeItem(id, { by: S.me, reason: r });
  draw();
  toast('Barang dihapus dan pemilik diberi tahu');
}
export function adminRestore(id) {
  restoreItem(id, S.me);
  draw();
  toast('Barang dipulihkan dengan status sebelumnya');
}
export function adminChat(ow) {
  const k = [S.me, ow].sort((x, y) => x - y).join('|');
  S.chats[k] = S.chats[k] || { m: [], un: {} };
  go('chat', { n: ow }, 1);
}
