package org.delcom.ifs25007springbootdelshare.domain.entity;

public enum CheckPhase {
    OUT("Saat diambil"),
    IN("Saat dikembalikan");

    private final String label;

    CheckPhase(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
