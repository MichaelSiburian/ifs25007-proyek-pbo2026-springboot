package org.delcom.ifs25007springbootdelshare.config;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class GoogleIdentityConfigTest {

    @Test
    void googleIdentityFollowsFirebaseSettings() {
        AppConfig cfg = new AppConfig();
        assertTrue(cfg.googleIdentity("proyek", "key", "", "", cfg.clock()).enabled());
        assertFalse(cfg.googleIdentity("", "", "", "", cfg.clock()).enabled());
    }
}
