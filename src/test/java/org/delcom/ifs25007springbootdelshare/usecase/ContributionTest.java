package org.delcom.ifs25007springbootdelshare.usecase;

import static org.delcom.ifs25007springbootdelshare.usecase.Asserts.thrown;
import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.exception.*;
import java.time.Duration;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ContributionTest {

    private final Fx fx = new Fx();

    private ContributionLog complete(Item item, User borrower) {
        Loan l = fx.loan(item, borrower, LoanStatus.SELESAI, 0, 1);
        return fx.contributions.record(l, item, borrower);
    }

    @Test
    void semesterBoundaries() {
        Semester a = Semester.of(LocalDate.of(2026, 12, 8));
        assertEquals(LocalDate.of(2026, 8, 1), a.start());
        assertEquals("Semester Ganjil 2026/2027", a.label());
        assertEquals("20261", a.code());
        Semester b = Semester.of(LocalDate.of(2027, 1, 15));
        assertEquals(LocalDate.of(2026, 8, 1), b.start());
        assertTrue(b.odd());
        Semester c = Semester.of(LocalDate.of(2027, 3, 1));
        assertEquals(LocalDate.of(2027, 2, 1), c.start());
        assertEquals("Semester Genap 2026/2027", c.label());
        assertEquals("20272", c.code());
        assertEquals(LocalDate.of(2026, 8, 1), Semester.of(LocalDate.of(2026, 8, 1)).start());
        assertEquals(LocalDate.of(2026, 2, 1), Semester.of(LocalDate.of(2026, 7, 31)).start());
    }

    @Test
    void pointsDependOnTimesBetweenSamePair() {
        Item a = fx.item(fx.owner, "A", ShareMethod.DIPINJAMKAN);
        Item b = fx.item(fx.owner, "B", ShareMethod.DIPINJAMKAN);
        Item c = fx.item(fx.owner, "C", ShareMethod.DIPINJAMKAN);
        Item d = fx.item(fx.owner, "D", ShareMethod.DIPINJAMKAN);
        ContributionLog l1 = complete(a, fx.borrower);
        assertEquals(10, l1.points());
        assertEquals(ContributionTag.PENGGUNA_BARU, l1.tag());
        assertEquals("Luffy", l1.borrowerName());
        assertEquals(5, complete(b, fx.borrower).points());
        ContributionLog third = complete(c, fx.borrower);
        assertEquals(2, third.points());
        assertEquals(ContributionTag.KETIGA_KALI, third.tag());
        fx.clock.advance(Duration.ofDays(1));
        ContributionLog fourth = complete(d, fx.borrower);
        assertEquals(0, fourth.points());
        assertEquals(ContributionTag.KE_N_KALI, fourth.tag());
        assertEquals(4, fourth.sequence());
        assertEquals(ContributionTag.KEDUA_KALI, fx.logs.findByOwnerId(fx.owner.id()).get(2).tag());
    }

    @Test
    void giftSameItemAndDailyLimitGiveNoPoints() {
        Item gift = fx.item(fx.owner, "Buku", ShareMethod.DIBERIKAN);
        ContributionLog g = complete(gift, fx.borrower);
        assertEquals(0, g.points());
        assertEquals(ContributionTag.DIBERIKAN, g.tag());
        // pemberian tidak dihitung sebagai "kali" ke orang yang sama
        Item x = fx.item(fx.owner, "X", ShareMethod.DIPINJAMKAN);
        assertEquals(10, complete(x, fx.borrower).points());
        // barang sama pada hari yang sama
        ContributionLog same = complete(x, fx.other);
        assertEquals(0, same.points());
        assertEquals(ContributionTag.BARANG_SAMA, same.tag());
        // batas harian: 3 transaksi berpoin
        User u4 = fx.user("u4", "U Empat", Role.USER);
        User u5 = fx.user("u5", "U Lima", Role.USER);
        Item y = fx.item(fx.owner, "Y", ShareMethod.DIPINJAMKAN);
        Item z = fx.item(fx.owner, "Z", ShareMethod.DIPINJAMKAN);
        assertEquals(10, complete(y, u4).points());
        assertEquals(10, complete(z, u5).points());
        Item w = fx.item(fx.owner, "W", ShareMethod.DIPINJAMKAN);
        ContributionLog limited = complete(w, fx.user("u6", "U Enam", Role.USER));
        assertEquals(ContributionTag.BATAS_HARIAN, limited.tag());
        assertEquals(0, limited.points());
    }

    @Test
    void semesterResetRestartsCount() {
        Item a = fx.item(fx.owner, "A", ShareMethod.DIPINJAMKAN);
        complete(a, fx.borrower);
        fx.clock.advance(Duration.ofDays(120)); // masuk semester genap
        Item b = fx.item(fx.owner, "B", ShareMethod.DIPINJAMKAN);
        assertEquals(10, complete(b, fx.borrower).points());
    }

    @Test
    void scoreWindowsAndRepeatNote() {
        assertNull(fx.contributions.score(fx.owner.id()).repeatNote());
        for (int i = 0; i < 3; i++) {
            complete(fx.item(fx.owner, "I" + i, ShareMethod.DIPINJAMKAN), fx.borrower);
        }
        complete(fx.item(fx.owner, "Hadiah", ShareMethod.DIBERIKAN), fx.other);
        var s = fx.contributions.score(fx.owner.id());
        assertEquals(17, s.semester().points());
        assertEquals(4, s.semester().contributions());
        assertEquals(2, s.semester().people());
        assertEquals("Semester Ganjil 2026/2027", s.semesterLabel());
        assertEquals(4, s.recent().size());
        assertTrue(s.repeatNote().contains("Luffy"));
        // log 40 hari lalu: tetap dihitung dalam semester; tidak menghasilkan catatan
        fx.clock.advance(Duration.ofDays(40));
        var later = fx.contributions.score(fx.owner.id());
        assertEquals(17, later.semester().points());
        assertNull(later.repeatNote());
        for (int i = 0; i < 12; i++) {
            fx.logs.save(new ContributionLog(null, fx.owner.id(), fx.other.id(), null, "n", null, "Zoro",
                    LocalDate.now(fx.clock), 0, ContributionTag.DIBERIKAN, 1));
        }
        assertEquals(ContributionUseCase.RECENT_LIMIT, fx.contributions.score(fx.owner.id()).recent().size());
        assertNull(fx.contributions.score(fx.owner.id()).repeatNote());
    }

    @Test
    void summaryAndPdf() {
        complete(fx.item(fx.owner, "A", ShareMethod.DIPINJAMKAN), fx.borrower);
        var d = fx.contributions.summary(fx.owner.id());
        assertEquals("DS-20261-" + fx.owner.id() + "-10", d.verificationCode());
        assertEquals("Semester Ganjil 2026/2027", d.semesterLabel());
        String pdf = new String(fx.contributions.summaryPdf(fx.owner.id()));
        assertTrue(pdf.contains("Total poin: 10"));
        assertTrue(pdf.contains("Michael Siburian"));
        thrown(EntityNotFoundException.class, () -> fx.contributions.summary(999));
    }

    @Test
    void logsFromPreviousSemesterAreExcludedFromSemesterTotals() {
        fx.logs.save(new ContributionLog(null, fx.owner.id(), fx.borrower.id(), null, "Lama", null, "Luffy",
                LocalDate.of(2026, 7, 1), 10, ContributionTag.PENGGUNA_BARU, 1));
        fx.logs.save(new ContributionLog(null, fx.owner.id(), fx.borrower.id(), null, "Baru", null, "Luffy",
                LocalDate.now(fx.clock), 5, ContributionTag.KEDUA_KALI, 2));
        var s = fx.contributions.score(fx.owner.id());
        assertEquals(5, s.semester().points());
        assertEquals(1, s.recent().size());
    }

    @Test
    void studentSemesterNumber() {
        Semester ganjil = Semester.of(LocalDate.of(2026, 10, 1));
        assertEquals(3, ganjil.numberFor("2025"));
        assertEquals(4, Semester.of(LocalDate.of(2027, 3, 1)).numberFor("2025"));
        assertEquals(0, ganjil.numberFor("2030"));
        assertEquals(0, ganjil.numberFor("abc"));
        assertEquals(0, ganjil.numberFor(null));
    }
}
