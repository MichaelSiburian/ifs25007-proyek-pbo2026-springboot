package org.delcom.ifs25007springbootdelshare.domain.port;

import org.delcom.ifs25007springbootdelshare.domain.entity.GoogleProfile;
import java.util.Optional;

/** Verifikasi ID token "Masuk dengan Google" (lewat Firebase Authentication). Kosong bila token tidak sah. */
public interface IGoogleIdentity {

    /** True bila konfigurasi Firebase (project ID + Web API key) sudah diisi sehingga tombol Google dapat dipakai. */
    boolean enabled();

    /** Konfigurasi web Firebase (JSON: apiKey, authDomain, projectId, appId) untuk skrip klien; "{}" bila belum diisi. */
    String webConfig();

    Optional<GoogleProfile> verify(String idToken);
}
