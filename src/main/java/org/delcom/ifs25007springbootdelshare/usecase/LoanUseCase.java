package org.delcom.ifs25007springbootdelshare.usecase;

import static org.delcom.ifs25007springbootdelshare.usecase.Validation.blank;
import static org.delcom.ifs25007springbootdelshare.usecase.Validation.clean;
import static org.delcom.ifs25007springbootdelshare.usecase.Validation.required;

import org.delcom.ifs25007springbootdelshare.domain.entity.Category;
import org.delcom.ifs25007springbootdelshare.domain.entity.Item;
import org.delcom.ifs25007springbootdelshare.domain.entity.ItemStatus;
import org.delcom.ifs25007springbootdelshare.domain.entity.Loan;
import org.delcom.ifs25007springbootdelshare.domain.entity.LoanStatus;
import org.delcom.ifs25007springbootdelshare.domain.entity.Rating;
import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.domain.exception.AccessDeniedException;
import org.delcom.ifs25007springbootdelshare.domain.exception.EntityNotFoundException;
import org.delcom.ifs25007springbootdelshare.domain.repository.IItemRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.ILoanRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.IRatingRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.IUserRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/** Siklus transaksi: ajukan, setujui/tolak, serah-terima QR, pengembalian, dan rating. */
public class LoanUseCase {

    /** Mode pemindaian QR. */
    public enum ScanMode { PICKUP, RETURN }

    /** Lingkup daftar aktivitas. */
    public enum Scope { ALL, MINE, INCOMING, DONE }

    /** Formulir pengajuan pinjam/minta. */
    public record BorrowCommand(Integer itemId, String fullName, String nim, String prodi, String angkatan,
            String whatsapp, LocalDate start, LocalDate end) {}

    /** Satu baris aktivitas dengan data terkait. */
    public record LoanView(Loan loan, Item item, User owner, User borrower, Rating rating) {

        public boolean ratedByBorrower() {
            return rating != null;
        }
    }

    /** Hasil konfirmasi pindai QR. */
    public record ScanResult(Loan loan, int points) {}

    /**
     * Satu barang milik pengguna beserta ringkasan transaksinya: jumlah permintaan menunggu, transaksi yang sedang
     * berjalan (disetujui/sedang dipinjam), penerima terakhir untuk barang yang diberikan, dan jumlah serta poin
     * transaksi yang sudah selesai.
     */
    public record OwnedItem(Item item, int pending, LoanView pendingFirst, LoanView current, LoanView lastDone,
            int completed, int points) {}

    private final ILoanRepository loans;
    private final IItemRepository items;
    private final IUserRepository users;
    private final IRatingRepository ratings;
    private final ContributionUseCase contributions;
    private final Notifier notifier;
    private final Clock clock;

    public LoanUseCase(ILoanRepository loans, IItemRepository items, IUserRepository users,
            IRatingRepository ratings, ContributionUseCase contributions, Notifier notifier, Clock clock) {
        this.loans = loans;
        this.items = items;
        this.users = users;
        this.ratings = ratings;
        this.contributions = contributions;
        this.notifier = notifier;
        this.clock = clock;
    }

    /** Pemeriksaan awal sebelum membuka formulir pengajuan. */
    public Item checkRequestable(Integer borrowerId, Integer itemId) {
        return requestable(borrowerId, itemId, false);
    }

    private Item requestable(Integer borrowerId, Integer itemId, boolean lock) {
        Item item = (lock ? items.lockById(itemId) : items.findById(itemId)).filter(i -> !i.deleted())
                .orElseThrow(() -> new EntityNotFoundException("Barang ini sudah tidak tersedia."));
        required(!item.ownerId().equals(borrowerId), "Ini barang milikmu sendiri.");
        required(item.status() != ItemStatus.DIBERIKAN, "Barang ini sudah diberikan kepada orang lain.");
        required(loans.findByItemId(itemId).stream()
                .noneMatch(l -> l.borrowerId().equals(borrowerId) && l.status().isActive()),
                "Kamu sudah mengajukan barang ini.");
        return item;
    }

