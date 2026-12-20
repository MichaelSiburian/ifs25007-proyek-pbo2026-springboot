package org.delcom.ifs25007springbootdelshare.adapter.postgres;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.delcom.ifs25007springbootdelshare.adapter.Repos;
import org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc.Jdbc;
import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.usecase.ContributionUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.Fx;
import org.delcom.ifs25007springbootdelshare.usecase.LoanUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.LoanUseCase.BorrowCommand;
import org.delcom.ifs25007springbootdelshare.usecase.Notifier;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.postgresql.ds.PGSimpleDataSource;

/**
 * Uji konkurensi pada PostgreSQL sungguhan (migrasi V1-V6, kunci baris, dan partial unique index).
 *
 * <p>OPT-IN: dilewati bila TEST_PG_URL kosong. Isi TEST_PG_URL (jdbc:postgresql://host/namadb?sslmode=require),
 * TEST_PG_USER, TEST_PG_PASSWORD dengan akun yang boleh CREATE DATABASE pada Neon {@code delshare-dev}.
 *
 * <p>Isolasi: uji membuat DATABASE sementara (pgtest_xxx) yang benar-benar baru, menjalankan seluruh migrasi di
 * dalamnya, lalu membuangnya (DROP DATABASE). Sebelum migrasi apa pun dijalankan, uji memastikan koneksinya memang
 * berada di database sementara itu. Database asli (neondb) hanya dipakai untuk perintah CREATE/DROP DATABASE.
 */
class PostgresLoanConcurrencyTest {

    private static final String URL = System.getenv().getOrDefault("TEST_PG_URL", "");
    private static final Pattern URL_PATTERN = Pattern.compile("^(jdbc:postgresql://[^/]+/)([^?]+)(\\?.*)?$");
    private static String dbName;
    private static PGSimpleDataSource admin;
    private static PGSimpleDataSource ds;

    private static final Fx fx = new Fx();
    private static Repos r;
    private static LoanUseCase uc;
    private static User owner;
    private static int n;

    @BeforeAll
    static void setUp() throws Exception {
        assumeTrue(!URL.isBlank(), "TEST_PG_URL kosong: uji PostgreSQL dilewati");
        assertFalse(URL.contains("-pooler"), "Pakai host langsung Neon (tanpa -pooler)");
        Matcher m = URL_PATTERN.matcher(URL);
        assertTrue(m.matches(), "TEST_PG_URL harus berbentuk jdbc:postgresql://host/namadb?sslmode=require");
        String name = "pgtest_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        admin = source(URL);
        try (Connection c = admin.getConnection(); Statement st = c.createStatement()) {
            st.execute("create database " + name);
        }
        dbName = name;
        ds = source(m.group(1) + name + (m.group(3) == null ? "" : m.group(3)));
        // Pengaman: pastikan benar-benar berada di database sementara SEBELUM migrasi apa pun dijalankan.
        try (Connection c = ds.getConnection(); Statement st = c.createStatement();
                java.sql.ResultSet rs = st.executeQuery("select current_database()")) {
            assertTrue(rs.next());
            assertEquals(name, rs.getString(1), "koneksi uji bukan ke database sementara");
        }
        r = Repos.jdbc(ds); // menjalankan Flyway V1-V6 di database sementara
        ContributionUseCase contributions = new ContributionUseCase(r.logs(), r.users(), lines -> new byte[0], fx.clock);
        uc = new LoanUseCase(r.loans(), r.items(), r.users(), r.ratings(), contributions,
                new Notifier(r.notifications(), fx.clock), fx.clock);
        owner = user("pemilik");
    }

    @AfterAll
    static void tearDown() throws Exception {
        if (admin != null && dbName != null) {
            try (Connection c = admin.getConnection(); Statement st = c.createStatement()) {
                st.execute("drop database if exists " + dbName + " with (force)");
            }
        }
    }

    private static PGSimpleDataSource source(String url) {
        PGSimpleDataSource s = new PGSimpleDataSource();
        s.setUrl(url);
        s.setUser(System.getenv().getOrDefault("TEST_PG_USER", ""));
        s.setPassword(System.getenv().getOrDefault("TEST_PG_PASSWORD", ""));
        return s;
    }

    private static User user(String name) {
        LocalDateTime now = LocalDateTime.now(fx.clock);
        return r.users().save(new User(null, name + ++n, name, name, "11S25" + String.format("%03d", n),
                "S1 Informatika", "2025", "081200000000", name + n + "@del.ac.id", "h", Role.USER, null, false, now,
                now));
    }

    private static Item item(String name) {
        LocalDateTime now = LocalDateTime.now(fx.clock);
        return r.items().save(new Item(null, owner.id(), name, Category.ELEKTRONIK, ItemStatus.TERSEDIA,
                ShareMethod.DIPINJAMKAN, 4.5, 7, "d", "x", null, List.of(), false, null, null, null, now, now));
    }

