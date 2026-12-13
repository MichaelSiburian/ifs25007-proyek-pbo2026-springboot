package org.delcom.ifs25007springbootdelshare.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.junit.jupiter.api.function.Executable;

/** Pembantu assert pesan kesalahan domain. */
final class Asserts {

    private Asserts() {}

    static void msg(String expected, Executable code) {
        assertEquals(expected, assertThrows(DomainException.class, code).getMessage());
    }

    static <T extends DomainException> void thrown(Class<T> type, Executable code) {
        assertThrows(type, code);
    }
}
