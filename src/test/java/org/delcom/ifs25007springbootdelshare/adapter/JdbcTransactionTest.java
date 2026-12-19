package org.delcom.ifs25007springbootdelshare.adapter;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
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

    // ---------- rollback eksplisit dan pelepasan koneksi (koneksi palsu yang mencatat panggilan) ----------
    /** DataSource palsu: mencatat commit/rollback/close dan bisa dipaksa gagal pada method tertentu. */
    private static final class Recorder {
        final List<String> calls = new ArrayList<>();
        final Set<String> failing = new HashSet<>();
        int opened;

        DataSource dataSource() {
            Connection connection = (Connection) Proxy.newProxyInstance(Connection.class.getClassLoader(),
                    new Class<?>[] {Connection.class}, (proxy, m, args) -> {
                        String name = m.getName();
                        if (name.equals("commit") || name.equals("rollback") || name.equals("close")) {
                            calls.add(name);
                        }
                        if (failing.contains(name)) {
                            throw new SQLException("gagal " + name);
                        }
                        return m.getReturnType() == boolean.class ? Boolean.FALSE : null;
                    });
            return (DataSource) Proxy.newProxyInstance(DataSource.class.getClassLoader(),
                    new Class<?>[] {DataSource.class}, (proxy, m, args) -> {
                        opened++;
                        return connection;
                    });
        }
    }

    @Test
    void runtimeExceptionTriggersExplicitRollbackAndReleasesConnection() {
        Recorder rec = new Recorder();
        Jdbc j = new Jdbc(rec.dataSource());
        IllegalStateException boom = new IllegalStateException("boom");
        assertSame(boom, assertThrows(IllegalStateException.class, () -> j.inTransaction(() -> {
            throw boom;
        })));
        assertEquals(List.of("rollback", "close"), rec.calls);
    }

    @Test
    void errorTriggersExplicitRollbackAndIsRethrownUnchanged() {
        Recorder rec = new Recorder();
        Jdbc j = new Jdbc(rec.dataSource());
        AssertionError fatal = new AssertionError("fatal");
        assertSame(fatal, assertThrows(AssertionError.class, () -> j.inTransaction(() -> {
            throw fatal;
        })));
        assertEquals(List.of("rollback", "close"), rec.calls);
    }

    @Test
    void failedRollbackAfterAnErrorIsAttachedAsSuppressed() {
        Recorder rec = new Recorder();
        rec.failing.add("rollback");
        Jdbc j = new Jdbc(rec.dataSource());
        AssertionError fatal = new AssertionError("fatal");
        AssertionError thrown = assertThrows(AssertionError.class, () -> j.inTransaction(() -> {
            throw fatal;
        }));
        assertSame(fatal, thrown);
        assertEquals("gagal rollback", thrown.getSuppressed()[0].getMessage());
        assertEquals(List.of("rollback", "close"), rec.calls);
    }

    @Test
    void failedCommitAttemptsRollbackAndKeepsTheOriginalSqlError() {
        Recorder rec = new Recorder();
        rec.failing.add("commit");
        Jdbc j = new Jdbc(rec.dataSource());
        DomainException e = assertThrows(DomainException.class, () -> j.inTransaction(() -> "x"));
        assertEquals("Terjadi kesalahan pada basis data.", e.getMessage());
        assertEquals("gagal commit", e.getCause().getMessage());
        assertEquals(0, e.getCause().getSuppressed().length);
        assertEquals(List.of("commit", "rollback", "close"), rec.calls);
    }

    @Test
    void failedCommitFollowedByFailedRollbackKeepsBothErrors() {
        Recorder rec = new Recorder();
        rec.failing.add("commit");
        rec.failing.add("rollback");
        Jdbc j = new Jdbc(rec.dataSource());
        DomainException e = assertThrows(DomainException.class, () -> j.inTransaction(() -> "x"));
        assertEquals("gagal commit", e.getCause().getMessage());
        assertEquals(1, e.getCause().getSuppressed().length);
        assertEquals("gagal rollback", e.getCause().getSuppressed()[0].getMessage());
        assertEquals(List.of("commit", "rollback", "close"), rec.calls);
    }

    @Test
    void threadLocalIsClearedAfterEveryKindOfFailure() {
        Recorder rec = new Recorder();
        Jdbc j = new Jdbc(rec.dataSource());
        assertThrows(IllegalStateException.class, () -> j.inTransaction(() -> {
            throw new IllegalStateException("a");
        }));
        assertThrows(AssertionError.class, () -> j.inTransaction(() -> {
            throw new AssertionError("b");
        }));
        rec.failing.add("commit");
        assertThrows(DomainException.class, () -> j.inTransaction(() -> "c"));
        rec.failing.clear();
        // Kalau ThreadLocal masih tersisa, blok ini hanya "ikut" transaksi lama dan tidak membuka koneksi baru.
        int before = rec.opened;
        assertEquals("ok", j.inTransaction(() -> "ok"));
        assertEquals(before + 1, rec.opened);
        assertEquals(4, rec.calls.stream().filter("close"::equals).count(), "tiap koneksi dilepas");
    }

    @Test
    void nestedBlockJoinsTheRunningTransactionAndCommitsOnce() {
        Recorder rec = new Recorder();
        Jdbc j = new Jdbc(rec.dataSource());
        assertEquals("dalam", j.inTransaction(() -> j.inTransaction(() -> "dalam")));
        assertEquals(1, rec.opened);
        assertEquals(List.of("commit", "close"), rec.calls);
    }

    @Test
    void failureInsideNestedBlockRollsBackTheWholeOuterTransaction() {
        Recorder rec = new Recorder();
        Jdbc j = new Jdbc(rec.dataSource());
        assertThrows(IllegalStateException.class, () -> j.inTransaction(() -> j.inTransaction(() -> {
            throw new IllegalStateException("dalam gagal");
        })));
        assertEquals(1, rec.opened);
        assertEquals(List.of("rollback", "close"), rec.calls);
    }
}