    private static BorrowCommand cmd(Item item) {
        LocalDate today = LocalDate.now(fx.clock);
        return new BorrowCommand(item.id(), "Nama Lengkap", "11S25021", "S1", "2025", "0812-0000-0001", today,
                today.plusDays(2));
    }

    /** Menjalankan semua tugas serentak; mengembalikan {berhasil, ditolak domain}. */
    private static int[] race(List<java.util.concurrent.Callable<Object>> tasks) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(tasks.size());
        try {
            CyclicBarrier start = new CyclicBarrier(tasks.size());
            List<Future<Object>> results = new ArrayList<>();
            for (var task : tasks) {
                results.add(pool.submit(() -> {
                    start.await(10, TimeUnit.SECONDS);
                    return task.call();
                }));
            }
            int ok = 0;
            int refused = 0;
            for (Future<Object> f : results) {
                try {
                    f.get(60, TimeUnit.SECONDS);
                    ok++;
                } catch (java.util.concurrent.ExecutionException e) {
                    assertInstanceOf(DomainException.class, e.getCause(), String.valueOf(e.getCause()));
                    refused++;
                }
            }
            return new int[] {ok, refused};
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void migrationsV1ToV6RanAndBothPartialIndexesExist() {
        Jdbc j = new Jdbc(ds);
        assertEquals(6, j.queryOne("select count(*) from flyway_schema_history where success = true and type = 'SQL'",
                rs -> rs.getInt(1)).orElseThrow());
        for (String index : List.of("uq_loans_active_per_borrower_item", "uq_loans_one_approved_or_borrowed_per_item")) {
            String def = j.queryOne("select indexdef from pg_indexes where schemaname = 'public' and indexname = ?",
                    rs -> rs.getString(1), index).orElseThrow();
            assertTrue(def.contains("UNIQUE") && def.contains("WHERE"), def);
        }
    }

    @Test
    void sameBorrowerRequestingTheSameItemConcurrentlySucceedsOnlyOnce() throws Exception {
        User a = user("peminjam");
        Item item = item("Kipas");
        List<java.util.concurrent.Callable<Object>> tasks = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            tasks.add(() -> uc.request(a.id(), cmd(item)));
        }
        int[] outcome = race(tasks);
        assertArrayEquals(new int[] {1, 7}, outcome);
        assertEquals(1, r.loans().findByItemId(item.id()).size());
    }

    @Test
    void onlyOneOfTwoConcurrentApprovalsWins() throws Exception {
        User a = user("a");
        User b = user("b");
        for (int round = 0; round < 5; round++) {
            Item item = item("Barang " + round);
            Loan l1 = uc.request(a.id(), cmd(item));
            Loan l2 = uc.request(b.id(), cmd(item));
            int[] outcome = race(List.of(() -> uc.decide(owner.id(), l1.id(), true),
                    () -> uc.decide(owner.id(), l2.id(), true)));
            assertArrayEquals(new int[] {1, 1}, outcome, "putaran " + round);
            assertEquals(1, r.loans().findByItemId(item.id()).stream()
                    .filter(l -> l.status() == LoanStatus.DISETUJUI).count());
        }
    }

    @Test
    void databaseRejectsViolationsEvenWhenTheApplicationChecksAreBypassed() {
        User a = user("langsung-a");
        User b = user("langsung-b");
        User c = user("langsung-c"); // belum punya pinjaman: hanya aturan "satu barang satu pinjaman" yang terlanggar
        Item item = item("Proyektor");
        Jdbc j = new Jdbc(ds);
        String insert = "insert into loans (item_id, borrower_id, owner_id, request_date, status, created_at)"
                + " values (?, ?, ?, current_date, ?, now())";
        j.update(insert, item.id(), a.id(), owner.id(), "MENUNGGU_PERSETUJUAN");
        assertEquals("Kamu sudah mengajukan barang ini.", assertThrows(DomainException.class,
                () -> j.update(insert, item.id(), a.id(), owner.id(), "DISETUJUI")).getMessage());

        j.update(insert, item.id(), b.id(), owner.id(), "DISETUJUI");
        assertEquals("Barang ini sudah disetujui atau sedang dipinjam peminjam lain.", assertThrows(
                DomainException.class, () -> j.update(insert, item.id(), c.id(), owner.id(), "SEDANG_DIPINJAM"))
                .getMessage());
    }

    @Test
    void itemCanBeRequestedAgainAfterCancellation() {
        User a = user("ulang");
        Item item = item("Setrika");
        Loan first = uc.request(a.id(), cmd(item));
        uc.cancel(a.id(), first.id());
        Loan second = uc.request(a.id(), cmd(item));
        assertNotEquals(first.id(), second.id());
        uc.decide(owner.id(), second.id(), true);
        uc.cancel(a.id(), second.id());
        User b = user("lain");
        Loan third = uc.request(b.id(), cmd(item));
        assertEquals(LoanStatus.DISETUJUI, uc.decide(owner.id(), third.id(), true).status());
    }
}
