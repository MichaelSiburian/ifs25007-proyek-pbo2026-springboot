import '@/core/fx/toggles';
import { $, ST, blip } from '@/core/fx/runtime';

/* ---- soundtrack: Pixel Time (loop), hanya menyala saat tombol suara aktif ---- */
export let BGM = null;
export const bgmInit = () => {
  if (BGM) return BGM;
  try {
    BGM = new Audio(import.meta.env.BASE_URL + 'audio/pixel-time.m4a');
    BGM.loop = true;
    BGM.volume = 0.45;
    BGM.preload = 'auto';
    BGM.addEventListener('ended', () => {
      if (ST.snd) {
        BGM.currentTime = 0;
        BGM.play().catch(() => {});
      }
    });
  } catch (e) {
    BGM = null;
  }
  return BGM;
};
export const bgmSync = () => {
  const a = ST.snd ? bgmInit() : BGM;
  if (!a) return;
  if (ST.snd && !document.hidden) {
    const p = a.play();
    if (p && p.catch) p.catch(() => {});
  } else a.pause();
};
document.addEventListener('visibilitychange', bgmSync);
$('#snd').onclick = () => {
  ST.snd = !ST.snd;
  $('#snd').textContent = ST.snd ? '🔊' : '🔇';
  $('#snd').title = ST.snd ? 'Matikan suara' : 'Nyalakan suara';
  bgmSync();
  blip(660, 0.2, 'triangle', 0.06);
};
