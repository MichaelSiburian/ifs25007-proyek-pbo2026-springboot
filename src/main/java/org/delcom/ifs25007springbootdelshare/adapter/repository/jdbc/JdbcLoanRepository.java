package org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.repository.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.function.Supplier;

public class JdbcLoanRepository extends AbstractJdbcRepository<Loan> implements ILoanRepository {

    public JdbcLoanRepository(Jdbc jdbc) {
        super(jdbc, "loans", "item_id", "borrower_id", "owner_id", "request_date", "status", "start_date",
                "end_date", "picked_time", "returned_date", "returned_time", "is_late", "suspended_from",
                "reminded_before", "reminded_due", "reminded_late", "created_at", "pickup_code", "return_code");
    }

    @Override
    protected Loan map(ResultSet rs) throws SQLException {
        return new Loan(rs.getInt("id"), rs.getInt("item_id"), rs.getInt("borrower_id"), rs.getInt("owner_id"),
                Cols.date(rs, "request_date"), Cols.enumOf(rs, "status", LoanStatus.class),
                Cols.date(rs, "start_date"), Cols.date(rs, "end_date"), Cols.time(rs, "picked_time"),
                Cols.date(rs, "returned_date"), Cols.time(rs, "returned_time"), rs.getBoolean("is_late"),
                Cols.enumOf(rs, "suspended_from", LoanStatus.class), rs.getBoolean("reminded_before"),
                rs.getBoolean("reminded_due"), rs.getBoolean("reminded_late"), Cols.dateTime(rs, "created_at"),
                rs.getString("pickup_code"), rs.getString("return_code"));
    }

    @Override
    protected Object[] values(Loan l) {
        return new Object[] {l.itemId(), l.borrowerId(), l.ownerId(), l.requestDate(), l.status(), l.startDate(),
            l.endDate(), l.pickedTime(), l.returnedDate(), l.returnedTime(), l.late(), l.suspendedFrom(),
            l.remindedBefore(), l.remindedDue(), l.remindedLate(), l.createdAt(), l.pickupCode(), l.returnCode()};
    }

    @Override
    protected Integer idOf(Loan l) {
        return l.id();
    }

    @Override
    protected Loan withId(Loan l, Integer id) {
        return l.withId(id);
    }

    @Override
    public List<Loan> findByUserId(Integer userId) {
        return jdbc.query(selectAll() + " WHERE owner_id = ? OR borrower_id = ? ORDER BY id", this::map, userId,
                userId);
    }

    @Override
    public List<Loan> findByItemId(Integer itemId) {
        return jdbc.query(selectAll() + " WHERE item_id = ? ORDER BY id", this::map, itemId);
    }

    @Override
    public <T> T atomically(Supplier<T> work) {
        return jdbc.inTransaction(work);
    }
}
