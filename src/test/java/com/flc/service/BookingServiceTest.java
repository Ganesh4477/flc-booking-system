package com.flc.service;

import com.flc.exception.BookingNotFoundException;
import com.flc.exception.DuplicateBookingException;
import com.flc.exception.EntityNotFoundException;
import com.flc.exception.LessonFullException;
import com.flc.exception.MemberNotAttendedException;
import com.flc.exception.TimeConflictException;
import com.flc.model.Booking;
import com.flc.model.BookingStatus;
import com.flc.model.Day;
import com.flc.model.Exercise;
import com.flc.model.Lesson;
import com.flc.model.Member;
import com.flc.model.Review;
import com.flc.model.Timeslot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BookingServiceTest extends ServiceTestBase {

    private Exercise yoga;
    private Exercise zumba;
    private Member alice;
    private Member bob;
    private Lesson l1SatMorn;
    private Lesson l2SatAft;
    private Lesson l3SatMorn;

    @BeforeEach
    void setUp() {
        setupFresh();
        yoga = addExercise("Yoga", 8.50);
        zumba = addExercise("Zumba", 9.00);
        alice = addMember("M001", "Alice");
        bob = addMember("M002", "Bob");
        l1SatMorn = addLesson("L001", yoga, Day.SATURDAY, Timeslot.MORNING, 1);
        l2SatAft = addLesson("L002", zumba, Day.SATURDAY, Timeslot.AFTERNOON, 1);
        l3SatMorn = addLesson("L003", zumba, Day.SATURDAY, Timeslot.MORNING, 1);
    }

    @Test
    void bookingCreatesBookedStatusAndSeatsMember() {
        Booking b = bookingService.book("M001", "L001");
        assertEquals(BookingStatus.BOOKED, b.getStatus());
        assertTrue(l1SatMorn.hasMember(alice));
        assertEquals(3, l1SatMorn.availableSeats());
    }

    @Test
    void cannotBookWhenLessonIsFull() {
        addMember("M003", "Carol");
        addMember("M004", "Dan");
        addMember("M005", "Eve");
        bookingService.book("M001", "L001");
        bookingService.book("M002", "L001");
        bookingService.book("M003", "L001");
        bookingService.book("M004", "L001");
        assertThrows(LessonFullException.class, () -> bookingService.book("M005", "L001"));
    }

    @Test
    void cannotBookSameLessonTwice() {
        bookingService.book("M001", "L001");
        assertThrows(DuplicateBookingException.class, () -> bookingService.book("M001", "L001"));
    }

    @Test
    void timeConflictDetectedSameSlotSameWeekend() {
        bookingService.book("M001", "L001");
        assertThrows(TimeConflictException.class, () -> bookingService.book("M001", "L003"));
    }

    @Test
    void noConflictDifferentTimeslot() {
        bookingService.book("M001", "L001");
        Booking b = bookingService.book("M001", "L002");
        assertEquals(BookingStatus.BOOKED, b.getStatus());
    }

    @Test
    void noConflictDifferentWeekend() {
        Lesson l4 = addLesson("L004", yoga, Day.SATURDAY, Timeslot.MORNING, 2);
        bookingService.book("M001", "L001");
        Booking b = bookingService.book("M001", "L004");
        assertEquals(b.getLesson(), l4);
    }

    @Test
    void changeBookingMovesMemberAndFlipsStatusToChanged() {
        Booking b = bookingService.book("M001", "L001");
        Booking moved = bookingService.changeBooking(b.getId(), "L002");
        assertEquals("L002", moved.getLesson().getId());
        assertEquals(BookingStatus.CHANGED, moved.getStatus());
        assertFalse(l1SatMorn.hasMember(alice));
        assertTrue(l2SatAft.hasMember(alice));
    }

    @Test
    void changeBookingFailsWhenTargetIsFull() {
        bookingService.book("M001", "L001");
        Booking b = bookingService.book("M001", "L002");
        addMember("M003", "Carol");
        addMember("M004", "Dan");
        addMember("M005", "Eve");
        addMember("M006", "Finn");
        bookingService.book("M003", "L003");
        bookingService.book("M004", "L003");
        bookingService.book("M005", "L003");
        bookingService.book("M006", "L003");
        assertThrows(LessonFullException.class,
                () -> bookingService.changeBooking(b.getId(), "L003"));
    }

    @Test
    void changeBookingSameLessonRejected() {
        Booking b = bookingService.book("M001", "L001");
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.changeBooking(b.getId(), "L001"));
    }

    @Test
    void cancellingFreesSeatAndMarksStatus() {
        Booking b = bookingService.book("M001", "L001");
        bookingService.cancel(b.getId());
        assertEquals(BookingStatus.CANCELLED, b.getStatus());
        assertEquals(4, l1SatMorn.availableSeats());
    }

    @Test
    void cancellingUnknownBookingThrows() {
        assertThrows(BookingNotFoundException.class, () -> bookingService.cancel("NONE"));
    }

    @Test
    void bookingUnknownMemberThrows() {
        assertThrows(EntityNotFoundException.class, () -> bookingService.book("MX", "L001"));
    }

    @Test
    void bookingUnknownLessonThrows() {
        assertThrows(EntityNotFoundException.class, () -> bookingService.book("M001", "LX"));
    }

    @Test
    void listActiveForMemberReturnsOnlyActive() {
        Booking b1 = bookingService.book("M001", "L001");
        bookingService.book("M001", "L002");
        bookingService.cancel(b1.getId());
        assertEquals(1, bookingService.listActiveForMember("M001").size());
    }

    @Test
    void multipleMembersCanFillLesson() {
        addMember("M003", "Carol");
        addMember("M004", "Dan");
        bookingService.book("M001", "L001");
        bookingService.book("M002", "L001");
        bookingService.book("M003", "L001");
        bookingService.book("M004", "L001");
        assertTrue(l1SatMorn.isFull());
    }

    @Test
    void attendFlipsStatusAndRecordsReview() {
        Booking b = bookingService.book("M001", "L001");
        Review review = bookingService.attend(b.getId(), 5, "Great class");
        assertEquals(BookingStatus.ATTENDED, b.getStatus());
        assertEquals(5, review.getRating().getValue());
        assertEquals(1, l1SatMorn.attendedCount());
    }

    @Test
    void attendCountedInChangedBooking() {
        Booking b = bookingService.book("M001", "L001");
        bookingService.changeBooking(b.getId(), "L002");
        Review review = bookingService.attend(b.getId(), 4, "Nice");
        assertEquals(BookingStatus.ATTENDED, b.getStatus());
        assertEquals("L002", review.getLesson().getId());
    }

    @Test
    void cannotAttendCancelledBooking() {
        Booking b = bookingService.book("M001", "L001");
        bookingService.cancel(b.getId());
        assertThrows(IllegalStateException.class,
                () -> bookingService.attend(b.getId(), 5, "x"));
    }

    @Test
    void cannotAttendTwice() {
        Booking b = bookingService.book("M001", "L001");
        bookingService.attend(b.getId(), 4, "First");
        assertThrows(IllegalStateException.class,
                () -> bookingService.attend(b.getId(), 5, "Second"));
    }

    @Test
    void attendUnknownBookingThrows() {
        assertThrows(BookingNotFoundException.class,
                () -> bookingService.attend("B9999", 5, "x"));
    }

    @Test
    void attendRejectsRatingOutOfBounds() {
        Booking b = bookingService.book("M001", "L001");
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.attend(b.getId(), 6, "too high"));
    }
}
