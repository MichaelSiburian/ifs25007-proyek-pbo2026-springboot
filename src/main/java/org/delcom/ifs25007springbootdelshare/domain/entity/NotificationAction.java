package org.delcom.ifs25007springbootdelshare.domain.entity;

public enum NotificationAction {
    ACTIVITY("Aktivitas"),
    CHAT("Chat"),
    REPORT("Laporan"),
    NONE("Tidak ada");

    private final String label;

    NotificationAction(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
