import { A } from '@/core/assets';
import { me } from '@/core/db/selectors';
import { S } from '@/core/db/store';
import { R } from '@/core/router/nav';
import { score } from '@/core/services/score';
import { av, thumb } from '@/core/ui/html';
import { hd, toast } from '@/core/ui/overlay';
import { esc, fd, today } from '@/core/utils';

/* ---------- SCORE ---------- */
R.score = () => {
  const sc = score(S.me),
    m = sc.m;
  return `${hd('Skor kontribusi')}<div class="g2 rs" style="grid-template-columns:1fr 1fr;align-items:start"><div><div class="cd" style="background:#FFD273;color:#111;display:flex;gap:16px;align-items:center"><span style="font-size:56px;font-weight:700">${m.pts}</span><div><b style="font-size:20px">Poin bulan ini</b><div>${m.k} kontribusi - ${m.p} orang berbeda</div></div><span style="margin-left:auto;font-size:28px">✅</span></div><div class="row" style="background:#D8DFDA;color:#111;border-radius:12px;padding:10px 14px;margin-top:14px;font-weight:600;align-items:flex-start"><span style="font-size:26px">💡</span>AI mendeteksi 4 kali meminjamkan kalkulator ke orang yang sama (Rafi) dalam 14 hari. Poinnya diturunkan sesuai aturan, tidak ada hukuman. Kontribusi lain tidak terpengaruh.</div><div class="sm" style="margin:16px 0;font-size:13px">Poin tidak bergantung pada harga barang dan baru dihitung setelah kedua pihak mengonfirmasi pengembalian tanpa adanya laporan terkait masalah pada saat peminjaman.</div><div class="row" style="flex-wrap:wrap"><button class="btn bb" onclick="go('summary')">Lihat akumulasi poin Semester ini</button><button class="btn bo" onclick="go('rules')">Cara poin dihitung</button></div></div>
<div><div style="margin-bottom:8px"><b style="font-size:17px">Rincian terbaru</b><div class="sm">Seminggu terakhir</div></div>${sc.L.length ? sc.L.map((e) => `<div class="cd row" style="margin-bottom:10px"><div style="width:64px;height:60px;border-radius:8px;overflow:hidden;flex:none">${thumb({ img: e.img, emo: '📦' }, 60)}</div><div style="flex:1"><b>${esc(e.n)}</b><div>Ke ${esc(e.to)} - ${fd(e.iso)}</div><span class="pill ${e.c}">${esc(e.tag)}</span></div><b style="font-size:20px">+${e.p}</b></div>`).join('') : '<div class="cd c sm" style="padding:30px">Belum ada kontribusi. Pinjamkan barangmu untuk mulai mengumpulkan poin.</div>'}</div></div>`;
};
R.rules = () =>
  `${hd('Sistem penghitungan poin')}<div style="max-width:760px"><p style="color:var(--mu);font-weight:600;font-size:15px">Poin dihitung dari siapa yang kamu bantu, bukan dari harga barang.</p><div class="g4" style="margin:14px 0">${[
    ['10', 'Orang baru', 'Pertama kali', '#DDE8E0'],
    ['5', 'Orang sama', 'Kedua kali', '#D8DFDA'],
    ['2', 'Orang sama', 'Ketiga kali', '#FFD273'],
    ['0', 'Orang sama', 'Keempat dst.', '#E0DCD7'],
  ]
    .map(
      (x) =>
        `<div class="stat" style="background:${x[3]}"><div style="font-size:22px">${x[0]}</div>${x[1]}<div class="sm" style="color:#444">${x[2]}</div></div>`,
    )
    .join(
      '',
    )}</div><div class="cd" style="line-height:1.55"><b>Aturan Pemberian Poin Kontribusi</b><br>Poin kontribusi diberikan kepada pengguna yang meminjamkan barang kepada pengguna lain setelah transaksi memenuhi ketentuan DelShare. Pengguna yang memberikan barang secara cuma-cuma tidak memperoleh poin, sehingga pengguna yang memiliki lebih banyak barang atau kemampuan ekonomi lebih tinggi tidak otomatis memperoleh keuntungan dalam sistem penilaian.<br>Pemberian poin mengikuti ketentuan berikut:<ol><li>Pembatasan per barang: Barang yang sama hanya dapat menghasilkan poin dari satu transaksi peminjaman dalam satu hari untuk mencegah peminjaman berulang demi mengumpulkan poin.</li><li>Pembatasan transaksi antar pengguna: Perhitungan transaksi antara pengguna yang sama diatur ulang setiap semester.</li><li>Batas kontribusi harian: Maksimal tiga transaksi peminjaman dapat menghasilkan poin bagi setiap pengguna dalam satu hari.</li><li>Konfirmasi penyelesaian: Poin diberikan setelah pengembalian barang dikonfirmasi oleh kedua pihak dan tidak terdapat laporan masalah yang masih terbuka terkait transaksi tersebut.</li></ol>Ketentuan ini bertujuan mendorong peminjaman barang yang bertanggung jawab, mencegah manipulasi poin, dan menjaga agar penilaian kontribusi tidak semata-mata menguntungkan pengguna yang memiliki lebih banyak barang.</div><div class="cd" style="background:#D8DFDA;color:#111;margin-top:16px;font-weight:600"><b>Contoh</b><br>Kamu meminjamkan ke Rafi empat kali: 10 + 5 + 2 + 0 = 17 poin.<br>Meminjamkan ke empat orang berbeda: 10 + 10 + 10 + 10 = 40 poin.<br>Kontribusi ke Rafi tetap tercatat, hanya poinnya yang turun.</div></div>`;
