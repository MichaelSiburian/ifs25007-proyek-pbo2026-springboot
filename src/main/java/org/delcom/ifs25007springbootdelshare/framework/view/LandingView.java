package org.delcom.ifs25007springbootdelshare.framework.view;

import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Halaman muka publik (R.landing prototipe): hero, fitur, cara kerja bergulir, mini-game Taman Berbagi, dan footer.
 * Markup ada di resources/landing/landing.html; animasi dan game dijalankan oleh delshare-fx.js. Tombol Masuk/Daftar
 * memakai atribut data-go yang ditangani skrip tersebut.
 */
@Route("welcome")
@PageTitle("DelShare | Share More. Waste Less.")
public class LandingView extends HtmlPage {

    private static final String MARKUP = load();

    public LandingView() {
        render(MARKUP);
    }

    private static String load() {
        try (var in = LandingView.class.getResourceAsStream("/landing/landing.html")) {
            if (in == null) {
                throw new IllegalStateException("landing/landing.html tidak ditemukan di classpath");
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> form) {
        // tidak ada aksi server; navigasi memakai data-go
    }
}
