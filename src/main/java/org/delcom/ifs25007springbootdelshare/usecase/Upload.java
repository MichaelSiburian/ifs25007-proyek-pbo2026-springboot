package org.delcom.ifs25007springbootdelshare.usecase;

/** Berkas yang diunggah pengguna (nama asli + isi). */
public record Upload(String name, byte[] data) {}
