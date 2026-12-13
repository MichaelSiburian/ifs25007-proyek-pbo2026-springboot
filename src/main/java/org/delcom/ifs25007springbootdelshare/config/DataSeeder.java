package org.delcom.ifs25007springbootdelshare.config;

import org.delcom.ifs25007springbootdelshare.usecase.SeedUseCase;
import java.util.logging.Logger;

/** Mengisi data awal saat aplikasi start: admin dari ROOT_* dan (opsional) data contoh. */
public class DataSeeder {

    private static final Logger LOG = Logger.getLogger(DataSeeder.class.getName());

    private final SeedUseCase seed;
    private final String rootUsername;
    private final String rootPassword;
    private final String rootName;
    private final String rootEmail;
    private final boolean demo;
    private final String demoPassword;

    public DataSeeder(SeedUseCase seed, String rootUsername, String rootPassword, String rootName, String rootEmail,
            boolean demo, String demoPassword) {
        this.seed = seed;
        this.rootUsername = rootUsername;
        this.rootPassword = rootPassword;
        this.rootName = rootName;
        this.rootEmail = rootEmail;
        this.demo = demo;
        this.demoPassword = demoPassword;
    }

    public void run() {
        if (rootPassword == null || rootPassword.isBlank()) {
            LOG.warning("ROOT_PASSWORD kosong: akun admin tidak dibuat.");
        } else if (seed.seedAdmin(rootUsername, rootPassword, rootName, rootEmail)) {
            LOG.info("Akun admin dibuat: " + rootUsername);
        }
        if (demo) {
            if (demoPassword == null || demoPassword.length() < 8) {
                LOG.warning("APP_DEMO aktif tetapi DEMO_PASSWORD kurang dari 8 karakter: data contoh dilewati.");
            } else if (seed.seedDemo(demoPassword)) {
                LOG.info("Data contoh DelShare dibuat.");
            }
        }
    }
}
