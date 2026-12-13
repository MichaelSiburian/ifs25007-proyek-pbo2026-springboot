package org.delcom.ifs25007springbootdelshare.domain.repository;

import org.delcom.ifs25007springbootdelshare.domain.entity.UserNotification;
import java.util.List;

public interface INotificationRepository extends IRepository<UserNotification, Integer> {

    /** Notifikasi seorang pengguna, yang terbaru di atas. */
    List<UserNotification> findByUserId(Integer userId);
}
