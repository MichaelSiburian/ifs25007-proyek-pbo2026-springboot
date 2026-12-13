import { U, me } from '@/core/db/selectors';
import { S, save } from '@/core/db/store';
import { R, tmp } from '@/core/router/nav';
import { IMG, QR, av } from '@/core/ui/html';
import { toast, val } from '@/core/ui/overlay';
import { $, ago, esc, fd, today } from '@/core/utils';
import { dkey, fcard, msgsHtml, pushMsg, tm } from '@/features/chat/attachments';

/* ---------- CHAT ---------- */
export const ck = (a, b) => [a, b].sort((x, y) => x - y).join('|'),
  mychats = () =>
    Object.entries(S.chats)
      .filter(([k]) => k.split('|').includes(String(S.me)))
      .map(([k, v]) => ({ k, o: +k.split('|').find((x) => x != S.me), v }));
export const pv = (m) => {
  const x = m.m[m.m.length - 1];
  return x
    ? x.k == 'img'
      ? '📷 ' + (x.x || 'Foto')
      : x.k == 'file'
        ? '📄 ' + x.name
        : x.x || (x.k == 'qr' ? '📷 QR Code' : x.k == 'ok' ? '✅ Permintaan diterima' : 'Pesan')
    : 'Mulai percakapan';
};
/* Chat hanya dengan pemilik barang (yang mempublikasikan sesuatu), admin, atau lawan transaksi. */
export const canChat = (n) =>
  me().role == 'admin' ||
  U(n).role == 'admin' ||
  S.items.some((i) => i.ow == n && !i.hidden) ||
  S.loans.some((l) => (l.owner == n && l.borrower == S.me) || (l.borrower == n && l.owner == S.me));
R.chat = (p) => {
  if (p.n && !S.chats[ck(S.me, p.n)] && !canChat(p.n)) {
    toast('Chat hanya tersedia dengan pengguna yang mempublikasikan barang.');
    p = {};
  }
  if (p.n && !S.chats[ck(S.me, p.n)]) S.chats[ck(S.me, p.n)] = { m: [], un: {} };
  const c = mychats();
  tmp.cn = p.n || null;
  tmp.cq = '';
  if (p.n) {
    const cc = S.chats[ck(S.me, p.n)];
    cc.un[S.me] = 0;
    cc.m.forEach((x) => {
      if (x.f == p.n) x.s = 3;
    });
    save();
  }
  return `<div class="cd chat ${p.n ? 'has' : ''}"><div class="lst"><div style="padding:14px"><h2>Pesan</h2><input class="in" style="margin-top:10px" placeholder="🔍 Cari percakapan..." oninput="clf(this.value)"></div><div class="sm" style="padding:0 14px">SEMUA PERCAKAPAN</div><div id="cl">${cli(c, p.n, '')}</div></div><div class="thr">${p.n ? thr(p.n) : '<div class="c sm" style="margin:auto;font-size:15px">Pilih percakapan untuk mulai mengobrol 💬</div>'}</div></div>`;
};
export const lt = (v) => {
    const x = v.m[v.m.length - 1];
    return (x && x.t) || 0;
  },
  ctime = (v) => {
    const x = v.m[v.m.length - 1];
    if (!x) return '';
    if (!x.t) return x.h || '';
    const k = dkey(x.t);
    return k == today() ? tm(x) : k == ago(1) ? 'Kemarin' : fd(k);
  };
