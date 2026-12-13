# DelShare

Platform berbagi/pinjam barang kampus. Dibangun dengan **Vite + Vue 3 + Vue Router**, struktur **per fitur**.

## Responsif & Android
- Gaya responsif ada di `src/core/styles/responsive.css` (≤900px navigasi bawah, ≤600px ponsel, ≤380px ponsel kecil, landscape).
- Kontrol tema/mode ringan/suara menjadi satu tombol ⚙ di header pada layar kecil.
- Admin memiliki navigasi bawah di ponsel; input 16px (tanpa auto-zoom), area sentuh ≥44px, safe-area untuk notch/gesture bar.
- PWA: `public/manifest.webmanifest` + ikon, sehingga di Android Chrome bisa "Tambahkan ke layar utama". (Offline/service worker belum ada.)

## Menjalankan
```bash
npm install
npm run dev        # pengembangan  → http://localhost:5173
npm run build      # produksi      → folder dist/ (bisa di-hosting statis)
npm run check:boundaries   # cek pemisahan modul
```

## Struktur
```
src/
├─ app/                 Perakit aplikasi (satu-satunya yang boleh mengenal semua fitur)
│  ├─ features.js       daftar fitur → tambah/hapus fitur di sini
│  ├─ router.js         Vue Router + aturan akses (login/admin)
│  ├─ LegacyHost.vue    merender tampilan rute aktif
│  ├─ boot.js · sync.js · shell.js · legacy-globals.js
├─ core/                Dipakai semua fitur, tidak boleh mengimpor features/
│  ├─ db/               data & penyimpanan (seed, store, selectors)
│  ├─ router/nav.js     go() / back() / draw() / guard
│  ├─ services/         skor, status pinjam, notifikasi, dll.
│  ├─ ui/               helper HTML, toast, sheet
│  ├─ fx/               tema, suara, partikel, kursor
│  ├─ assets/img/       gambar bersama
│  └─ styles/           base.css, experience.css
└─ features/            Satu folder = satu fitur, berdiri sendiri
   ├─ landing/  auth/  catalog/  loans/  chat/  ai-search/
   ├─ reports/  impact/  notifications/  profile/  admin/
   └─ game/             Taman Berbagi (engine.js, game.css, assets/)
```
Tiap fitur punya `index.js` (pintu publik: `routes` + ekspor yang boleh dipakai pihak lain).

## Aturan (dicek otomatis oleh `npm run check:boundaries`)
1. `core/` tidak mengimpor `features/` atau `app/`.
2. Fitur tidak mengimpor `app/`.
3. Fitur tidak mengimpor fitur lain, kecuali lewat `index.js` dan terdaftar di `ALLOWED` (saat ini hanya landing → game).
4. Penghubung lintas-fitur hanya di `app/`.

## Mengembangkan satu bagian dengan bantuan AI
Unggah folder fitur yang bersangkutan (misal `src/features/game/`) **plus** `src/core/` dan `src/app/features.js`. Fitur lain tidak diperlukan.

## Menambah fitur
1. Buat `src/features/<nama>/` berisi `index.js` yang mengekspor `routes = [{ name, path, meta? }]`.
2. Daftarkan di `src/app/features.js`.
`meta`: `{ public: true }` tanpa login, `{ admin: true }` khusus admin, `{ shared: true }` boleh admin & user.

## Catatan migrasi
Tampilan masih berupa fungsi template HTML (`R.<rute>`) yang dipindahkan apa adanya dari `delshare.html` (hasil diuji identik piksel). Karena itu `legacy-globals.js` masih mengekspos fungsi untuk atribut `onclick`. Migrasi ke komponen `.vue` dilakukan per fitur: ganti `component` rute fitur itu, lalu hapus entrinya dari `legacy-globals.js`.
