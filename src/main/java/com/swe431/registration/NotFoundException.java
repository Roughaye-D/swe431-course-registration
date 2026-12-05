package com.swe431.registration;

/** Student or course does not exist (BR03). */
public class NotFoundException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public NotFoundException(String message) { super(message); }
}
