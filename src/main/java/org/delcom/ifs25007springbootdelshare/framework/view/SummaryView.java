package org.delcom.ifs25007springbootdelshare.framework.view;

import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.Map;
import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.ContributionUseCase;

/** Ringkasan kontribusi semester + unduh PDF (R.summary prototipe). */
@Route(value = "summary", layout = MainLayout.class)
@PageTitle("Ringkasan Kontribusi | DelShare")
public class SummaryView extends HtmlPage {

    public SummaryView(ContributionUseCase contributions, AuthSession session) {
        Integer id = session.user().id();
        render(TplMisc.summary(contributions.summary(id), contributions.summaryPdf(id)));
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> form) {
        // tidak ada aksi
    }
}
