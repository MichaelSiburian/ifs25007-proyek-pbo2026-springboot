package org.delcom.ifs25007springbootdelshare.framework.view;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class LinksTest {

    @Test
    void navigationLinkGetsRealHref() {
        assertEquals("<a href=\"/login\" class=\"x\" data-act=\"go\" data-arg=\"login\">Masuk</a>",
                Links.crawlable("<a class=\"x\" data-act=\"go\" data-arg=\"login\">Masuk</a>"));
    }

    @Test
    void homeAndQueryPathsAreKept() {
        assertEquals("<a href=\"/\" data-act=\"go\" data-arg=\"\">Home</a>",
                Links.crawlable("<a data-act=\"go\" data-arg=\"\">Home</a>"));
        assertEquals("<a href=\"/search?category=Akademik&amp;x=1\" data-act=\"go\" "
                + "data-arg=\"search?category=Akademik&amp;x=1\">C</a>",
                Links.crawlable("<a data-act=\"go\" data-arg=\"search?category=Akademik&amp;x=1\">C</a>"));
    }

    @Test
    void landingLinksUseGoAndScrollTargets() {
        assertEquals("<a href=\"/login\" data-go=\"login\">Masuk</a>", Links.crawlable("<a data-go=\"login\">Masuk</a>"));
        assertEquals("<a href=\"#story\" data-scroll=\"story\">Cara kerja</a>",
                Links.crawlable("<a data-scroll=\"story\">Cara kerja</a>"));
    }

    @Test
    void actionAndToggleLinksGetHashHref() {
        assertEquals("<a href=\"#\" data-act=\"back\" data-arg=\"\">B</a>",
                Links.crawlable("<a data-act=\"back\" data-arg=\"\">B</a>"));
        assertEquals("<a href=\"#\" data-toggle=\"dd\">M</a>", Links.crawlable("<a data-toggle=\"dd\">M</a>"));
    }

    @Test
    void existingHrefAndPlainAnchorsAreUntouched() {
        String withHref = "<a href=\"/uploads/1\" target=\"_blank\" rel=\"noopener\">Berkas</a>";
        assertEquals(withHref, Links.crawlable(withHref));
        assertEquals("<a>polos</a><abbr>x</abbr>", Links.crawlable("<a>polos</a><abbr>x</abbr>"));
        String button = "<button data-act=\"go\" data-arg=\"add\">Tambah</button>";
        assertEquals(button, Links.crawlable(button));
    }

    @Test
    void severalAnchorsInOneStringAreAllHandled() {
        assertEquals("<a href=\"/a\" data-act=\"go\" data-arg=\"a\">1</a> <a href=\"/b\" data-act=\"go\" data-arg=\"b\">2</a>",
                Links.crawlable("<a data-act=\"go\" data-arg=\"a\">1</a> <a data-act=\"go\" data-arg=\"b\">2</a>"));
    }
}
