package org.delcom.ifs25007springbootdelshare.domain.port;

/** Isi berkas unggahan beserta tipe medianya. */
public record StoredFile(String contentType, byte[] data) {}
