package com.flc.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LessonTest {

    private Lesson newLesson() {
        return new Lesson("L001", new Exercise("Yoga", 8.50),
                Day.SATURDAY, Timeslot.MORNING, 1);
    }

    @Test
    void capacityIsFour() {
        assertEquals(4, Lesson.MAX_CAPACITY);
    }

    @Test
    void newLessonIsNotFull() {
        assertFalse(newLesson().isFull());
        assertEquals(4, newLesson().availableSeats());
    }

    @Test
    void addingMembersFillsLesson() {
        Lesson l = newLesson();
        for (int i = 1; i <= 4; i++) {
            l.addMember(new Member("M" + i, "M " + i, "m" + i + "@x.com"));
        }
        assertTrue(l.isFull());
        assertEquals(0, l.availableSeats());
    }

    @Test
    void cannotAddBeyondCapacity() {
        Lesson l = newLesson();
        for (int i = 1; i <= 4; i++) {
            l.addMember(new Member("M" + i, "M " + i, "m" + i + "@x.com"));
        }
        assertThrows(IllegalStateException.class,
                () -> l.addMember(new Member("M99", "Late", "late@x.com")));
    }

    @Test
    void cannotAddSameMemberTwice() {
        Lesson l = newLesson();
        Member m = new Member("M1", "A", "a@x.com");
        l.addMember(m);
        assertThrows(IllegalStateException.class, () -> l.addMember(m));
    }

    @Test
    void removeMemberFreesSpace() {
        Lesson l = newLesson();
        Member m = new Member("M1", "A", "a@x.com");
        l.addMember(m);
        l.removeMember(m);
        assertEquals(4, l.availableSeats());
    }

    @Test
    void averageRatingIsZeroWhenNoReviews() {
        assertEquals(0.0, newLesson().averageRating(), 0.0001);
    }

    @Test
    void averageRatingComputesMean() {
        Lesson l = newLesson();
        Member m1 = new Member("M1", "A", "a@x.com");
        Member m2 = new Member("M2", "B", "b@x.com");
        l.addMember(m1);
        l.addMember(m2);
        l.addReview(new Review("R1", m1, l, Rating.fromValue(5), ""));
        l.addReview(new Review("R2", m2, l, Rating.fromValue(3), ""));
        assertEquals(4.0, l.averageRating(), 0.0001);
    }

    @Test
    void incomeIsPriceTimesBookedCount() {
        Lesson l = newLesson();
        l.addMember(new Member("M1", "A", "a@x.com"));
        l.addMember(new Member("M2", "B", "b@x.com"));
        assertEquals(17.0, l.income(), 0.0001);
    }

    @Test
    void lessonIdCannotBeBlank() {
        assertThrows(IllegalArgumentException.class,
                () -> new Lesson("  ", new Exercise("Yoga", 8.50),
                        Day.SATURDAY, Timeslot.MORNING, 1));
    }

    @Test
    void weekendNumberMustBePositive() {
        assertThrows(IllegalArgumentException.class,
                () -> new Lesson("L001", new Exercise("Yoga", 8.50),
                        Day.SATURDAY, Timeslot.MORNING, 0));
    }
}
