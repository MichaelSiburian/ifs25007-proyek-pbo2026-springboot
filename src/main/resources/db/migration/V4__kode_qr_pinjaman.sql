-- V4: setiap pinjaman punya kode rahasia acak sendiri untuk QR serah-terima (pickup_code) dan QR pengembalian
-- (return_code). Kode dibuat saat peminjam pertama kali membuka QR-nya; pinjaman lama dibuatkan saat itu juga.
-- Dibuat idempoten (IF NOT EXISTS) supaya aman dijalankan ulang pada database yang sudah punya kolomnya.

ALTER TABLE loans ADD COLUMN IF NOT EXISTS pickup_code VARCHAR(16);
ALTER TABLE loans ADD COLUMN IF NOT EXISTS return_code VARCHAR(16);
CREATE UNIQUE INDEX IF NOT EXISTS uq_loans_pickup_code ON loans (pickup_code);
CREATE UNIQUE INDEX IF NOT EXISTS uq_loans_return_code ON loans (return_code);
