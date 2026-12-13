package org.delcom.ifs25007springbootdelshare.domain.entity;

public enum ItemStatus {
    TERSEDIA("Tersedia"),
    MENUNGGU("Menunggu"),
    DIPINJAMKAN("Dipinjamkan"),
    DIBERIKAN("Diberikan");

    private final String label;

    ItemStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
