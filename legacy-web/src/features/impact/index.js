// Titik masuk fitur "impact": mendaftarkan modul + rute. Hanya file ini yang boleh diimpor fitur/app lain.
import './score-pages';
import './views';
export { dlPdf } from './score-pages';

export const routes = [
  { name: 'impact', path: '/impact' },
  { name: 'score', path: '/score' },
  { name: 'rules', path: '/rules' },
  { name: 'summary', path: '/summary' },
];
