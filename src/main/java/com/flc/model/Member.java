package com.flc.model;

import java.util.Objects;

public class Member {
    private final String id;
    private final String name;
    private final String email;

    public Member(String id, String name, String email) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Member id must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Member name must not be blank");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Member email is invalid");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.email = email.trim();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Member other)) return false;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return String.format("%s - %s <%s>", id, name, email);
    }
}
