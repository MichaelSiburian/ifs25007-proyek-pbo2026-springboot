package org.delcom.ifs25007springbootdelshare.adapter.ai;

import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.domain.port.IAiProvider;

/** Dipakai saat tidak ada penyedia AI yang dikonfigurasi, supaya aplikasi tetap berjalan tanpa kunci API. */
public class UnavailableAiProvider implements IAiProvider {

    @Override
    public boolean configured() {
        return false;
    }

    @Override
    public String name() {
        return "none";
    }

    @Override
    public AiResponse generate(AiRequest request) {
        throw new DomainException("Layanan AI belum dikonfigurasi.");
    }
}
