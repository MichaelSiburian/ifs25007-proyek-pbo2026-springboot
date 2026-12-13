// Titik masuk fitur "profile": mendaftarkan modul + rute. Hanya file ini yang boleh diimpor fitur/app lain.
import './views';
export { resetDemo, saveInfo } from './views';

export const routes = [
  { name: 'profile', path: '/profile', meta: { shared: 1 } },
  { name: 'info', path: '/info', meta: { shared: 1 } },
  { name: 'settings', path: '/settings', meta: { shared: 1 } },
];
