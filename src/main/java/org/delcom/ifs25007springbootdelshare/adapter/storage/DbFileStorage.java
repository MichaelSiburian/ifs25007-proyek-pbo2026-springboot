package org.delcom.ifs25007springbootdelshare.adapter.storage;

import org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc.Jdbc;
import org.delcom.ifs25007springbootdelshare.domain.port.IFileStorage;
import org.delcom.ifs25007springbootdelshare.domain.port.StoredFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** Menyimpan unggahan di tabel file_blobs; dilayani lewat /uploads/{nama} oleh UploadController. */
public class DbFileStorage implements IFileStorage {

    public static final String PUBLIC_PREFIX = "/uploads/";

    private static final Pattern VALID_NAME = Pattern.compile("[A-Za-z0-9._-]{1,80}");
    private static final Map<String, String> TYPES = Map.ofEntries(
            Map.entry("jpg", "image/jpeg"), Map.entry("jpeg", "image/jpeg"), Map.entry("png", "image/png"),
            Map.entry("webp", "image/webp"), Map.entry("gif", "image/gif"), Map.entry("pdf", "application/pdf"),
            Map.entry("txt", "text/plain; charset=UTF-8"), Map.entry("doc", "application/msword"),
            Map.entry("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
            Map.entry("xls", "application/vnd.ms-excel"),
            Map.entry("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"),
            Map.entry("ppt", "application/vnd.ms-powerpoint"),
            Map.entry("pptx", "application/vnd.openxmlformats-officedocument.presentationml.presentation"));

    private final Jdbc jdbc;
    private final Clock clock;

    public DbFileStorage(Jdbc jdbc, Clock clock) {
        this.jdbc = jdbc;
        this.clock = clock;
    }

    @Override
    public String store(String originalName, byte[] data) {
        String ext = extension(originalName);
        String name = UUID.randomUUID() + (ext.isEmpty() ? "" : "." + ext);
        put(name, data);
        return PUBLIC_PREFIX + name;
    }

    @Override
    public Optional<StoredFile> read(String name) {
        return jdbc.queryOne("select content_type, data from file_blobs where name = ?",
                rs -> new StoredFile(rs.getString(1), rs.getBytes(2)), name);
    }

    @Override
    public void delete(String publicPath) {
        if (publicPath == null || !publicPath.startsWith(PUBLIC_PREFIX)) {
            return;
        }
        jdbc.update("delete from file_blobs where name = ?", publicPath.substring(PUBLIC_PREFIX.length()));
    }

    /**
     * Memasukkan berkas dari folder unggahan lama (mis. ./data/uploads) ke database dengan nama yang sama,
     * sehingga path /uploads/... yang sudah tersimpan di data lama tetap berfungsi. Aman diulang.
     *
     * @return jumlah berkas yang baru dimasukkan
     */
    public int importDirectory(Path dir) throws IOException {
        if (!Files.isDirectory(dir)) {
            return 0;
        }
        int imported = 0;
        List<Path> files;
        try (Stream<Path> listing = Files.list(dir)) {
            files = listing.filter(Files::isRegularFile).toList();
        }
        for (Path file : files) {
            String name = file.getFileName().toString();
            if (VALID_NAME.matcher(name).matches() && !exists(name)) {
                put(name, Files.readAllBytes(file));
                imported++;
            }
        }
        return imported;
    }

    private boolean exists(String name) {
        return jdbc.queryOne("select 1 from file_blobs where name = ?", rs -> 1, name).isPresent();
    }

    private void put(String name, byte[] data) {
        jdbc.update("insert into file_blobs (name, content_type, size_bytes, data, created_at) values (?, ?, ?, ?, ?)",
                name, contentType(name), data.length, data, LocalDateTime.now(clock));
    }

    static String contentType(String name) {
        return TYPES.getOrDefault(extension(name), "application/octet-stream");
    }

    private static String extension(String name) {
        int dot = name == null ? -1 : name.lastIndexOf('.');
        String ext = dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
        return ext.matches("[a-z0-9]{1,5}") ? ext : "";
    }
}
