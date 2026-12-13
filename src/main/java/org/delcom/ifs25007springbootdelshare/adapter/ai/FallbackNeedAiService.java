package org.delcom.ifs25007springbootdelshare.adapter.ai;

import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.domain.port.INeedAiService;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Memakai layanan AI utama; bila gagal, jatuh ke penyusun berbasis aturan agar fitur tetap berjalan. */
public class FallbackNeedAiService implements INeedAiService {

    private static final Logger LOG = Logger.getLogger(FallbackNeedAiService.class.getName());

    private final INeedAiService primary;
    private final INeedAiService fallback;

    public FallbackNeedAiService(INeedAiService primary, INeedAiService fallback) {
        this.primary = primary;
        this.fallback = fallback;
    }

    @Override
    public List<NeedSuggestion> suggest(NeedQuery query) {
        try {
            return primary.suggest(query);
        } catch (DomainException e) {
            LOG.log(Level.WARNING, "AI utama gagal, memakai aturan cadangan: {0}", e.getMessage());
            return fallback.suggest(query);
        }
    }
}
