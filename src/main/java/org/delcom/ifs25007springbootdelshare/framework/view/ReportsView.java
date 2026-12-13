package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.ReportUseCase;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.Map;

/** Riwayat laporan milik sendiri (R.reports prototipe). */
@Route(value = "reports", layout = MainLayout.class)
@PageTitle("Laporan Saya | DelShare")
public class ReportsView extends HtmlPage {

    public ReportsView(ReportUseCase reports, AuthSession session) {
        render(TplReport.list(reports.mine(session.user().id())));
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> form) {
        // navigasi ditangani oleh data-act="go"
    }
}
