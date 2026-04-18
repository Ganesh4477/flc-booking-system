package com.flc.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class RatingTest {

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5})
    void validRatings(int value) {
        Rating r = Rating.fromValue(value);
        assertEquals(value, r.getValue());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, 6, 100})
    void invalidRatingsRejected(int value) {
        assertThrows(IllegalArgumentException.class, () -> Rating.fromValue(value));
    }

    @Test
    void labelsMatchSpec() {
        assertEquals("Very Dissatisfied", Rating.fromValue(1).getLabel());
        assertEquals("Dissatisfied", Rating.fromValue(2).getLabel());
        assertEquals("Ok", Rating.fromValue(3).getLabel());
        assertEquals("Satisfied", Rating.fromValue(4).getLabel());
        assertEquals("Very Satisfied", Rating.fromValue(5).getLabel());
    }
}
