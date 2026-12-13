import { closeHooks, sheet, toast } from '@/core/ui/overlay';
import { $ } from '@/core/utils';
import { attSheet } from '@/features/chat/attachments';

export let CAM = { s: null, f: 'environment' };
export function camStop() {
  if (CAM.s) {
    CAM.s.getTracks().forEach((t) => t.stop());
    CAM.s = null;
  }
}
export function camFb(n, m) {
  const e = $('#cer');
  if (e)
    e.innerHTML = `${m}<div style="margin-top:8px"><button class="btn bb bs" onclick="pickAtt(${n},'cam')">📷 Pakai kamera perangkat</button></div>`;
}
export async function camStart(n) {
  if (!(navigator.mediaDevices && navigator.mediaDevices.getUserMedia))
    return camFb(n, 'Browser ini tidak mendukung pratinjau kamera langsung.');
  try {
    camStop();
    const s = await navigator.mediaDevices.getUserMedia({
      video: { facingMode: { ideal: CAM.f }, width: { ideal: 1280 } },
      audio: false,
    });
    if (!$('#cv')) {
      s.getTracks().forEach((t) => t.stop());
      return;
    }
    CAM.s = s;
    $('#cv').srcObject = s;
    $('#cv').style.transform = CAM.f == 'user' ? 'scaleX(-1)' : '';
  } catch (e) {
    camFb(n, 'Kamera tidak bisa dibuka (izin ditolak atau tidak tersedia).');
  }
}
export function camOpen(n) {
  sheet(
    `<h3>Ambil foto</h3><div class="camw"><video id="cv" autoplay playsinline muted></video></div><div class="row" style="justify-content:center;margin-top:12px;flex-wrap:wrap"><button class="btn bo" onclick="camFlip(${n})">🔄 Balik kamera</button><button class="btn bb" onclick="camShot(${n})">📸 Ambil foto</button><button class="btn br" onclick="closeSh()">Batal</button></div><div class="er" id="cer"></div>`,
  );
  camStart(n);
}
export function camFlip(n) {
  CAM.f = CAM.f == 'environment' ? 'user' : 'environment';
  camStart(n);
}
export function camShot(n) {
  const v = $('#cv');
  if (!v || !v.videoWidth) return toast('Kamera belum siap');
  const k = Math.min(1, 1024 / Math.max(v.videoWidth, v.videoHeight)),
    c = document.createElement('canvas');
  c.width = v.videoWidth * k;
  c.height = v.videoHeight * k;
  c.getContext('2d').drawImage(v, 0, 0, c.width, c.height);
  const d = c.toDataURL('image/jpeg', 0.8);
  camStop();
  attSheet(n, { k: 'img', d });
}

closeHooks.push(camStop);
