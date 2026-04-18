package com.flc.exception;

public class LessonFullException extends RuntimeException {
    public LessonFullException(String message) {
        super(message);
    }
}
