package org.delcom.ifs25007springbootdelshare.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.core.io.ClassPathResource;

/** Menjaga agar kompresi respons (gzip) untuk teks tetap aktif: berpengaruh besar pada skor Performance. */
class CompressionConfigTest {

    @Test
    void textResponsesAreCompressed() {
        YamlPropertiesFactoryBean yaml = new YamlPropertiesFactoryBean();
        yaml.setResources(new ClassPathResource("application.yaml"));
        Properties p = yaml.getObject();

        assertEquals("true", p.getProperty("server.compression.enabled"));
        String types = p.getProperty("server.compression.mime-types");
        for (String t : new String[] {"text/html", "text/css", "text/javascript", "application/javascript",
            "application/json"}) {
            assertTrue(types.contains(t), "mime-types harus memuat " + t);
        }
    }
}
