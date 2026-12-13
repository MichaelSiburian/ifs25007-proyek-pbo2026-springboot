package org.delcom.ifs25007springbootdelshare.domain.entity;

public enum Role {
    ADMIN("Admin"),
    USER("Mahasiswa");

    private final String label;

    Role(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
