package com.flc.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Lesson {
    public static final int MAX_CAPACITY = 4;

    private final String id;
    private final Exercise exercise;
    private final Day day;
    private final Timeslot timeslot;
    private final int weekendNumber;
    private final List<Member> bookedMembers = new ArrayList<>();
    private final List<Review> reviews = new ArrayList<>();

    public Lesson(String id, Exercise exercise, Day day, Timeslot timeslot, int weekendNumber) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Lesson id must not be blank");
        }
        if (exercise == null) {
            throw new IllegalArgumentException("Exercise must not be null");
        }
        if (day == null) {
            throw new IllegalArgumentException("Day must not be null");
        }
        if (timeslot == null) {
            throw new IllegalArgumentException("Timeslot must not be null");
        }
        if (weekendNumber < 1) {
            throw new IllegalArgumentException("Weekend number must be >= 1");
        }
        this.id = id.trim();
        this.exercise = exercise;
        this.day = day;
        this.timeslot = timeslot;
        this.weekendNumber = weekendNumber;
    }

    public String getId() {
        return id;
    }

    public Exercise getExercise() {
        return exercise;
    }

    public Day getDay() {
        return day;
    }

    public Timeslot getTimeslot() {
        return timeslot;
    }

    public int getWeekendNumber() {
        return weekendNumber;
    }

    public List<Member> getBookedMembers() {
        return Collections.unmodifiableList(bookedMembers);
    }

    public List<Review> getReviews() {
        return Collections.unmodifiableList(reviews);
    }

    public int availableSeats() {
        return MAX_CAPACITY - bookedMembers.size();
    }

    public boolean isFull() {
        return bookedMembers.size() >= MAX_CAPACITY;
    }

    public boolean hasMember(Member member) {
        return bookedMembers.contains(member);
    }

    public void addMember(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("Member must not be null");
        }
        if (isFull()) {
            throw new IllegalStateException("Lesson is full");
        }
        if (hasMember(member)) {
            throw new IllegalStateException("Member already booked for this lesson");
        }
        bookedMembers.add(member);
    }

    public void removeMember(Member member) {
        bookedMembers.remove(member);
    }

    public void addReview(Review review) {
        if (review == null) {
            throw new IllegalArgumentException("Review must not be null");
        }
        reviews.add(review);
    }

    public double averageRating() {
        if (reviews.isEmpty()) {
            return 0.0;
        }
        double sum = 0.0;
        for (Review r : reviews) {
            sum += r.getRating().getValue();
        }
        return sum / reviews.size();
    }

    public double income() {
        return exercise.getPrice() * bookedMembers.size();
    }

    public int attendedCount() {
        return reviews.size();
    }

    public double attendedIncome() {
        return exercise.getPrice() * attendedCount();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Lesson other)) return false;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("[%s] W%d %s %s %s - %s (%d/%d booked)",
                id, weekendNumber, day, timeslot, timeslot.getDisplayTime(),
                exercise.getName(), bookedMembers.size(), MAX_CAPACITY);
    }
}
