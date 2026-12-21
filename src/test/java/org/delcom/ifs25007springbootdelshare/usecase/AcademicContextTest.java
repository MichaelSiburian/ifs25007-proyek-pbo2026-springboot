package org.delcom.ifs25007springbootdelshare.usecase;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25007springbootdelshare.adapter.academic.ClasspathCurriculumCatalog;
import org.delcom.ifs25007springbootdelshare.usecase.AcademicContext.Result;
import org.delcom.ifs25007springbootdelshare.usecase.AcademicContext.Status;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AcademicContextTest {

    private final AcademicContext context = new AcademicContext(ClasspathCurriculumCatalog.bundled());

    @Test
    void studentGetsCoursesOfTheirSemester() {
        Result r = context.forStudent("S1 Informatika", 2024, 3);
        assertTrue(r.available());
        assertEquals(Status.AVAILABLE, r.status());
        assertEquals(2024, r.curriculumYear());
        assertEquals(9, r.courses().size());
        assertTrue(r.courseNames().contains("Basis Data"));
        assertNull(r.message());
    }

    @Test
    void cohortBeforeCurriculumYearHasNoData() {
        Result r = context.forStudent("S1 Informatika", 2023, 3);
        assertEquals(Status.NO_DATA, r.status());
        assertFalse(r.available());
        assertTrue(r.courses().isEmpty());
        assertTrue(r.message().contains("2024"));
    }

    @Test
    void fileWithoutYearDoesNotRestrictCohort() {
        Result r = context.forStudent("D3 Teknologi Informasi", 2019, 1);
        assertTrue(r.available());
        assertEquals(0, r.curriculumYear());
        assertEquals(8, r.courses().size());
    }

    @Test
    void semesterOutsideCurriculumHasNoData() {
        assertEquals(Status.NO_DATA, context.manual("S1 Informatika", 9).status());
        assertEquals(Status.NO_DATA, context.manual("S1 Informatika", 0).status());
        assertTrue(context.manual("S1 Informatika", 9).message().contains("8 semester"));
    }

    @Test
    void emptySemesterStaysEmpty() {
        AcademicContext custom = new AcademicContext(new ClasspathCurriculumCatalog(
                Map.of("s1x.md", "data kurikulum 2024\nSemester I\n- A\nSemester II\n")));
        Result r = custom.manual("S1 X", 2);
        assertEquals(Status.NO_DATA, r.status());
        assertTrue(r.courses().isEmpty());
        assertTrue(r.message().contains("tidak memuat"));
        assertTrue(custom.manual("S1 X", 1).available());
    }

    @Test
    void unreadableAndUnknownProdiAreUnavailableWithReason() {
        AcademicContext custom = new AcademicContext(new ClasspathCurriculumCatalog(Map.of("s1rusak.md", "- A\n")));
        Result invalid = custom.manual("S1 Rusak", 1);
        assertEquals(Status.UNAVAILABLE, invalid.status());
        assertTrue(invalid.message().contains("belum tersedia"));
        Result unknown = context.manual("Prodi Tidak Ada", 1);
        assertEquals(Status.UNAVAILABLE, unknown.status());
        assertTrue(unknown.message().contains("belum tersedia"));
    }

    @Test
    void manualChoiceIgnoresCohortAndReadsOtherProdi() {
        Result r = context.manual("S2 Kecerdasan Buatan", 1);
        assertTrue(r.available());
        assertEquals(2026, r.curriculumYear());
        assertEquals(4, r.courses().size());
    }
}
