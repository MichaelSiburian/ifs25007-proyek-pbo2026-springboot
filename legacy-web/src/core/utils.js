export const $ = (s) => document.querySelector(s),
  MON = [
    'Januari',
    'Februari',
    'Maret',
    'April',
    'Mei',
    'Juni',
    'Juli',
    'Agustus',
    'September',
    'Oktober',
    'November',
    'Desember',
  ];
export const esc = (s) =>
  String(s ?? '').replace(
    /[&<>"']/g,
    (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[c],
  );
export const pad = (n) => String(n).padStart(2, '0'),
  isoD = (d) => d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate()),
  today = () => isoD(new Date()),
  ago = (n) => {
    const d = new Date();
    d.setDate(d.getDate() - n);
    return isoD(d);
  };
export const fd = (s) => {
    const [y, m, d] = s.split('-');
    return +d + ' ' + MON[m - 1] + ' ' + y;
  },
  hm = () => {
    const d = new Date();
    return pad(d.getHours()) + ':' + pad(d.getMinutes());
  },
  dAgo = (s) => Math.round((new Date(today()) - new Date(s)) / 864e5);
export const hs = (s) => {
  let h = 5381;
  for (const c of s) h = ((h * 33) ^ c.charCodeAt(0)) >>> 0;
  return h.toString(36);
};
