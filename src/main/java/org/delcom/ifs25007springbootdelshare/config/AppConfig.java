package org.delcom.ifs25007springbootdelshare.config;

import org.delcom.ifs25007springbootdelshare.adapter.academic.ClasspathCurriculumCatalog;
import org.delcom.ifs25007springbootdelshare.adapter.ai.AiRateLimiter;
import org.delcom.ifs25007springbootdelshare.adapter.ai.FakeAiProvider;
import org.delcom.ifs25007springbootdelshare.adapter.ai.FallbackNeedAiService;
import org.delcom.ifs25007springbootdelshare.adapter.ai.GeminiProvider;
import org.delcom.ifs25007springbootdelshare.adapter.ai.GuardedAiProvider;
import org.delcom.ifs25007springbootdelshare.adapter.ai.InMemoryNeedAiService;
import org.delcom.ifs25007springbootdelshare.adapter.ai.OpenAiNeedAiService;
import org.delcom.ifs25007springbootdelshare.adapter.ai.ProviderNeedAiService;
import org.delcom.ifs25007springbootdelshare.adapter.ai.UnavailableAiProvider;
import org.delcom.ifs25007springbootdelshare.adapter.pdf.SimplePdfWriter;
import org.delcom.ifs25007springbootdelshare.adapter.qr.ZxingQrCodeGenerator;
import org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc.*;
import org.delcom.ifs25007springbootdelshare.adapter.security.BcryptPasswordHasher;
import org.delcom.ifs25007springbootdelshare.adapter.security.FirebaseIdTokenVerifier;
import org.delcom.ifs25007springbootdelshare.adapter.security.SecretPolicy;
import org.delcom.ifs25007springbootdelshare.adapter.security.TokenSigner;
import org.delcom.ifs25007springbootdelshare.adapter.storage.DbFileStorage;
import org.delcom.ifs25007springbootdelshare.domain.port.*;
import org.delcom.ifs25007springbootdelshare.domain.repository.*;
import org.delcom.ifs25007springbootdelshare.usecase.*;
import java.net.http.HttpClient;
import java.nio.file.Path;
import java.time.Clock;
import java.util.logging.Logger;
import java.time.Duration;
import java.time.ZoneId;
import java.util.Locale;
import java.util.UUID;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Composition root: merakit repository, adapter, dan use case (satu-satunya tempat yang mengenal semuanya). */
@Configuration
@EnableScheduling
public class AppConfig {

    @Bean
    public Clock clock() {
        return Clock.system(ZoneId.of("Asia/Jakarta"));
    }

    @Bean
    public Jdbc jdbc(DataSource dataSource) {
        return new Jdbc(dataSource);
    }

    /** Migrasi Flyway; DB_MIGRATE_USER/PASSWORD/URL (opsional) memakai akun pemilik tabel, bukan akun aplikasi. */
    @Bean(initMethod = "initialize")
    public SchemaInitializer schemaInitializer(DataSource dataSource,
            @Value("${DB_MIGRATE_URL:${spring.datasource.url:}}") String migrateUrl,
            @Value("${DB_MIGRATE_USER:}") String migrateUser,
            @Value("${DB_MIGRATE_PASSWORD:}") String migratePassword) {
        return new SchemaInitializer(dataSource, migrateUrl, migrateUser, migratePassword);
    }

    // ---- repository ----
    @Bean
    public IUserRepository userRepository(Jdbc jdbc, SchemaInitializer schema) {
        return new JdbcUserRepository(jdbc);
    }

    @Bean
    public IItemRepository itemRepository(Jdbc jdbc, SchemaInitializer schema) {
        return new JdbcItemRepository(jdbc);
    }

    @Bean
    public ILoanRepository loanRepository(Jdbc jdbc, SchemaInitializer schema) {
        return new JdbcLoanRepository(jdbc);
    }

