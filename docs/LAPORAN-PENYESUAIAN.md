# Laporan Penyesuaian DelShare terhadap Deskripsi Proyek PBO 2026

## 0. Tampilan
Tampilan sekarang memakai **CSS dan markup asli prototipe** (`index.html` referensi): top bar, kartu bergaya neo-brutalist,
halaman masuk/daftar terbelah, beranda dengan kartu barang + panel samping, detail barang, aktivitas. Halaman-halaman itu
dirender dari `Tpl.java` (HTML dengan kelas CSS yang sama) dan dipratinjau di Chromium terhadap file referensi.
Halaman yang masih berupa komponen Vaadin (AI Search, laporan, skor, chat, profil, admin, form tambah/pinjam, status QR)
dibungkus gaya serupa lewat CSS "jembatan" di akhir `delshare.css`, jadi belum 100% sama. Landing page + game belum diport.
Tabel/dialog sesuai deskripsi dosen ada di `/items` ("Kelola barang saya").

## 1. Yang sudah selaras dengan deskripsi
- Stack: Java 25, Spring Boot 4.1.2, Vaadin 25.3.4, JDBC murni (`PreparedStatement`, tanpa ORM), PostgreSQL.
- Clean Architecture: `domain` / `usecase` / `adapter` / `config` / `framework`; use case bebas Spring; satu composition root (`AppConfig`).
- Penamaan: `ifs25007-proyek-pbo2026-springboot-delshare`, package `org.delcom.ifs25007springbootdelshare`, DB `proyek_pbo2026_delshare`.
- Repository generik (`IRepository<T, ID>`) dengan implementasi **InMemory** dan **JDBC**; skema dibuat idempoten oleh `SchemaInitializer`.
- Auth: BCrypt (`IPasswordHasher`), sesi + cookie "ingat saya" bertanda tangan HMAC + `LOGGED_OUT_KEY`, `RouteGuard` (anonim hanya login/register, USER ke rute admin → `/`).
- Seed admin dari `ROOT_*`; `.env` dibaca `DotEnv`; port dari `APP_PORT`.
- AI: port `INeedAiService`, adapter OpenAI-compatible (`OPENAI_ENDPOINT/KEY/MODEL`, prompt JSON-only, parsing + validasi), aturan lokal sebagai uji/cadangan, alur prompt → ProgressBar → pratinjau → simpan.
- Upload gambar (foto barang/profil/bukti), zoom modal 1.0x ↔ 1.8x, dialog tambah/ubah/hapus pada dashboard, kartu ringkasan, toolbar cari/filter/urut.
- ID uji login `login-username`, `login-password`, `login-submit`.
- `Jenkinsfile` 8 stage, `sonar-project.properties`, JaCoCo 100% (kecuali `framework/view` & `framework/auth`).

## 2. Yang SAYA TAMBAHKAN karena kurang pada versi Vue
| Kekurangan | Perbaikan |
|---|---|
| Tidak ada edit barang | `/edit/{id}` + dialog ubah di dashboard |
| Tidak ada `username` | field username (login boleh username/email/NIM) |
| Password minimal 6 | minimal 8 (sesuai deskripsi) |
| AI Search tidak benar-benar memanggil AI, tidak ada "simpan" | adapter OpenAI + riwayat pencarian tersimpan |
| Tidak ada halaman admin pengguna / pergerakan | `/users`, `/user-movements` (read-only) |
| Dashboard tanpa tabel/toolbar/dialog/zoom | ditambahkan |
| Foto profil tidak bisa diunggah | upload foto profil |

