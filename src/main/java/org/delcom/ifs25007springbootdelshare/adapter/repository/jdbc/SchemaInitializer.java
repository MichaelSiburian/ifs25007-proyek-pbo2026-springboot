package org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc;

import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.FlywayException;
import org.flywaydb.core.api.configuration.FluentConfiguration;

/**
 * Menjalankan migrasi skema Flyway (src/main/resources/db/migration) setiap aplikasi start.
 *
 * <p>Database lama yang sudah berisi tabel tetapi belum punya riwayat Flyway ditandai sebagai V1 (baseline),
 * sehingga datanya tidak disentuh dan hanya migrasi berikutnya yang dijalankan. Bila akun migrasi terpisah
 * diberikan, Flyway memakainya; kalau tidak, memakai DataSource aplikasi.
 *
 * <p>Migrasi umum ada di {@value #COMMON_LOCATION}. Migrasi yang memakai fitur khusus PostgreSQL (mis. indeks parsial,
 * yang tidak didukung H2 pada tes) ada di {@value #POSTGRES_LOCATION} dan hanya dijalankan pada PostgreSQL. Nomor
 * versi di kedua lokasi berbagi satu urutan dan tidak boleh sama.
 */
public class SchemaInitializer {

    static final String COMMON_LOCATION = "classpath:db/migration";
    static final String POSTGRES_LOCATION = "classpath:db/migration-postgresql";

    private final DataSource dataSource;
    private final String migrateUrl;
    private final String migrateUser;
    private final String migratePassword;

    public SchemaInitializer(DataSource dataSource) {
        this(dataSource, "", "", "");
    }

    public SchemaInitializer(DataSource dataSource, String migrateUrl, String migrateUser, String migratePassword) {
        this.dataSource = dataSource;
        this.migrateUrl = migrateUrl;
        this.migrateUser = migrateUser;
        this.migratePassword = migratePassword;
    }

    /** Lokasi migrasi yang dipakai: yang umum selalu, yang khusus PostgreSQL hanya bila databasenya PostgreSQL. */
    static List<String> locations(boolean postgres) {
        List<String> out = new ArrayList<>(List.of(COMMON_LOCATION));
        if (postgres) {
            out.add(POSTGRES_LOCATION);
        }
        return out;
    }

    /** Koneksi migrasi PostgreSQL harus menyebut sslmode secara eksplisit (aman bawaan: require atau lebih ketat). */
    static void requireExplicitSslMode(String url) {
        if (url.startsWith("jdbc:postgresql:") && !url.contains("sslmode=")) {
            throw new DomainException("DB_MIGRATE_URL untuk PostgreSQL wajib memuat sslmode=, mis. sslmode=require.");
        }
    }

    private boolean isPostgres() {
        if (!migrateUser.isBlank()) {
            return migrateUrl.startsWith("jdbc:postgresql:");
        }
        try (Connection c = dataSource.getConnection()) {
            return "PostgreSQL".equals(c.getMetaData().getDatabaseProductName());
        } catch (SQLException e) {
            throw new DomainException("Migrasi database gagal: " + e.getMessage(), e);
        }
    }

    public void initialize() {
        FluentConfiguration config = Flyway.configure()
                .baselineOnMigrate(true)
                .baselineVersion("1");
        if (migrateUser.isBlank()) {
            config.dataSource(dataSource);
        } else if (migrateUrl.isBlank()) {
            throw new DomainException("DB_MIGRATE_URL wajib diisi bila DB_MIGRATE_USER diisi.");
        } else {
            requireExplicitSslMode(migrateUrl);
            config.dataSource(migrateUrl, migrateUser, migratePassword);
        }
        config.locations(locations(isPostgres()).toArray(new String[0]));
        try {
            config.load().migrate();
        } catch (FlywayException e) {
            throw new DomainException("Migrasi database gagal: " + e.getMessage(), e);
        }
    }
}
