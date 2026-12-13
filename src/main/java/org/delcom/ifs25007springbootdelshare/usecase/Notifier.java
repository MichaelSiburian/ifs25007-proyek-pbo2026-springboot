package org.delcom.ifs25007springbootdelshare.usecase;

import org.delcom.ifs25007springbootdelshare.domain.entity.NotificationAction;
import org.delcom.ifs25007springbootdelshare.domain.entity.UserNotification;
import org.delcom.ifs25007springbootdelshare.domain.repository.INotificationRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;

/** Membuat notifikasi untuk pengguna (dipakai semua use case). */
public class Notifier {

    private final INotificationRepository notifications;
    private final Clock clock;

    public Notifier(INotificationRepository notifications, Clock clock) {
        this.notifications = notifications;
        this.clock = clock;
    }

    public void notify(Integer userId, String title, String text, String icon) {
        notify(userId, title, text, icon, NotificationAction.ACTIVITY, null);
    }

    public void notify(Integer userId, String title, String text, String icon, NotificationAction action,
            Integer ref) {
        notifications.save(new UserNotification(null, userId, title, text, icon, LocalDate.now(clock),
                LocalTime.now(clock).withNano(0), true, action, ref));
    }
}
