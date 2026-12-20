package org.delcom.ifs25007springbootdelshare.framework.view;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.server.AppShellSettings;

/** Konfigurasi aplikasi: font Ubuntu dan stylesheet DelShare (meniru prototipe). */
@StyleSheet("https://fonts.googleapis.com/css2?family=Ubuntu:ital,wght@0,400;0,500;0,700;1,400;1,700&family=Ubuntu+Mono:wght@400;700&display=swap")
@StyleSheet("delshare.css")
@StyleSheet("delshare-landing.css")
public class AppShell implements AppShellConfigurator {

    /** Judul bawaan di HTML awal (sebelum JavaScript jalan); tiap halaman menggantinya lewat @PageTitle. */
    static final String DEFAULT_TITLE = "DelShare | Berbagi dan Pinjam Barang Antar Mahasiswa";

    @Override
    public void configurePage(AppShellSettings settings) {
        settings.setPageTitle(DEFAULT_TITLE);
    }
}
