import { U, first, me } from '@/core/db/selectors';
import { S, save } from '@/core/db/store';
import { cur, tmp } from '@/core/router/nav';
import { nb } from '@/core/services/notify';
import { closeSh, sheet, toast, val } from '@/core/ui/overlay';
import { $, ago, esc, fd, hm, isoD, pad, today } from '@/core/utils';
import { RE, bub, ck, cli, mychats, pv } from '@/features/chat/views';

/* --- chat: waktu, lampiran, kamera --- */
export const dkey = (t) => isoD(new Date(t)),
  tm = (x) => (x.t ? pad(new Date(x.t).getHours()) + ':' + pad(new Date(x.t).getMinutes()) : x.h),
  dlab = (k) => (k == today() ? 'Hari ini' : k == ago(1) ? 'Kemarin' : fd(k));
export function msgsHtml(ms) {
  let h = '',
    ld = '';
  ms.forEach((x) => {
    const k = x.t ? dkey(x.t) : today();
    if (k != ld) {
      h += `<div class="dsep"><span>${dlab(k)}</span></div>`;
      ld = k;
    }
    h += bub(x);
  });
  return h || '<div class="c sm" style="padding:20px">Belum ada pesan. Sapa dulu 👋</div>';
}
export const fsz = (b) =>
  b >= 1048576
    ? (b / 1048576).toFixed(1).replace('.', ',') + ' MB'
    : Math.max(1, Math.round(b / 1024)) + ' KB';
export const fic = (n) => {
  const e = (n.split('.').pop() || '').toLowerCase();
  return /pdf/.test(e)
    ? '📕'
    : /docx?/.test(e)
      ? '📘'
      : /xlsx?|csv/.test(e)
        ? '📗'
        : /pptx?/.test(e)
          ? '📙'
          : /zip|rar/.test(e)
            ? '🗜️'
            : '📄';
};
export const fcard = (x) =>
  `<a class="fdoc" href="${x.d}" download="${esc(x.name)}" onclick="event.stopPropagation()"><span class="fi">${fic(x.name)}</span><span style="min-width:0"><b>${esc(x.name)}</b><small>${fsz(x.size || 0)} · ketuk untuk unduh</small></span><span class="fdl">⬇</span></a>`;
export function zoomImg(s) {
  sheet(
    `<img src="${s}" alt="Foto" style="width:100%;border-radius:10px;display:block"><div class="row" style="justify-content:flex-end;margin-top:12px"><a class="btn bo bs" href="${s}" download="foto-delshare.jpg" style="color:var(--tx)">⬇ Simpan</a><button class="btn bb bs" onclick="closeSh()">Tutup</button></div>`,
  );
}
export function chSt(n) {
  const e = $('#cst');
  e &&
    cur.r == 'chat' &&
    cur.p.n == n &&
    (e.textContent = tmp.typ == n ? 'sedang mengetik…' : U(n).prodi || '');
}
export function chRender(n) {
  const c = n && S.chats[ck(S.me, n)];
  if (c && cur.r == 'chat' && cur.p.n == n) {
    const cm = $('#cm');
    if (cm) {
      cm.innerHTML = msgsHtml(c.m);
      cm.scrollTop = cm.scrollHeight;
    }
  }
  const cl = $('#cl');
  cl && (cl.innerHTML = cli(mychats(), tmp.cn, tmp.cq || ''));
}
export function chNotif(n, x) {
  const a = 'chat:' + S.me,
    o = S.notifs.find((z) => z.to == n && z.un && z.a == a),
    t = first(me().name) + ': ' + pv({ m: [x] });
  if (o) {
    o.x = t;
    o.w = today();
    o.h = hm();
  } else nb(n, 'Pesan baru', t, '💬', a);
}
export function pushMsg(n, o) {
  const c = S.chats[ck(S.me, n)];
  if (!c) return;
  const x = { f: S.me, h: hm(), t: Date.now(), s: 1, ...o };
  if (x.x === undefined) delete x.x;
  c.m.push(x);
  c.un = c.un || {};
  c.un[n] = (c.un[n] || 0) + 1;
  chNotif(n, x);
  if (!save()) {
    c.m.pop();
    c.un[n]--;
    return chRender(n);
  }
  chRender(n);
  setTimeout(() => {
    x.s = 2;
    save();
    chRender(n);
  }, 500);
}
export function attMenu(n) {
  sheet(
    `<h3>Kirim lampiran</h3><div class="attg"><button class="btn bo" onclick="camOpen(${n})">📷 Kamera</button><button class="btn bo" onclick="pickAtt(${n},'img')">🖼️ Foto dari galeri</button><button class="btn bo" onclick="pickAtt(${n},'doc')">📄 Dokumen (PDF, Word, Excel, dll.)</button></div>`,
  );
}
export const shr = (f, mx, q) =>
  new Promise((r, j) => {
    const fr = new FileReader();
    fr.onerror = j;
    fr.onload = () => {
      const im = new Image();
      im.onerror = j;
      im.onload = () => {
        const k = Math.min(1, mx / Math.max(im.width, im.height)),
          c = document.createElement('canvas');
        c.width = im.width * k;
        c.height = im.height * k;
        c.getContext('2d').drawImage(im, 0, 0, c.width, c.height);
        r(c.toDataURL('image/jpeg', q));
      };
      im.src = fr.result;
    };
    fr.readAsDataURL(f);
  });
export function pickAtt(n, k) {
  closeSh();
  const f = document.createElement('input');
  f.type = 'file';
  f.accept =
    k == 'doc'
      ? '.pdf,.doc,.docx,.xls,.xlsx,.ppt,.pptx,.txt,.csv,.zip,.rar,application/pdf,text/plain'
      : 'image/*';
  if (k == 'cam') f.capture = 'environment';
  f.onchange = async () => {
    const g = f.files[0];
    if (!g) return;
    try {
      if (g.type.startsWith('image/')) attSheet(n, { k: 'img', d: await shr(g, 1024, 0.78) });
      else {
        if (g.size > 1.5 * 1048576) return toast('Dokumen terlalu besar. Maksimal 1,5 MB di prototipe ini.');
        const d = await new Promise((r, j) => {
          const fr = new FileReader();
          fr.onload = () => r(fr.result);
          fr.onerror = j;
          fr.readAsDataURL(g);
        });
        attSheet(n, { k: 'file', d, name: g.name, size: g.size, type: g.type });
      }
    } catch (e) {
      toast('File tidak dapat dibaca.');
    }
  };
  f.click();
}
export function attSheet(n, o) {
  tmp.att = o;
  sheet(
    `<h3>Kirim ${o.k == 'img' ? 'foto' : 'dokumen'}</h3><div style="margin:12px 0">${o.k == 'img' ? `<img src="${o.d}" alt="Pratinjau" style="max-width:100%;max-height:48vh;border-radius:10px;display:block;margin:auto">` : fcard(o)}</div><input class="in" id="acap" placeholder="Tambah keterangan (opsional)..." onkeydown="event.key=='Enter'&&attSend(${n})"><div class="row" style="margin-top:12px;justify-content:flex-end"><button class="btn bo" onclick="closeSh()">Batal</button><button class="btn bb" onclick="attSend(${n})">Kirim ➤</button></div>`,
  );
}
export function attSend(n) {
  const o = tmp.att;
  if (!o) return;
  const cap = val('acap').trim();
  tmp.att = null;
  closeSh();
  pushMsg(n, { ...o, x: cap || undefined });
}
