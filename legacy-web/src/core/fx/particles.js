import { $, ST, ai, blip, calm, fine, lite, lp } from '@/core/fx/runtime';
import { pref, setLite } from '@/core/fx/toggles';

/* ---- creative coding: particle overlay (trail + click bursts) ---- */
export const fx = $('#fx'),
  fc = fx.getContext('2d'),
  P = [];
export const rsz = () => {
  fx.width = innerWidth;
  fx.height = innerHeight;
};
rsz();
addEventListener('resize', rsz);
export const burst = (x, y, n = 18) => {
  for (let i = 0; i < n; i++) {
    const a = Math.random() * 6.28,
      s = 1 + Math.random() * 4;
    P.push({
      x,
      y,
      vx: Math.cos(a) * s,
      vy: Math.sin(a) * s - 1.5,
      l: 1,
      r: 2 + Math.random() * 3,
      c: ['#E54D37', '#FFD273', '#6EE7A0', '#F9F3EE'][i % 4],
      g: 0.12,
    });
  }
};
export let fr = 0,
  t0 = 0,
  dirty = 0;
(function f() {
  requestAnimationFrame(f);
  ST.pulse *= 0.94;
  if (fr < 150) {
    fr++;
    if (fr == 30) t0 = performance.now();
    if (fr == 150 && pref === null && 120000 / (performance.now() - t0) < 45) setLite(1);
  }
  if (!P.length) {
    if (dirty) {
      fc.clearRect(0, 0, fx.width, fx.height);
      dirty = 0;
    }
    return;
  }
  dirty = 1;
  fc.clearRect(0, 0, fx.width, fx.height);
  for (let i = P.length - 1; i >= 0; i--) {
    const p = P[i];
    p.x += p.vx;
    p.y += p.vy;
    p.vy += p.g;
    p.vx *= 0.98;
    p.l -= 0.02;
    if (p.l <= 0) {
      P.splice(i, 1);
      continue;
    }
    fc.globalAlpha = p.l;
    fc.fillStyle = p.c;
    fc.beginPath();
    fc.arc(p.x, p.y, p.r * p.l + 0.5, 0, 6.28);
    fc.fill();
  }
})();
/* ---- cursor, tilt, magnetic, ripple ---- */
export const ring = $('.dring');
export let rx = ST.mx,
  ry = ST.my,
  rs = 1,
  lab = '',
  tl = 0,
  tEl = null,
  mEl = null;
export const TS = '.ic,.stat,.g3>.cd,.g4>.cd,.ds-hero .c img';
export function hov(e) {
  const t = e.target;
  if (!t.closest) return;
  rs = t.closest('input,textarea,select')
    ? 0.5
    : t.closest('a,button,.btn,.chip,[onclick],.li,.ic,.bk,.dchip')
      ? 1.6
      : 1;
  lab = t.closest('.ic') ? 'Buka' : '';
  const c = t.closest(TS);
  if (tEl && tEl !== c) {
    tEl.style.transform = '';
    tEl = null;
  }
  if (c && !calm && !lite() && !ai() && e.pointerType == 'mouse') {
    const r = c.getBoundingClientRect(),
      x = (e.clientX - r.left) / r.width,
      y = (e.clientY - r.top) / r.height;
    c.style.transform = `perspective(700px) rotateX(${(0.5 - y) * 10}deg) rotateY(${(x - 0.5) * 12}deg) scale(1.02)`;
    c.style.setProperty('--gx', x * 100 + '%');
    c.style.setProperty('--gy', y * 100 + '%');
    tEl = c;
  }
  const b = t.closest('.btn');
  if (mEl && mEl !== b) {
    mEl.style.translate = '';
    mEl = null;
  }
  if (b && !calm && !ai()) {
    const r = b.getBoundingClientRect();
    b.style.translate = `${(e.clientX - r.left - r.width / 2) * 0.18}px ${(e.clientY - r.top - r.height / 2) * 0.28}px`;
    mEl = b;
  }
}
export let lE = null;
addEventListener(
  'pointermove',
  (e) => {
    ST.mx = e.clientX;
    ST.my = e.clientY;
    lE = e;
    kick();
  },
  { passive: true },
);
document.addEventListener('mouseleave', () => {
  if (tEl) tEl.style.transform = '';
  if (mEl) mEl.style.translate = '';
});
addEventListener(
  'scroll',
  () => {
    ST.sy = scrollY;
    document.body.classList.toggle('scrl', ST.sy > 8);
    const m = document.documentElement.scrollHeight - innerHeight;
    $('#prog').style.transform = `scaleX(${m > 0 ? ST.sy / m : 0})`;
  },
  { passive: true },
);
addEventListener('pointerdown', (e) => {
  const b = e.target.closest && e.target.closest('.btn');
  if (b) {
    const r = b.getBoundingClientRect(),
      s = Math.max(r.width, r.height) * 2.2,
      i = document.createElement('i');
    i.className = 'drp';
    i.style.cssText = `width:${s}px;height:${s}px;left:${e.clientX - r.left - s / 2}px;top:${e.clientY - r.top - s / 2}px`;
    b.appendChild(i);
    setTimeout(() => i.remove(), 700);
  }
  if (b && !ai()) burst(e.clientX, e.clientY, 12);
  blip(b ? 680 : 440, 0.1);
});
export let raf = 0;
export const rl = () => {
  raf = 0;
  if (lE) {
    hov(lE);
    lE = null;
  }
  rx = lp(rx, ST.mx, 0.3);
  ry = lp(ry, ST.my, 0.3);
  ring.style.transform = `translate3d(${rx}px,${ry}px,0) scale(${rs})`;
  if (Math.abs(rx - ST.mx) + Math.abs(ry - ST.my) > 0.5) raf = requestAnimationFrame(rl);
};
export const kick = () => {
  if (fine && !raf) raf = requestAnimationFrame(rl);
};
