package org.delcom.ifs25007springbootdelshare.usecase;

import static org.delcom.ifs25007springbootdelshare.usecase.Validation.required;

import org.delcom.ifs25007springbootdelshare.domain.entity.Loan;
import org.delcom.ifs25007springbootdelshare.domain.entity.LoanStatus;
import org.delcom.ifs25007springbootdelshare.domain.entity.ReportStatus;
import org.delcom.ifs25007springbootdelshare.domain.entity.Role;
import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.domain.exception.AccessDeniedException;
import org.delcom.ifs25007springbootdelshare.domain.exception.EntityNotFoundException;
import org.delcom.ifs25007springbootdelshare.domain.port.IPasswordHasher;
import org.delcom.ifs25007springbootdelshare.domain.repository.IItemRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.ILoanRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.IReportRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.IUserRepository;
import java.util.Comparator;
import java.util.List;

/** Fitur admin: dashboard, kelola pengguna, dan pergerakan transaksi pengguna (read-only). */
public class AdminUseCase {

    /** Angka ringkasan dashboard admin. */
    public record Dashboard(long users, long activeItems, long deletedItems, long activeLoans, long finishedLoans,
            long openReports, long totalReports) {}

    private final IUserRepository users;
    private final IItemRepository items;
    private final ILoanRepository loans;
    private final IReportRepository reports;
    private final IPasswordHasher hasher;

    public AdminUseCase(IUserRepository users, IItemRepository items, ILoanRepository loans,
            IReportRepository reports, IPasswordHasher hasher) {
        this.users = users;
        this.items = items;
        this.loans = loans;
        this.reports = reports;
        this.hasher = hasher;
    }

    public Dashboard dashboard(Integer adminId) {
        requireAdmin(adminId);
        var allItems = items.findAll();
        var allLoans = loans.findAll();
        var allReports = reports.findAll();
        return new Dashboard(
                users.findAll().stream().filter(u -> u.role() == Role.USER).count(),
                allItems.stream().filter(i -> !i.deleted()).count(),
                allItems.stream().filter(i -> i.deleted()).count(),
                allLoans.stream().filter(l -> l.status() == LoanStatus.DISETUJUI
                        || l.status() == LoanStatus.SEDANG_DIPINJAM).count(),
                allLoans.stream().filter(l -> l.status() == LoanStatus.SELESAI).count(),
                allReports.stream().filter(r -> r.status() != ReportStatus.SELESAI).count(),
                allReports.size());
    }

    public List<User> students(Integer adminId) {
        requireAdmin(adminId);
        return users.findAll().stream().filter(u -> u.role() == Role.USER).toList();
    }

    public User setBlocked(Integer adminId, Integer userId, boolean blocked) {
        requireAdmin(adminId);
        User target = find(userId);
        required(target.role() == Role.USER, "Akun admin tidak dapat dinonaktifkan.");
        return users.save(target.withBlocked(blocked));
    }

    /** Admin mengatur ulang password mahasiswa (pengganti fitur lupa password). */
    public void resetPassword(Integer adminId, Integer userId, String newPassword) {
        requireAdmin(adminId);
        User target = find(userId);
        Validation.password(newPassword, "Password baru minimal 8 karakter.");
        users.save(target.withPasswordHash(hasher.hash(newPassword)));
    }

    /** Pergerakan (transaksi) seorang pengguna, terbaru di atas; hanya untuk dilihat. */
    public List<Loan> movements(Integer adminId, Integer userId) {
        requireAdmin(adminId);
        find(userId);
        return loans.findByUserId(userId).stream().sorted(Comparator.comparing(Loan::id).reversed()).toList();
    }

    private User find(Integer id) {
        return users.findById(id).orElseThrow(() -> new EntityNotFoundException("Pengguna tidak ditemukan."));
    }

    private void requireAdmin(Integer id) {
        if (!find(id).isAdmin()) {
            throw new AccessDeniedException("Hanya admin yang dapat melakukan aksi ini.");
        }
    }
}
