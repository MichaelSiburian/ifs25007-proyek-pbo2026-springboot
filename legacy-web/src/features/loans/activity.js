import { CATS } from '@/core/constants';
import { U, code, first, it, ln } from '@/core/db/selectors';
import { S, save } from '@/core/db/store';
import { R, draw, go, tmp } from '@/core/router/nav';
import { pillL } from '@/core/services/loan-status';
import { ldue, ltm } from '@/core/services/loan-time';
import { nb } from '@/core/services/notify';
import { rateBtn } from '@/features/loans/rating';
import { IMG, QR, thumb } from '@/core/ui/html';
import { hd, toast } from '@/core/ui/overlay';
import { dAgo, esc, fd, today } from '@/core/utils';

R.status = (p) => {
  const l = ln(p.l),
    i = it(l.itemId),
    ap = l.st == 'Disetujui';
  return `${hd('Status permintaan')}<div class="cd c" style="max-width:520px;margin:0 auto"><div style="font-size:70px;line-height:1">${ap ? '✅' : '🕒'}</div><h2 style="color:var(--sk);margin:8px 0 4px">${l.st == 'Menunggu persetujuan' ? 'Permintaan Terkirim!' : l.st == 'Disetujui' ? 'Permintaan Disetujui!' : l.st}</h2><div class="sm">${esc(i.name)} · ${l.start ? fd(l.start) + ' – ' + fd(l.end) : ''}</div>${['Menunggu persetujuan', 'Disetujui'].includes(l.st) ? `<div style="margin:24px 0 10px;font-weight:500">Tunjukkan QR Code ini kepada Peminjam/Penerima</div>${QR('DELSHARE|PICK|' + l.id + '|' + code(i), 210)}<div style="margin:12px 0;font-weight:600">Item ID: ${code(i)}</div><div class="sm" style="max-width:380px;margin:auto">Warning: Sebelum Scan harap cek dan dokumentasikan kondisi barang terlebih dahulu. <a onclick="go('cond',{l:${l.id},ph:'out'})">klik disini</a></div><div class="row" style="justify-content:center;margin-top:18px;flex-wrap:wrap"><button class="btn bo" onclick="go('scan',{l:${l.id},m:'pickup'})">${IMG('qris', 'height:22px;border-radius:3px')} Buka pemindai</button><button class="btn br bs" onclick="cancelLoan(${l.id})">Batalkan</button></div>` : ''}<div style="margin-top:20px"><button class="btn bo" onclick="go('activity',{},1)">Lihat aktivitas</button></div></div>`;
};
export function cancelLoan(id) {
  if (!confirm('Batalkan permintaan ini?')) return;
  const l = ln(id);
  l.st = 'Dibatalkan';
  const i = it(l.itemId);
  if (i.st == 'Menunggu') i.st = 'Tersedia';
  nb(
    l.owner,
    'Permintaan dibatalkan',
    first(U(l.borrower).name) + ' membatalkan permintaan ' + i.name + '.',
    '❌',
  );
  save();
  toast('Permintaan dibatalkan');
  go('activity', {}, 1);
}
R.activity = (p) => {
  tmp.ac = tmp.ac || 'Semua';
  tmp.at = tmp.at || 'all';
  return `${hd('Aktivitas saya')}<div class="sm" style="margin:-8px 0 12px;font-size:14px">Pantau permintaan dan transaksi barangmu.</div><div class="row" style="flex-wrap:wrap;margin-bottom:12px">${[
    ['all', 'Semua'],
    ['mine', 'Pinjaman saya'],
    ['in', 'Permintaan masuk'],
  ]
    .map(
      (x) =>
        `<span class="chip ${tmp.at == x[0] ? 'on' : ''}" onclick="tmp.at='${x[0]}';go('activity',{},1)">${x[1]}</span>`,
    )
    .join(
      '',
    )}<span style="flex:1"></span><div class="chips">${['Semua', ...CATS].map((c) => `<span class="chip ${c == tmp.ac ? 'on' : ''}" onclick="tmp.ac='${c}';go('activity',{},1)">${c}</span>`).join('')}</div></div><div id="al">${al()}</div>`;
};
export function al() {
  const u = S.me,
    ls = S.loans
      .filter(
        (l) =>
          (l.owner == u || l.borrower == u) &&
          !it(l.itemId).hidden &&
          (tmp.ac == 'Semua' || it(l.itemId).cat == tmp.ac) &&
          (tmp.at == 'all' || (tmp.at == 'mine' ? l.borrower == u : l.owner == u)),
      )
      .sort((a, b) => b.date.localeCompare(a.date) || b.id - a.id);
  if (!ls.length) return '<div class="cd c sm" style="padding:40px">Belum ada aktivitas.</div>';
  let h = '',
    ld = '';
  ls.forEach((l) => {
    const i = it(l.itemId),
      own = l.owner == u;
    if (l.date != ld) {
      h += `<h3 style="margin:18px 0 8px;font-size:15px;color:var(--mu)">${l.date == today() ? 'Aktivitas terbaru' : dAgo(l.date) == 1 ? 'Kemarin' : fd(l.date)}</h3>`;
      ld = l.date;
    }
    const ac = [];
    if (l.st == 'Menunggu persetujuan') {
      own
        ? ac.push(
            `<button class="btn bg bs" onclick="event.stopPropagation();decide(${l.id},1)">Setujui</button><button class="btn br bs" onclick="event.stopPropagation();decide(${l.id},0)">Tolak</button>`,
          )
        : ac.push(
            `<button class="btn bo bs" onclick="event.stopPropagation();go('status',{l:${l.id}})">Lihat QR</button>`,
          );
    } else if (l.st == 'Disetujui')
      ac.push(
        own
          ? `<button class="btn bb bs" onclick="event.stopPropagation();go('scan',{l:${l.id},m:'pickup'})">Scan serah-terima</button>`
          : `<button class="btn bo bs" onclick="event.stopPropagation();go('status',{l:${l.id}})">Lihat QR</button>`,
      );
    else if (l.st == 'Sedang dipinjam')
      ac.push(
        own
          ? `<button class="btn bb bs" onclick="event.stopPropagation();go('scan',{l:${l.id},m:'return'})">Scan pengembalian</button>`
          : `<button class="btn bg bs" onclick="event.stopPropagation();go('ret',{l:${l.id}})">Kembalikan</button>`,
      );
    ac.push(rateBtn(l));
    h += `<div class="cd row" style="margin-bottom:10px;cursor:pointer;flex-wrap:wrap" onclick="openLoan(${l.id})"><div style="width:84px;height:76px;border-radius:10px;overflow:hidden;flex:none">${thumb(i, 76)}</div><div style="flex:1;min-width:160px"><b style="font-size:16px">${esc(i.name)}</b><div class="sm">${own ? 'Peminjam: ' + esc(U(l.borrower).name) + ' · saya pemilik' : 'Pemilik: ' + esc(U(l.owner).name)}</div><div class="sm">${fd(l.date)}</div>${ldue(l)}</div>${pillL(l.st)}${ltm(l)}<div class="row">${ac.join('')}</div></div>`;
  });
  return h;
}
export function openLoan(id) {
  const l = ln(id);
  if (it(l.itemId).hidden) return toast('Barang ini sudah tidak tersedia.');
  if (['Menunggu persetujuan', 'Disetujui'].includes(l.st)) {
    l.borrower == S.me ? go('status', { l: id }) : go('scan', { l: id, m: 'pickup' });
  } else if (l.st == 'Sedang dipinjam')
    l.borrower == S.me ? go('ret', { l: id }) : go('scan', { l: id, m: 'return' });
  else if (l.st == 'Selesai') go('done', { l: id, m: 'return' });
  else toast('Permintaan ini ' + l.st.toLowerCase() + '.');
}
export function decide(id, ok) {
  const l = ln(id),
    i = it(l.itemId);
  if (ok) {
    l.st = 'Disetujui';
    S.loans.forEach((o) => {
      if (o.id != l.id && o.itemId == l.itemId && o.st == 'Menunggu persetujuan') {
        o.st = 'Ditolak';
        nb(o.borrower, 'Permintaan ditolak', i.name + ' sudah disetujui untuk peminjam lain.', '❌');
      }
    });
    nb(
      l.borrower,
      'Permintaan disetujui',
      first(U(l.owner).name) + ' menyetujui permintaan ' + i.name + '. Tunjukkan QR saat serah-terima.',
      '✅',
    );
  } else {
    l.st = 'Ditolak';
    if (i.st == 'Menunggu') i.st = 'Tersedia';
    nb(
      l.borrower,
      'Permintaan ditolak',
      first(U(l.owner).name) + ' menolak permintaan ' + i.name + '.',
      '❌',
    );
  }
  save();
  toast(ok ? 'Permintaan disetujui' : 'Permintaan ditolak');
  draw();
}
