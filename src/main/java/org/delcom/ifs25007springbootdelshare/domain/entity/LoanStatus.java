package org.delcom.ifs25007springbootdelshare.domain.entity;

public enum LoanStatus {
    MENUNGGU_PERSETUJUAN("Menunggu persetujuan"),
    DISETUJUI("Disetujui"),
    SEDANG_DIPINJAM("Sedang dipinjam"),
    SELESAI("Selesai"),
    DITOLAK("Ditolak"),
    DIBATALKAN("Dibatalkan");

    private final String label;

    LoanStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** Transaksi yang masih berjalan (belum selesai/ditolak/dibatalkan). */
    public boolean isActive() {
        return this == MENUNGGU_PERSETUJUAN || this == DISETUJUI || this == SEDANG_DIPINJAM;
    }
}
