package org.delcom.ifs25007springbootdelshare.domain.entity;

import java.time.LocalDate;
import java.time.LocalTime;

/** Notifikasi untuk seorang pengguna. */
public record UserNotification(
        Integer id,
        Integer userId,
        String title,
        String text,
        String icon,
        LocalDate date,
        LocalTime time,
        boolean unread,
        NotificationAction action,
        Integer actionRef) {

    public UserNotification withId(Integer newId) {
        return new UserNotification(newId, userId, title, text, icon, date, time, unread, action, actionRef);
    }

    public UserNotification asRead() {
        return new UserNotification(id, userId, title, text, icon, date, time, false, action, actionRef);
    }
}
