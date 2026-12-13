package org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.repository.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class JdbcReactionRepository extends AbstractJdbcRepository<Reaction> implements IReactionRepository {

    public JdbcReactionRepository(Jdbc jdbc) {
        super(jdbc, "reactions", "user_id", "item_id", "kind");
    }

    @Override
    protected Reaction map(ResultSet rs) throws SQLException {
        return new Reaction(rs.getInt("id"), rs.getInt("user_id"), rs.getInt("item_id"),
                Cols.enumOf(rs, "kind", ReactionKind.class));
    }

    @Override
    protected Object[] values(Reaction r) {
        return new Object[] {r.userId(), r.itemId(), r.kind()};
    }

    @Override
    protected Integer idOf(Reaction r) {
        return r.id();
    }

    @Override
    protected Reaction withId(Reaction r, Integer id) {
        return r.withId(id);
    }

    @Override
    public Optional<Reaction> findByUserItemKind(Integer userId, Integer itemId, ReactionKind kind) {
        return jdbc.queryOne(selectAll() + " WHERE user_id = ? AND item_id = ? AND kind = ?", this::map, userId,
                itemId, kind);
    }

    @Override
    public List<Reaction> findByItemAndKind(Integer itemId, ReactionKind kind) {
        return jdbc.query(selectAll() + " WHERE item_id = ? AND kind = ? ORDER BY id", this::map, itemId, kind);
    }
}
