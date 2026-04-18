package com.flc.service;

import com.flc.model.Day;
import com.flc.model.Lesson;
import com.flc.model.Timeslot;
import com.flc.repository.LessonRepository;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class TimetableService {
    private final LessonRepository lessonRepository;

    public TimetableService(LessonRepository lessonRepository) {
        this.lessonRepository = lessonRepository;
    }

    public List<Lesson> viewByDay(Day day) {
        if (day == null) {
            throw new IllegalArgumentException("Day must not be null");
        }
        return lessonRepository.findByDay(day).stream()
                .sorted(Comparator.comparingInt(Lesson::getWeekendNumber)
                        .thenComparing(Lesson::getTimeslot))
                .collect(Collectors.toList());
    }

    public List<Lesson> viewByExercise(String exerciseName) {
        if (exerciseName == null || exerciseName.isBlank()) {
            throw new IllegalArgumentException("Exercise name must not be blank");
        }
        return lessonRepository.findByExerciseName(exerciseName).stream()
                .sorted(Comparator.comparingInt(Lesson::getWeekendNumber)
                        .thenComparing(Lesson::getDay)
                        .thenComparing(Lesson::getTimeslot))
                .collect(Collectors.toList());
    }

    public List<Lesson> viewByWeekend(int weekendNumber) {
        return lessonRepository.findByWeekend(weekendNumber).stream()
                .sorted(Comparator.comparing(Lesson::getDay)
                        .thenComparing(Lesson::getTimeslot))
                .collect(Collectors.toList());
    }

    public List<Lesson> viewByDayAndTimeslot(Day day, Timeslot timeslot) {
        return lessonRepository.findAll().stream()
                .filter(l -> l.getDay() == day && l.getTimeslot() == timeslot)
                .sorted(Comparator.comparingInt(Lesson::getWeekendNumber))
                .collect(Collectors.toList());
    }
}
