package com.swe431.registration;

/** Malformed student ID or course code (BR01, BR02). */
public class InvalidInputException extends IllegalArgumentException {
    private static final long serialVersionUID = 1L;
    public InvalidInputException(String message) { super(message); }
}
