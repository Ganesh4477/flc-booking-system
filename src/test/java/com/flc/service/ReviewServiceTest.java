package com.flc.service;

import com.flc.exception.DuplicateBookingException;
import com.flc.exception.EntityNotFoundException;
import com.flc.exception.MemberNotAttendedException;
import com.flc.model.Day;
import com.flc.model.Exercise;
import com.flc.model.Review;
import com.flc.model.Timeslot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReviewServiceTest extends ServiceTestBase {

    private Exercise yoga;

    @BeforeEach
    void setUp() {
        setupFresh();
        yoga = addExercise("Yoga", 8.50);
        addMember("M001", "Alice");
        addMember("M002", "Bob");
        addLesson("L001", yoga, Day.SATURDAY, Timeslot.MORNING, 1);
    }

    @Test
    void memberThatAttendedCanReview() {
        bookingService.book("M001", "L001");
        Review r = reviewService.addReview("M001", "L001", 5, "Great!");
        assertEquals(5, r.getRating().getValue());
        assertEquals("Great!", r.getText());
    }

    @Test
    void nonAttendingMemberCannotReview() {
        assertThrows(MemberNotAttendedException.class,
                () -> reviewService.addReview("M001", "L001", 4, "hmm"));
    }

    @Test
    void cannotSubmitTwoReviewsForSameLesson() {
        bookingService.book("M001", "L001");
        reviewService.addReview("M001", "L001", 4, "Good");
        assertThrows(DuplicateBookingException.class,
                () -> reviewService.addReview("M001", "L001", 5, "Changed mind"));
    }

    @Test
    void ratingBoundariesEnforced() {
        bookingService.book("M001", "L001");
        assertThrows(IllegalArgumentException.class,
                () -> reviewService.addReview("M001", "L001", 0, "bad"));
        assertThrows(IllegalArgumentException.class,
                () -> reviewService.addReview("M001", "L001", 6, "too high"));
    }

    @Test
    void unknownMemberRejected() {
        assertThrows(EntityNotFoundException.class,
                () -> reviewService.addReview("MX", "L001", 5, "x"));
    }

    @Test
    void unknownLessonRejected() {
        assertThrows(EntityNotFoundException.class,
                () -> reviewService.addReview("M001", "LX", 5, "x"));
    }

    @Test
    void reviewAppearsOnLessonAndImpactsAverageRating() {
        bookingService.book("M001", "L001");
        bookingService.book("M002", "L001");
        reviewService.addReview("M001", "L001", 5, "Loved it");
        reviewService.addReview("M002", "L001", 3, "OK");
        assertEquals(4.0, lessonRepo.getById("L001").averageRating(), 0.0001);
    }
}
