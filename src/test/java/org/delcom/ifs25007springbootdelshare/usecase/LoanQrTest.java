package org.delcom.ifs25007springbootdelshare.usecase;

import static org.delcom.ifs25007springbootdelshare.usecase.Asserts.msg;
import static org.junit.jupiter.api.Assertions.*;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.usecase.LoanUseCase.QrTicket;
import org.delcom.ifs25007springbootdelshare.usecase.LoanUseCase.ScanMode;
import org.junit.jupiter.api.Test;

/** Setiap pinjaman punya QR rahasia sendiri; kode publik barang tidak bisa dipakai untuk memalsukan serah-terima. */
class LoanQrTest {

    private static final String PRETTY = "[A-HJ-NP-Z2-9]{5}-[A-HJ-NP-Z2-9]{5}";

    private final Fx fx = new Fx();

    @Test
    void identicalItemsHaveDifferentIdsAndEachLoanHasItsOwnQr() {
        Item first = fx.item(fx.owner, "Palu", ShareMethod.DIPINJAMKAN);
        Item twin = fx.item(fx.owner, "Palu", ShareMethod.DIPINJAMKAN); // nama, kategori, pemilik sama persis
        assertNotEquals(first.id(), twin.id());
        assertNotEquals(LoanCodes.itemCode(first), LoanCodes.itemCode(twin));

        Loan a = fx.loanUc.request(fx.borrower.id(), fx.borrowCmd(first));
        Loan b = fx.loanUc.request(fx.borrower.id(), fx.borrowCmd(twin));
        fx.loanUc.decide(fx.owner.id(), a.id(), true);
        fx.loanUc.decide(fx.owner.id(), b.id(), true);

        QrTicket ta = fx.loanUc.ticket(fx.borrower.id(), a.id()).orElseThrow();
        QrTicket tb = fx.loanUc.ticket(fx.borrower.id(), b.id()).orElseThrow();
        assertNotEquals(ta.payload(), tb.payload());
        assertTrue(ta.code().matches(PRETTY), ta.code());
        assertEquals("DELSHARE|PICK|" + a.id() + "|" + LoanCodes.normalize(ta.code()), ta.payload());
        // dipanggil lagi: kode yang sama, tidak dibuat ulang
        assertEquals(ta, fx.loanUc.ticket(fx.borrower.id(), a.id()).orElseThrow());
    }

    @Test
    void manyLoansNeverShareACode() {
        Set<String> seen = new HashSet<>();
        for (int n = 0; n < 200; n++) {
            assertTrue(seen.add(LoanCodes.newCode()));
        }
    }

    @Test
    void returnQrAppearsOnlyAfterPickupAndIsAlsoStable() {
        Item item = fx.item(fx.owner, "Bor", ShareMethod.DIPINJAMKAN);
        Loan loan = fx.loanUc.request(fx.borrower.id(), fx.borrowCmd(item));
        fx.loanUc.decide(fx.owner.id(), loan.id(), true);
        String pickup = QrCodes.of(fx, loan);
        fx.loanUc.confirm(fx.owner.id(), loan.id(), ScanMode.PICKUP, pickup);

        QrTicket back = fx.loanUc.ticket(fx.borrower.id(), loan.id()).orElseThrow();
        assertTrue(back.payload().startsWith("DELSHARE|RET|" + loan.id() + "|"));
        assertTrue(back.code().matches(PRETTY));
        assertEquals(back, fx.loanUc.ticket(fx.borrower.id(), loan.id()).orElseThrow());
        assertNotEquals(pickup, back.payload());

        // QR serah-terima yang sudah terpakai tidak bisa dipakai lagi
        msg("Status transaksi tidak sesuai untuk pemindaian ini.",
                () -> fx.loanUc.confirm(fx.owner.id(), loan.id(), ScanMode.PICKUP, pickup));
        fx.loanUc.confirm(fx.owner.id(), loan.id(), ScanMode.RETURN, back.payload());
        assertTrue(fx.loanUc.ticket(fx.borrower.id(), loan.id()).isEmpty()); // sudah selesai
    }

