package org.delcom.ifs25007springbootdelshare.usecase;

import org.delcom.ifs25007springbootdelshare.domain.entity.UserNotification;
import org.delcom.ifs25007springbootdelshare.domain.exception.AccessDeniedException;
import org.delcom.ifs25007springbootdelshare.domain.exception.EntityNotFoundException;
import org.delcom.ifs25007springbootdelshare.domain.repository.INotificationRepository;
import java.util.List;

/** Daftar notifikasi, penandaan dibaca, dan penghitung belum dibaca. */
public class NotificationUseCase {

    private final INotificationRepository notifications;

    public NotificationUseCase(INotificationRepository notifications) {
        this.notifications = notifications;
    }

    public List<UserNotification> list(Integer userId, boolean unreadOnly) {
        return notifications.findByUserId(userId).stream().filter(n -> !unreadOnly || n.unread()).toList();
    }

    public long unreadCount(Integer userId) {
        return notifications.findByUserId(userId).stream().filter(UserNotification::unread).count();
    }

    /** Menandai satu notifikasi sebagai dibaca dan mengembalikannya (untuk navigasi). */
    public UserNotification open(Integer userId, Integer notificationId) {
        UserNotification n = notifications.findById(notificationId)
                .orElseThrow(() -> new EntityNotFoundException("Notifikasi tidak ditemukan."));
        if (!n.userId().equals(userId)) {
            throw new AccessDeniedException("Notifikasi ini bukan milikmu.");
        }
        return notifications.save(n.asRead());
    }

    public void markAllRead(Integer userId) {
        notifications.findByUserId(userId).stream().filter(UserNotification::unread)
                .forEach(n -> notifications.save(n.asRead()));
    }
}