    public Loan request(Integer borrowerId, BorrowCommand c) {
        return loans.atomically(() -> requestLocked(borrowerId, c));
    }

    private Loan requestLocked(Integer borrowerId, BorrowCommand c) {
        Item item = requestable(borrowerId, c.itemId(), true);
        String nim = clean(c.nim());
        String phone = Validation.normalizePhone(c.whatsapp());
        required(Validation.filled(c.fullName(), nim, phone, c.start(), c.end()),
                "Semua kolom bertanda * wajib diisi.");
        Validation.nim(nim);
        Validation.whatsapp(phone);
        required(!c.end().isBefore(c.start()), "Tanggal selesai tidak boleh sebelum tanggal mulai.");
        required(!c.start().isBefore(LocalDate.now(clock)), "Tanggal mulai tidak boleh sebelum hari ini.");
        long days = ChronoUnit.DAYS.between(c.start(), c.end()) + 1;
        required(days <= item.maxDays(),
                "Batas peminjaman maksimal " + item.maxDays() + " hari (dipilih " + days + " hari).");
        User borrower = user(borrowerId);
        Loan loan = loans.save(new Loan(null, item.id(), borrowerId, item.ownerId(), LocalDate.now(clock),
                LoanStatus.MENUNGGU_PERSETUJUAN, c.start(), c.end(), null, null, null, false, null, false, false,
                false, LocalDateTime.now(clock)));
        if (item.status() == ItemStatus.TERSEDIA) {
            items.save(item.withStatus(ItemStatus.MENUNGGU, LocalDateTime.now(clock)));
        }
        String verb = item.isGift() ? "meminta " : "meminjam ";
        notifier.notify(item.ownerId(), "Permintaan " + (item.isGift() ? "barang" : "peminjaman") + " baru",
                borrower.firstName() + " ingin " + verb + item.name() + " milikmu.", "📦");
        return loan;
    }

    public Loan cancel(Integer userId, Integer loanId) {
        return underItemLock(loanId, loan -> {
            if (!loan.borrowerId().equals(userId)) {
                throw new AccessDeniedException("Hanya peminjam yang dapat membatalkan permintaan ini.");
            }
            required(loan.status() == LoanStatus.MENUNGGU_PERSETUJUAN || loan.status() == LoanStatus.DISETUJUI,
                    "Transaksi ini tidak dapat dibatalkan.");
            Item item = item(loan);
            releaseItem(item);
            notifier.notify(loan.ownerId(), "Permintaan dibatalkan",
                    user(userId).firstName() + " membatalkan permintaan " + item.name() + ".", "❌");
            return loans.save(loan.withStatus(LoanStatus.DIBATALKAN));
        });
    }

    public Loan decide(Integer ownerId, Integer loanId, boolean approve) {
        return underItemLock(loanId, loan -> {
            if (!loan.ownerId().equals(ownerId)) {
                throw new AccessDeniedException("Hanya pemilik barang yang dapat memutuskan permintaan ini.");
            }
            required(loan.status() == LoanStatus.MENUNGGU_PERSETUJUAN, "Permintaan ini sudah diproses.");
            Item item = item(loan);
            String ownerName = user(ownerId).firstName();
            if (approve) {
                required(loans.findByItemId(item.id()).stream().noneMatch(o -> !o.id().equals(loan.id())
                        && (o.status() == LoanStatus.DISETUJUI || o.status() == LoanStatus.SEDANG_DIPINJAM)),
                        "Barang ini sudah disetujui atau sedang dipinjam peminjam lain.");
                rejectOthers(loan, item, " sudah disetujui untuk peminjam lain.", LoanStatus.MENUNGGU_PERSETUJUAN);
                notifier.notify(loan.borrowerId(), "Permintaan disetujui", ownerName + " menyetujui permintaan "
                        + item.name() + ". Tunjukkan QR saat serah-terima.", "✅");
                return loans.save(loan.withStatus(LoanStatus.DISETUJUI));
            }
            releaseItem(item);
            notifier.notify(loan.borrowerId(), "Permintaan ditolak",
                    ownerName + " menolak permintaan " + item.name() + ".", "❌");
            return loans.save(loan.withStatus(LoanStatus.DITOLAK));
        });
    }

