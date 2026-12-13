package org.delcom.ifs25007springbootdelshare.domain.entity;

public enum ReportStatus {
    DITERIMA("Diterima"),
    DITINJAU("Ditinjau"),
    SELESAI("Selesai");

    private final String label;

    ReportStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
