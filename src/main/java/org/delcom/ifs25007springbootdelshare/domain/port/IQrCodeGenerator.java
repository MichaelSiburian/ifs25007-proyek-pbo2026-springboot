package org.delcom.ifs25007springbootdelshare.domain.port;

/** Pembuat gambar QR Code (PNG). */
public interface IQrCodeGenerator {

    byte[] png(String content, int size);
}
