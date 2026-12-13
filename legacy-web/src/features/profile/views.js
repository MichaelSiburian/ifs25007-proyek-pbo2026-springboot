import { ANG, PRODI } from '@/core/constants';
import { me } from '@/core/db/selectors';
import { S, resetState, save } from '@/core/db/store';
import { R, back, draw, resetNav } from '@/core/router/nav';
import { av } from '@/core/ui/html';
import { fail, hd, toast, val } from '@/core/ui/overlay';
import { esc } from '@/core/utils';

/* ---------- PROFILE / SETTINGS ---------- */
R.profile = () => {
  const u = me(),
    ad = u.role == 'admin',
    mi = S.items.filter((i) => i.ow == u.id && !i.hidden).length,
    dn =
      S.loans.filter((l) => (l.owner == u.id || l.borrower == u.id) && l.st == 'Selesai').length +
      (u.demo ? 7 : 0),
    mn = (e, t, a) =>
      `<div class="cd row" style="cursor:pointer;font-weight:700" onclick="${a}"><span style="font-size:26px">${e}</span>${t}</div>`;
  return `${hd('Profil Saya')}<div class="g2 rs" style="grid-template-columns:320px 1fr;align-items:start"><div class="cd c">${av(u, 96)}<h2 style="margin-top:10px">${esc(u.full)}</h2><div>${esc(u.prodi)} · Angkatan ${u.ang}</div><div class="sm" style="margin-top:6px">${ad ? '🛡️ Administrator' : '<span style="color:var(--b)">✔</span> Mahasiswa Terferivikasi'}</div>${ad ? '' : `<div class="g3" style="margin-top:16px;grid-template-columns:repeat(3,1fr);gap:8px"><div class="stat" style="background:#DDE8E0"><div>${dn}</div><div class="sm" style="color:#333">Transaksi selesai</div></div><div class="stat" style="background:#D8DFDA"><div>⭐ 4.9</div><div class="sm" style="color:#333">Rating</div></div><div class="stat" style="background:#FFD273"><div>${mi}</div><div class="sm" style="color:#333">Barang dibagikan</div></div></div>`}</div><div><h3 style="margin-bottom:10px">Akun</h3><div class="g2">${mn('🧑‍🎓', 'Informasi pribadi', "go('info')")}${ad ? '' : mn('📦', 'Barang saya', "go('search',{mine:1})")}${ad ? '' : mn('🕒', 'Riwayat transaksi', "go('activity')")}${ad ? '' : mn('🌱', 'Dampak Delshare', "go('impact')")}${mn('⚙️', 'Pengaturan', "go('settings')")}${ad ? '' : mn('🔍', 'Laporkan masalah', "go('report')")}${ad ? '' : mn('🏆', 'Kontribusi', "go('score')")}${mn('⎋', 'Keluar', 'logout()')}</div></div></div>`;
};
R.info = () => {
  const u = me();
  return `${hd('Informasi pribadi')}<div class="cd" style="max-width:640px"><div class="g2"><div><label class="l" style="margin-top:0">Nama lengkap</label><input class="in" id="un" value="${esc(u.full)}"></div><div><label class="l" style="margin-top:0">NIM</label><input class="in" id="um" value="${esc(u.nim)}"></div><div><label class="l">Program studi</label><select class="in" id="up2">${PRODI.map((x) => `<option${x == u.prodi ? ' selected' : ''}>${x}</option>`).join('')}</select></div><div><label class="l">Angkatan</label><select class="in" id="ua">${ANG.map((x) => `<option${x == u.ang ? ' selected' : ''}>${x}</option>`).join('')}</select></div><div><label class="l">Email</label><input class="in" id="uem" value="${esc(u.email)}"></div><div><label class="l">Nomor WhatsApp</label><input class="in" id="uw" value="${esc(u.wa)}"></div></div><div class="er" id="ue"></div><button class="btn bg" onclick="saveInfo()">Simpan</button></div>`;
};
export function saveInfo() {
  const u = me(),
    e = val('uem').trim().toLowerCase();
  if (!val('un').trim() || !val('um').trim() || !e) return fail('ue', 'Nama, NIM, dan email wajib diisi.');
  if (S.users.some((x) => x.id != u.id && x.email == e))
    return fail('ue', 'Email sudah digunakan akun lain.');
  Object.assign(u, {
    full: val('un').trim(),
    nim: val('um').trim(),
    prodi: val('up2'),
    ang: val('ua'),
    email: e,
    wa: val('uw'),
  });
  save();
  toast('Informasi pribadi disimpan');
  back();
}
R.settings = () =>
  `${hd('Pengaturan')}<div class="cd" style="max-width:520px"><h3>Ganti password</h3><input class="in" id="po" type="password" placeholder="Password lama" style="margin-top:10px"><input class="in" id="pn" type="password" placeholder="Password baru (min. 6 karakter)" style="margin-top:8px"><div class="er" id="pe"></div><button class="btn bb" onclick="const u=me();if(u.pw!==hs(val('po')))return fail('pe','Password lama salah.');if(val('pn').length<6)return fail('pe','Password baru minimal 6 karakter.');u.pw=hs(val('pn'));save();toast('Password diperbarui');$('#po').value=$('#pn').value=''">Simpan password</button><hr style="border:0;border-top:1px solid var(--ln);margin:20px 0"><button class="btn bo bw" onclick="logout()">Keluar</button><button class="btn br bw" style="margin-top:10px" onclick="if(confirm('Hapus semua data demo dan mulai ulang?')){resetDemo()}">Reset data demo</button></div>`;

export function resetDemo() {
  localStorage.removeItem('delshare2');
  resetState();
  resetNav();
  draw();
}
