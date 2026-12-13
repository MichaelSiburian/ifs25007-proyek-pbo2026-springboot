import { ANG, PRODI } from '@/core/constants';
import { U, code, first, it, me } from '@/core/db/selectors';
import { S, save } from '@/core/db/store';
import { R, go } from '@/core/router/nav';
import { nb } from '@/core/services/notify';
import { thumb } from '@/core/ui/html';
import { fail, hd, toast, val } from '@/core/ui/overlay';
import { esc, today } from '@/core/utils';

/* ---------- BORROW ---------- */
R.borrow = (p) => {
  const i = it(p.id),
    u = me(),
    t = today();
  if (!i || i.hidden) return hd('Barang tidak tersedia');
  return `${hd(i.me == 'Diberikan' ? 'Permintaan barang' : 'Formulir Peminjaman')}<div class="g2 rs" style="grid-template-columns:300px 1fr;align-items:start"><div class="cd">${thumb(i, 200)}<h3 style="margin-top:10px">${esc(i.name)}</h3><div class="sm">Pemilik: ${esc(U(i.ow).name)}<br>Item ID: ${code(i)}<br>Maksimal ${i.max} hari</div></div><div class="cd"><div class="sm" style="font-size:14px">Lengkapi informasi berikut untuk mengajukan ${i.me == 'Diberikan' ? 'permintaan' : 'peminjaman'} barang.</div><label class="l">Barang yang dipinjam</label><input class="in" readonly value="${esc(i.name)}"><div class="g2"><div><label class="l">Nama Lengkap<i>*</i></label><input class="in" id="bn" value="${esc(u.full)}"></div><div><label class="l">NIM<i>*</i></label><input class="in" id="bm" value="${esc(u.nim)}"></div><div><label class="l">Program Studi<i>*</i></label><select class="in" id="bp">${PRODI.map((x) => `<option${x == u.prodi ? ' selected' : ''}>${x}</option>`).join('')}</select></div><div><label class="l">Angkatan<i>*</i></label><select class="in" id="ba">${ANG.map((x) => `<option${x == u.ang ? ' selected' : ''}>${x}</option>`).join('')}</select></div></div><label class="l">Nomor WhatsApp<i>*</i></label><input class="in" id="bw" value="${esc(u.wa)}" placeholder="Contoh: 08xxxxxxxxxx"><label class="l">🗓️ Pilih Durasi Peminjaman<i>*</i></label><div class="g2"><div><div class="sm">Mulai</div><input class="in" type="date" id="bs" min="${t}" value="${t}"></div><div><div class="sm">Selesai</div><input class="in" type="date" id="be" min="${t}"></div></div><div class="er" id="berr"></div><div class="row"><button class="btn bb" onclick="subBorrow(${i.id})">Konfirmasi</button><button class="btn br" onclick="back()">Batal</button></div></div></div>`;
};
export function subBorrow(id) {
  if (!it(id) || it(id).hidden) return toast('Barang ini sudah tidak tersedia.');
  const i = it(id),
    n = val('bn').trim(),
    m = val('bm').trim(),
    w = val('bw').trim().replace(/[\s-]/g, ''),
    s = val('bs'),
    e = val('be');
  if (!n || !m || !w || !s || !e) return fail('berr', 'Semua kolom bertanda * wajib diisi.');
  if (!/^[0-9A-Za-z]{7,12}$/.test(m)) return fail('berr', 'NIM tidak valid (contoh: 11S25007).');
  if (!/^(08|\+?628)\d{7,11}$/.test(w)) return fail('berr', 'Nomor WhatsApp tidak valid.');
  if (e < s) return fail('berr', 'Tanggal selesai tidak boleh sebelum tanggal mulai.');
  const d = (new Date(e) - new Date(s)) / 864e5 + 1;
  if (d > i.max)
    return fail('berr', 'Batas peminjaman maksimal ' + i.max + ' hari (dipilih ' + d + ' hari).');
  const l = {
    id: S.seq++,
    itemId: id,
    borrower: S.me,
    owner: i.ow,
    date: today(),
    st: 'Menunggu persetujuan',
    start: s,
    end: e,
  };
  S.loans.unshift(l);
  if (i.st == 'Tersedia') i.st = 'Menunggu';
  nb(
    i.ow,
    'Permintaan ' + (i.me == 'Diberikan' ? 'barang' : 'peminjaman') + ' baru',
    first(me().name) + ' ingin ' + (i.me == 'Diberikan' ? 'meminta ' : 'meminjam ') + i.name + ' milikmu.',
    '📦',
  );
  save();
  go('status', { l: l.id }, 1);
}
