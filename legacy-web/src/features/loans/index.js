// Titik masuk fitur "loans": mendaftarkan modul + rute. Hanya file ini yang boleh diimpor fitur/app lain.
import './activity';
import './borrow';
import './condition';
import './rating';
import './return';
export { cancelLoan, decide, openLoan } from './activity';
export { subBorrow } from './borrow';
export { saveCond, setK } from './condition';
export { rateLoan, rateSheet } from './rating';
export { scanOK } from './return';

export const routes = [
  { name: 'borrow', path: '/borrow' },
  { name: 'status', path: '/status' },
  { name: 'activity', path: '/activity' },
  { name: 'cond', path: '/cond' },
  { name: 'ret', path: '/ret' },
  { name: 'scan', path: '/scan' },
  { name: 'done', path: '/done' },
];
