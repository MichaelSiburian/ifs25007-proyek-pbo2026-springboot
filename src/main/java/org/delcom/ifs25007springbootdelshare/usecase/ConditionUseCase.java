package org.delcom.ifs25007springbootdelshare.usecase;

import static org.delcom.ifs25007springbootdelshare.usecase.Validation.required;

import org.delcom.ifs25007springbootdelshare.domain.entity.CheckPhase;
import org.delcom.ifs25007springbootdelshare.domain.entity.ConditionCheck;
import org.delcom.ifs25007springbootdelshare.domain.entity.ConditionLevel;
import org.delcom.ifs25007springbootdelshare.domain.entity.Loan;
import org.delcom.ifs25007springbootdelshare.domain.exception.AccessDeniedException;
import org.delcom.ifs25007springbootdelshare.domain.exception.EntityNotFoundException;
import org.delcom.ifs25007springbootdelshare.domain.port.IFileStorage;
import org.delcom.ifs25007springbootdelshare.domain.repository.IConditionRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.ILoanRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Dokumentasi kondisi barang saat diambil dan dikembalikan. */
public class ConditionUseCase {

    public static final int MIN_PHOTOS = 2;

    private final IConditionRepository checks;
    private final ILoanRepository loans;
    private final IFileStorage storage;
    private final Clock clock;

    public ConditionUseCase(IConditionRepository checks, ILoanRepository loans, IFileStorage storage, Clock clock) {
        this.checks = checks;
        this.loans = loans;
        this.storage = storage;
        this.clock = clock;
    }

    /** Menyimpan pemeriksaan (menimpa yang lama untuk fase yang sama) dan mengembalikan pesan hasil. */
    public String save(Integer userId, Integer loanId, CheckPhase phase, ConditionLevel level, String note,
            List<Upload> photos) {
        Loan loan = loans.findById(loanId).orElseThrow(() -> new EntityNotFoundException("Transaksi tidak ditemukan."));
        if (!loan.involves(userId)) {
            throw new AccessDeniedException("Kamu tidak berhak mengisi pemeriksaan ini.");
        }
        required(photos != null && photos.size() >= MIN_PHOTOS, "Unggah minimal 2 foto kondisi barang.");
        required(level != null, "Pilih kondisi barang: Baik, Lecet ringan, atau Rusak.");
        List<String> paths = photos.stream().map(p -> ImageUploads.saveImage(storage, p)).toList();
        Optional<ConditionCheck> old = checks.findByLoanIdAndPhase(loanId, phase);
        ConditionCheck entity = new ConditionCheck(old.map(ConditionCheck::id).orElse(null), loanId, phase, level,
                note == null ? "" : note.trim(), paths, LocalDateTime.now(clock));
        checks.save(entity);
        return message(loanId, phase, level);
    }

    public Optional<ConditionCheck> find(Integer loanId, CheckPhase phase) {
        return checks.findByLoanIdAndPhase(loanId, phase);
    }

    private String message(Integer loanId, CheckPhase phase, ConditionLevel level) {
        if (phase != CheckPhase.IN) {
            return "Pemeriksaan tersimpan.";
        }
        return checks.findByLoanIdAndPhase(loanId, CheckPhase.OUT).map(out -> {
            if (level.ordinal() > out.level().ordinal()) {
                return "Terdeteksi perbedaan: kondisi " + level.label().toLowerCase(Locale.ROOT) + " (awal: "
                        + out.level().label().toLowerCase(Locale.ROOT) + "). Kamu bisa melaporkan masalah.";
            }
            return "Kondisi sesuai dengan pemeriksaan awal.";
        }).orElse("Pemeriksaan tersimpan. Belum ada foto awal untuk dibandingkan.");
    }
}
