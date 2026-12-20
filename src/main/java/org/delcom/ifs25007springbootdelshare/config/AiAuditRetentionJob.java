package org.delcom.ifs25007springbootdelshare.config;

import org.delcom.ifs25007springbootdelshare.domain.repository.IAiAuditRepository;
import org.springframework.scheduling.annotation.Scheduled;
import java.time.Clock;
import java.time.LocalDateTime;

/** Menghapus catatan audit AI yang melewati masa simpan (bawaan 90 hari, AI_AUDIT_RETENTION_DAYS). */
public class AiAuditRetentionJob {

    private static final long ONE_DAY_MS = 86_400_000L;

    private final IAiAuditRepository audit;
    private final Clock clock;
    private final int retentionDays;

    public AiAuditRetentionJob(IAiAuditRepository audit, Clock clock, int retentionDays) {
        this.audit = audit;
        this.clock = clock;
        this.retentionDays = retentionDays;
    }

    @Scheduled(fixedDelay = ONE_DAY_MS, initialDelay = 300_000L)
    public int run() {
        return audit.deleteOlderThan(LocalDateTime.now(clock).minusDays(retentionDays));
    }
}
