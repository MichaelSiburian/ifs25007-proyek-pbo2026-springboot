package org.delcom.ifs25007springbootdelshare.adapter.security;

import org.delcom.ifs25007springbootdelshare.adapter.json.MiniJson;
import org.delcom.ifs25007springbootdelshare.domain.entity.GoogleProfile;
import org.delcom.ifs25007springbootdelshare.domain.port.IGoogleIdentity;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.PublicKey;
import java.security.Signature;
import java.security.cert.CertificateFactory;
import java.time.Clock;
import java.time.Duration;
import java.util.Base64;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Memverifikasi ID token Firebase Authentication (login Google lewat Firebase) tanpa pustaka tambahan, mengikuti
 * aturan resmi Firebase: tanda tangan RS256 dicek dengan sertifikat publik Google, lalu iss/aud/exp/iat/sub dicocokkan
 * dengan project ID, penyedia masuk harus google.com, dan email harus terverifikasi.
 */
public class FirebaseIdTokenVerifier implements IGoogleIdentity {

    static final String CERTS_URL =
            "https://www.googleapis.com/robot/v1/metadata/x509/securetoken@system.gserviceaccount.com";
    private static final long DEFAULT_KEY_TTL_SECONDS = 3600;
    private static final long CLOCK_SKEW_SECONDS = 60;
    private static final Pattern MAX_AGE = Pattern.compile("max-age=(\\d+)");

    private final HttpClient client;
    private final String certsUrl;
    private final String projectId;
    private final String apiKey;
    private final String authDomain;
    private final String appId;
    private final Clock clock;
    private Map<String, PublicKey> keys = Map.of();
    private long keysValidUntil;

    public FirebaseIdTokenVerifier(HttpClient client, String projectId, String apiKey, String authDomain,
            String appId, Clock clock) {
        this(client, CERTS_URL, projectId, apiKey, authDomain, appId, clock);
    }

    FirebaseIdTokenVerifier(HttpClient client, String certsUrl, String projectId, String apiKey, String authDomain,
            String appId, Clock clock) {
        this.client = client;
        this.certsUrl = certsUrl;
        this.projectId = projectId == null ? "" : projectId.trim();
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        String domain = authDomain == null ? "" : authDomain.trim();
        this.authDomain = domain.isEmpty() ? this.projectId + ".firebaseapp.com" : domain;
        this.appId = appId == null ? "" : appId.trim();
        this.clock = clock;
    }

    @Override
    public boolean enabled() {
        return !projectId.isEmpty() && !apiKey.isEmpty();
    }

    @Override
    public String webConfig() {
        if (!enabled()) {
            return "{}";
        }
        return "{\"apiKey\":" + MiniJson.quote(apiKey) + ",\"authDomain\":" + MiniJson.quote(authDomain)
                + ",\"projectId\":" + MiniJson.quote(projectId)
                + (appId.isEmpty() ? "" : ",\"appId\":" + MiniJson.quote(appId)) + "}";
    }

    @Override
    public Optional<GoogleProfile> verify(String idToken) {
        if (!enabled() || idToken == null || idToken.isBlank() || idToken.length() > 4096) {
            return Optional.empty();
        }
        return check(idToken, this::publicKey, clock.instant().getEpochSecond());
    }

