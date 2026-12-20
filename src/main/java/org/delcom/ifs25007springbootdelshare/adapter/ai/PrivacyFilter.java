package org.delcom.ifs25007springbootdelshare.adapter.ai;

import java.util.regex.Pattern;

/**
 * Menyamarkan data pribadi dan rahasia pada teks yang akan dikirim ke penyedia AI. Ini lapisan tambahan: sumber
 * utama perlindungan tetap DTO daftar-putih (hanya teks yang sengaja disusun untuk AI yang dikirim).
 */
public final class PrivacyFilter {

    // Urutan penting: rahasia dulu, lalu email, nomor telepon, NIM, baru angka panjang lainnya.
    private static final Pattern SECRET = Pattern.compile(
            "(?i)(bearer\\s+[A-Za-z0-9._~+/=-]{8,}|AIza[0-9A-Za-z_-]{20,}|\\bsk-[A-Za-z0-9_-]{16,})");
    private static final Pattern EMAIL = Pattern.compile("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}");
    private static final Pattern PHONE = Pattern.compile(
            "(?<![\\w])(?:\\+62|62|0)[\\s.-]?8\\d{1,3}(?:[\\s.-]?\\d{2,5}){2,3}(?!\\d)");
    private static final Pattern NIM = Pattern.compile("(?i)\\b(?:\\d{2}[a-z]\\d{5}|ifs\\d{5})\\b");
    private static final Pattern LONG_NUMBER = Pattern.compile("(?<!\\d)\\d{10,}(?!\\d)");

    private PrivacyFilter() {}

    public static String redact(String text) {
        String t = SECRET.matcher(text).replaceAll("[rahasia]");
        t = EMAIL.matcher(t).replaceAll("[email]");
        t = PHONE.matcher(t).replaceAll("[telepon]");
        t = NIM.matcher(t).replaceAll("[nim]");
        return LONG_NUMBER.matcher(t).replaceAll("[nomor]");
    }
}
