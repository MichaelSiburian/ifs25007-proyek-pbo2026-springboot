package org.delcom.ifs25007springbootdelshare.adapter.repository.inmemory;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.repository.*;
import java.util.Optional;

public class InMemoryUserRepository extends InMemoryRepository<User> implements IUserRepository {

    public InMemoryUserRepository() {
        super(User::id, User::withId);
    }

    @Override
    public Optional<User> findByLogin(String login) {
        return firstWhere(u -> u.username().equalsIgnoreCase(login) || u.email().equalsIgnoreCase(login)
                || u.nim().equalsIgnoreCase(login));
    }

    @Override
    public boolean existsByUsername(String username) {
        return firstWhere(u -> u.username().equalsIgnoreCase(username)).isPresent();
    }

    @Override
    public boolean existsByEmail(String email) {
        return firstWhere(u -> u.email().equalsIgnoreCase(email)).isPresent();
    }

    @Override
    public boolean existsByNim(String nim) {
        return firstWhere(u -> u.nim().equalsIgnoreCase(nim)).isPresent();
    }
}
