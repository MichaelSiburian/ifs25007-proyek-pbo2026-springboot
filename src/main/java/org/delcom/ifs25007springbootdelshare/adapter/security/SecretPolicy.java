package org.delcom.ifs25007springbootdelshare.adapter.security;

import java.util.UUID;
import java.util.function.Consumer;

/**
 * Aturan kunci penanda tangan cookie "ingat saya" (APP_SECRET).
 *
 * <p>Kosong tetap diizinkan (kunci acak per start, cookie lama gugur tiap restart) tetapi diperingatkan. Terisi namun
 * pendek ditolak. Nilai kunci tidak pernah ikut ditulis ke pesan atau log.
 */
public final class SecretPolicy {

    public static final int MIN_LENGTH = 32;

    private SecretPolicy() {
    }

    public static String resolve(String configured, Consumer<String> warn) {
        if (configured == null || configured.isBlank()) {
            warn.accept("APP_SECRET kosong: memakai kunci acak yang berganti setiap start, sehingga cookie "
                    + "\"ingat saya\" gugur setiap aplikasi di-restart. Isi APP_SECRET (minimal " + MIN_LENGTH
                    + " karakter) di lingkungan produksi.");
            return UUID.randomUUID() + UUID.randomUUID().toString();
        }
        if (configured.length() < MIN_LENGTH) {
            throw new IllegalStateException("APP_SECRET terlalu pendek: minimal " + MIN_LENGTH + " karakter (saat ini "
                    + configured.length() + ").");
        }
        return configured;
    }
}
