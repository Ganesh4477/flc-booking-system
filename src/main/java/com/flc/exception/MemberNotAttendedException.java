package com.flc.exception;

public class MemberNotAttendedException extends RuntimeException {
    public MemberNotAttendedException(String message) {
        super(message);
    }
}
