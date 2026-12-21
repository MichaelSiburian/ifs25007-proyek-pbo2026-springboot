package org.delcom.ifs25007springbootdelshare.domain.port;

import org.delcom.ifs25007springbootdelshare.domain.academic.CurriculumEntry;
import java.util.List;
import java.util.Optional;

/** Katalog kurikulum program studi yang dibundel dengan aplikasi. */
public interface ICurriculumCatalog {

    /** Mencari berdasarkan nama program studi apa adanya (mis. "S1 Informatika"); kosong bila tidak dikenal. */
    Optional<CurriculumEntry> find(String prodi);

    /** Seluruh berkas yang dibaca, valid maupun tidak, terurut menurut slug. */
    List<CurriculumEntry> all();

    /** Normalisasi nama prodi atau nama berkas: huruf kecil, hanya huruf dan angka. */
    static String slug(String name) {
        return name == null ? "" : name.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }
}
