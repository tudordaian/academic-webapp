package com.example.moodle.exceptions;

public class YearDoesNotMatchGroupException extends RuntimeException {
    public YearDoesNotMatchGroupException(String message) {
        super(message);
    }
}
