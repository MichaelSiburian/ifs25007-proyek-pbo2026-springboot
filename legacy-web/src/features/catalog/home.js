import { U, first, it, me } from '@/core/db/selectors';
import { S } from '@/core/db/store';
import { R } from '@/core/router/nav';
import { pillL } from '@/core/services/loan-status';
import { ltm } from '@/core/services/loan-time';
import { rating } from '@/core/services/item-stats';
import { newFor } from '@/core/services/new-items';
import { score } from '@/core/services/score';
import { IMG, st, thumb } from '@/core/ui/html';
import { esc } from '@/core/utils';
import { actHtml } from '@/features/catalog/presence';

/* ---------- HOME / SEARCH ---------- */
export const NEW_MS = 864e5,
  isNew = (i) => !!(i.ts && Date.now() - i.ts < NEW_MS),
  NEWI = isNew,
  agoT = (t) => {
    const m = Math.floor((Date.now() - t) / 6e4);
    return m < 1
      ? 'baru saja'
      : m < 60
        ? m + ' menit lalu'
        : m < 1440
          ? Math.floor(m / 60) + ' jam lalu'
          : Math.floor(m / 1440) + ' hari lalu';
  };
export const icard = (i) => {
  const o = U(i.ow),
    nw = isNew(i);
  return `<div class="cd ic${nw ? ' isnew' : ''}" onclick="go('detail',{id:${i.id}})"><div style="position:relative">${thumb(i)}<span class="pill pgy" style="position:absolute;left:8px;top:8px;background:var(--cd)">${i.me}</span><b style="position:absolute;right:8px;top:8px;background:var(--cd);border-radius:8px;padding:1px 7px;font-size:12px">${rating(i.id).n ? '⭐ ' + rating(i.id).avg.toFixed(1) : 'Baru'}</b>${nw ? '<span class="newb">BARU</span>' : ''}</div><div style="padding:12px 14px"><b style="font-size:16px">${esc(i.name)}</b><div class="sm" style="margin-top:3px">${i.cat} · ${esc(first(o.name))}</div><div style="margin-top:8px;font-weight:600;font-size:13px">${st(i.st)} ${i.st}${nw ? `<span class="newt">Baru · ${agoT(i.ts)}</span>` : ''}</div></div></div>`;
};
R.home = () => {
  const u = me(),
    sc = score(u.id).m,
    mine = S.loans
      .filter(
        (l) =>
          (l.owner == u.id || l.borrower == u.id) &&
          !it(l.itemId).hidden &&
          ['Menunggu persetujuan', 'Disetujui', 'Sedang dipinjam'].includes(l.st),
      )
      .slice(0, 4),
    inc = S.loans.filter((l) => l.owner == u.id && l.st == 'Menunggu persetujuan').length;
  return `<div class="g2 rs" style="grid-template-columns:1fr 340px;align-items:start"><div><h1 style="font-size:26px">Halo ${esc(first(u.name))} 👋</h1><div style="color:var(--mu);margin:2px 0 14px">Butuh sesuatu hari ini?</div><div class="row" style="margin-bottom:18px"><div class="cd" style="flex:1;display:flex;gap:10px;align-items:center;padding:4px 14px">🔍<input class="in" style="background:none" placeholder="Cari barang atau kebutuhan..." onkeydown="event.key=='Enter'&&go('search',{q:this.value})"></div><button class="btn bb" style="padding:14px 18px" onclick="go('aiin')">${IMG('bot', 'width:22px;border-radius:5px')} AI Search</button></div>
<h3 style="margin-bottom:10px">Jelajahi kategori</h3><div class="g4" style="margin-bottom:24px">${[
    ['Akademik', '#DDE8E0', '📖'],
    ['Elektronik', '#D8DFDA', '🔌'],
    ['Pakaian', '#E0DCD7', '👕'],
    ['Lainnya', '#FFD273', '⋯'],
  ]
    .map(
      (c) =>
        `<div onclick="go('search',{cat:'${c[0]}'})" class="stat" style="background:${c[1]};cursor:pointer;box-shadow:var(--sh)"><div style="font-size:24px">${c[2]}</div>${c[0]}</div>`,
    )
    .join('')}</div>
<div class="row" style="margin-bottom:10px"><h3 style="flex:1">Saran untukmu</h3><a onclick="go('search')">Lihat semua →</a></div><div class="grid">${(() => {
    const pn = newFor();
    return [...S.items]
      .filter((i) => !i.hidden && i.st != 'Diberikan' && !pn.includes(i))
      .sort((a, b) => (b.ts || 0) - (a.ts || 0));
  })()
    .slice(0, 9)
    .map(icard)
    .join('')}</div></div>
<aside style="display:flex;flex-direction:column;gap:16px"><div class="cd"><div class="sm">Poin bulan ini</div><div style="font-size:40px;font-weight:800">${sc.pts}</div><div class="sm">${sc.k} kontribusi · ${sc.p} orang berbeda</div><button class="btn bo bw bs" style="margin-top:10px" onclick="go('score')">Lihat skor kontribusi</button></div>
<div class="cd"><h3 style="margin-bottom:8px">Aktivitas terbaru ${inc ? `<span class="pill pr">${inc} permintaan masuk</span>` : ''}</h3>${mine.length ? mine.map((l) => `<div class="row arow" tabindex="0" role="button" style="border-bottom:1px solid var(--ln)" onkeydown="event.key=='Enter'&&openLoan(${l.id})" onclick="openLoan(${l.id})"><div style="flex:1"><b>${esc(it(l.itemId).name)}</b><div class="sm">${l.owner == u.id ? 'Peminjam: ' + esc(first(U(l.borrower).name)) : 'Pemilik: ' + esc(first(U(l.owner).name))}</div></div>${pillL(l.st)}${ltm(l, 1)}</div>`).join('') : '<div class="sm">Belum ada aktivitas.</div>'}<a onclick="go('activity')" style="display:block;margin-top:10px">Semua aktivitas →</a></div>
<div class="cd" id="act">${actHtml()}</div></aside></div>`;
};
