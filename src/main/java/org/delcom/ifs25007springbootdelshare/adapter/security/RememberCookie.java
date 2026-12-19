package org.delcom.ifs25007springbootdelshare.adapter.security;

import jakarta.servlet.http.Cookie;

/** Pembuat cookie "ingat saya": HttpOnly, path /, SameSite=Lax eksplisit, dan Secure sesuai konfigurasi. */
public final class RememberCookie {

    private RememberCookie() {
    }

    /**
     * @param secure true bila cookie hanya boleh dikirim lewat HTTPS (SESSION_COOKIE_SECURE, bawaan true)
     * @param requestIsSecure true bila permintaan saat ini sendiri HTTPS; salah satunya cukup untuk menandai Secure
     */
    public static Cookie build(String name, String value, int maxAgeSeconds, boolean secure,
            boolean requestIsSecure) {
        Cookie cookie = new Cookie(name, value);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setMaxAge(maxAgeSeconds);
        cookie.setSecure(secure || requestIsSecure);
        cookie.setAttribute("SameSite", "Lax");
        return cookie;
    }
}
