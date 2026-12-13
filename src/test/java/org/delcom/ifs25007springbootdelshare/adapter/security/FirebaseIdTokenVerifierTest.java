package org.delcom.ifs25007springbootdelshare.adapter.security;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25007springbootdelshare.adapter.json.MiniJson;
import org.delcom.ifs25007springbootdelshare.domain.entity.GoogleProfile;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.cert.CertificateFactory;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class FirebaseIdTokenVerifierTest {

    private static final String PROJECT = "delshare-test";
    private static final long NOW = 1_800_000_000L;
    private static final Clock CLOCK = Clock.fixed(Instant.ofEpochSecond(NOW), ZoneOffset.UTC);

    /** Pasangan kunci uji (RSA 2048) dan sertifikatnya; hanya dipakai untuk menandatangani token uji. */
    private static final String CERT_PEM =
            "-----BEGIN CERTIFICATE-----\n" +
            "MIIC/zCCAeegAwIBAgIUbEgFvx2q1i3rNC2Kf1Kn6purRtcwDQYJKoZIhvcNAQEL\n" +
            "BQAwDzENMAsGA1UEAwwEdGVzdDAeFw0yNjEyMTMwNjMzNDBaFw0zNjEyMTAwNjMz\n" +
            "NDBaMA8xDTALBgNVBAMMBHRlc3QwggEiMA0GCSqGSIb3DQEBAQUAA4IBDwAwggEK\n" +
            "AoIBAQCd/iJOBGl012qiu9VtjIpeuMabL40n480bK2SxRTRqYOU4OSZBXOMM0RQj\n" +
            "XKt07W3qoy3rj6nB9pP2+y0Gxkh3EgvpxBeh8S7oJISwgyYpL69lwDTxVcSLi/3U\n" +
            "8A8UVjjJItEq+lhpvm9sfwxNZfqOC5BwYOFRXblYHuJkNQk64MfV95sWnjZev3Zb\n" +
            "tY2rSiiISvuo7cusBJD9aeVYIBR5l8ETcRIm0fytP8xEPy1zZ5elCz4xs3+uedCc\n" +
            "JgetlR1QzjHskyLTljFJDP2PvC1EW8A+qd0Dqyoj0a09sAYVID5H32e5erGRQ937\n" +
            "juLLezm7P++5FNu7JMUIXsOqaAsrAgMBAAGjUzBRMB0GA1UdDgQWBBRo95fwWW3C\n" +
            "nhmYOzwByIgvXzSa+zAfBgNVHSMEGDAWgBRo95fwWW3CnhmYOzwByIgvXzSa+zAP\n" +
            "BgNVHRMBAf8EBTADAQH/MA0GCSqGSIb3DQEBCwUAA4IBAQB2qRGGiX4SMxOJr7nV\n" +
            "dn9y9V93wX4i7c85LaJGYMwIU+ptGiQq4BqpxVFR2SA7Nc7QCO0uIvydHjhzEfwL\n" +
            "SWYXFuaZw17K7z3xERdyV5aU0L32Sj8cLdVPLdd8K/o6gyPUp4h2evpMn7x0jNQG\n" +
            "zNwGmEtUQ25s8sW+XTeOwuV7K+zXk1S4bU0DtnxjPntVxiTx/E4tiOBk2mPn9UAD\n" +
            "kXC3Fx8uJyMqZu96b5UFq0x4uZcPL++uFrmSdr1oJNb/BULBWCrtPaP5Qr7fEJj9\n" +
            "aA7vbGbox8HHD9o9yuBrl31f+CBJKwhKk+Sdu0WkqBOnWhr8DZoJYT6fK7T5s6pM\n" +
            "CbsY\n" +
            "-----END CERTIFICATE-----\n";
    private static final String KEY_PEM =
            "-----BEGIN PRIVATE KEY-----\n" +
            "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQCd/iJOBGl012qi\n" +
            "u9VtjIpeuMabL40n480bK2SxRTRqYOU4OSZBXOMM0RQjXKt07W3qoy3rj6nB9pP2\n" +
            "+y0Gxkh3EgvpxBeh8S7oJISwgyYpL69lwDTxVcSLi/3U8A8UVjjJItEq+lhpvm9s\n" +
            "fwxNZfqOC5BwYOFRXblYHuJkNQk64MfV95sWnjZev3ZbtY2rSiiISvuo7cusBJD9\n" +
            "aeVYIBR5l8ETcRIm0fytP8xEPy1zZ5elCz4xs3+uedCcJgetlR1QzjHskyLTljFJ\n" +
            "DP2PvC1EW8A+qd0Dqyoj0a09sAYVID5H32e5erGRQ937juLLezm7P++5FNu7JMUI\n" +
            "XsOqaAsrAgMBAAECggEAB3E+Y3IbbPNtegSix/ohVddFam+sf2RgjTbs6NmA38FN\n" +
            "uulyRGJK7cJ2542IzsVqcphE5FOhpFnoXBo2jkWj3zwHOff7Qa0kpQR8svs9PnPD\n" +
            "wuVxeQGDHyxf2iUuyKn2cH8b3vbpAvODYyx+7gcaQjuy46BPV4UJ4z1H3n7jFEC0\n" +
            "YWtHYKI7UN4f73+pmMhCYSwiC6QkMkK99+UCPAqceNWMExvVtBZC3yASR8TuxLjU\n" +
            "lqfPuQWNc1LCR/WiYISVttz6FCvCNBUUWq8RcoVJjYm0Eu0w3VZniZntWn6sTwSk\n" +
            "Z5mSiKEJKNYwobGgNGK+NFrs9kSLIjWXgd+fWj9H3QKBgQDfSUnN91vdjZS1K/id\n" +
            "3Wqku3oQklQO5PJqpIri6CITZ101xBo4wAIpZCrCHjdXr4aRI8L43r4Ts80Ax2ZT\n" +
            "kScSmt0ya6c80ivuVVi9iDgWswXCWSet3n9aUhd9muPRRlMlm0V3rqU24MKoEjj9\n" +
            "IAMbk7Ca8+QHwvZI4AZU7PvAJQKBgQC1I+e2fbplt6Gg6ziN+OwsynctMofItoTU\n" +
            "E0WvsGU6w13O6FrxH9T0y9EFrxKHcco5JSJtFgrDYKPqoACecQPy9RJ2chr7Zjaa\n" +
            "7R461tkJodukXo42LXR9vOcJsN1qXF7FwgLsDyBZdhxyYu+a5it9FJnZmS9wt1gR\n" +
            "M9HUCtXVDwKBgB63vmePeBvqtmKWQgW1yE4RXKGa/+VsqczyBglhVg7FUZVr/Q+B\n" +
            "msqG9TrvXT268BBXkyMZwZyER9erlvA4L9/nXjbpiIBdiZ2oMCUi8FRvHIO4MDVD\n" +
            "PtH2KTUmceEAg7/QtKXaaPA7y4vDtgNcvBC3KLyogN5we+FasIROdfPhAoGAOUFH\n" +
            "HXSyNTKM4RtYfe+fXy0D7IJbTwL6CzqoPTcpWCCmhx8El9Cy9El0ITLMTYmXHOby\n" +
            "8b4U2tqyFRhL+cjJMcNq+YtpoesV+XRXqMt+QMArd9H3a4KEnrXV5UdFRTg7MJD5\n" +
            "cXn6hKyDo1hIWhLEzj1zv8bequcY7B8QBNED89sCgYEAxc1G9Ls+55cngVwDPKoD\n" +
            "bv792OZf4tMWHx1Q7CgzQx6aEoy0k1GVhjPNrNvyhimsjZHBTPbx64zwOSZxO412\n" +
            "IVTW1hQCZZNdNRR0l5E3qYFmPrqIhDmuUoENOKtsBPVNuRse3PqR964t9nevB7DU\n" +
            "Y9kKTufRqpI83o2kiTMti/w=\n" +
            "-----END PRIVATE KEY-----\n";

    private static PrivateKey privateKey() throws Exception {
        String b64 = KEY_PEM.replaceAll("-----[A-Z ]+-----|\\s", "");
        return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(b64)));
    }

    private static PublicKey publicKey() throws Exception {
        return CertificateFactory.getInstance("X.509")
                .generateCertificate(new java.io.ByteArrayInputStream(CERT_PEM.getBytes(StandardCharsets.US_ASCII)))
                .getPublicKey();
    }

    private static String b64(String json) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(json.getBytes(StandardCharsets.UTF_8));
    }

    private static Map<String, Object> claims() {
        Map<String, Object> m = new HashMap<>();
        m.put("iss", "https://securetoken.google.com/" + PROJECT);
        m.put("aud", PROJECT);
        m.put("sub", "uid123");
        m.put("email", "Bos@Students.Del.ac.id");
        m.put("email_verified", Boolean.TRUE);
        m.put("name", "Bos Sinaga");
        m.put("picture", "https://lh3.googleusercontent.com/a/x");
        m.put("exp", Double.valueOf(NOW + 600));
        m.put("iat", Double.valueOf(NOW - 5));
        m.put("firebase", Map.of("sign_in_provider", "google.com"));
        return m;
    }

    private static String token(String header, String payload, byte[] signature) {
        return b64(header) + "." + b64(payload) + "." + Base64.getUrlEncoder().withoutPadding().encodeToString(signature);
    }

    private static String signed(String header, String payload) throws Exception {
        Signature s = Signature.getInstance("SHA256withRSA");
        s.initSign(privateKey());
        s.update((b64(header) + "." + b64(payload)).getBytes(StandardCharsets.US_ASCII));
        return token(header, payload, s.sign());
    }

    private static String json(Map<?, ?> m) {
        StringBuilder sb = new StringBuilder("{");
        m.forEach((k, v) -> {
            if (sb.length() > 1) {
                sb.append(',');
            }
            sb.append(MiniJson.quote(String.valueOf(k))).append(':');
            if (v instanceof Map<?, ?> inner) {
                sb.append(json(inner));
            } else if (v instanceof String str) {
                sb.append(MiniJson.quote(str));
            } else {
                sb.append(v);
            }
        });
        return sb.append('}').toString();
    }

    /** Jam yang bisa dimajukan agar masa berlaku cache sertifikat dapat diuji. */
    private static final class Tick extends Clock {
        long now;

        Tick(long now) {
            this.now = now;
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return Instant.ofEpochSecond(now);
        }
    }

    private static final String HEADER = "{\"alg\":\"RS256\",\"kid\":\"k1\",\"typ\":\"JWT\"}";

    private FirebaseIdTokenVerifier verifier() {
        return new FirebaseIdTokenVerifier(null, PROJECT, "key", "", "", CLOCK);
    }

    @Test
    void acceptsValidTokenAndLowercasesEmail() throws Exception {
        PublicKey pub = publicKey();
        GoogleProfile p = verifier().check(signed(HEADER, json(claims())), kid -> "k1".equals(kid) ? pub : null, NOW)
                .orElseThrow();
        assertEquals("bos@students.del.ac.id", p.email());
        assertEquals("Bos Sinaga", p.name());
        assertEquals("uid123", p.subject());
    }

    @Test
    void rejectsBadSignatureStructureAlgorithmOrUnknownKey() throws Exception {
        PublicKey pub = publicKey();
        var lookup = (java.util.function.Function<String, PublicKey>) kid -> "k1".equals(kid) ? pub : null;
        FirebaseIdTokenVerifier v = verifier();
        assertTrue(v.check("a.b", lookup, NOW).isEmpty());
        assertTrue(v.check(signed("{\"alg\":\"none\",\"kid\":\"k1\"}", json(claims())), lookup, NOW).isEmpty());
        assertTrue(v.check(signed("{\"alg\":\"RS256\",\"kid\":\"lain\"}", json(claims())), lookup, NOW).isEmpty());
        assertTrue(v.check(token(HEADER, json(claims()), new byte[256]), lookup, NOW).isEmpty());
        assertTrue(v.check(token(HEADER, json(claims()), new byte[] {1}), lookup, NOW).isEmpty());
        assertTrue(v.check("[1].b.c", lookup, NOW).isEmpty());
        assertTrue(v.check("!!.b.c", lookup, NOW).isEmpty());
    }

    @Test
    void rejectsWrongIssuerAudienceTimeProviderOrEmail() {
        var wrongIss = claims();
        wrongIss.put("iss", "https://securetoken.google.com/lain");
        assertTrue(FirebaseIdTokenVerifier.fromClaims(wrongIss, PROJECT, NOW).isEmpty());
        var wrongAud = claims();
        wrongAud.put("aud", "lain");
        assertTrue(FirebaseIdTokenVerifier.fromClaims(wrongAud, PROJECT, NOW).isEmpty());
        var expired = claims();
        expired.put("exp", Double.valueOf(NOW - 1));
        assertTrue(FirebaseIdTokenVerifier.fromClaims(expired, PROJECT, NOW).isEmpty());
        var future = claims();
        future.put("iat", Double.valueOf(NOW + 3600));
        assertTrue(FirebaseIdTokenVerifier.fromClaims(future, PROJECT, NOW).isEmpty());
        var noIat = claims();
        noIat.remove("iat");
        assertTrue(FirebaseIdTokenVerifier.fromClaims(noIat, PROJECT, NOW).isEmpty());
        var noSub = claims();
        noSub.put("sub", " ");
        assertTrue(FirebaseIdTokenVerifier.fromClaims(noSub, PROJECT, NOW).isEmpty());
        var password = claims();
        password.put("firebase", Map.of("sign_in_provider", "password"));
        assertTrue(FirebaseIdTokenVerifier.fromClaims(password, PROJECT, NOW).isEmpty());
        var noFirebase = claims();
        noFirebase.remove("firebase");
        assertTrue(FirebaseIdTokenVerifier.fromClaims(noFirebase, PROJECT, NOW).isEmpty());
        var unverified = claims();
        unverified.put("email_verified", Boolean.FALSE);
        assertTrue(FirebaseIdTokenVerifier.fromClaims(unverified, PROJECT, NOW).isEmpty());
        var noEmail = claims();
        noEmail.remove("email");
        assertTrue(FirebaseIdTokenVerifier.fromClaims(noEmail, PROJECT, NOW).isEmpty());
    }

    @Test
    void usesEmailNameWhenGoogleGivesNoName() {
        var c = claims();
        c.remove("name");
        assertEquals("bos", FirebaseIdTokenVerifier.fromClaims(c, PROJECT, NOW).orElseThrow().name());
        c.put("email", "tanpa-at");
        assertEquals("tanpa-at", FirebaseIdTokenVerifier.fromClaims(c, PROJECT, NOW).orElseThrow().name());
    }

    @Test
    void disabledWithoutConfigNeverCallsGoogle() {
        var v = new FirebaseIdTokenVerifier(null, " ", "", null, null, CLOCK);
        assertFalse(v.enabled());
        assertEquals("{}", v.webConfig());
        assertTrue(v.verify("token").isEmpty());
        assertFalse(new FirebaseIdTokenVerifier(null, PROJECT, "", null, null, CLOCK).enabled());
    }

    @Test
    void webConfigContainsFirebaseSettingsWithDefaultAuthDomain() {
        var v = new FirebaseIdTokenVerifier(null, PROJECT, "AIza-x", "", "", CLOCK);
        assertTrue(v.enabled());
        assertEquals("{\"apiKey\":\"AIza-x\",\"authDomain\":\"delshare-test.firebaseapp.com\",\"projectId\":\""
                + PROJECT + "\"}", v.webConfig());
        var full = new FirebaseIdTokenVerifier(null, PROJECT, "k", "auth.example", "1:2:web:3", CLOCK);
        assertTrue(full.webConfig().contains("\"authDomain\":\"auth.example\""));
        assertTrue(full.webConfig().contains("\"appId\":\"1:2:web:3\""));
    }

    @Test
    void verifyRejectsBlankOrOversizedTokens() {
        FirebaseIdTokenVerifier v = verifier();
        assertTrue(v.verify(null).isEmpty());
        assertTrue(v.verify(" ").isEmpty());
        assertTrue(v.verify("x".repeat(4097)).isEmpty());
    }

    @Test
    void verifyFetchesCertificatesOnceAndCachesThem() throws Exception {
        AtomicInteger hits = new AtomicInteger();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        String body = "{\"k1\":" + MiniJson.quote(CERT_PEM) + "}";
        server.createContext("/certs", ex -> {
            hits.incrementAndGet();
            byte[] out = body.getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().add("Cache-Control", "public, max-age=19000");
            ex.sendResponseHeaders(200, out.length);
            ex.getResponseBody().write(out);
            ex.close();
        });
        server.createContext("/tanpa-cache", ex -> {
            hits.incrementAndGet();
            byte[] out = body.getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(200, out.length);
            ex.getResponseBody().write(out);
            ex.close();
        });
        server.createContext("/gagal", ex -> {
            ex.sendResponseHeaders(500, -1);
            ex.close();
        });
        server.createContext("/sampah", ex -> {
            byte[] out = "[]".getBytes(StandardCharsets.UTF_8);
            ex.sendResponseHeaders(200, out.length);
            ex.getResponseBody().write(out);
            ex.close();
        });
        server.start();
        try {
            String base = "http://127.0.0.1:" + server.getAddress().getPort();
            String token = signed(HEADER, json(claims()));
            var v = new FirebaseIdTokenVerifier(HttpClient.newHttpClient(), base + "/certs", PROJECT, "key", "", "",
                    CLOCK);
            assertTrue(v.verify(token).isPresent());
            assertTrue(v.verify(token).isPresent());
            assertEquals(1, hits.get());
            Tick tick = new Tick(NOW);
            var aging = new FirebaseIdTokenVerifier(HttpClient.newHttpClient(), base + "/certs", PROJECT, "key", "",
                    "", tick);
            assertTrue(aging.verify(token).isPresent());
            tick.now += 20_000;
            assertTrue(aging.verify(token).isEmpty());
            assertEquals(3, hits.get());
            var plain = new FirebaseIdTokenVerifier(HttpClient.newHttpClient(), base + "/tanpa-cache", PROJECT, "key",
                    "", "", CLOCK);
            assertTrue(plain.verify(token).isPresent());
            assertEquals(4, hits.get());
            var down = new FirebaseIdTokenVerifier(HttpClient.newHttpClient(), base + "/gagal", PROJECT, "key", "", "",
                    CLOCK);
            assertTrue(down.verify(token).isEmpty());
            var junk = new FirebaseIdTokenVerifier(HttpClient.newHttpClient(), base + "/sampah", PROJECT, "key", "",
                    "", CLOCK);
            assertTrue(junk.verify(token).isEmpty());
            var interrupted = new FirebaseIdTokenVerifier(HttpClient.newHttpClient(), base + "/certs", PROJECT, "key",
                    "", "", CLOCK);
            Thread.currentThread().interrupt();
            assertTrue(interrupted.verify(token).isEmpty());
            assertTrue(Thread.interrupted());
            var unreachable = new FirebaseIdTokenVerifier(HttpClient.newHttpClient(), "http://127.0.0.1:1/x", PROJECT,
                    "key", "", "", CLOCK);
            assertTrue(unreachable.verify(token).isEmpty());
        } finally {
            server.stop(0);
        }
    }
}
