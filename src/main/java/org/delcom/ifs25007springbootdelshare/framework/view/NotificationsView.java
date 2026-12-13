package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.NotificationUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.time.LocalDate;
import java.util.Map;

/** Notifikasi dengan filter Semua/Belum dibaca (R.notif prototipe). */
@Route(value = "notifications", layout = MainLayout.class)
@PageTitle("Notifikasi | DelShare")
public class NotificationsView extends HtmlPage {

    private final NotificationUseCase notifications;
    private final AuthSession session;
    private boolean unreadOnly;

    public NotificationsView(NotificationUseCase notifications, AuthSession session) {
        this.notifications = notifications;
        this.session = session;
        redraw();
    }

    private void redraw() {
        render(TplMisc.notifications(notifications.list(session.user().id(), unreadOnly), unreadOnly, LocalDate.now()));
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> form) {
        Integer me = session.user().id();
        switch (action) {
            case "filter" -> {
                unreadOnly = "un".equals(arg);
                redraw();
            }
            case "readAll" -> {
                notifications.markAllRead(me);
                redraw();
            }
            case "open" -> {
                var n = notifications.open(me, Integer.valueOf(arg));
                UI.getCurrent().navigate(switch (n.action()) {
                    case CHAT -> "chat/" + n.actionRef();
                    case REPORT -> "report-detail/" + n.actionRef();
                    case ACTIVITY -> "activity";
                    case NONE -> "notifications";
                });
            }
            default -> {
                // aksi tidak dikenal diabaikan
            }
        }
    }
}
