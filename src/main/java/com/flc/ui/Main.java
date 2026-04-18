package com.flc.ui;

import com.flc.model.Day;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Main {

    private final AppContext ctx;
    private final ConsolePrinter printer;
    private final Scanner scanner;

    public Main(AppContext ctx, Scanner scanner) {
        this.ctx = ctx;
        this.scanner = scanner;
        this.printer = new ConsolePrinter(System.out);
    }

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        AppContext ctx = AppContext.seeded();
        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            new Main(ctx, scanner).run();
        }
    }

    public void run() {
        printer.banner("Furzefield Leisure Centre - Booking System");
        printer.info("Data loaded: " + ctx.exerciseRepository().count() + " exercise types, "
                + ctx.memberRepository().count() + " members, "
                + ctx.lessonRepository().count() + " lessons, "
                + ctx.bookingRepository().count() + " bookings, "
                + ctx.reviewRepository().count() + " reviews.");

        while (true) {
            showMenu();
            String choice = prompt("Choose an option: ").trim();
            try {
                switch (choice) {
                    case "1" -> viewTimetableByDay();
                    case "2" -> viewTimetableByExercise();
                    case "3" -> viewTimetableByWeekend();
                    case "4" -> bookLesson();
                    case "5" -> changeBooking();
                    case "6" -> cancelBooking();
                    case "7" -> listMemberBookings();
                    case "8" -> addReview();
                    case "9" -> listLessonReviews();
                    case "10" -> printAttendanceReport();
                    case "11" -> printIncomeReport();
                    case "12" -> listAllMembers();
                    case "13" -> listAllExercises();
                    case "0" -> {
                        printer.info("Goodbye.");
                        return;
                    }
                    default -> printer.error("Unknown option: " + choice);
                }
            } catch (RuntimeException ex) {
                printer.error(ex.getMessage());
            }
        }
    }

    private void showMenu() {
        printer.banner("Main Menu");
        printer.raw(" 1) View timetable by day (Saturday/Sunday)");
        printer.raw(" 2) View timetable by exercise name");
        printer.raw(" 3) View timetable by weekend number");
        printer.raw(" 4) Book a lesson");
        printer.raw(" 5) Change an existing booking");
        printer.raw(" 6) Cancel a booking");
        printer.raw(" 7) List active bookings for a member");
        printer.raw(" 8) Add a review for a lesson I attended");
        printer.raw(" 9) View reviews for a lesson");
        printer.raw("10) REPORT: members per lesson per day + average rating");
        printer.raw("11) REPORT: highest-income exercise");
        printer.raw("12) List all members");
        printer.raw("13) List all exercise types");
        printer.raw(" 0) Exit");
    }

    private void viewTimetableByDay() {
        String input = prompt("Enter day (SATURDAY or SUNDAY): ");
        Day day = Day.fromString(input);
        printer.printLessons(ctx.timetableService().viewByDay(day),
                "Lessons on " + day);
    }

    private void viewTimetableByExercise() {
        String name = prompt("Enter exercise name (e.g. Yoga, Zumba, Aquacise): ");
        printer.printLessons(ctx.timetableService().viewByExercise(name),
                "Lessons for exercise: " + name);
    }

    private void viewTimetableByWeekend() {
        int w = parseInt(prompt("Enter weekend number (1-8): "));
        printer.printLessons(ctx.timetableService().viewByWeekend(w),
                "Lessons in weekend " + w);
    }

    private void bookLesson() {
        String memberId = prompt("Member ID (e.g. M001): ");
        String lessonId = prompt("Lesson ID (e.g. L001): ");
        var booking = ctx.bookingService().book(memberId, lessonId);
        printer.info("Booking created: " + booking.getId());
    }

    private void changeBooking() {
        String bookingId = prompt("Booking ID (e.g. B0001): ");
        String newLessonId = prompt("New Lesson ID: ");
        var booking = ctx.bookingService().changeBooking(bookingId, newLessonId);
        printer.info("Booking " + booking.getId() + " moved to lesson " + booking.getLesson().getId());
    }

    private void cancelBooking() {
        String bookingId = prompt("Booking ID to cancel: ");
        ctx.bookingService().cancel(bookingId);
        printer.info("Booking cancelled: " + bookingId);
    }

    private void listMemberBookings() {
        String memberId = prompt("Member ID: ");
        printer.printBookings(ctx.bookingService().listActiveForMember(memberId),
                "Active bookings for member " + memberId);
    }

    private void addReview() {
        String memberId = prompt("Member ID: ");
        String lessonId = prompt("Lesson ID attended: ");
        int rating = parseInt(prompt("Rating (1-5): "));
        String text = prompt("Review text: ");
        var review = ctx.reviewService().addReview(memberId, lessonId, rating, text);
        printer.info("Review recorded: " + review.getId());
    }

    private void listLessonReviews() {
        String lessonId = prompt("Lesson ID: ");
        printer.printReviews(ctx.reviewService().listReviewsForLesson(lessonId),
                "Reviews for lesson " + lessonId);
    }

    private void printAttendanceReport() {
        int upto = parseInt(prompt("Include weekends up to (default 4): ", "4"));
        printer.printAttendanceReport(ctx.reportService().buildAttendanceReport(upto), upto);
    }

    private void printIncomeReport() {
        int upto = parseInt(prompt("Include weekends up to (default 4): ", "4"));
        printer.printIncomeReport(ctx.reportService().buildIncomeReport(upto), upto);
    }

    private void listAllMembers() {
        printer.printMembers(ctx.memberRepository().findAll());
    }

    private void listAllExercises() {
        printer.banner("Exercise Types");
        ctx.exerciseRepository().findAll().forEach(e -> printer.raw(" - " + e));
    }

    private String prompt(String label) {
        System.out.print(label);
        return scanner.hasNextLine() ? scanner.nextLine() : "";
    }

    private String prompt(String label, String defaultValue) {
        String v = prompt(label);
        return (v == null || v.isBlank()) ? defaultValue : v;
    }

    private int parseInt(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Expected a number, got: " + s);
        }
    }
}
