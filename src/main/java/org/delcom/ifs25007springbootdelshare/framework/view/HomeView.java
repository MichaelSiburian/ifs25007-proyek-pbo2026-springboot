package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.domain.entity.LoanStatus;
import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.AdminUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.ContributionUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.ReportUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.ItemUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.LoanUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.LoanUseCase.Scope;
import org.delcom.ifs25007springbootdelshare.usecase.PresenceUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** Beranda: tampilan seperti prototipe untuk mahasiswa; kartu ringkasan untuk admin. */
@Route(value = "", layout = MainLayout.class)
@PageTitle("Beranda | DelShare")
public class HomeView extends HtmlPage {

    public HomeView(AuthSession session, ItemUseCase items, LoanUseCase loans, AdminUseCase admin,
            PresenceUseCase presence, ContributionUseCase contributions, ReportUseCase reports) {
        User me = session.user();
        if (me.isAdmin()) {
            var d = admin.dashboard(me.id());
            java.util.Map<Integer, User> users = new java.util.HashMap<>();
            admin.students(me.id()).forEach(u -> users.put(u.id(), u));
            render(TplAdmin.dashboard(d, reports.listAll(me.id()), users));
            return;
        }
        var mine = loans.activity(me.id(), Scope.ALL, null).stream()
                .filter(v -> v.loan().status().isActive()).limit(4)
                .map(v -> new Tpl.MiniLoan(v, v.loan().ownerId().equals(me.id()), loans.daysLeft(v.loan()))).toList();
        long incoming = loans.activity(me.id(), Scope.INCOMING, null).stream()
                .filter(v -> v.loan().status() == LoanStatus.MENUNGGU_PERSETUJUAN).count();
        List<User> online = presence.online(me.id());
        render(Tpl.home(me, contributions.score(me.id()).semester(), items.suggestions(9), mine, incoming, online,
                LocalDateTime.now()));
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> form) {
        if ("search".equals(action)) {
            String q = form.getOrDefault("q", "").trim();
            UI.getCurrent().navigate(q.isEmpty() ? "search" : "search?q=" + java.net.URLEncoder.encode(q,
                    java.nio.charset.StandardCharsets.UTF_8));
        }
    }
}
