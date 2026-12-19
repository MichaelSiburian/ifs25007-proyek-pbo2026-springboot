-- Khusus PostgreSQL (indeks parsial). Aturan bisnis:
--  A. satu peminjam hanya boleh punya satu pengajuan aktif per barang;
--  B. satu barang hanya boleh punya satu pinjaman DISETUJUI atau SEDANG_DIPINJAM (berlaku juga untuk barang hadiah).
-- Data lama TIDAK diubah atau dihapus. Bila ada yang melanggar, migrasi dibatalkan seluruhnya (Flyway menjalankannya
-- dalam satu transaksi) dengan pesan jelas; jalankan docs/db-cek-pinjaman-ganda.sql, rapikan manual, lalu ulangi.
DO $$
DECLARE
    n_a bigint;
    n_b bigint;
BEGIN
    SELECT count(*) INTO n_a FROM (
        SELECT 1 FROM loans
        WHERE status IN ('MENUNGGU_PERSETUJUAN', 'DISETUJUI', 'SEDANG_DIPINJAM')
        GROUP BY item_id, borrower_id HAVING count(*) > 1) d;
    SELECT count(*) INTO n_b FROM (
        SELECT 1 FROM loans
        WHERE status IN ('DISETUJUI', 'SEDANG_DIPINJAM')
        GROUP BY item_id HAVING count(*) > 1) d;
    IF n_a > 0 OR n_b > 0 THEN
        RAISE EXCEPTION 'V5 dibatalkan, data lama melanggar aturan: % pasangan (barang, peminjam) dengan lebih dari satu pengajuan aktif, % barang dengan lebih dari satu pinjaman disetujui/sedang dipinjam. Jalankan docs/db-cek-pinjaman-ganda.sql dan rapikan manual.', n_a, n_b;
    END IF;
END $$;

CREATE UNIQUE INDEX uq_loans_active_per_borrower_item
    ON loans (item_id, borrower_id)
    WHERE status IN ('MENUNGGU_PERSETUJUAN', 'DISETUJUI', 'SEDANG_DIPINJAM');

CREATE UNIQUE INDEX uq_loans_one_approved_or_borrowed_per_item
    ON loans (item_id)
    WHERE status IN ('DISETUJUI', 'SEDANG_DIPINJAM');
