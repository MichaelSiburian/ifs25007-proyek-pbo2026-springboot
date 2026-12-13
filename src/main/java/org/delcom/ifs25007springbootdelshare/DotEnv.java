package org.delcom.ifs25007springbootdelshare;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Membaca berkas .env (KEY=VALUE) ke System properties agar bisa dipakai placeholder Spring. */
public final class DotEnv {

    private DotEnv() {}

    /** Memuat berkas bila ada; nilai yang sudah diset di environment/System properties tidak ditimpa. */
    public static int load(Path file) {
        if (!Files.isRegularFile(file)) {
            return 0;
        }
        List<String> lines;
        try {
            lines = Files.readAllLines(file);
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membaca " + file, e);
        }
        int loaded = 0;
        for (String raw : lines) {
            String line = raw.trim();
            int eq = line.indexOf('=');
            if (line.isEmpty() || line.startsWith("#") || eq <= 0) {
                continue;
            }
            String key = line.substring(0, eq).trim();
            if (System.getenv(key) == null && System.getProperty(key) == null) {
                System.setProperty(key, unquote(line.substring(eq + 1).trim()));
                loaded++;
            }
        }
        return loaded;
    }

    private static String unquote(String v) {
        if (v.length() >= 2 && (v.startsWith("\"") && v.endsWith("\"") || v.startsWith("'") && v.endsWith("'"))) {
            return v.substring(1, v.length() - 1);
        }
        return v;
    }
}
