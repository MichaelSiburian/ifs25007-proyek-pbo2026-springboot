package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.domain.entity.ReportType;
import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.ReportUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.ReportUseCase.ReportCommand;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.time.LocalDate;
import java.util.Map;

/** Formulir laporan barang rusak/hilang (R.report prototipe). */
@Route(value = "report", layout = MainLayout.class)
@PageTitle("Laporkan Masalah | DelShare")
public class ReportFormView extends HtmlPage {

    private final ReportUseCase reports;
    private final AuthSession session;

    public ReportFormView(ReportUseCase reports, AuthSession session) {
        this.reports = reports;
        this.session = session;
        render(TplReport.form(reports.itemNames(), LocalDate.now()));
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> form) {
        if (!"submit".equals(action)) {
            return;
        }
        try {
            var r = reports.submit(session.user().id(), new ReportCommand(ReportType.valueOf(form.getOrDefault("type", "RUSAK")),
                    form.get("item"), form.get("chronology"), BorrowView.date(form.get("date")), form.get("location"),
                    uploads("rp:"), flag(form, "agree")));
            Ui.ok("Laporan terkirim.");
            UI.getCurrent().navigate("report-detail/" + r.id());
        } catch (DomainException e) {
            inlineError("rer", e.getMessage());
        }
    }
}
