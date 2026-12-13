/**
 * Composition root: merangkai hook lintas-fitur setelah tiap render.
 * Fitur tidak saling mengimpor; semua penghubung berada di folder app/.
 */
import { hooks, cur, PUB } from '@/core/router/nav';
import { rev } from '@/core/fx/reveal';
import { landing } from '@/features/landing';
import { reminders, nbar } from '@/features/notifications';
import { cbUpd } from '@/features/chat';
import '@/app/sync';
import '@/app/legacy-globals';

const appin = () => {
  document.body.classList.toggle('onlanding', cur.r === 'landing');
  document.body.classList.toggle('appin', !PUB.includes(cur.r));
  document.body.classList.toggle('scrl', scrollY > 8);
};

hooks.afterRender.push(reminders, cbUpd, nbar);
hooks.afterFrame.push(rev, landing, appin);
addEventListener('scroll', () => document.body.classList.toggle('scrl', scrollY > 8), { passive: true });
