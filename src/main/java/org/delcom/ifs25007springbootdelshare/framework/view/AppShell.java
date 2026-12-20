package org.delcom.ifs25007springbootdelshare.framework.view;

import com.vaadin.flow.component.dependency.JavaScript;
import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.server.AppShellSettings;

/** Konfigurasi aplikasi: stylesheet DelShare (font Ubuntu dimuat tanpa memblokir render oleh HtmlPage). */
@JavaScript("delshare-a11y.js")
@StyleSheet("delshare.css")
@StyleSheet("delshare-landing.css")
public class AppShell implements AppShellConfigurator {

    /** Judul bawaan di HTML awal (sebelum JavaScript jalan); tiap halaman menggantinya lewat @PageTitle. */
    static final String DEFAULT_TITLE = "DelShare | Berbagi dan Pinjam Barang Antar Mahasiswa";

    /** Deskripsi untuk mesin pencari; sengaja umum dan tanpa data pribadi. */
    static final String DESCRIPTION = "Platform berbagi dan meminjam barang antar mahasiswa Institut Teknologi Del, "
            + "dengan AI Search untuk mencari barang dan QR Code untuk serah terima yang aman.";

    @Override
    public void configurePage(AppShellSettings settings) {
        settings.setPageTitle(DEFAULT_TITLE);
        settings.addLink("preconnect", "https://fonts.googleapis.com");
        settings.addMetaTag("description", DESCRIPTION);
    }
}
