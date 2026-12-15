package org.delcom.ifs25007springbootdelshare.framework.view;

import org.delcom.ifs25007springbootdelshare.domain.entity.GoogleProfile;
import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.domain.exception.DomainException;
import org.delcom.ifs25007springbootdelshare.domain.port.IGoogleIdentity;
import org.delcom.ifs25007springbootdelshare.framework.auth.AuthSession;
import org.delcom.ifs25007springbootdelshare.usecase.AuthUseCase;
import org.delcom.ifs25007springbootdelshare.usecase.AuthUseCase.GoogleRegisterCommand;
import org.delcom.ifs25007springbootdelshare.usecase.AuthUseCase.RegisterCommand;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Halaman registrasi (anonim), tampilan terbelah seperti prototipe. Pilihan: daftar cepat dengan Google (lalu
 * melengkapi data yang belum ada) atau isi manual.
 */
@Route("register")
@PageTitle("Daftar | DelShare")
public class RegisterView extends HtmlPage {

    public static final List<String> PRODI = List.of("D3 Teknologi Informasi", "D3 Teknologi Komputer",
            "D4 Teknologi Rekayasa Perangkat Lunak", "S1 Informatika", "S1 Sistem Informasi", "S1 Teknik Elektro",
            "S1 Manajemen Rekayasa", "S1 Bioteknologi", "S1 Teknik Bioproses", "S1 Teknik Metalurgi");
    public static final List<String> ANGKATAN = List.of("2021", "2022", "2023", "2024", "2025", "2026");

    private final AuthUseCase auth;
    private final AuthSession session;
    private final IGoogleIdentity google;

    public RegisterView(AuthUseCase auth, AuthSession session, IGoogleIdentity google) {
        this.auth = auth;
        this.session = session;
        this.google = google;
        Optional<GoogleProfile> pending = session.pendingGoogle();
        if (pending.isPresent()) {
            showGoogleStep(pending.get());
        } else {
            showStart();
        }
    }

    @Override
    protected void onAttach(AttachEvent event) {
        super.onAttach(event);
        event.getUI().getElement().getClassList().remove("appin");
    }

    private void showStart() {
        render(Tpl.register(PRODI, ANGKATAN, google.enabled()));
        if (google.enabled()) {
            initGoogle(google.webConfig());
        }
    }

    private void showGoogleStep(GoogleProfile profile) {
        render(Tpl.registerGoogle(profile, PRODI, ANGKATAN, suggestUsername(profile.email())));
    }

    /** Saran username dari bagian depan email (huruf kecil, hanya karakter yang diizinkan). */
    static String suggestUsername(String email) {
        String local = email == null ? "" : email.substring(0, email.indexOf('@') < 0 ? email.length() : email.indexOf('@'));
        String s = local.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_.]", "");
        return s.length() > 30 ? s.substring(0, 30) : s;
    }

    @Override
    protected void handle(String action, String arg, Map<String, String> f) {
        switch (action) {
            case "register" -> registerManual(f);
            case "google" -> googleStart(arg);
            case "register-google" -> registerGoogle(f);
            case "google-cancel" -> {
                session.clearPendingGoogle();
                showStart();
            }
            case "google-off" -> inlineError("ge", GoogleMessages.NOT_CONFIGURED);
            default -> { }
        }
    }

    private void registerManual(Map<String, String> f) {
        try {
            auth.register(new RegisterCommand(f.get("username"), f.get("fullName"), f.get("nim"), f.get("angkatan"),
                    f.get("prodi"), f.get("email"), f.get("wa"), f.get("pw"), f.get("pw2"), flag(f, "agree")));
            Ui.ok("Registrasi berhasil. Silakan masuk.");
            UI.getCurrent().navigate("login");
        } catch (DomainException e) {
            inlineError("rer", e.getMessage());
        }
    }

    /** Token Google diterima: bila emailnya sudah punya akun langsung masuk, bila belum minta data tambahan. */
    private void googleStart(String idToken) {
        Optional<GoogleProfile> profile = google.verify(idToken);
        if (profile.isEmpty()) {
            inlineError("ge", GoogleMessages.VERIFY_FAILED);
            return;
        }
        try {
            Optional<User> existing = auth.loginWithGoogle(profile.get());
            if (existing.isPresent()) {
                session.login(existing.get());
                Ui.ok("Akun ini sudah terdaftar, kamu langsung masuk.");
                UI.getCurrent().navigate("");
                return;
            }
        } catch (DomainException e) {
            inlineError("ge", e.getMessage());
            return;
        }
        session.setPendingGoogle(profile.get());
        showGoogleStep(profile.get());
    }

    private void registerGoogle(Map<String, String> f) {
        Optional<GoogleProfile> pending = session.pendingGoogle();
        if (pending.isEmpty()) {
            Ui.error("Sesi Google berakhir. Silakan ulangi.");
            showStart();
            return;
        }
        try {
            User user = auth.registerWithGoogle(pending.get(), new GoogleRegisterCommand(f.get("username"),
                    f.get("fullName"), f.get("nim"), f.get("angkatan"), f.get("prodi"), f.get("wa"),
                    flag(f, "agree")));
            session.clearPendingGoogle();
            session.login(user);
            Ui.ok("Selamat datang di DelShare, " + user.firstName() + "!");
            UI.getCurrent().navigate("");
        } catch (DomainException e) {
            inlineError("rer", e.getMessage());
        }
    }
}
