package org.delcom.ifs25007springbootdelshare.usecase;

import org.delcom.ifs25007springbootdelshare.domain.academic.Course;
import org.delcom.ifs25007springbootdelshare.domain.academic.Curriculum;
import org.delcom.ifs25007springbootdelshare.domain.academic.CurriculumEntry;
import org.delcom.ifs25007springbootdelshare.domain.port.ICurriculumCatalog;
import java.util.List;

/**
 * Konteks akademik: mata kuliah pada semester tertentu untuk satu program studi. Nomor semester dihitung oleh
 * pemanggil (Semester.numberFor), bukan di sini, sehingga use case ini tidak bergantung pada cara menghitungnya
 * dan tidak mengubah profil pengguna.
 */
public class AcademicContext {

    public enum Status {
        /** Mata kuliah tersedia. */
        AVAILABLE,
        /** Prodi tidak dikenal atau berkasnya tidak valid ("belum tersedia"). */
        UNAVAILABLE,
        /** Angkatan sebelum tahun kurikulum, atau semester di luar kurikulum. */
        NO_DATA
    }

    /**
     * @param curriculumYear 0 bila tidak ada kurikulum atau tahunnya tidak tercatat di berkas
     * @param courses kosong kecuali status AVAILABLE
     * @param message alasan yang aman ditampilkan; null bila AVAILABLE
     */
    public record Result(Status status, String prodi, int semester, int curriculumYear, List<Course> courses,
            String message) {

        public boolean available() {
            return status == Status.AVAILABLE;
        }

        public List<String> courseNames() {
            return courses.stream().map(Course::name).toList();
        }
    }

    private final ICurriculumCatalog catalog;

    public AcademicContext(ICurriculumCatalog catalog) {
        this.catalog = catalog;
    }

    /**
     * Konteks pengguna: semester dari profilnya; angkatan sebelum tahun kurikulum berarti tidak ada data. Bila
     * berkas tidak mencatat tahun, angkatan tidak diperiksa.
     */
    public Result forStudent(String prodi, int angkatan, int semester) {
        return resolve(prodi, semester, angkatan);
    }

    /** Pilihan manual prodi dan semester lain; tidak memeriksa angkatan dan tidak mengubah profil. */
    public Result manual(String prodi, int semester) {
        return resolve(prodi, semester, null);
    }

    private Result resolve(String prodi, int semester, Integer angkatan) {
        CurriculumEntry entry = catalog.find(prodi).orElse(null);
        if (entry == null) {
            return none(Status.UNAVAILABLE, prodi, semester, 0, "Data kurikulum prodi ini belum tersedia.");
        }
        if (!entry.available()) {
            return none(Status.UNAVAILABLE, prodi, semester, 0, "Data kurikulum prodi ini " + entry.reason());
        }
        Curriculum c = entry.curriculum();
        if (angkatan != null && c.year() > 0 && angkatan < c.year()) {
            return none(Status.NO_DATA, prodi, semester, c.year(),
                    "Tidak ada data: kurikulum yang tersedia berlaku mulai angkatan " + c.year() + ".");
        }
        if (semester < 1 || semester > c.semesterCount()) {
            return none(Status.NO_DATA, prodi, semester, c.year(),
                    "Tidak ada data untuk semester " + semester + " (kurikulum memuat " + c.semesterCount()
                            + " semester).");
        }
        List<Course> courses = c.courses(semester);
        if (courses.isEmpty()) {
            return none(Status.NO_DATA, prodi, semester, c.year(),
                    "Semester " + semester + " tidak memuat mata kuliah pada data kurikulum.");
        }
        return new Result(Status.AVAILABLE, prodi, semester, c.year(), courses, null);
    }

    private static Result none(Status status, String prodi, int semester, int year, String message) {
        return new Result(status, prodi, semester, year, List.of(), message);
    }
}
