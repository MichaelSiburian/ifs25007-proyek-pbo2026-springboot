package org.delcom.ifs25007springbootdelshare.domain.entity;

public enum Category {
    AKADEMIK("Akademik", "📚"),
    ELEKTRONIK("Elektronik", "🔌"),
    PAKAIAN("Pakaian", "👕"),
    LAINNYA("Lainnya", "📦");

    private final String label;
    private final String emoji;

    Category(String label, String emoji) {
        this.label = label;
        this.emoji = emoji;
    }

    public String label() {
        return label;
    }

    public String emoji() {
        return emoji;
    }
}
