package com.flc.repository;

import com.flc.model.Lesson;
import com.flc.model.Member;
import com.flc.model.Review;

import java.util.List;
import java.util.stream.Collectors;

public class ReviewRepository extends InMemoryRepository<Review> {
    public ReviewRepository() {
        super(Review::getId);
    }

    public List<Review> findByLesson(Lesson lesson) {
        return findAll().stream()
                .filter(r -> r.getLesson().equals(lesson))
                .collect(Collectors.toList());
    }

    public List<Review> findByMember(Member member) {
        return findAll().stream()
                .filter(r -> r.getMember().equals(member))
                .collect(Collectors.toList());
    }

    public boolean existsForMemberAndLesson(Member member, Lesson lesson) {
        return findAll().stream()
                .anyMatch(r -> r.getMember().equals(member) && r.getLesson().equals(lesson));
    }
}
