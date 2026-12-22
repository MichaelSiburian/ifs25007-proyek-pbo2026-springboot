package org.delcom.ifs25007springbootdelshare.adapter.academic;

import org.delcom.ifs25007springbootdelshare.domain.academic.CurriculumEntry;
import org.delcom.ifs25007springbootdelshare.domain.port.ICurriculumCatalog;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Collections;
import java.util.Optional;
import java.util.TreeMap;

/**
 * Katalog kurikulum dari berkas yang dibundel di {@code academic/} (daftar berkas ada di {@code academic/index.txt}).
 * Tidak memakai database. Berkas dipakai apa adanya; hanya berkas yang bentuknya tidak dapat dibaca (tidak ada blok
 * semester, urutan semester salah, atau baris tidak dikenal) yang ditandai "belum tersedia" beserta alasannya.
 */
public class ClasspathCurriculumCatalog implements ICurriculumCatalog {

    static final String INDEX = "academic/index.txt";

    private final Map<String, CurriculumEntry> entries;

    /** @param files nama berkas menjadi isi berkas */
    public ClasspathCurriculumCatalog(Map<String, String> files) {
        Map<String, CurriculumEntry> built = new TreeMap<>();
        files.forEach((file, content) -> {
            String slug = ICurriculumCatalog.slug(baseName(file));
            built.put(slug, entry(slug, content));
        });
        this.entries = Collections.unmodifiableMap(built);
    }

    private static String baseName(String file) {
        int dot = file.lastIndexOf('.');
        return dot < 0 ? file : file.substring(0, dot);
    }

    /** Membaca berkas yang dibundel di classpath. */
    public static ClasspathCurriculumCatalog bundled() {
        Map<String, String> files = new LinkedHashMap<>();
        for (String name : read(INDEX).lines().toList()) {
            files.put(name, read("academic/" + name));
        }
        return new ClasspathCurriculumCatalog(files);
    }

    @Override
    public Optional<CurriculumEntry> find(String prodi) {
        return Optional.ofNullable(entries.get(ICurriculumCatalog.slug(prodi)));
    }

    @Override
    public List<CurriculumEntry> all() {
        return List.copyOf(entries.values());
    }

    private static CurriculumEntry entry(String slug, String content) {
        try {
            return CurriculumEntry.valid(slug, CurriculumParser.parse(content));
        } catch (CurriculumParser.InvalidCurriculum e) {
            return CurriculumEntry.invalid(slug, "belum tersedia: " + e.getMessage());
        }
    }

    private static String read(String path) {
        return read(ClasspathCurriculumCatalog.class.getClassLoader(), path);
    }

    static String read(ClassLoader loader, String path) {
        try (InputStream in = loader.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Berkas kurikulum tidak ditemukan di classpath: " + path);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
