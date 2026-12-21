package org.delcom.ifs25007springbootdelshare.adapter.academic;

import org.delcom.ifs25007springbootdelshare.domain.academic.Course;
import org.delcom.ifs25007springbootdelshare.domain.academic.Curriculum;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Membaca berkas kurikulum: baris pertama opsional "data kurikulum &lt;tahun&gt;" (tanpa baris itu tahun = 0, tidak
 * diketahui), lalu blok "Semester I..", butir "- Nama". Penanda "(+P)" di akhir nama menjadi penanda praktikum.
 * Semester tanpa butir tetap dibaca sebagai semester kosong. Bentuk yang tidak dikenal ditolak dengan
 * {@link InvalidCurriculum}, bukan ditebak.
 */
final class CurriculumParser {

    private static final Pattern HEADER = Pattern.compile("data kurikulum (\\d{4})", Pattern.CASE_INSENSITIVE);
    private static final Pattern SEMESTER = Pattern.compile("Semester ([IVX]+)", Pattern.CASE_INSENSITIVE);
    private static final Pattern ITEM = Pattern.compile("-\\s*(.+?)\\s*");
    private static final Pattern PRACTICUM = Pattern.compile("(.*?)\\s*\\(\\+P\\)");
    private static final String[] ROMAN = {"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII"};

    /** Berkas tidak dapat dipakai; pesannya menjadi alasan "belum tersedia". */
    static final class InvalidCurriculum extends Exception {
        InvalidCurriculum(String message) {
            super(message);
        }
    }

    private CurriculumParser() {}

    static Curriculum parse(String content) throws InvalidCurriculum {
        List<String> lines = content.replace("\uFEFF", "").lines().map(String::trim).filter(l -> !l.isEmpty())
                .toList();
        Matcher header = HEADER.matcher(lines.isEmpty() ? "" : lines.get(0));
        boolean hasYear = header.matches();
        List<List<Course>> semesters = new ArrayList<>();
        List<Course> current = null;
        for (String line : lines.subList(hasYear ? 1 : 0, lines.size())) {
            Matcher sem = SEMESTER.matcher(line);
            Matcher item = ITEM.matcher(line);
            if (sem.matches()) {
                int number = roman(sem.group(1));
                if (number != semesters.size() + 1) {
                    throw new InvalidCurriculum("urutan semester tidak berurutan pada 'Semester " + sem.group(1)
                            + "'");
                }
                current = new ArrayList<>();
                semesters.add(current);
            } else if (item.matches() && current != null) {
                current.add(course(item.group(1)));
            } else {
                throw new InvalidCurriculum("baris tidak dikenali: '" + line + "'");
            }
        }
        if (semesters.isEmpty()) {
            throw new InvalidCurriculum("tidak ada blok semester");
        }
        return new Curriculum(hasYear ? Integer.parseInt(header.group(1)) : 0, semesters);
    }

    private static Course course(String text) {
        Matcher p = PRACTICUM.matcher(text);
        return p.matches() ? new Course(p.group(1), true) : new Course(text, false);
    }

    private static int roman(String text) throws InvalidCurriculum {
        for (int i = 0; i < ROMAN.length; i++) {
            if (ROMAN[i].equalsIgnoreCase(text)) {
                return i + 1;
            }
        }
        throw new InvalidCurriculum("penomoran semester tidak dikenali: '" + text + "'");
    }
}
