package org.delcom.ifs25007springbootdelshare.adapter.presenter;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Format tampilan tanggal, jam, dan waktu relatif dalam Bahasa Indonesia. */
public final class Formatters {

    private static final String[] MONTHS = {"Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli",
        "Agustus", "September", "Oktober", "November", "Desember"};
    private static final DateTimeFormatter HOUR_MINUTE = DateTimeFormatter.ofPattern("HH:mm");

    private Formatters() {}

    /** 5 Desember 2026. */
    public static String date(LocalDate d) {
        return d == null ? "-" : d.getDayOfMonth() + " " + MONTHS[d.getMonthValue() - 1] + " " + d.getYear();
    }

    /** 09:05. */
    public static String time(LocalTime t) {
        return t == null ? "-" : t.format(HOUR_MINUTE);
    }

    /** baru saja / N menit lalu / N jam lalu / N hari lalu. */
    public static String ago(LocalDateTime then, LocalDateTime now) {
        long minutes = Math.max(0, Duration.between(then, now).toMinutes());
        if (minutes < 1) {
            return "baru saja";
        }
        if (minutes < 60) {
            return minutes + " menit lalu";
        }
        if (minutes < 1440) {
            return minutes / 60 + " jam lalu";
        }
        return minutes / 1440 + " hari lalu";
    }

    /** Label hari: Hari ini / Kemarin / tanggal. */
    public static String dayLabel(LocalDate d, LocalDate today) {
        if (d.equals(today)) {
            return "Hari ini";
        }
        return d.equals(today.minusDays(1)) ? "Kemarin" : date(d);
    }

    public static String stars(int n) {
        return "★".repeat(Math.max(0, n));
    }

    /** Sisa waktu pinjam: "3 hari", "Hari ini", "Terlambat 2 hari". */
    public static String daysLeft(int days) {
        if (days < 0) {
            return "Terlambat " + -days + " hari";
        }
        return days == 0 ? "Hari ini" : days + " hari";
    }
}
