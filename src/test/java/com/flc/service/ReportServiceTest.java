package com.flc.service;

import com.flc.model.Day;
import com.flc.model.Exercise;
import com.flc.model.Timeslot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ReportServiceTest extends ServiceTestBase {

    @BeforeEach
    void setUp() {
        setupFresh();
        Exercise yoga = addExercise("Yoga", 10.0);
        Exercise zumba = addExercise("Zumba", 5.0);
        addMember("M001", "Alice");
        addMember("M002", "Bob");
        addMember("M003", "Carol");
        addMember("M004", "Dan");
        addLesson("L001", yoga, Day.SATURDAY, Timeslot.MORNING, 1);
        addLesson("L002", zumba, Day.SATURDAY, Timeslot.AFTERNOON, 1);
        addLesson("L003", yoga, Day.SUNDAY, Timeslot.MORNING, 2);
        addLesson("L004", zumba, Day.SUNDAY, Timeslot.MORNING, 3);
        addLesson("L005", yoga, Day.SATURDAY, Timeslot.MORNING, 5);

        bookingService.book("M001", "L001");
        bookingService.book("M002", "L001");
        bookingService.book("M003", "L002");
        bookingService.book("M001", "L003");
        bookingService.book("M002", "L004");
        bookingService.book("M001", "L005");

        reviewService.addReview("M001", "L001", 5, "");
        reviewService.addReview("M002", "L001", 3, "");
        reviewService.addReview("M003", "L002", 4, "");
    }

    @Test
    void attendanceReportShowsMemberCountsAndAvgRatings() {
        var rows = reportService.buildAttendanceReport(4);
        var l001 = rows.stream().filter(r -> r.lessonId().equals("L001")).findFirst().orElseThrow();
        assertEquals(2, l001.memberCount());
        assertEquals(4.0, l001.averageRating(), 0.0001);
    }

    @Test
    void attendanceReportExcludesLessonsBeyondWeekendLimit() {
        var rows = reportService.buildAttendanceReport(4);
        assertTrue(rows.stream().noneMatch(r -> r.weekendNumber() == 5));
    }

    @Test
    void highestIncomeIsYogaWithThreeBookings() {
        Optional<ReportService.ExerciseIncomeRow> top = reportService.findHighestIncomeExercise(4);
        assertTrue(top.isPresent());
        assertEquals("Yoga", top.get().exerciseName());
        assertEquals(30.0, top.get().totalIncome(), 0.0001);
        assertEquals(3, top.get().totalAttendees());
    }

    @Test
    void incomeReportSortedDescending() {
        List<ReportService.ExerciseIncomeRow> rows = reportService.buildIncomeReport(4);
        for (int i = 1; i < rows.size(); i++) {
            assertTrue(rows.get(i - 1).totalIncome() >= rows.get(i).totalIncome());
        }
    }

    @Test
    void attendanceReportEmptyWhenNoLessonsInRange() {
        var rows = reportService.buildAttendanceReport(0);
        assertTrue(rows.isEmpty());
    }
}
