package org.delcom.ifs25007springbootdelshare.framework.view;

import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.Map;

/** Sistem penghitungan poin (R.rules prototipe). */
@Route(value = "rules", layout = MainLayout.class)
@PageTitle("Aturan Poin | DelShare")
public class RulesView extends HtmlPage {

    public RulesView() {
        render(TplMisc.rules());
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> form) {
        // tidak ada aksi
    }
}
