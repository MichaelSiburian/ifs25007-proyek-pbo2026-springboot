// Titik masuk fitur "reports": mendaftarkan modul + rute. Hanya file ini yang boleh diimpor fitur/app lain.
import './views';
export { aiSug, setRt, subRep } from './views';

export const routes = [
  { name: 'report', path: '/report' },
  { name: 'reports', path: '/reports' },
  { name: 'rstatus', path: '/rstatus' },
];
