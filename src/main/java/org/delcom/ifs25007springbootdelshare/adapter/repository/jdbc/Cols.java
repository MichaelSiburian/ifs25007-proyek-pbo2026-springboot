package org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

/** Konversi nilai kolom yang sering dipakai pada pemetaan baris. */
final class Cols {

    private static final String SEP = "|";

    private Cols() {}

    static Integer integer(ResultSet rs, String col) throws SQLException {
        return rs.getObject(col, Integer.class);
    }

    static LocalDate date(ResultSet rs, String col) throws SQLException {
        return rs.getObject(col, LocalDate.class);
    }

    static LocalTime time(ResultSet rs, String col) throws SQLException {
        return rs.getObject(col, LocalTime.class);
    }

    static LocalDateTime dateTime(ResultSet rs, String col) throws SQLException {
        return rs.getObject(col, LocalDateTime.class);
    }

    static <E extends Enum<E>> E enumOf(ResultSet rs, String col, Class<E> type) throws SQLException {
        String v = rs.getString(col);
        return v == null ? null : Enum.valueOf(type, v);
    }

    static String join(List<String> values) {
        return String.join(SEP, values);
    }

    static List<String> split(String value) {
        return value == null || value.isBlank() ? List.of() : Arrays.asList(value.split(Pattern.quote(SEP)));
    }
}
