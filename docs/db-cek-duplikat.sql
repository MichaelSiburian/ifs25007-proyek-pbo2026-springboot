-- Jalankan di Neon SQL Editor SEBELUM aplikasi pertama kali start dengan Flyway.
-- Hasil harus KOSONG (0 baris). Kalau ada baris, NIM itu dipakai lebih dari satu akun
-- dan harus dirapikan dulu (ubah salah satu NIM), kalau tidak migrasi V2 akan menolak start.
SELECT nim, COUNT(*) AS jumlah, STRING_AGG(username, ', ') AS akun
FROM users
GROUP BY nim
HAVING COUNT(*) > 1;
