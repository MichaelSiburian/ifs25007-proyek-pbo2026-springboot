import { burst } from '@/core/fx/particles';
import { $, K, ST, blip, cl, rnd } from '@/core/fx/runtime';
import { PORT } from '@/features/game/assets';

/* keyboard + touch pad for the game (registered once) */
export let gAct = null,
  gKey = null;
addEventListener('keydown', (e) => {
  if (!ST.gvis) return;
  let eat = 0;
  if (gKey && !e.repeat) eat = gKey(e);
  if (/^Arrow|^ $|^Enter$/.test(e.key)) e.preventDefault();
  K[e.key] = 1;
  if (!e.repeat && /^(e|E|Enter)$/.test(e.key) && gAct && !eat) gAct();
});
addEventListener('keyup', (e) => (K[e.key] = 0));
addEventListener('pointerup', () => ['ArrowLeft', 'ArrowRight', 'ArrowUp'].forEach((k) => (K[k] = 0)));
/* ---- Taman Berbagi v3: data & generator level tanpa batas (deterministik per level) ---- */
export const GOODS = [
    ['📖', 1],
    ['👕', 2],
    ['🔌', 3],
    ['🍱', 4],
    ['🩹', 7],
    ['🔦', 10],
    ['🧥', 13],
    ['🎧', 16],
  ],
  DON = ['🥤', '🥫', '🍌'],
  isD = (e) => DON.includes(e);
