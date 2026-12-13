import { $, $$, ST, blip, cl, es, lite, lp, rnd } from '@/core/fx/runtime';
import { IMG } from '@/core/ui/html';
import { game } from '@/features/game';

/* ---- landing: markup ---- */
export const SC = [
  [
    '01 · Menganggur',
    'Barang diam di rak, setiap hari.',
    'Buku, charger, dan jaket yang tak terpakai menumpuk di kamar kosan, sementara teman satu kampus justru sedang mencarinya.',
  ],
  [
    '02 · Terhubung',
    'Satu ketukan, dua mahasiswa bertemu.',
    'Pemilik dan peminjam terhubung lewat katalog dan AI Search, lalu permintaan disetujui dalam satu alur.',
  ],
  [
    '03 · Terverifikasi',
    'QR menjaga setiap serah-terima.',
    'Pindai, foto kondisi barang, selesai. Tidak ada lagi tebak-tebakan siapa memegang apa.',
  ],
  [
    '04 · Tumbuh',
    'Kontribusi yang tumbuh menjadi poin.',
    'Poin datang dari siapa yang kamu bantu, bukan dari harga barang. Kampus pun ikut menghijau.',
  ],
];
export const STORY = `<section class="dstory" id="story"><div class="dstk"><div class="dsct">${SC.map((a) => `<div><span class="dsk">${a[0]}</span><h2>${a[1]}</h2><p>${a[2]}</p></div>`).join('')}</div><canvas id="mp"></canvas><div class="dpbar">${SC.map(() => '<i><b></b></i>').join('')}</div></div></section>`;
export const GAME = `<section class="dgame" id="game"><span class="dsk">Mode eksplor · Misi kemanusiaan</span><h2>Taman Berbagi</h2><p>Teman-temanmu terkunci dan sangat membutuhkan barang. Kumpulkan yang mereka perlukan, hindari musuh, jaga nyawamu, lalu bebaskan mereka satu per satu. Level tanpa batas, makin jauh makin sulit.</p><div class="dchar"><b class="dsk">Pilih karakter</b><span>Foto di atas, tampilan di game di bawah. Ganti karakter memulai ulang level; skill terbuka lewat Kotak Donasi.</span></div><div class="dcg" id="gcg"></div><div class="dcd" id="gcd"></div><div class="dlvs"></div><div class="dtop"><div><span class="dsk" id="glt"></span><b id="gln"></b></div><div class="dlf" id="glf"></div><div class="dtm" id="gtm">⏱ 0:00</div></div><div class="dgw"><canvas id="gc"></canvas><div class="dov" id="gov" hidden></div><div class="dpad"><div><span data-k="ArrowLeft">◀</span><span data-k="ArrowRight">▶</span></div><div><span data-k="act">🤝</span><span data-k="ArrowUp">⤒</span></div></div></div><div class="dhint" id="ghint"></div><div class="dskb" id="gsk"></div><div class="dbag"><b class="dsk" id="gbl">Tas</b><div class="dchips"></div><span class="dtip">Klik item di tas untuk menjatuhkannya</span></div><div class="dhud"><span>Level XP <b id="glv">1</b></span><div class="dxp"><i id="gxp"></i></div><span>Teman bebas <b id="gtt">0</b></span><span>Musuh <b id="gen">0</b></span><span>Nyawa maks <b id="glm">3</b></span></div><ul class="dq"></ul><details class="dhow"><summary>Aturan main</summary><ul><li>❤️ Nyawa awal 3, bertambah lewat Level XP (maks 5). Berkurang jika terkena musuh, pecahan kaca, jatuh ke selokan, atau waktu habis. Nyawa habis, level diulang.</li><li>🎒 Tas terbatas dan membesar seiring Level XP. Tas penuh barang yang belum dibutuhkan: klik item untuk menjatuhkannya. Penuh barang yang dibutuhkan: antar dulu ke teman.</li><li>🎲 Barang jatuh acak tetapi stoknya mengikuti kebutuhan teman, jadi tidak bisa ditimbun tanpa batas. Barang pengecoh dan power-up ❤️ ⏳ 🛡️ 🧲 👟 (tidak memakai slot tas) ikut jatuh.</li><li>📦 Kotak Donasi (mulai Level 2) meminta 1–3 barang donasi langka (🥤 🥫 🍌); makin sulit levelnya, makin banyak. Bawa ke kotak lalu tekan E: skill berikutnya milik karaktermu terbuka permanen dan kotaknya hilang. Skill dipakai dengan tombol 1, 2, 3 (ada cooldown). Setelah ketiganya terbuka, donasi memberi power acak.</li><li>🧙 Tiap karakter punya atribut berbeda (nyawa, kecepatan, tas, serangan). Level 12 ke atas ada musuh tambahan.</li><li>👹 Injak musuh dari atas untuk mengalahkannya. Setiap 5 level ada bos yang memegang gembok. Terkena serangan melontarkan satu barang dari tasmu.</li><li>⭐ Bintang dihitung dari waktu dan nyawa. Tombol P untuk jeda.</li></ul></details></section>`;
export const FOOT = `<footer class="dfoot"><div class="dfin"><div class="dfb"><span class="lg">${IMG('logo')}</span><h3>Share More. Waste Less.</h3><p>Platform berbagi dan meminjamkan barang tak terpakai guna membangun kepedulian &amp; mengurangi pemborosan sumber daya.</p></div><div><b class="dsk">Jelajahi</b><ul><li><a onclick="document.getElementById('story').scrollIntoView({behavior:'smooth'})">Cara kerja</a></li><li><a onclick="document.getElementById('game').scrollIntoView({behavior:'smooth'})">Taman Berbagi</a></li></ul></div><div><b class="dsk">Akun</b><ul><li><a onclick="go('login')">Masuk</a></li><li><a onclick="go('register')">Daftar</a></li><li><a onclick="demo('michael@del.ac.id')">Coba akun demo</a></li></ul></div></div><div class="dfcp">© DelShare · Platform Mahasiswa Institut Teknologi Del · Prototipe web — data tersimpan di browser Anda.</div></footer>`;
export function landing() {
  const h = $('#app .hero');
  if (!h || h.dataset.e) return;
  h.dataset.e = 1;
  h.classList.add('ds-hero');
  h.insertAdjacentHTML('afterbegin', '<canvas id="gl"></canvas><div class="dcue">GULIR ↓</div>');
  const t = $('h1', h);
  t.innerHTML = t.innerHTML
    .split(/<br\s*\/?>/)
    .map(
      (l, k) =>
        `<span class="dln">${[...l.trim()].map((c, i) => `<i style="--i:${i + k * 9}">${c == ' ' ? '&nbsp;' : c}</i>`).join('')}</span>`,
    )
    .join('<br>');
  h.insertAdjacentHTML('afterend', STORY + GAME);
  h.closest('main').insertAdjacentHTML('beforeend', FOOT);
  three(() => gl(h));
  story();
  game();
}
export function three(cb) {
  if (window.THREE) return cb();
  const s = document.createElement('script');
  s.src = 'https://cdnjs.cloudflare.com/ajax/libs/three.js/r128/three.min.js';
  s.onload = cb;
  document.head.appendChild(s);
}
/* ---- level 4+6: 3D scene with shader particles ---- */
export function gl(h) {
  const cv = $('#gl', h);
  if (!cv || !window.THREE) return;
  const T = THREE;
  const r = new T.WebGLRenderer({ canvas: cv, alpha: true, antialias: true });
  r.setPixelRatio(Math.min(devicePixelRatio, lite() ? 1 : 2));
  const sc = new T.Scene();
  sc.fog = new T.FogExp2(0x0f1914, 0.045);
  const cam = new T.PerspectiveCamera(55, 1, 0.1, 100);
  cam.position.z = 9;
  const L = new T.DirectionalLight(0xffffff, 1.2);
  L.position.set(3, 5, 6);
  sc.add(L, new T.AmbientLight(0xd0ddd4, 0.75));
  const cols = [0xe54d37, 0xffd273, 0x6ee7a0, 0xf9f3ee, 0xb47b38],
    G = [],
    one = new T.Vector3(1, 1, 1);
  for (let i = 0; i < 18; i++) {
    const g =
      i % 3 == 0
        ? new T.IcosahedronGeometry(0.55, 0)
        : i % 3 == 1
          ? new T.BoxGeometry(0.85, 0.85, 0.85)
          : new T.TorusGeometry(0.42, 0.15, 12, 24);
    const m = new T.Mesh(
      g,
      new T.MeshStandardMaterial({ color: cols[i % 5], roughness: 0.35, metalness: 0.15, flatShading: true }),
    );
    m.position.set((rnd(i, 1) - 0.5) * 15, (rnd(i, 2) - 0.5) * 8, 1 - rnd(i, 3) * 11);
    m.userData = { s: 0.003 + rnd(i, 4) * 0.008, p: rnd(i, 5) * 6, y: m.position.y };
    sc.add(m);
    G.push(m);
  }
  const N = 1000,
    pos = new Float32Array(N * 3),
    sd = new Float32Array(N);
  for (let i = 0; i < N; i++) {
    pos.set([(rnd(i, 6) - 0.5) * 26, (rnd(i, 7) - 0.5) * 14, (rnd(i, 8) - 0.5) * 16], i * 3);
    sd[i] = rnd(i, 9);
  }
  const geo = new T.BufferGeometry();
  geo.setAttribute('position', new T.BufferAttribute(pos, 3));
  geo.setAttribute('sd', new T.BufferAttribute(sd, 1));
  const U = { t: { value: 0 }, m: { value: new T.Vector2() }, k: { value: 0 } };
  sc.add(
    new T.Points(
      geo,
      new T.ShaderMaterial({
        uniforms: U,
        transparent: true,
        depthWrite: false,
        blending: T.AdditiveBlending,
        vertexShader:
          'uniform float t,k;uniform vec2 m;attribute float sd;varying float a;void main(){vec3 p=position;p.y=mod(p.y+t*(.2+sd*.5)+7.,14.)-7.+sin(t*.6+sd*40.)*.4;p.x+=cos(t*.4+sd*30.)*.5;vec2 d=p.xy-m*vec2(9.,5.);float f=smoothstep(3.,0.,length(d));p.xy+=normalize(d+.001)*f*1.3;vec4 mv=modelViewMatrix*vec4(p,1.);a=.3+f*.7+k*.5;gl_PointSize=(2.+sd*5.+f*6.+k*8.)*(12./-mv.z);gl_Position=projectionMatrix*mv;}',
        fragmentShader:
          'varying float a;void main(){float d=length(gl_PointCoord-.5);if(d>.5)discard;gl_FragColor=vec4(.8,.91,1.,a*(1.-d*2.));}',
      }),
    ),
  );
  const sz = () => {
    const b = h.getBoundingClientRect();
    r.setSize(b.width, b.height, false);
    cam.aspect = b.width / b.height;
    cam.updateProjectionMatrix();
  };
  sz();
  addEventListener('resize', sz);
  const rc = new T.Raycaster(),
    v2 = new T.Vector2();
  h.addEventListener('pointerdown', (e) => {
    const b = cv.getBoundingClientRect();
    v2.set(((e.clientX - b.left) / b.width) * 2 - 1, -(((e.clientY - b.top) / b.height) * 2 - 1));
    rc.setFromCamera(v2, cam);
    const x = rc.intersectObjects(G)[0];
    if (x) {
      x.object.scale.setScalar(2);
      blip(520 + rnd(G.indexOf(x.object), 2) * 500, 0.2, 'triangle', 0.06);
    }
  });
  const ck = new T.Clock(),
    tg = new T.Vector2();
  (function f() {
    if (!document.contains(cv)) {
      r.dispose();
      return;
    }
    requestAnimationFrame(f);
    if (ST.sy > innerHeight * 1.4) return;
    const t = ck.getElapsedTime();
    U.t.value = t;
    U.k.value = ST.pulse;
    const nx = (ST.mx / innerWidth) * 2 - 1,
      ny = -((ST.my / innerHeight) * 2 - 1),
      s = cl(ST.sy / innerHeight, 0, 1.2);
    U.m.value.lerp(tg.set(nx, ny), 0.08);
    cam.position.x += (nx * 1.2 - cam.position.x) * 0.05;
    cam.position.y += (ny * 0.6 - s * 2 - cam.position.y) * 0.05;
    cam.position.z = 9 - s * 4;
    cam.lookAt(0, -s * 1.5, 0);
    G.forEach((m) => {
      m.rotation.x += m.userData.s;
      m.rotation.y += m.userData.s * 1.4;
      m.position.y = m.userData.y + Math.sin(t * 0.6 + m.userData.p) * 0.4;
      m.scale.lerp(one, 0.06);
    });
    r.render(sc, cam);
  })();
}
/* ---- level 3: scrollytelling with morphing particles ---- */
export function story() {
  const s = $('#story'),
    cv = $('#mp'),
    c = cv.getContext('2d'),
    N = 320,
    Ds = $$('.dsct>div', s),
    Bs = $$('.dpbar b', s),
    dpr = Math.min(devicePixelRatio, 2);
  let W, Hh;
  const rz = () => {
    const b = cv.getBoundingClientRect();
    W = b.width;
    Hh = b.height;
    cv.width = W * dpr;
    cv.height = Hh * dpr;
  };
  rz();
  addEventListener('resize', rz);
  const cells = [],
    fin = [
      [3, 3],
      [21, 3],
      [3, 21],
    ];
  for (let y = 0; y < 25; y++)
    for (let x = 0; x < 25; x++) {
      let d = 99;
      for (const [a, b] of fin) d = Math.min(d, Math.max(Math.abs(x - a), Math.abs(y - b)));
      const on = d <= 3 ? d == 3 || d <= 1 : d == 4 ? false : rnd(x, y) > 0.5;
      if (on) cells.push([(x / 12 - 1) * 0.8, (y / 12 - 1) * 0.8]);
    }
  const Ls = [
    Array.from({ length: N }, (_, i) => [rnd(i, 1) * 2 - 1, rnd(i, 2) * 2 - 1]),
    Array.from({ length: N }, (_, i) => {
      const a = rnd(i, 3) * 6.28,
        r = Math.sqrt(rnd(i, 4)) * 0.34,
        q = i % 2 ? 1 : -1;
      return [q * 0.55 + Math.cos(a) * r, Math.sin(a) * r * 1.1];
    }),
    Array.from({ length: N }, (_, i) => cells[i % cells.length]),
    Array.from({ length: N }, (_, i) => {
      const a = i * 2.39996,
        r = Math.sqrt(i / N) * 0.85;
      return [Math.cos(a) * r, Math.sin(a) * r];
    }),
  ];
  const pal = ['#FFD273', '#E54D37', '#6EE7A0', '#F9F3EE'],
    XS = new Float32Array(N),
    YS = new Float32Array(N);
  let cs = -1;
  (function f(t) {
    if (!document.contains(cv)) return;
    requestAnimationFrame(f);
    const r = s.getBoundingClientRect();
    if (r.bottom < 0 || r.top > innerHeight) return;
    const p = cl(-r.top / (r.height - innerHeight), 0, 1),
      x = p * 3,
      i = Math.min(2, Math.floor(x)),
      k = es(x - i),
      act = Math.round(x);
    if (act != cs) {
      cs = act;
      Ds.forEach((d, j) => d.classList.toggle('on', j == act));
    }
    Bs.forEach((b, j) => (b.style.width = cl(x + 1 - j, 0, 1) * 100 + '%'));
    const b = cv.getBoundingClientRect(),
      cx = W / 2,
      cy = Hh / 2,
      sc = (Math.min(W, Hh) / 2) * 0.95,
      mu = ST.mx - b.left - cx,
      mv = ST.my - b.top - cy,
      sq = x > 1.6 && x < 2.4;
    c.setTransform(dpr, 0, 0, dpr, 0, 0);
    c.clearRect(0, 0, W, Hh);
    c.save();
    c.translate(cx, cy);
    c.rotate(Math.sin(p * 6) * 0.06);
    const z = 1 + 0.12 * Math.sin(p * Math.PI * 3);
    c.scale(z, z);
    for (let n = 0; n < N; n++) {
      const A = Ls[i][n],
        B = Ls[i + 1][n];
      let px = lp(A[0], B[0], k) * sc + Math.sin(t / 700 + n * 0.7) * 3,
        py =
          lp(A[1], B[1], k) * sc + Math.cos(t / 800 + n) * 3 - Math.sin(k * Math.PI) * 60 * (rnd(n, 5) - 0.5);
      const dx = px - mu,
        dy = py - mv,
        d = Math.hypot(dx, dy);
      if (d < 90 && d > 0) {
        const q = ((90 - d) / 90) * 28;
        px += (dx / d) * q;
        py += (dy / d) * q;
      }
      XS[n] = px;
      YS[n] = py;
      c.fillStyle = pal[n % 4];
      const g = 2.2 + rnd(n, 6) * 2.2 + ST.pulse * 2;
      if (sq) c.fillRect(px - g, py - g, g * 2, g * 2);
      else {
        c.beginPath();
        c.arc(px, py, g, 0, 6.28);
        c.fill();
      }
    }
    const la = 1 - Math.abs(x - 1) / 0.8;
    if (la > 0) {
      c.strokeStyle = '#EFE4D4';
      c.globalAlpha = la * 0.35;
      c.beginPath();
      for (let n = 0; n < 90; n += 2) {
        c.moveTo(XS[n], YS[n]);
        c.quadraticCurveTo((XS[n] + XS[n + 1]) / 2, (YS[n] + YS[n + 1]) / 2 - 50, XS[n + 1], YS[n + 1]);
      }
      c.stroke();
      c.globalAlpha = 1;
    }
    c.restore();
  })(0);
}
