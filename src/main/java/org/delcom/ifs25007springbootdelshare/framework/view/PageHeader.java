package org.delcom.ifs25007springbootdelshare.framework.view;

import java.util.Map;

/** Judul halaman bergaya prototipe: tombol kembali (←) dan judul. */
final class PageHeader extends HtmlPage {

    PageHeader(String title) {
        render(Tpl.hd(Tpl.esc(title), ""));
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> form) {
        // hanya "back" dan "go" yang dipakai; keduanya ditangani HtmlPage
    }
}