    /** Pemilik mengonfirmasi serah-terima atau pengembalian dengan kode QR dari peminjam. */
    public ScanResult confirm(Integer userId, Integer loanId, ScanMode mode, String scannedCode) {
        return underItemLock(loanId, loan -> {
            if (!loan.ownerId().equals(userId)) {
                throw new AccessDeniedException("Hanya pemilik barang yang dapat memindai QR.");
            }
            Item item = item(loan);
            required(!blank(scannedCode), "Pindai atau masukkan kode QR terlebih dahulu.");
            LoanStatus needed = mode == ScanMode.RETURN ? LoanStatus.SEDANG_DIPINJAM : LoanStatus.DISETUJUI;
            required(loan.status() == needed, "Status transaksi tidak sesuai untuk pemindaian ini.");
            String expected = mode == ScanMode.RETURN ? loan.returnCode() : loan.pickupCode();
            required(LoanCodes.matches(scannedCode, expected), "QR tidak cocok dengan transaksi ini.");
            User borrower = user(loan.borrowerId());
            LocalDate today = LocalDate.now(clock);
            LocalTime now = LocalTime.now(clock).withNano(0);
            if (mode == ScanMode.RETURN) {
                return finish(loan, item, borrower, today, now, false);
            }
            if (item.isGift()) {
                rejectOthers(loan, item, " sudah diberikan kepada orang lain.", LoanStatus.MENUNGGU_PERSETUJUAN,
                        LoanStatus.DISETUJUI);
                return finish(loan.withPicked(loan.status(), now), item, borrower, today, now, true);
            }
            items.save(item.withStatus(ItemStatus.DIPINJAMKAN, LocalDateTime.now(clock)));
            String due = loan.endDate() == null ? "batas waktu" : loan.endDate().toString();
            notifier.notify(loan.borrowerId(), "Barang diterima",
                    item.name() + " telah diterima. Kembalikan sebelum " + due + ".", "✅");
            notifier.notify(loan.ownerId(), "Serah-terima berhasil",
                    item.name() + " telah diserahkan kepada " + borrower.firstName() + ".", "✅");
            return new ScanResult(loans.save(loan.withPicked(LoanStatus.SEDANG_DIPINJAM, now)), 0);
        });
    }

    /** QR yang ditunjukkan peminjam: isi untuk digambar dan kode untuk diketik bila kamera pemilik bermasalah. */
    public record QrTicket(String payload, String code) {}

    /**
     * QR serah-terima (setelah disetujui) atau pengembalian (saat dipinjam) milik peminjam. Kode rahasianya dibuat
     * acak saat pertama kali diminta dan tetap sama sesudahnya, sehingga setiap pinjaman punya QR sendiri.
     * Kosong bila yang meminta bukan peminjam atau status pinjaman tidak memerlukan QR.
     */
    public Optional<QrTicket> ticket(Integer userId, Integer loanId) {
        return underItemLock(loanId, loan -> {
            boolean returning = loan.status() == LoanStatus.SEDANG_DIPINJAM;
            if (!loan.borrowerId().equals(userId) || !(returning || loan.status() == LoanStatus.DISETUJUI)) {
                return Optional.empty();
            }
            Loan ready = loan;
            if ((returning ? loan.returnCode() : loan.pickupCode()) == null) {
                String fresh = LoanCodes.newCode();
                ready = loans.save(returning ? loan.withReturnCode(fresh) : loan.withPickupCode(fresh));
            }
            return Optional.of(returning
                    ? new QrTicket(LoanCodes.returnPayload(ready), LoanCodes.pretty(ready.returnCode()))
                    : new QrTicket(LoanCodes.pickupPayload(ready), LoanCodes.pretty(ready.pickupCode())));
        });
    }

