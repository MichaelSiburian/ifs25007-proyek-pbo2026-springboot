import { $, blip, fine, lite } from '@/core/fx/runtime';

document.body.insertAdjacentHTML(
  'beforeend',
  '<div id="prog"></div><canvas id="fx"></canvas><button id="lite" aria-label="Mode ringan" title="Mode ringan">⚡</button><button id="fxm" aria-label="Pengaturan tampilan" aria-expanded="false">⚙</button><button id="snd" aria-label="Suara">🔇</button><button id="thm" aria-label="Ganti tema"></button>' +
    (fine ? '<div class="dring"></div>' : ''),
);
export let pref = null;
try {
  pref = localStorage.getItem('dslite');
} catch (e) {}
export const setLite = (v, save) => {
  document.documentElement.classList.toggle('lite', !!v);
  const b = $('#lite');
  b.textContent = v ? '🐢' : '⚡';
  b.title = v ? 'Mode ringan aktif' : 'Mode penuh';
  if (save)
    try {
      localStorage.setItem('dslite', v ? 1 : 0);
    } catch (e) {}
};
if (pref == '1') setLite(1);
$('#lite').onclick = () => {
  setLite(!lite(), 1);
  blip(500, 0.1);
};
export const thmNow = () =>
  document.documentElement.dataset.theme ||
  (matchMedia('(prefers-color-scheme:dark)').matches ? 'dark' : 'light');
export const setThm = (v, sv) => {
  document.documentElement.dataset.theme = v;
  const b = $('#thm');
  b.textContent = v == 'dark' ? '☀️' : '🌙';
  b.title = v == 'dark' ? 'Beralih ke Mode Siang' : 'Beralih ke Mode Malam';
  b.setAttribute('aria-label', b.title);
  if (sv)
    try {
      localStorage.setItem('dstheme', v);
    } catch (e) {}
};
setThm(thmNow());
$('#thm').onclick = () => {
  setThm(thmNow() == 'dark' ? 'light' : 'dark', 1);
  blip(520, 0.08);
};

/* Layar kecil: tombol tema/mode ringan/suara disembunyikan di balik satu tombol di header */
{
  const m = document.getElementById('fxm');
  const set = (o) => {
    document.body.classList.toggle('fxopen', o);
    m.setAttribute('aria-expanded', o);
  };
  m.addEventListener('click', (e) => {
    e.stopPropagation();
    set(!document.body.classList.contains('fxopen'));
  });
  document.addEventListener('click', (e) => {
    if (!e.target.closest('#lite,#snd,#thm')) set(false);
  });
}
