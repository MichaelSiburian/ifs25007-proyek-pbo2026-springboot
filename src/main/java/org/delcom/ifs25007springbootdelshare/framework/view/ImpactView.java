package org.delcom.ifs25007springbootdelshare.framework.view;

import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.Map;

/** Halaman Dampak DelShare (R.impact prototipe): konten statis. */
@Route(value = "impact", layout = MainLayout.class)
@PageTitle("Dampak DelShare | DelShare")
public class ImpactView extends HtmlPage {

    public ImpactView() {
        render(TplMisc.impact());
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> form) {
        // tidak ada aksi
    }
}