    public Rating rate(Integer userId, Integer loanId, int stars) {
        return underItemLock(loanId, loan -> {
            required(loan.status() == LoanStatus.SELESAI && loan.borrowerId().equals(userId)
                    && ratings.findByLoanId(loanId).isEmpty(), "Rating tidak tersedia untuk transaksi ini.");
            required(stars >= 1 && stars <= 5, "Rating harus 1 sampai 5.");
            Item item = item(loan);
            Rating saved = ratings.save(new Rating(null, item.id(), loanId, userId, stars, LocalDateTime.now(clock)));
            notifier.notify(loan.ownerId(), "Rating baru", item.name() + " mendapat rating " + "★".repeat(stars) + ".",
                    "⭐");
            return saved;
        });
    }

    public List<LoanView> activity(Integer userId, Scope scope, Category category) {
        return loans.findByUserId(userId).stream()
                .filter(l -> switch (scope) {
                    case ALL -> true;
                    case MINE -> l.borrowerId().equals(userId);
                    case INCOMING -> l.ownerId().equals(userId);
                    case DONE -> l.status() == LoanStatus.SELESAI;
                })
                .map(this::view)
                .filter(v -> !v.item().deleted() && (category == null || v.item().category() == category))
                .sorted(Comparator.comparing((LoanView v) -> v.loan().requestDate())
                        .thenComparing(v -> v.loan().id()).reversed())
                .toList();
    }

    /**
     * Daftar barang milik pengguna (yang belum dihapus) dengan status dan ringkasan transaksinya, agar pemilik bisa
     * mengelola semuanya dari satu tempat. Barang yang butuh tindakan (ada permintaan menunggu) dan yang sedang
     * dipinjam ditampilkan lebih dulu.
     */
    public List<OwnedItem> ownedItems(Integer ownerId, Category category) {
        var points = contributions.logsByLoan(ownerId);
        return items.findByOwnerId(ownerId).stream()
                .filter(i -> !i.deleted() && (category == null || i.category() == category))
                .map(i -> {
                    List<Loan> all = loans.findByItemId(i.id()).stream()
                            .sorted(Comparator.comparing((Loan l) -> l.id()).reversed()).toList();
                    List<Loan> pending = all.stream().filter(l -> l.status() == LoanStatus.MENUNGGU_PERSETUJUAN)
                            .toList();
                    Loan current = all.stream().filter(l -> l.status() == LoanStatus.SEDANG_DIPINJAM).findFirst()
                            .or(() -> all.stream().filter(l -> l.status() == LoanStatus.DISETUJUI).findFirst())
                            .orElse(null);
                    List<Loan> done = all.stream().filter(l -> l.status() == LoanStatus.SELESAI).toList();
                    int earned = done.stream().mapToInt(l -> points.containsKey(l.id()) ? points.get(l.id()).points()
                            : 0).sum();
                    return new OwnedItem(i, pending.size(), pending.isEmpty() ? null : view(pending.get(pending.size() - 1)),
                            current == null ? null : view(current), done.isEmpty() ? null : view(done.get(0)),
                            done.size(), earned);
                })
                .sorted(Comparator.comparingInt((OwnedItem o) -> o.pending() > 0 ? 0 : o.current() != null ? 1 : 2)
                        .thenComparing(o -> o.item().id(), Comparator.reverseOrder()))
                .toList();
    }

    /** Detail transaksi; hanya untuk pemilik, peminjam, atau admin. */
    public LoanView detail(Integer userId, Integer loanId) {
        Loan loan = get(loanId);
        if (!loan.involves(userId) && !user(userId).isAdmin()) {
            throw new AccessDeniedException("Kamu tidak berhak melihat transaksi ini.");
        }
        return view(loan);
    }