export const cli = (c, n, q) => {
  const l = c
    .filter((x) => !q || (U(x.o).name + pv(x.v)).toLowerCase().includes(q))
    .sort((a, b) => lt(b.v) - lt(a.v));
  return l.length
    ? l
        .map(
          (x) =>
            `<div class="li ${x.o == n ? 'on' : ''}" onclick="go('chat',{n:${x.o}},1)">${av(U(x.o), 48)}<div style="flex:1;min-width:0"><b>${esc(U(x.o).name)}</b><div class="sm" style="white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${esc(pv(x.v))}</div></div><div class="clt"><small>${ctime(x.v)}</small>${x.v.un[S.me] ? `<span class="pill pg" style="background:#2e9b3f;color:#fff;border-radius:10px">${x.v.un[S.me]}</span>` : ''}</div></div>`,
        )
        .join('')
    : '<div class="sm c" style="padding:20px">Tidak ada percakapan.</div>';
};
export function clf(q) {
  tmp.cq = q.toLowerCase();
  $('#cl').innerHTML = cli(mychats(), tmp.cn, tmp.cq);
}
export const thr = (n) => {
  const o = U(n),
    m = S.chats[ck(S.me, n)];
  return `<div class="row" style="padding:10px 14px;border-bottom:1px solid var(--ln)"><a class="bk mo" onclick="go('chat',{},1)" style="color:var(--tx)">←</a>${av(o, 44)}<div style="flex:1;min-width:0"><b style="font-size:16px;display:block">${esc(o.name)}</b><div class="sm" id="cst">${tmp.typ == n ? 'sedang mengetik…' : esc(o.prodi || '')}</div></div><a class="bk" onclick="toast('Panggilan video belum tersedia di prototipe')">📹</a><a class="bk" onclick="toast('Panggilan suara belum tersedia di prototipe')">📞</a></div><div class="msgs" id="cm">${msgsHtml(m.m)}</div><div class="row" style="padding:10px 14px;border-top:1px solid var(--ln)"><button class="btn bo cat" aria-label="Lampirkan foto atau dokumen" onclick="attMenu(${n})">📎</button><button class="btn bo cat" aria-label="Ambil foto dengan kamera" onclick="camOpen(${n})">📷</button><input class="in" id="ci" placeholder="Tulis pesan..." style="border-radius:20px" onkeydown="event.key=='Enter'&&send(${n})"><button class="btn" style="border-radius:50%;width:42px;height:42px;padding:0" aria-label="Kirim" onclick="send(${n})">➤</button></div>`;
};
R.chat_ = () => {
  const c = $('#cm');
  c && (c.scrollTop = c.scrollHeight);
};
export function bub(x) {
  const me_ = x.f == S.me,
    c = 'bub' + (me_ ? ' me' : ''),
    tk = me_
      ? `<span class="tk${x.s == 3 || x.s == null ? ' rd' : ''}" title="${x.s == 1 ? 'Terkirim' : x.s == 2 ? 'Diterima' : 'Dibaca'}" aria-label="${x.s == 1 ? 'Terkirim' : x.s == 2 ? 'Diterima' : 'Dibaca'}">${x.s == 1 ? '✓' : '✓✓'}</span>`
      : '',
    t = `<small>${tm(x)}${tk}</small>`,
    cap =
      x.x && (x.k == 'img' || x.k == 'file')
        ? `<div class="cap">${esc(x.x).replace(/\n/g, '<br>')}</div>`
        : '';
  if (x.k == 'qr') return `<div class="${c}" style="padding:8px">${QR('DELSHARE-CHAT', 170)}${t}</div>`;
  if (x.k == 'ok')
    return `<div class="${c}" style="text-align:center;font-weight:700;color:var(--okt)"><div style="font-size:44px">✅</div>Permintaan sukses diterima!<small>${tm(x)}</small></div>`;
  if (x.k == 'img')
    return `<div class="${c}" style="padding:6px;max-width:260px">${x.d ? `<img class="cimg" src="${x.d}" alt="Foto terkirim" onclick="zoomImg(this.src)">` : IMG('lady', 'width:100%;display:block;border-radius:8px')}${cap}${t}</div>`;
  if (x.k == 'file') return `<div class="${c}" style="max-width:300px">${fcard(x)}${cap}${t}</div>`;
  return `<div class="${c}">${esc(x.x).replace(/\n/g, '<br>')}${t}</div>`;
}
export const RE = [
  'Baik kak 👍',
  'Siap, terima kasih ya kak',
  'Oke, nanti saya kabari lagi',
  'Boleh kak, silakan',
  'Baik, sampai ketemu di kampus!',
];
export function send(n) {
  const v = val('ci').trim();
  if (!v) return;
  $('#ci').value = '';
  pushMsg(n, { x: v });
}
