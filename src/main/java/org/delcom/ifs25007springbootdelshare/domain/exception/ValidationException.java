package org.delcom.ifs25007springbootdelshare.domain.exception;

/** Input pengguna tidak memenuhi aturan validasi. */
public class ValidationException extends DomainException {

    public ValidationException(String message) {
        super(message);
    }
}
