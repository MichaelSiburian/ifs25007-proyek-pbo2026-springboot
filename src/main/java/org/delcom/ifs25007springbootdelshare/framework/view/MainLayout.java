package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.ChatUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.NotificationUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.PresenceUseCase;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.RouterLayout;
import java.util.List;
import java.util.Map;

/** Kerangka halaman: top bar, area konten (.wrap), dan menu bawah untuk layar kecil — sama seperti prototipe. */
public class MainLayout extends Div implements RouterLayout, AfterNavigationObserver {

    private static final int POLL_MS = 20_000;

    private final AuthSession session;
    private final NotificationUseCase notifications;
    private final ChatUseCase chats;
    private final PresenceUseCase presence;
    private final Frame header = new Frame();
    private final Frame bottom = new Frame();
    private final Main main = new Main();
    private String current = "";

    public MainLayout(AuthSession session, NotificationUseCase notifications, ChatUseCase chats,
            PresenceUseCase presence) {
        this.session = session;
        this.notifications = notifications;
        this.chats = chats;
        this.presence = presence;
        main.addClassName("wrap");
        header.addClassName("dsframe");
        bottom.addClassName("dsframe");
        add(header, main, bottom);
    }

    /** Bagian kerangka yang menangani klik menu (keluar, navigasi). */
    private final class Frame extends HtmlPage {
        @Override
        protected void handle(String action, String arg, Map<String, String> form) {
            if ("logout".equals(action)) {
                session.logout();
                UI.getCurrent().navigate("welcome");
            }
        }

        void show(String html) {
            render(html);
        }
    }

    @Override
    public void showRouterLayoutContent(HasElement content) {
        main.removeAll();
        if (content != null) {
            main.getElement().appendChild(content.getElement());
        }
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        UI ui = attachEvent.getUI();
        ui.getElement().getClassList().add("appin");
        ui.setPollInterval(POLL_MS);
        ui.addPollListener(e -> refresh());
        refresh();
    }

    @Override
    public void afterNavigation(AfterNavigationEvent event) {
        current = event.getLocation().getPath();
        refresh();
    }

    /** Menggambar ulang bilah atas dan menu bawah. */
    void refresh() {
        session.currentUser().ifPresent(me -> {
            presence.touch(me.id());
            List<Tpl.NavLink> links = links(me);
            long unread = notifications.unreadCount(me.id());
            long chat = chats.unreadTotal(me.id());
            header.show(Tpl.header(me, links, current, unread, chat));
            bottom.show(Tpl.bottomNav(me.isAdmin(), links, current, chat));
        });
    }

    private static List<Tpl.NavLink> links(User me) {
        if (me.isAdmin()) {
            return List.of(new Tpl.NavLink("", "Dashboard", false), new Tpl.NavLink("users", "Pengguna", false),
                    new Tpl.NavLink("admin/reports", "Laporan", false), new Tpl.NavLink("admin/items", "Barang", false),
                    new Tpl.NavLink("chat", "Pesan", true));
        }
        return List.of(new Tpl.NavLink("", "Beranda", false), new Tpl.NavLink("search", "Cari", false),
                new Tpl.NavLink("activity", "Aktivitas", false), new Tpl.NavLink("chat", "Pesan", true),
                new Tpl.NavLink("impact", "Dampak", false));
    }
}
