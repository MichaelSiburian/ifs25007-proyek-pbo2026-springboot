// Titik masuk fitur "ai-search": mendaftarkan modul + rute. Hanya file ini yang boleh diimpor fitur/app lain.
import './data';
import './views';
export { mkSheet, mkr, runAI, setWh } from './views';

export const routes = [
  { name: 'aiin', path: '/aiin' },
  { name: 'aiproc', path: '/aiproc' },
  { name: 'airesult', path: '/airesult' },
];
