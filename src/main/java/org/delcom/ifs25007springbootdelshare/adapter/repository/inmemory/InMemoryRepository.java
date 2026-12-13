package org.delcom.ifs25007springbootdelshare.adapter.repository.inmemory;

import org.delcom.ifs25007springbootdelshare.domain.exception.EntityNotFoundException;
import org.delcom.ifs25007springbootdelshare.domain.repository.IRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;

/** Dasar repository di memori (untuk pengujian use case tanpa database). */
abstract class InMemoryRepository<T> implements IRepository<T, Integer> {

    private final Map<Integer, T> store = new LinkedHashMap<>();
    private final Function<T, Integer> idOf;
    private final BiFunction<T, Integer, T> withId;
    private int sequence;

    InMemoryRepository(Function<T, Integer> idOf, BiFunction<T, Integer, T> withId) {
        this.idOf = idOf;
        this.withId = withId;
    }

    @Override
    public synchronized T save(T entity) {
        Integer id = idOf.apply(entity);
        if (id == null) {
            T saved = withId.apply(entity, ++sequence);
            store.put(idOf.apply(saved), saved);
            return saved;
        }
        if (!store.containsKey(id)) {
            throw new EntityNotFoundException("Data tidak ditemukan.");
        }
        store.put(id, entity);
        return entity;
    }

    @Override
    public synchronized Optional<T> findById(Integer id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public synchronized List<T> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public synchronized void deleteById(Integer id) {
        store.remove(id);
    }

    protected List<T> where(Predicate<T> filter) {
        return findAll().stream().filter(filter).toList();
    }

    protected Optional<T> firstWhere(Predicate<T> filter) {
        return findAll().stream().filter(filter).findFirst();
    }
}
