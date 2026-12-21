package org.delcom.ifs25007springbootdelshare.adapter.ai;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25007springbootdelshare.domain.port.INeedAiService.NeedQuery;
import org.delcom.ifs25007springbootdelshare.domain.port.INeedAiService.NeedSuggestion;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Nama mata kuliah dari data kurikulum harus tetap menghasilkan saran cadangan. */
class InMemoryNeedAiServiceCurriculumTest {

    private final InMemoryNeedAiService service = new InMemoryNeedAiService();

    private List<String> names(String... courses) {
        return service.suggest(new NeedQuery("S1 Informatika", "2024", List.of(courses), "", "Besok")).stream()
                .map(NeedSuggestion::name).toList();
    }

    @Test
    void shortKeysStillWork() {
        assertEquals(List.of("mouse", "kalkulator"), names("AOK"));
        assertEquals(List.of("penggaris"), names("JARKOM"));
    }

    @Test
    void fullCourseNamesMatchByKeyOrAlias() {
        assertEquals(List.of("mouse", "kalkulator"), names("Arsitektur dan Organisasi Komputer"));
        assertEquals(List.of("penggaris"), names("Jaringan Komputer"));
        assertEquals(List.of("kalkulator", "buku kalkulus"), names("Matematika Dasar I"));
        assertEquals(List.of("mouse"), names("Pemograman Fungsional"));
        assertEquals(List.of("kalkulator"), names("Probabilitas, Statistik, & Teori Informasi"));
        assertEquals(List.of("mouse"), names("Basis Data"));
    }

    @Test
    void unknownCourseGivesNoSuggestionAndDuplicatesAreMerged() {
        assertEquals(List.of(), names("Pembentukan Karakter Del"));
        assertEquals(List.of("mouse", "kalkulator"), names("AOK", "Basis Data", "Arsitektur dan Organisasi Komputer"));
    }
}
