// Titik masuk fitur "chat": mendaftarkan modul + rute. Hanya file ini yang boleh diimpor fitur/app lain.
import './attachments';
import './badge';
import './camera';
import './views';
export { attMenu, attSend, chRender, pickAtt, zoomImg } from './attachments';
export { cbUpd, cbadge } from './badge';
export { camFlip, camOpen, camShot } from './camera';
export { ck, clf, send } from './views';

export const routes = [{ name: 'chat', path: '/chat', meta: { shared: true } }];
