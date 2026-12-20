# DelShare — Proyek Akhir PBO 2026 (Spring Boot + Vaadin)

**DelShare: Platform Peer-to-Peer Berbagi dan Meminjamkan Barang Pribadi Antar Mahasiswa dengan AI Search dan Serah-Terima QR Code**

Username: `ifs25007` · Artifact: `ifs25007-proyek-pbo2026-springboot-delshare` · Package: `org.delcom.ifs25007springbootdelshare` · DB: `proyek_pbo2026_delshare`

Proyek ini adalah port dari prototipe Vue/Vite DelShare (disimpan utuh di `legacy-web/`) ke stack yang diminta
deskripsi proyek: **Java 25 · Spring Boot 4.1.2 · Vaadin 25.3.4 · JDBC murni (tanpa ORM) · PostgreSQL · Clean Architecture**.
Perilaku aplikasi (alur ajukan → setujui → QR serah-terima → kembali → rating → poin) dipertahankan.

## Menjalankan

```bash
cp .env.example .env            # isi DB_*, ROOT_*, (opsional) OPENAI_*
createdb proyek_pbo2026_delshare
./mvnw spring-boot:run          # http://localhost:8080
./mvnw -B clean verify -Pproduction   # build + test + JaCoCo 100%
```

### Build produksi dan menjalankan JAR (Windows PowerShell)

Profil Maven `production` membangun bundel frontend Vaadin yang diminifikasi (tanpa mode DEV, tanpa berkas `copilot-*`).
Versi yang dinilai harus dijalankan dari JAR hasil profil ini, bukan dengan `spring-boot:run`.

```powershell
.\mvnw.cmd -B clean package -Pproduction -DskipTests
# variabel lingkungan diisi di sesi ini (atau cukup letakkan .env di folder tempat JAR dijalankan)
$env:DB_USER = "..."; $env:DB_PASSWORD = "..."
java -jar target\ifs25007-proyek-pbo2026-springboot-delshare-0.0.1-SNAPSHOT.jar
```

Pemeriksaan cepat: `curl.exe -s -H "Accept-Encoding: gzip" -D - -o NUL http://localhost:8080/welcome` harus memuat
`Content-Encoding: gzip`. Rahasia tidak ada di berkas; semuanya dibaca dari variabel lingkungan atau `.env` (tidak ikut git).

> `mvnw`, `mvnw.cmd`, dan `.mvn/` sudah disalin dari proyek P6 (Cashflow). `Jenkinsfile` dan `sonar-project.properties`
> sudah diambil dari P6 (hanya nama proyek Sonar yang diganti).

Demo cepat: `APP_DEMO=true` + `DEMO_PASSWORD=<min 8 karakter>` membuat data contoh (akun `michael`, `luffy`, `alfredo`, `zoro`, `robin`)
dan tombol login demo. Jangan aktifkan di produksi.

## Arsitektur

```
domain/      entity (record + enum), exception, repository (port), port (hasher, storage, QR, PDF, AI)
usecase/     aturan bisnis murni Java (tanpa Spring): Auth, Profile, Item, Loan, Condition, Contribution,
             AiSearch, Report, Chat, Notification, Reminder, Admin, Moderation, Presence, Seed
adapter/     repository/inmemory, repository/jdbc (PreparedStatement), ai (OpenAI + aturan lokal + fallback),
             json (MiniJson), security (BCrypt, TokenSigner), storage, qr (ZXing), pdf, presenter
config/      AppConfig (composition root), DataSeeder, ReminderJob
framework/   view/ (Vaadin, dikecualikan dari coverage), auth/ (AuthSession + RouteGuard, dikecualikan)
```

## Rute

| Rute | Akses | Isi |
|---|---|---|
| `/login`, `/register` | anonim (login → dialihkan ke `/`) | masuk / daftar |
| `/` | USER & ADMIN | mahasiswa: beranda bergaya prototipe; admin: dashboard |
| `/items` | USER | kartu ringkasan + toolbar cari/filter/urut + tabel + dialog tambah/ubah/hapus + zoom foto |
| `/search`, `/item/{id}`, `/add`, `/edit/{id}`, `/borrow/{id}` | login | katalog, detail, tambah/ubah, ajukan pinjam |
| `/activity`, `/loan/{id}` | login | transaksi, QR serah-terima/kembali, cek kondisi, rating |
| `/ai-search` | login | prompt → progres → pratinjau → simpan |
| `/report`, `/reports`, `/report-detail/{id}` | login | laporan rusak/hilang |
| `/impact` | login | skor, aturan, PDF ringkasan |
| `/notifications`, `/chat`, `/chat/{id}`, `/profile` | login | |
| `/users`, `/user-movements/{id}`, `/admin/reports`, `/admin/items` | ADMIN (USER → `/`) | kelola pengguna, pergerakan (read-only), laporan, moderasi |
| `/uploads/**`, `/icons/**` | publik | berkas statis |

## Pengujian

JUnit 5 untuk domain, use case, adapter, dan konfigurasi. Repository diuji dengan kontrak yang sama pada implementasi
di memori **dan** JDBC (H2 mode PostgreSQL). JaCoCo menuntut 100% (INSTRUCTION, BRANCH, LINE, METHOD, CLASS) kecuali `framework/view` dan `framework/auth`.

Lihat `docs/LAPORAN-PENYESUAIAN.md` untuk daftar perubahan, kekurangan terhadap deskripsi proyek, dan hal yang belum terverifikasi.

## Masuk / daftar dengan Google (Firebase Authentication)

Halaman `/login` dan `/register` punya tombol Google di atas formulir manual. Browser membuka jendela masuk Google lewat
Firebase Authentication (SDK web Firebase dimuat dari `gstatic.com`), lalu ID token Firebase dikirim ke server. Cara
mengaktifkan:

1. Firebase Console → buat project → *Build → Authentication → Get started → Sign-in method → Google → Enable*.
2. *Authentication → Settings → Authorized domains*: pastikan `localhost` dan domain produksi ada.
3. *Project settings → Your apps → Add app → Web*: salin `apiKey`, `projectId`, `authDomain`, `appId`.
4. Isi `FIREBASE_PROJECT_ID`, `FIREBASE_API_KEY`, `FIREBASE_AUTH_DOMAIN` (opsional), `FIREBASE_APP_ID` di `.env`, jalankan ulang.

Alur: email Google yang sudah terdaftar langsung masuk; yang belum diminta melengkapi username, nama, NIM, angkatan,
prodi, dan WhatsApp (email dari Google). Token diverifikasi di server tanpa pustaka tambahan (`FirebaseIdTokenVerifier`):
tanda tangan RS256 dengan sertifikat publik Google, lalu issuer, audience (project ID), masa berlaku, penyedia
`google.com`, dan email terverifikasi.
