package org.delcom.ifs25007springbootdelshare.framework.view;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Memberi {@code href} pada tautan {@code <a>} yang selama ini hanya hidup lewat JavaScript, supaya dapat dirayapi mesin
 * pencari dan lolos audit "Links are crawlable". Klik biasa tetap ditangani skrip (HtmlPage memanggil preventDefault,
 * sehingga router klien Vaadin dan navigasi bawaan browser tidak ikut berjalan). Tautan yang sudah punya href tidak
 * disentuh.
 *
 * <ul>
 *   <li>{@code data-act="go" data-arg="x"} menjadi {@code href="/x"} (tujuan sama dengan navigasi server);</li>
 *   <li>{@code data-go="x"} (landing) menjadi {@code href="/x"};</li>
 *   <li>{@code data-scroll="x"} (landing) menjadi {@code href="#x"};</li>
 *   <li>aksi lain ({@code data-act}) dan {@code data-toggle} menjadi {@code href="#"}.</li>
 * </ul>
 */
final class Links {

    private static final Pattern ANCHOR = Pattern.compile("<a(\\s[^>]*)?>");
    private static final Pattern HREF = Pattern.compile("\\shref\\s*=");
    private static final Pattern GO = Pattern.compile("\\sdata-act=\"go\"[^>]*?\\sdata-arg=\"([^\"]*)\"");
    private static final Pattern DATA_GO = Pattern.compile("\\sdata-go=\"([^\"]*)\"");
    private static final Pattern SCROLL = Pattern.compile("\\sdata-scroll=\"([^\"]*)\"");
    private static final Pattern JS_ONLY = Pattern.compile("\\sdata-(act|toggle)=");

    private Links() {}

    static String crawlable(String html) {
        return ANCHOR.matcher(html).replaceAll(m -> {
            String attrs = m.group(1) == null ? "" : m.group(1);
            String href = HREF.matcher(attrs).find() ? null : hrefFor(attrs);
            String tag = href == null ? m.group() : "<a href=\"" + href + "\"" + attrs + ">";
            return Matcher.quoteReplacement(tag);
        });
    }

    private static String hrefFor(String attrs) {
        Matcher m = GO.matcher(attrs);
        if (m.find()) {
            return path(m.group(1));
        }
        m = DATA_GO.matcher(attrs);
        if (m.find()) {
            return path(m.group(1));
        }
        m = SCROLL.matcher(attrs);
        if (m.find()) {
            return "#" + m.group(1);
        }
        return JS_ONLY.matcher(attrs).find() ? "#" : null;
    }

    private static String path(String p) {
        return p.startsWith("/") ? p : "/" + p;
    }
}
