package org.delcom.ifs25007springbootdelshare.framework.view;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Inline;
import com.vaadin.flow.server.AppShellSettings;

/** Konfigurasi aplikasi: stylesheet DelShare (font Ubuntu dimuat tanpa memblokir render oleh HtmlPage). */
@StyleSheet("delshare.css")
@StyleSheet("delshare-landing.css")
public class AppShell implements AppShellConfigurator {

    /** Judul bawaan di HTML awal (sebelum JavaScript jalan); tiap halaman menggantinya lewat @PageTitle. */
    static final String DEFAULT_TITLE = "DelShare | Berbagi dan Pinjam Barang Antar Mahasiswa";

    /** Deskripsi untuk mesin pencari; sengaja umum dan tanpa data pribadi. */
    static final String DESCRIPTION = "Platform berbagi dan meminjam barang antar mahasiswa Institut Teknologi Del, "
            + "dengan AI Search untuk mencari barang dan QR Code untuk serah terima yang aman.";

    /**
     * Perbaikan aksesibilitas untuk semua halaman (bahasa, landmark main, satu h1, urutan heading, label isian, nama
     * tautan ikon, alt gambar). Disisipkan inline karena @JavaScript dianggap modul frontend oleh Vite.
     */
    static final String A11Y_JS = """
            /* Perbaikan aksesibilitas untuk SEMUA halaman (termasuk halaman komponen Vaadin): bahasa, landmark main, satu h1,
               urutan heading, label isian, nama tautan ikon, dan alt gambar. Idempotent; dijalankan ulang saat DOM berubah. */
            (function () {
              'use strict';
              var NAMES = { username: 'Username', fullName: 'Nama lengkap', pw: 'Password', pw2: 'Konfirmasi password',
                angkatan: 'Angkatan', prodi: 'Program studi', nim: 'NIM', email: 'Email', wa: 'Nomor WhatsApp',
                u: 'Username atau email', p: 'Password' };
              var SKIP = /^(SCRIPT|STYLE|NOSCRIPT|VAADIN-CONNECTION-INDICATOR|LINK)$/;

              function all(sel, root) { return Array.prototype.slice.call((root || document).querySelectorAll(sel)); }

              function labelOf(i) {
                if (NAMES[i.name]) { return NAMES[i.name]; }
                if (i.getAttribute('placeholder')) { return i.getAttribute('placeholder'); }
                var p = i.previousElementSibling;
                while (p) {
                  var tx = (p.textContent || '').trim();
                  if (tx && tx.length <= 60) { return tx; }
                  p = p.previousElementSibling;
                }
                return i.name || 'Isian';
              }

              function host() {
                var o = document.getElementById('outlet');
                if (o) { return o; }
                var c = document.body.children;
                for (var k = 0; k < c.length; k++) { if (!SKIP.test(c[k].tagName)) { return c[k]; } }
                return null;
              }

              function fix() {
                document.documentElement.lang = 'id';
                var h = host();

                // 1) landmark main: pakai yang sudah ada; kalau tidak ada, beri role=main pada wadah utama
                var real = all('main,[role=main]').filter(function (m) { return !m.hasAttribute('data-auto-main'); });
                var autoMain = all('[data-auto-main]');
                if (real.length > 0) {
                  autoMain.forEach(function (m) { m.removeAttribute('role'); m.removeAttribute('data-auto-main'); });
                } else if (autoMain.length === 0 && h) {
                  h.setAttribute('role', 'main'); h.setAttribute('data-auto-main', '');
                }

                // 2) tepat satu h1: h1 tersembunyi dari judul halaman bila belum ada h1 asli
                var realH1 = all('h1').filter(function (x) { return !x.hasAttribute('data-auto-h1'); });
                var autoH1 = all('[data-auto-h1]');
                if (realH1.length > 0) {
                  autoH1.forEach(function (x) { x.remove(); });
                } else {
                  var target = document.querySelector('main,[role=main]') || h;
                  if (autoH1.length === 0 && target) {
                    var n = document.createElement('h1');
                    n.className = 'sr-only'; n.setAttribute('data-auto-h1', '');
                    n.textContent = (document.title || 'DelShare').trim();
                    target.insertBefore(n, target.firstChild);
                  } else if (autoH1.length > 0) {
                    autoH1.slice(1).forEach(function (x) { x.remove(); });
                    var t = (document.title || 'DelShare').trim();
                    if (autoH1[0].textContent !== t) { autoH1[0].textContent = t; }
                  }
                }

                // 3) urutan heading tidak boleh loncat level
                var prev = 0;
                all('h1,h2,h3,h4,h5,h6').forEach(function (x) {
                  if (x.hasAttribute('data-fixlv')) { prev = Number(x.getAttribute('aria-level')); return; }
                  var lv = Number(x.tagName.charAt(1));
                  if (prev && lv > prev + 1) {
                    x.setAttribute('role', 'heading'); x.setAttribute('aria-level', String(prev + 1));
                    x.setAttribute('data-fixlv', ''); prev = prev + 1;
                  } else { prev = lv; }
                });

                // 4) label isian
                all('input,select,textarea').forEach(function (i) {
                  if (i.type === 'hidden' || i.type === 'checkbox' || i.type === 'radio') { return; }
                  if (i.getAttribute('aria-label') || i.getAttribute('aria-labelledby') || i.title) { return; }
                  if (i.labels && i.labels.length) { return; }
                  i.setAttribute('aria-label', labelOf(i));
                });

                // 5) tautan/tombol tanpa teks yang terlihat
                all('a[href],button').forEach(function (a) {
                  if (a.getAttribute('aria-label') || a.getAttribute('aria-labelledby') || a.title) { return; }
                  if ((a.innerText || '').trim()) { return; }
                  if (all('img', a).some(function (m) { return m.getAttribute('alt'); })) { return; }
                  var tx = (a.textContent || '').trim();
                  var lb = tx || 'Tombol';
                  if (a.dataset.act === 'back') { lb = 'Kembali'; }
                  else if (a.dataset.toggle !== undefined) { lb = tx ? 'Menu akun ' + tx : 'Buka menu'; }
                  a.setAttribute('aria-label', lb);
                });

                // 6) gambar tanpa atribut alt
                all('img:not([alt])').forEach(function (m) {
                  m.setAttribute('alt', /logo/i.test(m.getAttribute('src') || '') ? 'DelShare' : '');
                });
              }

              var timer = null;
              function schedule() { clearTimeout(timer); timer = setTimeout(fix, 150); }

              function start() {
                fix();
                new MutationObserver(schedule).observe(document.body, { childList: true, subtree: true });
                new MutationObserver(schedule).observe(document.head, { childList: true, subtree: true, characterData: true });
              }
              if (document.body) { start(); } else { document.addEventListener('DOMContentLoaded', start); }
            })();
            """;

    @Override
    public void configurePage(AppShellSettings settings) {
        settings.setPageTitle(DEFAULT_TITLE);
        settings.addLink("preconnect", "https://fonts.googleapis.com");
        settings.addMetaTag("description", DESCRIPTION);
        settings.addInlineWithContents(A11Y_JS, Inline.Wrapping.JAVASCRIPT);
    }
}
