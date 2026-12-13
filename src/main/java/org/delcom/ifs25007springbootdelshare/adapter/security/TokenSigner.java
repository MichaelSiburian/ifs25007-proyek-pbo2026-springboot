package org.delcom.ifs25007springbootdelshare.adapter.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Duration;
import java.util.Base64;
import java.util.Optional;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** Token "ingat saya" bertanda tangan HMAC-SHA256: userId.kedaluwarsa.tandaTangan. */
public class TokenSigner {

    private static final String ALGORITHM = "HmacSHA256";

    private final byte[] secret;
    private final Clock clock;
    private final String algorithm;

    public TokenSigner(String secret, Clock clock) {
        this(secret, clock, ALGORITHM);
    }

    public TokenSigner(String secret, Clock clock, String algorithm) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.clock = clock;
        this.algorithm = algorithm;
    }

    public String issue(Integer userId, Duration validFor) {
        String payload = userId + "." + (clock.millis() + validFor.toMillis());
        return payload + "." + sign(payload);
    }

    /** Mengembalikan id pengguna bila tanda tangan benar dan token belum kedaluwarsa. */
    public Optional<Integer> verify(String token) {
        if (token == null) {
            return Optional.empty();
        }
        int cut = token.lastIndexOf('.');
        if (cut < 0) {
            return Optional.empty();
        }
        String payload = token.substring(0, cut);
        boolean valid = MessageDigest.isEqual(sign(payload).getBytes(StandardCharsets.UTF_8),
                token.substring(cut + 1).getBytes(StandardCharsets.UTF_8));
        String[] parts = payload.split("\\.");
        if (!valid || parts.length != 2) {
            return Optional.empty();
        }
        try {
            return Long.parseLong(parts[1]) > clock.millis() ? Optional.of(Integer.valueOf(parts[0]))
                    : Optional.empty();
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private String sign(String payload) {
        try {
            Mac mac = Mac.getInstance(algorithm);
            mac.init(new SecretKeySpec(secret, algorithm));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(
                    mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (java.security.GeneralSecurityException e) {
            throw new IllegalStateException("HMAC tidak tersedia", e);
        }
    }
}
