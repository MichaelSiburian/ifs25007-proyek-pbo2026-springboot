package org.delcom.ifs25007springbootdelshare.usecase;

import org.delcom.ifs25007springbootdelshare.domain.entity.Loan;

/** Pembantu tes: isi QR yang ditunjukkan peminjam untuk satu pinjaman (serah-terima atau pengembalian). */
final class QrCodes {

    private QrCodes() {}

    static String of(Fx fx, Loan loan) {
        return fx.loanUc.ticket(loan.borrowerId(), loan.id()).orElseThrow().payload();
    }
}
