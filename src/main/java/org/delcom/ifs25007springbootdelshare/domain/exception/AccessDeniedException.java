package org.delcom.ifs25007springbootdelshare.domain.exception;

/** Pengguna tidak berhak melakukan aksi tersebut. */
public class AccessDeniedException extends DomainException {

    public AccessDeniedException(String message) {
        super(message);
    }
}
