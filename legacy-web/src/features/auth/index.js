// Titik masuk fitur "auth": mendaftarkan modul + rute. Hanya file ini yang boleh diimpor fitur/app lain.
import './views';
export { demo, doLogin, doReg, forgot, logout } from './views';

export const routes = [
  { name: 'login', path: '/login', meta: { public: 1 } },
  { name: 'register', path: '/register', meta: { public: 1 } },
];
