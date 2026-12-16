package org.delcom.ifs25007springbootdelshare.adapter.web;

import static org.junit.jupiter.api.Assertions.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.delcom.ifs25007springbootdelshare.domain.port.IFileStorage;
import org.delcom.ifs25007springbootdelshare.domain.port.StoredFile;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

class UploadControllerTest {

    private final Map<String, StoredFile> files = new HashMap<>();
    private final UploadController controller = new UploadController(new IFileStorage() {
        @Override
        public String store(String originalName, byte[] data) {
            return null;
        }

        @Override
        public Optional<StoredFile> read(String name) {
            return Optional.ofNullable(files.get(name));
        }

        @Override
        public void delete(String publicPath) {}
    });

    private String disposition(String name, String type) {
        files.put(name, new StoredFile(type, new byte[] {1, 2}));
        ResponseEntity<byte[]> r = controller.get(name);
        assertEquals(HttpStatus.OK, r.getStatusCode());
        assertArrayEquals(new byte[] {1, 2}, r.getBody());
        assertEquals("nosniff", r.getHeaders().getFirst("X-Content-Type-Options"));
        assertEquals("public, max-age=31536000, immutable", r.getHeaders().getFirst("Cache-Control"));
        assertTrue(r.getHeaders().getContentType().toString().startsWith(type.split(";")[0]));
        return r.getHeaders().getFirst("Content-Disposition");
    }

    @Test
    void imagesPdfAndTextAreInlineOthersAreDownloads() {
        assertEquals("inline", disposition("a.png", "image/png"));
        assertEquals("inline", disposition("b.pdf", "application/pdf"));
        assertEquals("inline", disposition("c.txt", "text/plain; charset=UTF-8"));
        assertEquals("attachment", disposition("d.docx",
                "application/vnd.openxmlformats-officedocument.wordprocessingml.document"));
    }

    @Test
    void missingFileIsNotFound() {
        assertEquals(HttpStatus.NOT_FOUND, controller.get("hilang.png").getStatusCode());
    }
}
