package org.delcom.ifs25007springbootdelshare.usecase;

import static org.delcom.ifs25007springbootdelshare.usecase.Validation.blank;
import static org.delcom.ifs25007springbootdelshare.usecase.Validation.clean;
import static org.delcom.ifs25007springbootdelshare.usecase.Validation.required;

import org.delcom.ifs25007springbootdelshare.domain.entity.CheckPhase;
import org.delcom.ifs25007springbootdelshare.domain.entity.ConditionCheck;
import org.delcom.ifs25007springbootdelshare.domain.entity.Item;
import org.delcom.ifs25007springbootdelshare.domain.entity.Loan;
import org.delcom.ifs25007springbootdelshare.domain.entity.NotificationAction;
import org.delcom.ifs25007springbootdelshare.domain.entity.Report;
import org.delcom.ifs25007springbootdelshare.domain.entity.ReportStatus;
import org.delcom.ifs25007springbootdelshare.domain.entity.ReportType;
import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.domain.exception.AccessDeniedException;
import org.delcom.ifs25007springbootdelshare.domain.exception.EntityNotFoundException;
import org.delcom.ifs25007springbootdelshare.domain.port.IFileStorage;
import org.delcom.ifs25007springbootdelshare.domain.repository.IConditionRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.IItemRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.ILoanRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.IReportRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.IUserRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/** Laporan barang rusak/hilang dan penanganannya oleh admin. */
public class ReportUseCase {

    public static final String PERSONAL_ITEM = "Sepeda (barang pribadi)";

    /** Formulir laporan. */
    public record ReportCommand(ReportType type, String itemName, String chronology, LocalDate incidentDate,
            String location, List<Upload> photos, boolean confirmed) {}

    /** Saran penyelesaian: langkah + dokumentasi kondisi awal dan kini bila ada. */
    public record Advice(List<String> steps, Optional<ConditionCheck> before, Optional<ConditionCheck> after) {}

    private final IReportRepository reports;
    private final IUserRepository users;
    private final IItemRepository items;
    private final ILoanRepository loans;
    private final IConditionRepository checks;
    private final IFileStorage storage;
    private final Notifier notifier;
    private final Clock clock;

    public ReportUseCase(IReportRepository reports, IUserRepository users, IItemRepository items,
            ILoanRepository loans, IConditionRepository checks, IFileStorage storage, Notifier notifier,
            Clock clock) {
        this.reports = reports;
        this.users = users;
        this.items = items;
        this.loans = loans;
        this.checks = checks;
        this.storage = storage;
        this.notifier = notifier;
        this.clock = clock;
    }

    /** Pilihan barang pada formulir: semua barang aktif + barang pribadi. */
    public List<String> itemNames() {
        Set<String> names = new LinkedHashSet<>();
        items.findAll().stream().filter(i -> !i.deleted()).forEach(i -> names.add(i.name()));
        names.add(PERSONAL_ITEM);
        return List.copyOf(names);
    }

    public Report submit(Integer userId, ReportCommand c) {
        String item = clean(c.itemName());
        String chronology = clean(c.chronology());
        String location = clean(c.location());
        required(Validation.filled(c.type(), item, chronology, c.incidentDate(), location),
                "Barang, kronologi, tanggal, dan lokasi kejadian wajib diisi.");
        required(c.photos() != null && !c.photos().isEmpty(), "Unggah minimal 1 foto bukti.");
        required(c.confirmed(), "Centang pernyataan bahwa informasi ini benar.");
        required(!c.incidentDate().isAfter(LocalDate.now(clock)), "Tanggal kejadian tidak boleh di masa depan.");
        List<String> paths = c.photos().stream().map(p -> ImageUploads.saveImage(storage, p)).toList();
        Report saved = reports.save(new Report(null, userId, c.type(), item, chronology, c.incidentDate(), location,
                paths, ReportStatus.DITERIMA, null, LocalDateTime.now(clock)));
        notifier.notify(userId, "Laporan diterima", "Laporan " + c.type().label().toLowerCase(Locale.ROOT)
                + " untuk " + item + " sedang menunggu peninjauan admin.", "📝", NotificationAction.REPORT,
                saved.id());
        return saved;
    }

