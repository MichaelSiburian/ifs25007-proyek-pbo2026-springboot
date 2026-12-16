package org.delcom.ifs25007springbootdelshare.usecase;

import org.delcom.ifs25007springbootdelshare.domain.entity.Item;
import org.delcom.ifs25007springbootdelshare.domain.entity.Loan;
import org.delcom.ifs25007springbootdelshare.domain.entity.LoanStatus;
import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.domain.repository.IItemRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.ILoanRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.IUserRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Pengingat batas kembali: H-1, hari-H, dan terlambat (masing-masing hanya sekali). */
public class ReminderUseCase {

    private final ILoanRepository loans;
    private final IItemRepository items;
    private final IUserRepository users;
    private final Notifier notifier;
    private final Clock clock;

    public ReminderUseCase(ILoanRepository loans, IItemRepository items, IUserRepository users, Notifier notifier,
            Clock clock) {
        this.loans = loans;
        this.items = items;
        this.users = users;
        this.notifier = notifier;
        this.clock = clock;
    }

    /** Memproses semua pinjaman berjalan; mengembalikan jumlah notifikasi pengingat yang dikirim. */
    public int run() {
        LocalDate today = LocalDate.now(clock);
        int sent = 0;
        for (Loan candidate : loans.findAll()) {
            if (candidate.status() == LoanStatus.SEDANG_DIPINJAM && candidate.endDate() != null) {
                sent += loans.atomically(() -> remind(candidate.id(), today));
            }
        }
        return sent;
    }

    /**
     * Satu pinjaman diproses dalam transaksinya sendiri dengan barang terkunci, dan datanya dibaca ulang setelah
     * kunci didapat. Jadi pengembalian yang baru dikonfirmasi tidak tertimpa data lama, dan dua pengingat yang
     * berjalan bersamaan tidak mengirim notifikasi ganda.
     */
    private int remind(Integer loanId, LocalDate today) {
        Loan l = loans.findById(loanId).orElseThrow();
        Item item = items.lockById(l.itemId()).orElseThrow();
        l = loans.findById(loanId).orElseThrow();
        if (l.status() != LoanStatus.SEDANG_DIPINJAM) {
            return 0;
        }
        long d = ChronoUnit.DAYS.between(today, l.endDate());
        User borrower = users.findById(l.borrowerId()).orElseThrow();
        if (d == 1 && !l.remindedBefore()) {
            notifier.notify(l.borrowerId(), "Pengingat pengembalian", item.name() + " harus dikembalikan besok.",
                    "📅");
            loans.save(l.withReminders(true, l.remindedDue(), l.remindedLate()));
            return 1;
        } else if (d == 0 && !l.remindedDue()) {
            notifier.notify(l.borrowerId(), "Batas kembali hari ini",
                    item.name() + " harus dikembalikan hari ini.", "📅");
            notifier.notify(l.ownerId(), "Batas kembali hari ini", item.name()
                    + " dijadwalkan kembali hari ini dari " + borrower.firstName() + ".", "📅");
            loans.save(l.withReminders(l.remindedBefore(), true, l.remindedLate()));
            return 2;
        } else if (d < 0 && !l.remindedLate()) {
            notifier.notify(l.borrowerId(), "Peminjaman terlambat",
                    item.name() + " sudah melewati batas kembali. Segera kembalikan.", "⚠️");
            notifier.notify(l.ownerId(), "Peminjaman terlambat",
                    borrower.firstName() + " belum mengembalikan " + item.name() + ".", "⚠️");
            loans.save(l.withReminders(l.remindedBefore(), l.remindedDue(), true));
            return 2;
        }
        return 0;
    }
}
