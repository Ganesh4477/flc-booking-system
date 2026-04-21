package com.flc.service;

import com.flc.model.Booking;
import com.flc.model.Day;
import com.flc.model.Exercise;
import com.flc.model.Timeslot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class ReportServiceTest extends ServiceTestBase {

    private Booking m1L001;
    private Booking m2L001;
    private Booking m3L002;
    private Booking m1L003;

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

        m1L001 = bookingService.book("M001", "L001");
        m2L001 = bookingService.book("M002", "L001");
        m3L002 = bookingService.book("M003", "L002");
        m1L003 = bookingService.book("M001", "L003");
        bookingService.book("M002", "L004");
        bookingService.book("M001", "L005");

        bookingService.attend(m1L001.getId(), 5, "");
        bookingService.attend(m2L001.getId(), 3, "");
        bookingService.attend(m3L002.getId(), 4, "");
    }

    @Test
    void attendanceReportCountsOnlyAttendedMembers() {
        var rows = reportService.buildMonthlyAttendanceReport(1);
        var l001 = rows.stream().filter(r -> r.lessonId().equals("L001")).findFirst().orElseThrow();
        assertEquals(2, l001.memberCount());
        assertEquals(4.0, l001.averageRating(), 0.0001);
    }

    @Test
    void bookedButNotAttendedExcludedFromCount() {
        var rows = reportService.buildMonthlyAttendanceReport(1);
        var l003 = rows.stream().filter(r -> r.lessonId().equals("L003")).findFirst().orElseThrow();
        assertEquals(0, l003.memberCount(),
                "M001 booked but never attended L003 - should not be counted");
    }

    @Test
    void attendanceReportExcludesLessonsBeyondMonth() {
        var rows = reportService.buildMonthlyAttendanceReport(1);
        assertTrue(rows.stream().noneMatch(r -> r.lessonId().equals("L005")),
                "Weekend 5 belongs to Month 2 and must not appear in Month 1");
    }

    @Test
    void highestIncomeUsesAttendedOnly() {
        Optional<ReportService.ExerciseIncomeRow> top =
                reportService.findMonthlyHighestIncomeExercise(1);
        assertTrue(top.isPresent());
        assertEquals("Yoga", top.get().exerciseName());
        assertEquals(20.0, top.get().totalIncome(), 0.0001);
        assertEquals(2, top.get().totalAttendees());
    }

    @Test
    void incomeReportSortedDescending() {
        List<ReportService.ExerciseIncomeRow> rows = reportService.buildMonthlyIncomeReport(1);
        for (int i = 1; i < rows.size(); i++) {
            assertTrue(rows.get(i - 1).totalIncome() >= rows.get(i).totalIncome());
        }
    }

    @Test
    void invalidMonthRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> reportService.buildMonthlyAttendanceReport(0));
        assertThrows(IllegalArgumentException.class,
                () -> reportService.buildMonthlyAttendanceReport(3));
    }
}
