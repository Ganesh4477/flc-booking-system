package com.flc.repository;

import com.flc.model.Exercise;

import java.util.Optional;

public class ExerciseRepository extends InMemoryRepository<Exercise> {
    public ExerciseRepository() {
        super(Exercise::getName);
    }

    public Optional<Exercise> findByNameIgnoreCase(String name) {
        if (name == null) return Optional.empty();
        return findAll().stream()
                .filter(e -> e.getName().equalsIgnoreCase(name.trim()))
                .findFirst();
    }
}
