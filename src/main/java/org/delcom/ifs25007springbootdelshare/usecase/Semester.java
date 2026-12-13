package org.delcom.ifs25007springbootdelshare.usecase;

import java.time.LocalDate;
import java.time.Month;

/** Semester akademik: Ganjil (1 Agustus - 31 Januari) dan Genap (1 Februari - 31 Juli). */
public record Semester(LocalDate start, boolean odd, String label) {

    public static Semester of(LocalDate day) {
        int month = day.getMonthValue();
        if (month >= Month.AUGUST.getValue()) {
            return odd(day.getYear());
        }
        if (month == Month.JANUARY.getValue()) {
            return odd(day.getYear() - 1);
        }
        int year = day.getYear();
        return new Semester(LocalDate.of(year, Month.FEBRUARY, 1), false,
                "Semester Genap " + (year - 1) + "/" + year);
    }

    private static Semester odd(int startYear) {
        return new Semester(LocalDate.of(startYear, Month.AUGUST, 1), true,
                "Semester Ganjil " + startYear + "/" + (startYear + 1));
    }

    /**
     * Semester ke berapa bagi mahasiswa angkatan tertentu (angkatan 2025 pada Ganjil 2026/2027 = 3).
     * Bernilai 0 bila angkatan tidak valid.
     */
    public int numberFor(String angkatan) {
        if (angkatan == null || !angkatan.matches("\\d{4}")) {
            return 0;
        }
        int academicYear = odd ? start.getYear() : start.getYear() - 1;
        int number = (academicYear - Integer.parseInt(angkatan)) * 2 + (odd ? 1 : 2);
        return Math.max(number, 0);
    }

    /** Kode singkat semester, mis. 20261 (ganjil) atau 20272 (genap). */
    public String code() {
        return start.getYear() + (odd ? "1" : "2");
    }
}
