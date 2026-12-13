// Titik masuk fitur "notifications": mendaftarkan modul + rute. Hanya file ini yang boleh diimpor fitur/app lain.
import './banner';
import './reminders';
import './unread';
import './views';
export { dismissNew, nbar, refreshNew } from './banner';
export { reminders } from './reminders';
export { unread } from './unread';
export { openN } from './views';

export const routes = [{ name: 'notif', path: '/notif' }];
