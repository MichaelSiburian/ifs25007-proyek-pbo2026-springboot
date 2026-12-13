import { U, first, me, src } from '@/core/db/selectors';
import { S, save } from '@/core/db/store';
import { PUB, cur, draw, go, tmp } from '@/core/router/nav';
import { newFor } from '@/core/services/new-items';
import { toast } from '@/core/ui/overlay';
import { esc } from '@/core/utils';

export function nbar() {
  let b = document.getElementById('nbar');
  const u = S.me && me(),
    ok = u && u.role != 'admin' && !PUB.includes(cur.r),
    l = ok ? newFor() : [],
    sig = l.map((i) => i.id).join(',');
  if (!l.length || tmp.nbd == sig) {
    b && b.remove();
    return;
  }
  const one = l.length == 1,
    i0 = l[0],
    tt = one ? 'Barang baru: ' + esc(i0.name) : l.length + ' barang baru ditambahkan',
    sb = one
      ? esc(first(U(i0.ow).name)) + ' baru menambahkan · ketuk untuk lihat di Beranda'
      : l
          .slice(0, 2)
          .map((i) => esc(i.name))
          .join(', ') +
        (l.length > 2 ? ' +' + (l.length - 2) + ' lainnya' : '') +
        ' · ketuk untuk lihat';
  const h = `<button class="nbb" onclick="refreshNew()" aria-label="Lihat barang baru di Beranda"><span class="nbi">${one && src(i0) ? `<img src="${src(i0)}" alt="">` : one ? esc(i0.emo || '📦') : '🆕'}</span><span class="nbt"><b>${tt}</b><small>${sb}</small></span></button><button class="nbx" aria-label="Tutup" onclick="dismissNew()">✕</button>`;
  if (!b) {
    b = document.createElement('div');
    b.id = 'nbar';
    b.className = 'nbin';
    document.body.appendChild(b);
  }
  if (b.dataset.sig != sig) {
    b.dataset.sig = sig;
    b.innerHTML = h;
  }
}
export function dismissNew() {
  (S.hs = S.hs || {})[S.me] = Date.now();
  save();
  nbar();
  if (cur.r == 'home') draw();
}
export function refreshNew() {
  const l = newFor();
  (S.hs = S.hs || {})[S.me] = Date.now();
  tmp.nbd = null;
  save();
  go('home', {}, 1);
  window.scrollTo({ top: 0 });
  toast(l.length + ' barang baru dimuat di Beranda');
}
