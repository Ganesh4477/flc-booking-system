package com.flc.service;

import com.flc.model.Day;
import com.flc.model.Exercise;
import com.flc.model.Lesson;
import com.flc.model.Timeslot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TimetableServiceTest extends ServiceTestBase {

    private Exercise yoga;
    private Exercise zumba;

    @BeforeEach
    void setUp() {
        setupFresh();
        yoga = addExercise("Yoga", 8.50);
        zumba = addExercise("Zumba", 9.00);
        addLesson("L001", yoga, Day.SATURDAY, Timeslot.MORNING, 1);
        addLesson("L002", zumba, Day.SATURDAY, Timeslot.AFTERNOON, 1);
        addLesson("L003", yoga, Day.SUNDAY, Timeslot.MORNING, 1);
        addLesson("L004", zumba, Day.SUNDAY, Timeslot.EVENING, 1);
        addLesson("L005", yoga, Day.SATURDAY, Timeslot.MORNING, 2);
    }

    @Test
    void viewByDayFiltersCorrectly() {
        List<Lesson> sat = timetableService.viewByDay(Day.SATURDAY);
        assertEquals(3, sat.size());
        assertTrue(sat.stream().allMatch(l -> l.getDay() == Day.SATURDAY));
    }

    @Test
    void viewByDaySortedByWeekendThenTimeslot() {
        List<Lesson> sat = timetableService.viewByDay(Day.SATURDAY);
        assertEquals("L001", sat.get(0).getId());
        assertEquals("L002", sat.get(1).getId());
        assertEquals("L005", sat.get(2).getId());
    }

    @Test
    void viewByExerciseCaseInsensitive() {
        List<Lesson> yogaLessons = timetableService.viewByExercise("yoga");
        assertEquals(3, yogaLessons.size());
    }

    @Test
    void viewByExerciseUnknownReturnsEmpty() {
        assertTrue(timetableService.viewByExercise("Quidditch").isEmpty());
    }

    @Test
    void viewByWeekendReturnsAllSixSlotsWhenPopulated() {
        assertEquals(4, timetableService.viewByWeekend(1).size());
    }

    @Test
    void nullDayRejected() {
        assertThrows(IllegalArgumentException.class, () -> timetableService.viewByDay(null));
    }

    @Test
    void blankExerciseNameRejected() {
        assertThrows(IllegalArgumentException.class, () -> timetableService.viewByExercise("  "));
    }
}
