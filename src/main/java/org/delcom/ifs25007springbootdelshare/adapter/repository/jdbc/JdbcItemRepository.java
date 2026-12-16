package org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.repository.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class JdbcItemRepository extends AbstractJdbcRepository<Item> implements IItemRepository {

    public JdbcItemRepository(Jdbc jdbc) {
        super(jdbc, "items", "owner_id", "name", "category", "status", "method", "condition_score", "max_days",
                "description", "emoji", "image_path", "recommended_prodi", "deleted", "deleted_by", "deleted_at",
                "delete_reason", "created_at", "updated_at");
    }

    @Override
    protected Item map(ResultSet rs) throws SQLException {
        return new Item(rs.getInt("id"), rs.getInt("owner_id"), rs.getString("name"),
                Cols.enumOf(rs, "category", Category.class), Cols.enumOf(rs, "status", ItemStatus.class),
                Cols.enumOf(rs, "method", ShareMethod.class), rs.getDouble("condition_score"), rs.getInt("max_days"),
                rs.getString("description"), rs.getString("emoji"), rs.getString("image_path"),
                Cols.split(rs.getString("recommended_prodi")), rs.getBoolean("deleted"),
                Cols.integer(rs, "deleted_by"), Cols.dateTime(rs, "deleted_at"), rs.getString("delete_reason"),
                Cols.dateTime(rs, "created_at"), Cols.dateTime(rs, "updated_at"));
    }

    @Override
    protected Object[] values(Item i) {
        return new Object[] {i.ownerId(), i.name(), i.category(), i.status(), i.method(), i.conditionScore(),
            i.maxDays(), i.description(), i.emoji(), i.imagePath(), Cols.join(i.recommendedProdi()), i.deleted(),
            i.deletedBy(), i.deletedAt(), i.deleteReason(), i.createdAt(), i.updatedAt()};
    }

    @Override
    protected Integer idOf(Item i) {
        return i.id();
    }

    @Override
    protected Item withId(Item i, Integer id) {
        return i.withId(id);
    }

    @Override
    public Optional<Item> lockById(Integer id) {
        return jdbc.queryOne(selectAll() + " WHERE id = ? FOR UPDATE", this::map, id);
    }

    @Override
    public List<Item> findByOwnerId(Integer ownerId) {
        return jdbc.query(selectAll() + " WHERE owner_id = ? ORDER BY id", this::map, ownerId);
    }
}
