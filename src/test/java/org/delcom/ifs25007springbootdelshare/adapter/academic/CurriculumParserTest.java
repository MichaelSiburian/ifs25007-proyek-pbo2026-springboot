package org.delcom.ifs25007springbootdelshare.adapter.academic;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25007springbootdelshare.adapter.academic.CurriculumParser.InvalidCurriculum;
import org.delcom.ifs25007springbootdelshare.domain.academic.Course;
import org.delcom.ifs25007springbootdelshare.domain.academic.Curriculum;
import java.util.List;
import org.junit.jupiter.api.Test;

class CurriculumParserTest {

    private static String reason(String content) {
        return assertThrows(InvalidCurriculum.class, () -> CurriculumParser.parse(content)).getMessage();
    }

    @Test
    void readsYearSemestersAndPracticumMarker() throws Exception {
        Curriculum c = CurriculumParser.parse("\uFEFFdata kurikulum 2024\n\nSemester I\n\n- Dasar Pemrograman\n"
                + "- Basis Data (+P)\n\nSemester II\n- Agama\n");
        assertEquals(2024, c.year());
        assertEquals(2, c.semesterCount());
        assertEquals(List.of(new Course("Dasar Pemrograman", false), new Course("Basis Data", true)),
                c.courses(1));
        assertEquals(List.of(new Course("Agama", false)), c.courses(2));
        assertEquals(List.of(), c.courses(0));
        assertEquals(List.of(), c.courses(3));
    }

    @Test
    void fileWithoutYearLineIsReadWithUnknownYear() throws Exception {
        Curriculum c = CurriculumParser.parse("Semester I\n\n- A\n\nSemester II\n- B\n");
        assertEquals(0, c.year());
        assertEquals(2, c.semesterCount());
        assertEquals(List.of(new Course("A", false)), c.courses(1));
    }

    @Test
    void emptyContentHasNoSemesters() {
        assertTrue(reason("").contains("tidak ada blok semester"));
    }

    @Test
    void emptySemesterIsKeptEmpty() throws Exception {
        Curriculum c = CurriculumParser.parse("data kurikulum 2024\nSemester I\n- A\nSemester II\n");
        assertEquals(2, c.semesterCount());
        assertEquals(List.of(), c.courses(2));
    }

    @Test
    void rejectsFileWithoutSemesters() {
        assertTrue(reason("data kurikulum 2024\n").contains("tidak ada blok semester"));
    }

    @Test
    void rejectsItemBeforeFirstSemesterAndUnknownLines() {
        assertTrue(reason("data kurikulum 2024\n- A\nSemester I\n- B\n").contains("baris tidak dikenali"));
        assertTrue(reason("data kurikulum 2024\nSemester I\n- A\ncatatan bebas\n").contains("baris tidak dikenali"));
    }

    @Test
    void rejectsSemesterOutOfOrderOrUnknownNumeral() {
        assertTrue(reason("data kurikulum 2024\nSemester I\n- A\nSemester III\n- B\n").contains("tidak berurutan"));
        assertTrue(reason("data kurikulum 2024\nSemester II\n- A\n").contains("tidak berurutan"));
        assertTrue(reason("data kurikulum 2024\nSemester IIII\n- A\n").contains("tidak dikenali"));
    }
}
