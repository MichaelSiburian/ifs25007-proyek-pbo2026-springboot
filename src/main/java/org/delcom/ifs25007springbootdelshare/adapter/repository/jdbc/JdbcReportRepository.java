package org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.repository.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class JdbcReportRepository extends AbstractJdbcRepository<Report> implements IReportRepository {

    public JdbcReportRepository(Jdbc jdbc) {
        super(jdbc, "reports", "user_id", "report_type", "item_name", "chronology", "incident_date", "location",
                "photos", "status", "resolution", "created_at");
    }

    @Override
    protected Report map(ResultSet rs) throws SQLException {
        return new Report(rs.getInt("id"), rs.getInt("user_id"), Cols.enumOf(rs, "report_type", ReportType.class),
                rs.getString("item_name"), rs.getString("chronology"), Cols.date(rs, "incident_date"),
                rs.getString("location"), Cols.split(rs.getString("photos")),
                Cols.enumOf(rs, "status", ReportStatus.class), rs.getString("resolution"),
                Cols.dateTime(rs, "created_at"));
    }

    @Override
    protected Object[] values(Report r) {
        return new Object[] {r.userId(), r.type(), r.itemName(), r.chronology(), r.incidentDate(), r.location(),
            Cols.join(r.photos()), r.status(), r.resolution(), r.createdAt()};
    }

    @Override
    protected Integer idOf(Report r) {
        return r.id();
    }

    @Override
    protected Report withId(Report r, Integer id) {
        return r.withId(id);
    }

    @Override
    public List<Report> findByUserId(Integer userId) {
        return jdbc.query(selectAll() + " WHERE user_id = ? ORDER BY id DESC", this::map, userId);
    }
}
