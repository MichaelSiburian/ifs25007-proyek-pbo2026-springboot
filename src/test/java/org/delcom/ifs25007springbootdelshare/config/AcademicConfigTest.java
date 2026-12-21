package org.delcom.ifs25007springbootdelshare.config;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25007springbootdelshare.domain.port.ICurriculumCatalog;
import org.delcom.ifs25007springbootdelshare.usecase.AcademicContext;
import org.junit.jupiter.api.Test;

class AcademicConfigTest {

    @Test
    void wiresBundledCurriculumIntoAcademicContext() {
        AppConfig cfg = new AppConfig();
        ICurriculumCatalog catalog = cfg.curriculumCatalog();
        assertEquals(11, catalog.all().size());
        AcademicContext context = cfg.academicContext(catalog);
        assertTrue(context.manual("S1 Informatika", 1).available());
    }
}
