package org.delcom.ifs25007springbootdelshare.adapter.ai;

import static org.junit.jupiter.api.Assertions.*;

import com.sun.net.httpserver.HttpServer;
import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.domain.port.IAiProvider.AiMessage;
import org.delcom.ifs25007springbootdelshare.domain.port.IAiProvider.AiRequest;
import org.delcom.ifs25007springbootdelshare.domain.port.IAiProvider.AiResponse;
import org.delcom.ifs25007springbootdelshare.domain.port.IAiProvider.Role;
import org.delcom.ifs25007springbootdelshare.domain.port.INeedAiService.NeedQuery;
import org.delcom.ifs25007springbootdelshare.domain.repository.IAiAuditRepository;
import org.delcom.ifs25007springbootdelshare.domain.repository.IAiAuditRepository.AiAuditEntry;
import org.delcom.ifs25007springbootdelshare.usecase.Fx;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.IntFunction;
import org.junit.jupiter.api.Test;

/** W4: penyedia AI (Gemini lewat server HTTP lokal, tiruan), saringan privasi, pembatas laju, dan audit. */
class AiProviderTest {

    private static final String KEY = "kunci-rahasia-uji-123";
    private static final String OK_BODY = "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":"
            + "\"[{\\\"name\\\":\\\"kabel\\\",\\\"reason\\\":\\\"praktikum\\\"}]\"}]}}],"
            + "\"usageMetadata\":{\"promptTokenCount\":11,\"candidatesTokenCount\":5}}";

    private record Reply(int status, String body) {}

    /** Server Gemini palsu; mencatat jalur, header kunci, dan isi permintaan terakhir. */
    private static final class Fake implements AutoCloseable {
        final AtomicInteger hits = new AtomicInteger();
        final AtomicReference<String> body = new AtomicReference<>();
        final AtomicReference<String> key = new AtomicReference<>();
        final AtomicReference<String> path = new AtomicReference<>();
        final HttpServer server;

        Fake(IntFunction<Reply> script) throws IOException {
            server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/", ex -> {
                int n = hits.getAndIncrement();
                body.set(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
                key.set(ex.getRequestHeaders().getFirst("x-goog-api-key"));
                path.set(ex.getRequestURI().toString());
                Reply r = script.apply(n);
                byte[] b = r.body().getBytes(StandardCharsets.UTF_8);
                ex.sendResponseHeaders(r.status(), b.length);
                ex.getResponseBody().write(b);
                ex.close();
            });
            server.start();
        }

        String url() {
            return "http://127.0.0.1:" + server.getAddress().getPort();
        }

