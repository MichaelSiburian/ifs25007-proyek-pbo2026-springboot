# Penyesuaian UI terhadap index.html (prototipe) — Tahap 1–2

Acuan tampilan: `index.html` lama (design source of truth). Backend (use case, JDBC, autentikasi, routing) tidak diubah.

## Tahap 1 — Kerangka
- Header `.top` kembali sticky: pembungkus Vaadin diberi kelas `dsframe` (`display:contents`).
- Menu profil: ditambah "⚙️ Pengaturan" seperti prototipe.
- Toast bergaya prototipe (`.toast`, merah untuk kesalahan) menggantikan Notification Vaadin (`Ui.ok/error`).
- Aset dari index.html: `icons/bot.png`, `icons/qris.png`, `icons/ico_pk.png`, `landing/*`, `audio/bgm.m4a`.
- `delshare-fx.js`: lapisan efek prototipe (tema gelap, mode ringan, musik Pixel Time, partikel, cincin kursor,
  ripple, progres gulir, animasi muncul). Dimuat otomatis oleh `HtmlPage`.
- `HtmlPage`: dukungan `data-confirm`, `data-pv` (chip pilihan), `data-fill`, `data-slot` (slot foto),
  `data-file` (unggah berkas), checkbox `data-multi`, dan `upload(...)` sisi server.

## Tahap 2 — Transaksi
- `BorrowView` (R.borrow) dan `LoanStatusView` (R.status, R.ret, R.scan, R.cond, R.done) memakai markup prototipe
  lewat `Tpl2`. Logika tetap `LoanUseCase` + `ConditionUseCase`; QR tetap ZXing.
- Rating (tidak ada di prototipe) diberi tampilan chip bintang bergaya prototipe.

## Tahap 3 — AI Search, Chat, Tambah/Ubah barang
- `AiSearchView` + `TplAi`: layar isian (R.aiin), proses (R.aiproc), hasil (R.airesult). Pencarian tetap asinkron
  lewat `AiSearchUseCase`; tombol "Simpan hasil" dan riwayat tersimpan (fitur Spring) dipertahankan dalam gaya kartu.
  Gambar penggaris (`icons/ruler.jpg`) diambil dari index.html.
- `ChatView` + `TplChat`: tata letak dua panel (daftar + percakapan), pemisah tanggal, centang terkirim/dibaca,
  menu lampiran (kamera, galeri, dokumen). Panggilan video/suara hanya menampilkan toast, sama seperti prototipe.
- `AddItemView`/`EditItemView` + `TplForm`/`ItemFormPage`: form R.add dengan slot foto besar. Kolom kondisi fisik,
  batas hari pinjam, dan saran prodi tetap ada karena dibutuhkan `ItemUseCase`. `ItemForm` lama tetap dipakai
  `ManageItemsView` (dialog).

## Tahap 4 — Dampak, Skor, Profil, Notifikasi
- `ImpactView` (/impact) kini halaman statis "Dampak DelShare" seperti prototipe (gambar i1–i7 dari index.html).
  Skor kontribusi pindah ke `ScoreView` (/score), aturan poin `RulesView` (/rules), ringkasan semester + unduh PDF `SummaryView` (/summary).
  Tautan "Kontribusi" dan "Lihat skor kontribusi" diarahkan ke /score.
- `ProfileView` (menu akun), `InfoView` (/info: data pribadi + foto profil), `SettingsView` (/settings: ganti password, keluar).
- `NotificationsView`: filter Semua/Belum dibaca, "Tandai semua dibaca", pengelompokan Hari ini/Sebelumnya.
- Markup ada di `TplMisc`. Logika tetap `ContributionUseCase`, `ProfileUseCase`, `NotificationUseCase`.

## Tahap 5 — Laporan dan halaman admin
- Pengguna: `ReportFormView` (R.report, slot bukti 3 foto), `ReportsView` (R.reports), `ReportDetailView` (R.rstatus:
  langkah Diterima/Ditinjau/Selesai, bukti foto, lembar "Saran penyelesaian dari AI"). Markup di `TplReport`.
- Admin: dashboard (di `HomeView`), `AdminReportsView` (tinjau/selesaikan lewat sheet), `UsersView` (tabel + pencarian,
  nonaktifkan, atur ulang password, pergerakan), `AdminItemsView` (tab Aktif/Dihapus, tangguhkan dengan alasan, pulihkan,
  hubungi pemilik). Markup di `TplAdmin`. Logika tetap `ReportUseCase`, `AdminUseCase`, `ModerationUseCase`.

## Tahap 6 — Landing page dan Taman Berbagi
- `LandingView` (/welcome, publik): markup dari `resources/landing/landing.html` (hasil `R.landing()` prototipe, dibungkus `#app`
  karena CSS landing memakai selektor `#app`). Aset gambar dipisah dari CSS ke `landing/*` (`delshare-landing.css`).
- `delshare-fx.js` kini memuat seluruh skrip prototipe: efek global, adegan 3D hero (three.js dari cdnjs), cerita bergulir
  dengan partikel, dan mini-game Taman Berbagi (potret karakter di `landing/port/`). Butuh internet untuk three.js.
- `RouteGuard`: pengunjung anonim yang membuka alamat utama (/) diarahkan ke /welcome; tautan dalam lain tetap ke /login.
  Tombol Masuk/Daftar/Coba akun demo di landing menuju /login atau /register.
