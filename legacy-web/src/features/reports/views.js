import { it } from '@/core/db/selectors';
import { S, save } from '@/core/db/store';
import { R, go, tmp } from '@/core/router/nav';
import { nb } from '@/core/services/notify';
import { CHK, IMG, OKI } from '@/core/ui/html';
import { slots } from '@/core/ui/media';
import { fail, hd, sheet, val } from '@/core/ui/overlay';
import { $, esc, fd, hm, today } from '@/core/utils';

/* ---------- REPORT ---------- */
R.report = () => {
  tmp.rt = 'Rusak';
  tmp.rp = [];
  const lst = [
    ...new Set([...S.items.filter((i) => !i.hidden).map((i) => i.name), 'Sepeda (barang pribadi)']),
  ];
  return `${hd('Laporkan masalah', `<button class="btn bo bs" onclick="go('reports')">Riwayat laporan</button>`)}<div class="cd" style="max-width:680px"><label class="l" style="margin-top:0">Apa yang terjadi?<i>*</i></label><div class="row" id="rt"><button class="chip on" onclick="setRt('Rusak')" style="padding:8px 28px">Rusak</button><button class="chip" onclick="setRt('Hilang')" style="padding:8px 28px">Hilang</button></div><label class="l">Barang<i>*</i></label><select class="in" id="rb"><option value="">Contoh: Kalkulator</option>${lst.map((n) => `<option>${esc(n)}</option>`).join('')}</select><label class="l">Kronologi<i>*</i></label><textarea class="in" id="rk" rows="4" placeholder="Kapan, di mana dan apa yang terjadi..."></textarea><div class="g2"><div><label class="l">Tanggal kejadian<i>*</i></label><input class="in" type="date" id="rd" max="${today()}"></div><div><label class="l">Lokasi kejadian<i>*</i></label><input class="in" id="rl"></div></div><label class="l">Bukti<i>*</i></label>${slots('rp', 3)}<div class="sm" style="margin:8px 0">Ket: minimal 1 foto</div><label style="display:flex;gap:8px;font-size:13px"><input type="checkbox" id="rc">Saya menyatakan bahwa informasi ini benar</label><div class="er" id="rer"></div><div class="row"><button class="btn bb" onclick="subRep()">Kirim laporan</button><button class="btn br" onclick="back()">Batal</button></div></div>`;
};
export function setRt(v) {
  tmp.rt = v;
  $('#rt')
    .querySelectorAll('.chip')
    .forEach((c) => c.classList.toggle('on', c.textContent == v));
}
export function subRep() {
  const b = val('rb'),
    k = val('rk').trim(),
    d = val('rd'),
    l = val('rl').trim(),
    p = (tmp.rp || []).filter(Boolean);
  if (!b || !k || !d || !l)
    return fail('rer', 'Barang, kronologi, tanggal, dan lokasi kejadian wajib diisi.');
  if (!p.length) return fail('rer', 'Unggah minimal 1 foto bukti.');
  if (!$('#rc').checked) return fail('rer', 'Centang pernyataan bahwa informasi ini benar.');
  const r = { id: S.seq++, uid: S.me, j: tmp.rt, b, k, d, l, p, t: hm(), day: today(), st: 'Diterima' };
  S.reports.unshift(r);
  nb(
    S.me,
    'Laporan diterima',
    'Laporan ' + tmp.rt.toLowerCase() + ' untuk ' + b + ' sedang menunggu peninjauan admin.',
    '📝',
  );
  save();
  go('rstatus', { r: r.id }, 1);
}
R.reports = () => {
  const l = S.reports.filter((r) => r.uid == S.me);
  return `${hd('Riwayat laporan')}${l.length ? l.map((r) => `<div class="cd row" style="margin-bottom:10px;cursor:pointer" onclick="go('rstatus',{r:${r.id}})"><div style="flex:1"><b>${r.j}: ${esc(r.b)}</b><div class="sm">${fd(r.day)}</div></div><span class="pill ${r.st == 'Selesai' ? 'pg' : r.st == 'Ditinjau' ? 'pb' : 'py'}">${r.st}</span></div>`).join('') : '<div class="cd c sm" style="padding:40px">Belum ada laporan.</div>'}`;
};
R.rstatus = (p) => {
  const r = S.reports.find((x) => x.id == p.r);
  if (!r) return hd('Laporan tidak ditemukan');
  const n = ['Diterima', 'Ditinjau', 'Selesai'].indexOf(r.st),
    S3 = [
      ['Diterima', 'Hari ini, ' + r.t],
      ['Ditinjau admin', 'Ketika jam akademik sedang berlangsung'],
      ['Selesai', r.res || 'Hasil dan tindak lanjut dicatat'],
    ];
  return `${hd('Status laporan')}<div class="cd" style="max-width:520px;margin:0 auto"><div class="c">${CHK()}<h2 style="color:var(--sk);margin:6px 0 20px">Laporan Terkirim!</h2></div>${S3.map((s, k) => `<div class="stp"><div class="ck" style="${k > n ? 'background:var(--in);color:var(--mu)' : ''}">${k < n || (k == n && k == 2) || k == 0 ? OKI : k == n ? '<span class="sp" style="width:18px;height:18px;border-width:3px"></span>' : '·'}</div><div><b>${s[0]}</b><div class="sm">${esc(s[1])}</div></div></div>`).join('')}<div class="row" style="background:#D8DFDA;color:#111;border-radius:10px;padding:10px;cursor:pointer" onclick="aiSug(${r.id})">${IMG('bot', 'width:34px')}<div><b>Saran penyelesaian dari AI</b><div class="sm" style="color:#444">Bandingkan kondisi awal dan kini untuk melihat solusi</div></div></div><div class="sm" style="margin:12px 0">Pembaruan akan dikirim lewat notifikasi, mohon cek secara berkala.</div><div class="c"><button class="btn bb" onclick="go('notif')">Lihat notifikasi</button></div></div>`;
};
export function aiSug(id) {
  const r = S.reports.find((x) => x.id == id),
    l = S.loans.find((x) => it(x.itemId).name == r.b && x.cond),
    c = l && l.cond,
    tr = (a, t) =>
      a
        ? `<div style="flex:1"><div class="sm"><b>${t}</b></div><div class="row" style="margin-top:4px">${a.ph
            .slice(0, 2)
            .map((x) => `<img src="${x}" style="width:48%;height:70px;object-fit:cover;border-radius:6px">`)
            .join('')}</div><div class="sm">Kondisi: ${a.k}</div></div>`
        : '';
  sheet(
    `<h3>Saran penyelesaian dari AI</h3>${c ? `<div class="row" style="align-items:flex-start">${tr(c.out, 'Kondisi awal')}${tr(c.in, 'Kondisi kini')}</div>` : '<div class="sm">Belum ada dokumentasi kondisi awal/akhir untuk barang ini.</div>'}<ol style="padding-left:18px;line-height:1.6">${r.j == 'Rusak' ? '<li>Kumpulkan bukti kondisi awal dan kondisi kini barang.</li><li>Diskusikan perbaikan atau penggantian dengan pemilik/pihak terkait.</li><li>Admin akan meninjau dan mencatat hasilnya.</li>' : '<li>Periksa kembali lokasi terakhir dan tanyakan pada pihak terkait.</li><li>Hubungi admin bila barang belum ditemukan dalam 1×24 jam.</li><li>Admin akan meninjau dan mencatat tindak lanjut.</li>'}</ol><div class="sm">Saran ini bersifat bantuan; keputusan akhir tetap oleh admin.</div><button class="btn bo bw" style="margin-top:10px" onclick="closeSh()">Tutup</button>`,
  );
}
