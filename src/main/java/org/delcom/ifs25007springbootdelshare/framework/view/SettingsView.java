package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.ProfileUseCase;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.Map;

/** Pengaturan: ganti password dan keluar (R.settings prototipe). */
@Route(value = "settings", layout = MainLayout.class)
@PageTitle("Pengaturan | DelShare")
public class SettingsView extends HtmlPage {

    private final ProfileUseCase profile;
    private final AuthSession session;

    public SettingsView(ProfileUseCase profile, AuthSession session) {
        this.profile = profile;
        this.session = session;
        render(TplMisc.settings());
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> form) {
        if ("logout".equals(action)) {
            session.logout();
            UI.getCurrent().navigate("welcome");
        } else if ("savePw".equals(action)) {
            try {
                profile.changePassword(session.user().id(), form.getOrDefault("old", ""), form.getOrDefault("fresh", ""));
                Ui.ok("Password diperbarui");
                render(TplMisc.settings());
            } catch (DomainException e) {
                inlineError("pe", e.getMessage());
            }
        }
    }
}
