package org.delcom.ifs25007springbootdelshare.framework.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.ArrayList;
import java.util.List;
import org.delcom.ifs25007springbootdelshare.domain.entity.GoogleProfile;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.core.type.filter.AnnotationTypeFilter;

/** Menjaga syarat Axe/Lighthouse: judul tiap route, satu {@code <main>}, dan tepat satu {@code <h1>} per halaman. */
class PageMarkupTest {

    private static int count(String html, String token) {
        int n = 0;
        for (int i = html.indexOf(token); i >= 0; i = html.indexOf(token, i + token.length())) {
            n++;
        }
        return n;
    }

    @Test
    void everyRouteHasAPageTitle() throws ClassNotFoundException {
        ClassPathScanningCandidateComponentProvider scanner = new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(Route.class));
        List<String> withoutTitle = new ArrayList<>();
        int routes = 0;
        for (var bd : scanner.findCandidateComponents(PageMarkupTest.class.getPackageName())) {
            routes++;
            Class<?> view = Class.forName(bd.getBeanClassName(), false, getClass().getClassLoader());
            if (view.getAnnotation(PageTitle.class) == null) {
                withoutTitle.add(view.getSimpleName());
            }
        }
        assertTrue(routes > 0, "tidak ada @Route yang ditemukan");
        assertTrue(withoutTitle.isEmpty(), "route tanpa @PageTitle: " + withoutTitle);
    }

    @Test
    void appShellHasMeaningfulDefaultTitleAndDescription() {
        assertNotNull(AppShell.DEFAULT_TITLE);
        assertFalse(AppShell.DEFAULT_TITLE.isBlank());
        assertTrue(AppShell.DESCRIPTION.length() >= 50 && AppShell.DESCRIPTION.length() <= 160);
    }

    @Test
    void headerTemplateHasExactlyOneH1() {
        assertEquals(1, count(Tpl.hd("Judul", ""), "<h1"));
    }

    @Test
    void authPagesHaveMainLandmarkAndOneH1() {
        List<String> prodi = List.of("Informatika");
        List<String> angkatan = List.of("2025");
        List<String> pages = List.of(
                Tpl.login(true, true),
                Tpl.login(false, false),
                Tpl.register(prodi, angkatan, true),
                Tpl.registerGoogle(new GoogleProfile("sub", "a@b.c", "Nama", "https://x.test/a.png"), prodi, angkatan,
                        "nama"));
        for (String html : pages) {
            assertEquals(1, count(html, "<main"), "harus tepat satu <main>");
            assertEquals(1, count(html, "</main>"), "penutup </main> harus ada");
            assertEquals(1, count(html, "<h1"), "harus tepat satu <h1>");
        }
    }

    @Test
    void chatPageHasHiddenH1() {
        String html = TplChat.page(List.of(), null, List.of(), 1, java.time.LocalDate.of(2026, 12, 19));
        assertEquals(1, count(html, "<h1"));
        assertTrue(html.contains("sr-only"));
    }
}
