import { S, save } from '@/core/db/store';
import { R, draw, go, tmp } from '@/core/router/nav';
import { hd } from '@/core/ui/overlay';
import { esc, fd, today } from '@/core/utils';

/* ---------- NOTIF ---------- */
R.notif = () => {
  tmp.nf = tmp.nf || 'all';
  const l = S.notifs.filter((n) => n.to == S.me && (tmp.nf == 'all' || n.un)),
    g = (t) => l.filter((n) => (n.w == today()) == t);
  const blk = (t, a) =>
    a.length
      ? `<h3 style="margin:18px 0 8px;color:var(--mu);font-size:15px">${t}</h3>` +
        a
          .map(
            (n) =>
              `<div class="cd row" onclick="openN(${n.id})" style="margin-bottom:10px;cursor:pointer;background:${n.un ? 'color-mix(in srgb,var(--g) 30%,var(--cd))' : 'var(--cd)'}"><div style="font-size:26px;width:44px;height:44px;border-radius:10px;background:var(--in);display:flex;align-items:center;justify-content:center">${n.ic}</div><div style="flex:1"><b>${n.t}</b><div>${esc(n.x)}</div><div class="sm">${n.w == today() ? 'Hari ini' : fd(n.w)}, ${n.h}</div></div>${n.un ? '<i style="width:12px;height:12px;border-radius:50%;background:#2e9b3f"></i>' : ''}</div>`,
          )
          .join('')
      : '';
  return `${hd('Notifikasi', `<button class="btn bo bs" onclick="S.notifs.forEach(n=>n.to==S.me&&(n.un=0));save();draw()">Tandai semua dibaca</button>`)}<div class="row" style="margin-bottom:6px"><span class="chip ${tmp.nf == 'all' ? 'on' : ''}" onclick="tmp.nf='all';draw()">Semua</span><span class="chip ${tmp.nf == 'un' ? 'on' : ''}" onclick="tmp.nf='un';draw()">Belum dibaca</span></div><div style="max-width:720px">${blk('Hari ini', g(true))}${blk('Sebelumnya', g(false)) || ''}${l.length ? '' : '<div class="cd c sm" style="margin-top:14px;padding:40px">Tidak ada notifikasi.</div>'}</div>`;
};
export function openN(id) {
  const n = S.notifs.find((x) => x.id == id);
  n.un = 0;
  save();
  if (n.a.startsWith('chat:')) return go('chat', { n: +n.a.slice(5) });
  if (n.a == 'act') return go('activity');
  if (n.a == 'rep') return go('rstatus', { r: +n.a2 });
  draw();
}
