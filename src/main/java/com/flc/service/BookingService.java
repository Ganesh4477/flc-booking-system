package com.flc.service;

import com.flc.exception.BookingNotFoundException;
import com.flc.exception.DuplicateBookingException;
import com.flc.exception.EntityNotFoundException;
import com.flc.exception.LessonFullException;
import com.flc.exception.TimeConflictException;
import com.flc.model.Booking;
import com.flc.model.BookingStatus;
import com.flc.model.Lesson;
import com.flc.model.Member;
import com.flc.model.Review;
import com.flc.repository.BookingRepository;
import com.flc.repository.LessonRepository;
import com.flc.repository.MemberRepository;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public class BookingService {
    private final BookingRepository bookingRepository;
    private final LessonRepository lessonRepository;
    private final MemberRepository memberRepository;
    private final ReviewService reviewService;
    private final AtomicLong idSequence = new AtomicLong(1);

    public BookingService(BookingRepository bookingRepository,
                          LessonRepository lessonRepository,
                          MemberRepository memberRepository,
                          ReviewService reviewService) {
        this.bookingRepository = bookingRepository;
        this.lessonRepository = lessonRepository;
        this.memberRepository = memberRepository;
        this.reviewService = reviewService;
    }

    public Booking book(String memberId, String lessonId) {
        Member member = resolveMember(memberId);
        Lesson lesson = resolveLesson(lessonId);

        validateBookable(member, lesson);

        Booking booking = new Booking(nextId(), member, lesson);
        lesson.addMember(member);
        bookingRepository.save(booking);
        return booking;
    }

    public Booking changeBooking(String bookingId, String newLessonId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found: " + bookingId));

        if (!booking.isActive()) {
            throw new IllegalStateException("Only active bookings can be changed");
        }

        Lesson newLesson = resolveLesson(newLessonId);
        Lesson oldLesson = booking.getLesson();

        if (oldLesson.equals(newLesson)) {
            throw new IllegalArgumentException("New lesson is the same as current lesson");
        }

        Member member = booking.getMember();

        if (newLesson.isFull()) {
            throw new LessonFullException(
                    "Cannot change booking: target lesson " + newLesson.getId() + " is full");
        }
        if (newLesson.hasMember(member)) {
            throw new DuplicateBookingException(
                    "Member already booked for target lesson " + newLesson.getId());
        }
        if (hasConflictExcludingBooking(member, newLesson, booking)) {
            throw new TimeConflictException(
                    "Time conflict on weekend " + newLesson.getWeekendNumber()
                            + " " + newLesson.getDay() + " " + newLesson.getTimeslot());
        }

        oldLesson.removeMember(member);
        newLesson.addMember(member);
        booking.setLesson(newLesson);
        booking.setStatus(BookingStatus.CHANGED);
        return booking;
    }

    public void cancel(String bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found: " + bookingId));
        if (!booking.isActive()) {
            return;
        }
        booking.getLesson().removeMember(booking.getMember());
        booking.setStatus(BookingStatus.CANCELLED);
    }

    public Review attend(String bookingId, int ratingValue, String text) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found: " + bookingId));
        BookingStatus status = booking.getStatus();
        if (status == BookingStatus.CANCELLED) {
            throw new IllegalStateException("Cannot attend a cancelled booking: " + bookingId);
        }
        if (status == BookingStatus.ATTENDED) {
            throw new IllegalStateException("Booking already marked as attended: " + bookingId);
        }
        Review review = reviewService.addReview(
                booking.getMember().getId(),
                booking.getLesson().getId(),
                ratingValue,
                text);
        booking.setStatus(BookingStatus.ATTENDED);
        return review;
    }

    public List<Booking> listActiveForMember(String memberId) {
        Member member = resolveMember(memberId);
        return bookingRepository.findActiveByMember(member);
    }

    public boolean hasConflict(Member member, Lesson candidate) {
        return hasConflictExcludingBooking(member, candidate, null);
    }

    private boolean hasConflictExcludingBooking(Member member, Lesson candidate, Booking excluded) {
        return bookingRepository.findActiveByMember(member).stream()
                .filter(b -> excluded == null || !b.equals(excluded))
                .map(Booking::getLesson)
                .anyMatch(l -> l.getWeekendNumber() == candidate.getWeekendNumber()
                        && l.getDay() == candidate.getDay()
                        && l.getTimeslot() == candidate.getTimeslot());
    }

    private void validateBookable(Member member, Lesson lesson) {
        if (lesson.isFull()) {
            throw new LessonFullException(
                    "Lesson " + lesson.getId() + " is already full (max " + Lesson.MAX_CAPACITY + ")");
        }
        if (lesson.hasMember(member)) {
            throw new DuplicateBookingException(
                    "Member " + member.getId() + " already booked for lesson " + lesson.getId());
        }
        if (hasConflict(member, lesson)) {
            throw new TimeConflictException(
                    "Member has another booking at weekend " + lesson.getWeekendNumber()
                            + " " + lesson.getDay() + " " + lesson.getTimeslot());
        }
    }

    private Member resolveMember(String id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Member not found: " + id));
    }

    private Lesson resolveLesson(String id) {
        return lessonRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Lesson not found: " + id));
    }

    private String nextId() {
        return String.format("B%04d", idSequence.getAndIncrement());
    }
}
