package org.delcom.ifs25007springbootdelshare.framework.auth;

import org.delcom.ifs25007springbootdelshare.adapter.security.RememberCookie;
import org.delcom.ifs25007springbootdelshare.adapter.security.TokenSigner;
import org.delcom.ifs25007springbootdelshare.domain.entity.GoogleProfile;
import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.domain.exception.EntityNotFoundException;
import org.delcom.ifs25007springbootdelshare.usecase.AuthUseCase;
import com.vaadin.flow.server.VaadinRequest;
import com.vaadin.flow.server.VaadinResponse;
import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.server.VaadinSession;
import jakarta.servlet.http.Cookie;
import java.time.Duration;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Sesi login: atribut VaadinSession + cookie "ingat saya" bertanda tangan + penanda LOGGED_OUT_KEY. */
@Component
public class AuthSession {

    public static final String USER_KEY = "delshare.userId";
    public static final String LOGGED_OUT_KEY = "delshare.loggedOut";
    public static final String GOOGLE_PENDING_KEY = "delshare.googlePending";
    public static final String COOKIE = "delshare_token";
    private static final Duration REMEMBER = Duration.ofDays(14);

    private final AuthUseCase auth;
    private final TokenSigner signer;
    private final boolean secureCookie;

    public AuthSession(AuthUseCase auth, TokenSigner signer,
            @Value("${SESSION_COOKIE_SECURE:true}") boolean secureCookie) {
        this.auth = auth;
        this.signer = signer;
        this.secureCookie = secureCookie;
    }

    /** Pengguna yang sedang login pada sesi ini (kosong bila belum login atau akun sudah dihapus/diblokir). */
    public Optional<User> currentUser() {
        Object id = VaadinSession.getCurrent().getAttribute(USER_KEY);
        if (!(id instanceof Integer uid)) {
            return Optional.empty();
        }
        try {
            User user = auth.findUser(uid);
            if (user.blocked()) {
                clear();
                return Optional.empty();
            }
            return Optional.of(user);
        } catch (EntityNotFoundException e) {
            clear();
            return Optional.empty();
        }
    }

    public User user() {
        return currentUser().orElseThrow(() -> new IllegalStateException("Belum login"));
    }

    public boolean isLoggedIn() {
        return currentUser().isPresent();
    }

    public boolean isAdmin() {
        return currentUser().map(User::isAdmin).orElse(false);
    }

    public void login(User user) {
        VaadinSession session = VaadinSession.getCurrent();
        session.setAttribute(USER_KEY, user.id());
        session.setAttribute(LOGGED_OUT_KEY, null);
        writeCookie(signer.issue(user.id(), REMEMBER), (int) REMEMBER.toSeconds());
    }

    /** Identitas Google yang sudah terverifikasi tetapi belum punya akun; menunggu data tambahan di halaman daftar. */
    public Optional<GoogleProfile> pendingGoogle() {
        return Optional.ofNullable(VaadinSession.getCurrent().getAttribute(GOOGLE_PENDING_KEY))
                .filter(GoogleProfile.class::isInstance).map(GoogleProfile.class::cast);
    }

    public void setPendingGoogle(GoogleProfile profile) {
        VaadinSession.getCurrent().setAttribute(GOOGLE_PENDING_KEY, profile);
    }

    public void clearPendingGoogle() {
        VaadinSession.getCurrent().setAttribute(GOOGLE_PENDING_KEY, null);
    }

    public void logout() {
        clear();
        VaadinSession.getCurrent().setAttribute(LOGGED_OUT_KEY, Boolean.TRUE);
        writeCookie("", 0);
    }

    /** Mencoba memulihkan login dari cookie (kecuali pengguna baru saja logout). */
    public boolean restore() {
        VaadinSession session = VaadinSession.getCurrent();
        VaadinRequest request = VaadinService.getCurrentRequest();
        if (Boolean.TRUE.equals(session.getAttribute(LOGGED_OUT_KEY)) || request == null
                || request.getCookies() == null) {
            return false;
        }
        for (Cookie c : request.getCookies()) {
            if (COOKIE.equals(c.getName())) {
                Optional<Integer> id = signer.verify(c.getValue());
                if (id.isPresent()) {
                    session.setAttribute(USER_KEY, id.get());
                    return isLoggedIn();
                }
            }
        }
        return false;
    }

    private void clear() {
        VaadinSession.getCurrent().setAttribute(USER_KEY, null);
    }

    private void writeCookie(String value, int maxAgeSeconds) {
        VaadinResponse response = VaadinService.getCurrentResponse();
        VaadinRequest request = VaadinService.getCurrentRequest();
        if (response == null) {
            return;
        }
        Cookie cookie = RememberCookie.build(COOKIE, value, maxAgeSeconds, secureCookie,
                request != null && request.isSecure());
        response.addCookie(cookie);
    }
}
