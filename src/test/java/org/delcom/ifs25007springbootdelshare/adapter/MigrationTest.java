package org.delcom.ifs25007springbootdelshare.adapter;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.Optional;
import org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc.Jdbc;
import org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc.SchemaInitializer;
import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;

/** Migrasi Flyway: skema awal, indeks/constraint V2, baseline database lama, dan akun migrasi terpisah. */
class MigrationTest {

    private static JdbcDataSource freshDb() {
        JdbcDataSource ds = Repos.dataSource();
        ds.setUser("sa");
        ds.setPassword("");
        return ds;
    }

    private static int insertUser(Jdbc j, String username, String nim) {
        return j.insert("insert into users (username, name, full_name, nim, email, password_hash, role, created_at)"
                + " values (?, ?, ?, ?, ?, ?, ?, ?)", username, "n", "f", nim, username + "@del.ac.id", "h", "USER",
                LocalDateTime.now());
    }

    @Test
    void migrationsBuildSchemaAndEnforceUniqueNim() {
        JdbcDataSource ds = freshDb();
        new SchemaInitializer(ds).initialize();
        Jdbc j = new Jdbc(ds);

        assertEquals(Optional.of(4), j.queryOne(
                "select count(*) from flyway_schema_history where type = 'SQL' and success = true", rs -> rs.getInt(1)));
        insertUser(j, "a", "11S25007");
        assertThrows(DomainException.class, () -> insertUser(j, "b", "11S25007"));
        assertTrue(insertUser(j, "c", "11S25008") > 0);
        // V4: kolom kode QR pinjaman ada dan tiap kode harus unik
        assertEquals(Optional.of(0), j.queryOne("select count(*) from loans where pickup_code is not null or return_code is not null",
                rs -> rs.getInt(1)));
    }

    @Test
    void existingDatabaseWithoutHistoryIsBaselinedAtV1() {
        JdbcDataSource ds = freshDb();
        SchemaInitializer init = new SchemaInitializer(ds);
        init.initialize();
        Jdbc j = new Jdbc(ds);
        insertUser(j, "lama", "11S25001");
        // Meniru database lama: tabel dan data sudah ada, tetapi belum ada riwayat Flyway.
        // V3 belum ada di database lama sungguhan, jadi tabelnya dibuang juga agar V3 bisa dijalankan lagi.
        j.execute("drop table file_blobs");
        j.execute("drop table flyway_schema_history");

        init.initialize();

        assertEquals(Optional.of("BASELINE"), j.queryOne(
                "select type from flyway_schema_history where version = '1'", rs -> rs.getString(1)));
        assertEquals(Optional.of(1), j.queryOne("select count(*) from users", rs -> rs.getInt(1)));
        assertEquals(Optional.of(0), j.queryOne("select count(*) from file_blobs", rs -> rs.getInt(1)));
    }

    @Test
    void separateMigrationAccountIsUsedWhenConfigured() {
        JdbcDataSource ds = freshDb();
        new SchemaInitializer(ds, ds.getURL(), "sa", "").initialize();
        assertEquals(Optional.of(0), new Jdbc(ds).queryOne("select count(*) from users", rs -> rs.getInt(1)));
    }

    @Test
    void migrationUserRequiresMigrationUrl() {
        DomainException e = assertThrows(DomainException.class,
                () -> new SchemaInitializer(freshDb(), "", "migrator", "x").initialize());
        assertEquals("DB_MIGRATE_URL wajib diisi bila DB_MIGRATE_USER diisi.", e.getMessage());
    }
}