export const TH = [
  ['Perpustakaan Kampus', 220, '📚'],
  ['Asrama Putra & Putri', 270, '🛏️'],
  ['Kantin Tengah', 28, '🍜'],
  ['Laboratorium', 170, '🔬'],
  ['Taman Berbagi', 140, '🌳'],
  ['Gedung Olahraga', 8, '⚽'],
  ['Aula Utama', 330, '🎤'],
  ['Area Parkir', 200, '🚗'],
  ['Atap Gedung', 250, '🌇'],
  ['Gerbang Kampus', 45, '🏫'],
];
export const NM = [
  ['Rani', '👩‍🎓'],
  ['Budi', '👨'],
  ['Sari', '👩'],
  ['Dina', '👩‍🍳'],
  ['Maya', '👧'],
  ['Reza', '🧑'],
  ['Tono', '👨‍🔧'],
  ['Wulan', '👩‍🔬'],
  ['Kiki', '🧒'],
  ['Ayu', '👩‍🎓'],
  ['Bima', '🧑‍🎓'],
  ['Citra', '👩'],
  ['Dewa', '👨'],
  ['Eka', '🧑'],
  ['Fajar', '👦'],
  ['Gita', '👩'],
  ['Hana', '👧'],
  ['Indra', '👨'],
  ['Joko', '👨'],
  ['Lina', '👩'],
];
export const TIERS = [320, 250, 180, 120];
export const INTRO = {
  1: 'Gerak ← → (atau A/D) · Lompat ↑ / W / Spasi · Aksi E atau tombol 🤝 · Jeda P. Tangkap 📖 yang jatuh, dekati Rani, lalu tekan E.',
  2: '📦 Kotak Donasi muncul! Bawa barang donasi langka 🥤 🥫 🍌 yang diminta lalu tekan E: skill karaktermu terbuka (tekan 1, 2, 3 untuk memakainya). Kotak hanya bisa dipakai sekali.',
  3: 'Muncul 🐀 tikus got. Lompati, atau injak dari atas untuk mengalahkannya. Sentuhan samping mengurangi nyawa dan melontarkan satu barang dari tasmu.',
  4: 'Barang yang belum dibutuhkan siapa pun akan ikut jatuh. Klik item di tas untuk menjatuhkannya. Power-up ⏳ 🛡️ tidak memakai slot tas.',
  5: 'BOSS! 👹 Raja Sampah memegang kunci gembok. Injak dia dari atas beberapa kali, dan lompati 🧪 limbah yang ia tembakkan.',
  6: 'Platform kini bergerak, 🐦 gagak terbang berpatroli, dan 🧲 magnet akan menarik semua barang di sekitarmu, termasuk barang donasi.',
  7: '⚠️ Pecahan kaca di lantai tidak bisa diinjak. Lompati, jangan disentuh.',
  8: 'Ada selokan di lantai dasar. Jatuh ke dalamnya mengurangi satu nyawa. Barang di tasmu tetap aman.',
  9: '🪳 Kecoa berlari lebih cepat dan sesekali berbalik arah mendadak.',
  10: 'Boss kedua lebih tangguh. Tas dan nyawa maksimummu naik seiring Level XP.',
};
export const TIPS = [
  'Rencanakan rute: antar barang ke teman yang terdekat dulu supaya tas cepat kosong.',
  'Jangan serakah: tas yang penuh barang tidak terpakai membuatmu tak bisa menangkap barang yang benar-benar dibutuhkan.',
  'Stok barang terbatas dan mengikuti kebutuhan. Kalau satu barang hilang, barang pengganti akan jatuh lagi.',
  'Injak musuh dari atas, mereka kadang menjatuhkan barang yang kamu butuhkan.',
  'Nyawa tinggal sedikit? Tunggu ❤️ jatuh, atau tahan diri dan jangan menyerbu musuh.',
  'Waktu menipis? Cari ⏳. Kalau waktu habis, kamu kehilangan satu nyawa.',
  'Kotak Donasi hanya bisa dipakai sekali. Kumpulkan 🥤 🥫 🍌 yang diminta untuk mendapat power acak yang membantu di level sulit.',
];
export const mk = (a) => () => {
  a |= 0;
  a = (a + 0x6d2b79f5) | 0;
  let t = Math.imul(a ^ (a >>> 15), 1 | a);
  t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t;
  return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
};
export const pf = (x, y, w, mx = 0, my = 0, sp = 1, ph = 0) => ({
  x,
  y,
  w,
  ox: x,
  oy: y,
  mx,
  my,
  sp,
  ph,
  dx: 0,
  mv: !!(mx || my),
});
export function genLevel(lv) {
  const R = mk(lv * 7919 + 13),
    ri = (a, b) => a + Math.floor(R() * (b - a + 1)),
    pick = (a) => a[Math.floor(R() * a.length)],
    shuf = (a) =>
      a
        .map((v) => [R(), v])
        .sort((p, q) => p[0] - q[0])
        .map((p) => p[1]);
  const W = 960,
    stage = ((lv - 1) % 5) + 1,
    boss = stage == 5,
    th = TH[Math.floor((lv - 1) / 5) % TH.length],
    round = Math.floor((lv - 1) / 50);
  const maxT = lv < 3 ? 2 : lv < 10 ? 3 : 4,
    wMin = cl(118 - Math.floor(lv / 2), 96, 118),
    mov = cl((lv - 5) * 0.07, 0, 0.5);
  /* lantai dasar, dengan selokan mulai level 8 */
  const nP = boss || lv < 8 ? 0 : cl(Math.floor((lv - 6) / 4), 1, 3),
    pits = [];
  for (let k = 0; k < nP; k++) {
    const sl = 640 / nP,
      w = ri(64, Math.min(104, 88 + Math.floor(lv / 3)));
    pits.push([cl(190 + sl * (k + 0.5) + ri(-12, 12) - w / 2, 170, W - 190 - w), w]);
  }
  pits.sort((a, b) => a[0] - b[0]);
  let gx = 0;
  const G = [];
  pits.forEach(([x, w]) => {
    G.push(pf(gx, 390, x - gx));
    gx = x + w;
  });
  G.push(pf(gx, 390, W - gx));
  /* rantai platform utama: selalu bisa dijangkau (selisih tingkat maks 1, celah maks 112px) */
  const P = [],
    prim = [];
  let t = 0;
  for (let i = 0; i < 5; i++) {
    if (i > 0) t = cl(t + ri(-1, 1), 0, maxT - 1);
    const w = ri(wMin, wMin + 34);
    let x = cl(192 * i + 96 + ri(-18, 18) - w / 2, 10, W - w - 10);
    if (i > 0) {
      const q = prim[i - 1],
        e = q.x + q.w;
      x = Math.max(x, e + 20);
      x = Math.min(x, e + 112);
      x = Math.min(x, W - w - 10);
    }
    const p = pf(x, TIERS[t], w);
    p.t = t;
    prim.push(p);
    P.push(p);
  }
  const has = (x, w, y) => P.some((p) => p.oy == y && x < p.x + p.w + 12 && x + w > p.x - 12);
  const addSec = (i) => {
    const q = prim[i];
    const ts = q.t + (q.t < maxT - 1 && (q.t == 0 || R() < 0.6) ? 1 : -1);
    if (ts < 0 || ts >= maxT) return false;
    const w = ri(wMin - 8, wMin + 20),
      x = cl(q.x + ri(-30, 30) + (q.w - w) / 2, 10, W - w - 10),
      y = TIERS[ts];
    if (has(x, w, y)) return false;
    const p = pf(x, y, w);
    p.t = ts;
    P.push(p);
    return true;
  };
  for (let i = 0; i < 5; i++) if (R() < 0.5 + lv * 0.012) addSec(i);
  /* platform bergerak */
  P.forEach((p) => {
    if (R() < mov && p.w <= 150) {
      const isP = prim.includes(p);
      if (isP || R() < 0.5) {
        const A = Math.min(ri(30, 60), p.x - 6, W - p.w - 6 - p.x);
        if (A >= 20) {
          p.mx = A;
          p.sp = 0.7 + R() * 0.6;
          p.ph = R() * 6.28;
          p.mv = true;
        }
      } else {
        p.my = 28;
        p.sp = 0.8 + R() * 0.5;
        p.ph = R() * 6.28;
        p.mv = true;
      }
    }
  });
  /* jumlah teman & tempat berpijak yang cukup */
  let nN = cl(1 + Math.floor((lv - 1) / 2), 1, 6);
  const needPads = nN + 2,
    stat = () => [...G, ...P].filter((p) => !p.mv && p.w >= 86);
  let g = 0;
  while (stat().length < needPads && g++ < 24) {
    const m = P.find((p) => p.mv);
    if (m) {
      m.mx = m.my = 0;
      m.mv = false;
    } else addSec(ri(0, 4));
  }
  nN = Math.max(1, Math.min(nN, stat().length - 2));
  /* kebutuhan teman */
  const pool = GOODS.filter((q) => lv >= q[1]).map((q) => q[0]),
    types = shuf(pool).slice(0, cl(1 + Math.floor((lv - 1) / 3), 1, pool.length));
  const names = shuf(NM).slice(0, nN),
    qMax = cl(2 + Math.floor(lv / 5), 2, 4);
  const need = names.map(() => {
    const o = {},
      nt = Math.min(types.length, 1 + (lv >= 4 && R() < 0.5 ? 1 : 0) + (lv >= 12 && R() < 0.4 ? 1 : 0));
    shuf(types)
      .slice(0, nt)
      .forEach((k) => (o[k] = ri(1, qMax)));
    return o;
  });
  const tot = () => need.reduce((a, o) => a + Object.values(o).reduce((x, y) => x + y, 0), 0),
    mt = cl(3 + Math.floor(lv * 1.1), 3, 24);
  g = 0;
  while (tot() > mt && g++ < 200) {
    const o = pick(need),
      k = pick(Object.keys(o));
    if (o[k] > 1) o[k]--;
    else if (Object.keys(o).length > 1) delete o[k];
  }
  while (tot() < 2) {
    const o = need[0],
      k = Object.keys(o)[0];
    o[k]++;
  }
  /* penempatan teman, tong sampah, kotak donasi */
  const hasDon = lv >= 2;
  const byH = stat()
      .map((p) => [p.y + R() * 160, p])
      .sort((a, b) => a[0] - b[0])
      .map((a) => a[1]),
    npcPads = byH.slice(0, nN),
    rest = shuf(byH.slice(nN));
  const at = (p) => p.x + p.w * (0.3 + R() * 0.4),
    N = names.map((nm, i) => ({ n: nm[0], e: nm[1], x: at(npcPads[i]), y: npcPads[i].y, need: need[i] }));
  const B = [],
    used = new Set(npcPads);
  if (hasDon) {
    const p = rest.find((p) => p.y == 390) || rest[0];
    if (p) {
      rest.splice(rest.indexOf(p), 1);
      used.add(p);
      const rq = mk(lv * 104729 + 7),
        dn = cl(1 + Math.floor((lv - 2) / 6), 1, 3),
        dk = [...DON].sort(() => rq() - 0.5).slice(0, Math.min(dn, 1 + (lv >= 10 && rq() < 0.5 ? 1 : 0))),
        dneed = {};
      dk.forEach((k, i) => (dneed[k] = i == 0 ? dn - (dk.length - 1) : 1));
      B.push({ k: 'd', x: at(p), y: p.y, need: dneed, have: {}, st: 0, n: dn, ft: 1200 });
    }
  }
  /* bahaya statis (pecahan kaca) */
  const H = [],
    nH = lv >= 7 ? cl(Math.floor((lv - 4) / 3), 1, 4) : 0,
    fix = [...N, ...B];
  for (let q = 0; q < nH; q++) {
    for (let tries = 0; tries < 30; tries++) {
      const p = pick(stat().filter((p) => p.w >= 100));
      if (!p) break;
      const x = p.x + 16 + R() * (p.w - 32);
      if (p === G[0] && x < 150) continue;
      if (
        fix.some((f) => f.y == p.y && Math.abs(f.x - x) < 58) ||
        H.some((h) => h.pad === p && Math.abs(h.x - x) < 50)
      )
        continue;
      H.push({ x, y: p.y, pad: p });
      break;
    }
  }
  /* musuh */
  const nEw = cl(Math.floor((lv - 1) / 2) + (lv >= 12 ? 1 : 0), 0, 7),
    nE = boss ? Math.floor(nEw / 2) : nEw,
    kinds = ['rat'];
  if (lv >= 6) kinds.push('crow', 'rat');
  if (lv >= 9) kinds.push('roach');
  const E = [];
  for (let q = 0; q < nE; q++) {
    const kd = pick(kinds);
    if (kd == 'crow') {
      const d = R() < 0.5 ? -1 : 1;
      E.push({
        t: 'crow',
        x: ri(100, 860),
        ya: ri(170, 300),
        y: 200,
        vx: d * cl(1.1 + lv * 0.025, 1.1, 2.4),
        ph: R() * 6,
        hw: 15,
        h: 24,
        alive: 1,
        rs: -1,
        sx: 300,
      });
    } else {
      const fr = stat().filter((p) => !used.has(p)),
        p = pick(fr.length ? fr : stat());
      let x = p.x + 14 + R() * Math.max(1, p.w - 28);
      if (p === G[0]) x = Math.min(Math.max(x, 220), p.x + p.w - 14);
      const sp = kd == 'rat' ? cl(0.8 + lv * 0.03, 0.8, 2) : cl(1.7 + lv * 0.04, 1.7, 3.1);
      E.push({
        t: kd,
        x,
        y: p.y,
        pad: p,
        vx: (R() < 0.5 ? -1 : 1) * sp,
        hw: 13,
        h: 26,
        alive: 1,
        rs: -1,
        sx: x,
      });
    }
  }
  if (boss)
    E.push({
      t: 'boss',
      x: 720,
      y: 390,
      hp: 3 + Math.floor(lv / 10),
      mhp: 3 + Math.floor(lv / 10),
      vx: -cl(1.1 + lv * 0.01, 1.1, 2),
      hw: 34,
      h: 64,
      shoot: 2400,
      inv: 0,
      alive: 1,
      rs: -1,
      sx: 720,
    });
  /* waktu & teks */
  const T0 = tot(),
    par = 20 + T0 * 7 + nN * 6 + (boss ? 35 : 0),
    lim = Math.ceil(par * 2.4) + 20;
  const join = (a) =>
    a.length <= 1
      ? a[0]
      : a.length == 2
        ? a.join(' dan ')
        : a.length <= 4
          ? a.slice(0, -1).join(', ') + ', dan ' + a[a.length - 1]
          : a.length + ' teman';
  const nm = th[0] + (round ? ' · Putaran ' + (round + 1) : '');
  const story = `${join(names.map((q) => q[0]))} terkunci di ${th[0]} dan membutuhkan ${T0} barang.${boss ? ' Raja Sampah menjaga gembok mereka!' : ''}`;
  return {
    lv,
    n: nm,
    th,
    stage,
    boss,
    P: [...G, ...P],
    N,
    B,
    H,
    E,
    par,
    lim,
    sp: lv >= 4 ? pool : types,
    pI: cl(1150 + lv * 10, 1150, 1700),
    s: story,
    tip: INTRO[lv] || TIPS[lv % TIPS.length],
    don: hasDon,
    T0,
  };
}
export const CH = [
  {
    id: 'raven',
    n: 'Raven',
    t: 'The Brave Swordsman',
    g: 'm',
    hp: 0,
    spd: 1,
    bag: 0,
    atk: 2,
    per: 'Brave, confident, protective.',
    his: 'Sejak kecil, Raven bermimpi menjadi pelindung bagi orang-orang di desanya. Ketika kekuatan misterius mengancam tempat tinggalnya, ia berpetualang dengan keberanian dan pedangnya untuk melindungi mereka yang membutuhkan pertolongan.',
    col: { hair: '#2A1D14', hs: 's', top: '#26262C', bot: '#2B2B33', back: 'cape', cape: '#C0392B' },
    sk: [
      {
        n: 'Slash Strike',
        d: 'Menyerang musuh dengan tebasan kuat.',
        k: 'aoe',
        v: 110,
        f: 1,
        cd: 8000,
        i: '⚔️',
      },
      { n: 'Dash Attack', d: 'Bergerak cepat sambil menyerang.', k: 'dash', v: 1, cd: 7000, i: '💨' },
      {
        n: "Warrior's Resolve",
        d: 'Meningkatkan ATK sementara (menyentuh musuh = mengalahkannya).',
        k: 'rage',
        v: 0,
        cd: 28000,
        i: '🔥',
      },
    ],
  },
  {
    id: 'luna',
    n: 'Luna',
    t: 'The Kind Helper',
    g: 'f',
    hp: 0,
    spd: 1,
    bag: 1,
    atk: 1,
    per: 'Kind, helpful, optimistic.',
    his: 'Luna percaya tidak seorang pun pantas kehilangan kebebasannya. Ia menjelajahi berbagai tempat untuk mengumpulkan dan memberikan benda penting kepada orang yang terjebak. Baginya, sebuah kunci kecil bisa menjadi awal kebebasan seseorang.',
    col: {
      hair: '#5A2E1B',
      hs: 's',
      top: '#F2B84B',
      bot: '#6B4A3A',
      back: 'pack',
      pk: '#C0392B',
      hat: 'pin',
    },
    sk: [
      {
        n: 'Helping Hand',
        d: 'Memberikan item yang dibutuhkan ke sekitarmu.',
        k: 'give',
        v: 1,
        cd: 12000,
        i: '🤝',
      },
      { n: 'Healing Gift', d: 'Memulihkan 1 nyawa.', k: 'heal', v: 1, cd: 35000, i: '💛' },
      { n: 'Safe Haven', d: 'Memberikan perisai pelindung.', k: 'shield', v: 1, cd: 30000, i: '🛡️' },
    ],
  },
  {
    id: 'sylphia',
    n: 'Sylphia',
    t: 'The Arcane Witch',
    g: 'f',
    hp: 0,
    spd: 0.95,
    bag: 0,
    atk: 1,
    per: 'Intelligent, mysterious, curious.',
    his: 'Sylphia penyihir muda yang mempelajari rahasia sihir kuno. Mengetahui ada kekuatan gelap yang mengurung banyak orang, ia mencari mantra dan artefak untuk melawannya. Terlihat misterius dan pendiam, tetapi ia sangat peduli pada orang lain.',
    col: {
      hair: '#3B1F5C',
      hs: 'l',
      top: '#4B2A7A',
      bot: '#3A2260',
      back: 'cape',
      cape: '#2E1A52',
      hat: 'witch',
      hatc: '#3A2260',
      skirt: 1,
      sk2: '#5B3A94',
    },
    sk: [
      {
        n: 'Arcane Bolt',
        d: 'Menembakkan bola sihir ke musuh terdekat di depan.',
        k: 'bolt',
        v: 1,
        cd: 6000,
        i: '🔮',
      },
      { n: 'Mana Barrier', d: 'Membuat perisai magis.', k: 'shield', v: 1, cd: 28000, i: '✨' },
      {
        n: 'Meteor Fall',
        d: 'Menyerang area luas dengan meteor.',
        k: 'aoe',
        v: 230,
        f: 0,
        cd: 16000,
        i: '☄️',
      },
    ],
  },
  {
    id: 'darius',
    n: 'Darius',
    t: 'The Mighty Warrior',
    g: 'm',
    hp: 1,
    spd: 0.92,
    bag: 0,
    atk: 2,
    big: 1,
    per: 'Strong, loyal, determined.',
    his: 'Darius petarung tangguh yang menghabiskan hidupnya melatih kekuatan dan ketahanan. Dahulu ia gagal melindungi orang yang dipercayainya, dan berjanji tidak akan membiarkannya terulang. Kini kekuatannya melindungi mereka yang tidak mampu melawan.',
    col: { hair: '#1E1E24', hs: 's', top: '#2A2A2E', bot: '#4A3A2A', fur: 1 },
    sk: [
      {
        n: 'Power Strike',
        d: 'Menghantam tanah dengan kekuatan besar.',
        k: 'aoe',
        v: 100,
        f: 0,
        cd: 8000,
        i: '👊',
      },
      {
        n: 'Defensive Stance',
        d: 'Mengurangi damage: perisai pelindung.',
        k: 'shield',
        v: 1,
        cd: 26000,
        i: '🛡️',
      },
      { n: 'Berserker Rage', d: 'Meningkatkan ATK & DEF sementara.', k: 'rage', v: 1, cd: 30000, i: '🔥' },
    ],
  },
  {
    id: 'elise',
    n: 'Elise',
    t: 'The Adventurer',
    g: 'f',
    hp: 0,
    spd: 1.1,
    bag: 1,
    atk: 1,
    per: 'Curious, cheerful, resourceful.',
    his: 'Elise penjelajah yang tertarik pada tempat misterius dan benda langka. Dalam perjalanannya ia menemukan banyak petunjuk tentang asal kekuatan yang mengancam dunia. Ia percaya setiap teka-teki pasti punya jawaban.',
    col: {
      hair: '#C9CFE8',
      hs: 'l',
      top: '#F4F1F7',
      bot: '#243C7A',
      back: 'pack',
      pk: '#8A5A32',
      hat: 'beret',
      hatc: '#243C7A',
      skirt: 1,
      sk2: '#243C7A',
    },
    sk: [
      {
        n: 'Crystal Shot',
        d: 'Menembakkan kristal energi ke musuh di depan.',
        k: 'bolt',
        v: 1,
        cd: 6000,
        i: '💎',
      },
      { n: 'Quick Step', d: 'Bergerak cepat ke arah hadap.', k: 'dash', v: 0, cd: 5000, i: '👣' },
      { n: 'Treasure Finder', d: 'Menemukan 2 item yang dibutuhkan.', k: 'give', v: 2, cd: 18000, i: '🧭' },
    ],
  },
  {
    id: 'cael',
    n: 'Cael',
    t: 'The Forest Archer',
    g: 'm',
    hp: 0,
    spd: 1.05,
    bag: 0,
    atk: 1,
    per: 'Calm, observant, independent.',
    his: 'Cael tumbuh di tengah hutan dan belajar memahami alam sejak kecil. Ia pemanah luar biasa dan peka menemukan jalan tersembunyi. Mengetahui banyak orang butuh bantuan, ia meninggalkan hutan untuk menjadi penjaga dan penunjuk jalan.',
    col: { hair: '#3A2E22', hs: 's', top: '#5B7F3A', bot: '#6B5A44', back: 'quiver', cape: '#3E5A28' },
    sk: [
      { n: 'Arrow Shot', d: 'Menembakkan anak panah ke musuh di depan.', k: 'bolt', v: 1, cd: 5000, i: '🏹' },
      {
        n: 'Multi Arrow',
        d: 'Menembakkan beberapa panah sekaligus (3 musuh).',
        k: 'bolt',
        v: 3,
        cd: 11000,
        i: '🎯',
      },
      { n: "Nature's Wind", d: 'Meningkatkan kecepatan gerak.', k: 'speed', v: 1, cd: 24000, i: '🍃' },
    ],
  },
];
export function game() {
  const s = $('#game'),
    cv = $('#gc'),
    c = cv.getContext('2d'),
    W = 960,
    H = 420,
    gov = $('#gov'),
    hint = $('#ghint');
  cv.width = W;
  cv.height = H;
  const sv = { u: 1, s: {}, xp: 0, ch: 'raven', un: {} };
  try {
    Object.assign(sv, JSON.parse(localStorage.getItem('dsg2') || '{}'));
  } catch (e) {}
  const save = () => {
    try {
      localStorage.setItem('dsg2', JSON.stringify(sv));
    } catch (e) {}
  };
  const cid = () => {
    const i = CH.findIndex((c) => c.id == sv.ch);
    return i < 0 ? (sv.ch == 'f' ? 1 : 0) : i;
  };
  const xl = () => 1 + Math.floor(sv.xp / 100),
    capF = () => 4 + CH[cid()].bag + [3, 6, 10, 15].filter((v) => xl() >= v).length,
    lifeF = () => 3 + CH[cid()].hp + [5, 12].filter((v) => xl() >= v).length;
  const PUS = ['❤️', '⏳', '🛡️', '🧲', '👟'],
    isP = (e) => PUS.includes(e);
  const pl = { x: 40, y: 340, w: 26, h: 40, vx: 0, vy: 0, g: 0, f: 1, on: null };
  let L,
    lvI = 0,
    plats = [],
    NP = [],
    BN = [],
    HZ = [],
    EN = [],
    PJ = [],
    it = [],
    bag = [],
    T = 0,
    lim = 0,
    run = false,
    spT = 0,
    last = 0,
    hS = '',
    hT = 0,
    fin = 0,
    fullT = 0,
    freed = 0,
    lives = 3,
    inv = 0,
    coy = 0,
    safe = null,
    hits = 0,
    page = 0,
    paused = 0,
    cd = [0, 0, 0],
    buf = { sh: 0, sp: 0, mg: 0, at: 0 };
  const sp = (x, y) => {
    const b = cv.getBoundingClientRect();
    return [b.left + (x * b.width) / W, b.top + (y * b.height) / H];
  };
  const msg = (t) => {
    hS = t;
    hT = 3400;
  };
  const star = (n) => '★'.repeat(n) + '☆'.repeat(3 - n);
  const mmss = (n) => {
    n = Math.max(0, Math.ceil(n));
    return Math.floor(n / 60) + ':' + String(n % 60).padStart(2, '0');
  };
  const near = (o, r = 70) => Math.abs(o.x - pl.x - 13) < r && Math.abs(o.y - pl.y - pl.h) < 50;
  const done = (n) => Object.keys(n.need).every((k) => (n.have[k] || 0) >= n.need[k]);
  const miss = (n) => Object.entries(n.need).filter(([k, v]) => (n.have[k] || 0) < v);
  const bossAlive = () => EN.some((e) => e.t == 'boss' && e.alive);
  function outs() {
    const o = {};
    NP.forEach((n) => {
      if (n.st < 2)
        for (const k in n.need) {
          const m = n.need[k] - (n.have[k] || 0);
          if (m > 0) o[k] = (o[k] || 0) + m;
        }
    });
    return o;
  }
  function dOuts() {
    const b = BN.find((b) => b.k == 'd' && !b.st),
      o = {};
    if (b)
      for (const k in b.need) {
        const m = b.need[k] - (b.have[k] || 0);
        if (m > 0) o[k] = m;
      }
    return o;
  }
  function donReward() {
    const ch = CH[cid()],
      n = sv.un[ch.id] || 0;
    if (n < 3) {
      sv.un[ch.id] = n + 1;
      save();
      skR();
      charR();
      const k = ch.sk[n];
      return `skill ${k.i} ${k.n} (tekan ${n + 1})`;
    }
    const p = PUS.filter((e, i) => i > 0 || lives < lifeF()),
      e = p[Math.floor(Math.random() * p.length)];
    usePU(e);
    return 'power ' + e + ' (semua skill sudah terbuka)';
  }
  function dnLi() {
    const b = BN.find((b) => b.k == 'd');
    if (!b) return '';
    const tot = b.n,
      got = b.st ? tot : Object.keys(b.need).reduce((a, k) => a + Math.min(b.have[k] || 0, b.need[k]), 0);
    return `<li class="dn ${b.st ? 'ok' : ''}"><span><b>📦 Kotak Donasi · 🎁 Buka skill</b><em>${Object.entries(
      b.need,
    )
      .map(([k, v]) => {
        const h = b.st ? v : b.have[k] || 0;
        return `<span class="${h >= v ? 'ok' : ''}">${k} ${h}/${v}${h >= v ? ' ✓' : ''}</span>`;
      })
      .join(
        '',
      )}</em></span><b>${b.st ? '✅ Sudah dipakai' : 'Sekali pakai'}</b><i style="width:${(got / tot) * 100}%"></i></li>`;
  }
  function killE(e, dmg) {
    if (!e.alive) return;
    if (e.t == 'boss') {
      if (e.inv > 0) return;
      e.hp -= dmg;
      e.inv = 1400;
      burst(...sp(e.x, e.y - 40), 24);
      if (e.hp <= 0) {
        e.alive = 0;
        gain(60);
        msg('👹 Raja Sampah kalah! Bebaskan temanmu');
        hud();
      } else msg(`Kena! Boss tersisa ${e.hp} nyawa`);
      return;
    }
    e.alive = 0;
    gain(8);
    burst(...sp(e.x, e.y - 12), 18);
    blip(660, 0.12, 'square', 0.05);
  }
  function foes(r, front, n) {
    return EN.filter(
      (e) =>
        e.alive &&
        Math.abs(e.x - pl.x - 13) < r &&
        Math.abs(e.y - pl.y - 20) < 120 &&
        (!front || (e.x - pl.x - 13) * pl.f >= -10),
    )
      .sort((a, b) => Math.abs(a.x - pl.x) - Math.abs(b.x - pl.x))
      .slice(0, n || 9);
  }
  function cast(i) {
    if (!run || fin > 0) return;
    const ch = CH[cid()],
      k = ch.sk[i];
    if (!k) return;
    if ((sv.un[ch.id] || 0) <= i) {
      msg('🔒 ' + k.n + ' terkunci. Penuhi Kotak Donasi untuk membukanya');
      return;
    }
    if (cd[i] > 0) {
      msg(`${k.n} cooldown ${Math.ceil(cd[i] / 1000)}s`);
      return;
    }
    const at = ch.atk,
      v = k.v;
    let ok = 1;
    if (k.k == 'aoe') {
      foes(v, k.f).forEach((e) => killE(e, at));
      burst(...sp(pl.x + 13, pl.y + 20), 26);
    } else if (k.k == 'bolt') {
      const l = foes(380, 1, v);
      if (!l.length) {
        msg('Tidak ada musuh di depan');
        ok = 0;
      } else l.forEach((e) => killE(e, at));
    } else if (k.k == 'dash') {
      pl.vx = pl.f * 15;
      inv = Math.max(inv, 800);
      if (v) foes(130, 1).forEach((e) => killE(e, at));
      burst(...sp(pl.x + 13, pl.y + 30), 14);
    } else if (k.k == 'shield') buf.sh = 20000;
    else if (k.k == 'speed') buf.sp = 10000;
    else if (k.k == 'rage') {
      buf.at = 8000;
      if (v) buf.sh = 20000;
    } else if (k.k == 'heal') {
      if (lives < lifeF()) {
        lives++;
        lifeR();
      } else gain(10);
    } else if (k.k == 'give') {
      const pool = [...Object.keys(outs()), ...Object.keys(dOuts())];
      if (!pool.length) gain(10);
      else
        for (let n = 0; n < v; n++)
          dropIt(pl.x + 13 + pl.f * 30 + n * 14, pl.y - 20, pool[Math.floor(Math.random() * pool.length)]);
    }
    if (!ok) return;
    cd[i] = k.cd;
    blip(740, 0.15, 'triangle', 0.06);
    msg(`${k.i} ${k.n}!`);
  }
  function skR() {
    const ch = CH[cid()],
      n = sv.un[ch.id] || 0;
    $('#gsk').innerHTML = ch.sk
      .map(
        (k, i) =>
          `<button class="dsb ${i < n ? '' : 'lk'}" data-s="${i}"><b>${i + 1}</b>${i < n ? k.i : '🔒'}<span>${k.n}</span>${cd[i] > 0 ? `<em>${Math.ceil(cd[i] / 1000)}s</em>` : ''}</button>`,
      )
      .join('');
  }
  function hero(c, ch, f, t, w) {
    const p = ch.col,
      sw = w ? Math.sin(t / 70) * 3 : 0,
      fm = ch.g == 'f',
      bw = ch.big ? 1.14 : 1;
    c.save();
    if (f < 0) c.scale(-1, 1);
    if (p.back == 'cape') {
      c.fillStyle = p.cape;
      c.beginPath();
      c.moveTo(-6, -29);
      c.lineTo(-18, -5);
      c.lineTo(-5, -8);
      c.fill();
    } else if (p.back == 'pack') {
      c.fillStyle = p.pk;
      c.beginPath();
      c.roundRect(-16, -27, 7, 16, 3);
      c.fill();
    } else if (p.back == 'quiver') {
      c.fillStyle = '#6B4A2B';
      c.fillRect(-15, -34, 5, 20);
      c.fillStyle = '#E8DCC0';
      for (let i = 0; i < 3; i++) c.fillRect(-14 + i * 1.7, -38, 1.2, 5);
      c.fillStyle = p.cape;
      c.beginPath();
      c.moveTo(-6, -29);
      c.lineTo(-13, -4);
      c.lineTo(-4, -8);
      c.fill();
    }
    if (p.hs == 'l') {
      c.fillStyle = p.hair;
      c.beginPath();
      c.roundRect(-11, -41, 19, fm ? 27 : 22, 8);
      c.fill();
    }
    c.fillStyle = p.bot;
    c.fillRect(-6 + sw, -9, 5, 9);
    c.fillRect(2 - sw, -9, 5, 9);
    c.fillStyle = p.top;
    c.beginPath();
    c.roundRect(-9 * bw, -29, 18 * bw, 21, 5);
    c.fill();
    if (p.skirt) {
      c.fillStyle = p.sk2;
      c.beginPath();
      c.moveTo(-8, -16);
      c.lineTo(8, -16);
      c.lineTo(12, -6);
      c.lineTo(-12, -6);
      c.closePath();
      c.fill();
    }
    if (p.fur) {
      c.fillStyle = '#E4DCCB';
      c.beginPath();
      c.roundRect(-11, -30, 22, 6, 3);
      c.fill();
    }
    c.fillStyle = '#F2D2B6';
    c.beginPath();
    c.arc(0, -33, 8, 0, 6.283);
    c.fill();
    c.fillStyle = p.hair;
    c.beginPath();
    c.arc(0, -34, 8.8, Math.PI, 0);
    c.fill();
    if (p.hs == 's') c.fillRect(-8.8, -34, 3, 5);
    if (p.hat == 'witch') {
      c.fillStyle = p.hatc;
      c.beginPath();
      c.ellipse(0, -39, 13, 3.5, 0, 0, 6.283);
      c.fill();
      c.beginPath();
      c.moveTo(-7, -39);
      c.lineTo(1, -56);
      c.lineTo(8, -39);
      c.fill();
      c.fillStyle = '#F2B84B';
      c.fillRect(-7, -42, 15, 2.5);
    } else if (p.hat == 'beret') {
      c.fillStyle = p.hatc;
      c.beginPath();
      c.ellipse(1, -41, 10, 4, -0.15, 0, 6.283);
      c.fill();
    } else if (p.hat == 'pin') {
      c.fillStyle = '#E54D37';
      c.beginPath();
      c.arc(-6, -39, 3, 0, 6.283);
      c.fill();
    }
    c.fillStyle = '#1E3127';
    c.fillRect(2.5, -34, 3, 3.2);
    c.restore();
  }
  function charR() {
    const cur = cid(),
      ch = CH[cur];
    $('#gcg').innerHTML = CH.map(
      (q, i) =>
        `<button class="dcc ${i == cur ? 'on' : ''}" data-i="${i}"><img src="${PORT[q.id]}" alt="${q.n}" width="115" height="115"><canvas width="56" height="66"></canvas><b>${q.n}</b><small>${q.t}</small></button>`,
    ).join('');
    s.querySelectorAll('.dcc canvas').forEach((k, i) => {
      const x = k.getContext('2d');
      x.translate(28, 62);
      hero(x, CH[i], 1, 0, 0);
    });
    const n = sv.un[ch.id] || 0,
      bar = (l, v, tx) =>
        `<div class="dbr"><span>${l}</span><div><i style="width:${Math.min(1, v) * 100}%"></i></div><b>${tx}</b></div>`;
    $('#gcd').innerHTML =
      `<img src="${PORT[ch.id]}" alt="${ch.n}" width="150" height="150"><div><h3>${ch.n} <small>${ch.t}</small></h3><p>${ch.his}</p><p><b>Kepribadian:</b> ${ch.per}</p>${bar('Nyawa', (3 + ch.hp) / 5, 3 + ch.hp)}${bar('Kecepatan', ch.spd / 1.2, Math.round(ch.spd * 100) + '%')}${bar('Tas', (4 + ch.bag) / 6, 4 + ch.bag)}${bar('Serangan', ch.atk / 2, ch.atk)}<ul class="dsl">${ch.sk.map((k, i) => `<li class="${i < n ? '' : 'lk'}"><b>${i < n ? k.i : '🔒'} ${k.n}</b><span>${k.d} · CD ${k.cd / 1000}s · tombol ${i + 1}</span><em>${i < n ? 'Terbuka' : 'Donasi ke-' + (i + 1)}</em></li>`).join('')}</ul></div>`;
  }
  function bst() {
    const o = outs(),
      seen = {};
    let dn = 0,
      su = 0,
      nd = 0;
    bag.forEach((e) => {
      if (isD(e)) dn++;
      else {
        seen[e] = (seen[e] || 0) + 1;
        if (seen[e] > (o[e] || 0)) su++;
        else nd++;
      }
    });
    return { dn, su, nd };
  }
  function fullMsg() {
    const { dn, su, nd } = bst();
    return (
      'Tas penuh! ' +
      (dn ? `${dn} barang donasi: antar ke 📦 Kotak Donasi. ` : '') +
      (su ? `${su} barang belum dibutuhkan: klik item untuk menjatuhkan. ` : '') +
      (nd ? `${nd} barang siap diantar ke teman.` : '')
    );
  }
  function ov(html, label, fn) {
    gov.innerHTML =
      html +
      `<button class="btn bb" id="gbtn">${label} <small style="opacity:.8;font-weight:600">↵ Enter</small></button>`;
    gov.hidden = false;
    $('#gbtn').onclick = () => {
      gov.hidden = true;
      fn ? fn() : (run = true);
    };
  }
  function gain(n) {
    const a = capF(),
      b = lifeF();
    if (n < 0) sv.xp = Math.max(Math.floor(sv.xp / 100) * 100, sv.xp + n);
    else sv.xp += n;
    save();
    if (capF() > a) {
      msg(`Level XP ${xl()}! Tasmu naik jadi ${capF()} slot 🎒`);
      bagR();
    }
    if (lifeF() > b) {
      lives = Math.min(lifeF(), lives + 1);
      msg(`Level XP ${xl()}! Nyawa maksimum jadi ${lifeF()} ❤️`);
      lifeR();
    }
    xpR();
  }
  function xpR() {
    $('#glv').textContent = xl();
    $('#gxp').style.width = (sv.xp % 100) + '%';
    $('#glm').textContent = lifeF();
  }
  function lifeR() {
    $('#glf').innerHTML = Array.from({ length: lifeF() }, (_, i) => (i < lives ? '❤️' : '🖤')).join('');
  }
  function lvR() {
    const a = page * 8;
    let h = `<button class="dlvb" data-pg="-1" ${page < 1 ? 'disabled' : ''}>‹</button>`;
    for (let i = a; i < a + 8; i++) {
      const lk = i >= sv.u;
      h += `<button class="dlvb ${i == lvI ? 'on' : ''}" data-i="${i}" ${lk ? 'disabled' : ''}>${i + 1} ${lk ? '🔒' : star(sv.s[i] || 0)}</button>`;
    }
    h += `<button class="dlvb" data-pg="1" ${a + 8 >= sv.u ? 'disabled' : ''}>›</button><button class="dlvb" data-pg="cur">▶ Level ${sv.u}</button>`;
    $('.dlvs', s).innerHTML = h;
  }
  function hud() {
    $('.dq', s).innerHTML =
      NP.map((n) => {
        const tot = Object.values(n.need).reduce((a, b) => a + b, 0),
          got =
            n.st == 2
              ? tot
              : Object.keys(n.need).reduce((a, k) => a + Math.min(n.have[k] || 0, n.need[k]), 0);
        return `<li class="${n.st == 2 ? 'ok' : n.st == 1 ? 'rd' : ''}"><span><b>${n.e} ${n.n}</b><em>${Object.entries(
          n.need,
        )
          .map(([k, v]) => {
            const h = n.have[k] || 0;
            return `<span class="${h >= v ? 'ok' : ''}">${k} ${h}/${v}${h >= v ? ' ✓' : ''}</span>`;
          })
          .join(
            '',
          )}</em></span><b>${n.st == 1 && bossAlive() ? '👹 Dijaga bos' : ['🔒 Terkunci', '✅ Siap dibebaskan', '🎉 Bebas'][n.st]}</b><i style="width:${(got / tot) * 100}%"></i></li>`;
      }).join('') + dnLi();
    $('#glt').textContent = `Level ${lvI + 1} · Tahap ${L.stage}/5${L.boss ? ' · BOSS' : ''}`;
    $('#gln').textContent = L.n;
    $('#gtt').textContent = freed + '/' + NP.length;
    xpR();
    lvR();
  }
  function bagR() {
    $('#gbl').textContent = `Tas ${bag.length}/${capF()}`;
    $('.dchips', s).innerHTML = Array.from(
      { length: capF() },
      (_, i) =>
        `<div class="dchip ${bag[i] ? 'f' : ''}" data-i="${i}" title="${bag[i] ? 'Klik untuk menjatuhkan' : ''}">${bag[i] || ''}</div>`,
    ).join('');
  }
  function load(i) {
    lvI = i;
    L = genLevel(i + 1);
    plats = L.P;
    NP = L.N.map((n) => ({ ...n, have: {}, st: 0 }));
    BN = L.B;
    HZ = L.H;
    EN = L.E;
    PJ = [];
    it = [];
    bag = [];
    T = 0;
    lim = L.lim;
    spT = 600;
    run = false;
    paused = 0;
    fin = 0;
    freed = 0;
    hT = 0;
    lives = lifeF();
    inv = 2000;
    hits = 0;
    coy = 0;
    safe = null;
    buf = { sh: 0, sp: 0, mg: 0, at: 0 };
    cd = [0, 0, 0];
    Object.assign(pl, { x: 40, y: 340, vx: 0, vy: 0, g: 0, on: null });
    page = Math.floor(i / 8);
    hud();
    bagR();
    lifeR();
    skR();
    ov(
      `<span class="dsk">Level ${i + 1} · Tahap ${L.stage}/5${L.boss ? ' · BOSS' : ''}</span><h3>${L.n}</h3><p>${L.s}</p><p class="dtip">${L.tip}</p><p class="dtip">⏱ Batas ${mmss(L.lim)} · ❤️ ${lives} nyawa · 🎒 Tas ${capF()} slot</p>`,
      'Mulai',
    );
  }
  function complete() {
    run = false;
    const t = T / 1000,
      st0 = t <= L.par ? 3 : t <= L.par * 1.6 ? 2 : 1,
      st = Math.max(1, st0 - (hits >= 5 ? 1 : 0)),
      xp = 30 + st * 10 + Math.min(40, (lvI + 1) * 2);
    sv.s[lvI] = Math.max(sv.s[lvI] || 0, st);
    sv.u = Math.max(sv.u, lvI + 2);
    gain(xp);
    hud();
    blip(988, 0.5, 'triangle', 0.07);
    ov(
      `<span class="dsk">Level ${lvI + 1} selesai</span><h3>Mereka bebas! 🎉</h3><div class="dstars">${star(st)}</div><p>Waktu ${mmss(t)} (target ${mmss(L.par)}) · Nyawa sisa ${lives} · +${xp} XP</p><p class="dtip">${hits >= 5 ? 'Terlalu sering terkena serangan: −1 bintang. ' : ''}${st == 3 ? 'Sempurna!' : 'Coba lagi untuk 3 bintang.'}</p>`,
      `Lanjut ke Level ${lvI + 2}`,
      () => load(lvI + 1),
    );
  }
  function over(r) {
    run = false;
    fin = 0;
    blip(120, 0.6, 'sawtooth', 0.07);
    ov(
      `<span class="dsk">Nyawa habis</span><h3>Misi gagal 💔</h3><p>${r}</p><p class="dtip">Level diulang dengan nyawa penuh. Barang di tasmu tidak dibawa.</p>`,
      'Coba lagi',
      () => load(lvI),
    );
  }
  function respawn() {
    const p = safe || plats[0];
    pl.x = p.x + p.w / 2 - 13;
    pl.y = p.y - pl.h - 2;
    pl.vx = pl.vy = 0;
    pl.on = null;
    pl.g = 0;
  }
  function loseLife(r) {
    lives--;
    hits++;
    lifeR();
    blip(150, 0.4, 'sawtooth', 0.07);
    if (lives <= 0) {
      over(r + ' Nyawa habis.');
      return;
    }
    msg(r + ' −1 nyawa');
    respawn();
    inv = 2200;
  }
  function hurt(dir) {
    if (inv > 0 || !run || fin > 0) return;
    if (buf.sh > 0) {
      buf.sh = 0;
      inv = 1100;
      burst(...sp(pl.x + 13, pl.y + 10), 22);
      blip(520, 0.2, 'triangle', 0.06);
      msg('🛡️ Perisai menahan serangan!');
      return;
    }
    lives--;
    hits++;
    inv = 1900;
    pl.vx = (dir || 1) * 6;
    pl.vy = -7;
    pl.g = 0;
    pl.on = null;
    burst(...sp(pl.x + 13, pl.y + 20), 26);
    blip(160, 0.35, 'sawtooth', 0.07);
    if (bag.length) {
      const i = Math.floor(Math.random() * bag.length),
        e = bag.splice(i, 1)[0];
      it.push({
        x: pl.x + 13,
        y: pl.y,
        vy: -6,
        vx: Math.random() < 0.5 ? -2 : 2,
        e,
        b: 0,
        r: 15,
        age: 0,
        cool: 1500,
        keep: 0,
      });
      msg(`Aduh! ${e} terpental dari tasmu`);
      bagR();
    } else msg('Aduh! Nyawa berkurang');
    lifeR();
    if (lives <= 0) over('Kamu terkena serangan terakhir.');
  }
  function usePU(e) {
    if (e == '❤️') {
      if (lives < lifeF()) {
        lives++;
        lifeR();
        msg('❤️ +1 nyawa');
      } else {
        gain(10);
        msg('❤️ Nyawa sudah penuh, jadi +10 XP');
      }
    } else if (e == '⏳') {
      lim += 15;
      msg('⏳ +15 detik');
    } else if (e == '🛡️') {
      buf.sh = 20000;
      msg('🛡️ Perisai aktif: menahan 1 serangan');
    } else if (e == '🧲') {
      buf.mg = 12000;
      msg('🧲 Magnet barang aktif 12 detik');
    } else if (e == '👟') {
      buf.sp = 10000;
      msg('👟 Lari kilat 10 detik');
    }
  }
  function pickItem() {
    const lv = lvI + 1,
      nd = outs(),
      sup = (k) => bag.filter((e) => e == k).length + it.filter((o) => o.e == k).length;
    const def = Object.keys(nd).filter((k) => nd[k] - sup(k) > 0),
      r = Math.random(),
      pu = [];
    if (lv >= 3) pu.push('👟');
    if (lv >= 4) pu.push('⏳', '🛡️');
    if (lv >= 6) pu.push('🧲');
    if (lv >= 2 && lives < lifeF() && r < 0.04 && !it.some((x) => x.e == '❤️')) return '❤️';
    if (pu.length && r < 0.11) {
      let p = pu[Math.floor(Math.random() * pu.length)];
      if (pu.includes('⏳') && lim - T / 1000 < 30 && Math.random() < 0.6) p = '⏳';
      return p;
    }
    const dd = dOuts(),
      dk = Object.keys(dd).filter((k) => dd[k] - sup(k) > 0);
    if (dk.length && r >= 0.11 && r < 0.2) return dk[Math.floor(Math.random() * dk.length)];
    if (def.length && Math.random() < Math.max(0.5, 0.78 - lv * 0.005)) {
      const wl = [];
      def.forEach((k) => {
        for (let q = 0; q < nd[k] - sup(k); q++) wl.push(k);
      });
      return wl[Math.floor(Math.random() * wl.length)];
    }
    const dec = L.sp.filter((k) => sup(k) < (nd[k] ? nd[k] + 1 : 2));
    return dec.length ? dec[Math.floor(Math.random() * dec.length)] : null;
  }
  function spawn() {
    if (it.filter((o) => !o.keep).length >= 9) return;
    const e = pickItem();
    if (!e) return;
    let x = 0;
    for (let i = 0; i < 8; i++) {
      x = 40 + Math.random() * 880;
      if (plats.some((p) => p.oy == 390 && x > p.x && x < p.x + p.w)) break;
    }
    it.push({ x, y: -20, vy: 0, vx: 0, e, b: Math.random() * 6, r: 15, age: 0, cool: 0, keep: 0 });
  }
  function dropIt(x, y, e) {
    it.push({ x, y, vy: -5, vx: Math.random() * 4 - 2, e, b: 0, r: 15, age: 0, cool: 300, keep: 0 });
  }
  function stomp(e) {
    pl.vy = -9.5;
    pl.g = 0;
    inv = Math.max(inv, 500);
    if (e.t == 'boss') {
      if (e.inv > 0) {
        blip(300, 0.08, 'square', 0.04);
        return;
      }
      e.hp--;
      e.inv = 1400;
      e.vx *= 1.15;
      burst(...sp(e.x, e.y - 40), 30);
      blip(200, 0.3, 'sawtooth', 0.07);
      if (e.hp <= 0) {
        e.alive = 0;
        gain(60);
        msg('👹 Raja Sampah kalah! Gembok terlepas, bebaskan temanmu');
        hud();
        for (let q = 0; q < 3; q++) {
          const d = pickItem();
          if (d) dropIt(e.x + q * 30 - 30, e.y - 60, d);
        }
      } else msg(`Kena! Raja Sampah tersisa ${e.hp} nyawa`);
      return;
    }
    e.alive = 0;
    e.rs = lvI + 1 >= 10 ? 16000 : -1;
    gain(8);
    burst(...sp(e.x, e.y - 12), 18);
    blip(660, 0.12, 'square', 0.05);
    if (Math.random() < 0.35) {
      const d = pickItem();
      if (d) dropIt(e.x, e.y - 20, d);
    }
  }
  function act() {
    if (!run) return;
    const n = NP.find((n) => n.st < 2 && near(n));
    if (n) {
      if (n.st == 1) {
        if (bossAlive()) {
          msg('Kalahkan 👹 Raja Sampah dulu, dia memegang kunci gembok');
          return;
        }
        n.st = 2;
        freed++;
        gain(25);
        burst(...sp(n.x, n.y - 30), 34);
        blip(880, 0.3, 'triangle', 0.07);
        msg(`${n.n} bebas! +25 XP`);
        hud();
        if (NP.every((n) => n.st == 2)) fin = 1100;
        return;
      }
      let g = 0;
      for (const [k, v] of miss(n)) {
        let m = v - (n.have[k] || 0);
        while (m > 0 && bag.includes(k)) {
          bag.splice(bag.indexOf(k), 1);
          n.have[k] = (n.have[k] || 0) + 1;
          m--;
          g++;
        }
      }
      if (g) {
        burst(...sp(n.x, n.y - 50), 16);
        blip(700, 0.15, 'triangle', 0.06);
        if (done(n)) {
          n.st = 1;
          msg(
            bossAlive()
              ? `Kebutuhan ${n.n} lengkap, tapi gembok dijaga bos`
              : `Kebutuhan ${n.n} lengkap! Tekan E lagi untuk membebaskan`,
          );
          blip(990, 0.3, 'triangle', 0.07);
        }
        bagR();
        hud();
      } else
        msg(
          `${n.n} butuh ${miss(n)
            .map(([k, v]) => k + '×' + (v - (n.have[k] || 0)))
            .join(' ')}`,
        );
      return;
    }
    const b = BN.find((b) => !b.st && near(b, 60));
    if (!b) return;
    let g = 0;
    for (const k in b.need) {
      let m = b.need[k] - (b.have[k] || 0);
      while (m > 0 && bag.includes(k)) {
        bag.splice(bag.indexOf(k), 1);
        b.have[k] = (b.have[k] || 0) + 1;
        m--;
        g++;
      }
    }
    const lack = () =>
      Object.entries(b.need)
        .filter(([k, v]) => (b.have[k] || 0) < v)
        .map(([k, v]) => k + '×' + (v - (b.have[k] || 0)))
        .join(' ');
    if (!g) {
      msg(`Kotak Donasi butuh ${lack()}`);
      return;
    }
    burst(...sp(b.x, b.y - 20), 16);
    blip(600, 0.15, 'triangle', 0.05);
    gain(5 * g);
    bagR();
    if (!lack()) {
      b.st = 1;
      b.ft = 1200;
      const e = donReward();
      burst(...sp(b.x, b.y - 30), 40);
      blip(988, 0.4, 'triangle', 0.07);
      msg(`🎁 Donasi terpenuhi! Kamu dapat ${e}. Kotak Donasi habis dipakai`);
    } else msg(`Donasi diterima +${5 * g} XP. Masih butuh ${lack()}`);
    hud();
  }
  gAct = act;
  gKey = (e) => {
    if (!ST.gvis) return;
    if (e.key == 'Enter' && !gov.hidden) {
      const b = $('#gbtn');
      if (b) {
        b.click();
        return 1;
      }
    }
    if (/^[123]$/.test(e.key)) {
      cast(+e.key - 1);
      return;
    }
    if (!/^(p|P|Escape)$/.test(e.key)) return;
    if (paused) {
      $('#gbtn') && $('#gbtn').click();
      return;
    }
    if (!run) return;
    run = false;
    paused = 1;
    ov('<span class="dsk">Dijeda</span><h3>Istirahat sebentar ☕</h3>', 'Lanjutkan', () => {
      run = true;
      paused = 0;
    });
  };
  s.addEventListener('pointerdown', (e) => {
    const k = e.target.dataset && e.target.dataset.k;
    if (k == 'act') {
      act();
      return;
    }
    if (k) K[k] = 1;
  });
  cv.addEventListener('pointerdown', () => act());
  $('.dchips', s).addEventListener('click', (e) => {
    const ch = e.target.closest('.dchip.f');
    if (!ch || !run) return;
    const i = +ch.dataset.i,
      em = bag[i];
    bag.splice(i, 1);
    it.push({ x: pl.x + 13, y: pl.y, vy: -5, vx: 0, e: em, b: 0, r: 15, age: 0, cool: 1200, keep: 0 });
    msg(`${em} dijatuhkan. Bisa diambil lagi sebelum menghilang`);
    bagR();
    blip(300, 0.08, 'square', 0.03);
  });
  $('.dlvs', s).addEventListener('click', (e) => {
    const b = e.target.closest('.dlvb');
    if (!b || b.disabled) return;
    const g = b.dataset.pg;
    if (g == 'cur') {
      load(sv.u - 1);
    } else if (g) {
      page += +g;
      lvR();
    } else load(+b.dataset.i);
  });
  new IntersectionObserver((a) => (ST.gvis = a[0].isIntersecting), { threshold: 0.35 }).observe($('.dgw', s));
  function step(dt) {
    const k = cl(dt / 16.67, 0, 2.5),
      lv = lvI + 1;
    T += dt;
    hT -= dt;
    fullT -= dt;
    inv -= dt;
    coy -= dt;
    ['sh', 'sp', 'mg', 'at'].forEach((b) => (buf[b] = Math.max(0, buf[b] - dt)));
    cd = cd.map((v) => Math.max(0, v - dt));
    plats.forEach((p) => {
      if (p.mv) {
        const q = Math.sin((T / 1000) * p.sp + p.ph),
          nx = p.ox + q * p.mx;
        p.dx = nx - p.x;
        p.x = nx;
        p.y = p.oy + q * p.my;
      }
    });
    if (pl.g && pl.on) {
      pl.x += pl.on.dx;
      pl.y = pl.on.y - pl.h;
    }
    const Lf = K.ArrowLeft || K.a || K.A,
      Rt = K.ArrowRight || K.d || K.D,
      dir = (Rt ? 1 : 0) - (Lf ? 1 : 0),
      spd = (buf.sp > 0 ? 5.6 : 4.2) * CH[cid()].spd;
    pl.vx += (dir * spd - pl.vx) * 0.2 * k;
    if (dir) pl.f = dir;
    if ((K.ArrowUp || K.w || K.W || K[' ']) && (pl.g || coy > 0)) {
      pl.vy = -12.5;
      pl.g = 0;
      coy = 0;
      blip(520, 0.1, 'square', 0.03);
    }
    pl.vy += 0.6 * k;
    pl.x = cl(pl.x + pl.vx * k, 0, W - pl.w);
    pl.y += pl.vy * k;
    pl.g = 0;
    pl.on = null;
    const pb = pl.y + pl.h - pl.vy * k;
    for (const p of plats)
      if (pl.x + pl.w > p.x && pl.x < p.x + p.w && pl.vy >= 0 && pl.y + pl.h >= p.y && pb <= p.y + 4) {
        pl.y = p.y - pl.h;
        pl.vy = 0;
        pl.g = 1;
        pl.on = p;
      }
    if (pl.g) {
      coy = 90;
      if (pl.x > pl.on.x + 10 && pl.x + pl.w < pl.on.x + pl.on.w - 10) safe = pl.on;
    }
    if (pl.y > H + 50 && fin <= 0) {
      loseLife('Jatuh ke selokan!');
      return;
    }
    if (fin <= 0 && lim - T / 1000 <= 0) {
      lim += 20;
      lives--;
      hits++;
      lifeR();
      blip(150, 0.4, 'sawtooth', 0.07);
      if (lives <= 0) {
        over('Waktu habis dan nyawa habis.');
        return;
      }
      msg('⏰ Waktu habis! −1 nyawa, +20 detik');
    }
    spT -= dt;
    if (spT <= 0) {
      spT = L.pI;
      spawn();
    }
    it.forEach((o) => {
      o.age += dt;
      o.cool -= dt;
      if (!o.keep && o.age > 18000) o.d = 1;
      if (o.y > H + 40) o.d = 1;
      if (buf.mg > 0) {
        const dx = pl.x + 13 - o.x,
          dy = pl.y + 20 - o.y,
          d = Math.hypot(dx, dy);
        if (d < 190 && d > 1) {
          o.x += (dx / d) * 3.2 * k;
          o.y += (dy / d) * 3.2 * k;
          o.vy = 0;
        }
      }
      o.vx = o.vx || 0;
      o.x = cl(o.x + o.vx * k, 12, W - 12);
      o.vx *= 0.96;
      o.vy += 0.35 * k;
      o.y += o.vy * k;
      for (const p of plats)
        if (o.x > p.x && o.x < p.x + p.w && o.vy > 0 && o.y + o.r >= p.y && o.y + o.r - o.vy * k <= p.y + 4) {
          if (!o.ld) {
            o.ld = 1;
            o.age = 0;
          }
          o.y = p.y - o.r;
          o.vy *= -0.45;
          o.vx *= 0.6;
          if (Math.abs(o.vy) < 1) o.vy = 0;
        }
      if (!o.d && o.cool <= 0 && Math.abs(o.x - pl.x - 13) < 26 && Math.abs(o.y - pl.y - 20) < 32) {
        if (isP(o.e)) {
          o.d = 1;
          burst(...sp(o.x, o.y), 12);
          blip(900, 0.12, 'triangle', 0.05);
          usePU(o.e);
        } else if (bag.length < capF()) {
          o.d = 1;
          bag.push(o.e);
          burst(...sp(o.x, o.y), 10);
          blip(780, 0.1, 'triangle', 0.05);
          bagR();
        } else if (fullT <= 0) {
          fullT = 2500;
          msg(fullMsg());
        }
      }
    });
    it = it.filter((o) => !o.d);
    EN.forEach((e) => {
      if (!e.alive) {
        if (e.rs > 0) {
          e.rs -= dt;
          if (e.rs <= 0) {
            e.alive = 1;
            e.x = e.sx;
          }
        }
        return;
      }
      if (e.t == 'crow') {
        e.x += e.vx * k;
        if (e.x < 40 || e.x > W - 40) e.vx *= -1;
        e.y = e.ya + Math.sin(T / 450 + e.ph) * 34;
      } else if (e.t == 'boss') {
        e.inv -= dt;
        e.x += e.vx * k;
        if (e.x < 80 || e.x > W - 80) e.vx *= -1;
        e.shoot -= dt;
        if (e.shoot <= 0) {
          e.shoot = cl(2900 - lv * 25, 1500, 2900);
          PJ.push({ x: e.x, y: 368, vx: (pl.x > e.x ? 1 : -1) * (3 + Math.min(lv / 12, 2)), r: 11 });
          blip(240, 0.2, 'sawtooth', 0.05);
        }
      } else {
        e.x += e.vx * k;
        const p = e.pad;
        if (e.x < p.x + 14) {
          e.x = p.x + 14;
          e.vx = Math.abs(e.vx);
        }
        if (e.x > p.x + p.w - 14) {
          e.x = p.x + p.w - 14;
          e.vx = -Math.abs(e.vx);
        }
        e.y = p.y;
        if (e.t == 'roach' && Math.random() < 0.004 * k) e.vx *= -1;
      }
      if (fin > 0) return;
      const l = e.x - e.hw,
        r = e.x + e.hw,
        t2 = e.y - e.h;
      if (pl.x + pl.w > l && pl.x < r && pl.y + pl.h > t2 && pl.y < e.y) {
        if (pl.vy > 0 && pb <= t2 + 14) stomp(e);
        else if (buf.at > 0) killE(e, CH[cid()].atk);
        else hurt(pl.x + 13 < e.x ? -1 : 1);
      }
    });
    PJ = PJ.filter((p) => {
      p.x += p.vx * k;
      if (p.x < -20 || p.x > W + 20) return false;
      if (fin <= 0 && Math.hypot(p.x - (pl.x + 13), p.y - (pl.y + 20)) < p.r + 16) {
        hurt(p.vx > 0 ? 1 : -1);
        return false;
      }
      return true;
    });
    HZ.forEach((h) => {
      if (fin <= 0 && pl.x + pl.w > h.x - 12 && pl.x < h.x + 12 && pl.y + pl.h > h.y - 14 && pl.y < h.y)
        hurt(pl.x + 13 < h.x ? -1 : 1);
    });
    BN.forEach((b) => {
      if (b.st && b.ft > 0) b.ft -= dt;
    });
    if (fin > 0) {
      fin -= dt;
      if (fin <= 0) complete();
    }
  }
  function auto() {
    const n = NP.find((n) => n.st < 2 && near(n));
    if (n) {
      if (n.st == 1)
        return bossAlive()
          ? 'Kalahkan 👹 Raja Sampah dulu, dia memegang kunci gembok'
          : `Tekan E atau 🤝 untuk membebaskan ${n.n}`;
      const can = miss(n)
        .filter(([k]) => bag.includes(k))
        .map(([k]) => k);
      return can.length
        ? `Tekan E untuk memberi ${can.join(' ')} ke ${n.n}`
        : `${n.n} masih butuh ${miss(n)
            .map(([k, v]) => k + '×' + (v - (n.have[k] || 0)))
            .join(' ')}`;
    }
    const b = BN.find((b) => !b.st && near(b, 60));
    if (b) {
      const can = Object.keys(b.need).filter((k) => (b.have[k] || 0) < b.need[k] && bag.includes(k));
      return can.length
        ? `Tekan E untuk memasukkan ${can.join(' ')} ke 📦 Kotak Donasi`
        : `Kotak Donasi butuh ${Object.entries(b.need)
            .filter(([k, v]) => (b.have[k] || 0) < v)
            .map(([k, v]) => k + '×' + (v - (b.have[k] || 0)))
            .join(' ')} (barang donasi langka)`;
    }
    if (bag.length >= capF()) return fullMsg();
    const t = NP.find((n) => n.st == 0);
    if (t)
      return `Kumpulkan untuk ${t.n}: ${miss(t)
        .map(([k, v]) => k + '×' + (v - (t.have[k] || 0)))
        .join(' ')}`;
    return bossAlive() ? 'Injak 👹 Raja Sampah dari atas!' : 'Dekati temanmu yang sudah lengkap lalu tekan E';
  }
  function bub(n, t) {
    const lock = n.st == 1 && bossAlive(),
      E =
        n.st == 2
          ? [['❤️ Bebas!', 1]]
          : lock
            ? [['👹 Dijaga bos', 0]]
            : n.st == 1
              ? [['✅ Lengkap!', 1]]
              : Object.entries(n.need).map(([k, v]) => {
                  const h = n.have[k] || 0;
                  return [`${k} ${h}/${v}${h >= v ? ' ✓' : ''}`, h >= v];
                });
    c.font = '700 13px Ubuntu,system-ui,sans-serif';
    const ws = E.map((e) => c.measureText(e[0]).width + 16),
      tw = ws.reduce((a, b) => a + b, 0) + 6 * (E.length - 1) + 12,
      x0 = cl(n.x - tw / 2, 4, W - tw - 4),
      y0 = n.y - 112 + Math.sin(t / 400 + n.x) * 2;
    c.fillStyle = '#F9F3EE';
    c.beginPath();
    c.roundRect(x0, y0, tw, 28, 14);
    c.fill();
    c.beginPath();
    c.moveTo(n.x - 6, y0 + 28);
    c.lineTo(n.x, y0 + 35);
    c.lineTo(n.x + 6, y0 + 28);
    c.fill();
    let x = x0 + 6;
    E.forEach((e, i) => {
      if (e[1]) {
        c.fillStyle = '#EFE4D4';
        c.beginPath();
        c.roundRect(x, y0 + 3, ws[i], 22, 11);
        c.fill();
      }
      c.fillStyle = '#1E3127';
      c.textAlign = 'left';
      c.fillText(e[0], x + 8, y0 + 19);
      x += ws[i] + 6;
    });
  }
  function pill(x, y, w, t) {
    c.font = '700 12px Ubuntu,system-ui,sans-serif';
    c.fillStyle = '#E54D37';
    c.beginPath();
    c.roundRect(x - w / 2, y, w, 20, 10);
    c.fill();
    c.fillStyle = '#F9F3EE';
    c.textAlign = 'center';
    c.fillText(t, x, y + 14);
  }
  function draw(t) {
    const h = Math.round(118 + L.th[1] * 0.18),
      g = c.createLinearGradient(0, 0, 0, H);
    g.addColorStop(0, `hsl(${h} 45% 9%)`);
    g.addColorStop(1, `hsl(${h} 38% 24%)`);
    c.fillStyle = g;
    c.fillRect(0, 0, W, H);
    for (let l = 0; l < 3; l++) {
      c.fillStyle = `hsl(${h} 70% ${21 + l * 5}%)`;
      c.beginPath();
      c.moveTo(0, H);
      for (let x = 0; x <= W; x += 24)
        c.lineTo(
          x,
          290 - l * 40 + Math.sin((x - pl.x * (0.1 + l * 0.12)) / (70 + l * 30) + l) * (30 + l * 10),
        );
      c.lineTo(W, H);
      c.fill();
    }
    c.globalAlpha = 0.12;
    c.font = '46px serif';
    c.textAlign = 'center';
    for (let i = 0; i < 6; i++)
      c.fillText(L.th[2], rnd(i, L.lv) * W - pl.x * 0.05, 70 + rnd(i, L.lv + 9) * 150);
    c.globalAlpha = 1;
    plats.forEach((p) => {
      c.fillStyle = `hsl(${h} 38% 24%)`;
      c.fillRect(p.x, p.y, p.w, p.y > 380 ? 30 : 14);
      c.fillStyle = p.mv ? '#EFE4D4' : `#6EE7A0`;
      c.fillRect(p.x, p.y, p.w, 5);
    });
    HZ.forEach((z) => {
      c.fillStyle = '#E54D37';
      for (let i = 0; i < 2; i++) {
        c.beginPath();
        c.moveTo(z.x - 13 + i * 13, z.y);
        c.lineTo(z.x - 6.5 + i * 13, z.y - 16);
        c.lineTo(z.x + i * 13, z.y);
        c.fill();
      }
    });
    c.textAlign = 'center';
    BN.forEach((b) => {
      if (b.st && b.ft <= 0) return;
      const al = b.st ? Math.max(0, b.ft / 1200) : 1;
      c.globalAlpha = al;
      c.font = '30px serif';
      c.fillStyle = '#fff';
      c.fillText('📦', b.x, b.y - 4 - (b.st ? (1 - al) * 30 : 0));
      c.font = '700 10px Ubuntu,system-ui,sans-serif';
      c.fillStyle = '#EFE4D4';
      c.fillText('DONASI', b.x, b.y - 38);
      if (!b.st) bub({ ...b, y: b.y + 22 }, t);
      c.globalAlpha = 1;
      if (run && !b.st && near(b, 60)) pill(b.x, b.y + 6, 72, 'E · Donasi');
    });
    NP.forEach((n) => {
      c.font = '34px serif';
      c.textAlign = 'center';
      c.fillStyle = '#fff';
      c.fillText(n.st == 2 ? '😊' : n.e, n.x, n.y - 8 - (n.st == 2 ? Math.abs(Math.sin(t / 200)) * 6 : 0));
      if (n.st < 2) {
        c.strokeStyle = n.st ? '#EFE4D4' : '#9AB0A1';
        c.lineWidth = 2.5;
        c.beginPath();
        for (let i = -3; i <= 3; i++) {
          c.moveTo(n.x + i * 8, n.y);
          c.lineTo(n.x + i * 8, n.y - 52);
        }
        c.moveTo(n.x - 26, n.y - 52);
        c.lineTo(n.x + 26, n.y - 52);
        c.stroke();
        c.font = '18px serif';
        c.fillText(n.st ? '🔓' : '🔒', n.x, n.y - 58);
      }
      bub(n, t);
      if (run && n.st < 2 && near(n)) pill(n.x, n.y + 4, 68, n.st ? 'E · Bebaskan' : 'E · Beri');
    });
    c.textAlign = 'center';
    EN.forEach((e) => {
      if (!e.alive) return;
      const bs = e.t == 'boss';
      if (bs && e.inv > 0 && Math.floor(t / 90) % 2) return;
      c.font = (bs ? 64 : e.t == 'crow' ? 26 : 26) + 'px serif';
      c.save();
      c.fillStyle = '#fff';
      c.translate(e.x, e.y - (bs ? 10 : 6));
      if (e.vx > 0) c.scale(-1, 1);
      c.fillText(bs ? '👹' : e.t == 'rat' ? '🐀' : e.t == 'crow' ? '🐦' : '🪳', 0, 0);
      c.restore();
      if (bs) {
        c.fillStyle = '#ffffff30';
        c.fillRect(e.x - 30, e.y - e.h - 12, 60, 6);
        c.fillStyle = '#E54D37';
        c.fillRect(e.x - 30, e.y - e.h - 12, (60 * e.hp) / e.mhp, 6);
      }
    });
    c.font = '22px serif';
    c.fillStyle = '#fff';
    PJ.forEach((p) => c.fillText('🧪', p.x, p.y + 8));
    c.font = '28px serif';
    c.textAlign = 'center';
    it.forEach((o) => {
      const wn = !o.keep && o.ld && o.age > 14000;
      {
        let al = 1;
        if (wn) {
          const pr = Math.min(1, (o.age - 14000) / 4000);
          al = 1 - 0.7 * pr;
          if (Math.floor(o.age / (o.age > 16500 ? 90 : 180)) % 2) al *= 0.5;
        }
        c.globalAlpha = al;
      }
      if (isP(o.e) || isD(o.e)) {
        c.fillStyle = isP(o.e) ? '#EFE4D433' : '#F2B84B44';
        c.beginPath();
        c.arc(o.x, o.y + 2, isD(o.e) ? 21 : 18, 0, 6.28);
        c.fill();
        if (isD(o.e)) {
          c.strokeStyle = '#F2B84B';
          c.lineWidth = 2;
          c.stroke();
        }
      }
      c.font = '28px serif';
      c.fillStyle = '#fff';
      c.fillText(o.e, o.x, o.y + 10 + Math.sin(t / 300 + o.b) * 2);
      c.globalAlpha = 1;
    });
    if (!(inv > 0 && Math.floor(t / 100) % 2)) {
      const a = 1 + Math.min(Math.abs(pl.vy), 9) * -0.012,
        b = 1 + Math.min(Math.abs(pl.vy), 9) * 0.02;
      c.save();
      c.translate(pl.x + 13, pl.y + 40);
      c.scale(a, b);
      hero(c, CH[cid()], pl.f, t, Math.abs(pl.vx) > 0.6 && pl.g);
      c.restore();
    }
    if (buf.at > 0) {
      c.strokeStyle = '#E54D37';
      c.lineWidth = 3;
      c.beginPath();
      c.arc(pl.x + 13, pl.y + 20, 34 + Math.sin(t / 80) * 3, 0, 6.28);
      c.stroke();
    }
    if (buf.sh > 0) {
      c.strokeStyle = '#EFE4D4';
      c.lineWidth = 2.5;
      c.beginPath();
      c.arc(pl.x + 13, pl.y + 20, 30, 0, 6.28);
      c.stroke();
    }
    if (bag.length) {
      c.font = '13px serif';
      c.textAlign = 'center';
      c.fillStyle = '#fff';
      bag
        .slice(0, 6)
        .forEach((e, i) => c.fillText(e, pl.x + 13 + (i - (Math.min(bag.length, 6) - 1) / 2) * 14, pl.y - 6));
    }
    let bx = W - 10;
    c.textAlign = 'right';
    c.font = '700 13px Ubuntu,system-ui,sans-serif';
    [
      ['🛡️', buf.sh],
      ['🧲', buf.mg],
      ['👟', buf.sp],
      ['🔥', buf.at],
    ].forEach(([i, v]) => {
      if (v > 0) {
        c.fillStyle = '#EFE4D4';
        c.fillText(`${i} ${Math.ceil(v / 1000)}s`, bx, 22);
        bx -= 64;
      }
    });
  }
  charR();
  skR();
  $('#gsk').addEventListener('pointerdown', (e) => {
    const b = e.target.closest('.dsb');
    if (b) cast(+b.dataset.s);
  });
  $('#gcg').addEventListener('click', (e) => {
    const b = e.target.closest('.dcc');
    if (!b) return;
    sv.ch = CH[+b.dataset.i].id;
    save();
    charR();
    load(lvI);
    msg('Karakter: ' + CH[cid()].n + '. Level dimulai ulang');
  });
  load(0);
  let tm = 0;
  (function f(t) {
    if (!document.contains(cv)) return;
    requestAnimationFrame(f);
    const dt = Math.min(t - last, 50);
    last = t;
    if (!ST.gvis) return;
    if (run) step(dt);
    draw(t);
    if (t - tm > 250) {
      tm = t;
      const rem = lim - T / 1000,
        e = $('#gtm');
      e.textContent = '⏱ ' + mmss(rem);
      e.classList.toggle('lo', rem < 15 && run);
      $('#gen').textContent = EN.filter((x) => x.alive).length;
      skR();
      const hh = hT > 0 ? hS : run ? auto() : '';
      if (hint.textContent != hh) hint.textContent = hh;
    }
  })(0);
}
