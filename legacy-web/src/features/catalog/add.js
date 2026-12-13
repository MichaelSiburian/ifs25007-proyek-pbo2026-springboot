import { CATS, PRODI } from '@/core/constants';
import { mk } from '@/core/db/seed';
import { S, save } from '@/core/db/store';
import { R, go, tmp } from '@/core/router/nav';
import { nb } from '@/core/services/notify';
import { shrink } from '@/core/ui/media';
import { fail, hd, toast, val } from '@/core/ui/overlay';
import { $ } from '@/core/utils';

/* ---------- ADD ITEM ---------- */
R.add = () => {
  tmp.ap = null;
  tmp.am = 'Pinjamkan';
  return `${hd('Tambah barang')}<div class="g2 rs" style="grid-template-columns:360px 1fr;align-items:start"><div class="cd"><div class="sm" style="font-size:14px;margin-bottom:10px">Tawarkan barang yang masih layak digunakan kepada mahasiswa lain.</div><div id="up" onclick="pickAdd()" style="border:2px dashed var(--mu);background:var(--in);border-radius:12px;height:260px;display:flex;flex-direction:column;align-items:center;justify-content:center;cursor:pointer;overflow:hidden;font-weight:700;gap:8px">${addph()}</div></div><div class="cd"><label class="l" style="margin-top:0">Nama produk<i>*</i></label><input class="in" id="an" list="dl" placeholder="Contoh: Kalkulator"><datalist id="dl">${['Kalkulator', 'Buku', 'Mouse', 'Kabel', 'Penggaris', 'Payung'].map((x) => `<option>${x}</option>`).join('')}</datalist><label class="l">Kategori<i>*</i></label><select class="in" id="ak"><option value="">Pilih kategori</option>${CATS.map((x) => `<option>${x}</option>`).join('')}</select><label class="l">Metode berbagi<i>*</i></label><div class="row" id="am"><button class="btn bo" onclick="setAm('Berikan')">🎁 Berikan</button><button class="btn bg" onclick="setAm('Pinjamkan')">🕒 Pinjamkan</button></div><div class="g2" style="grid-template-columns:1fr 1fr;gap:12px"><div><label class="l">Kondisi fisik<i>*</i></label><select class="in" id="akd"><option value="5">5.0 – Sangat Bagus</option><option value="4.5">4.5 – Sangat Bagus</option><option value="4">4.0 – Bagus</option><option value="3.5">3.5 – Bagus</option><option value="3">3.0 – Cukup</option></select></div><div id="amxw"><label class="l">Batas peminjaman (hari)<i>*</i></label><input class="in" id="amx" type="number" min="1" max="30" value="7"></div></div><label class="l">Direkomendasikan untuk program studi</label><div class="sm" style="margin-bottom:6px">Opsional. Dipakai sebagai referensi AI Search; kosongkan jika cocok untuk semua prodi.</div><div id="apr" style="display:grid;gap:6px">${PRODI.map((x) => `<label style="display:flex;gap:8px;align-items:center;font-size:14px"><input type="checkbox" value="${x}">${x}</label>`).join('')}</div><label class="l">Deskripsi<i>*</i></label><textarea class="in" id="ad" rows="5" placeholder="* Kondisi Fisik: 5.0 / 5.0 (Sangat Bagus)&#10;* Batas Peminjaman: Maksimal 7 Hari&#10;* Catatan Owner: Mohon dipergunakan dengan baik."></textarea><label style="display:flex;gap:8px;align-items:center;font-size:13px;margin-top:12px"><input type="checkbox" id="ag" checked>Saya telah membaca dan menyetujui seluruh ketentuan dalam panduan.</label><div class="er" id="aerr"></div><button class="btn bb" style="padding:12px 22px" onclick="pubAdd()">Publikasikan Produk</button></div></div>`;
};
export const addph = () =>
  tmp.ap
    ? `<img src="${tmp.ap}" style="width:100%;height:100%;object-fit:cover">`
    : '<span style="font-size:60px">🖼️</span>Unggah foto';
export function pickAdd() {
  const f = document.createElement('input');
  f.type = 'file';
  f.accept = 'image/*';
  f.onchange = async () => {
    if (f.files[0]) {
      tmp.ap = await shrink(f.files[0]);
      $('#up').innerHTML = addph();
    }
  };
  f.click();
}
export function setAm(v) {
  tmp.am = v;
  $('#am')
    .querySelectorAll('.btn')
    .forEach((c, i) => {
      c.className = 'btn ' + ((i == 0) == (v == 'Berikan') ? 'bg' : 'bo');
    });
  $('#amxw').hidden = v == 'Berikan';
}
export function pubAdd() {
  const n = val('an').trim(),
    k = val('ak'),
    d = val('ad').trim();
  if (!n || !k || !d) return fail('aerr', 'Nama produk, kategori, dan deskripsi wajib diisi.');
  if (!$('#ag').checked) return fail('aerr', 'Kamu harus menyetujui ketentuan panduan.');
  const id = S.items.reduce((a, b) => Math.max(a, b.id), 0) + 1,
    x = mk(
      id,
      n,
      k,
      'Tersedia',
      tmp.am == 'Berikan' ? 'Diberikan' : 'Dipinjamkan',
      0,
      S.me,
      '',
      +val('akd') || 5,
      d,
      { Akademik: '📚', Elektronik: '🔌', Pakaian: '👕', Lainnya: '📦' }[k],
    );
  delete x.rt;
  x.photo = tmp.ap;
  x.max = tmp.am == 'Berikan' ? 7 : Math.min(30, Math.max(1, +val('amx') || 7));
  x.prodi = [...document.querySelectorAll('#apr input:checked')].map((c) => c.value);
  x.ts = Date.now();
  S.items.push(x);
  nb(S.me, 'Barang dipublikasikan', n + ' kini tersedia untuk mahasiswa lain.', '📦');
  save();
  toast('Produk berhasil dipublikasikan dan tampil di Beranda');
  go('home', {}, 1);
}
