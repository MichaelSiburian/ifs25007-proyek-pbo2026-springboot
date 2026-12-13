import { R } from '@/core/router/nav';
import { IMG } from '@/core/ui/html';

/* ---------- AUTH ---------- */
R.landing =
  () => `<header class="top"><div class="in2"><div class="lg">${IMG('logo')}</div><nav class="nl" aria-label="Navigasi utama"><a onclick="document.getElementById('story')?.scrollIntoView({behavior:'smooth'})">Cara kerja</a><a onclick="document.getElementById('game')?.scrollIntoView({behavior:'smooth'})">Taman Berbagi</a></nav><span style="flex:1"></span><button class="btn bo bs" onclick="go('login')">Masuk</button><button class="btn bg bs" onclick="go('register')">Daftar</button></div></header><main class="wrap"><section class="hero"><div><div class="pill pg">Platform Mahasiswa Institut Teknologi Del</div><h1 style="margin-top:14px">Share More.<br>Waste Less.</h1><p style="font-size:16px;color:var(--mu);margin:16px 0 24px;max-width:480px">Platform berbagi dan meminjamkan barang tak terpakai guna membangun kepedulian &amp; mengurangi pemborosan sumber daya.</p><div class="row" style="flex-wrap:wrap"><button class="btn bg" style="padding:13px 24px" onclick="go('register')">Daftar sekarang</button><button class="btn bb" style="padding:13px 24px" onclick="demo('michael@del.ac.id')">Coba akun demo</button></div></div><div class="c">${IMG('logo', 'max-width:100%;width:380px;border-radius:16px')}</div></section>
<h2 style="margin:40px 0 16px;font-size:24px">Fitur DelShare</h2><div class="g3">${[
    ['🎁', 'Berikan & Pinjamkan', 'Tawarkan barang yang masih layak pakai kepada sesama mahasiswa.'],
    [
      '🤖',
      'AI Search',
      'Isi prodi, angkatan, dan mata kuliah — AI menyusun daftar barang yang kamu butuhkan.',
    ],
    [
      '📱',
      'QR Verifikasi',
      'Serah-terima dan pengembalian dikonfirmasi lewat QR, lengkap dengan foto kondisi.',
    ],
    ['📝', 'Laporan Masalah', 'Laporkan barang rusak/hilang, dipantau admin hingga selesai.'],
    ['🏆', 'Skor Kontribusi', 'Poin dari siapa yang kamu bantu, bukan dari harga barang.'],
    ['🌱', 'Mendukung SDG 12', 'Konsumsi dan produksi yang bertanggung jawab di lingkungan kampus.'],
  ]
    .map(
      (f) =>
        `<div class="cd"><div style="font-size:30px">${f[0]}</div><h3 style="margin:8px 0 4px;font-size:17px">${f[1]}</h3><div class="sm" style="font-size:14px">${f[2]}</div></div>`,
    )
    .join('')}</div>
<h2 style="margin:40px 0 16px;font-size:24px">Cara kerja</h2><div class="g4">${['Cari barang atau gunakan AI Search', 'Ajukan peminjaman & tunggu persetujuan', 'Scan QR & dokumentasikan kondisi', 'Kembalikan & kontribusimu tercatat'].map((t, n) => `<div class="cd"><div class="ck" style="background:var(--g)">${n + 1}</div><div style="margin-top:10px;font-weight:600">${t}</div></div>`).join('')}</div><div class="c sm" style="margin-top:40px">© DelShare · Prototipe web — data tersimpan di browser Anda.</div></main>`;
