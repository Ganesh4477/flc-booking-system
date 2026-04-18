package com.flc.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MemberTest {

    @Test
    void createsValidMember() {
        Member m = new Member("M1", "Alice", "alice@x.com");
        assertEquals("M1", m.getId());
        assertEquals("Alice", m.getName());
    }

    @Test
    void blankIdRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Member(" ", "Alice", "a@x.com"));
    }

    @Test
    void blankNameRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Member("M1", "", "a@x.com"));
    }

    @Test
    void invalidEmailRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Member("M1", "Alice", "notanemail"));
    }

    @Test
    void equalityByIdOnly() {
        Member a = new Member("M1", "Alice", "a@x.com");
        Member b = new Member("M1", "Alternate", "z@x.com");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }
}
