package org.delcom.ifs25007springbootdelshare.adapter.security;

import org.delcom.ifs25007springbootdelshare.domain.port.IPasswordHasher;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/** Hash password dengan BCrypt (bergaram otomatis dan adaptif). */
public class BcryptPasswordHasher implements IPasswordHasher {

    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();

    @Override
    public String hash(String raw) {
        return ENCODER.encode(raw);
    }

    @Override
    public boolean matches(String raw, String hash) {
        return hash != null && ENCODER.matches(raw, hash);
    }
}
