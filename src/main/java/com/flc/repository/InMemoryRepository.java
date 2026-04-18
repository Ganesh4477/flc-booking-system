package com.flc.repository;

import com.flc.exception.EntityNotFoundException;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

public abstract class InMemoryRepository<T> {
    private final Map<String, T> store = new LinkedHashMap<>();
    private final Function<T, String> idExtractor;

    protected InMemoryRepository(Function<T, String> idExtractor) {
        this.idExtractor = idExtractor;
    }

    public T save(T entity) {
        String id = idExtractor.apply(entity);
        store.put(id, entity);
        return entity;
    }

    public Optional<T> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    public T getById(String id) {
        T entity = store.get(id);
        if (entity == null) {
            throw new EntityNotFoundException(
                    getClass().getSimpleName() + ": id not found: " + id);
        }
        return entity;
    }

    public Collection<T> findAll() {
        return Collections.unmodifiableCollection(store.values());
    }

    public void deleteById(String id) {
        store.remove(id);
    }

    public int count() {
        return store.size();
    }

    public void clear() {
        store.clear();
    }
}