    @Bean
    public IConditionRepository conditionRepository(Jdbc jdbc, SchemaInitializer schema) {
        return new JdbcConditionRepository(jdbc);
    }

    @Bean
    public IRatingRepository ratingRepository(Jdbc jdbc, SchemaInitializer schema) {
        return new JdbcRatingRepository(jdbc);
    }

    @Bean
    public IReactionRepository reactionRepository(Jdbc jdbc, SchemaInitializer schema) {
        return new JdbcReactionRepository(jdbc);
    }

    @Bean
    public INotificationRepository notificationRepository(Jdbc jdbc, SchemaInitializer schema) {
        return new JdbcNotificationRepository(jdbc);
    }

    @Bean
    public IChatRepository chatRepository(Jdbc jdbc, SchemaInitializer schema) {
        return new JdbcChatRepository(jdbc);
    }

    @Bean
    public IReportRepository reportRepository(Jdbc jdbc, SchemaInitializer schema) {
        return new JdbcReportRepository(jdbc);
    }

    @Bean
    public IContributionRepository contributionRepository(Jdbc jdbc, SchemaInitializer schema) {
        return new JdbcContributionRepository(jdbc);
    }

    @Bean
    public IAiSearchRepository aiSearchRepository(Jdbc jdbc, SchemaInitializer schema) {
        return new JdbcAiSearchRepository(jdbc);
    }

    // ---- adapter ----
    @Bean
    public IPasswordHasher passwordHasher() {
        return new BcryptPasswordHasher();
    }

    /** Unggahan disimpan di tabel file_blobs (bergantung pada migrasi skema). */
    @Bean
    public DbFileStorage fileStorage(Jdbc jdbc, SchemaInitializer schema, Clock clock) {
        return new DbFileStorage(jdbc, clock);
    }

    /** Sekali jalan: APP_LEGACY_UPLOAD_DIR=./data/uploads memasukkan foto lama dari disk ke database. */
    @Bean
    public ApplicationRunner legacyUploadImporter(DbFileStorage storage,
            @Value("${APP_LEGACY_UPLOAD_DIR:}") String legacyDir) {
        return args -> {
            if (!legacyDir.isBlank()) {
                int imported = storage.importDirectory(Path.of(legacyDir));
                Logger.getLogger(AppConfig.class.getName())
                        .info("Berkas lama dimasukkan ke database: " + imported);
            }
        };
    }

    @Bean
    public IQrCodeGenerator qrCodeGenerator() {
        return new ZxingQrCodeGenerator();
    }

    @Bean
    public IPdfWriter pdfWriter() {
        return new SimplePdfWriter();
    }

    @Bean
    public IAiAuditRepository aiAuditRepository(Jdbc jdbc, SchemaInitializer schema) {
        return new JdbcAiAuditRepository(jdbc);
    }

    @Bean
    public AiRateLimiter aiRateLimiter(@Value("${AI_RATE_LIMIT_PER_USER_PER_HOUR:30}") int perUserPerHour,
            @Value("${AI_DAILY_BUDGET:500}") int dailyBudget, Clock clock) {
        return new AiRateLimiter(perUserPerHour, dailyBudget, clock);
    }

