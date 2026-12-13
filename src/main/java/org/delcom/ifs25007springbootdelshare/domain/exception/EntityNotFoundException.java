package org.delcom.ifs25007springbootdelshare.domain.exception;

/** Data yang dicari tidak ada. */
public class EntityNotFoundException extends DomainException {

    public EntityNotFoundException(String message) {
        super(message);
    }
}
