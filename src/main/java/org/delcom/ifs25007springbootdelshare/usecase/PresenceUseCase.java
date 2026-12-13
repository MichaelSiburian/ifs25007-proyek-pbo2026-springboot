package org.delcom.ifs25007springbootdelshare.usecase;

import org.delcom.ifs25007springbootdelshare.domain.entity.User;
import org.delcom.ifs25007springbootdelshare.domain.repository.IUserRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/** Pengguna aktif: dianggap online bila terlihat dalam 5 menit terakhir. */
public class PresenceUseCase {

    public static final Duration ONLINE_WINDOW = Duration.ofMinutes(5);

    private final IUserRepository users;
    private final Clock clock;

    public PresenceUseCase(IUserRepository users, Clock clock) {
        this.users = users;
        this.clock = clock;
    }

    public void touch(Integer userId) {
        users.findById(userId).ifPresent(u -> users.save(u.withLastSeenAt(LocalDateTime.now(clock))));
    }

    /** Pengguna yang sedang online; pengguna yang bertanya selalu di urutan pertama. */
    public List<User> online(Integer viewerId) {
        LocalDateTime now = LocalDateTime.now(clock);
        return users.findAll().stream()
                .filter(u -> u.id().equals(viewerId)
                        || (u.lastSeenAt() != null && Duration.between(u.lastSeenAt(), now).compareTo(ONLINE_WINDOW) < 0))
                .sorted(Comparator.comparing((User u) -> !u.id().equals(viewerId)).thenComparing(User::name))
                .toList();
    }
}
