-- V3: unggahan (foto, dokumen) disimpan di database agar tidak hilang saat hosting memulai ulang.
-- Kolom name berisi nama berkas publik (UUID + ekstensi), sama dengan bagian akhir path /uploads/<name>.
CREATE TABLE file_blobs (
    name VARCHAR(80) PRIMARY KEY,
    content_type VARCHAR(100) NOT NULL,
    size_bytes INTEGER NOT NULL,
    data BYTEA NOT NULL,
    created_at TIMESTAMP NOT NULL
);