        @Override
        public void close() {
            server.stop(0);
        }
    }

    private static AiRequest request(boolean json) {
        return new AiRequest("need_suggestion", 7, "sistem \"x\"",
                List.of(new AiMessage(Role.USER, "halo"), new AiMessage(Role.MODEL, "hai")), 0.2, json);
    }

    private static GeminiProvider gemini(String url, int retries, List<Long> sleeps) {
        return new GeminiProvider(HttpClient.newHttpClient(), url + "/", KEY, "gemini-uji-1", Duration.ofSeconds(5),
                retries, sleeps::add);
    }

    private static HttpClient interrupting() {
        return new HttpClient() {
            @Override public Optional<java.net.CookieHandler> cookieHandler() { return Optional.empty(); }
            @Override public Optional<Duration> connectTimeout() { return Optional.empty(); }
            @Override public Redirect followRedirects() { return Redirect.NEVER; }
            @Override public Optional<java.net.ProxySelector> proxy() { return Optional.empty(); }
            @Override public javax.net.ssl.SSLContext sslContext() { return null; }
            @Override public javax.net.ssl.SSLParameters sslParameters() { return null; }
            @Override public Optional<java.net.Authenticator> authenticator() { return Optional.empty(); }
            @Override public Version version() { return Version.HTTP_1_1; }
            @Override public Optional<Executor> executor() { return Optional.empty(); }
            @Override public <T> HttpResponse<T> send(HttpRequest r, HttpResponse.BodyHandler<T> h) throws InterruptedException { throw new InterruptedException(); }
            @Override public <T> CompletableFuture<HttpResponse<T>> sendAsync(HttpRequest r, HttpResponse.BodyHandler<T> h) { return null; }
            @Override public <T> CompletableFuture<HttpResponse<T>> sendAsync(HttpRequest r, HttpResponse.BodyHandler<T> h, HttpResponse.PushPromiseHandler<T> p) { return null; }
        };
    }

    // ---------- saringan privasi ----------
    @Test
    void privacyFilterMasksPersonalDataAndSecretsButKeepsOrdinaryText() {
        assertEquals("hubungi [email]", PrivacyFilter.redact("hubungi budi@del.ac.id"));
        assertEquals("wa [telepon] ya", PrivacyFilter.redact("wa 081234567890 ya"));
        assertEquals("wa [telepon] ya", PrivacyFilter.redact("wa +62 812-3456-7890 ya"));
        assertEquals("wa [telepon]", PrivacyFilter.redact("wa 0812 3456 7890"));
        assertEquals("nim [nim] dan [nim]", PrivacyFilter.redact("nim 11S25007 dan ifs25007"));
        assertEquals("nik [nomor]", PrivacyFilter.redact("nik 3201234567890123"));
        assertEquals("Authorization: [rahasia]", PrivacyFilter.redact("Authorization: Bearer abcdefgh12345678"));
        assertEquals("key [rahasia] ok", PrivacyFilter.redact("key AIzaSyA1234567890abcdefghijKLMNOP ok"));
        assertEquals("butuh kalkulator 2 hari, 3 buah", PrivacyFilter.redact("butuh kalkulator 2 hari, 3 buah"));
        assertEquals("tahun 2026 jam 14.30 ruang 7", PrivacyFilter.redact("tahun 2026 jam 14.30 ruang 7"));
    }

    @Test
    void aiRequestHasOnlyAllowlistedFields() {
        // DTO ke model hanya boleh berisi teks yang sengaja disusun; tidak ada email, password, token, dst.
        assertEquals(List.of("purpose", "userId", "systemPrompt", "messages", "temperature", "json"),
                java.util.Arrays.stream(AiRequest.class.getRecordComponents()).map(c -> c.getName()).toList());
        assertEquals(List.of("role", "text"),
                java.util.Arrays.stream(AiMessage.class.getRecordComponents()).map(c -> c.getName()).toList());
    }

    // ---------- pembatas laju ----------
    @Test
    void rateLimiterAppliesPerUserWindowAndDailyBudget() {
        Fx.MutableClock clock = new Fx.MutableClock(Instant.parse("2026-12-19T03:00:00Z"));
        AiRateLimiter limiter = new AiRateLimiter(2, 3, clock);
        assertTrue(limiter.tryAcquire(1));
        assertTrue(limiter.tryAcquire(1));
        assertFalse(limiter.tryAcquire(1));
        assertTrue(limiter.tryAcquire(2));
        assertFalse(limiter.tryAcquire(3), "anggaran harian habis");
        clock.advance(Duration.ofMinutes(30));
        assertFalse(limiter.tryAcquire(1));
        clock.advance(Duration.ofDays(1));
        assertTrue(limiter.tryAcquire(1), "hari baru memulihkan anggaran dan jendela");
        assertTrue(limiter.tryAcquire(null));
        assertThrows(IllegalArgumentException.class, () -> new AiRateLimiter(0, 1, clock));
        assertThrows(IllegalArgumentException.class, () -> new AiRateLimiter(1, 0, clock));
    }

    @Test
    void rateLimiterWindowSlidesAfterAnHourWithinTheSameDay() {
        Fx.MutableClock clock = new Fx.MutableClock(Instant.parse("2026-12-19T03:00:00Z"));
        AiRateLimiter limiter = new AiRateLimiter(1, 10, clock);
        assertTrue(limiter.tryAcquire(1));
        assertFalse(limiter.tryAcquire(1));
        clock.advance(Duration.ofMinutes(61));
        assertTrue(limiter.tryAcquire(1));
    }

    // ---------- Gemini ----------
    @Test
    void geminiSendsExpectedRequestAndParsesReply() throws Exception {
        try (Fake fake = new Fake(n -> new Reply(200, OK_BODY))) {
            AiResponse r = gemini(fake.url(), 2, new ArrayList<>()).generate(request(true));
            assertTrue(r.text().contains("kabel"));
            assertEquals(11, r.inputTokens());
            assertEquals(5, r.outputTokens());
            assertEquals(KEY, fake.key.get());
            assertEquals("/v1beta/models/gemini-uji-1:generateContent", fake.path.get());
            assertFalse(fake.path.get().contains(KEY), "kunci tidak boleh ada di URL");
            assertFalse(fake.body.get().contains(KEY));
            assertTrue(fake.body.get().contains("\"responseMimeType\":\"application/json\""));
            assertTrue(fake.body.get().contains("\"role\":\"user\"") && fake.body.get().contains("\"role\":\"model\""));
            assertTrue(fake.body.get().contains("\"temperature\":0.2"));
            assertTrue(fake.body.get().contains("sistem \\\"x\\\""));
        }
    }

    @Test
    void geminiOmitsJsonModeAndJoinsTextPartsAndDefaultsTokensToZero() throws Exception {
        String body = "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"a\"},{\"foo\":1},{\"text\":\"b\"}]}}]}";
        try (Fake fake = new Fake(n -> new Reply(200, body))) {
            AiResponse r = gemini(fake.url(), 0, new ArrayList<>()).generate(request(false));
            assertEquals("ab", r.text());
            assertEquals(0, r.inputTokens());
            assertEquals(0, r.outputTokens());
            assertFalse(fake.body.get().contains("responseMimeType"));
        }
    }

    @Test
    void geminiRetriesTooManyRequestsWithBackoff() throws Exception {
        List<Long> sleeps = new ArrayList<>();
        try (Fake fake = new Fake(n -> n == 0 ? new Reply(429, "{}") : new Reply(200, OK_BODY))) {
            assertTrue(gemini(fake.url(), 2, sleeps).generate(request(true)).text().contains("kabel"));
            assertEquals(2, fake.hits.get());
            assertEquals(List.of(500L), sleeps);
        }
    }

    @Test
    void geminiGivesUpAfterRetriesOnServerErrorWithoutLeakingBodyOrKey() throws Exception {
        List<Long> sleeps = new ArrayList<>();
        try (Fake fake = new Fake(n -> new Reply(503, "boom " + KEY))) {
            DomainException e = assertThrows(DomainException.class, () -> gemini(fake.url(), 2, sleeps).generate(request(true)));
            assertEquals(3, fake.hits.get());
            assertEquals(List.of(500L, 1000L), sleeps);
            assertEquals("Layanan AI sedang sibuk atau bermasalah (HTTP 503).", e.getMessage());
            assertFalse(e.getMessage().contains(KEY) || e.getMessage().contains("boom"));
        }
    }

    @Test
    void geminiDoesNotRetryClientErrors() throws Exception {
        try (Fake fake = new Fake(n -> new Reply(400, "echo " + KEY))) {
            DomainException e = assertThrows(DomainException.class, () -> gemini(fake.url(), 2, new ArrayList<>()).generate(request(true)));
            assertEquals(1, fake.hits.get());
            assertEquals("Layanan AI menolak permintaan (HTTP 400).", e.getMessage());
            assertFalse(e.getMessage().contains(KEY) || e.getMessage().contains("echo"));
        }
    }

    @Test
    void geminiRejectsUnreadableAndEmptyReplies() throws Exception {
        String[][] cases = {
            {"{not json", "Balasan AI tidak dapat dibaca."},
            {"{\"promptFeedback\":{\"blockReason\":\"SAFETY\"}}", "Layanan AI tidak memberi jawaban."},
            {"{\"candidates\":[]}", "Layanan AI tidak memberi jawaban."},
            {"{\"candidates\":[1]}", "Layanan AI tidak memberi jawaban."},
            {"{\"candidates\":[{\"content\":{\"parts\":[{\"foo\":1}]}}]}", "Layanan AI tidak memberi jawaban."},
        };
        for (String[] c : cases) {
            try (Fake fake = new Fake(n -> new Reply(200, c[0]))) {
                assertEquals(c[1], assertThrows(DomainException.class,
                        () -> gemini(fake.url(), 0, new ArrayList<>()).generate(request(true))).getMessage(), c[0]);
            }
        }
    }

    @Test
    void geminiReportsConnectionFailureAfterRetry() {
        List<Long> sleeps = new ArrayList<>();
        GeminiProvider dead = new GeminiProvider(HttpClient.newHttpClient(), "http://127.0.0.1:1", KEY, "m",
                Duration.ofSeconds(2), 1, sleeps::add);
        DomainException e = assertThrows(DomainException.class, () -> dead.generate(request(true)));
        assertEquals("Layanan AI tidak dapat dihubungi.", e.getMessage());
        assertEquals(1, sleeps.size());
        assertNotNull(e.getCause());
    }

    @Test
    void geminiInterruptedRequestRestoresInterruptFlag() {
        GeminiProvider g = new GeminiProvider(interrupting(), "http://x", KEY, "m", Duration.ofSeconds(1), 2, ms -> fail());
        assertEquals("Permintaan ke layanan AI dibatalkan.",
                assertThrows(DomainException.class, () -> g.generate(request(true))).getMessage());
        assertTrue(Thread.interrupted());
    }

    @Test
    void geminiValidatesModelAndRequiresKey() {
        assertThrows(IllegalArgumentException.class, () -> new GeminiProvider(HttpClient.newHttpClient(), "http://x",
                KEY, "../etc", Duration.ofSeconds(1), 0, ms -> {}));
        GeminiProvider noKey = new GeminiProvider(HttpClient.newHttpClient(), "http://x", " ", "m",
                Duration.ofSeconds(1), 0, ms -> {});
        assertFalse(noKey.configured());
        assertEquals("gemini", noKey.name());
        assertEquals("Layanan AI belum dikonfigurasi.",
                assertThrows(DomainException.class, () -> noKey.generate(request(true))).getMessage());
    }

    @Test
    void pauseWaitsAndRestoresInterruptFlag() {
        GeminiProvider.pause(1);
        assertFalse(Thread.currentThread().isInterrupted());
        Thread.currentThread().interrupt();
        GeminiProvider.pause(1);
        assertTrue(Thread.interrupted());
    }

    // ---------- penyedia tiruan dan tidak tersedia ----------
    @Test
    void fakeAndUnavailableProviders() {
        FakeAiProvider fake = new FakeAiProvider();
        assertTrue(fake.configured());
        assertEquals("fake", fake.name());
        assertEquals(FakeAiProvider.DEFAULT_JSON, fake.generate(request(true)).text());
        assertEquals(FakeAiProvider.DEFAULT_TEXT, fake.generate(request(false)).text());
        UnavailableAiProvider none = new UnavailableAiProvider();
        assertFalse(none.configured());
        assertEquals("none", none.name());
        assertEquals("Layanan AI belum dikonfigurasi.",
                assertThrows(DomainException.class, () -> none.generate(request(true))).getMessage());
    }

    // ---------- pembungkus: laju, privasi, audit ----------
    private static final class MemoryAudit implements IAiAuditRepository {
        final List<AiAuditEntry> rows = new ArrayList<>();
        boolean broken;

        @Override
        public void record(AiAuditEntry entry) {
            if (broken) {
                throw new IllegalStateException("db mati");
            }
            rows.add(entry);
        }

        @Override
        public int deleteOlderThan(LocalDateTime cutoff) {
            return 0;
        }
    }

    @Test
    void guardedProviderRedactsAuditsAndRateLimits() {
        Fx.MutableClock clock = new Fx.MutableClock(Instant.parse("2026-12-19T03:00:00Z"));
        MemoryAudit audit = new MemoryAudit();
        List<AiRequest> seen = new ArrayList<>();
        FakeAiProvider fake = new FakeAiProvider(q -> {
            seen.add(q);
            return "ok";
        });
        GuardedAiProvider guarded = new GuardedAiProvider(fake, new AiRateLimiter(1, 10, clock), audit, clock);
        assertTrue(guarded.configured());
        assertEquals("fake", guarded.name());

        guarded.generate(new AiRequest("p", 5, "sys", List.of(new AiMessage(Role.USER, "email budi@del.ac.id nim 11S25007")), 0.1, false));
        assertEquals("email [email] nim [nim]", seen.get(0).messages().get(0).text());
        assertEquals("sys", seen.get(0).systemPrompt());
        AiAuditEntry ok = audit.rows.get(0);
        assertEquals("OK", ok.status());
        assertEquals("fake", ok.provider());
        assertEquals(5, ok.userId());
        assertEquals("p", ok.purpose());
        assertEquals(LocalDateTime.of(2026, 12, 19, 3, 0), ok.createdAt());

        DomainException limited = assertThrows(DomainException.class, () -> guarded.generate(
                new AiRequest("p", 5, "sys", List.of(new AiMessage(Role.USER, "lagi")), 0.1, false)));
        assertEquals("Batas pemakaian AI tercapai. Coba lagi nanti.", limited.getMessage());
        assertEquals("RATE_LIMITED", audit.rows.get(1).status());
        assertEquals(1, seen.size(), "penyedia tidak dipanggil saat dibatasi");
    }

    @Test
    void guardedProviderAuditsFailuresWithoutLeakingInternals() {
        Fx.MutableClock clock = new Fx.MutableClock(Instant.parse("2026-12-19T03:00:00Z"));
        MemoryAudit audit = new MemoryAudit();
        GuardedAiProvider runtime = new GuardedAiProvider(
                new FakeAiProvider(q -> { throw new IllegalStateException("rahasia internal " + KEY); }),
                new AiRateLimiter(5, 5, clock), audit, clock);
        DomainException e = assertThrows(DomainException.class, () -> runtime.generate(request(true)));
        assertEquals("Layanan AI tidak dapat memproses permintaan.", e.getMessage());
        assertFalse(e.getMessage().contains(KEY));
        assertEquals("ERROR", audit.rows.get(0).status());

        GuardedAiProvider domain = new GuardedAiProvider(new UnavailableAiProvider(), new AiRateLimiter(5, 5, clock), audit, clock);
        assertEquals("Layanan AI belum dikonfigurasi.", assertThrows(DomainException.class, () -> domain.generate(request(true))).getMessage());
        assertEquals("ERROR", audit.rows.get(1).status());
    }

    @Test
    void auditFailureDoesNotBreakTheAnswer() {
        Fx.MutableClock clock = new Fx.MutableClock(Instant.parse("2026-12-19T03:00:00Z"));
        MemoryAudit audit = new MemoryAudit();
        audit.broken = true;
        GuardedAiProvider guarded = new GuardedAiProvider(new FakeAiProvider(q -> "jawaban"), new AiRateLimiter(5, 5, clock), audit, clock);
        assertEquals("jawaban", guarded.generate(request(false)).text());
        assertTrue(audit.rows.isEmpty());
    }

    // ---------- layanan saran kebutuhan lewat penyedia ----------
    @Test
    void providerNeedServiceParsesSuggestionsAndSendsOnlyNeedText() {
        List<AiRequest> seen = new ArrayList<>();
        ProviderNeedAiService svc = new ProviderNeedAiService(new FakeAiProvider(q -> {
            seen.add(q);
            return "```json\n[{\"name\":\" Kabel \",\"reason\":\"praktikum\"}]\n```";
        }));
        var out = svc.suggest(new NeedQuery("S1 Informatika", "2025", List.of("AOK"), "cerita", "minggu ini", 9));
        assertEquals("kabel", out.get(0).name());
        AiRequest sent = seen.get(0);
        assertEquals(ProviderNeedAiService.PURPOSE, sent.purpose());
        assertEquals(9, sent.userId());
        assertTrue(sent.json());
        String text = sent.messages().get(0).text();
        assertTrue(text.contains("Program studi: S1 Informatika") && text.contains("Mata kuliah: AOK"));
        assertEquals(1, sent.messages().size());

        ProviderNeedAiService bad = new ProviderNeedAiService(new FakeAiProvider(q -> "bukan json"));
        assertEquals("Balasan AI tidak dapat dibaca.", assertThrows(DomainException.class,
                () -> bad.suggest(new NeedQuery("S1", "2025", List.of("AOK"), "", "x"))).getMessage());
    }
}
