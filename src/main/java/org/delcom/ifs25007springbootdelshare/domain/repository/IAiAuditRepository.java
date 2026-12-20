package org.delcom.ifs25007springbootdelshare.domain.repository;

import java.time.LocalDateTime;

/** Catatan audit pemakaian AI: hanya metadata, tidak pernah isi pesan, foto, atau kunci API. */
public interface IAiAuditRepository {

    /** Satu pemanggilan AI. status: OK, ERROR, atau RATE_LIMITED. */
    record AiAuditEntry(Integer userId, String purpose, String provider, String status, int inputTokens,
            int outputTokens, long latencyMs, LocalDateTime createdAt) {}

    void record(AiAuditEntry entry);

    /** Menghapus catatan yang lebih lama dari batas; mengembalikan jumlah baris yang dihapus. */
    int deleteOlderThan(LocalDateTime cutoff);
}
