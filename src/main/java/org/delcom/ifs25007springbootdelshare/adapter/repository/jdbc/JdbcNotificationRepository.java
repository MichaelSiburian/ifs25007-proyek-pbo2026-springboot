package org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.repository.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class JdbcNotificationRepository extends AbstractJdbcRepository<UserNotification>
        implements INotificationRepository {

    public JdbcNotificationRepository(Jdbc jdbc) {
        super(jdbc, "notifications", "user_id", "title", "body", "icon", "notif_date", "notif_time", "unread",
                "action_type", "action_ref");
    }

    @Override
    protected UserNotification map(ResultSet rs) throws SQLException {
        return new UserNotification(rs.getInt("id"), rs.getInt("user_id"), rs.getString("title"),
                rs.getString("body"), rs.getString("icon"), Cols.date(rs, "notif_date"),
                Cols.time(rs, "notif_time"), rs.getBoolean("unread"),
                Cols.enumOf(rs, "action_type", NotificationAction.class), Cols.integer(rs, "action_ref"));
    }

    @Override
    protected Object[] values(UserNotification n) {
        return new Object[] {n.userId(), n.title(), n.text(), n.icon(), n.date(), n.time(), n.unread(), n.action(),
            n.actionRef()};
    }

    @Override
    protected Integer idOf(UserNotification n) {
        return n.id();
    }

    @Override
    protected UserNotification withId(UserNotification n, Integer id) {
        return n.withId(id);
    }

    @Override
    public List<UserNotification> findByUserId(Integer userId) {
        return jdbc.query(selectAll() + " WHERE user_id = ? ORDER BY id DESC", this::map, userId);
    }
}
