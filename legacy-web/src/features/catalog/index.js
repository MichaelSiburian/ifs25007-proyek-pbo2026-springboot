// Titik masuk fitur "catalog": mendaftarkan modul + rute. Hanya file ini yang boleh diimpor fitur/app lain.
import './add';
import './detail';
import './home';
import './presence';
import './search';
export { pickAdd, pubAdd, setAm } from './add';
export { delItem, favT, likeT, openChat, share, startBorrow, toggleItem, zoomT } from './detail';
export { actMore } from './presence';
export { sl } from './search';

export const routes = [
  { name: 'home', path: '/home' },
  { name: 'search', path: '/search' },
  { name: 'detail', path: '/detail' },
  { name: 'add', path: '/add' },
];
