package org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.repository.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class JdbcRatingRepository extends AbstractJdbcRepository<Rating> implements IRatingRepository {

    public JdbcRatingRepository(Jdbc jdbc) {
        super(jdbc, "ratings", "item_id", "loan_id", "user_id", "stars", "created_at");
    }

    @Override
    protected Rating map(ResultSet rs) throws SQLException {
        return new Rating(rs.getInt("id"), rs.getInt("item_id"), rs.getInt("loan_id"), rs.getInt("user_id"),
                rs.getInt("stars"), Cols.dateTime(rs, "created_at"));
    }

    @Override
    protected Object[] values(Rating r) {
        return new Object[] {r.itemId(), r.loanId(), r.userId(), r.stars(), r.createdAt()};
    }

    @Override
    protected Integer idOf(Rating r) {
        return r.id();
    }

    @Override
    protected Rating withId(Rating r, Integer id) {
        return r.withId(id);
    }

    @Override
    public List<Rating> findByItemId(Integer itemId) {
        return jdbc.query(selectAll() + " WHERE item_id = ? ORDER BY id", this::map, itemId);
    }

    @Override
    public Optional<Rating> findByLoanId(Integer loanId) {
        return jdbc.queryOne(selectAll() + " WHERE loan_id = ?", this::map, loanId);
    }
}
