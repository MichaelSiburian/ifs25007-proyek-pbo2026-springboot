package org.delcom.ifs25007springbootdelshare.usecase;

import org.delcom.ifs25007springbootdelshare.domain.entity.ContributionLog;
import org.delcom.ifs25007springbootdelshare.domain.entity.ContributionTag;
import org.delcom.ifs25007springbootdelshare.domain.entity.Item;
import org.delcom.ifs25007springbootdelshare.domain.entity.Loan;
import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.domain.exception.EntityNotFoundException;
import org.delcom.ifs25007springbootdelshare.domain.port.IPdfWriter;
import org.delcom.ifs25007springbootdelshare.domain.repository.IContributionRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.IUserRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Skor kontribusi: aturan poin, ringkasan per semester, dan unduhan PDF. */
public class ContributionUseCase {

    public static final int[] POINTS_BY_TIMES = {10, 5, 2};
    public static final int DAILY_LIMIT = 3;
    public static final int REPEAT_DAYS = 14;
    public static final int REPEAT_TIMES = 3;
    public static final int RECENT_LIMIT = 10;

    /** Hasil penghitungan poin untuk satu transaksi. */
    public record Award(int points, ContributionTag tag, int sequence) {}

    /** Akumulasi poin pada suatu rentang waktu. */
    public record Window(int points, int contributions, int people) {}

    /** Ringkasan skor di halaman kontribusi. */
    public record ScoreSummary(Window semester, String semesterLabel, List<ContributionLog> recent, String repeatNote) {}

    /** Isi dokumen ringkasan kontribusi. */
    public record SummaryDocument(User user, String semesterLabel, Window semester, String verificationCode,
            LocalDate created, int studentSemester) {}

    private final IContributionRepository logs;
    private final IUserRepository users;
    private final IPdfWriter pdf;
    private final Clock clock;

    public ContributionUseCase(IContributionRepository logs, IUserRepository users, IPdfWriter pdf, Clock clock) {
        this.logs = logs;
        this.users = users;
        this.pdf = pdf;
        this.clock = clock;
    }

    /** Menghitung poin sesuai aturan lalu mencatatnya pada log kontribusi pemilik. */
    public ContributionLog record(Loan loan, Item item, User borrower) {
        LocalDate today = LocalDate.now(clock);
        Award award = award(loan.ownerId(), borrower.id(), item, today);
        return logs.save(new ContributionLog(null, loan.ownerId(), borrower.id(), loan.id(), item.name(),
                item.imagePath(), borrower.firstName(), today, award.points(), award.tag(), award.sequence()));
    }

    Award award(Integer ownerId, Integer borrowerId, Item item, LocalDate today) {
        List<ContributionLog> mine = logs.findByOwnerId(ownerId);
        LocalDate from = Semester.of(today).start();
        long before = mine.stream().filter(e -> e.borrowerId().equals(borrowerId)
                && e.tag() != ContributionTag.DIBERIKAN && !e.date().isBefore(from)).count();
        int n = (int) before + 1;
        int points = n <= POINTS_BY_TIMES.length ? POINTS_BY_TIMES[n - 1] : 0;
        ContributionTag tag = switch (n) {
            case 1 -> ContributionTag.PENGGUNA_BARU;
            case 2 -> ContributionTag.KEDUA_KALI;
            case 3 -> ContributionTag.KETIGA_KALI;
            default -> ContributionTag.KE_N_KALI;
        };
        List<ContributionLog> earnedToday = mine.stream()
                .filter(e -> e.date().equals(today) && e.points() > 0).toList();
        if (item.isGift()) {
            return new Award(0, ContributionTag.DIBERIKAN, n);
        }
        if (earnedToday.stream().anyMatch(e -> e.itemName().equals(item.name()))) {
            return new Award(0, ContributionTag.BARANG_SAMA, n);
        }
        if (earnedToday.size() >= DAILY_LIMIT) {
            return new Award(0, ContributionTag.BATAS_HARIAN, n);
        }
        return new Award(points, tag, n);
    }

