package org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.repository.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class JdbcConditionRepository extends AbstractJdbcRepository<ConditionCheck>
        implements IConditionRepository {

    public JdbcConditionRepository(Jdbc jdbc) {
        super(jdbc, "condition_checks", "loan_id", "phase", "level_name", "note", "photos", "created_at");
    }

    @Override
    protected ConditionCheck map(ResultSet rs) throws SQLException {
        return new ConditionCheck(rs.getInt("id"), rs.getInt("loan_id"), Cols.enumOf(rs, "phase", CheckPhase.class),
                Cols.enumOf(rs, "level_name", ConditionLevel.class), rs.getString("note"),
                Cols.split(rs.getString("photos")), Cols.dateTime(rs, "created_at"));
    }

    @Override
    protected Object[] values(ConditionCheck c) {
        return new Object[] {c.loanId(), c.phase(), c.level(), c.note(), Cols.join(c.photos()), c.createdAt()};
    }

    @Override
    protected Integer idOf(ConditionCheck c) {
        return c.id();
    }

    @Override
    protected ConditionCheck withId(ConditionCheck c, Integer id) {
        return c.withId(id);
    }

    @Override
    public List<ConditionCheck> findByLoanId(Integer loanId) {
        return jdbc.query(selectAll() + " WHERE loan_id = ? ORDER BY id", this::map, loanId);
    }

    @Override
    public Optional<ConditionCheck> findByLoanIdAndPhase(Integer loanId, CheckPhase phase) {
        return jdbc.queryOne(selectAll() + " WHERE loan_id = ? AND phase = ?", this::map, loanId, phase);
    }
}
