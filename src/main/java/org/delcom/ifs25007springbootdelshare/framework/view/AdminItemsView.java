package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.AdminUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.ModerationUseCase;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.HashMap;
import java.util.Map;

/** Admin: moderasi barang; tangguhkan dengan alasan, pulihkan, hubungi pemilik (R.aitems prototipe). */
@Route(value = "admin/items", layout = MainLayout.class)
@PageTitle("Moderasi Barang | DelShare")
public class AdminItemsView extends HtmlPage {

    private final ModerationUseCase moderation;
    private final AdminUseCase admin;
    private final AuthSession session;
    private boolean deleted;

    public AdminItemsView(ModerationUseCase moderation, AdminUseCase admin, AuthSession session) {
        this.moderation = moderation;
        this.admin = admin;
        this.session = session;
        redraw();
    }

    private void redraw() {
        Map<Integer, User> owners = new HashMap<>();
        admin.students(session.user().id()).forEach(u -> owners.put(u.id(), u));
        render(TplAdmin.items(moderation.listItems(deleted), deleted, owners));
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> form) {
        Integer me = session.user().id();
        try {
            switch (action) {
                case "tab" -> deleted = "deleted".equals(arg);
                case "restore" -> moderation.restore(me, Integer.valueOf(arg));
                case "suspend" -> {
                    String reason = form.getOrDefault("reason", "").trim();
                    if (reason.isEmpty()) {
                        inlineError("xe" + arg, "Alasan wajib diisi.");
                        return;
                    }
                    moderation.removeByAdmin(me, Integer.valueOf(arg), reason);
                }
                default -> {
                    return;
                }
            }
            redraw();
        } catch (DomainException e) {
            Ui.error(e.getMessage());
        }
    }
}
