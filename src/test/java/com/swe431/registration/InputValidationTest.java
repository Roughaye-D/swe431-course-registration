package com.swe431.registration;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

// Roughaye: student ID, course code and existence.
class InputValidationTest {
    private RegistrationSystem system;

    @BeforeEach
    void setUp() {
        system = new RegistrationSystem();
    }

    private void addStudent(String id) {
        system.addStudent(new Student(id, StudentStatus.ACTIVE, Set.of()));
    }

    private void addCourse(String code, int capacity) {
        system.addCourse(new Course(code, capacity, Set.of()));
    }

    // A student ID with exactly 9 digits is valid.
    @Test
    void validStudentId() {
        assertTrue(Validator.isValidStudentId("123456789"));
    }

    // 8 digits and 10 digits are the boundaries just below and just above 9, so both are invalid.
    // A missing value (null) is not a 9-digit ID either, so it is invalid too.
    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"12345678", "1234567890"})
    void invalidStudentIdLength(String id) {
        assertFalse(Validator.isValidStudentId(id));
    }

    // A course code with 2 uppercase letters and 3 digits is valid.
    @Test
    void validCourseCode() {
        assertTrue(Validator.isValidCourseCode("CS101"));
    }

    // Lowercase letters are not allowed in a course code.
    @Test
    void invalidCourseCode() {
        assertFalse(Validator.isValidCourseCode("cs101"));
    }

    // 1 letter and 5 letters are just below and just above the allowed 2 to 4 letters, so both are invalid.
    @ParameterizedTest
    @ValueSource(strings = {"C101", "ABCDE101"})
    void invalidCourseCodeLetterCount(String code) {
        assertFalse(Validator.isValidCourseCode(code));
    }

    // 4 letters is the upper boundary of the allowed 2 to 4 letters, so it is valid.
    @Test
    void validCourseCodeWithFourLetters() {
        assertTrue(Validator.isValidCourseCode("ABCD101"));
    }

    // A badly formatted student ID passed straight to enroll() is refused before anything else is checked.
    @Test
    void badlyFormattedIdIsRefusedByEnroll() {
        addCourse("CS101", 5);
        assertThrows(InvalidInputException.class, () -> system.enroll("12345678", "CS101"));
    }

    // A well-formed student ID that was never added does not exist.
    @Test
    void unknownStudentIsNotFound() {
        addCourse("CS101", 5);
        assertThrows(NotFoundException.class, () -> system.enroll("999999999", "CS101"));
    }

    // A well-formed course code that was never added does not exist.
    @Test
    void unknownCourseIsNotFound() {
        addStudent("220513681");
        assertThrows(NotFoundException.class, () -> system.enroll("220513681", "MATH999"));
    }

    // Adding the same student ID or the same course code a second time is refused.
    @Test
    void duplicateStudentOrCourseIsRefused() {
        addStudent("220513681");
        addCourse("CS101", 5);
        assertThrows(InvalidInputException.class, () -> addStudent("220513681"));
        assertThrows(InvalidInputException.class, () -> addCourse("CS101", 5));
    }
}