R.summary = () => {
  const u = me(),
    s = score(u.id).s;
  return `${hd('Ringkasan', `<button class="btn bb bs noprint" onclick="dlPdf()">⬇ Unduh PDF</button>`)}<div class="cd" style="max-width:560px"><div style="background:#6b7580;border-radius:12px;padding:8px"><div style="background:#FFD273;color:#111;border-radius:8px;padding:10px 14px">SEMESTER 3<div><b style="font-size:42px">${s.pts}</b> <span>${s.k} kontribusi - ${s.p} orang berbeda</span></div></div><div class="row" style="padding:12px 4px;align-items:flex-start">${u.av && A[u.av] ? `<img src="${A.michaelBig}" style="width:110px;height:136px;object-fit:cover;border-radius:8px;border:1px solid #000">` : av(u, 100)}<div style="color:#ffeaa0;font-size:20px;line-height:1.3">${esc(u.full)}<br>${esc(u.nim)}<br>${esc(u.prodi)}</div></div></div>${[
    ['Kode verifikasi', 'MHS-AS-07-23-' + u.id],
    ['Dibuat', fd(today())],
    ['Dasar perhitungan', 'Poin'],
  ]
    .map(
      (x) =>
        `<div class="row" style="justify-content:space-between;margin-top:12px;font-size:16px"><span>${x[0]}</span><b>${x[1]}</b></div>`,
    )
    .join(
      '',
    )}<div class="sm" style="margin-top:20px">Skor adalah indikator pendukung, tanpa peringkat otomatis dan tanpa memperhitungkan harga barang. Penilaian akhir tetap oleh pihak kampus.</div></div>`;
};
export async function dlPdf() {
  const u = me(),
    s = score(u.id).s,
    L = [
      'DelShare - Ringkasan Kontribusi',
      '',
      'Semester 3',
      'Nama: ' + u.full,
      'NIM: ' + u.nim,
      'Program studi: ' + u.prodi,
      'Total poin: ' + s.pts,
      'Kontribusi: ' + s.k + ' (' + s.p + ' orang berbeda)',
      'Kode verifikasi: MHS-AS-07-23-' + u.id,
      'Dibuat: ' + fd(today()),
      'Dasar perhitungan: Poin',
      '',
      'Skor adalah indikator pendukung, tanpa peringkat otomatis dan tanpa',
      'memperhitungkan harga barang. Penilaian akhir tetap oleh pihak kampus.',
    ];
  let c = 'BT /F1 14 Tf 50 780 Td 22 TL\n';
  L.forEach((x) => (c += '(' + x.replace(/[^\x20-\x7e]/g, '').replace(/[\\()]/g, '\\$&') + ') Tj T*\n'));
  c += 'ET';
  const o = [
    '<</Type/Catalog/Pages 2 0 R>>',
    '<</Type/Pages/Kids[3 0 R]/Count 1>>',
    '<</Type/Page/Parent 2 0 R/MediaBox[0 0 595 842]/Contents 5 0 R/Resources<</Font<</F1 4 0 R>>>>>>',
    '<</Type/Font/Subtype/Type1/BaseFont/Helvetica>>',
    '<</Length ' + c.length + '>>stream\n' + c + '\nendstream',
  ];
  let p = '%PDF-1.4\n',
    x = [];
  o.forEach((q, i) => {
    x.push(p.length);
    p += i + 1 + ' 0 obj\n' + q + '\nendobj\n';
  });
  const xr = p.length;
  p +=
    'xref\n0 6\n0000000000 65535 f \n' +
    x.map((n) => String(n).padStart(10, '0') + ' 00000 n \n').join('') +
    'trailer<</Size 6/Root 1 0 R>>\nstartxref\n' +
    xr +
    '\n%%EOF';
  try {
    const d = window.claude && (await window.claude.use('downloads')),
      bl = new Blob([p], { type: 'application/pdf' });
    if (d) await d.save({ filename: 'Ringkasan-Kontribusi-DelShare.pdf', data: bl });
    else {
      const a = document.createElement('a');
      a.href = URL.createObjectURL(bl);
      a.download = 'Ringkasan-Kontribusi-DelShare.pdf';
      a.click();
    }
  } catch (e) {
    if (!e || e.code != 'declined') toast('Unduhan tidak dapat dilakukan di tampilan ini');
  }
}
