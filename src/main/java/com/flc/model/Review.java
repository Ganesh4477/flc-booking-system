package com.flc.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Review {
    private final String id;
    private final Member member;
    private final Lesson lesson;
    private final Rating rating;
    private final String text;
    private final LocalDateTime createdAt;

    public Review(String id, Member member, Lesson lesson, Rating rating, String text) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Review id must not be blank");
        }
        if (member == null) {
            throw new IllegalArgumentException("Member must not be null");
        }
        if (lesson == null) {
            throw new IllegalArgumentException("Lesson must not be null");
        }
        if (rating == null) {
            throw new IllegalArgumentException("Rating must not be null");
        }
        this.id = id.trim();
        this.member = member;
        this.lesson = lesson;
        this.rating = rating;
        this.text = text == null ? "" : text.trim();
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

    public Rating getRating() {
        return rating;
    }

    public String getText() {
        return text;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Review other)) return false;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("Review[%s] %s on %s: %d/5 - %s",
                id, member.getName(), lesson.getId(), rating.getValue(), text);
    }
}