    /**
     * Penyedia AI utama. AI_PROVIDER: kosong atau "gemini" (butuh GEMINI_API_KEY), atau "fake" (hanya tes/demo).
     * Tanpa kunci, penyedia dianggap tidak tersedia dan aplikasi memakai layanan cadangan yang sudah ada.
     */
    @Bean
    public IAiProvider aiProvider(IAiAuditRepository audit, AiRateLimiter limiter, Clock clock,
            @Value("${AI_PROVIDER:}") String provider, @Value("${GEMINI_API_KEY:}") String geminiKey,
            @Value("${GEMINI_MODEL_CHAT:gemini-3.5-flash-lite}") String model,
            @Value("${AI_TIMEOUT_SECONDS:30}") int timeoutSeconds, @Value("${AI_MAX_RETRIES:2}") int maxRetries) {
        IAiProvider base = switch (provider.trim().toLowerCase(Locale.ROOT)) {
            case "fake" -> new FakeAiProvider();
            case "", "gemini" -> geminiKey.isBlank() ? new UnavailableAiProvider()
                    : new GeminiProvider(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build(),
                            GeminiProvider.DEFAULT_BASE_URL, geminiKey, model, Duration.ofSeconds(timeoutSeconds),
                            maxRetries, GeminiProvider::pause);
            default -> throw new IllegalStateException("AI_PROVIDER tidak dikenal. Gunakan gemini atau fake.");
        };
        return base.configured() ? new GuardedAiProvider(base, limiter, audit, clock) : base;
    }

    /** Urutan: penyedia AI utama, lalu layanan OpenAI-compatible bila dikonfigurasi, terakhir aturan bawaan. */
    @Bean
    public INeedAiService needAiService(IAiProvider provider, @Value("${OPENAI_ENDPOINT:}") String endpoint,
            @Value("${OPENAI_KEY:}") String key, @Value("${OPENAI_MODEL:gpt-4o-mini}") String model) {
        INeedAiService chain = new InMemoryNeedAiService();
        if (!key.isBlank() && !endpoint.isBlank()) {
            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
            chain = new FallbackNeedAiService(new OpenAiNeedAiService(client, endpoint, key, model), chain);
        }
        return provider.configured() ? new FallbackNeedAiService(new ProviderNeedAiService(provider), chain) : chain;
    }

    @Bean
    public TokenSigner tokenSigner(@Value("${APP_SECRET:}") String secret, Clock clock) {
        return new TokenSigner(SecretPolicy.resolve(secret, Logger.getLogger(AppConfig.class.getName())::warning),
                clock);
    }

    @Bean
    public IGoogleIdentity googleIdentity(@Value("${FIREBASE_PROJECT_ID:}") String projectId,
            @Value("${FIREBASE_API_KEY:}") String apiKey, @Value("${FIREBASE_AUTH_DOMAIN:}") String authDomain,
            @Value("${FIREBASE_APP_ID:}") String appId, Clock clock) {
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
        return new FirebaseIdTokenVerifier(client, projectId, apiKey, authDomain, appId, clock);
    }

    // ---- use case ----
    @Bean
    public Notifier notifier(INotificationRepository notifications, Clock clock) {
        return new Notifier(notifications, clock);
    }

    @Bean
    public AuthUseCase authUseCase(IUserRepository users, IPasswordHasher hasher, Notifier notifier, Clock clock) {
        return new AuthUseCase(users, hasher, notifier, clock);
    }

    @Bean
    public ProfileUseCase profileUseCase(IUserRepository users, IItemRepository items, ILoanRepository loans,
            IRatingRepository ratings, IPasswordHasher hasher, IFileStorage storage) {
        return new ProfileUseCase(users, items, loans, ratings, hasher, storage);
    }

    @Bean
    public ItemUseCase itemUseCase(IItemRepository items, IUserRepository users, IRatingRepository ratings,
            IReactionRepository reactions, IFileStorage storage, Notifier notifier, Clock clock) {
        return new ItemUseCase(items, users, ratings, reactions, storage, notifier, clock);
    }

    @Bean
    public ModerationUseCase moderationUseCase(IItemRepository items, ILoanRepository loans, IUserRepository users,
            IChatRepository chats, Notifier notifier, Clock clock) {
        return new ModerationUseCase(items, loans, users, chats, notifier, clock);
    }

    @Bean
    public ContributionUseCase contributionUseCase(IContributionRepository logs, IUserRepository users,
            IPdfWriter pdf, Clock clock) {
        return new ContributionUseCase(logs, users, pdf, clock);
    }

