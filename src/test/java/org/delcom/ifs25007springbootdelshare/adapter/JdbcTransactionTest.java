package org.delcom.ifs25007springbootdelshare.adapter;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;
import javax.sql.DataSource;
import org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc.Jdbc;
import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.junit.jupiter.api.Test;

/** Batas transaksi JDBC: simpan bersama, batal bersama, dan kegagalan koneksi. */
class JdbcTransactionTest {

    private static Jdbc freshJdbc() {
        Jdbc j = new Jdbc(Repos.dataSource());
        j.execute("create table tx_demo (id integer primary key, note varchar(20))");
        return j;
    }

    private static int count(Jdbc j) {
        return j.queryOne("select count(*) from tx_demo", rs -> rs.getInt(1)).orElseThrow();
    }

    @Test
    void changesAreKeptTogetherWhenTheBlockSucceeds() {
        Jdbc j = freshJdbc();
        String result = j.inTransaction(() -> {
            j.update("insert into tx_demo values (1, 'a')");
            // pembacaan di dalam transaksi melihat perubahan yang belum di-commit
            assertEquals(1, count(j));
            return j.inTransaction(() -> { // bersarang: ikut transaksi yang sama
                j.update("insert into tx_demo values (2, 'b')");
                return "ok";
            });
        });
        assertEquals("ok", result);
        assertEquals(2, count(j));
    }

    @Test
    void everythingIsRolledBackWhenTheBlockFails() {
        Jdbc j = freshJdbc();
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> j.inTransaction(() -> {
            j.update("insert into tx_demo values (1, 'a')");
            j.update("insert into tx_demo values (2, 'b')");
            throw new IllegalStateException("gagal di tengah");
        }));
        assertEquals("gagal di tengah", e.getMessage());
        assertEquals(0, count(j));
        // Setelah rollback, thread ini kembali ke mode biasa (satu koneksi per pernyataan).
        j.update("insert into tx_demo values (3, 'c')");
        assertEquals(1, count(j));
    }

    @Test
    void databaseErrorInsideTheBlockRollsBackToo() {
        Jdbc j = freshJdbc();
        j.update("insert into tx_demo values (1, 'a')");
        assertThrows(DomainException.class, () -> j.inTransaction(() -> {
            j.update("insert into tx_demo values (2, 'b')");
            return j.update("insert into tx_demo values (1, 'duplikat')");
        }));
        assertEquals(Optional.of(1), Optional.of(count(j)));
    }

    // ---------- kegagalan koneksi (koneksi palsu) ----------
    private static DataSource dataSourceFailingOn(String method) {
        Connection connection = (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                new Class<?>[] {Connection.class}, (proxy, m, args) -> {
                    if (m.getName().equals(method)) {
                        throw new SQLException("gagal " + method);
                    }
                    return m.getReturnType() == boolean.class ? Boolean.FALSE : null;
                });
        return (DataSource) Proxy.newProxyInstance(DataSource.class.getClassLoader(), new Class<?>[] {DataSource.class},
                (proxy, m, args) -> connection);
    }

    @Test
    void failedRollbackIsAttachedToTheOriginalError() {
        Jdbc j = new Jdbc(dataSourceFailingOn("rollback"));
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> j.inTransaction(() -> {
            throw new IllegalStateException("asal");
        }));
        assertEquals("asal", e.getMessage());
        assertEquals(1, e.getSuppressed().length);
        assertEquals("gagal rollback", e.getSuppressed()[0].getMessage());
    }

    @Test
    void failedCommitIsReportedAsDatabaseError() {
        Jdbc j = new Jdbc(dataSourceFailingOn("commit"));
        DomainException e = assertThrows(DomainException.class, () -> j.inTransaction(() -> "x"));
        assertEquals("Terjadi kesalahan pada basis data.", e.getMessage());
    }
}
