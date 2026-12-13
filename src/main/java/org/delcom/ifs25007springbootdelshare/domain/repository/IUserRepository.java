package org.delcom.ifs25007springbootdelshare.domain.repository;

import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import java.util.Optional;

public interface IUserRepository extends IRepository<User, Integer> {

    /** Mencari berdasarkan username, email, atau NIM (tanpa membedakan huruf besar/kecil). */
    Optional<User> findByLogin(String login);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByNim(String nim);
}
