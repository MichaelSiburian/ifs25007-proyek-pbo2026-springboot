package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.ProfileUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.ProfileUseCase.InfoCommand;
import org.delcom.ifs25007springbootdelshare.usecase.Upload;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.List;
import java.util.Map;

/** Informasi pribadi dan foto profil (R.info prototipe). */
@Route(value = "info", layout = MainLayout.class)
@PageTitle("Informasi Pribadi | DelShare")
public class InfoView extends HtmlPage {

    private final ProfileUseCase profile;
    private final AuthSession session;

    public InfoView(ProfileUseCase profile, AuthSession session) {
        this.profile = profile;
        this.session = session;
        render(TplMisc.info(profile.get(session.user().id()), RegisterView.PRODI, RegisterView.ANGKATAN));
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> form) {
        if (!"saveInfo".equals(action)) {
            return;
        }
        Integer id = session.user().id();
        try {
            profile.updateInfo(id, new InfoCommand(form.get("name"), form.get("nim"), form.get("prodi"), form.get("angkatan"),
                    form.get("email"), form.get("wa")));
            List<Upload> photo = uploads("photo:");
            if (!photo.isEmpty()) {
                profile.updatePhoto(id, photo.get(0));
            }
            Ui.ok("Informasi pribadi disimpan");
            UI.getCurrent().getPage().getHistory().back();
        } catch (DomainException e) {
            inlineError("ue", e.getMessage());
        }
    }
}
