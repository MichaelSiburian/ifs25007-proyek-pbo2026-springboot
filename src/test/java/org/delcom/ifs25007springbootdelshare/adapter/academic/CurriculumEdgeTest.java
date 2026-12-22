package org.delcom.ifs25007springbootdelshare.adapter.academic;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class CurriculumEdgeTest {

    @Test
    void fileNameWithoutExtensionIsAccepted() {
        var catalog = new ClasspathCurriculumCatalog(Map.of("tanpaekstensi", "Semester I\n- Kalkulus"));
        assertTrue(catalog.find("tanpaekstensi").orElseThrow().available());
    }

    @Test
    void dashWithoutNameIsRejected() {
        var catalog = new ClasspathCurriculumCatalog(Map.of("kosong.txt", "Semester I\n-"));
        assertFalse(catalog.find("kosong").orElseThrow().available());
    }
}
