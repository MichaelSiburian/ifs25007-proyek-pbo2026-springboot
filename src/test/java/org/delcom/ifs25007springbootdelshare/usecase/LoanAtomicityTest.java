package org.delcom.ifs25007springbootdelshare.usecase;

import static org.delcom.ifs25007springbootdelshare.usecase.Asserts.msg;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.delcom.ifs25007springbootdelshare.adapter.Repos;
import org.delcom.ifs25007springbootdelshare.adapter.repository.inmemory.InMemoryLoanRepository;
import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.usecase.LoanUseCase.BorrowCommand;
import org.delcom.ifs25007springbootdelshare.usecase.LoanUseCase.ScanMode;
import org.junit.jupiter.api.Test;

/** Alur pinjam harus tetap benar saat dua proses menyentuh barang yang sama. */
class LoanAtomicityTest {

    private final Fx fx = new Fx();

    // ---------- pemeriksaan awal (dipanggil layar pengajuan, tanpa mengunci) ----------
    @Test
    void checkRequestableReturnsTheItemWithoutCreatingALoan() {
        Item item = fx.item(fx.owner, "Setrika", ShareMethod.DIPINJAMKAN);

        assertEquals(item.id(), fx.loanUc.checkRequestable(fx.borrower.id(), item.id()).id());
        assertTrue(fx.loans.findByItemId(item.id()).isEmpty());
    }

    // ---------- aturan satu penerima per barang ----------
    @Test
    void secondApprovalIsRefusedWhileAnotherLoanIsApprovedOrBorrowed() {
        Item item = fx.item(fx.owner, "Proyektor", ShareMethod.DIPINJAMKAN);
        Loan first = fx.loanUc.request(fx.borrower.id(), fx.borrowCmd(item));
        fx.loanUc.decide(fx.owner.id(), first.id(), true);
        Loan second = fx.loanUc.request(fx.other.id(), fx.borrowCmd(item));

        String refused = "Barang ini sudah disetujui atau sedang dipinjam peminjam lain.";
        msg(refused, () -> fx.loanUc.decide(fx.owner.id(), second.id(), true));

        fx.loanUc.confirm(fx.owner.id(), first.id(), ScanMode.PICKUP, QrCodes.of(fx, first));
        msg(refused, () -> fx.loanUc.decide(fx.owner.id(), second.id(), true));
        assertEquals(LoanStatus.MENUNGGU_PERSETUJUAN, fx.loans.findById(second.id()).orElseThrow().status());
    }

    // ---------- pengingat tidak menimpa data yang lebih baru ----------
    @Test
    void reminderDoesNotRevertLoanThatFinishedAfterItWasListed() {
        Item item = fx.item(fx.owner, "Kamera", ShareMethod.DIPINJAMKAN);
        List<Loan> snapshot = new ArrayList<>();
        InMemoryLoanRepository stale = new InMemoryLoanRepository() {
            @Override
            public List<Loan> findAll() {
                return snapshot;
            }
        };
        LocalDate today = LocalDate.now(fx.clock);
        Loan running = stale.save(new Loan(null, item.id(), fx.borrower.id(), fx.owner.id(), today,
                LoanStatus.SEDANG_DIPINJAM, today, today.plusDays(1), null, null, null, false, null, false, false,
                false, LocalDateTime.now(fx.clock)));
        snapshot.add(running); // daftar yang dibaca pengingat: masih "sedang dipinjam"
        stale.save(running.withReturned(today, java.time.LocalTime.NOON, false)); // lalu pemilik mengonfirmasi kembali

        ReminderUseCase reminders = new ReminderUseCase(stale, fx.items, fx.users, fx.notifier, fx.clock);

        assertEquals(0, reminders.run());
        assertEquals(LoanStatus.SELESAI, stale.findById(running.id()).orElseThrow().status());
        assertTrue(fx.notes(fx.borrower).isEmpty());
    }

    // ---------- dua proses bersamaan pada database sungguhan (H2) ----------
    static final class Db {
        final Fx fx = new Fx();
        final Repos r = Repos.jdbc();
        final LoanUseCase uc;
        final User owner;
        final User a;
        final User b;
        private int n;

        Db() {
            ContributionUseCase contributions = new ContributionUseCase(r.logs(), r.users(), lines -> new byte[0],
                    fx.clock);
            uc = new LoanUseCase(r.loans(), r.items(), r.users(), r.ratings(), contributions,
                    new Notifier(r.notifications(), fx.clock), fx.clock);
            owner = user("pemilik");
            a = user("peminjam-a");
            b = user("peminjam-b");
        }

