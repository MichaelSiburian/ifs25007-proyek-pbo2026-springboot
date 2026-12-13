package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.ReportUseCase;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.Map;

/** Status laporan, bukti foto, dan saran penyelesaian (R.rstatus prototipe): report-detail/{id}. */
@Route(value = "report-detail", layout = MainLayout.class)
@PageTitle("Detail Laporan | DelShare")
public class ReportDetailView extends HtmlPage implements HasUrlParameter<Integer> {

    private final ReportUseCase reports;
    private final AuthSession session;

    public ReportDetailView(ReportUseCase reports, AuthSession session) {
        this.reports = reports;
        this.session = session;
    }

    @Override
    public void setParameter(BeforeEvent event, Integer id) {
        try {
            Integer me = session.user().id();
            render(TplReport.status(reports.get(me, id), reports.advice(me, id)));
        } catch (DomainException e) {
            Ui.error(e.getMessage());
            event.forwardTo("reports");
        }
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> form) {
        // tidak ada aksi
    }
}
