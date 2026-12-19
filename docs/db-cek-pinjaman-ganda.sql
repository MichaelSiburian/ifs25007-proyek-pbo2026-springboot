-- Hanya membaca (SELECT). Jalankan di Neon SEBELUM migrasi V5 (mulai dengan delshare-dev). Kedua hasil harus KOSONG.
-- Bila ada baris, V5 menolak berjalan; data tidak diubah otomatis. Rapikan manual (mis. batalkan salah satu pinjaman).

-- A. peminjam dengan lebih dari satu pengajuan aktif untuk barang yang sama
SELECT item_id, borrower_id, COUNT(*) AS jumlah, STRING_AGG(id::text || ':' || status, ', ') AS pinjaman
FROM loans
WHERE status IN ('MENUNGGU_PERSETUJUAN', 'DISETUJUI', 'SEDANG_DIPINJAM')
GROUP BY item_id, borrower_id
HAVING COUNT(*) > 1;

-- B. barang dengan lebih dari satu pinjaman disetujui/sedang dipinjam
SELECT item_id, COUNT(*) AS jumlah, STRING_AGG(id::text || ':' || status, ', ') AS pinjaman
FROM loans
WHERE status IN ('DISETUJUI', 'SEDANG_DIPINJAM')
GROUP BY item_id
HAVING COUNT(*) > 1;
