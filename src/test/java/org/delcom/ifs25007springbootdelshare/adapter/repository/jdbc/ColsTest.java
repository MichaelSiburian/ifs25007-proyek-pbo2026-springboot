package org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class ColsTest {

    @Test
    void joinAndSplit() {
        assertEquals("a|b", Cols.join(List.of("a", "b")));
        assertEquals(List.of("a", "b"), Cols.split("a|b"));
        assertEquals(List.of(), Cols.split(null));
        assertEquals(List.of(), Cols.split("  "));
        assertEquals(List.of(), Cols.split(""));
    }
}