    /** Memeriksa tanda tangan dan klaim token; dipisah dari jaringan agar bisa diuji dengan kunci buatan sendiri. */
    Optional<GoogleProfile> check(String idToken, Function<String, PublicKey> keyById, long nowEpochSeconds) {
        try {
            String[] part = idToken.split("\\.", -1);
            if (part.length != 3) {
                return Optional.empty();
            }
            Map<?, ?> header = jsonPart(part[0]);
            if (!"RS256".equals(text(header.get("alg")))) {
                return Optional.empty();
            }
            PublicKey key = keyById.apply(text(header.get("kid")));
            if (key == null) {
                return Optional.empty();
            }
            Signature sig = Signature.getInstance("SHA256withRSA");
            sig.initVerify(key);
            sig.update((part[0] + "." + part[1]).getBytes(StandardCharsets.US_ASCII));
            if (!sig.verify(Base64.getUrlDecoder().decode(part[2]))) {
                return Optional.empty();
            }
            return fromClaims(jsonPart(part[1]), projectId, nowEpochSeconds);
        } catch (GeneralSecurityException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    /** Menyaring klaim token Firebase terhadap project ID; kosong bila ada yang tidak sah. */
    static Optional<GoogleProfile> fromClaims(Map<?, ?> claims, String projectId, long now) {
        boolean issuerOk = ("https://securetoken.google.com/" + projectId).equals(text(claims.get("iss")));
        boolean audienceOk = projectId.equals(text(claims.get("aud")));
        long exp = number(claims.get("exp"));
        long iat = number(claims.get("iat"));
        boolean timeOk = exp > now && iat > 0 && iat <= now + CLOCK_SKEW_SECONDS;
        String subject = text(claims.get("sub")).trim();
        String provider = claims.get("firebase") instanceof Map<?, ?> f ? text(f.get("sign_in_provider")) : "";
        boolean emailVerified = "true".equalsIgnoreCase(text(claims.get("email_verified")));
        String email = text(claims.get("email")).trim().toLowerCase(Locale.ROOT);
        if (!issuerOk || !audienceOk || !timeOk || subject.isEmpty() || !"google.com".equals(provider)
                || !emailVerified || email.isEmpty()) {
            return Optional.empty();
        }
        String name = text(claims.get("name")).trim();
        int at = email.indexOf('@');
        return Optional.of(new GoogleProfile(subject, email,
                name.isEmpty() ? (at < 0 ? email : email.substring(0, at)) : name, text(claims.get("picture"))));
    }

    /** Kunci publik untuk kid tertentu; sertifikat Google diambil ulang bila sudah lewat masa berlakunya. */
    private synchronized PublicKey publicKey(String kid) {
        long now = clock.instant().getEpochSecond();
        if (keys.isEmpty() || now >= keysValidUntil) {
            try {
                refreshKeys(now);
            } catch (IOException | GeneralSecurityException | IllegalArgumentException e) {
                return null;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
        }
        return keys.get(kid);
    }

    private void refreshKeys(long now) throws IOException, InterruptedException, GeneralSecurityException {
        HttpRequest req = HttpRequest.newBuilder(URI.create(certsUrl)).timeout(Duration.ofSeconds(8)).GET().build();
        HttpResponse<String> res = client.send(req, HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200 || !(MiniJson.parse(res.body()) instanceof Map<?, ?> pems)) {
            throw new IOException("Sertifikat Firebase tidak dapat diambil");
        }
        CertificateFactory factory = CertificateFactory.getInstance("X.509");
        Map<String, PublicKey> fresh = new HashMap<>();
        for (Map.Entry<?, ?> e : pems.entrySet()) {
            fresh.put(String.valueOf(e.getKey()), factory.generateCertificate(
                    new ByteArrayInputStream(text(e.getValue()).getBytes(StandardCharsets.US_ASCII))).getPublicKey());
        }
        Matcher age = MAX_AGE.matcher(res.headers().firstValue("cache-control").orElse(""));
        keys = Map.copyOf(fresh);
        keysValidUntil = now + (age.find() ? Long.parseLong(age.group(1)) : DEFAULT_KEY_TTL_SECONDS);
    }

    private static Map<?, ?> jsonPart(String base64Url) {
        Object parsed = MiniJson.parse(new String(Base64.getUrlDecoder().decode(base64Url), StandardCharsets.UTF_8));
        if (parsed instanceof Map<?, ?> map) {
            return map;
        }
        throw new IllegalArgumentException("Bagian token bukan objek JSON");
    }

    private static long number(Object o) {
        return o instanceof Number n ? n.longValue() : -1;
    }

    private static String text(Object o) {
        return o == null ? "" : String.valueOf(o);
    }
}
