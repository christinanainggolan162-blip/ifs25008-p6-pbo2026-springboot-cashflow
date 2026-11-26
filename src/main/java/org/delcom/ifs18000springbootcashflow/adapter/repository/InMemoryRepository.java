package org.delcom.ifs18000springbootcashflow.adapter.repository;

import org.delcom.ifs18000springbootcashflow.domain.repository.IRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Basis repository in-memory (untuk unit test). ID auto-increment mulai dari 1. */
public abstract class InMemoryRepository<T> implements IRepository<T, Integer> {
    private final Map<Integer, T> store = new TreeMap<>();
    private int nextId = 1;

    protected abstract Integer idOf(T entity);

    protected abstract T withId(T entity, Integer id);

    @Override
    public T save(T entity) {
        Integer id = idOf(entity);
        T saved = entity;
        if (id == null) {
            saved = withId(entity, nextId++);
            id = idOf(saved);
        } else if (id >= nextId) {
            nextId = id + 1;
        }
        store.put(id, saved);
        return saved;
    }

    @Override
    public Optional<T> findById(Integer id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<T> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public void deleteById(Integer id) {
        store.remove(id);
    }
}
