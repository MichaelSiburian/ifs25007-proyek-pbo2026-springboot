package org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.repository.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class JdbcChatRepository extends AbstractJdbcRepository<ChatMessage> implements IChatRepository {

    public JdbcChatRepository(Jdbc jdbc) {
        super(jdbc, "chat_messages", "sender_id", "receiver_id", "msg_kind", "body", "attachment_path",
                "attachment_name", "sent_at", "is_read");
    }

    @Override
    protected ChatMessage map(ResultSet rs) throws SQLException {
        return new ChatMessage(rs.getInt("id"), rs.getInt("sender_id"), rs.getInt("receiver_id"),
                Cols.enumOf(rs, "msg_kind", MessageKind.class), rs.getString("body"),
                rs.getString("attachment_path"), rs.getString("attachment_name"), Cols.dateTime(rs, "sent_at"),
                rs.getBoolean("is_read"));
    }

    @Override
    protected Object[] values(ChatMessage m) {
        return new Object[] {m.senderId(), m.receiverId(), m.kind(), m.text(), m.attachmentPath(),
            m.attachmentName(), m.sentAt(), m.read()};
    }

    @Override
    protected Integer idOf(ChatMessage m) {
        return m.id();
    }

    @Override
    protected ChatMessage withId(ChatMessage m, Integer id) {
        return m.withId(id);
    }

    @Override
    public List<ChatMessage> findBetween(Integer userA, Integer userB) {
        return jdbc.query(selectAll() + " WHERE (sender_id = ? AND receiver_id = ?) OR (sender_id = ? AND receiver_id = ?)"
                + " ORDER BY id", this::map, userA, userB, userB, userA);
    }

    @Override
    public List<ChatMessage> findInvolving(Integer userId) {
        return jdbc.query(selectAll() + " WHERE sender_id = ? OR receiver_id = ? ORDER BY id", this::map, userId,
                userId);
    }
}
