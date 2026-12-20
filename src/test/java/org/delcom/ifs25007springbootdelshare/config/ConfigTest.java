package org.delcom.ifs25007springbootdelshare.config;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25007springbootdelshare.DotEnv;
import org.delcom.ifs25007springbootdelshare.adapter.Repos;
import org.delcom.ifs25007springbootdelshare.adapter.ai.FallbackNeedAiService;
import org.delcom.ifs25007springbootdelshare.adapter.ai.FakeAiProvider;
import org.delcom.ifs25007springbootdelshare.adapter.ai.GuardedAiProvider;
import org.delcom.ifs25007springbootdelshare.adapter.ai.InMemoryNeedAiService;
import org.delcom.ifs25007springbootdelshare.adapter.ai.UnavailableAiProvider;
import org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc.Jdbc;
import org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc.SchemaInitializer;
import org.delcom.ifs25007springbootdelshare.domain.port.IAiProvider;
import org.delcom.ifs25007springbootdelshare.domain.port.INeedAiService;
import org.delcom.ifs25007springbootdelshare.domain.repository.IAiAuditRepository;
import org.delcom.ifs25007springbootdelshare.usecase.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigTest {

    private final AppConfig cfg = new AppConfig();

    @Test
    void appConfigAssemblesWorkingBeans(@TempDir Path dir) throws Exception {
        DataSource ds = Repos.dataSource();
        Clock clock = cfg.clock();
        var jdbc = cfg.jdbc(ds);
        var schema = cfg.schemaInitializer(ds, "", "", "");
        schema.initialize();
        var users = cfg.userRepository(jdbc, schema);
        var items = cfg.itemRepository(jdbc, schema);
        var loans = cfg.loanRepository(jdbc, schema);
        var checks = cfg.conditionRepository(jdbc, schema);
        var ratings = cfg.ratingRepository(jdbc, schema);
        var reactions = cfg.reactionRepository(jdbc, schema);
        var notifications = cfg.notificationRepository(jdbc, schema);
        var chats = cfg.chatRepository(jdbc, schema);
        var reports = cfg.reportRepository(jdbc, schema);
        var logs = cfg.contributionRepository(jdbc, schema);
        var aiRepo = cfg.aiSearchRepository(jdbc, schema);
        var hasher = cfg.passwordHasher();
        var storage = cfg.fileStorage(jdbc, schema, clock);
        var pdf = cfg.pdfWriter();
        assertNotNull(cfg.qrCodeGenerator());
        var notifier = cfg.notifier(notifications, clock);
        var auth = cfg.authUseCase(users, hasher, notifier, clock);
        assertNotNull(auth);
        cfg.legacyUploadImporter(storage, "").run(null);
        Path legacy = Files.createDirectories(dir.resolve("legacy"));
        Files.writeString(legacy.resolve("lama.png"), "x");
        cfg.legacyUploadImporter(storage, legacy.toString()).run(null);
        assertTrue(storage.read("lama.png").isPresent());
        assertNotNull(cfg.profileUseCase(users, items, loans, ratings, hasher, storage));
        assertNotNull(cfg.itemUseCase(items, users, ratings, reactions, storage, notifier, clock));
        assertNotNull(cfg.moderationUseCase(items, loans, users, chats, notifier, clock));
        var contributions = cfg.contributionUseCase(logs, users, pdf, clock);
        assertNotNull(cfg.loanUseCase(loans, items, users, ratings, contributions, notifier, clock));
        assertNotNull(cfg.conditionUseCase(checks, loans, storage, clock));
        assertNotNull(cfg.notificationUseCase(notifications));
        var reminders = cfg.reminderUseCase(loans, items, users, notifier, clock);
        assertNotNull(cfg.chatUseCase(chats, users, items, loans, storage, clock));
        assertNotNull(cfg.reportUseCase(reports, users, items, loans, checks, storage, notifier, clock));
        assertNotNull(cfg.aiSearchUseCase(cfg.needAiService(new UnavailableAiProvider(), "", "", "m"), items, ratings, aiRepo, clock));
        assertNotNull(cfg.adminUseCase(users, items, loans, reports, hasher));
        assertNotNull(cfg.presenceUseCase(users, clock));
        var seed = cfg.seedUseCase(users, items, loans, chats, hasher, notifier, clock);
        cfg.dataSeeder(seed, "admin", "rahasia-admin", "Admin", "admin@del.ac.id", true, "demo-password-1").run();
        assertTrue(users.existsByUsername("admin"));
        assertTrue(users.existsByUsername("michael"));
        assertEquals(0, cfg.reminderJob(reminders).run());
        assertNotNull(cfg.tokenSigner("", clock).issue(1, java.time.Duration.ofHours(1)));
        assertNotNull(cfg.tokenSigner("rahasia-uji-yang-panjangnya-lebih-dari-32", clock));
        assertThrows(IllegalStateException.class, () -> cfg.tokenSigner("secret", clock));
        assertEquals("Asia/Jakarta", clock.getZone().getId());
    }

    @Test
    void aiServiceChoosesImplementationFromConfig() {
        IAiProvider none = new UnavailableAiProvider();
        assertInstanceOf(InMemoryNeedAiService.class, cfg.needAiService(none, "", "", "m"));
        assertInstanceOf(InMemoryNeedAiService.class, cfg.needAiService(none, "http://x", "", "m"));
        assertInstanceOf(InMemoryNeedAiService.class, cfg.needAiService(none, "", "key", "m"));
        assertInstanceOf(FallbackNeedAiService.class, cfg.needAiService(none, "http://x/v1", "key", "m"));
        assertInstanceOf(FallbackNeedAiService.class, cfg.needAiService(new FakeAiProvider(), "", "", "m"));
    }

    @Test
    void aiProviderChoiceFollowsConfig() {
        var audit = cfg.aiAuditRepository(new Jdbc(Repos.dataSource()), null);
        var limiter = cfg.aiRateLimiter(5, 10, cfg.clock());
        assertInstanceOf(UnavailableAiProvider.class, cfg.aiProvider(audit, limiter, cfg.clock(), "", "", "m", 5, 1));
        assertInstanceOf(UnavailableAiProvider.class, cfg.aiProvider(audit, limiter, cfg.clock(), "gemini", " ", "m", 5, 1));
        IAiProvider gemini = cfg.aiProvider(audit, limiter, cfg.clock(), " GEMINI ", "kunci-uji", "model-uji", 5, 1);
        assertInstanceOf(GuardedAiProvider.class, gemini);
        assertTrue(gemini.configured());
        assertEquals("gemini", gemini.name());
        assertEquals("fake", cfg.aiProvider(audit, limiter, cfg.clock(), "fake", "", "m", 5, 1).name());
        var e = assertThrows(IllegalStateException.class, () -> cfg.aiProvider(audit, limiter, cfg.clock(), "lain", "", "m", 5, 1));
        assertEquals("AI_PROVIDER tidak dikenal. Gunakan gemini atau fake.", e.getMessage());
    }

    @Test
    void providerBackedAiSearchWritesAuditAndRetentionJobPrunes() {
        DataSource ds = Repos.dataSource();
        new SchemaInitializer(ds).initialize();
        Jdbc jdbc = new Jdbc(ds);
        var audit = cfg.aiAuditRepository(jdbc, null);
        IAiProvider provider = cfg.aiProvider(audit, cfg.aiRateLimiter(5, 10, cfg.clock()), cfg.clock(), "fake", "", "m", 5, 1);
        var service = cfg.needAiService(provider, "", "", "m");
        var out = service.suggest(new INeedAiService.NeedQuery("S1", "2025", java.util.List.of("AOK"), "", "x", 3));
        assertEquals("kalkulator", out.get(0).name());
        assertEquals(1, jdbc.queryOne("select count(*) from ai_audit_log where status = 'OK' and user_id = 3 and provider = 'fake'",
                rs -> rs.getInt(1)).orElseThrow());
        audit.record(new IAiAuditRepository.AiAuditEntry(3, "p", "fake", "OK", 0, 0, 1,
                java.time.LocalDateTime.now(cfg.clock()).minusDays(120)));
        assertEquals(1, cfg.aiAuditRetentionJob(audit, cfg.clock(), 90).run());
        assertEquals(1, jdbc.queryOne("select count(*) from ai_audit_log", rs -> rs.getInt(1)).orElseThrow());
        assertEquals(1, cfg.aiAuditRetentionJob(audit, cfg.clock(), 0).run());
    }

    @Test
    void dataSeederBranches() {
        Fx fx = new Fx();
        new DataSeeder(fx.seed, "root", "", "Root", "r@x.id", false, "").run();
        assertFalse(fx.users.existsByUsername("root"));
        new DataSeeder(fx.seed, "root", null, "Root", "r@x.id", false, "").run();
        new DataSeeder(fx.seed, "root", "rahasia-root", "Root", "r@x.id", false, "").run();
        assertTrue(fx.users.existsByUsername("root"));
        new DataSeeder(fx.seed, "root", "rahasia-root", "Root", "r@x.id", true, "pendek").run();
        new DataSeeder(fx.seed, "root", "rahasia-root", "Root", "r@x.id", true, null).run();
        int before = fx.users.findAll().size();
        assertEquals(before, fx.users.findAll().size());
        fx.items.findAll().forEach(i -> fx.items.deleteById(i.id()));
        new DataSeeder(fx.seed, "root", "rahasia-root", "Root", "r@x.id", true, "demo-password-1").run();
        assertTrue(fx.items.findAll().size() > 0);
        new DataSeeder(fx.seed, "root", "rahasia-root", "Root", "r@x.id", true, "demo-password-1").run();
    }

    @Test
    void dotEnvLoadsKeysWithoutOverridingExistingOnes(@TempDir Path dir) throws Exception {
        Path env = dir.resolve(".env");
        Files.writeString(env, "# komentar\n\nDOTENV_A=satu\nDOTENV_B = \"dua spasi\"\nDOTENV_C='tiga'\nDOTENV_D=\nbaris-tanpa-sama\n=tanpa-kunci\nDOTENV_E=\"\n"
                + "DOTENV_PRESET=dari-file\nPATH=ditimpa\n");
        System.setProperty("DOTENV_PRESET", "sudah-ada");
        try {
            assertEquals(0, DotEnv.load(dir.resolve("tidak-ada")));
            assertEquals(5, DotEnv.load(env));
            assertEquals("satu", System.getProperty("DOTENV_A"));
            assertEquals("dua spasi", System.getProperty("DOTENV_B"));
            assertEquals("tiga", System.getProperty("DOTENV_C"));
            assertEquals("", System.getProperty("DOTENV_D"));
            assertEquals("\"", System.getProperty("DOTENV_E"));
            assertEquals("sudah-ada", System.getProperty("DOTENV_PRESET"));
            assertNotEquals("ditimpa", System.getenv("PATH"));
        } finally {
            for (String k : new String[] {"DOTENV_A", "DOTENV_B", "DOTENV_C", "DOTENV_D", "DOTENV_E", "DOTENV_PRESET"}) {
                System.clearProperty(k);
            }
        }
    }


    @Test
    void dotEnvReadFailureAndQuoteVariants(@TempDir Path dir) throws Exception {
        Path bad = dir.resolve("bad.env");
        Files.write(bad, new byte[] {(byte) 0xC3, 0x28, '\n'});
        assertThrows(IllegalStateException.class, () -> DotEnv.load(bad));
        Path env = dir.resolve("q.env");
        Files.writeString(env, "DOTENV_Q1=\"abc\nDOTENV_Q2='abc\nDOTENV_Q3=abc\nDOTENV_Q4=\"abc'\n");
        try {
            assertEquals(4, DotEnv.load(env));
            assertEquals("\"abc", System.getProperty("DOTENV_Q1"));
            assertEquals("'abc", System.getProperty("DOTENV_Q2"));
            assertEquals("abc", System.getProperty("DOTENV_Q3"));
            assertEquals("\"abc'", System.getProperty("DOTENV_Q4"));
        } finally {
            for (String k : new String[] {"DOTENV_Q1", "DOTENV_Q2", "DOTENV_Q3", "DOTENV_Q4"}) {
                System.clearProperty(k);
            }
        }
    }
}
