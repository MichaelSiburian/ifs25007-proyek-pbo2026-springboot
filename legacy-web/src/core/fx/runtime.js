export const $ = (s, r = document) => r.querySelector(s),
  $$ = (s, r = document) => [...r.querySelectorAll(s)],
  cl = (v, a, b) => Math.min(b, Math.max(a, v)),
  lp = (a, b, t) => a + (b - a) * t,
  es = (t) => (t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2);
export const rnd = (i, k) => {
  const x = Math.sin(i * 127.1 + k * 311.7) * 43758.5;
  return x - Math.floor(x);
};
export const lite = () => document.documentElement.classList.contains('lite');
export const ai = () => document.body.classList.contains('appin');
export const fine = matchMedia('(pointer:fine)').matches,
  calm = matchMedia('(prefers-reduced-motion:reduce)').matches;
export const ST = {
  mx: innerWidth / 2,
  my: innerHeight / 2,
  sy: scrollY,
  pulse: 0,
  snd: false,
  AC: undefined,
  gvis: false,
};
export const K = {};
/* ---- sound (generative blips) ---- */
export const blip = (f = 520, d = 0.14, t = 'sine', v = 0.05) => {
  ST.pulse = Math.max(ST.pulse, 0.8);
  if (!ST.snd) return;
  try {
    ST.AC = ST.AC || new (window.AudioContext || window.webkitAudioContext)();
    const o = ST.AC.createOscillator(),
      g = ST.AC.createGain(),
      n = ST.AC.currentTime;
    o.type = t;
    o.frequency.value = f;
    g.gain.setValueAtTime(v, n);
    g.gain.exponentialRampToValueAtTime(1e-4, n + d);
    o.connect(g);
    g.connect(ST.AC.destination);
    o.start();
    o.stop(n + d);
  } catch (e) {}
};
