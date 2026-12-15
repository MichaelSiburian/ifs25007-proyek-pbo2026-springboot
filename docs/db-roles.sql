-- Pemisahan role database DelShare. Jalankan SEKALI per database, sebagai pemilik tabel
-- (misalnya neondb_owner di Neon SQL Editor, database neondb terpilih), SETELAH aplikasi sempat start
-- sekali dengan role pemilik (DB_USER = DB_MIGRATE_USER) sehingga Flyway sudah membuat tabelnya.
--
--   migrator : pemilik tabel; dipakai Flyway (DB_MIGRATE_USER) untuk CREATE/ALTER/INDEX.
--   delshare_app : dipakai aplikasi sehari-hari; hanya boleh baca/tulis data, TIDAK boleh ubah struktur.
--
-- Ganti PASSWORD_APP dengan password kuat buatanmu sendiri. Jangan tempel password asli ke chat atau Git.
-- Di bawah ini "migrator" = role yang menjalankan skrip ini (current_user). Cek: SELECT current_user;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'delshare_app') THEN
        CREATE ROLE delshare_app LOGIN PASSWORD 'PASSWORD_APP';
    END IF;
END $$;

-- Cabut hak ubah struktur dari aplikasi.
REVOKE CREATE ON SCHEMA public FROM delshare_app;
GRANT USAGE ON SCHEMA public TO delshare_app;

-- Hak untuk tabel yang SUDAH ada.
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO delshare_app;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO delshare_app;

-- Hak otomatis untuk tabel/sequence BARU yang dibuat migrator lewat Flyway di masa depan.
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO delshare_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT USAGE, SELECT ON SEQUENCES TO delshare_app;

-- Aplikasi tidak perlu membaca riwayat migrasi.
-- (flyway_schema_history dibuat migrator; hak otomatis di atas ikut memberi akses baca-tulis.
--  Cabut agar aplikasi tidak bisa mengubah riwayat migrasi.)
DO $$
BEGIN
    IF to_regclass('public.flyway_schema_history') IS NOT NULL THEN
        REVOKE ALL ON public.flyway_schema_history FROM delshare_app;
    END IF;
END $$;
