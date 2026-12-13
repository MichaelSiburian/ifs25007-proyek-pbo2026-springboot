package org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc;

import org.delcom.ifs25007springbootdelshare.domain.entity.*;
import org.delcom.ifs25007springbootdelshare.domain.repository.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class JdbcUserRepository extends AbstractJdbcRepository<User> implements IUserRepository {

    public JdbcUserRepository(Jdbc jdbc) {
        super(jdbc, "users", "username", "name", "full_name", "nim", "prodi", "angkatan", "whatsapp", "email",
                "password_hash", "role", "photo_path", "blocked", "last_seen_at", "created_at");
    }

    @Override
    protected User map(ResultSet rs) throws SQLException {
        return new User(rs.getInt("id"), rs.getString("username"), rs.getString("name"), rs.getString("full_name"),
                rs.getString("nim"), rs.getString("prodi"), rs.getString("angkatan"), rs.getString("whatsapp"),
                rs.getString("email"), rs.getString("password_hash"), Cols.enumOf(rs, "role", Role.class),
                rs.getString("photo_path"), rs.getBoolean("blocked"), Cols.dateTime(rs, "last_seen_at"),
                Cols.dateTime(rs, "created_at"));
    }

    @Override
    protected Object[] values(User u) {
        return new Object[] {u.username(), u.name(), u.fullName(), u.nim(), u.prodi(), u.angkatan(), u.whatsapp(),
            u.email(), u.passwordHash(), u.role(), u.photoPath(), u.blocked(), u.lastSeenAt(), u.createdAt()};
    }

    @Override
    protected Integer idOf(User u) {
        return u.id();
    }

    @Override
    protected User withId(User u, Integer id) {
        return u.withId(id);
    }

    @Override
    public Optional<User> findByLogin(String login) {
        return jdbc.queryOne(
                selectAll() + " WHERE LOWER(username) = LOWER(?) OR LOWER(email) = LOWER(?) OR LOWER(nim) = LOWER(?)",
                this::map, login, login, login);
    }

    @Override
    public boolean existsByUsername(String username) {
        return exists("username", username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return exists("email", email);
    }

    @Override
    public boolean existsByNim(String nim) {
        return exists("nim", nim);
    }

    private boolean exists(String column, String value) {
        return jdbc.queryOne("SELECT id FROM users WHERE LOWER(" + column + ") = LOWER(?)", rs -> rs.getInt("id"),
                value).isPresent();
    }
}
