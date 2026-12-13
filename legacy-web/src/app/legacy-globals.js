import { U, it, me } from '@/core/db/selectors';
import { S, save } from '@/core/db/store';
import { back, cur, draw, go, tmp } from '@/core/router/nav';
import { dd } from '@/core/services/loan-time';
import { score } from '@/core/services/score';
import { pick } from '@/core/ui/media';
import { closeSh, fail, toast, val } from '@/core/ui/overlay';
import { $, hs } from '@/core/utils';
import { adminChat, adminRemove, adminRemoveOk, adminRestore, rep, repDone } from '@/features/admin';
import { rateLoan, rateSheet } from '@/features/loans';
import { mkSheet, mkr, runAI, setWh } from '@/features/ai-search';
import { demo, doLogin, doReg, forgot, logout } from '@/features/auth';
import { pickAdd, pubAdd, setAm } from '@/features/catalog';
import { delItem, favT, openChat, share, startBorrow, toggleItem, zoomT } from '@/features/catalog';
import { actMore, likeT } from '@/features/catalog';
import { sl } from '@/features/catalog';
import { attMenu, attSend, pickAtt, zoomImg } from '@/features/chat';
import { camFlip, camOpen, camShot } from '@/features/chat';
import { clf, send } from '@/features/chat';
import { dlPdf } from '@/features/impact';
import { cancelLoan, decide, openLoan } from '@/features/loans';
import { subBorrow } from '@/features/loans';
import { saveCond, setK } from '@/features/loans';
import { scanOK } from '@/features/loans';
import { dismissNew, refreshNew } from '@/features/notifications';
import { openN } from '@/features/notifications';
import { resetDemo, saveInfo } from '@/features/profile';
import { aiSug, setRt, subRep } from '@/features/reports';

/* Jembatan sementara: atribut inline onclick="..." pada template HTML lama membutuhkan fungsi global.
   Hapus entri di sini seiring fitur dimigrasi ke event handler Vue. */
const G = {
  adminChat: () => adminChat,
  adminRemove: () => adminRemove,
  adminRemoveOk: () => adminRemoveOk,
  adminRestore: () => adminRestore,
  rateLoan: () => rateLoan,
  rateSheet: () => rateSheet,
  $: () => $,
  S: () => S,
  U: () => U,
  actMore: () => actMore,
  likeT: () => likeT,
  aiSug: () => aiSug,
  attMenu: () => attMenu,
  attSend: () => attSend,
  back: () => back,
  camFlip: () => camFlip,
  camOpen: () => camOpen,
  camShot: () => camShot,
  cancelLoan: () => cancelLoan,
  clf: () => clf,
  closeSh: () => closeSh,
  cur: () => cur,
  dd: () => dd,
  decide: () => decide,
  delItem: () => delItem,
  demo: () => demo,
  dismissNew: () => dismissNew,
  dlPdf: () => dlPdf,
  doLogin: () => doLogin,
  doReg: () => doReg,
  draw: () => draw,
  fail: () => fail,
  favT: () => favT,
  forgot: () => forgot,
  go: () => go,
  hs: () => hs,
  it: () => it,
  logout: () => logout,
  me: () => me,
  mkSheet: () => mkSheet,
  mkr: () => mkr,
  openChat: () => openChat,
  openLoan: () => openLoan,
  openN: () => openN,
  pick: () => pick,
  pickAdd: () => pickAdd,
  pickAtt: () => pickAtt,
  pubAdd: () => pubAdd,
  refreshNew: () => refreshNew,
  rep: () => rep,
  repDone: () => repDone,
  resetDemo: () => resetDemo,
  runAI: () => runAI,
  save: () => save,
  saveCond: () => saveCond,
  saveInfo: () => saveInfo,
  scanOK: () => scanOK,
  score: () => score,
  send: () => send,
  setAm: () => setAm,
  setK: () => setK,
  setRt: () => setRt,
  setWh: () => setWh,
  share: () => share,
  sl: () => sl,
  startBorrow: () => startBorrow,
  subBorrow: () => subBorrow,
  subRep: () => subRep,
  tmp: () => tmp,
  toast: () => toast,
  toggleItem: () => toggleItem,
  val: () => val,
  zoomImg: () => zoomImg,
  zoomT: () => zoomT,
};
Object.keys(G).forEach((k) => Object.defineProperty(window, k, { get: G[k], configurable: true }));
