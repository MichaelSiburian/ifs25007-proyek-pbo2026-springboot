package org.delcom.ifs25007springbootdelshare.domain.academic;

/**
 * Hasil pemuatan satu berkas kurikulum. Berkas yang tidak lolos validasi tidak membawa kurikulum, hanya alasan
 * (mis. "belum tersedia: ..."); isinya tidak pernah ditebak.
 *
 * @param slug nama program studi yang sudah dinormalisasi (huruf kecil, tanpa spasi dan tanda baca)
 * @param curriculum null bila tidak valid
 * @param reason null bila valid
 */
public record CurriculumEntry(String slug, Curriculum curriculum, String reason) {

    public static CurriculumEntry valid(String slug, Curriculum curriculum) {
        return new CurriculumEntry(slug, curriculum, null);
    }

    public static CurriculumEntry invalid(String slug, String reason) {
        return new CurriculumEntry(slug, null, reason);
    }

    public boolean available() {
        return curriculum != null;
    }
}
