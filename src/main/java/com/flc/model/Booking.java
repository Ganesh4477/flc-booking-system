package com.flc.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Booking {
    private final String id;
    private final Member member;
    private Lesson lesson;
    private BookingStatus status;
    private final LocalDateTime createdAt;

    public Booking(String id, Member member, Lesson lesson) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Booking id must not be blank");
        }
        if (member == null) {
            throw new IllegalArgumentException("Member must not be null");
        }
        if (lesson == null) {
            throw new IllegalArgumentException("Lesson must not be null");
        }
        this.id = id.trim();
        this.member = member;
        this.lesson = lesson;
        this.status = BookingStatus.BOOKED;
        this.createdAt = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public Member getMember() {
        return member;
    }

    public Lesson getLesson() {
        return lesson;
    }

    public void setLesson(Lesson lesson) {
        this.lesson = lesson;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isActive() {
        return status == BookingStatus.BOOKED || status == BookingStatus.CHANGED;
    }

    public boolean isAttended() {
        return status == BookingStatus.ATTENDED;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Booking other)) return false;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Booking[%s] %s -> %s [%s]",
                id, member.getName(), lesson.getId(), status);
    }
}
