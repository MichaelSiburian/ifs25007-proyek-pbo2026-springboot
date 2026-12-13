package org.delcom.ifs25007springbootdelshare.domain.entity;

public enum MessageKind {
    TEXT("Teks"),
    IMAGE("Foto"),
    FILE("Dokumen"),
    QR("QR Code"),
    OK("Permintaan diterima");

    private final String label;

    MessageKind(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
