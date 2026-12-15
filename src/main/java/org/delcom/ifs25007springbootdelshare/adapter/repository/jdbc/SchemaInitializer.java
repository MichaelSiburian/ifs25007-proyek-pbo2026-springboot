package org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc;

import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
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
 */
public class SchemaInitializer {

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

    public void initialize() {
        FluentConfiguration config = Flyway.configure()
                .locations("classpath:db/migration")
                .baselineOnMigrate(true)
                .baselineVersion("1");
        if (migrateUser.isBlank()) {
            config.dataSource(dataSource);
        } else if (migrateUrl.isBlank()) {
            throw new DomainException("DB_MIGRATE_URL wajib diisi bila DB_MIGRATE_USER diisi.");
        } else {
            config.dataSource(migrateUrl, migrateUser, migratePassword);
        }
        try {
            config.load().migrate();
        } catch (FlywayException e) {
            throw new DomainException("Migrasi database gagal: " + e.getMessage(), e);
        }
    }
}
