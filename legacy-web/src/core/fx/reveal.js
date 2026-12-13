import { $$ } from '@/core/fx/runtime';

/* ---- scroll reveal on every route ---- */
export const io = new IntersectionObserver(
  (a) =>
    a.forEach((x) => {
      if (x.isIntersecting) {
        const t = x.target;
        t.classList.add('dvi');
        io.unobserve(t);
        setTimeout(() => t.classList.remove('drv', 'dvi'), 1500);
      }
    }),
  { threshold: 0.1 },
);
export function rev() {
  let n = 0;
  $$('#app .cd,#app .stat,#app .hd,#app h3,#app .g4>*,#app .g3>*').forEach((el) => {
    if (el.dataset.r || el.closest('.dstory,.dgame,.ds-hero')) return;
    el.dataset.r = 1;
    el.classList.add('drv');
    el.style.setProperty('--d', n++ % 8);
    io.observe(el);
  });
  setTimeout(() => $$('.drv:not(.dvi)').forEach((e) => e.classList.add('dvi')), 3000);
}
