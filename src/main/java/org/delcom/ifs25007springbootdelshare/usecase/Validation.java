package org.delcom.ifs25007springbootdelshare.usecase;

import org.delcom.ifs25007springbootdelshare.domain.exception.ValidationException;
import java.util.regex.Pattern;

/** Aturan validasi input yang dipakai bersama beberapa use case. */
final class Validation {

    static final int MIN_PASSWORD = 8;
    private static final Pattern NIM = Pattern.compile("^[0-9A-Za-z]{7,12}$");
    private static final Pattern WHATSAPP = Pattern.compile("^(08|\\+?628)\\d{7,11}$");
    private static final Pattern EMAIL = Pattern.compile("^\\S+@\\S+\\.\\S+$");
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_.]{3,30}$");

    private Validation() {}

    static boolean blank(String value) {
        return value == null || value.isBlank();
    }

    /** Semua nilai terisi: tidak null dan, bila teks, tidak kosong. */
    static boolean filled(Object... values) {
        for (Object v : values) {
            if (v == null || v instanceof String s && s.isBlank()) {
                return false;
            }
        }
        return true;
    }

    static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    static String normalizePhone(String value) {
        return clean(value).replaceAll("[\\s-]", "");
    }

    static void required(boolean ok, String message) {
        if (!ok) {
            throw new ValidationException(message);
        }
    }

    static void nim(String value) {
        required(NIM.matcher(value).matches(), "NIM tidak valid (contoh: 11S25007).");
    }

    static void whatsapp(String value) {
        required(WHATSAPP.matcher(value).matches(), "Nomor WhatsApp tidak valid.");
    }

    static void email(String value) {
        required(EMAIL.matcher(value).matches(), "Format email tidak valid.");
    }

    static void username(String value) {
        required(USERNAME.matcher(value).matches(),
                "Username 3-30 karakter: huruf, angka, titik, atau garis bawah.");
    }

    static void password(String value, String message) {
        required(value != null && value.length() >= MIN_PASSWORD, message);
    }
}
