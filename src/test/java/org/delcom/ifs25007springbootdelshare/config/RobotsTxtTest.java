package org.delcom.ifs25007springbootdelshare.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;

/** robots.txt harus berupa berkas statis text/plain yang valid (bukan HTML aplikasi) dan tidak memblokir indeks. */
class RobotsTxtTest {

    private static final ClassPathResource ROBOTS = new ClassPathResource("META-INF/resources/robots.txt");

    @Test
    void robotsTxtExistsAndIsServedAsPlainText() {
        assertTrue(ROBOTS.exists(), "robots.txt harus ada di META-INF/resources");
        assertEquals(MediaType.TEXT_PLAIN, MediaTypeFactory.getMediaType(ROBOTS).orElseThrow());
    }

    @Test
    void robotsTxtAllowsCrawlingAndIsNotHtml() throws IOException {
        String body = new String(ROBOTS.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        List<String> lines = body.lines().map(String::trim).filter(l -> !l.isEmpty()).toList();

        assertTrue(lines.contains("User-agent: *"));
        assertTrue(lines.contains("Allow: /"));
        assertFalse(lines.contains("Disallow: /"), "robots.txt tidak boleh memblokir seluruh situs");
        assertFalse(body.contains("<"), "robots.txt tidak boleh berisi markup HTML");
    }
}
