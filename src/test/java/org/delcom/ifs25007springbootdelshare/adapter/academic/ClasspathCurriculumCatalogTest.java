package org.delcom.ifs25007springbootdelshare.adapter.academic;

import static org.junit.jupiter.api.Assertions.*;

import org.delcom.ifs25007springbootdelshare.domain.academic.CurriculumEntry;
import org.delcom.ifs25007springbootdelshare.domain.port.ICurriculumCatalog;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URL;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Memakai berkas dataset asli yang dibundel di src/main/resources/academic. */
class ClasspathCurriculumCatalogTest {

    private static CurriculumEntry entry(ClasspathCurriculumCatalog c, String prodi) {
        return c.find(prodi).orElseThrow();
    }

    @Test
    void bundledDatasetLoadsAllElevenFilesSortedBySlug() {
        ClasspathCurriculumCatalog c = ClasspathCurriculumCatalog.bundled();
        assertEquals(11, c.all().size());
        assertTrue(c.all().stream().allMatch(CurriculumEntry::available));
        assertEquals(c.all().stream().map(CurriculumEntry::slug).sorted().toList(),
                c.all().stream().map(CurriculumEntry::slug).toList());
    }

    @Test
    void semesterCountsAndYearsMatchTheFiles() {
        ClasspathCurriculumCatalog c = ClasspathCurriculumCatalog.bundled();
        Map<String, Integer> semesters = Map.of("D3 Teknologi Komputer", 6, "D3 Teknologi Informasi", 6,
                "D4 Teknologi Rekayasa Perangkat Lunak", 6, "S1 Sistem Informasi", 6, "S1 Teknik Elektro", 7,
                "S1 Informatika", 8, "S1 Bioteknologi", 8, "S1 Manajemen Rekayasa", 8, "S1 Teknik Bioproses", 8,
                "S1 Teknik Metalurgi", 8);
        semesters.forEach((prodi, count) -> assertEquals(count.intValue(), entry(c, prodi).curriculum().semesterCount(),
                prodi));
        assertEquals(2024, entry(c, "S1 Informatika").curriculum().year());
        assertEquals(2026, entry(c, "S2 Kecerdasan Buatan").curriculum().year());
        assertEquals(4, entry(c, "S2 Kecerdasan Buatan").curriculum().semesterCount());
    }

    @Test
    void fileWithoutYearLineKeepsItsContent() {
        var d3ti = entry(ClasspathCurriculumCatalog.bundled(), "D3 Teknologi Informasi").curriculum();
        assertEquals(0, d3ti.year());
        assertEquals(1, d3ti.courses(5).size());
        assertEquals("Magang", d3ti.courses(5).get(0).name());
    }

    @Test
    void practicumMarkerStaysOutOfTheName() {
        var semester1 = entry(ClasspathCurriculumCatalog.bundled(), "S1 Informatika").curriculum().courses(1);
        assertTrue(semester1.stream().anyMatch(x -> x.name().equals("Pemograman Fungsional") && x.practicum()));
        assertTrue(semester1.stream().noneMatch(x -> x.name().contains("(+P)")));
    }

    @Test
    void identicalFilesAreUsedAsTheyAre() {
        ClasspathCurriculumCatalog c = ClasspathCurriculumCatalog.bundled();
        assertEquals(entry(c, "D3 Teknologi Komputer").curriculum(),
                entry(c, "S1 Sistem Informasi").curriculum());
        assertEquals(entry(c, "D3 Teknologi Komputer").curriculum(),
                entry(c, "D4 Teknologi Rekayasa Perangkat Lunak").curriculum());
    }

    @Test
    void unreadableFileIsMarkedUnavailableWithReason() {
        ClasspathCurriculumCatalog c = new ClasspathCurriculumCatalog(Map.of("rusak.md", "- A\n"));
        CurriculumEntry e = entry(c, "rusak");
        assertFalse(e.available());
        assertNull(e.curriculum());
        assertTrue(e.reason().startsWith("belum tersedia"));
    }

    @Test
    void unknownProdiIsEmpty() {
        assertTrue(ClasspathCurriculumCatalog.bundled().find("Prodi Tidak Ada").isEmpty());
        assertTrue(ClasspathCurriculumCatalog.bundled().find(null).isEmpty());
    }

    @Test
    void slugDropsCaseSpacesAndPunctuation() {
        assertEquals("s1sisteminformasi", ICurriculumCatalog.slug("s1sistem,informasi"));
        assertEquals("s1sisteminformasi", ICurriculumCatalog.slug("S1 Sistem Informasi"));
        assertEquals("", ICurriculumCatalog.slug(null));
    }

    @Test
    void readReportsMissingResourceAndIoFailure() {
        assertThrows(IllegalStateException.class, () -> ClasspathCurriculumCatalog.read(
                ClasspathCurriculumCatalog.class.getClassLoader(), "academic/tidak-ada.md"));
        ClassLoader broken = new ClassLoader() {
            @Override
            public InputStream getResourceAsStream(String name) {
                return new InputStream() {
                    @Override
                    public int read() throws IOException {
                        throw new IOException("rusak");
                    }
                };
            }

            @Override
            public URL getResource(String name) {
                return null;
            }
        };
        assertThrows(UncheckedIOException.class, () -> ClasspathCurriculumCatalog.read(broken, "academic/x.md"));
        
    }
}
