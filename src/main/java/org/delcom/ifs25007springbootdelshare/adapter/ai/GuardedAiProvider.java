package org.delcom.ifs25007springbootdelshare.adapter.ai;

import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.domain.port.IAiProvider;
import org.delcom.ifs25007springbootdelshare.domain.repository.IAiAuditRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.IAiAuditRepository.AiAuditEntry;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Logger;

/**
 * Pembungkus penyedia AI yang menegakkan kebijakan: pembatasan laju, penyamaran data pribadi pada pesan pengguna,
 * dan pencatatan audit (hanya metadata). Kegagalan menulis audit tidak menggagalkan jawaban AI.
 */
public class GuardedAiProvider implements IAiProvider {

    private static final Logger LOG = Logger.getLogger(GuardedAiProvider.class.getName());

    private final IAiProvider delegate;
    private final AiRateLimiter limiter;
    private final IAiAuditRepository audit;
    private final Clock clock;

    public GuardedAiProvider(IAiProvider delegate, AiRateLimiter limiter, IAiAuditRepository audit, Clock clock) {
        this.delegate = delegate;
        this.limiter = limiter;
        this.audit = audit;
        this.clock = clock;
    }

    @Override
    public boolean configured() {
        return delegate.configured();
    }

    @Override
    public String name() {
        return delegate.name();
    }

    @Override
    public AiResponse generate(AiRequest request) {
        long start = clock.millis();
        if (!limiter.tryAcquire(request.userId())) {
            record(request, "RATE_LIMITED", 0, 0, start);
            throw new DomainException("Batas pemakaian AI tercapai. Coba lagi nanti.");
        }
        try {
            AiResponse response = delegate.generate(redacted(request));
            record(request, "OK", response.inputTokens(), response.outputTokens(), start);
            return response;
        } catch (DomainException e) {
            record(request, "ERROR", 0, 0, start);
            throw e;
        } catch (RuntimeException e) {
            record(request, "ERROR", 0, 0, start);
            throw new DomainException("Layanan AI tidak dapat memproses permintaan.", e);
        }
    }

    private static AiRequest redacted(AiRequest r) {
        List<AiMessage> messages = r.messages().stream()
                .map(m -> new AiMessage(m.role(), PrivacyFilter.redact(m.text())))
                .toList();
        return new AiRequest(r.purpose(), r.userId(), r.systemPrompt(), messages, r.temperature(), r.json());
    }

    private void record(AiRequest r, String status, int in, int out, long start) {
        try {
            audit.record(new AiAuditEntry(r.userId(), r.purpose(), delegate.name(), status, in, out,
                    clock.millis() - start, LocalDateTime.now(clock)));
        } catch (RuntimeException e) {
            LOG.warning("Catatan audit AI gagal ditulis (" + e.getClass().getSimpleName() + ").");
        }
    }
}
