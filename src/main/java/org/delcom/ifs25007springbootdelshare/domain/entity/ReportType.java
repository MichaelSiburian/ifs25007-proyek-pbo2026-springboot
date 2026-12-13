package org.delcom.ifs25007springbootdelshare.domain.entity;

public enum ReportType {
    RUSAK("Rusak"),
    HILANG("Hilang");

    private final String label;

    ReportType(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
