package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.AdminUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.ContributionUseCase;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Admin: daftar mahasiswa, nonaktifkan/aktifkan, atur ulang password (R.ausers prototipe). */
@Route(value = "users", layout = MainLayout.class)
@PageTitle("Pengguna | DelShare")
public class UsersView extends HtmlPage {

    private final AdminUseCase admin;
    private final ContributionUseCase contributions;
    private final AuthSession session;

    public UsersView(AdminUseCase admin, ContributionUseCase contributions, AuthSession session) {
        this.admin = admin;
        this.contributions = contributions;
        this.session = session;
        redraw();
    }

    private void redraw() {
        List<User> students = admin.students(session.user().id());
        Map<Integer, Integer> points = new HashMap<>();
        students.forEach(u -> points.put(u.id(), contributions.summary(u.id()).semester().points()));
        render(TplAdmin.users(students, points));
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> form) {
        Integer me = session.user().id();
        Integer id = Integer.valueOf(arg);
        try {
            if ("block".equals(action)) {
                boolean blocked = admin.students(me).stream().anyMatch(u -> u.id().equals(id) && u.blocked());
                admin.setBlocked(me, id, !blocked);
                redraw();
            } else if ("reset".equals(action)) {
                admin.resetPassword(me, id, form.getOrDefault("pw", ""));
                Ui.ok("Password diatur ulang. Sampaikan kepada pemilik akun.");
                redraw();
            }
        } catch (DomainException e) {
            if ("reset".equals(action)) {
                inlineError("pwe" + arg, e.getMessage());
            } else {
                Ui.error(e.getMessage());
            }
        }
    }
}
