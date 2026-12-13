package org.delcom.ifs25007springbootdelshare.usecase;

import org.delcom.ifs25007springbootdelshare.domain.entity.Item;
import org.delcom.ifs25007springbootdelshare.domain.entity.Loan;
import java.util.Locale;

/** Kode serah-terima dan pengembalian yang dimuat pada QR Code. */
public final class LoanCodes {

    private LoanCodes() {}

    public static String itemCode(Item item) {
        return "#DEL-1532" + String.format("%03d", item.id()) + "-99EX";
    }

    public static String returnCode(Loan loan) {
        return "#DS-" + String.format("%04d", loan.id()) + "-RET";
    }

    /** Isi QR serah-terima: DELSHARE|PICK|idPinjam|kodeBarang. */
    public static String pickupPayload(Loan loan, Item item) {
        return "DELSHARE|PICK|" + loan.id() + "|" + itemCode(item);
    }

    /** Isi QR pengembalian: DELSHARE|RET|idPinjam|kodeKembali. */
    public static String returnPayload(Loan loan) {
        return "DELSHARE|RET|" + loan.id() + "|" + returnCode(loan);
    }

    /** Menyamakan kode hasil pindai/ketik: boleh berupa isi QR penuh, boleh tanpa tanda #. */
    public static String normalize(String scanned) {
        String v = scanned == null ? "" : scanned.trim();
        int bar = v.lastIndexOf('|');
        if (bar >= 0) {
            v = v.substring(bar + 1);
        }
        return v.toUpperCase(Locale.ROOT).replace("#", "");
    }
}