        User user(String username) {
            LocalDateTime now = LocalDateTime.now(fx.clock);
            return r.users().save(new User(null, username, username, username, "11S25" + String.format("%03d", ++n),
                    "S1 Informatika", "2025", "081200000000", username + "@del.ac.id", "h", Role.USER, null, false,
                    now, now));
        }

        Item item(String name) {
            LocalDateTime now = LocalDateTime.now(fx.clock);
            return r.items().save(new Item(null, owner.id(), name, Category.ELEKTRONIK, ItemStatus.TERSEDIA,
                    ShareMethod.DIPINJAMKAN, 4.5, 7, "d", "x", null, List.of(), false, null, null, null, now, now));
        }

        BorrowCommand cmd(Item item) {
            LocalDate today = LocalDate.now(fx.clock);
            return new BorrowCommand(item.id(), "Nama Lengkap", "11S25021", "S1", "2025", "0812-0000-0001", today,
                    today.plusDays(2));
        }
    }

    /** Menjalankan dua tugas tepat bersamaan; mengembalikan berapa yang berhasil dan berapa yang ditolak domain. */
    private static int[] race(Callable<?> first, Callable<?> second) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            CyclicBarrier start = new CyclicBarrier(2);
            List<Future<Object>> results = new ArrayList<>();
            for (Callable<?> task : List.of(first, second)) {
                results.add(pool.submit(() -> {
                    start.await(5, TimeUnit.SECONDS);
                    return task.call();
                }));
            }
            int ok = 0;
            int refused = 0;
            for (Future<Object> f : results) {
                try {
                    f.get(20, TimeUnit.SECONDS);
                    ok++;
                } catch (ExecutionException e) {
                    assertInstanceOf(DomainException.class, e.getCause(), String.valueOf(e.getCause()));
                    refused++;
                }
            }
            return new int[] {ok, refused};
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void onlyOneOfTwoSimultaneousApprovalsWins() throws Exception {
        Db db = new Db();
        for (int round = 0; round < 10; round++) {
            Item item = db.item("Barang " + round);
            Loan l1 = db.uc.request(db.a.id(), db.cmd(item));
            Loan l2 = db.uc.request(db.b.id(), db.cmd(item));

            int[] outcome = race(() -> db.uc.decide(db.owner.id(), l1.id(), true),
                    () -> db.uc.decide(db.owner.id(), l2.id(), true));

            assertArrayEquals(new int[] {1, 1}, outcome, "putaran " + round);
            long approved = db.r.loans().findByItemId(item.id()).stream()
                    .filter(l -> l.status() == LoanStatus.DISETUJUI).count();
            assertEquals(1, approved, "putaran " + round);
        }
    }

    @Test
    void doubleScanConfirmsHandoverOnlyOnce() throws Exception {
        Db db = new Db();
        Item item = db.item("Laptop");
        Loan loan = db.uc.request(db.a.id(), db.cmd(item));
        db.uc.decide(db.owner.id(), loan.id(), true);
        String code = db.uc.ticket(db.a.id(), loan.id()).orElseThrow().payload();

        int[] pickup = race(() -> db.uc.confirm(db.owner.id(), loan.id(), ScanMode.PICKUP, code),
                () -> db.uc.confirm(db.owner.id(), loan.id(), ScanMode.PICKUP, code));
        assertArrayEquals(new int[] {1, 1}, pickup);
        assertEquals(ItemStatus.DIPINJAMKAN, db.r.items().findById(item.id()).orElseThrow().status());

        String back = db.uc.ticket(db.a.id(), loan.id()).orElseThrow().payload();
        int[] giveBack = race(() -> db.uc.confirm(db.owner.id(), loan.id(), ScanMode.RETURN, back),
                () -> db.uc.confirm(db.owner.id(), loan.id(), ScanMode.RETURN, back));
        assertArrayEquals(new int[] {1, 1}, giveBack);
        assertEquals(1, db.r.logs().findAll().size(), "poin hanya dicatat sekali");
        assertEquals(ItemStatus.TERSEDIA, db.r.items().findById(item.id()).orElseThrow().status());
    }

    @Test
    void duplicateRequestFromSameBorrowerIsRefused() throws Exception {
        Db db = new Db();
        Item item = db.item("Kipas");

        int[] outcome = race(() -> db.uc.request(db.a.id(), db.cmd(item)),
                () -> db.uc.request(db.a.id(), db.cmd(item)));

        assertArrayEquals(new int[] {1, 1}, outcome);
        assertEquals(1, db.r.loans().findByItemId(item.id()).size());
        msg("Kamu sudah mengajukan barang ini.", () -> db.uc.request(db.a.id(), db.cmd(item)));
    }
}
