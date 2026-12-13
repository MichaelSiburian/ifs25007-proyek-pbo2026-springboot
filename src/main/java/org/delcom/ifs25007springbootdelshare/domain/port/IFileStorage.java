package org.delcom.ifs25007springbootdelshare.domain.port;

/** Penyimpanan berkas unggahan; mengembalikan path publik (/uploads/...). */
public interface IFileStorage {

    String store(String originalName, byte[] data);

    void delete(String publicPath);
}
