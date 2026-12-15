package org.delcom.ifs25007springbootdelshare.config;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.core.io.ClassPathResource;

/** Menjaga agar cookie sesi JSESSIONID tetap Secure dan HttpOnly secara default. */
class SessionCookieConfigTest {

    @Test
    void sessionCookieIsSecureByDefaultAndCanBeOverriddenByEnvironment() {
        YamlPropertiesFactoryBean yaml = new YamlPropertiesFactoryBean();
        yaml.setResources(new ClassPathResource("application.yaml"));
        Properties p = yaml.getObject();

        assertEquals("${SESSION_COOKIE_SECURE:true}", p.getProperty("server.servlet.session.cookie.secure"));
        assertEquals("true", p.getProperty("server.servlet.session.cookie.http-only"));
        assertEquals("lax", p.getProperty("server.servlet.session.cookie.same-site"));
    }
}