## 3. Yang saya UBAH dari perilaku prototipe (dan alasannya)
1. **Lupa password**: prototipe mengizinkan siapa pun mengatur ulang password lewat email → pengambilalihan akun. Diganti: admin mengatur ulang password dari `/users`.
2. **Pindai QR hanya oleh pemilik**; tombol "pindai simulasi" yang mengisi kode otomatis hanya muncul jika `APP_DEMO=true`. Kamera belum dipakai: pemilik memasukkan/menempel kode dari layar peminjam (QR PNG dibuat ZXing).
3. **Aturan poin disamakan dengan teks aturan**: pasangan dihitung per semester (Ganjil/Genap) per *id pengguna* (bukan nama depan), batas harian menghitung transaksi berpoin saja. Angka dasar rekaan (`base`, `known`) dihapus → angka demo Michael berbeda dari prototipe.
4. Nilai rekaan diganti hitungan nyata: rating profil (sebelumnya konstanta 4.9), catatan "AI mendeteksi ... kali" pada skor (sekarang dihitung dari log).
5. Perbandingan kondisi foto dan saran laporan **berbasis aturan**, bukan AI; teksnya tidak lagi mengaku "AI".
6. Chat: balasan otomatis simulasi dan ambil foto dari kamera dihapus; kirim foto lewat unggah (dokumen didukung use case, belum ada tombolnya).
7. Halaman digabung: status/QR/cek kondisi/rating → `/loan/{id}`; 3 halaman AI → `/ai-search`; dampak/skor/aturan/ringkasan → tab di `/impact`.

## 4. Fitur prototipe yang BELUM dipindah (tetap utuh di `legacy-web/`)
Landing page + mini-game "Taman Berbagi", tema/suara/partikel/PWA, banner "barang baru", ikon animasi. Tidak melanggar deskripsi, hanya belum diport. Alur utama lainnya sudah dipindah.

## 5. Masih kurang terhadap deskripsi (perlu Anda kerjakan)
- `Jenkinsfile`, `sonar-project.properties`, `mvnw`, dan pola `pom.xml` sudah diambil dari P6 (hanya nama proyek diganti; versi proyek `0.0.1-SNAPSHOT` agar stage Package menemukan JAR). `legacy-web/package-lock.json` dihapus supaya Trivy tidak memindai dependensi npm prototipe.
- Tes Karibu untuk view, uji Lighthouse (Performance/Accessibility/Best Practices/SEO) dan Axe belum dijalankan; label ARIA baru sebagian.
- Form pinjam masih halaman (`/borrow/{id}`), bukan dialog.
- Laporan, slide, video ≤ 45 menit, dokumentasi AI (prompt & bukti), akun Delcom/Jenkins/SonarQube — belum ada.

## 6. Status verifikasi (jujur)
**Sudah dijalankan di lingkungan penyusun** (JDK 21, JUnit 5.10, JaCoCo 0.8.11):
- 94 tes lulus; coverage 100% (instruksi 12734/12756 hanya selisih stub lokal, cabang 734/734) untuk domain, usecase, adapter, config, `DotEnv` (`App` dikecualikan seperti di P6).
- Uji kontrak repository lulus di H2 **dan PostgreSQL 16 sungguhan**; skema valid.
- Adapter OpenAI diuji dengan server HTTP lokal; PDF, QR (ZXing 3.4.1), BCrypt-wrapper, token HMAC diuji.

**Belum bisa dijalankan** (Maven Central tidak terjangkau dari lingkungan penyusun):
- Kompilasi terhadap Spring Boot 4.1.2 / Vaadin 25.3.4 — khususnya `framework/view/*` dan `framework/auth/*`. Titik rawan API: `UploadHandler.inMemory` (PhotoPicker), `SideNav/SideNavItem`, `@StyleSheet("delshare.css")` di `AppShell`, `ConfirmDialog` konstruktor, `MultiSelectComboBox`, `executeJs` pada `Ui.testId`.
- `App.main` tidak dites (dikecualikan dari aturan JaCoCo seperti di pom P6).
- Aturan JaCoCo 0.8.14, `./mvnw verify -Pproduction`, Trivy, Sonar.
Langkah pertama: `./mvnw -B clean verify` lalu perbaiki kesalahan kompilasi (kemungkinan kecil, berupa tanda tangan API).
