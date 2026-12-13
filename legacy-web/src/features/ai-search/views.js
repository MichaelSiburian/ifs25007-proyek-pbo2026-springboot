import { ANG, PRODI } from '@/core/constants';
import { me } from '@/core/db/selectors';
import { S } from '@/core/db/store';
import { rating } from '@/core/services/item-stats';
import { R, TM, go, tmp } from '@/core/router/nav';
import { IMG, OKI, st, thumb } from '@/core/ui/html';
import { fail, hd, sheet, val } from '@/core/ui/overlay';
import { $, esc, fd, today } from '@/core/utils';
import { KW, MK, NEED } from '@/features/ai-search/data';

/* ---------- AI ---------- */
R.aiin = () => {
  tmp.mk = tmp.mk || [];
  tmp.wh = '';
  return `${hd('AI Search')}<div class="g2 rs" style="grid-template-columns:1fr 340px;align-items:start"><div class="cd"><div class="row" style="background:#D8DFDA;color:#111;border-radius:10px;padding:10px;font-weight:500">${IMG('bot', 'width:44px;flex:none')}<span>Lengkapi data akademik anda maka AI akan secara otomatis memproses daftar barang yang biasa dibutuhkan, lalu mengecek ketersediaannya.</span></div><div class="g2"><div><label class="l">Program Studi<i>*</i></label><select class="in" id="ap1"><option value="">Pilih program studi</option>${PRODI.map((x) => `<option${x == me().prodi ? ' selected' : ''}>${x}</option>`).join('')}</select></div><div><label class="l">Angkatan<i>*</i></label><select class="in" id="ap2"><option value="">Pilih tahun angkatan</option>${ANG.map((x) => `<option${x == me().ang ? ' selected' : ''}>${x}</option>`).join('')}</select></div></div><label class="l">Mata kuliah<i>*</i></label><div class="in" id="mkb" onclick="mkSheet()" style="cursor:pointer;color:var(--mu)">Bisa memilih lebih dari satu</div><label class="l">Ceritakan kebutuhan anda <small>(opsional)</small></label><textarea class="in" id="as" rows="5" placeholder="Contoh: besok kami praktikum aok dan saya tidak punya mouse juga kalkulator, bisa tolong carikan apakah produk tersebut tersedia? juga beberapa alat tulis untuk menulis laprak jarkom"></textarea><label class="l">Dibutuhkan kapan<i>*</i></label><div class="row" id="wh" style="flex-wrap:wrap"><button class="chip" onclick="setWh('Hari ini')">Hari ini</button><button class="chip" onclick="setWh('Besok')">Besok</button><label class="chip" style="position:relative">Pilih tanggal 🗓️<input type="date" id="wd" min="${today()}" onchange="setWh('')" style="position:absolute;inset:0;opacity:0;width:100%"></label></div><div class="er" id="aie"></div><button class="btn bb" style="padding:12px 24px" onclick="runAI()">Cari dengan AI</button></div><div class="cd dn"><h3>Bagaimana AI bekerja?</h3><ol style="padding-left:18px;line-height:1.8"><li>Memahami kebutuhanmu</li><li>Menyusun daftar kebutuhan</li><li>Memeriksa ketersediaan</li></ol><div class="sm">AI hanya memberi rekomendasi berdasarkan prodi, angkatan, mata kuliah, dan stok yang ada di DelShare.</div></div></div>`;
};
R.aiin_ = () => mkr();
export function setWh(v) {
  if (v !== '') $('#wd').value = '';
  const d = val('wd');
  tmp.wh = v !== '' ? v : d ? fd(d) : '';
  $('#wh')
    .querySelectorAll('.chip')
    .forEach((c) =>
      c.classList.toggle('on', c.textContent.trim() == tmp.wh || (c.tagName == 'LABEL' && !!d && v === '')),
    );
}
export function mkr() {
  const b = $('#mkb');
  if (b) {
    b.textContent = tmp.mk.length ? tmp.mk.join(', ') : 'Bisa memilih lebih dari satu';
    b.style.color = tmp.mk.length ? 'var(--tx)' : 'var(--mu)';
  }
}
export function mkSheet() {
  sheet(
    `<h3>Pilih mata kuliah</h3>${MK.map((m) => `<label style="display:flex;gap:10px;padding:8px 0"><input type="checkbox" value="${m}" ${tmp.mk.includes(m) ? 'checked' : ''}>${m}</label>`).join('')}<button class="btn bw" onclick="tmp.mk=[...document.querySelectorAll('.sh input:checked')].map(x=>x.value);closeSh();mkr()">Selesai</button>`,
  );
}
export function runAI() {
  if (!val('ap1') || !val('ap2') || !tmp.mk.length || !tmp.wh)
    return fail('aie', 'Program studi, angkatan, mata kuliah, dan waktu kebutuhan wajib diisi.');
  tmp.ai = { p: val('ap1'), a: val('ap2'), mk: [...tmp.mk], s: val('as'), w: tmp.wh };
  go('aiproc');
}
R.aiproc = () => {
  const a = tmp.ai;
  return `${hd('AI Proses')}<div style="max-width:560px;margin:0 auto"><div style="background:#FFD273;color:#111;border-radius:12px;padding:12px 16px;margin-left:auto;width:fit-content;max-width:90%;font-weight:500">${esc(a.p)} - Angkatan ${a.a}<br>Mata kuliah: ${esc(a.mk.join(', '))}<br>Dibutuhkan ${esc(a.w.toLowerCase())}</div><p style="margin:22px 0">AI sedang mencarikan daftar barang tersedia untuk kebutuhanmu...</p>${[
    ['Memahami kebutuhanmu', 'Prodi, angkatan, mata kuliah'],
    ['Menyusun daftar kebutuhan', 'Barang yang biasa dipakai oleh prodi dan angkatanmu'],
    ['Memeriksa ketersediaan', 'Stok, jadwal pinjam, metode berbagi'],
  ]
    .map(
      (s, n) =>
        `<div class="stp"><div class="ck" id="s${n}"><span class="sp" style="width:18px;height:18px;border-width:3px"></span></div><div><b>${s[0]}</b><div class="sm">${s[1]}</div></div></div>`,
    )
    .join(
      '',
    )}<div class="sm">Biasanya membutuhkan waktu 10 detik</div><div class="c" style="margin-top:30px"><button class="btn br" onclick="back()">Batal</button></div></div>`;
};
R.aiproc_ = () => {
  [0, 1].forEach((n) =>
    TM.push(
      setTimeout(
        () => {
          const e = $('#s' + n);
          e && (e.innerHTML = OKI);
        },
        1600 * (n + 1),
      ),
    ),
  );
  TM.push(setTimeout(() => go('airesult', {}, 1), 5600));
};
export function aiRec() {
  const a = tmp.ai,
    out = [],
    seen = {};
  const add = (kw, why) => {
    if (seen[kw]) return;
    seen[kw] = 1;
    /* Prodi pada barang = referensi (bukan filter mutlak): kecocokan prodi menaikkan peringkat,
       barang untuk prodi lain diturunkan dan diberi catatan. */
    const fit = (i) => ((i.prodi || []).length ? (i.prodi.includes(a.p) ? 2 : -1) : 1);
    const f = S.items
      .filter((i) => !i.hidden && i.name.toLowerCase().includes(kw))
      .sort((x, y) => fit(y) - fit(x) || rating(y.id).avg - rating(x.id).avg)[0];
    out.push(
      f
        ? {
            i: f,
            why:
              fit(f) < 0
                ? why + ' · ditujukan untuk prodi lain'
                : fit(f) == 2
                  ? why + ' · cocok untuk prodimu'
                  : why,
            f: fit(f),
          }
        : { n: kw[0].toUpperCase() + kw.slice(1), why, f: 0 },
    );
  };
  a.mk.forEach((m) => (NEED[m] || []).forEach((k) => add(k, 'Rekomendasi untuk mata kuliah ' + m)));
  const s = a.s.toLowerCase();
  KW.forEach((k) => {
    if (s.includes(k)) add(k == 'kabel' ? 'kabel hdmi' : k, 'Disebut dalam ceritamu');
  });
  return out.sort((x, y) => (y.i ? y.f : -9) - (x.i ? x.f : -9));
}
R.airesult = () => {
  const a = tmp.ai,
    r = aiRec();
  return `${hd('Rekomendasi AI')}<div style="max-width:760px"><div class="cd" style="background:#D8DFDA;color:#111;position:relative"><div>Pencarianmu</div><b style="font-size:18px">${esc(a.p)} - ${a.a}</b><div>Mata kuliah: ${esc(a.mk.join(', '))}</div><a onclick="back();back()" style="position:absolute;right:18px;top:18px;font-weight:700">Ubah</a></div><div class="row" style="margin:16px 0;align-items:flex-start">${IMG('bot', 'width:38px')}<div style="background:var(--in);padding:8px 12px;border-radius:10px">Berikut daftar barang sesuai kebutuhan kamu yang disusun AI berdasarkan prodi, angkatan, mata kuliah, dan ketersediaan barang.</div></div>
${r.length ? r.map((x) => (x.i ? `<div class="cd row" style="margin-bottom:12px"><div style="width:96px;height:84px;border-radius:10px;overflow:hidden;flex:none">${thumb(x.i, 84)}</div><div style="flex:1"><b style="font-size:16px">${esc(x.i.name)}</b><div class="sm">Kategori: ${x.i.cat} · Status: ${st(x.i.st)} ${x.i.st}</div><div style="margin-top:4px">💡 ${esc(x.why)}</div></div><button class="btn bb bs" onclick="go('detail',{id:${x.i.id}})">Lihat detail</button></div>` : `<div class="cd row" style="margin-bottom:12px"><div style="width:96px;height:84px;border-radius:10px;overflow:hidden;flex:none;background:var(--in);display:flex;align-items:center;justify-content:center;font-size:36px">${x.n == 'Penggaris' ? IMG('ruler', 'width:100%;height:100%;object-fit:cover') : '❔'}</div><div style="flex:1"><b style="font-size:16px">${esc(x.n)}</b><div>💡 Disarankan, tapi belum tersedia</div></div><button class="btn bo bs" onclick="go('search',{q:'${x.n.toLowerCase()}'})">Telusuri</button></div>`)).join('') : '<div class="cd c sm">Belum ada rekomendasi untuk kebutuhan ini.</div>'}
<div class="c" style="margin-top:20px;font-weight:600;color:var(--mu)">Ada kebutuhan lain?<br><a onclick="go('search',{},1)" style="font-size:17px;font-weight:700">Mencari</a></div></div>`;
};
