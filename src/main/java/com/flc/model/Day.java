package com.flc.model;

public enum Day {
    SATURDAY,
    SUNDAY;

    public static Day fromString(String s) {
        if (s == null) {
            throw new IllegalArgumentException("Day cannot be null");
        }
        return Day.valueOf(s.trim().toUpperCase());
    }
}
