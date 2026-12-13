import { ANG, PRODI } from '@/core/constants';
import { first } from '@/core/db/selectors';
import { S, save } from '@/core/db/store';
import { R, go } from '@/core/router/nav';
import { nb } from '@/core/services/notify';
import { IMG } from '@/core/ui/html';
import { fail, sheet, toast, val } from '@/core/ui/overlay';
import { $, hs } from '@/core/utils';

export const authSide = `<div class="l1">${IMG('logo', 'width:300px;border-radius:16px')}<h2 style="margin-top:22px;font-size:28px">Share More. Waste Less.</h2><p style="max-width:340px">Platform berbagi dan meminjamkan barang tak terpakai guna membangun kepedulian &amp; mengurangi pemborosan sumber daya.</p></div>`;
R.login =
  () => `<div class="auth">${authSide}<div class="r1"><div class="f"><div class="mo" style="justify-content:center;margin-bottom:12px"><div class="lg">${IMG('logo')}</div></div><h1 style="font-size:30px"><span style="color:#E54D37">Welcome</span> <span style="color:#1E3127" class="bk2">Back</span></h1><div class="sm" style="margin:6px 0 14px;font-size:14px">Log in to DelShare Institut Teknologi Del</div>
<label class="l">Username or email</label><input class="in" id="lu" placeholder="email, NIM, atau nama depan" autocomplete="username"><label class="l">Password</label><input class="in" id="lp" type="password" autocomplete="current-password" onkeydown="event.key=='Enter'&&doLogin()"><div style="text-align:right;margin-top:8px"><a style="font-weight:700;font-size:13px;color:var(--lk)" onclick="forgot()">Forgot Password?</a></div><div class="er" id="le"></div><button class="btn bw" style="padding:12px" onclick="doLogin()">Log In</button>
<div class="sm c" style="margin:18px 0 8px">atau coba tanpa mendaftar</div><div class="row"><button class="btn bo bw bs" onclick="demo('michael@del.ac.id')">👤 Akun demo mahasiswa</button><button class="btn bo bw bs" onclick="demo('admin@del.ac.id',1)">🛡️ Akun demo admin</button></div><div class="c" style="margin-top:18px">Belum punya akun? <a onclick="go('register')" style="font-weight:700">Daftar</a> · <a onclick="go('landing')">Beranda</a></div></div></div></div>`;
export function doLogin() {
  const q = val('lu').trim().toLowerCase(),
    p = val('lp');
  if (!q || !p) return fail('le', 'Username/email dan password wajib diisi.');
  const u = S.users.find((x) =>
    [x.email, x.nim, first(x.name), x.name].some((v) => (v || '').toLowerCase() == q),
  );
  if (!u || u.pw !== hs(p)) return fail('le', 'Akun tidak ditemukan atau password salah.');
  if (u.blocked) return fail('le', 'Akun dinonaktifkan oleh admin.');
  enter(u);
}
export function demo(e, adm) {
  const u = S.users.find((x) => x.email == e);
  enter(u);
  toast('Masuk sebagai akun demo ' + (adm ? 'admin' : 'mahasiswa'));
}
export function enter(u) {
  S.me = u.id;
  save();
  go(u.role == 'admin' ? 'adash' : 'home', {}, 1);
  toast('Selamat datang, ' + first(u.name) + '!');
}
export function logout() {
  if (S.me && S.seen) delete S.seen[S.me];
  S.me = null;
  save();
  go('landing', {}, 1);
}
export function forgot() {
  sheet(
    `<h3>Lupa password</h3><div class="sm">Masukkan email akun Anda. Pada prototipe ini password dapat langsung diatur ulang.</div><input class="in" id="fe" placeholder="nama@del.ac.id" style="margin:12px 0"><input class="in" id="fp" type="password" placeholder="Password baru (min. 6 karakter)"><div class="er" id="fr"></div><button class="btn bw" onclick="const u=S.users.find(x=>x.email==val('fe').trim().toLowerCase());if(!u)return fail('fr','Email tidak terdaftar.');if(val('fp').length<6)return fail('fr','Password minimal 6 karakter.');u.pw=hs(val('fp'));save();closeSh();toast('Password berhasil diatur ulang')">Atur ulang password</button>`,
  );
}
R.register = () =>
  `<div class="auth">${authSide}<div class="r1"><div class="f"><h1 style="font-size:28px">Buat akun DelShare</h1><div class="sm" style="margin:6px 0">Gunakan data mahasiswa IT Del.</div><label class="l">Nama lengkap<i>*</i></label><input class="in" id="rn"><div class="g2"><div><label class="l">NIM<i>*</i></label><input class="in" id="rm" placeholder="11S25007"></div><div><label class="l">Angkatan<i>*</i></label><select class="in" id="ra"><option value="">Pilih</option>${ANG.map((x) => `<option>${x}</option>`).join('')}</select></div></div><label class="l">Program studi<i>*</i></label><select class="in" id="rp"><option value="">Pilih program studi</option>${PRODI.map((x) => `<option>${x}</option>`).join('')}</select><label class="l">Email<i>*</i></label><input class="in" id="re" type="email" placeholder="nama@students.del.ac.id"><label class="l">Nomor WhatsApp<i>*</i></label><input class="in" id="rw" placeholder="08xxxxxxxxxx"><div class="g2"><div><label class="l">Password<i>*</i></label><input class="in" id="r1" type="password"></div><div><label class="l">Ulangi<i>*</i></label><input class="in" id="r2" type="password"></div></div><label style="display:flex;gap:8px;margin-top:14px;font-size:13px"><input type="checkbox" id="rc">Saya setuju dengan ketentuan penggunaan DelShare.</label><div class="er" id="rer"></div><button class="btn bg bw" style="padding:12px" onclick="doReg()">Daftar</button><div class="c" style="margin-top:14px">Sudah punya akun? <a onclick="go('login')" style="font-weight:700">Masuk</a></div></div></div></div>`;
export function doReg() {
  const n = val('rn').trim(),
    m = val('rm').trim(),
    e = val('re').trim().toLowerCase(),
    w = val('rw').replace(/[\s-]/g, ''),
    p = val('r1');
  if (!n || !m || !val('ra') || !val('rp') || !e || !w || !p)
    return fail('rer', 'Semua kolom bertanda * wajib diisi.');
  if (!/^[0-9A-Za-z]{7,12}$/.test(m)) return fail('rer', 'NIM tidak valid (contoh: 11S25007).');
  if (!/^\S+@\S+\.\S+$/.test(e)) return fail('rer', 'Format email tidak valid.');
  if (!/^(08|\+?628)\d{7,11}$/.test(w)) return fail('rer', 'Nomor WhatsApp tidak valid.');
  if (p.length < 6) return fail('rer', 'Password minimal 6 karakter.');
  if (p !== val('r2')) return fail('rer', 'Konfirmasi password tidak sama.');
  if (!$('#rc').checked) return fail('rer', 'Setujui ketentuan penggunaan terlebih dahulu.');
  if (S.users.some((u) => u.email == e || u.nim.toLowerCase() == m.toLowerCase()))
    return fail('rer', 'Email atau NIM sudah terdaftar.');
  const u = {
    id: S.seq++,
    name: n,
    full: n,
    nim: m,
    prodi: val('rp'),
    ang: val('ra'),
    wa: w,
    email: e,
    pw: hs(p),
    role: 'user',
    av: '',
  };
  S.users.push(u);
  (S.hs = S.hs || {})[u.id] = Date.now();
  nb(u.id, 'Selamat datang di DelShare', 'Mulai berbagi barang atau cari yang kamu butuhkan.', '🎉');
  enter(u);
}
