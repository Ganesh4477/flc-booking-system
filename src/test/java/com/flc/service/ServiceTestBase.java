package com.flc.service;

import com.flc.model.Day;
import com.flc.model.Exercise;
import com.flc.model.Lesson;
import com.flc.model.Member;
import com.flc.model.Timeslot;
import com.flc.repository.BookingRepository;
import com.flc.repository.ExerciseRepository;
import com.flc.repository.LessonRepository;
import com.flc.repository.MemberRepository;
import com.flc.repository.ReviewRepository;

public abstract class ServiceTestBase {
    protected ExerciseRepository exerciseRepo;
    protected MemberRepository memberRepo;
    protected LessonRepository lessonRepo;
    protected BookingRepository bookingRepo;
    protected ReviewRepository reviewRepo;

    protected BookingService bookingService;
    protected TimetableService timetableService;
    protected ReviewService reviewService;
    protected ReportService reportService;

    protected void setupFresh() {
        exerciseRepo = new ExerciseRepository();
        memberRepo = new MemberRepository();
        lessonRepo = new LessonRepository();
        bookingRepo = new BookingRepository();
        reviewRepo = new ReviewRepository();

        reviewService = new ReviewService(reviewRepo, memberRepo, lessonRepo);
        bookingService = new BookingService(bookingRepo, lessonRepo, memberRepo, reviewService);
        timetableService = new TimetableService(lessonRepo);
        reportService = new ReportService(lessonRepo);
    }

    protected Exercise addExercise(String name, double price) {
        return exerciseRepo.save(new Exercise(name, price));
    }

    protected Member addMember(String id, String name) {
        return memberRepo.save(new Member(id, name, name.toLowerCase().replace(" ", ".") + "@x.com"));
    }

    protected Lesson addLesson(String id, Exercise ex, Day day, Timeslot t, int weekend) {
        return lessonRepo.save(new Lesson(id, ex, day, t, weekend));
    }
}
