package org.delcom.ifs25007springbootdelshare.domain.entity;

public enum ShareMethod {
    DIPINJAMKAN("Dipinjamkan"),
    DIBERIKAN("Diberikan");

    private final String label;

    ShareMethod(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
