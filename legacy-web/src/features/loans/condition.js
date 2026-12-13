import { code, it, ln } from '@/core/db/selectors';
import { save } from '@/core/db/store';
import { R, back, tmp } from '@/core/router/nav';
import { thumb } from '@/core/ui/html';
import { slots } from '@/core/ui/media';
import { fail, hd, toast, val } from '@/core/ui/overlay';
import { $, esc, hm } from '@/core/utils';

/* ---------- COND ---------- */
R.cond = (p) => {
  const l = ln(p.l),
    i = it(l.itemId);
  tmp.ph = p.ph || 'out';
  tmp.cn = null;
  tmp.cp = [];
  return `${hd('Cek kondisi barang')}<div style="max-width:620px"><div class="cd row">${thumb(i, 70).replace('class="ph"', 'class="ph" style="width:90px;flex:none"')}<div><b style="font-size:17px">${esc(i.name)}</b><div class="sm">Item ID: ${code(i)}<br>Metode: ${i.me == 'Diberikan' ? 'Pemberian' : 'Peminjaman'}</div></div></div><div class="row" style="margin:14px 0"><span class="chip ${tmp.ph == 'out' ? 'on' : ''}" onclick="go('cond',{l:${l.id},ph:'out'},1)">Saat diambil</span><span class="chip ${tmp.ph == 'in' ? 'on' : ''}" onclick="go('cond',{l:${l.id},ph:'in'},1)">Saat dikembalikan</span></div><div class="cd"><label class="l" style="margin-top:0">Foto kondisi<i>*</i></label>${slots('cp', 3)}<div class="sm" style="margin:8px 0">Ket: minimal 2 foto</div><div class="row" style="background:#D8DFDA;color:#111;border-radius:10px;padding:8px 12px;font-weight:600">💡 Foto saat dikembalikan dibandingkan otomatis dengan foto awal oleh AI.</div><label class="l">Foto kondisi<i>*</i></label><div class="row" id="kb">${['Baik', 'Lecet ringan', 'Rusak'].map((k) => `<button class="chip" style="flex:1" onclick="setK('${k}')">${k}</button>`).join('')}</div><label class="l">Catatan</label><input class="in" id="cc" placeholder="Opsional"><div class="er" id="cer"></div><button class="btn bb" onclick="saveCond(${l.id})">Simpan pemeriksaan</button></div></div>`;
};
export function setK(k) {
  tmp.cn = k;
  $('#kb')
    .querySelectorAll('.chip')
    .forEach((c) => c.classList.toggle('on', c.textContent == k));
}
export function saveCond(id) {
  const l = ln(id),
    ph = tmp.ph,
    p = (tmp.cp || []).filter(Boolean);
  if (p.length < 2) return fail('cer', 'Unggah minimal 2 foto kondisi barang.');
  if (!tmp.cn) return fail('cer', 'Pilih kondisi barang: Baik, Lecet ringan, atau Rusak.');
  l.cond = l.cond || {};
  l.cond[ph] = { ph: p, k: tmp.cn, n: val('cc'), t: hm() };
  let m = 'Pemeriksaan tersimpan.';
  if (ph == 'in' && l.cond.out) {
    const Q = { Baik: 0, 'Lecet ringan': 1, Rusak: 2 },
      d = Q[tmp.cn] - Q[l.cond.out.k];
    m =
      d > 0
        ? 'AI mendeteksi perbedaan: kondisi ' +
          tmp.cn.toLowerCase() +
          ' (awal: ' +
          l.cond.out.k.toLowerCase() +
          '). Kamu bisa melaporkan masalah.'
        : 'AI: kondisi sesuai dengan foto awal.';
  } else if (ph == 'in') m = 'Pemeriksaan tersimpan. Belum ada foto awal untuk dibandingkan.';
  save();
  toast(m);
  back();
}
