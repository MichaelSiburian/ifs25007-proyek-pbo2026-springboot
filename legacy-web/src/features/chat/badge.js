import { S } from '@/core/db/store';
import { cur } from '@/core/router/nav';
import { mychats } from '@/features/chat/views';

export const unreadChats = () =>
    S.me ? mychats().reduce((a, x) => a + ((x.v.un && x.v.un[S.me]) || 0), 0) : 0,
  cbadge = (b) => {
    const n = unreadChats();
    return `<i class="nb2${b ? ' nbm' : ''}" data-cb${n ? '' : ' hidden'}>${n}</i>`;
  };
export function cbUpd() {
  const n = unreadChats();
  document.querySelectorAll('[data-cb]').forEach((e) => {
    e.textContent = n;
    e.hidden = !n;
  });
  document.title = (n ? '(' + n + ') ' : '') + TTL;
  if (n > _lu && document.hidden && 'Notification' in window && Notification.permission == 'granted') {
    const z = S.notifs.find((q) => q.to == S.me && q.un && String(q.a).startsWith('chat:'));
    try {
      new Notification(z ? z.t : 'Pesan baru', {
        body: z ? z.x : 'Kamu punya pesan baru',
        tag: 'delshare-chat',
      });
    } catch (e) {}
  }
  _lu = n;
}
/* --- notifikasi pesan baru: judul tab + notifikasi sistem --- */
export const TTL = 'DelShare – Share More. Waste Less.';
export let _lu = unreadChats();
document.addEventListener('click', () => {
  if (S.me && cur.r == 'chat' && 'Notification' in window && Notification.permission == 'default')
    try {
      Notification.requestPermission();
    } catch (e) {}
});
