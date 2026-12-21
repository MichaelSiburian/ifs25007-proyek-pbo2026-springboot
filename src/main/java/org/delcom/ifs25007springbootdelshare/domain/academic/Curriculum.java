package org.delcom.ifs25007springbootdelshare.domain.academic;

import java.util.List;

/**
 * Kurikulum satu program studi: tahun berlaku dan daftar mata kuliah per semester.
 *
 * @param semesters indeks 0 = Semester I; tiap semester tidak kosong
 */
public record Curriculum(int year, List<List<Course>> semesters) {

    public Curriculum {
        semesters = semesters.stream().map(List::copyOf).toList();
    }

    public int semesterCount() {
        return semesters.size();
    }

    /** Mata kuliah semester ke-number (mulai 1); kosong bila di luar rentang. */
    public List<Course> courses(int number) {
        return number >= 1 && number <= semesters.size() ? semesters.get(number - 1) : List.of();
    }
}
