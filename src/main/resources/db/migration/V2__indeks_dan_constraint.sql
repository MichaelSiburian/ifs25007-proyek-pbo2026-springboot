-- V2: indeks untuk kolom foreign key / filter yang sering dipakai, dan NIM unik.
-- Gagal di sini berarti ada NIM ganda di tabel users: jalankan docs/db-cek-duplikat.sql lebih dulu.
-- Migrasi dijalankan dalam satu transaksi di PostgreSQL, jadi kalau gagal tidak ada yang setengah jadi.

CREATE UNIQUE INDEX IF NOT EXISTS uq_users_nim ON users (nim);
CREATE INDEX IF NOT EXISTS idx_users_last_seen ON users (last_seen_at);

CREATE INDEX IF NOT EXISTS idx_items_owner ON items (owner_id);
CREATE INDEX IF NOT EXISTS idx_items_status ON items (status);

CREATE INDEX IF NOT EXISTS idx_loans_item ON loans (item_id);
CREATE INDEX IF NOT EXISTS idx_loans_borrower ON loans (borrower_id);
CREATE INDEX IF NOT EXISTS idx_loans_owner ON loans (owner_id);
CREATE INDEX IF NOT EXISTS idx_loans_status ON loans (status);

CREATE INDEX IF NOT EXISTS idx_ratings_item ON ratings (item_id);
CREATE INDEX IF NOT EXISTS idx_ratings_user ON ratings (user_id);

CREATE INDEX IF NOT EXISTS idx_reactions_item ON reactions (item_id);

CREATE INDEX IF NOT EXISTS idx_notifications_user ON notifications (user_id);

CREATE INDEX IF NOT EXISTS idx_chat_sender ON chat_messages (sender_id);
CREATE INDEX IF NOT EXISTS idx_chat_receiver ON chat_messages (receiver_id, is_read);

CREATE INDEX IF NOT EXISTS idx_reports_user ON reports (user_id);
CREATE INDEX IF NOT EXISTS idx_reports_status ON reports (status);

CREATE INDEX IF NOT EXISTS idx_logs_owner ON contribution_logs (owner_id);
CREATE INDEX IF NOT EXISTS idx_logs_borrower ON contribution_logs (borrower_id);
CREATE INDEX IF NOT EXISTS idx_logs_loan ON contribution_logs (loan_id);

CREATE INDEX IF NOT EXISTS idx_ai_searches_user ON ai_searches (user_id);
