package org.delcom.ifs25007springbootdelshare.usecase;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Locale;
import org.delcom.ifs25007springbootdelshare.domain.entity.Item;
import org.delcom.ifs25007springbootdelshare.domain.entity.Loan;

/**
 * Kode yang dimuat pada QR serah-terima dan pengembalian.
 *
 * <p>ID barang ({@link #itemCode}) hanya label yang bisa dibaca orang dan ditampilkan di mana-mana; tidak ada
 * gunanya untuk verifikasi. Yang diverifikasi adalah kode rahasia acak milik satu pinjaman ({@link #newCode}),
 * yang hanya ditampilkan di layar peminjam.
 */
public final class LoanCodes {

    /** Tanpa 0/O dan 1/I supaya aman diketik ulang. */
    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    static final int CODE_LENGTH = 10;
    private static final SecureRandom RANDOM = new SecureRandom();

    private LoanCodes() {}

    /** ID barang yang unik, diambil dari nomor yang diberikan database, mis. DEL-000007. */
    public static String itemCode(Item item) {
        return String.format("DEL-%06d", item.id());
    }

    /** Kode rahasia acak 10 karakter (50 bit) untuk satu QR. */
    public static String newCode() {
        StringBuilder code = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return code.toString();
    }

    /** Kode untuk dibaca/diketik orang: dua kelompok lima karakter, mis. K7QWM-4TX2E. */
    public static String pretty(String code) {
        return code.substring(0, CODE_LENGTH / 2) + "-" + code.substring(CODE_LENGTH / 2);
    }

    /** Isi QR serah-terima: DELSHARE|PICK|idPinjam|kodeRahasia. */
    public static String pickupPayload(Loan loan) {
        return "DELSHARE|PICK|" + loan.id() + "|" + loan.pickupCode();
    }

    /** Isi QR pengembalian: DELSHARE|RET|idPinjam|kodeRahasia. */
    public static String returnPayload(Loan loan) {
        return "DELSHARE|RET|" + loan.id() + "|" + loan.returnCode();
    }

    /** Menyamakan kode hasil pindai/ketik: boleh isi QR penuh, boleh dengan tanda hubung, spasi, atau huruf kecil. */
    public static String normalize(String scanned) {
        String v = scanned == null ? "" : scanned.trim();
        int bar = v.lastIndexOf('|');
        if (bar >= 0) {
            v = v.substring(bar + 1);
        }
        return v.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]", "");
    }

    /** Apakah hasil pindai/ketik cocok dengan kode pinjaman ini? Kode yang belum pernah dibuat tidak cocok dengan apa pun. */
    public static boolean matches(String scanned, String expected) {
        return expected != null && MessageDigest.isEqual(normalize(scanned).getBytes(StandardCharsets.UTF_8),
                normalize(expected).getBytes(StandardCharsets.UTF_8));
    }
}
