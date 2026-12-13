package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.ContributionUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.ProfileUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.Upload;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.Map;
import java.util.Optional;

/** Profil Saya: identitas, reputasi, barang yang dibagikan, dan kontribusi semester. */
@Route(value = "profile", layout = MainLayout.class)
@PageTitle("Profil | DelShare")
public class ProfileView extends HtmlPage {

    private final ProfileUseCase profile;
    private final ContributionUseCase contributions;
    private final AuthSession session;
    private String tab = "items";

    public ProfileView(ProfileUseCase profile, ContributionUseCase contributions, AuthSession session) {
        this.profile = profile;
        this.contributions = contributions;
        this.session = session;
        redraw();
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> form) {
        switch (action) {
            case "logout" -> {
                session.logout();
                UI.getCurrent().navigate("welcome");
            }
            case "ptab" -> {
                tab = arg;
                redraw();
            }
            case "removePhoto" -> {
                profile.removePhoto(session.user().id());
                Ui.ok("Foto profil dihapus");
                photoChanged();
            }
            default -> {
                // tidak ada aksi lain
            }
        }
    }

    @Override
    protected void onUpload(String key, Upload upload) {
        if ("avatar".equals(key) && upload != null) {
            profile.updatePhoto(session.user().id(), upload);
            Ui.ok("Foto profil diperbarui");
            photoChanged();
        }
    }

    /** Menggambar ulang halaman dan bilah atas agar semua avatar langsung sama. */
    private void photoChanged() {
        redraw();
        Optional<Component> parent = getParent();
        while (parent.isPresent()) {
            if (parent.get() instanceof MainLayout layout) {
                layout.refresh();
                return;
            }
            parent = parent.get().getParent();
        }
    }

    private void redraw() {
        var me = profile.get(session.user().id());
        if (me.isAdmin()) {
            render(TplMisc.profile(me, null, null, ""));
            return;
        }
        String panel = "score".equals(tab)
                ? TplMisc.profileContribution(contributions.summary(me.id()), contributions.summaryPdf(me.id()))
                : TplMisc.profileItems(profile.sharedItems(me.id()));
        render(TplMisc.profile(me, profile.stats(me.id()), tab, panel));
    }
}
