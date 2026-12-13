import { CATS } from '@/core/constants';
import { S } from '@/core/db/store';
import { rating } from '@/core/services/item-stats';
import { R, tmp } from '@/core/router/nav';
import { hd } from '@/core/ui/overlay';
import { $, esc } from '@/core/utils';
import { icard } from '@/features/catalog/home';

R.search = (p) => {
  tmp.sq = p.q || '';
  tmp.sc = p.cat || 'Semua';
  tmp.sm = p.mine ? 'mine' : '';
  tmp.ss = '';
  tmp.so = 'baru';
  return `${hd(p.mine ? 'Barang saya' : 'Cari barang')}<div class="g2 rs ldv" style="grid-template-columns:240px 1fr;align-items:start"><aside class="cd"><label class="l" style="margin-top:0">Kata kunci</label><input id="sq" class="in" placeholder="Cari barang atau kebutuhan..." value="${esc(tmp.sq)}" oninput="tmp.sq=this.value;sl()"><label class="l">Kategori</label><div class="chips" style="flex-wrap:wrap" id="sc">${['Semua', ...CATS].map((c) => `<span class="chip" onclick="tmp.sc='${c}';sl()">${c}</span>`).join('')}</div><label class="l">Status</label><select class="in" id="ssf" onchange="tmp.ss=this.value;sl()"><option value="">Semua status</option><option>Tersedia</option><option>Menunggu</option><option>Dipinjamkan</option><option>Diberikan</option></select><label class="l">Metode</label><select class="in" id="smf" onchange="tmp.sme=this.value;sl()"><option value="">Semua</option><option>Dipinjamkan</option><option>Diberikan</option></select><label class="l">Urutkan</label><select class="in" onchange="tmp.so=this.value;sl()"><option value="baru">Terbaru</option><option value="rating">Rating tertinggi</option><option value="nama">Nama A–Z</option></select></aside><section><div class="sm" id="sn" style="margin-bottom:10px;font-weight:600"></div><div class="grid" id="slst"></div></section></div>`;
};
R.search_ = (p) => {
  tmp.sme = '';
  sl();
  p.f && $('#sq').focus();
};
export function sl() {
  document.querySelectorAll('#sc .chip').forEach((c) => c.classList.toggle('on', c.textContent == tmp.sc));
  const q = tmp.sq.toLowerCase().trim();
  let l = S.items.filter(
    (i) =>
      !i.hidden &&
      (tmp.sc == 'Semua' || i.cat == tmp.sc) &&
      (tmp.sm != 'mine' || i.ow == S.me) &&
      (!tmp.ss || i.st == tmp.ss) &&
      (!tmp.sme || i.me == tmp.sme) &&
      (!q || (i.name + ' ' + i.cat + ' ' + i.note).toLowerCase().includes(q)),
  );
  l.sort(
    tmp.so == 'rating'
      ? (a, b) => rating(b.id).avg - rating(a.id).avg || rating(b.id).n - rating(a.id).n
      : tmp.so == 'nama'
        ? (a, b) => a.name.localeCompare(b.name)
        : (a, b) => b.id - a.id,
  );
  $('#sn').textContent = l.length + ' barang' + (tmp.sm == 'mine' ? '' : ' tersedia untuk dijelajahi');
  $('#slst').innerHTML = l.length
    ? l.map(icard).join('')
    : `<div class="cd c" style="grid-column:1/-1;padding:40px">Barang <b>"${esc(tmp.sq)}"</b> belum ditemukan.<div class="row" style="justify-content:center;margin-top:14px;flex-wrap:wrap"><button class="btn bb" onclick="go('aiin')">Cari dengan AI Search</button><button class="btn bo" onclick="go('add')">Tawarkan barang ini</button></div></div>`;
}