    /** Sisa hari sebelum batas kembali (negatif = terlambat); null bila tidak berlaku. */
    public Integer daysLeft(Loan loan) {
        if (loan.status() != LoanStatus.SEDANG_DIPINJAM || loan.endDate() == null) {
            return null;
        }
        return (int) ChronoUnit.DAYS.between(LocalDate.now(clock), loan.endDate());
    }

    /**
     * Menjalankan {@code action} dalam satu transaksi dengan baris barang terkunci, lalu membaca ulang transaksi
     * pinjam setelah kunci didapat. Dengan begitu dua proses pada barang yang sama (misalnya dua pemilik menyetujui
     * dua peminjam, atau QR dipindai dua kali) berjalan bergantian dan yang kedua melihat hasil yang pertama.
     */
    private <T> T underItemLock(Integer loanId, Function<Loan, T> action) {
        Integer itemId = get(loanId).itemId();
        return loans.atomically(() -> {
            items.lockById(itemId);
            return action.apply(get(loanId));
        });
    }

    private ScanResult finish(Loan loan, Item item, User borrower, LocalDate today, LocalTime now, boolean gift) {
        boolean late = !gift && loan.endDate() != null && today.isAfter(loan.endDate());
        Loan done = loans.save(loan.withReturned(today, now, late));
        items.save(item.withStatus(gift ? ItemStatus.DIBERIKAN : ItemStatus.TERSEDIA, LocalDateTime.now(clock)));
        int points = contributions.record(done, item, borrower).points();
        if (gift) {
            notifier.notify(done.borrowerId(), "Barang diterima",
                    item.name() + " telah diberikan kepadamu. Beri rating di menu Aktivitas.", "✅");
            notifier.notify(done.ownerId(), "Serah-terima berhasil",
                    item.name() + " telah diberikan kepada " + borrower.firstName() + ".", "✅");
        } else {
            notifier.notify(done.borrowerId(), "Transaksi selesai", "Pengembalian " + item.name()
                    + " telah dikonfirmasi pemilik. Beri rating di menu Aktivitas.", "✅");
            notifier.notify(done.ownerId(), "Transaksi selesai", "Pengembalian " + item.name() + " dikonfirmasi."
                    + (points > 0 ? " +" + points + " poin." : ""), "✅");
        }
        return new ScanResult(done, points);
    }

    private void rejectOthers(Loan keep, Item item, String reasonSuffix, LoanStatus... statuses) {
        for (Loan other : loans.findByItemId(item.id())) {
            if (!other.id().equals(keep.id()) && List.of(statuses).contains(other.status())) {
                loans.save(other.withStatus(LoanStatus.DITOLAK));
                notifier.notify(other.borrowerId(), "Permintaan ditolak", item.name() + reasonSuffix, "❌");
            }
        }
    }

    private void releaseItem(Item item) {
        if (item.status() == ItemStatus.MENUNGGU) {
            items.save(item.withStatus(ItemStatus.TERSEDIA, LocalDateTime.now(clock)));
        }
    }

    private LoanView view(Loan l) {
        return new LoanView(l, item(l), user(l.ownerId()), user(l.borrowerId()),
                ratings.findByLoanId(l.id()).orElse(null));
    }

    private Loan get(Integer loanId) {
        return loans.findById(loanId).orElseThrow(() -> new EntityNotFoundException("Transaksi tidak ditemukan."));
    }

    private Item item(Loan l) {
        return items.findById(l.itemId()).orElseThrow(() -> new EntityNotFoundException("Barang tidak tersedia."));
    }

    private User user(Integer id) {
        return users.findById(id).orElseThrow(() -> new EntityNotFoundException("Pengguna tidak ditemukan."));
    }
}
