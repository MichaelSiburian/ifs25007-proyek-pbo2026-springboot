// Titik masuk fitur "landing": mendaftarkan modul + rute. Hanya file ini yang boleh diimpor fitur/app lain.
import './effects';
import './view';
export { landing } from './effects';

export const routes = [{ name: 'landing', path: '/', meta: { public: 1 } }];
