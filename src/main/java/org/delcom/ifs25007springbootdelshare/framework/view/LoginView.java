package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.domain.entity.GoogleProfile;
import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.domain.port.IGoogleIdentity;
import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.AuthUseCase;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.Map;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;

/**
 * Halaman masuk (anonim) dengan tampilan terbelah seperti prototipe; id uji: login-username/password/submit.
 * Di atas formulir manual ada tombol "Masuk dengan Google"; email Google yang belum punya akun dialihkan ke halaman
 * daftar untuk melengkapi data.
 */
@Route("login")
@PageTitle("Masuk | DelShare")
public class LoginView extends HtmlPage {

    private final AuthUseCase auth;
    private final AuthSession session;
    private final IGoogleIdentity google;
    private final String demoPassword;

    public LoginView(AuthUseCase auth, AuthSession session, IGoogleIdentity google,
            @Value("${app.demo-login:false}") boolean demoLogin, @Value("${DEMO_PASSWORD:}") String demoPassword) {
        this.auth = auth;
        this.session = session;
        this.google = google;
        this.demoPassword = demoPassword;
        render(Tpl.login(demoLogin && !demoPassword.isBlank(), google.enabled()));
        if (google.enabled()) {
            initGoogle(google.webConfig());
        }
    }

    @Override
    protected void onAttach(AttachEvent event) {
        super.onAttach(event);
        event.getUI().getElement().getClassList().remove("appin");
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> form) {
        switch (action) {
            case "login" -> signIn(form.getOrDefault("u", ""), form.getOrDefault("p", ""));
            case "demo" -> signIn(arg, demoPassword);
            case "forgot" -> Ui.error("Hubungi admin kemahasiswaan untuk mengatur ulang password.");
            case "google" -> googleSignIn(arg);
            case "google-off" -> inlineError("ge", GoogleMessages.NOT_CONFIGURED);
            default -> { }
        }
    }

    private void signIn(String user, String password) {
        try {
            session.login(auth.login(user, password));
            UI.getCurrent().navigate("");
        } catch (DomainException e) {
            inlineError("le", e.getMessage());
        }
    }

    private void googleSignIn(String idToken) {
        Optional<GoogleProfile> profile = google.verify(idToken);
        if (profile.isEmpty()) {
            inlineError("ge", GoogleMessages.VERIFY_FAILED);
            return;
        }
        try {
            Optional<User> existing = auth.loginWithGoogle(profile.get());
            if (existing.isPresent()) {
                session.login(existing.get());
                UI.getCurrent().navigate("");
                return;
            }
        } catch (DomainException e) {
            inlineError("ge", e.getMessage());
            return;
        }
        // belum punya akun: lanjut melengkapi data di halaman daftar
        session.setPendingGoogle(profile.get());
        Ui.ok("Akun Google terhubung. Lengkapi data untuk membuat akun DelShare.");
        UI.getCurrent().navigate("register");
    }
}
