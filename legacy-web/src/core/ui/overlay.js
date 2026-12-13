import { $ } from '@/core/utils';

export function toast(m) {
  const t = document.createElement('div');
  t.className = 'toast';
  t.textContent = m;
  document.body.appendChild(t);
  setTimeout(() => t.remove(), 3000);
}
export function sheet(h) {
  closeSh();
  document.body.insertAdjacentHTML(
    'beforeend',
    `<div class="ov" id="ov" onclick="if(event.target==this)closeSh()"><div class="sh">${h}</div></div>`,
  );
}
export const closeHooks = [];
export function closeSh() {
  closeHooks.forEach((f) => {
    try {
      f();
    } catch (e) {}
  });
  const o = $('#ov');
  o && o.remove();
}
export const val = (id) => ($('#' + id) || {}).value || '',
  fail = (id, m) => {
    const e = $('#' + id);
    if (e) {
      e.textContent = m;
      e.scrollIntoView && e.scrollIntoView({ block: 'center' });
    }
    return false;
  };
export const hd = (t, x = '') =>
  `<div class="hd"><a class="bk" onclick="back()" style="color:var(--tx)">←</a><h1>${t}</h1>${x}</div>`;
