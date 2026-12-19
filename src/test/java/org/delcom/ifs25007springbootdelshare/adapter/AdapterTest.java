package org.delcom.ifs25007springbootdelshare.adapter;

import static org.junit.jupiter.api.Assertions.*;

import com.sun.net.httpserver.HttpServer;
import org.delcom.ifs25007springbootdelshare.usecase.Fx;
import org.delcom.ifs25007springbootdelshare.adapter.ai.*;
import org.delcom.ifs25007springbootdelshare.adapter.json.Json;
import org.delcom.ifs25007springbootdelshare.adapter.pdf.SimplePdfWriter;
import org.delcom.ifs25007springbootdelshare.adapter.presenter.Formatters;
import org.delcom.ifs25007springbootdelshare.adapter.qr.ZxingQrCodeGenerator;
import org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc.*;
import org.delcom.ifs25007springbootdelshare.adapter.security.*;
import org.delcom.ifs25007springbootdelshare.adapter.storage.DbFileStorage;
import org.delcom.ifs25007springbootdelshare.domain.port.StoredFile;
import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.domain.port.INeedAiService;
import org.delcom.ifs25007springbootdelshare.domain.port.INeedAiService.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.*;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import javax.sql.DataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AdapterTest {

    // ---------- JDBC ----------
    static class BrokenDataSource implements DataSource {
        @Override public Connection getConnection() throws SQLException { throw new SQLException("boom"); }
        @Override public Connection getConnection(String u, String p) throws SQLException { throw new SQLException("boom"); }
        @Override public java.io.PrintWriter getLogWriter() { return null; }
        @Override public void setLogWriter(PrintWriter out) { }
        @Override public void setLoginTimeout(int seconds) { }
        @Override public int getLoginTimeout() { return 0; }
        @Override public java.util.logging.Logger getParentLogger() { return null; }
        @Override public <T> T unwrap(Class<T> iface) { return null; }
        @Override public boolean isWrapperFor(Class<?> iface) { return false; }
    }

    @Test
    void jdbcWrapsSqlErrors() {
        Jdbc j = new Jdbc(new BrokenDataSource());
        assertEquals("Terjadi kesalahan pada basis data.", assertThrows(DomainException.class, () -> j.query("select 1", rs -> 1)).getMessage());
        assertThrows(DomainException.class, () -> j.update("delete from x"));
        assertThrows(DomainException.class, () -> j.insert("insert into x values (1)"));
        assertThrows(DomainException.class, () -> j.execute("create table x(a int)"));
        assertThrows(DomainException.class, () -> new SchemaInitializer(new BrokenDataSource()).initialize());
        Jdbc ok = new Jdbc(Repos.dataSource());
        assertThrows(DomainException.class, () -> ok.query("select * from tidak_ada", rs -> 1));
    }

    @Test
    void jdbcBasicsAndSchemaIdempotent() {
        DataSource ds = Repos.dataSource();
        SchemaInitializer init = new SchemaInitializer(ds);
        init.initialize();
        init.initialize();
        Jdbc j = new Jdbc(ds);
        assertEquals(Optional.empty(), j.queryOne("select id from users", rs -> rs.getInt(1)));
        int id = j.insert("insert into users (username, name, full_name, nim, email, password_hash, role, created_at)"
                + " values (?, ?, ?, ?, ?, ?, ?, ?)", "u", "n", "f", "1", "e", "h", Enum.valueOf(java.time.DayOfWeek.class, "MONDAY"), LocalDateTime.now());
        assertEquals(1, id);
        assertEquals(1, j.update("update users set name = ? where id = ?", "baru", id));
    }

    // ---------- Json (Jackson) ----------
    @Test
    void jsonParsesAndQuotes() {
        Object v = Json.parse(" {\"a\":[1,-2.5e1,true,false,null,\"x\\n\\t\\r\\b\\f\\\"\\\\\\u0041\\/\"],\"b\":{},\"c\":[]} ");
        Map<?, ?> m = (Map<?, ?>) v;
        List<?> a = (List<?>) m.get("a");
        assertEquals(1.0, a.get(0));
        assertEquals(-25.0, a.get(1));
        assertEquals(true, a.get(2));
        assertEquals(false, a.get(3));
        assertNull(a.get(4));
        assertEquals("x\n\t\r\b\f\"\\A/", a.get(5));
        assertTrue(((Map<?, ?>) m.get("b")).isEmpty());
        assertTrue(((List<?>) m.get("c")).isEmpty());
        assertEquals("\"a\\\"b\\\\\\n\\r\\t\\u0001é\"", Json.quote("a\"b\\\n\r\t\u0001é"));
        for (String bad : new String[] {"", "{", "[1,", "{\"a\" 1}", "{\"a\":1,}x", "\"abc", "tru", "[1 2]", "{\"a\":1} x", "[", "{\"a\"", "nul"}) {
            assertThrows(IllegalArgumentException.class, () -> Json.parse(bad), bad);
        }
    }

    @Test
    void jsonEdgeCases() {
        assertThrows(IllegalArgumentException.class, () -> Json.parse(null));
        assertThrows(IllegalArgumentException.class, () -> Json.quote(null));
        assertNull(Json.parse("null"));
        assertEquals(true, Json.parse(" true "));
        assertEquals("😀", ((Map<?, ?>) Json.parse("{\"k\":\"\\ud83d\\ude00\"}")).get("k"));
        // semua angka menjadi Double, juga di dalam objek bersarang dan untuk bilangan sangat besar
        Map<?, ?> nested = (Map<?, ?>) Json.parse("{\"o\":{\"n\":7,\"f\":1.5,\"big\":123456789012345678901234567890}}");
        Map<?, ?> o = (Map<?, ?>) nested.get("o");
        assertEquals(7.0, o.get("n"));
        assertEquals(1.5, o.get("f"));
        assertEquals(123456789012345678901234567890.0, o.get("big"));
        // urutan field dipertahankan
        assertEquals(List.of("z", "a", "m"), List.copyOf(((Map<?, ?>) Json.parse("{\"z\":1,\"a\":2,\"m\":3}")).keySet()));
        // data setelah nilai pertama ditolak
        for (String bad : new String[] {"{} {}", "[1]x", "1 2", "{\"a\":1}}"}) {
            assertThrows(IllegalArgumentException.class, () -> Json.parse(bad), bad);
        }
        // quote lalu parse mengembalikan teks semula, termasuk karakter kontrol, emoji, dan pemisah baris Unicode
        for (String text : new String[] {"", "biasa", "a\"b\\c", "baris\nbaru\ttab", "\u0000\u001f", "😀 é ü", "\u2028\u2029", "</script>"}) {
            assertEquals(text, Json.parse(Json.quote(text)), text);
        }
    }

    // ---------- AI ----------
    @Test
    void ruleBasedAi() {
        InMemoryNeedAiService ai = new InMemoryNeedAiService();
        var out = ai.suggest(new NeedQuery("S1", "2025", List.of("AOK", "Kalkulus", "Tak Dikenal"), "Butuh kabel, mouse, dan payung", "x"));
        assertEquals(List.of("mouse", "kalkulator", "buku kalkulus", "kabel hdmi", "payung"), out.stream().map(NeedSuggestion::name).toList());
        assertEquals("Rekomendasi untuk mata kuliah AOK", out.get(0).reason());
        assertEquals("Disebut dalam ceritamu", out.get(4).reason());
        assertTrue(ai.suggest(new NeedQuery("S1", "2025", List.of(), null, "x")).isEmpty());
    }

    private HttpServer server(int status, String body, AtomicReference<String> seen) throws IOException {
        HttpServer s = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        s.createContext("/v1/chat/completions", ex -> {
            seen.set(ex.getRequestHeaders().getFirst("Authorization") + "|" + new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] b = body.getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(status, b.length);
            ex.getResponseBody().write(b);
            ex.close();
        });
        s.start();
        return s;
    }

    private static String chat(String content) {
        return "{\"choices\":[{\"message\":{\"content\":" + Json.quote(content) + "}}]}";
    }

    private static final NeedQuery Q = new NeedQuery("S1 Informatika", "2025", List.of("AOK"), "cerita \"x\"", "Minggu ini");

    @Test
    void openAiParsesReplyAndSendsExpectedRequest() throws Exception {
        AtomicReference<String> seen = new AtomicReference<>();
        String reply = "```json\n[{\"name\":\" Mouse \",\"reason\":\"Untuk praktikum\"},{\"name\":\"\",\"reason\":\"x\"},"
                + "{\"name\":\"a\",\"reason\":\"\"},{\"name\":1,\"reason\":\"x\"},{\"name\":\"b\",\"reason\":1},\"str\","
                + "{\"name\":\"" + "n".repeat(80) + "\",\"reason\":\"" + "r".repeat(300) + "\"}]\n```";
        HttpServer s = server(200, chat(reply), seen);
        try {
            String base = "http://127.0.0.1:" + s.getAddress().getPort() + "/v1";
            for (String endpoint : new String[] {base, base + "/", base + "/chat/completions"}) {
                var out = new OpenAiNeedAiService(HttpClient.newHttpClient(), endpoint, "kunci", "model-x").suggest(Q);
                assertEquals(2, out.size());
                assertEquals("mouse", out.get(0).name());
                assertEquals(60, out.get(1).name().length());
                assertEquals(200, out.get(1).reason().length());
            }
            assertTrue(seen.get().startsWith("Bearer kunci|"));
            assertTrue(seen.get().contains("\"model\":\"model-x\""));
            assertTrue(seen.get().contains("Program studi: S1 Informatika"));
            assertTrue(seen.get().contains("cerita \\\"x\\\""));
        } finally {
            s.stop(0);
        }
    }

    @Test
    void openAiErrors() throws Exception {
        AtomicReference<String> seen = new AtomicReference<>();
        HttpServer s500 = server(500, "err", seen);
        HttpServer sBad = server(200, "bukan json", seen);
        HttpServer sShape = server(200, "{\"choices\":[]}", seen);
        HttpServer sContent = server(200, chat("bukan array"), seen);
        try {
            DomainException e = assertThrows(DomainException.class, () -> new OpenAiNeedAiService(HttpClient.newHttpClient(),
                    "http://127.0.0.1:" + s500.getAddress().getPort() + "/v1", "k", "m").suggest(Q));
            assertEquals("Layanan AI gagal (HTTP 500).", e.getMessage());
            for (HttpServer s : List.of(sBad, sShape, sContent)) {
                assertEquals("Balasan AI tidak dapat dibaca.", assertThrows(DomainException.class,
                        () -> new OpenAiNeedAiService(HttpClient.newHttpClient(), "http://127.0.0.1:" + s.getAddress().getPort() + "/v1", "k", "m").suggest(Q)).getMessage());
            }
        } finally {
            s500.stop(0);
            sBad.stop(0);
            sShape.stop(0);
            sContent.stop(0);
        }
        assertEquals("Layanan AI tidak dapat dihubungi.", assertThrows(DomainException.class,
                () -> new OpenAiNeedAiService(HttpClient.newHttpClient(), "http://127.0.0.1:1/v1", "k", "m").suggest(Q)).getMessage());
    }

    @Test
    void openAiInterruptedRequest() {
        HttpClient interrupted = new HttpClient() {
            @Override public Optional<java.net.CookieHandler> cookieHandler() { return Optional.empty(); }
            @Override public Optional<Duration> connectTimeout() { return Optional.empty(); }
            @Override public Redirect followRedirects() { return Redirect.NEVER; }
            @Override public Optional<java.net.ProxySelector> proxy() { return Optional.empty(); }
            @Override public javax.net.ssl.SSLContext sslContext() { return null; }
            @Override public javax.net.ssl.SSLParameters sslParameters() { return null; }
            @Override public Optional<java.net.Authenticator> authenticator() { return Optional.empty(); }
            @Override public Version version() { return Version.HTTP_1_1; }
            @Override public Optional<java.util.concurrent.Executor> executor() { return Optional.empty(); }
            @Override public <T> java.net.http.HttpResponse<T> send(java.net.http.HttpRequest r, java.net.http.HttpResponse.BodyHandler<T> h) throws InterruptedException { throw new InterruptedException(); }
            @Override public <T> java.util.concurrent.CompletableFuture<java.net.http.HttpResponse<T>> sendAsync(java.net.http.HttpRequest r, java.net.http.HttpResponse.BodyHandler<T> h) { return null; }
            @Override public <T> java.util.concurrent.CompletableFuture<java.net.http.HttpResponse<T>> sendAsync(java.net.http.HttpRequest r, java.net.http.HttpResponse.BodyHandler<T> h, java.net.http.HttpResponse.PushPromiseHandler<T> p) { return null; }
        };
        assertEquals("Permintaan ke layanan AI dibatalkan.", assertThrows(DomainException.class,
                () -> new OpenAiNeedAiService(interrupted, "http://x/v1", "k", "m").suggest(Q)).getMessage());
        assertTrue(Thread.interrupted());
    }

    @Test
    void stripFenceVariants() {
        assertEquals("[1]", OpenAiNeedAiService.stripFence(" [1] "));
        assertEquals("[1]", OpenAiNeedAiService.stripFence("```\n[1]\n```"));
        assertEquals("[1]", OpenAiNeedAiService.stripFence("```json\n[1]"));
        assertEquals("", OpenAiNeedAiService.stripFence("```"));
    }

    @Test
    void fallbackUsedOnlyOnDomainFailure() {
        INeedAiService failing = q -> { throw new DomainException("gagal"); };
        INeedAiService ok = q -> List.of(new NeedSuggestion("a", "b"));
        INeedAiService rules = q -> List.of(new NeedSuggestion("c", "d"));
        assertEquals("a", new FallbackNeedAiService(ok, rules).suggest(Q).get(0).name());
        assertEquals("c", new FallbackNeedAiService(failing, rules).suggest(Q).get(0).name());
    }

    // ---------- keamanan ----------
    @Test
    void bcryptHasher() {
        BcryptPasswordHasher h = new BcryptPasswordHasher();
        String hash = h.hash("rahasia123");
        assertNotEquals("rahasia123", hash);
        assertTrue(h.matches("rahasia123", hash));
        assertFalse(h.matches("salah", hash));
        assertFalse(h.matches("rahasia123", null));
    }

    @Test
    void tokenSigner() {
        Fx.MutableClock clock = new Fx.MutableClock(Instant.parse("2026-12-08T00:00:00Z"));
        TokenSigner s = new TokenSigner("rahasia", clock);
        String t = s.issue(42, Duration.ofDays(1));
        assertEquals(Optional.of(42), s.verify(t));
        assertEquals(Optional.empty(), new TokenSigner("lain", clock).verify(t));
        assertEquals(Optional.empty(), s.verify(null));
        assertEquals(Optional.empty(), s.verify("tanpa-titik"));
        assertEquals(Optional.empty(), s.verify(t.substring(0, t.length() - 2) + "xx"));
        assertEquals(Optional.empty(), s.verify("1.2.3.4"));
        String badNumber = "7.abc";
        String signedBad = badNumber + "." + sign(s, badNumber);
        assertEquals(Optional.empty(), s.verify(signedBad));
        clock.advance(Duration.ofDays(2));
        assertEquals(Optional.empty(), s.verify(t));
    }

    /** Menandatangani payload sembarang memakai TokenSigner yang sama (lewat issue + pemotongan). */
    private static String sign(TokenSigner s, String payload) {
        try {
            var m = TokenSigner.class.getDeclaredMethod("sign", String.class);
            m.setAccessible(true);
            return (String) m.invoke(s, payload);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    // ---------- storage ----------
    @Test
    void dbFileStorage(@TempDir Path dir) throws IOException {
        javax.sql.DataSource ds = Repos.dataSource();
        new SchemaInitializer(ds).initialize();
        DbFileStorage s = new DbFileStorage(new Jdbc(ds), Clock.fixed(Instant.parse("2026-12-16T03:00:00Z"), ZoneOffset.UTC));

        String p = s.store("Foto.PNG", new byte[] {1, 2});
        assertTrue(p.startsWith("/uploads/") && p.endsWith(".png"));
        String name = p.substring("/uploads/".length());
        StoredFile saved = s.read(name).orElseThrow();
        assertEquals("image/png", saved.contentType());
        assertArrayEquals(new byte[] {1, 2}, saved.data());
        assertTrue(s.store("noext", new byte[] {1}).matches("/uploads/[0-9a-f-]{36}"));
        assertTrue(s.store(null, new byte[] {1}).matches("/uploads/[0-9a-f-]{36}"));
        assertTrue(s.store("a.toolongext", new byte[] {1}).matches("/uploads/[0-9a-f-]{36}"));
        String unknown = s.store("a.xyz", new byte[] {1});
        assertEquals("application/octet-stream",
                s.read(unknown.substring("/uploads/".length())).orElseThrow().contentType());
        assertEquals("text/plain; charset=UTF-8",
                s.read(s.store("a.txt", new byte[] {1}).substring("/uploads/".length())).orElseThrow().contentType());

        s.delete(p);
        assertTrue(s.read(name).isEmpty());
        s.delete(p);
        s.delete(null);
        s.delete("/icons/x.png");

        // impor folder unggahan lama
        Path legacy = dir.resolve("old");
        Files.createDirectories(legacy.resolve("subfolder"));
        Files.write(legacy.resolve("11111111-aaaa.jpg"), new byte[] {9});
        Files.write(legacy.resolve("bad name.png"), new byte[] {9});
        assertEquals(1, s.importDirectory(legacy));
        assertEquals(0, s.importDirectory(legacy));
        assertEquals(0, s.importDirectory(dir.resolve("tidak-ada")));
        assertEquals("image/jpeg", s.read("11111111-aaaa.jpg").orElseThrow().contentType());
        assertTrue(s.read("bad name.png").isEmpty());
    }

    // ---------- pdf, qr, format ----------
    @Test
    void pdfWriterProducesWellFormedDocument() {
        byte[] pdf = new SimplePdfWriter().write(List.of("Halo (dunia) \\ é", "Baris 2"));
        String text = new String(pdf, StandardCharsets.US_ASCII);
        assertTrue(text.startsWith("%PDF-1.4"));
        assertTrue(text.contains("(Halo \\(dunia\\) \\\\ ) Tj"));
        assertTrue(text.contains("(Baris 2) Tj"));
        assertTrue(text.trim().endsWith("%%EOF"));
        int xref = Integer.parseInt(text.substring(text.indexOf("startxref") + 10).split("\n")[0]);
        assertTrue(text.substring(xref).startsWith("xref"));
        assertTrue(text.contains("0000000009 00000 n"));
    }

    @Test
    void qrGeneratorProducesPng() {
        byte[] png = new ZxingQrCodeGenerator().png("DELSHARE|PICK|1|#DEL-1532001-99EX", 200);
        assertEquals((byte) 0x89, png[0]);
        assertEquals('P', png[1]);
        assertThrows(DomainException.class, () -> new ZxingQrCodeGenerator().png("x".repeat(5000), 200));
    }

    @Test
    void formatters() {
        assertEquals("5 Desember 2026", Formatters.date(LocalDate.of(2026, 12, 5)));
        assertEquals("-", Formatters.date(null));
        assertEquals("09:05", Formatters.time(LocalTime.of(9, 5, 30)));
        assertEquals("-", Formatters.time(null));
        LocalDateTime now = LocalDateTime.of(2026, 12, 8, 12, 0);
        assertEquals("baru saja", Formatters.ago(now, now));
        assertEquals("baru saja", Formatters.ago(now.plusMinutes(5), now));
        assertEquals("5 menit lalu", Formatters.ago(now.minusMinutes(5), now));
        assertEquals("3 jam lalu", Formatters.ago(now.minusHours(3), now));
        assertEquals("2 hari lalu", Formatters.ago(now.minusDays(2), now));
        LocalDate today = LocalDate.of(2026, 12, 8);
        assertEquals("Hari ini", Formatters.dayLabel(today, today));
        assertEquals("Kemarin", Formatters.dayLabel(today.minusDays(1), today));
        assertEquals("1 Desember 2026", Formatters.dayLabel(today.minusDays(7), today));
        assertEquals("★★★", Formatters.stars(3));
        assertEquals("", Formatters.stars(-1));
        assertEquals("Terlambat 2 hari", Formatters.daysLeft(-2));
        assertEquals("Hari ini", Formatters.daysLeft(0));
        assertEquals("3 hari", Formatters.daysLeft(3));
    }

    @Test
    void jsonTopLevelNumberAndTokenSignerBranches() {
        assertEquals(12.0, Json.parse("12"));
        Fx.MutableClock clock = new Fx.MutableClock(Instant.parse("2026-12-08T00:00:00Z"));
        TokenSigner s = new TokenSigner("rahasia", clock);
        assertEquals(Optional.empty(), s.verify("1.2.3." + sign(s, "1.2.3")));
        assertThrows(IllegalStateException.class, () -> new TokenSigner("x", clock, "Bogus").issue(1, Duration.ofDays(1)));
    }
}
