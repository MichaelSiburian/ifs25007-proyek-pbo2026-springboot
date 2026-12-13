// Titik masuk fitur "admin": mendaftarkan modul + rute. Hanya file ini yang boleh diimpor fitur/app lain.
import './views';
export { adminChat, adminRemove, adminRemoveOk, adminRestore, rep, repDone } from './views';

export const routes = [
  { name: 'adash', path: '/adash', meta: { admin: 1 } },
  { name: 'areports', path: '/areports', meta: { admin: 1 } },
  { name: 'ausers', path: '/ausers', meta: { admin: 1 } },
  { name: 'aitems', path: '/aitems', meta: { admin: 1 } },
];
