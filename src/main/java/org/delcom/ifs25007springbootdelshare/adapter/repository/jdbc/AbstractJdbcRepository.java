package org.delcom.ifs25007springbootdelshare.adapter.repository.jdbc;

import org.delcom.ifs25007springbootdelshare.domain.exception.EntityNotFoundException;
import org.delcom.ifs25007springbootdelshare.domain.repository.IRepository;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** Dasar repository JDBC: CRUD generik berbasis daftar kolom. */
abstract class AbstractJdbcRepository<T> implements IRepository<T, Integer> {

    protected final Jdbc jdbc;
    private final String table;
    private final String[] columns;

    AbstractJdbcRepository(Jdbc jdbc, String table, String... columns) {
        this.jdbc = jdbc;
        this.table = table;
        this.columns = columns;
    }

    protected abstract T map(java.sql.ResultSet rs) throws java.sql.SQLException;

    /** Nilai kolom sesuai urutan daftar kolom. */
    protected abstract Object[] values(T entity);

    protected abstract Integer idOf(T entity);

    protected abstract T withId(T entity, Integer id);

    protected String selectAll() {
        return "SELECT * FROM " + table;
    }

    @Override
    public T save(T entity) {
        Object[] vals = values(entity);
        if (idOf(entity) == null) {
            String marks = Arrays.stream(columns).map(c -> "?").collect(Collectors.joining(", "));
            int id = jdbc.insert(
                    "INSERT INTO " + table + " (" + String.join(", ", columns) + ") VALUES (" + marks + ")", vals);
            return withId(entity, id);
        }
        String sets = Arrays.stream(columns).map(c -> c + " = ?").collect(Collectors.joining(", "));
        Object[] params = Arrays.copyOf(vals, vals.length + 1);
        params[vals.length] = idOf(entity);
        if (jdbc.update("UPDATE " + table + " SET " + sets + " WHERE id = ?", params) == 0) {
            throw new EntityNotFoundException("Data tidak ditemukan.");
        }
        return entity;
    }

    @Override
    public Optional<T> findById(Integer id) {
        return jdbc.queryOne(selectAll() + " WHERE id = ?", this::map, id);
    }

    @Override
    public List<T> findAll() {
        return jdbc.query(selectAll() + " ORDER BY id", this::map);
    }

    @Override
    public void deleteById(Integer id) {
        jdbc.update("DELETE FROM " + table + " WHERE id = ?", id);
    }
}
