package org.delcom.ifs25007springbootdelshare.adapter.security;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.Base64;
import org.junit.jupiter.api.Test;

class FirebaseVerifierEdgeTest {

    @Test
    void missingProjectIdOrApiKeyDisablesLogin() {
        assertFalse(new FirebaseIdTokenVerifier(null, null, "key", "", "", Clock.systemUTC()).enabled());
        assertFalse(new FirebaseIdTokenVerifier(null, "proyek", null, "", "", Clock.systemUTC()).enabled());
    }

    @Test
    void rejectsTokenWhoseHeaderIsNotAJsonObject() {
        var verifier = new FirebaseIdTokenVerifier(null, "proyek", "key", "", "", Clock.systemUTC());
        String header = Base64.getUrlEncoder().withoutPadding()
                .encodeToString("[1]".getBytes(StandardCharsets.UTF_8));
        assertTrue(verifier.check(header + ".b.c", kid -> null, 0).isEmpty());
    }
}
