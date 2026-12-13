package org.delcom.ifs25007springbootdelshare.domain.port;

import java.util.List;

/** Pembuat dokumen PDF sederhana dari baris-baris teks. */
public interface IPdfWriter {

    byte[] write(List<String> lines);
}
