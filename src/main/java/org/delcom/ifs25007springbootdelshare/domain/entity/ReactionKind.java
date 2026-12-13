package org.delcom.ifs25007springbootdelshare.domain.entity;

public enum ReactionKind {
    LIKE("Suka"),
    FAVORITE("Favorit");

    private final String label;

    ReactionKind(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
