package com.flc.model;

public enum Rating {
    VERY_DISSATISFIED(1, "Very Dissatisfied"),
    DISSATISFIED(2, "Dissatisfied"),
    OK(3, "Ok"),
    SATISFIED(4, "Satisfied"),
    VERY_SATISFIED(5, "Very Satisfied");

    private final int value;
    private final String label;

    Rating(int value, String label) {
        this.value = value;
        this.label = label;
    }

    public int getValue() {
        return value;
    }

    public String getLabel() {
        return label;
    }

    public static Rating fromValue(int value) {
        for (Rating r : values()) {
            if (r.value == value) {
                return r;
            }
        }
        throw new IllegalArgumentException("Rating must be between 1 and 5. Got: " + value);
    }
}
