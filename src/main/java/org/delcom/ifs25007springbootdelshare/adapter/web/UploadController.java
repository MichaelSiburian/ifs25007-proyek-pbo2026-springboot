package org.delcom.ifs25007springbootdelshare.adapter.web;

import org.delcom.ifs25007springbootdelshare.domain.port.IFileStorage;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/** Melayani berkas unggahan dari database di /uploads/{nama}. Nama berkas acak (UUID), jadi aman di-cache lama. */
@RestController
public class UploadController {

    private final IFileStorage storage;

    public UploadController(IFileStorage storage) {
        this.storage = storage;
    }

    @GetMapping("/uploads/{name}")
    public ResponseEntity<byte[]> get(@PathVariable String name) {
        return storage.read(name)
                .map(file -> ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(file.contentType()))
                        .header("Cache-Control", "public, max-age=31536000, immutable")
                        .header("X-Content-Type-Options", "nosniff")
                        .header("Content-Disposition", inline(file.contentType()) ? "inline" : "attachment")
                        .body(file.data()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private static boolean inline(String contentType) {
        return contentType.startsWith("image/") || contentType.equals("application/pdf")
                || contentType.startsWith("text/plain");
    }
}
