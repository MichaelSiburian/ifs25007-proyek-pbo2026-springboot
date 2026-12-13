package org.delcom.ifs25007springbootdelshare.domain.entity;

public enum ContributionTag {
    PENGGUNA_BARU("Pengguna baru"),
    KEDUA_KALI("kedua kali"),
    KETIGA_KALI("ketiga kali"),
    KE_N_KALI("ke-%d kali"),
    DIBERIKAN("Diberikan"),
    BARANG_SAMA("Barang sama hari ini"),
    BATAS_HARIAN("Batas harian");

    private final String label;

    ContributionTag(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
