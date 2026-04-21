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
    public static final int WEEKENDS_PER_MONTH = 4;
    public static final int SUPPORTED_MONTHS = 2;

    private final LessonRepository lessonRepository;

    public ReportService(LessonRepository lessonRepository) {
        this.lessonRepository = lessonRepository;
    }

    public List<LessonAttendanceRow> buildMonthlyAttendanceReport(int month) {
        int[] range = monthRange(month);
        int start = range[0];
        int end = range[1];

        List<LessonAttendanceRow> rows = new ArrayList<>();
        for (Lesson lesson : lessonRepository.findAll()) {
            int w = lesson.getWeekendNumber();
            if (w < start || w > end) continue;
            rows.add(new LessonAttendanceRow(
                    lesson.getId(),
                    lesson.getWeekendNumber(),
                    lesson.getDay(),
                    lesson.getExercise().getName(),
                    lesson.getTimeslot().name(),
                    lesson.attendedCount(),
                    lesson.averageRating()
            ));
        }
        rows.sort(Comparator.comparingInt(LessonAttendanceRow::weekendNumber)
                .thenComparing(LessonAttendanceRow::day)
                .thenComparing(LessonAttendanceRow::timeslot));
        return rows;
    }

    public List<ExerciseIncomeRow> buildMonthlyIncomeReport(int month) {
        int[] range = monthRange(month);
        int start = range[0];
        int end = range[1];

        Map<Exercise, Double> income = new LinkedHashMap<>();
        Map<Exercise, Integer> attendees = new LinkedHashMap<>();
        for (Lesson lesson : lessonRepository.findAll()) {
            int w = lesson.getWeekendNumber();
            if (w < start || w > end) continue;
            Exercise ex = lesson.getExercise();
            income.merge(ex, lesson.attendedIncome(), Double::sum);
            attendees.merge(ex, lesson.attendedCount(), Integer::sum);
        }
        List<ExerciseIncomeRow> rows = new ArrayList<>();
        income.forEach((ex, total) -> rows.add(new ExerciseIncomeRow(
                ex.getName(), ex.getPrice(), attendees.getOrDefault(ex, 0), total)));
        rows.sort(Comparator.comparingDouble(ExerciseIncomeRow::totalIncome).reversed());
        return rows;
    }

    public Optional<ExerciseIncomeRow> findMonthlyHighestIncomeExercise(int month) {
        List<ExerciseIncomeRow> rows = buildMonthlyIncomeReport(month);
        return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
    }

    private int[] monthRange(int month) {
        if (month < 1 || month > SUPPORTED_MONTHS) {
            throw new IllegalArgumentException(
                    "Month must be between 1 and " + SUPPORTED_MONTHS + ", got: " + month);
        }
        int start = (month - 1) * WEEKENDS_PER_MONTH + 1;
        int end = month * WEEKENDS_PER_MONTH;
        return new int[]{start, end};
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
