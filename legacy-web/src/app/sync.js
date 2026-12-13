import { S, save, setState } from '@/core/db/store';
import { cur } from '@/core/router/nav';
import { chRender } from '@/features/chat';
import { cbUpd } from '@/features/chat';
import { ck } from '@/features/chat';
import { nbar } from '@/features/notifications';

addEventListener('storage', (e) => {
  if (e.key != 'delshare2' || !e.newValue) return;
  try {
    const n = JSON.parse(e.newValue);
    if (!n || n.v !== 2) return;
    const m = S.me;
    setState(n);
    S.me = m;
    nbar();
    cbUpd();
    if (cur.r == 'chat' && cur.p && cur.p.n) {
      const cc = S.chats[ck(S.me, cur.p.n)];
      if (cc && cc.un && cc.un[S.me]) {
        cc.un[S.me] = 0;
        cc.m.forEach((x) => {
          if (x.f == cur.p.n) x.s = 3;
        });
        save();
      }
      chRender(cur.p.n);
    }
  } catch (_) {}
});
