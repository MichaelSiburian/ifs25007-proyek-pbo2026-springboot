package org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.repository.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class JdbcContributionRepository extends AbstractJdbcRepository<ContributionLog>
        implements IContributionRepository {

    public JdbcContributionRepository(Jdbc jdbc) {
        super(jdbc, "contribution_logs", "owner_id", "borrower_id", "loan_id", "item_name", "item_image",
                "borrower_name", "log_date", "points", "tag", "sequence_no");
    }

    @Override
    protected ContributionLog map(ResultSet rs) throws SQLException {
        return new ContributionLog(rs.getInt("id"), rs.getInt("owner_id"), rs.getInt("borrower_id"),
                Cols.integer(rs, "loan_id"), rs.getString("item_name"), rs.getString("item_image"),
                rs.getString("borrower_name"), Cols.date(rs, "log_date"), rs.getInt("points"),
                Cols.enumOf(rs, "tag", ContributionTag.class), rs.getInt("sequence_no"));
    }

    @Override
    protected Object[] values(ContributionLog c) {
        return new Object[] {c.ownerId(), c.borrowerId(), c.loanId(), c.itemName(), c.itemImage(),
            c.borrowerName(), c.date(), c.points(), c.tag(), c.sequence()};
    }

    @Override
    protected Integer idOf(ContributionLog c) {
        return c.id();
    }

    @Override
    protected ContributionLog withId(ContributionLog c, Integer id) {
        return c.withId(id);
    }

    @Override
    public List<ContributionLog> findByOwnerId(Integer ownerId) {
        return jdbc.query(selectAll() + " WHERE owner_id = ? ORDER BY id DESC", this::map, ownerId);
    }
}
