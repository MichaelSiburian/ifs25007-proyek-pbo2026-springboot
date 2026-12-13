package org.delcom.ifs25007springbootdelshare.domain.exception;

/** Kesalahan aturan bisnis; pesannya aman ditampilkan langsung ke pengguna. */
public class DomainException extends RuntimeException {

    public DomainException(String message) {
        super(message);
    }

    public DomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
