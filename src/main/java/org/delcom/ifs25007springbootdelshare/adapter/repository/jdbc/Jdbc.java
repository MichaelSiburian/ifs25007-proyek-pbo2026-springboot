package org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc;

import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import javax.sql.DataSource;

/**
 * Pembantu JDBC murni (PreparedStatement, tanpa ORM).
 *
 * <p>Biasanya setiap pernyataan memakai koneksinya sendiri. Di dalam {@link #inTransaction(Supplier)}, semua
 * pernyataan pada thread yang sama memakai satu koneksi dan baru disimpan permanen saat blok selesai tanpa error.
 */
public final class Jdbc {

    /** Pemetaan satu baris hasil query ke objek. */
    @FunctionalInterface
    public interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    @FunctionalInterface
    private interface Work<T> {
        T run(Connection connection) throws SQLException;
    }

    private static final String DB_ERROR = "Terjadi kesalahan pada basis data.";

    private final DataSource dataSource;
    private final ThreadLocal<Connection> transaction = new ThreadLocal<>();

    public Jdbc(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) {
        return run(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                bind(ps, params);
                try (ResultSet rs = ps.executeQuery()) {
                    List<T> out = new ArrayList<>();
                    while (rs.next()) {
                        out.add(mapper.map(rs));
                    }
                    return out;
                }
            }
        });
    }

    public <T> Optional<T> queryOne(String sql, RowMapper<T> mapper, Object... params) {
        return query(sql, mapper, params).stream().findFirst();
    }

    public int update(String sql, Object... params) {
        return run(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                bind(ps, params);
                return ps.executeUpdate();
            }
        });
    }

    /** Menjalankan INSERT dan mengembalikan nilai kolom id yang dibuat database. */
    public int insert(String sql, Object... params) {
        return run(c -> {
            try (PreparedStatement ps = c.prepareStatement(sql, new String[] {"id"})) {
                bind(ps, params);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    return keys.getInt(1);
                }
            }
        });
    }

    /** Menjalankan satu pernyataan DDL/DML tanpa parameter. */
    public void execute(String sql) {
        run(c -> {
            try (Statement st = c.createStatement()) {
                return st.execute(sql);
            }
        });
    }

    /**
     * Menjalankan {@code work} dalam satu transaksi: semua pernyataan di dalamnya disimpan bersama, atau dibatalkan
     * semuanya bila ada error. Pemanggilan bersarang ikut transaksi yang sudah berjalan.
     */
    public <T> T inTransaction(Supplier<T> work) {
        if (transaction.get() != null) {
            return work.get();
        }
        try (Connection c = dataSource.getConnection()) {
            c.setAutoCommit(false);
            transaction.set(c);
            try {
                T result = work.get();
                c.commit();
                return result;
            } catch (RuntimeException e) {
                try {
                    c.rollback();
                } catch (SQLException rollbackFailure) {
                    e.addSuppressed(rollbackFailure);
                }
                throw e;
            } finally {
                transaction.remove();
            }
        } catch (SQLException e) {
            throw new DomainException(DB_ERROR, e);
        }
    }

    private <T> T run(Work<T> work) {
        try {
            Connection bound = transaction.get();
            if (bound != null) {
                return work.run(bound);
            }
            try (Connection c = dataSource.getConnection()) {
                return work.run(c);
            }
        } catch (SQLException e) {
            throw new DomainException(DB_ERROR, e);
        }
    }

    private static void bind(PreparedStatement ps, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            Object v = params[i];
            ps.setObject(i + 1, v instanceof Enum<?> e ? e.name() : v);
        }
    }
}
