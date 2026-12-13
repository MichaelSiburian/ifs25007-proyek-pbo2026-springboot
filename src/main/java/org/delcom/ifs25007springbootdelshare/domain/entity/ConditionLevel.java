package org.delcom.ifs25007springbootdelshare.domain.entity;

public enum ConditionLevel {
    BAIK("Baik"),
    LECET_RINGAN("Lecet ringan"),
    RUSAK("Rusak");

    private final String label;

    ConditionLevel(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
