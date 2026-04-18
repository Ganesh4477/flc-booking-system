package com.flc.repository;

import com.flc.model.Day;
import com.flc.model.Lesson;

import java.util.List;
import java.util.stream.Collectors;

public class LessonRepository extends InMemoryRepository<Lesson> {
    public LessonRepository() {
        super(Lesson::getId);
    }

    public List<Lesson> findByDay(Day day) {
        return findAll().stream()
                .filter(l -> l.getDay() == day)
                .collect(Collectors.toList());
    }

    public List<Lesson> findByExerciseName(String exerciseName) {
        if (exerciseName == null) return List.of();
        return findAll().stream()
                .filter(l -> l.getExercise().getName().equalsIgnoreCase(exerciseName.trim()))
                .collect(Collectors.toList());
    }

    public List<Lesson> findByWeekend(int weekendNumber) {
        return findAll().stream()
                .filter(l -> l.getWeekendNumber() == weekendNumber)
                .collect(Collectors.toList());
    }
}
