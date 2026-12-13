package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.AdminUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.ReportUseCase;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.HashMap;
import java.util.Map;

/** Admin: laporan masuk; tinjau lalu selesaikan dengan catatan (R.areports prototipe). */
@Route(value = "admin/reports", layout = MainLayout.class)
@PageTitle("Laporan Masuk | DelShare")
public class AdminReportsView extends HtmlPage {

    private final ReportUseCase reports;
    private final AdminUseCase admin;
    private final AuthSession session;

    public AdminReportsView(ReportUseCase reports, AdminUseCase admin, AuthSession session) {
        this.reports = reports;
        this.admin = admin;
        this.session = session;
        redraw();
    }

    private void redraw() {
        Integer me = session.user().id();
        Map<Integer, User> users = new HashMap<>();
        admin.students(me).forEach(u -> users.put(u.id(), u));
        render(TplAdmin.reports(reports.listAll(me), users));
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> form) {
        Integer me = session.user().id();
        try {
            if ("review".equals(action)) {
                reports.startReview(me, Integer.valueOf(arg));
            } else if ("resolve".equals(action)) {
                String note = form.getOrDefault("res", "").trim();
                if (note.isEmpty()) {
                    inlineError("rre" + arg, "Isi hasil dan tindak lanjut.");
                    return;
                }
                reports.resolve(me, Integer.valueOf(arg), note);
            } else {
                return;
            }
            Ui.ok("Status laporan diperbarui");
            redraw();
        } catch (DomainException e) {
            Ui.error(e.getMessage());
        }
    }
}