    @Bean
    public LoanUseCase loanUseCase(ILoanRepository loans, IItemRepository items, IUserRepository users,
            IRatingRepository ratings, ContributionUseCase contributions, Notifier notifier, Clock clock) {
        return new LoanUseCase(loans, items, users, ratings, contributions, notifier, clock);
    }

    @Bean
    public ConditionUseCase conditionUseCase(IConditionRepository checks, ILoanRepository loans,
            IFileStorage storage, Clock clock) {
        return new ConditionUseCase(checks, loans, storage, clock);
    }

    @Bean
    public NotificationUseCase notificationUseCase(INotificationRepository notifications) {
        return new NotificationUseCase(notifications);
    }

    @Bean
    public ReminderUseCase reminderUseCase(ILoanRepository loans, IItemRepository items, IUserRepository users,
            Notifier notifier, Clock clock) {
        return new ReminderUseCase(loans, items, users, notifier, clock);
    }

    @Bean
    public ChatUseCase chatUseCase(IChatRepository chats, IUserRepository users, IItemRepository items,
            ILoanRepository loans, IFileStorage storage, Clock clock) {
        return new ChatUseCase(chats, users, items, loans, storage, clock);
    }

    @Bean
    public ReportUseCase reportUseCase(IReportRepository reports, IUserRepository users, IItemRepository items,
            ILoanRepository loans, IConditionRepository checks, IFileStorage storage, Notifier notifier,
            Clock clock) {
        return new ReportUseCase(reports, users, items, loans, checks, storage, notifier, clock);
    }

    /** Kurikulum program studi yang dibundel di src/main/resources/academic (tanpa database). */
    @Bean
    public ICurriculumCatalog curriculumCatalog() {
        return ClasspathCurriculumCatalog.bundled();
    }

    @Bean
    public AcademicContext academicContext(ICurriculumCatalog catalog) {
        return new AcademicContext(catalog);
    }

    @Bean
    public AiSearchUseCase aiSearchUseCase(INeedAiService ai, IItemRepository items, IRatingRepository ratings,
            IAiSearchRepository history, Clock clock) {
        return new AiSearchUseCase(ai, items, ratings, history, clock);
    }

    @Bean
    public AdminUseCase adminUseCase(IUserRepository users, IItemRepository items, ILoanRepository loans,
            IReportRepository reports, IPasswordHasher hasher) {
        return new AdminUseCase(users, items, loans, reports, hasher);
    }

    @Bean
    public PresenceUseCase presenceUseCase(IUserRepository users, Clock clock) {
        return new PresenceUseCase(users, clock);
    }

    @Bean
    public SeedUseCase seedUseCase(IUserRepository users, IItemRepository items, ILoanRepository loans,
            IChatRepository chats, IPasswordHasher hasher, Notifier notifier, Clock clock) {
        return new SeedUseCase(users, items, loans, chats, hasher, notifier, clock);
    }

    // ---- startup ----
    @Bean(initMethod = "run")
    public DataSeeder dataSeeder(SeedUseCase seed, @Value("${ROOT_USERNAME:admin}") String username,
            @Value("${ROOT_PASSWORD:}") String password, @Value("${ROOT_NAME:Admin DelShare}") String name,
            @Value("${ROOT_EMAIL:admin@del.ac.id}") String email, @Value("${APP_DEMO:false}") boolean demo,
            @Value("${DEMO_PASSWORD:}") String demoPassword) {
        return new DataSeeder(seed, username, password, name, email, demo, demoPassword);
    }

    @Bean
    public ReminderJob reminderJob(ReminderUseCase reminders) {
        return new ReminderJob(reminders);
    }

    @Bean
    public AiAuditRetentionJob aiAuditRetentionJob(IAiAuditRepository audit, Clock clock,
            @Value("${AI_AUDIT_RETENTION_DAYS:90}") int retentionDays) {
        return new AiAuditRetentionJob(audit, clock, retentionDays);
    }
}