    /** Catatan kontribusi pemilik per transaksi (kunci: id transaksi), untuk menampilkan poin pada daftar selesai. */
    public java.util.Map<Integer, ContributionLog> logsByLoan(Integer ownerId) {
        java.util.Map<Integer, ContributionLog> byLoan = new java.util.HashMap<>();
        for (ContributionLog l : logs.findByOwnerId(ownerId)) {
            byLoan.putIfAbsent(l.loanId(), l);
        }
        return byLoan;
    }

    public ScoreSummary score(Integer userId) {
        LocalDate today = LocalDate.now(clock);
        List<ContributionLog> all = logs.findByOwnerId(userId);
        Semester semester = Semester.of(today);
        List<ContributionLog> inSemester = all.stream().filter(e -> !e.date().isBefore(semester.start())).toList();
        return new ScoreSummary(window(inSemester), semester.label(),
                inSemester.stream().limit(RECENT_LIMIT).toList(), repeatNote(all, today));
    }

    public SummaryDocument summary(Integer userId) {
        User user = users.findById(userId).orElseThrow(() -> new EntityNotFoundException("Pengguna tidak ditemukan."));
        LocalDate today = LocalDate.now(clock);
        Semester semester = Semester.of(today);
        Window w = score(userId).semester();
        String code = "DS-" + semester.code() + "-" + userId + "-" + w.points();
        return new SummaryDocument(user, semester.label(), w, code, today, semester.numberFor(user.angkatan()));
    }

    public byte[] summaryPdf(Integer userId) {
        SummaryDocument d = summary(userId);
        return pdf.write(List.of(
                "DelShare - Ringkasan Kontribusi",
                "",
                d.semesterLabel(),
                "Nama: " + d.user().fullName(),
                "NIM: " + d.user().nim(),
                "Program studi: " + d.user().prodi(),
                "Total poin: " + d.semester().points(),
                "Kontribusi: " + d.semester().contributions() + " (" + d.semester().people() + " orang berbeda)",
                "Kode verifikasi: " + d.verificationCode(),
                "Dibuat: " + d.created(),
                "Dasar perhitungan: Poin",
                "",
                "Skor adalah indikator pendukung, tanpa peringkat otomatis dan tanpa",
                "memperhitungkan harga barang. Penilaian akhir tetap oleh pihak kampus."));
    }

    private static Window window(List<ContributionLog> list) {
        int points = list.stream().mapToInt(ContributionLog::points).sum();
        long people = list.stream().map(ContributionLog::borrowerId).distinct().count();
        return new Window(points, list.size(), (int) people);
    }

    /** Catatan jika pemilik berulang kali meminjamkan ke orang yang sama dalam waktu dekat. */
    private static String repeatNote(List<ContributionLog> all, LocalDate today) {
        Map<Integer, Integer> counts = new HashMap<>();
        Map<Integer, String> names = new HashMap<>();
        List<ContributionLog> recent = new ArrayList<>(all.stream()
                .filter(e -> e.tag() != ContributionTag.DIBERIKAN
                        && ChronoUnit.DAYS.between(e.date(), today) <= REPEAT_DAYS).toList());
        for (ContributionLog e : recent) {
            counts.merge(e.borrowerId(), 1, Integer::sum);
            names.put(e.borrowerId(), e.borrowerName());
        }
        return counts.entrySet().stream().filter(en -> en.getValue() >= REPEAT_TIMES).findFirst()
                .map(en -> "Sistem mendeteksi " + en.getValue() + " kali meminjamkan barang ke orang yang sama ("
                        + names.get(en.getKey()) + ") dalam " + REPEAT_DAYS
                        + " hari. Poinnya diturunkan sesuai aturan, tidak ada hukuman. Kontribusi lain tidak"
                        + " terpengaruh.")
                .orElse(null);
    }
}
