package com.flc.ui;

import com.flc.model.Booking;
import com.flc.model.Lesson;
import com.flc.model.Member;
import com.flc.model.Review;
import com.flc.service.ReportService;

import java.io.PrintStream;
import java.util.Collection;
import java.util.List;

public class ConsolePrinter {
    private final PrintStream out;

    public ConsolePrinter(PrintStream out) {
        this.out = out;
    }

    public void banner(String title) {
        out.println();
        out.println("=".repeat(80));
        out.println(" " + title);
        out.println("=".repeat(80));
    }

    public void info(String msg) {
        out.println("[INFO] " + msg);
    }

    public void error(String msg) {
        out.println("[ERROR] " + msg);
    }

    public void blank() {
        out.println();
    }

    public void raw(String msg) {
        out.println(msg);
    }

    public void printMembers(Collection<Member> members) {
        banner("Members");
        out.printf("%-6s %-20s %-30s%n", "ID", "Name", "Email");
        out.println("-".repeat(60));
        members.forEach(m -> out.printf("%-6s %-20s %-30s%n",
                m.getId(), m.getName(), m.getEmail()));
    }

    public void printLessons(List<Lesson> lessons, String title) {
        banner(title);
        if (lessons.isEmpty()) {
            info("No lessons found.");
            return;
        }
        out.printf("%-5s %-3s %-9s %-11s %-12s %-11s %-6s %-4s%n",
                "ID", "W#", "Day", "Timeslot", "Exercise", "Time", "Booked", "Avail");
        out.println("-".repeat(72));
        for (Lesson l : lessons) {
            out.printf("%-5s %-3d %-9s %-11s %-12s %-11s %-6s %-4d%n",
                    l.getId(),
                    l.getWeekendNumber(),
                    l.getDay(),
                    l.getTimeslot(),
                    l.getExercise().getName(),
                    l.getTimeslot().getDisplayTime(),
                    l.getBookedMembers().size() + "/" + Lesson.MAX_CAPACITY,
                    l.availableSeats());
        }
    }

    public void printBookings(List<Booking> bookings, String title) {
        banner(title);
        if (bookings.isEmpty()) {
            info("No bookings found.");
            return;
        }
        out.printf("%-7s %-20s %-5s %-3s %-9s %-11s %-12s %-9s%n",
                "ID", "Member", "Less", "W#", "Day", "Timeslot", "Exercise", "Status");
        out.println("-".repeat(82));
        for (Booking b : bookings) {
            Lesson l = b.getLesson();
            out.printf("%-7s %-20s %-5s %-3d %-9s %-11s %-12s %-9s%n",
                    b.getId(),
                    b.getMember().getName(),
                    l.getId(),
                    l.getWeekendNumber(),
                    l.getDay(),
                    l.getTimeslot(),
                    l.getExercise().getName(),
                    b.getStatus());
        }
    }

    public void printReviews(List<Review> reviews, String title) {
        banner(title);
        if (reviews.isEmpty()) {
            info("No reviews found.");
            return;
        }
        for (Review r : reviews) {
            out.printf("[%s] %s - %d/5 (%s): %s%n",
                    r.getId(), r.getMember().getName(),
                    r.getRating().getValue(), r.getRating().getLabel(),
                    r.getText());
        }
    }

    public void printAttendanceReport(List<ReportService.LessonAttendanceRow> rows, int month) {
        banner("Report 1: Members Attended per Lesson per Day (Month " + month + ")");
        out.printf("%-5s %-3s %-9s %-11s %-12s %-8s %-8s%n",
                "ID", "W#", "Day", "Timeslot", "Exercise", "Attended", "AvgRtg");
        out.println("-".repeat(62));
        for (ReportService.LessonAttendanceRow r : rows) {
            out.printf("%-5s %-3d %-9s %-11s %-12s %-8d %-8s%n",
                    r.lessonId(),
                    r.weekendNumber(),
                    r.day(),
                    r.timeslot(),
                    r.exerciseName(),
                    r.memberCount(),
                    r.averageRating() == 0.0 ? "-" : String.format("%.2f", r.averageRating()));
        }
    }

    public void printIncomeReport(List<ReportService.ExerciseIncomeRow> rows, int month) {
        banner("Report 2: Income per Exercise Type (Month " + month + ")");
        if (rows.isEmpty()) {
            info("No income recorded yet.");
            return;
        }

        String currency = "GBP "; // ✅ simple and safe

        out.printf("%-15s %-12s %-10s %-14s%n",
                "Exercise", "UnitPrice", "Attendees", "TotalIncome");
        out.println("-".repeat(55));

        for (ReportService.ExerciseIncomeRow r : rows) {
            out.printf("%-15s %s%-9.2f %-10d %s%-11.2f%n",
                    r.exerciseName(),
                    currency, r.unitPrice(),
                    r.totalAttendees(),
                    currency, r.totalIncome());
        }

        ReportService.ExerciseIncomeRow top = rows.get(0);
        blank();

        out.printf(">>> Highest income: %s (%s%.2f across %d attendees)%n",
                top.exerciseName(),
                currency, top.totalIncome(),
                top.totalAttendees());
    }
}
