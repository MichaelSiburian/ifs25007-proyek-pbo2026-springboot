package org.delcom.ifs25007springbootdelshare.adapter.repository.inmemory;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.repository.*;
import java.util.Comparator;
import java.util.List;

public class InMemoryNotificationRepository extends InMemoryRepository<UserNotification>
        implements INotificationRepository {

    public InMemoryNotificationRepository() {
        super(UserNotification::id, UserNotification::withId);
    }

    @Override
    public List<UserNotification> findByUserId(Integer userId) {
        return where(n -> n.userId().equals(userId)).stream()
                .sorted(Comparator.comparing(UserNotification::id).reversed())
                .toList();
    }
}
