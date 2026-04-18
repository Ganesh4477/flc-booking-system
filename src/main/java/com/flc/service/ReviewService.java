package com.flc.service;

import com.flc.exception.DuplicateBookingException;
import com.flc.exception.EntityNotFoundException;
import com.flc.exception.MemberNotAttendedException;
import com.flc.model.Lesson;
import com.flc.model.Member;
import com.flc.model.Rating;
import com.flc.model.Review;
import com.flc.repository.LessonRepository;
import com.flc.repository.MemberRepository;
import com.flc.repository.ReviewRepository;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final MemberRepository memberRepository;
    private final LessonRepository lessonRepository;
    private final AtomicLong idSequence = new AtomicLong(1);

    public ReviewService(ReviewRepository reviewRepository,
                         MemberRepository memberRepository,
                         LessonRepository lessonRepository) {
        this.reviewRepository = reviewRepository;
        this.memberRepository = memberRepository;
        this.lessonRepository = lessonRepository;
    }

    public Review addReview(String memberId, String lessonId, int ratingValue, String text) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new EntityNotFoundException("Member not found: " + memberId));
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new EntityNotFoundException("Lesson not found: " + lessonId));

        if (!lesson.hasMember(member)) {
            throw new MemberNotAttendedException(
                    "Member " + memberId + " did not attend lesson " + lessonId);
        }
        if (reviewRepository.existsForMemberAndLesson(member, lesson)) {
            throw new DuplicateBookingException(
                    "Member " + memberId + " has already reviewed lesson " + lessonId);
        }

        Rating rating = Rating.fromValue(ratingValue);
        Review review = new Review(nextId(), member, lesson, rating, text);
        lesson.addReview(review);
        reviewRepository.save(review);
        return review;
    }

    public List<Review> listReviewsForLesson(String lessonId) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new EntityNotFoundException("Lesson not found: " + lessonId));
        return reviewRepository.findByLesson(lesson);
    }

    private String nextId() {
        return String.format("R%04d", idSequence.getAndIncrement());
    }
}