    @Test
    void onlyTheBorrowerGetsAQrAndOnlyWhenOneIsNeeded() {
        Item item = fx.item(fx.owner, "Gergaji", ShareMethod.DIPINJAMKAN);
        Loan loan = fx.loanUc.request(fx.borrower.id(), fx.borrowCmd(item));
        assertEquals(Optional.empty(), fx.loanUc.ticket(fx.borrower.id(), loan.id())); // masih menunggu
        fx.loanUc.decide(fx.owner.id(), loan.id(), true);
        assertEquals(Optional.empty(), fx.loanUc.ticket(fx.owner.id(), loan.id())); // pemilik tidak boleh melihat kodenya
        assertEquals(Optional.empty(), fx.loanUc.ticket(fx.other.id(), loan.id()));
        assertTrue(fx.loanUc.ticket(fx.borrower.id(), loan.id()).isPresent());
    }

    @Test
    void publicItemIdAndOtherLoansCodesCannotConfirmHandover() {
        Item item = fx.item(fx.owner, "Tang", ShareMethod.DIPINJAMKAN);
        Item other = fx.item(fx.owner, "Obeng", ShareMethod.DIPINJAMKAN);
        Loan mine = fx.loanUc.request(fx.borrower.id(), fx.borrowCmd(item));
        Loan theirs = fx.loanUc.request(fx.other.id(), fx.borrowCmd(other));
        fx.loanUc.decide(fx.owner.id(), mine.id(), true);
        fx.loanUc.decide(fx.owner.id(), theirs.id(), true);
        String mismatch = "QR tidak cocok dengan transaksi ini.";

        // sebelum peminjam membuka QR-nya belum ada kode sama sekali, jadi apa pun yang diketik ditolak
        msg(mismatch, () -> fx.loanUc.confirm(fx.owner.id(), mine.id(), ScanMode.PICKUP, LoanCodes.itemCode(item)));
        fx.loanUc.ticket(fx.borrower.id(), mine.id());
        // kode barang yang tampil publik tidak berguna
        msg(mismatch, () -> fx.loanUc.confirm(fx.owner.id(), mine.id(), ScanMode.PICKUP, LoanCodes.itemCode(item)));
        // QR milik pinjaman lain tidak berguna
        msg(mismatch, () -> fx.loanUc.confirm(fx.owner.id(), mine.id(), ScanMode.PICKUP, QrCodes.of(fx, theirs)));
        assertEquals(LoanStatus.DISETUJUI, fx.loans.findById(mine.id()).orElseThrow().status());
        // QR yang benar diterima
        assertEquals(LoanStatus.SEDANG_DIPINJAM,
                fx.loanUc.confirm(fx.owner.id(), mine.id(), ScanMode.PICKUP, QrCodes.of(fx, mine)).loan().status());
    }

    // ---------- database sungguhan (H2): kolom terpetakan dan kode harus unik ----------
    @Test
    void codesArePersistedAndMustBeUnique() {
        LoanAtomicityTest.Db db = new LoanAtomicityTest.Db();
        Item one = db.item("Kabel");
        Item two = db.item("Kabel");
        Loan a = db.uc.request(db.a.id(), db.cmd(one));
        Loan b = db.uc.request(db.b.id(), db.cmd(two));
        db.uc.decide(db.owner.id(), a.id(), true);
        db.uc.decide(db.owner.id(), b.id(), true);

        QrTicket ta = db.uc.ticket(db.a.id(), a.id()).orElseThrow();
        db.uc.ticket(db.b.id(), b.id());

        Loan stored = db.r.loans().findById(a.id()).orElseThrow();
        assertEquals(LoanCodes.normalize(ta.code()), stored.pickupCode());
        assertNull(stored.returnCode());
        Loan other = db.r.loans().findById(b.id()).orElseThrow();
        assertThrows(DomainException.class, () -> db.r.loans().save(other.withPickupCode(stored.pickupCode())));
    }
}
