package com.flc.repository;

import com.flc.model.Booking;
import com.flc.model.Lesson;
import com.flc.model.Member;

import java.util.List;
import java.util.stream.Collectors;

public class BookingRepository extends InMemoryRepository<Booking> {
    public BookingRepository() {
        super(Booking::getId);
    }

    public List<Booking> findActiveByMember(Member member) {
        return findAll().stream()
                .filter(Booking::isActive)
                .filter(b -> b.getMember().equals(member))
                .collect(Collectors.toList());
    }

    public List<Booking> findActiveByLesson(Lesson lesson) {
        return findAll().stream()
                .filter(Booking::isActive)
                .filter(b -> b.getLesson().equals(lesson))
                .collect(Collectors.toList());
    }
}
