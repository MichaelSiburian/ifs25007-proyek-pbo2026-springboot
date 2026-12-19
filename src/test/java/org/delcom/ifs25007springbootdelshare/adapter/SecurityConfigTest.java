package org.delcom.ifs25007springbootdelshare.adapter;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.servlet.http.Cookie;
import java.util.ArrayList;
import java.util.List;
import org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc.Jdbc;
import org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc.SchemaInitializer;
import org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc.SchemaInitializerAccess;
import org.delcom.ifs25007springbootdelshare.adapter.security.RememberCookie;
import org.delcom.ifs25007springbootdelshare.adapter.security.SecretPolicy;
import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;

/** W0 (APP_SECRET, cookie, sslmode migrasi) dan W2 (pemetaan galat unique 23505). */
class SecurityConfigTest {

    // ---------- APP_SECRET ----------
    @Test
    void blankSecretGetsRandomKeyWithWarning() {
        List<String> warnings = new ArrayList<>();
        String a = SecretPolicy.resolve("  ", warnings::add);
        String b = SecretPolicy.resolve(null, warnings::add);
        assertEquals(2, warnings.size());
        assertTrue(warnings.get(0).contains("APP_SECRET kosong"));
        assertTrue(a.length() >= SecretPolicy.MIN_LENGTH);
        assertNotEquals(a, b);
    }

    @Test
    void shortSecretIsRejectedWithoutEchoingIt() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> SecretPolicy.resolve("pendek-sekali", m -> fail("tidak boleh ada peringatan")));
        assertFalse(e.getMessage().contains("pendek-sekali"));
        assertTrue(e.getMessage().contains("minimal 32"));
    }

    @Test
    void longEnoughSecretIsUsedAsIs() {
        String secret = "x".repeat(SecretPolicy.MIN_LENGTH);
        assertEquals(secret, SecretPolicy.resolve(secret, m -> fail("tidak boleh ada peringatan")));
    }

    // ---------- cookie delshare_token ----------
    @Test
    void rememberCookieIsHttpOnlyLaxAndSecureByConfigOrRequest() {
        Cookie byConfig = RememberCookie.build("delshare_token", "v", 60, true, false);
        assertTrue(byConfig.isHttpOnly());
        assertTrue(byConfig.getSecure());
        assertEquals("/", byConfig.getPath());
        assertEquals(60, byConfig.getMaxAge());
        assertEquals("Lax", byConfig.getAttribute("SameSite"));

        assertTrue(RememberCookie.build("c", "v", 1, false, true).getSecure());
        assertFalse(RememberCookie.build("c", "v", 1, false, false).getSecure());
    }

    // ---------- DB_MIGRATE_URL wajib memuat sslmode ----------
    @Test
    void postgresMigrationUrlMustStateSslMode() {
        DomainException e = assertThrows(DomainException.class,
                () -> new SchemaInitializer(new JdbcDataSource(), "jdbc:postgresql://host/db", "m", "p").initialize());
        assertTrue(e.getMessage().contains("sslmode="));
    }

    @Test
    void postgresMigrationUrlWithSslModeIsAttemptedAndFailureIsReported() {
        // sslmode ada, jadi lolos pemeriksaan dan Flyway mencoba tersambung (ke port tertutup) lalu gagal.
        DomainException e = assertThrows(DomainException.class, () -> new SchemaInitializer(new JdbcDataSource(),
                "jdbc:postgresql://127.0.0.1:1/x?sslmode=disable&connectTimeout=2", "m", "p").initialize());
        // Yang dijamin: kegagalan koneksi dilaporkan sebagai DomainException dengan alasan aslinya (host yang ditolak).
        assertTrue(e.getMessage().contains("127.0.0.1:1"), "pesan sebenarnya: " + e.getMessage());
    }

    @Test
    void explicitSslModeIsAcceptedAndNonPostgresUrlsAreNotChecked() {
        SchemaInitializerAccess.requireExplicitSslMode("jdbc:postgresql://host/db?sslmode=require");
        SchemaInitializerAccess.requireExplicitSslMode("jdbc:h2:mem:x");
    }

    @Test
    void postgresOnlyLocationIsAddedOnlyForPostgres() {
        assertEquals(List.of("classpath:db/migration"), SchemaInitializerAccess.locations(false));
        assertEquals(List.of("classpath:db/migration", "classpath:db/migration-postgresql"),
                SchemaInitializerAccess.locations(true));
    }

    // ---------- 23505 ----------
    @Test
    void uniqueViolationsGetFriendlyMessagesByConstraintName() {
        JdbcDataSource ds = Repos.dataSource();
        Jdbc j = new Jdbc(ds);
        j.execute("create table uji (a int, b int)");
        j.execute("create unique index uq_loans_active_per_borrower_item on uji (a, b)");
        j.update("insert into uji values (1, 1)");
        assertEquals("Kamu sudah mengajukan barang ini.",
                assertThrows(DomainException.class, () -> j.update("insert into uji values (1, 1)")).getMessage());

        j.execute("create table uji2 (a int)");
        j.execute("create unique index uq_loans_one_approved_or_borrowed_per_item on uji2 (a)");
        j.update("insert into uji2 values (1)");
        assertEquals("Barang ini sudah disetujui atau sedang dipinjam peminjam lain.",
                assertThrows(DomainException.class, () -> j.update("insert into uji2 values (1)")).getMessage());

        j.execute("create table uji3 (a int primary key)");
        j.update("insert into uji3 values (1)");
        assertEquals("Data yang sama sudah tersimpan.",
                assertThrows(DomainException.class, () -> j.update("insert into uji3 values (1)")).getMessage());
    }

    @Test
    void uniqueViolationInsideTransactionRollsEverythingBack() {
        Jdbc j = new Jdbc(Repos.dataSource());
        j.execute("create table uji (a int primary key, b int)");
        j.update("insert into uji values (1, 0)");
        assertThrows(DomainException.class, () -> j.inTransaction(() -> {
            j.update("insert into uji values (2, 0)");
            return j.update("insert into uji values (1, 0)");
        }));
        assertEquals(1, j.query("select a from uji", rs -> rs.getInt(1)).size());
    }

    @Test
    void messageWithoutSqlStateStaysGeneric() {
        assertEquals("Terjadi kesalahan pada basis data.", SchemaInitializerAccess.translate(new java.sql.SQLException("x")).getMessage());
    }
}
