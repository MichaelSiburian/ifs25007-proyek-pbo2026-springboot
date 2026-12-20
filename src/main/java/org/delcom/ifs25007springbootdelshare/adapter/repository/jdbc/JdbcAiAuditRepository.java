package org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc;

import org.delcom.ifs25007springbootdelshare.domain.repository.IAiAuditRepository;
import java.time.LocalDateTime;

public class JdbcAiAuditRepository implements IAiAuditRepository {

    private final Jdbc jdbc;

    public JdbcAiAuditRepository(Jdbc jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void record(AiAuditEntry e) {
        jdbc.update("insert into ai_audit_log (user_id, purpose, provider, status, input_tokens, output_tokens,"
                + " latency_ms, created_at) values (?, ?, ?, ?, ?, ?, ?, ?)", e.userId(), e.purpose(), e.provider(),
                e.status(), e.inputTokens(), e.outputTokens(), e.latencyMs(), e.createdAt());
    }

    @Override
    public int deleteOlderThan(LocalDateTime cutoff) {
        return jdbc.update("delete from ai_audit_log where created_at < ?", cutoff);
    }
}
