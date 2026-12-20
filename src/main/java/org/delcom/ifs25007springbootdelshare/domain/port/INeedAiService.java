package org.delcom.ifs25007springbootdelshare.domain.port;

import java.util.List;

/** Layanan AI yang menyusun daftar barang yang mungkin dibutuhkan mahasiswa. */
public interface INeedAiService {

    List<NeedSuggestion> suggest(NeedQuery query);

    /**
     * Kebutuhan yang diajukan ke AI. userId hanya untuk pembatasan laju dan audit; tidak pernah dikirim ke model.
     */
    record NeedQuery(String prodi, String angkatan, List<String> courses, String story, String neededWhen,
            Integer userId) {

        public NeedQuery(String prodi, String angkatan, List<String> courses, String story, String neededWhen) {
            this(prodi, angkatan, courses, story, neededWhen, null);
        }
    }

    /** Satu barang yang disarankan AI beserta alasannya. */
    record NeedSuggestion(String name, String reason) {}
}
