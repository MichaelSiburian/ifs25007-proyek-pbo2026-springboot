package org.delcom.ifs25007springbootdelshare.framework.auth;

import org.delcom.ifs25007springbootdelshare.framework.view.AdminItemsView;
import org.delcom.ifs25007springbootdelshare.framework.view.AdminReportsView;
import org.delcom.ifs25007springbootdelshare.framework.view.HomeView;
import org.delcom.ifs25007springbootdelshare.framework.view.LandingView;
import org.delcom.ifs25007springbootdelshare.framework.view.LoginView;
import org.delcom.ifs25007springbootdelshare.framework.view.RegisterView;
import org.delcom.ifs25007springbootdelshare.framework.view.UserMovementsView;
import org.delcom.ifs25007springbootdelshare.framework.view.UsersView;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.server.ServiceInitEvent;
import com.vaadin.flow.server.VaadinServiceInitListener;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * Penjaga rute: anonim hanya boleh /welcome (halaman muka), /login, dan /register, pengguna login yang membuka halaman anonim
 * dialihkan ke /, dan rute khusus admin ditolak untuk mahasiswa.
 */
@Component
public class RouteGuard implements VaadinServiceInitListener {

    private static final Set<Class<?>> ANONYMOUS = Set.of(LandingView.class, LoginView.class, RegisterView.class);
    private static final Set<Class<?>> ADMIN_ONLY = Set.of(UsersView.class, UserMovementsView.class,
            AdminReportsView.class, AdminItemsView.class);

    private final AuthSession session;

    public RouteGuard(AuthSession session) {
        this.session = session;
    }

    @Override
    public void serviceInit(ServiceInitEvent event) {
        event.getSource().addUIInitListener(uiEvent -> uiEvent.getUI().addBeforeEnterListener(this::guard));
    }

    private void guard(BeforeEnterEvent event) {
        Class<?> target = event.getNavigationTarget();
        boolean anonymousPage = ANONYMOUS.contains(target);
        boolean loggedIn = session.isLoggedIn() || session.restore();
        if (!loggedIn && !anonymousPage) {
            // halaman muka publik hanya untuk alamat utama; tautan dalam ke halaman lain tetap diarahkan ke login
            event.forwardTo(target == HomeView.class ? LandingView.class : LoginView.class);
        } else if (loggedIn && anonymousPage) {
            event.forwardTo(HomeView.class);
        } else if (loggedIn && ADMIN_ONLY.contains(target) && !session.isAdmin()) {
            event.forwardTo(HomeView.class);
        }
    }
}
