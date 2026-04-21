package com.flc.ui;

import com.flc.repository.BookingRepository;
import com.flc.repository.ExerciseRepository;
import com.flc.repository.LessonRepository;
import com.flc.repository.MemberRepository;
import com.flc.repository.ReviewRepository;
import com.flc.service.BookingService;
import com.flc.service.ReportService;
import com.flc.service.ReviewService;
import com.flc.service.TimetableService;
import com.flc.util.DataSeeder;

public class AppContext {
    private final ExerciseRepository exerciseRepository = new ExerciseRepository();
    private final MemberRepository memberRepository = new MemberRepository();
    private final LessonRepository lessonRepository = new LessonRepository();
    private final BookingRepository bookingRepository = new BookingRepository();
    private final ReviewRepository reviewRepository = new ReviewRepository();

    private final TimetableService timetableService = new TimetableService(lessonRepository);
    private final ReviewService reviewService = new ReviewService(reviewRepository, memberRepository, lessonRepository);
    private final BookingService bookingService = new BookingService(bookingRepository, lessonRepository, memberRepository, reviewService);
    private final ReportService reportService = new ReportService(lessonRepository);

    public static AppContext seeded() {
        AppContext ctx = new AppContext();
        DataSeeder.seedAll(
                ctx.exerciseRepository,
                ctx.memberRepository,
                ctx.lessonRepository,
                ctx.bookingService,
                ctx.reviewService
        );
        return ctx;
    }

    public ExerciseRepository exerciseRepository() { return exerciseRepository; }
    public MemberRepository memberRepository() { return memberRepository; }
    public LessonRepository lessonRepository() { return lessonRepository; }
    public BookingRepository bookingRepository() { return bookingRepository; }
    public ReviewRepository reviewRepository() { return reviewRepository; }

    public TimetableService timetableService() { return timetableService; }
    public BookingService bookingService() { return bookingService; }
    public ReviewService reviewService() { return reviewService; }
    public ReportService reportService() { return reportService; }
}
