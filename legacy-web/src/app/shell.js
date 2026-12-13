import { first, me } from '@/core/db/selectors';
import { cur } from '@/core/router/nav';
import { IMG, av } from '@/core/ui/html';
import { $, esc } from '@/core/utils';
import { cbadge } from '@/features/chat';
import { unread } from '@/features/notifications';

export function shell(b) {
  const u = me(),
    ad = u.role == 'admin',
    L = ad
      ? [
          ['adash', 'Dashboard'],
          ['areports', 'Laporan'],
          ['ausers', 'Pengguna'],
          ['aitems', 'Barang'],
          ['chat', 'Pesan'],
        ]
      : [
          ['home', 'Beranda'],
          ['search', 'Cari'],
          ['activity', 'Aktivitas'],
          ['chat', 'Pesan'],
          ['impact', 'Dampak'],
        ],
    on = (r) => (cur.r == r || (r == 'search' && ['detail', 'borrow'].includes(cur.r)) ? 'on' : '');
  return `<header class="top"><div class="in2"><div class="lg" onclick="go('${ad ? 'adash' : 'home'}',{},1)">${IMG('logo')}</div><nav class="nl">${L.map((l) => `<a class="${on(l[0])}" onclick="go('${l[0]}',{},1)">${l[1]}${l[0] == 'chat' ? cbadge() : ''}</a>`).join('')}</nav><span style="flex:1" class="mo"></span>${ad ? '' : `<button class="btn bb bs dn" onclick="go('aiin')">${IMG('bot', 'width:20px;border-radius:4px')} AI Search</button><button class="btn bg bs dn" onclick="go('add')">＋ Tambah barang</button>`}
<a class="bk" onclick="go('notif')" style="position:relative;color:var(--tx)">🔔${unread() ? `<i style="position:absolute;right:2px;top:0;min-width:16px;height:16px;border-radius:8px;background:#e33;color:#fff;font:700 10px/16px Ubuntu,system-ui,sans-serif;text-align:center;font-style:normal">${unread()}</i>` : ''}</a>
<div style="position:relative"><a onclick="event.stopPropagation();$('#dd').hidden=!$('#dd').hidden" style="display:flex;gap:8px;align-items:center;color:var(--tx)">${av(u, 36)}<b class="dn">${esc(first(u.name))}</b></a><div class="dd" id="dd" hidden onclick="this.hidden=true"><div style="padding:8px 12px"><b>${esc(u.full)}</b><div class="sm">${esc(u.email)}</div></div><a onclick="go('profile')">👤 Profil saya</a>${ad ? '' : `<a onclick="go('score')">🏆 Kontribusi</a><a onclick="go('report')">🔍 Laporkan masalah</a>`}<a onclick="go('settings')">⚙️ Pengaturan</a><a onclick="logout()" style="color:#d33">⎋ Keluar</a></div></div></div></header>
<main class="wrap">${b}</main>${ad ? `<nav class="bnav bnav-admin">${L.map((l, i) => `<a class="${on(l[0])}" onclick="go('${l[0]}',{},1)"><span style="font-size:22px">${['📊', '🚩', '👥', '📦', '💬'][i]}</span><span>${l[1]}</span></a>`).join('')}</nav>` : `<nav class="bnav"><a class="${on('home')}" onclick="go('home',{},1)"><span style="font-size:22px">🏠</span><span>Home</span></a><a class="${on('search')}" onclick="go('search',{},1)"><span style="font-size:22px">🔍</span><span>Cari</span></a><a class="add" onclick="go('add')"><i>＋</i><span>Tambah</span></a><a class="${on('chat')}" onclick="go('chat',{},1)"><span style="font-size:22px">💬</span><span>Pesan</span>${cbadge(1)}</a><a class="${on('profile')}" onclick="go('profile')"><span style="font-size:22px">👤</span><span>Profil</span></a></nav>`}`;
}
document.addEventListener('click', () => {
  const d = $('#dd');
  d && (d.hidden = true);
});
