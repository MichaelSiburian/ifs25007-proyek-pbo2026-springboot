package org.delcom.ifs25007springbootdelshare.domain.port;

import java.util.List;

/** Layanan AI yang menyusun daftar barang yang mungkin dibutuhkan mahasiswa. */
public interface INeedAiService {

    List<NeedSuggestion> suggest(NeedQuery query);

    /** Kebutuhan yang diajukan ke AI. */
    record NeedQuery(String prodi, String angkatan, List<String> courses, String story, String neededWhen) {}

    /** Satu barang yang disarankan AI beserta alasannya. */
    record NeedSuggestion(String name, String reason) {}
}