    public List<Report> mine(Integer userId) {
        return reports.findByUserId(userId);
    }

    public Report get(Integer userId, Integer reportId) {
        Report r = reports.findById(reportId).orElseThrow(() -> new EntityNotFoundException("Laporan tidak ditemukan."));
        if (!r.userId().equals(userId) && !user(userId).isAdmin()) {
            throw new AccessDeniedException("Kamu tidak berhak melihat laporan ini.");
        }
        return r;
    }

    public List<Report> listAll(Integer adminId) {
        requireAdmin(adminId);
        return reports.findAll().stream().sorted((a, b) -> b.id().compareTo(a.id())).toList();
    }

    public Report startReview(Integer adminId, Integer reportId) {
        requireAdmin(adminId);
        Report r = find(reportId);
        required(r.status() == ReportStatus.DITERIMA, "Laporan ini sudah ditinjau.");
        return update(r.withStatus(ReportStatus.DITINJAU, r.resolution()));
    }

    public Report resolve(Integer adminId, Integer reportId, String resolution) {
        requireAdmin(adminId);
        required(!blank(resolution), "Isi hasil dan tindak lanjut.");
        Report r = find(reportId);
        required(r.status() != ReportStatus.SELESAI, "Laporan ini sudah selesai.");
        return update(r.withStatus(ReportStatus.SELESAI, resolution.trim()));
    }

    /** Saran penyelesaian berbasis aturan + perbandingan dokumentasi kondisi (bila ada). */
    public Advice advice(Integer userId, Integer reportId) {
        Report r = get(userId, reportId);
        Optional<Loan> loan = loans.findAll().stream()
                .filter(l -> items.findById(l.itemId()).map(Item::name).filter(r.itemName()::equals).isPresent())
                .filter(l -> !checks.findByLoanId(l.id()).isEmpty())
                .findFirst();
        List<String> steps = r.type() == ReportType.RUSAK
                ? List.of("Kumpulkan bukti kondisi awal dan kondisi kini barang.",
                        "Diskusikan perbaikan atau penggantian dengan pemilik/pihak terkait.",
                        "Admin akan meninjau dan mencatat hasilnya.")
                : List.of("Periksa kembali lokasi terakhir dan tanyakan pada pihak terkait.",
                        "Hubungi admin bila barang belum ditemukan dalam 1×24 jam.",
                        "Admin akan meninjau dan mencatat tindak lanjut.");
        return new Advice(steps,
                loan.flatMap(l -> checks.findByLoanIdAndPhase(l.id(), CheckPhase.OUT)),
                loan.flatMap(l -> checks.findByLoanIdAndPhase(l.id(), CheckPhase.IN)));
    }

    private Report update(Report r) {
        Report saved = reports.save(r);
        String status = saved.status().label();
        notifier.notify(saved.userId(), "Laporan " + status.toLowerCase(Locale.ROOT),
                "Laporan " + saved.type().label().toLowerCase(Locale.ROOT) + " " + saved.itemName()
                        + " kini berstatus " + status + "."
                        + (blank(saved.resolution()) ? "" : " Catatan: " + saved.resolution()),
                saved.status() == ReportStatus.SELESAI ? "✅" : "📝", NotificationAction.REPORT, saved.id());
        return saved;
    }

    private Report find(Integer id) {
        return reports.findById(id).orElseThrow(() -> new EntityNotFoundException("Laporan tidak ditemukan."));
    }

    private User user(Integer id) {
        return users.findById(id).orElseThrow(() -> new EntityNotFoundException("Pengguna tidak ditemukan."));
    }

    private void requireAdmin(Integer id) {
        if (!user(id).isAdmin()) {
            throw new AccessDeniedException("Hanya admin yang dapat melakukan aksi ini.");
        }
    }
}
