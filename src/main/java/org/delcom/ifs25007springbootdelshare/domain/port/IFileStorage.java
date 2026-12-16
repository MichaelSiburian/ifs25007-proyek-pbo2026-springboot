package org.delcom.ifs25007springbootdelshare.domain.port;

import java.util.Optional;

/** Penyimpanan berkas unggahan; mengembalikan path publik (/uploads/...). */
public interface IFileStorage {

    String store(String originalName, byte[] data);

    /** Membaca berkas berdasarkan nama (bagian setelah /uploads/); kosong bila tidak ada. */
    Optional<StoredFile> read(String name);

    void delete(String publicPath);
}
