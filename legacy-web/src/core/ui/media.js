import { tmp } from '@/core/router/nav';
import { $ } from '@/core/utils';

export const shrink = (f) =>
  new Promise((r) => {
    const fr = new FileReader();
    fr.onload = () => {
      const im = new Image();
      im.onload = () => {
        const k = Math.min(1, 480 / Math.max(im.width, im.height)),
          c = document.createElement('canvas');
        c.width = im.width * k;
        c.height = im.height * k;
        c.getContext('2d').drawImage(im, 0, 0, c.width, c.height);
        r(c.toDataURL('image/jpeg', 0.7));
      };
      im.src = fr.result;
    };
    fr.readAsDataURL(f);
  });
export const slots = (k, n) =>
  `<div class="row" id="sl-${k}">${Array.from({ length: n }, (_, i) => `<div class="slot" onclick="pick('${k}',${i},${n})">${tmp[k] && tmp[k][i] ? `<img src="${tmp[k][i]}">` : '🖼️＋'}</div>`).join('')}</div>`;
export function pick(k, i, n) {
  const f = document.createElement('input');
  f.type = 'file';
  f.accept = 'image/*';
  f.onchange = async () => {
    if (!f.files[0]) return;
    (tmp[k] = tmp[k] || [])[i] = await shrink(f.files[0]);
    $('#sl-' + k).outerHTML = slots(k, n);
  };
  f.click();
}
