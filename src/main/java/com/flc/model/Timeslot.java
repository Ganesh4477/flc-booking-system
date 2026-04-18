package com.flc.model;

public enum Timeslot {
    MORNING("09:00 - 10:00"),
    AFTERNOON("13:00 - 14:00"),
    EVENING("18:00 - 19:00");

    private final String displayTime;

    Timeslot(String displayTime) {
        this.displayTime = displayTime;
    }

    public String getDisplayTime() {
        return displayTime;
    }

    public static Timeslot fromString(String s) {
        if (s == null) {
            throw new IllegalArgumentException("Timeslot cannot be null");
        }
        return Timeslot.valueOf(s.trim().toUpperCase());
    }
}
