package org.delcom.ifs25007springbootdelshare.usecase;

import static org.delcom.ifs25007springbootdelshare.usecase.Asserts.msg;
import static org.delcom.ifs25007springbootdelshare.usecase.Asserts.thrown;
import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.exception.*;
import org.delcom.ifs25007springbootdelshare.usecase.LoanUseCase.*;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class LoanFlowTest {

    private final Fx fx = new Fx();
    private final LocalDate today = LocalDate.now(fx.clock);

    private Item lend() {
        return fx.item(fx.owner, "Kalkulator", ShareMethod.DIPINJAMKAN);
    }

    private BorrowCommand with(Item i, String name, String nim, String wa, LocalDate s, LocalDate e) {
        return new BorrowCommand(i.id(), name, nim, "S1", "2025", wa, s, e);
    }

    @Test
    void requestCreatesPendingLoanAndNotifiesOwner() {
        Item i = lend();
        Loan l = fx.loanUc.request(fx.borrower.id(), fx.borrowCmd(i));
        assertEquals(LoanStatus.MENUNGGU_PERSETUJUAN, l.status());
        assertEquals(ItemStatus.MENUNGGU, fx.items.findById(i.id()).orElseThrow().status());
        assertEquals("Permintaan peminjaman baru", fx.notes(fx.owner).get(0).title());
        assertTrue(fx.notes(fx.owner).get(0).text().contains("meminjam Kalkulator"));
        // item yang sedang dipinjam: status tidak berubah saat ada antrean baru
        Item busy = lend();
        fx.items.save(busy.withStatus(ItemStatus.DIPINJAMKAN, java.time.LocalDateTime.now(fx.clock)));
        fx.loanUc.request(fx.other.id(), fx.borrowCmd(busy));
        assertEquals(ItemStatus.DIPINJAMKAN, fx.items.findById(busy.id()).orElseThrow().status());
        // permintaan barang gratis
        Item gift = fx.item(fx.owner, "Buku", ShareMethod.DIBERIKAN);
        fx.loanUc.request(fx.borrower.id(), fx.borrowCmd(gift));
        assertEquals("Permintaan barang baru", fx.notes(fx.owner).get(0).title());
        assertTrue(fx.notes(fx.owner).get(0).text().contains("meminta Buku"));
    }

    @Test
    void requestValidations() {
        Item i = lend();
        msg("Barang ini sudah tidak tersedia.", () -> fx.loanUc.request(fx.borrower.id(), new BorrowCommand(999, "a", "b", "c", "d", "e", today, today)));
        msg("Ini barang milikmu sendiri.", () -> fx.loanUc.request(fx.owner.id(), fx.borrowCmd(i)));
        msg("Semua kolom bertanda * wajib diisi.", () -> fx.loanUc.request(fx.borrower.id(), with(i, "", "11S25021", "0812345678", today, today)));
        msg("Semua kolom bertanda * wajib diisi.", () -> fx.loanUc.request(fx.borrower.id(), with(i, "A", "11S25021", "0812345678", null, today)));
        msg("Semua kolom bertanda * wajib diisi.", () -> fx.loanUc.request(fx.borrower.id(), with(i, "A", "11S25021", "0812345678", today, null)));
        msg("NIM tidak valid (contoh: 11S25007).", () -> fx.loanUc.request(fx.borrower.id(), with(i, "A", "1", "08123456789", today, today)));
        msg("Nomor WhatsApp tidak valid.", () -> fx.loanUc.request(fx.borrower.id(), with(i, "A", "11S25021", "99", today, today)));
        msg("Tanggal selesai tidak boleh sebelum tanggal mulai.", () -> fx.loanUc.request(fx.borrower.id(), with(i, "A", "11S25021", "08123456789", today.plusDays(1), today)));
        msg("Tanggal mulai tidak boleh sebelum hari ini.", () -> fx.loanUc.request(fx.borrower.id(), with(i, "A", "11S25021", "08123456789", today.minusDays(1), today)));
        msg("Batas peminjaman maksimal 7 hari (dipilih 8 hari).", () -> fx.loanUc.request(fx.borrower.id(), with(i, "A", "11S25021", "08123456789", today, today.plusDays(7))));
        fx.loanUc.request(fx.borrower.id(), fx.borrowCmd(i));
        msg("Kamu sudah mengajukan barang ini.", () -> fx.loanUc.request(fx.borrower.id(), fx.borrowCmd(i)));
        Item gift = fx.item(fx.owner, "G", ShareMethod.DIBERIKAN);
        fx.items.save(gift.withStatus(ItemStatus.DIBERIKAN, java.time.LocalDateTime.now(fx.clock)));
        msg("Barang ini sudah diberikan kepada orang lain.", () -> fx.loanUc.request(fx.other.id(), fx.borrowCmd(gift)));
        fx.moderation.removeByOwner(fx.owner.id(), i.id());
        msg("Barang ini sudah tidak tersedia.", () -> fx.loanUc.checkRequestable(fx.other.id(), i.id()));
    }

    @Test
    void cancelByBorrower() {
        Item i = lend();
        Loan l = fx.loanUc.request(fx.borrower.id(), fx.borrowCmd(i));
        thrown(AccessDeniedException.class, () -> fx.loanUc.cancel(fx.owner.id(), l.id()));
        assertEquals(LoanStatus.DIBATALKAN, fx.loanUc.cancel(fx.borrower.id(), l.id()).status());
        assertEquals(ItemStatus.TERSEDIA, fx.items.findById(i.id()).orElseThrow().status());
        assertEquals("Permintaan dibatalkan", fx.notes(fx.owner).get(0).title());
        msg("Transaksi ini tidak dapat dibatalkan.", () -> fx.loanUc.cancel(fx.borrower.id(), l.id()));
        thrown(EntityNotFoundException.class, () -> fx.loanUc.cancel(fx.borrower.id(), 999));
        // status item bukan MENUNGGU: dibiarkan
        Item busy = lend();
        fx.items.save(busy.withStatus(ItemStatus.DIPINJAMKAN, java.time.LocalDateTime.now(fx.clock)));
        Loan q = fx.loanUc.request(fx.other.id(), fx.borrowCmd(busy));
        fx.loanUc.cancel(fx.other.id(), q.id());
        assertEquals(ItemStatus.DIPINJAMKAN, fx.items.findById(busy.id()).orElseThrow().status());
    }

    @Test
    void approveRejectsOtherPendingAndRejectReleasesItem() {
        Item i = lend();
        Loan a = fx.loanUc.request(fx.borrower.id(), fx.borrowCmd(i));
        Loan b = fx.loanUc.request(fx.other.id(), fx.borrowCmd(i));
        thrown(AccessDeniedException.class, () -> fx.loanUc.decide(fx.borrower.id(), a.id(), true));
        assertEquals(LoanStatus.DISETUJUI, fx.loanUc.decide(fx.owner.id(), a.id(), true).status());
        assertEquals(LoanStatus.DITOLAK, fx.loans.findById(b.id()).orElseThrow().status());
        assertEquals("Permintaan disetujui", fx.notes(fx.borrower).get(0).title());
        assertEquals("Permintaan ditolak", fx.notes(fx.other).get(0).title());
        msg("Permintaan ini sudah diproses.", () -> fx.loanUc.decide(fx.owner.id(), a.id(), true));

        Item j = lend();
        Loan c = fx.loanUc.request(fx.borrower.id(), fx.borrowCmd(j));
        assertEquals(LoanStatus.DITOLAK, fx.loanUc.decide(fx.owner.id(), c.id(), false).status());
        assertEquals(ItemStatus.TERSEDIA, fx.items.findById(j.id()).orElseThrow().status());
        assertTrue(fx.notes(fx.borrower).get(0).text().contains("menolak"));
    }

    @Test
    void fullLendingCycleWithPoints() {
        Item i = lend();
        Loan l = fx.loanUc.request(fx.borrower.id(), fx.borrowCmd(i));
        fx.loanUc.decide(fx.owner.id(), l.id(), true);
        String code = QrCodes.of(fx, l);
        thrown(AccessDeniedException.class, () -> fx.loanUc.confirm(fx.borrower.id(), l.id(), ScanMode.PICKUP, code));
        msg("Pindai atau masukkan kode QR terlebih dahulu.", () -> fx.loanUc.confirm(fx.owner.id(), l.id(), ScanMode.PICKUP, " "));
        msg("QR tidak cocok dengan transaksi ini.", () -> fx.loanUc.confirm(fx.owner.id(), l.id(), ScanMode.PICKUP, "#SALAH"));
        msg("Status transaksi tidak sesuai untuk pemindaian ini.", () -> fx.loanUc.confirm(fx.owner.id(), l.id(), ScanMode.RETURN, QrCodes.of(fx, l)));

        ScanResult pick = fx.loanUc.confirm(fx.owner.id(), l.id(), ScanMode.PICKUP, QrCodes.of(fx, l));
        assertEquals(LoanStatus.SEDANG_DIPINJAM, pick.loan().status());
        assertEquals(ItemStatus.DIPINJAMKAN, fx.items.findById(i.id()).orElseThrow().status());
        assertNotNull(pick.loan().pickedTime());
        assertEquals(2, fx.loanUc.daysLeft(pick.loan()) + 0);
        assertNull(fx.loanUc.daysLeft(l));
        msg("Status transaksi tidak sesuai untuk pemindaian ini.", () -> fx.loanUc.confirm(fx.owner.id(), l.id(), ScanMode.PICKUP, code));
    }

    @Test
    void returnOnTimeAndLateAndRating() {
        Item i = lend();
        Loan l = fx.loanUc.request(fx.borrower.id(), fx.borrowCmd(i));
        fx.loanUc.decide(fx.owner.id(), l.id(), true);
        fx.loanUc.confirm(fx.owner.id(), l.id(), ScanMode.PICKUP, QrCodes.of(fx, l));
        ScanResult back = fx.loanUc.confirm(fx.owner.id(), l.id(), ScanMode.RETURN, QrCodes.of(fx, l).toLowerCase());
        assertEquals(LoanStatus.SELESAI, back.loan().status());
        assertFalse(back.loan().late());
        assertEquals(10, back.points());
        assertEquals(ItemStatus.TERSEDIA, fx.items.findById(i.id()).orElseThrow().status());
        assertTrue(fx.notes(fx.owner).get(0).text().endsWith("+10 poin."));

        msg("Rating tidak tersedia untuk transaksi ini.", () -> fx.loanUc.rate(fx.owner.id(), l.id(), 5));
        msg("Rating harus 1 sampai 5.", () -> fx.loanUc.rate(fx.borrower.id(), l.id(), 6));
        Rating r = fx.loanUc.rate(fx.borrower.id(), l.id(), 4);
        assertEquals(4, r.stars());
        assertEquals("Rating baru", fx.notes(fx.owner).get(0).title());
        assertTrue(fx.notes(fx.owner).get(0).text().contains("★★★★"));
        msg("Rating tidak tersedia untuk transaksi ini.", () -> fx.loanUc.rate(fx.borrower.id(), l.id(), 4));
        assertTrue(fx.loanUc.detail(fx.borrower.id(), l.id()).ratedByBorrower());

        // terlambat
        Item j = lend();
        Loan l2 = fx.loanUc.request(fx.other.id(), fx.borrowCmd(j));
        fx.loanUc.decide(fx.owner.id(), l2.id(), true);
        fx.loanUc.confirm(fx.owner.id(), l2.id(), ScanMode.PICKUP, QrCodes.of(fx, l2));
        fx.clock.advance(Duration.ofDays(5));
        assertEquals(-3, fx.loanUc.daysLeft(fx.loans.findById(l2.id()).orElseThrow()));
        ScanResult late = fx.loanUc.confirm(fx.owner.id(), l2.id(), ScanMode.RETURN, QrCodes.of(fx, l2));
        assertTrue(late.loan().late());
        assertFalse(fx.loanUc.detail(fx.other.id(), l2.id()).ratedByBorrower());
        thrown(EntityNotFoundException.class, () -> fx.loanUc.rate(fx.other.id(), 999, 3));
    }

    @Test
    void giftHandoverCompletesAndRejectsOthers() {
        Item gift = fx.item(fx.owner, "Buku", ShareMethod.DIBERIKAN);
        Loan a = fx.loanUc.request(fx.borrower.id(), fx.borrowCmd(gift));
        Loan b = fx.loanUc.request(fx.other.id(), fx.borrowCmd(gift));
        fx.loanUc.decide(fx.owner.id(), a.id(), true);
        fx.loans.save(fx.loans.findById(b.id()).orElseThrow().withStatus(LoanStatus.DISETUJUI));
        ScanResult r = fx.loanUc.confirm(fx.owner.id(), a.id(), ScanMode.PICKUP, QrCodes.of(fx, a));
        assertEquals(LoanStatus.SELESAI, r.loan().status());
        assertEquals(0, r.points());
        assertFalse(r.loan().late());
        assertEquals(ItemStatus.DIBERIKAN, fx.items.findById(gift.id()).orElseThrow().status());
        assertEquals(LoanStatus.DITOLAK, fx.loans.findById(b.id()).orElseThrow().status());
        assertTrue(fx.notes(fx.borrower).get(0).text().contains("telah diberikan kepadamu"));
        assertEquals(ContributionTag.DIBERIKAN, fx.logs.findByOwnerId(fx.owner.id()).get(0).tag());
    }

    @Test
    void pickupWithoutEndDateUsesGenericDeadlineText() {
        Item i = lend();
        Loan l = fx.loans.save(new Loan(null, i.id(), fx.borrower.id(), fx.owner.id(), today, LoanStatus.DISETUJUI, null, null,
                null, null, null, false, null, false, false, false, java.time.LocalDateTime.now(fx.clock)));
        fx.loanUc.confirm(fx.owner.id(), l.id(), ScanMode.PICKUP, QrCodes.of(fx, l));
        assertTrue(fx.notes(fx.borrower).get(0).text().contains("batas waktu"));
        assertNull(fx.loanUc.daysLeft(fx.loans.findById(l.id()).orElseThrow()));
        fx.clock.advance(Duration.ofDays(1));
        ScanResult back = fx.loanUc.confirm(fx.owner.id(), l.id(), ScanMode.RETURN, QrCodes.of(fx, l));
        assertFalse(back.loan().late());
    }

    @Test
    void zeroPointReturnNotesHaveNoPointText() {
        Item gift = fx.item(fx.owner, "Pulpen", ShareMethod.DIPINJAMKAN);
        for (int n = 0; n < 4; n++) {
            Loan l = fx.loanUc.request(fx.borrower.id(), fx.borrowCmd(gift));
            fx.loanUc.decide(fx.owner.id(), l.id(), true);
            fx.loanUc.confirm(fx.owner.id(), l.id(), ScanMode.PICKUP, QrCodes.of(fx, l));
            fx.loanUc.confirm(fx.owner.id(), l.id(), ScanMode.RETURN, QrCodes.of(fx, l));
            fx.clock.advance(Duration.ofDays(1));
        }
        assertFalse(fx.notes(fx.owner).get(0).text().contains("poin"));
    }

    @Test
    void ownedItemsAndDoneScope() {
        Item i = lend();
        assertEquals(1, fx.loanUc.ownedItems(fx.owner.id(), null).size());
        Loan l = fx.loanUc.request(fx.borrower.id(), fx.borrowCmd(i));
        var pending = fx.loanUc.ownedItems(fx.owner.id(), null).get(0);
        assertEquals(1, pending.pending());
        assertEquals(l.id(), pending.pendingFirst().loan().id());
        fx.loanUc.decide(fx.owner.id(), l.id(), true);
        fx.loanUc.confirm(fx.owner.id(), l.id(), ScanMode.PICKUP, QrCodes.of(fx, l));
        assertEquals(l.id(), fx.loanUc.ownedItems(fx.owner.id(), null).get(0).current().loan().id());
        assertEquals(0, fx.loanUc.activity(fx.owner.id(), Scope.DONE, null).size());
        fx.loanUc.confirm(fx.owner.id(), l.id(), ScanMode.RETURN, QrCodes.of(fx, l));
        var done = fx.loanUc.ownedItems(fx.owner.id(), null).get(0);
        assertEquals(1, done.completed());
        assertEquals(10, done.points());
        assertEquals(1, fx.loanUc.activity(fx.borrower.id(), Scope.DONE, null).size());
        assertEquals(0, fx.loanUc.ownedItems(fx.owner.id(), Category.PAKAIAN).size());
    }

    @Test
    void activityFiltersAndAccess() {
        Item i = lend();
        Item k = fx.item(fx.borrower, "Kamera", ShareMethod.DIPINJAMKAN);
        k = fx.items.save(new Item(k.id(), k.ownerId(), k.name(), Category.AKADEMIK, k.status(), k.method(), 4, 7, "d", "e",
                null, List.of(), false, null, null, null, k.createdAt(), k.updatedAt()));
        Loan l1 = fx.loanUc.request(fx.borrower.id(), fx.borrowCmd(i));
        Loan l2 = fx.loanUc.request(fx.owner.id(), fx.borrowCmd(k));
        assertEquals(2, fx.loanUc.activity(fx.owner.id(), Scope.ALL, null).size());
        assertEquals(1, fx.loanUc.activity(fx.owner.id(), Scope.MINE, null).size());
        assertEquals(l2.id(), fx.loanUc.activity(fx.owner.id(), Scope.MINE, null).get(0).loan().id());
        assertEquals(1, fx.loanUc.activity(fx.owner.id(), Scope.INCOMING, null).size());
        assertEquals(1, fx.loanUc.activity(fx.owner.id(), Scope.ALL, Category.AKADEMIK).size());
        assertEquals(l2.id(), fx.loanUc.activity(fx.owner.id(), Scope.ALL, null).get(0).loan().id());
        fx.moderation.removeByOwner(fx.owner.id(), i.id());
        assertEquals(1, fx.loanUc.activity(fx.owner.id(), Scope.ALL, null).size());
        assertEquals(l1.id(), fx.loanUc.detail(fx.borrower.id(), l1.id()).loan().id());
        assertEquals(l1.id(), fx.loanUc.detail(fx.adminUser.id(), l1.id()).loan().id());
        thrown(AccessDeniedException.class, () -> fx.loanUc.detail(fx.other.id(), l1.id()));
        thrown(EntityNotFoundException.class, () -> fx.loanUc.detail(fx.other.id(), 999));
        // urutan: tanggal sama diurutkan id terbesar dulu; tanggal lebih lama di belakang
        fx.clock.advance(Duration.ofDays(1));
        Item m = lend();
        Loan l3 = fx.loanUc.request(fx.borrower.id(), fx.borrowCmd(m));
        assertEquals(l3.id(), fx.loanUc.activity(fx.owner.id(), Scope.ALL, null).get(0).loan().id());
    }

    @Test
    void codes() {
        Item i = lend();
        Loan l = fx.loan(i, fx.borrower, LoanStatus.DISETUJUI, 0, 1).withPickupCode("ABCDEFGHJK").withReturnCode("QRSTUVWXYZ");
        assertEquals("DEL-000001", LoanCodes.itemCode(i));
        assertEquals("DELSHARE|PICK|1|ABCDEFGHJK", LoanCodes.pickupPayload(l));
        assertEquals("DELSHARE|RET|1|QRSTUVWXYZ", LoanCodes.returnPayload(l));
        assertEquals("ABCDE-FGHJK", LoanCodes.pretty("ABCDEFGHJK"));
        assertEquals("ABCDEFGHJK", LoanCodes.normalize(" abcde-fghjk "));
        assertEquals("", LoanCodes.normalize(null));
        assertEquals("X", LoanCodes.normalize("a|b|x"));
        assertTrue(LoanCodes.matches("DELSHARE|PICK|1|abcde-fghjk", "ABCDEFGHJK"));
        assertFalse(LoanCodes.matches("ABCDEFGHJX", "ABCDEFGHJK"));
        assertFalse(LoanCodes.matches("ABCDEFGHJK", null));
    }

    @Test
    void edgeCasesForCancelRateAndDanglingReferences() {
        Item i = lend();
        Loan approved = fx.loanUc.request(fx.borrower.id(), fx.borrowCmd(i));
        fx.loanUc.decide(fx.owner.id(), approved.id(), true);
        assertEquals(LoanStatus.DIBATALKAN, fx.loanUc.cancel(fx.borrower.id(), approved.id()).status());
        Loan running = fx.loan(i, fx.other, LoanStatus.SEDANG_DIPINJAM, 0, 1);
        msg("Transaksi ini tidak dapat dibatalkan.", () -> fx.loanUc.cancel(fx.other.id(), running.id()));
        Loan pending = fx.loan(i, fx.other, LoanStatus.MENUNGGU_PERSETUJUAN, 0, 1);
        msg("Rating tidak tersedia untuk transaksi ini.", () -> fx.loanUc.rate(fx.other.id(), pending.id(), 3));
        Loan done = fx.loan(i, fx.other, LoanStatus.SELESAI, 0, 1);
        msg("Rating harus 1 sampai 5.", () -> fx.loanUc.rate(fx.other.id(), done.id(), 0));
        // referensi rusak: barang atau pengguna hilang dari penyimpanan
        fx.items.deleteById(i.id());
        thrown(EntityNotFoundException.class, () -> fx.loanUc.detail(fx.other.id(), done.id()));
        Item j = lend();
        Loan l = fx.loan(j, fx.borrower, LoanStatus.SELESAI, 0, 1);
        fx.users.deleteById(fx.borrower.id());
        thrown(EntityNotFoundException.class, () -> fx.loanUc.detail(fx.owner.id(), l.id()));
    }
}
