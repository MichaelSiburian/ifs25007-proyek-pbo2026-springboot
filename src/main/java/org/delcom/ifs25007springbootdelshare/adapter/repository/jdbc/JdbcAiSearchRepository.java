package org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.repository.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class JdbcAiSearchRepository extends AbstractJdbcRepository<AiSearchRecord>
        implements IAiSearchRepository {

    public JdbcAiSearchRepository(Jdbc jdbc) {
        super(jdbc, "ai_searches", "user_id", "prodi", "angkatan", "courses", "story", "needed_when", "suggestions",
                "created_at");
    }

    @Override
    protected AiSearchRecord map(ResultSet rs) throws SQLException {
        return new AiSearchRecord(rs.getInt("id"), rs.getInt("user_id"), rs.getString("prodi"),
                rs.getString("angkatan"), rs.getString("courses"), rs.getString("story"),
                rs.getString("needed_when"), rs.getString("suggestions"), Cols.dateTime(rs, "created_at"));
    }

    @Override
    protected Object[] values(AiSearchRecord a) {
        return new Object[] {a.userId(), a.prodi(), a.angkatan(), a.courses(), a.story(), a.neededWhen(),
            a.suggestions(), a.createdAt()};
    }

    @Override
    protected Integer idOf(AiSearchRecord a) {
        return a.id();
    }

    @Override
    protected AiSearchRecord withId(AiSearchRecord a, Integer id) {
        return a.withId(id);
    }

    @Override
    public List<AiSearchRecord> findByUserId(Integer userId) {
        return jdbc.query(selectAll() + " WHERE user_id = ? ORDER BY id DESC", this::map, userId);
    }
}
