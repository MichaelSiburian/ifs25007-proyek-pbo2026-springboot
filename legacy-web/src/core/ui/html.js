import qrcode from 'qrcode-generator';
import { A } from '@/core/assets';
import { src } from '@/core/db/selectors';
import { esc } from '@/core/utils';

export const thumb = (i, h) =>
  `<div class="ph" style="${h ? 'height:' + h + 'px;font-size:' + h / 2 + 'px' : ''}">${src(i) ? `<img src="${src(i)}">` : esc(i.emo || '📦')}</div>`;
export const av = (u, s = 44) =>
  u.av && A[u.av]
    ? `<img class="av" src="${A[u.av]}" style="width:${s}px;height:${s}px">`
    : `<span class="av" style="width:${s}px;height:${s}px;font-size:${s / 2.3}px">${esc((u.name || '?')[0])}</span>`;
export const st = (s) => `<span class="dot ${s}"></span>`,
  IMG = (k, s = '') => `<img src="${A[k]}" style="${s}">`;
export const QR = (t, s = 200) => {
  try {
    const q = qrcode(0, 'M');
    q.addData(t);
    q.make();
    return `<div style="width:${s}px;height:${s}px;background:#fff;padding:4px;border-radius:8px;margin:auto">${q.createSvgTag({ cellSize: 4, margin: 0, scalable: true })}</div>`;
  } catch (e) {
    return IMG('qr', `width:${s}px;height:${s}px;display:block;margin:auto`);
  }
};
export const CHK = (s = 90) =>
  `<svg width="${s}" height="${s}" viewBox="0 0 64 64"><defs><linearGradient id="gg" x1="0" y1="0" x2="1" y2="1"><stop stop-color="#6EE7A0"/><stop offset="1" stop-color="#4F725D"/></linearGradient></defs><circle cx="32" cy="34" r="28" fill="url(#gg)"/><path d="M17 33l11 11 22-26" fill="none" stroke="#fff" stroke-width="6" stroke-linecap="round" stroke-linejoin="round"/></svg>`;
export const OKI =
  '<svg width="18" height="18"><path d="M3 9l4 4 8-9" fill="none" stroke="#fff" stroke-width="3"/></svg>';
/* ===== DelShare fixes v4: helper JS ===== */
export const ICC = (k, t, b) =>
  `<div class="cd dtk">${IMG(k, 'width:88px;height:88px;object-fit:cover;border-radius:16px;display:block;margin:0 auto 12px')}<h3 style="color:var(--gd);font-size:20px;margin-bottom:6px">${t}</h3><div style="font-size:15px;max-width:460px;margin:0 auto">${b}</div></div>`;
