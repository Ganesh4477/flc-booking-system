package com.flc.service;

import com.flc.model.Day;
import com.flc.model.Exercise;
import com.flc.model.Lesson;
import com.flc.repository.LessonRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ReportService {
    private final LessonRepository lessonRepository;

    public ReportService(LessonRepository lessonRepository) {
        this.lessonRepository = lessonRepository;
    }

    public List<LessonAttendanceRow> buildAttendanceReport(int uptoWeekendInclusive) {
        List<LessonAttendanceRow> rows = new ArrayList<>();
        for (Lesson lesson : lessonRepository.findAll()) {
            if (lesson.getWeekendNumber() > uptoWeekendInclusive) continue;
            rows.add(new LessonAttendanceRow(
                    lesson.getId(),
                    lesson.getWeekendNumber(),
                    lesson.getDay(),
                    lesson.getExercise().getName(),
                    lesson.getTimeslot().name(),
                    lesson.getBookedMembers().size(),
                    lesson.averageRating()
            ));
        }
        rows.sort(Comparator.comparingInt(LessonAttendanceRow::weekendNumber)
                .thenComparing(LessonAttendanceRow::day)
                .thenComparing(LessonAttendanceRow::timeslot));
        return rows;
    }

    public Optional<ExerciseIncomeRow> findHighestIncomeExercise(int uptoWeekendInclusive) {
        Map<Exercise, Double> income = new LinkedHashMap<>();
        Map<Exercise, Integer> attendees = new LinkedHashMap<>();
        for (Lesson lesson : lessonRepository.findAll()) {
            if (lesson.getWeekendNumber() > uptoWeekendInclusive) continue;
            Exercise ex = lesson.getExercise();
            income.merge(ex, lesson.income(), Double::sum);
            attendees.merge(ex, lesson.getBookedMembers().size(), Integer::sum);
        }
        return income.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(e -> new ExerciseIncomeRow(
                        e.getKey().getName(),
                        e.getKey().getPrice(),
                        attendees.getOrDefault(e.getKey(), 0),
                        e.getValue()));
    }

    public List<ExerciseIncomeRow> buildIncomeReport(int uptoWeekendInclusive) {
        Map<Exercise, Double> income = new LinkedHashMap<>();
        Map<Exercise, Integer> attendees = new LinkedHashMap<>();
        for (Lesson lesson : lessonRepository.findAll()) {
            if (lesson.getWeekendNumber() > uptoWeekendInclusive) continue;
            Exercise ex = lesson.getExercise();
            income.merge(ex, lesson.income(), Double::sum);
            attendees.merge(ex, lesson.getBookedMembers().size(), Integer::sum);
        }
        List<ExerciseIncomeRow> rows = new ArrayList<>();
        income.forEach((ex, total) -> rows.add(new ExerciseIncomeRow(
                ex.getName(), ex.getPrice(), attendees.getOrDefault(ex, 0), total)));
        rows.sort(Comparator.comparingDouble(ExerciseIncomeRow::totalIncome).reversed());
        return rows;
    }

    public record LessonAttendanceRow(
            String lessonId,
            int weekendNumber,
            Day day,
            String exerciseName,
            String timeslot,
            int memberCount,
            double averageRating) {
    }

    public record ExerciseIncomeRow(
            String exerciseName,
            double unitPrice,
            int totalAttendees,
            double totalIncome) {
    }
}
