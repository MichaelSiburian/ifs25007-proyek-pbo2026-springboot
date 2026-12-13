package org.delcom.ifs25007springbootdelshare.domain.port;

/** Hash password satu arah yang lambat dan bergaram (BCrypt). */
public interface IPasswordHasher {

    String hash(String raw);

    boolean matches(String raw, String hash);
}
