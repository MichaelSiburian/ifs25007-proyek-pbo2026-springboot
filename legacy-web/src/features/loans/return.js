import { U, code, first, it, ln, retCode } from '@/core/db/selectors';
import { S, save } from '@/core/db/store';
import { R, go } from '@/core/router/nav';
import { nb } from '@/core/services/notify';
import { CHK, QR, thumb } from '@/core/ui/html';
import { fail, hd, toast, val } from '@/core/ui/overlay';
import { rateBox } from '@/features/loans/rating';
import { esc, fd, hm, today } from '@/core/utils';

/* ---------- RETURN / SCAN / DONE ---------- */
R.ret = (p) => {
  const l = ln(p.l);
  return `${hd('Kembalikan barang')}<div class="cd c" style="max-width:520px;margin:0 auto"><div style="margin-top:10px">${QR('DELSHARE|RET|' + l.id + '|' + retCode(l), 220)}</div><div style="font-weight:700;margin-top:16px;font-size:17px">Kode: ${retCode(l)}</div><div class="sm" style="margin:16px 0;font-size:13px">Pemilik akan memindai QR ini untuk mengonfirmasi bahwa barang sudah kembali ke tangannya.</div><div style="display:inline-block;background:#fdf03a;color:#111;padding:6px 12px;font-weight:600;cursor:pointer" onclick="go('scan',{l:${l.id},m:'return'})">Menunggu pemilik memindai</div><div class="sm" style="margin-top:8px">Mode demo: ketuk status di atas untuk membuka pemindai pemilik.</div><div style="margin-top:18px"><a onclick="go('cond',{l:${l.id},ph:'in'})" style="font-weight:600">Cek &amp; dokumentasikan kondisi barang saat dikembalikan</a></div></div>`;
};
R.scan = (p) => {
  const l = ln(p.l),
    i = it(l.itemId),
    ex = p.m == 'return' ? retCode(l) : code(i);
  return `${hd('Scan pengambilan')}<div class="cd c" style="max-width:520px;margin:0 auto"><b style="font-size:16px">Arahkan kamera ke QR Code dari peminjam</b><div style="width:240px;height:240px;background:#333;margin:18px auto;position:relative;overflow:hidden;border-radius:6px"><svg width="240" height="240" style="position:absolute;inset:0"><g fill="none" stroke="#4F725D" stroke-width="4" stroke-linecap="round"><path d="M8 40V12a4 4 0 014-4h28M200 8h28a4 4 0 014 4v28M8 200v28a4 4 0 004 4h28M200 232h28a4 4 0 004-4v-28"/></g></svg><i style="position:absolute;left:26px;right:26px;height:3px;background:#4F725D;animation:sc 2.4s ease-in-out infinite"></i></div><div class="cd row" style="text-align:left;background:var(--in)"><div style="width:84px;flex:none">${thumb(i, 70)}</div><div><b>${esc(i.name)}</b><div class="sm">Item ID: ${code(i)}<br>${p.m == 'return' ? 'Pengembalian' : 'Serah-terima'} · ${esc(U(l.borrower).name)} → ${esc(U(l.owner).name)}</div></div></div><div class="sm" style="margin:12px 0">QR yang dipindai harus cocok dengan pinjaman ini.</div><div class="row"><input class="in" id="sk" placeholder="Kode QR (contoh: ${ex})"><button class="btn bo" onclick="$('#sk').value='${ex}'">Pindai (simulasi)</button></div><div class="er" id="ser"></div>${S.me != l.owner ? '<div class="sm">Mode demo: hanya pemilik yang berwenang memindai pada penggunaan sebenarnya.</div>' : ''}<button class="btn bb" style="margin-top:12px;line-height:1.2" onclick="scanOK(${l.id},'${p.m}')">Konfirmasi barang diterima</button></div>`;
};
export function award(l, i) {
  const w = first(U(l.borrower).name),
    own = U(l.owner),
    n =
      ((own.pairBase && own.pairBase[w]) || 0) +
      S.log.filter((e) => e.owner == l.owner && e.to == w && e.tag != 'Diberikan').length +
      1,
    td = today(),
    ex = S.log.filter((e) => e.owner == l.owner && e.iso == td);
  let p = [10, 5, 2][n - 1] ?? 0,
    tag = n == 1 ? 'Pengguna baru' : n == 2 ? 'kedua kali' : n == 3 ? 'ketiga kali' : 'ke-' + n + ' kali',
    c = n == 1 ? 'pg' : n == 2 ? 'pb' : 'pp';
  if (i.me == 'Diberikan') {
    p = 0;
    tag = 'Diberikan';
    c = 'pv';
  } else if (ex.some((e) => e.n == i.name)) {
    p = 0;
    tag = 'Barang sama hari ini';
    c = 'py';
  } else if (ex.length >= 3) {
    p = 0;
    tag = 'Batas harian';
    c = 'py';
  }
  S.log.unshift({ owner: l.owner, n: i.name, img: i.img, to: w, iso: td, p, tag, c });
  return p;
}
export function scanOK(id, m) {
  const l = ln(id),
    i = it(l.itemId),
    v = val('sk').trim().toUpperCase().replace('#', ''),
    ex = (m == 'return' ? retCode(l) : code(i)).toUpperCase().replace('#', '');
  if (!v) return fail('ser', 'Pindai atau masukkan kode QR terlebih dahulu.');
  if (v !== ex) return fail('ser', 'QR tidak cocok dengan transaksi ini.');
  let msg = '';
  if (m == 'pickup' && i.me == 'Diberikan') {
    l.st = 'Selesai';
    i.st = 'Diberikan';
    l.picked = l.back = hm();
    l.backd = today();
    l.late = false;
    award(l, i);
    S.loans.forEach((o) => {
      if (o.id != l.id && o.itemId == l.itemId && ['Menunggu persetujuan', 'Disetujui'].includes(o.st)) {
        o.st = 'Ditolak';
        nb(o.borrower, 'Permintaan ditolak', i.name + ' sudah diberikan kepada orang lain.', '❌');
      }
    });
    nb(
      l.borrower,
      'Barang diterima',
      i.name + ' telah diberikan kepadamu. Beri rating di menu Aktivitas.',
      '✅',
    );
    nb(
      l.owner,
      'Serah-terima berhasil',
      i.name + ' telah diberikan kepada ' + first(U(l.borrower).name) + '.',
      '✅',
    );
  } else if (m == 'pickup') {
    l.st = 'Sedang dipinjam';
    i.st = 'Dipinjamkan';
    l.picked = hm();
    nb(
      l.borrower,
      'Barang diterima',
      i.name + ' telah diterima. Kembalikan sebelum ' + (l.end ? fd(l.end) : 'batas waktu') + '.',
      '✅',
    );
    nb(
      l.owner,
      'Serah-terima berhasil',
      i.name + ' telah diserahkan kepada ' + first(U(l.borrower).name) + '.',
      '✅',
    );
  } else {
    l.st = 'Selesai';
    l.back = hm();
    l.backd = today();
    l.late = !!(l.end && today() > l.end);
    i.st = 'Tersedia';
    const p = award(l, i);
    msg =
      S.me == l.owner
        ? p
          ? '+' + p + ' poin ditambahkan ke skor kontribusimu'
          : 'Transaksi tercatat (0 poin sesuai aturan)'
        : 'Poin dikirim ke skor kontribusi pemilik';
    nb(
      l.borrower,
      'Transaksi selesai',
      'Pengembalian ' + i.name + ' telah dikonfirmasi pemilik. Beri rating di menu Aktivitas.',
      '✅',
    );
    nb(
      l.owner,
      'Transaksi selesai',
      'Pengembalian ' + i.name + ' dikonfirmasi.' + (p ? ' +' + p + ' poin.' : ''),
      '✅',
    );
  }
  save();
  go('done', { l: id, m }, 1);
  msg && toast(msg);
}
R.done = (p) => {
  const l = ln(p.l),
    i = it(l.itemId),
    r = p.m == 'return',
    late = r && l.end && today() > l.end,
    o = first(U(l.owner).name) + '(pemilik)',
    b = first(U(l.borrower).name) + '(peminjam)',
    rows = r
      ? [
          ['Dipindai oleh', o],
          ['Dikembalikan oleh', b],
          ['Tepat waktu?', late ? 'Tidak' : 'Ya'],
        ]
      : [
          ['Diserahkan oleh', o],
          ['Diterima oleh', b],
          i.me == 'Diberikan'
            ? ['Jenis', 'Pemberian · tidak dikembalikan']
            : ['Batas kembali', l.end ? fd(l.end) : '-'],
        ];
  return `${hd('Kembali')}<div class="cd c" style="max-width:520px;margin:0 auto">${CHK()}<h2 style="color:var(--sk);margin:8px 0 18px">${r ? 'Barang sudah kembali' : 'Barang sudah diterima'}</h2><div class="cd row" style="text-align:left;background:var(--in)"><div style="width:84px;flex:none">${thumb(i, 70)}</div><div><b>${esc(i.name)}</b><div class="sm">Item ID: ${code(i)}<br>${r ? 'Dikembalikan hari ini ' + (l.back || hm()) : 'Diambil hari ini ' + (l.picked || hm())}</div></div></div><div style="margin:20px 6px">${rows.map((x, n) => `<div class="row" style="justify-content:space-between;margin-bottom:8px;font-size:16px"><span>${x[0]}</span><b style="${n == 2 ? 'color:var(--b)' : ''}">${x[1]}</b></div>`).join('')}</div><div class="sm">${r ? 'Poin akan dikirimkan langsung pada skor kontribusi pemilik' : i.me == 'Diberikan' ? 'Barang ini diberikan, tidak perlu dikembalikan.' : 'Jangan lupa kembalikan barang sebelum batas waktu.'}</div>${rateBox(l)}<button class="btn bb" style="margin-top:18px" onclick="go('activity',{},1)">Lihat aktivitas</button></div>`;
};
