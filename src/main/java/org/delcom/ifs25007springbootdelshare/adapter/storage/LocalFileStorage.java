package org.delcom.ifs25007springbootdelshare.adapter.storage;

import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.domain.port.IFileStorage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.UUID;

/** Menyimpan unggahan di folder lokal dan melayaninya lewat /uploads/**. */
public class LocalFileStorage implements IFileStorage {

    public static final String PUBLIC_PREFIX = "/uploads/";

    private final Path root;

    public LocalFileStorage(Path root) {
        this.root = root.toAbsolutePath().normalize();
    }

    @Override
    public String store(String originalName, byte[] data) {
        String ext = extension(originalName);
        String name = UUID.randomUUID() + (ext.isEmpty() ? "" : "." + ext);
        try {
            Files.createDirectories(root);
            Files.write(root.resolve(name), data);
        } catch (IOException e) {
            throw new DomainException("Berkas gagal disimpan.", e);
        }
        return PUBLIC_PREFIX + name;
    }

    @Override
    public void delete(String publicPath) {
        if (publicPath == null || !publicPath.startsWith(PUBLIC_PREFIX)) {
            return;
        }
        Path target = root.resolve(publicPath.substring(PUBLIC_PREFIX.length())).normalize();
        if (!target.startsWith(root)) {
            return;
        }
        try {
            Files.deleteIfExists(target);
        } catch (IOException e) {
            throw new DomainException("Berkas gagal dihapus.", e);
        }
    }

    private static String extension(String name) {
        int dot = name == null ? -1 : name.lastIndexOf('.');
        String ext = dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
        return ext.matches("[a-z0-9]{1,5}") ? ext : "";
    }
}
