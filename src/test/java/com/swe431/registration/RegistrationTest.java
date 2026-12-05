package com.swe431.registration;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class RegistrationTest {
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

    // ---------------- Member 1 (Roughaye): student ID, course code and existence ----------------

    // A student ID with exactly 9 digits is valid.
    @Test
    void validStudentId() {
        assertTrue(Validator.isValidStudentId("123456789"));
    }

    // 8 digits and 10 digits are the boundaries just below and just above 9, so both are invalid.
    @ParameterizedTest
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

    // A well-formed student ID that was never added does not exist.
    @Test
    void unknownStudentIsNotFound() {
        addCourse("CS101", 5);
        assertThrows(NotFoundException.class, () -> system.enroll("999999999", "CS101"));
    }

    // A well-formed course code that was never added does not exist.
    @Test
    void unknownCourseIsNotFound() {
        addStudent("111111111");
        assertThrows(NotFoundException.class, () -> system.enroll("111111111", "MATH999"));
    }

    // ---------------- Member 2 (Elif): enrollment eligibility and prerequisites ----------------

    // An active student enrolling in a course without prerequisites is accepted.
    @Test
    void eligibleStudentIsEnrolled() {
        addCourse("CS101", 5);
        addStudent("111111111");
        assertEquals(EnrollmentResult.ENROLLED, system.enroll("111111111", "CS101"));
    }

    // An inactive student is rejected and nothing is recorded.
    @Test
    void inactiveStudentIsRejected() {
        addCourse("CS101", 5);
        system.addStudent(new Student("111111111", StudentStatus.INACTIVE, Set.of()));
        assertEquals(EnrollmentResult.REJECTED_INACTIVE, system.enroll("111111111", "CS101"));
        assertEquals(Optional.empty(), system.getEnrollmentStatus("111111111", "CS101"));
    }

    // A student who completed the prerequisite can enroll in the course that needs it.
    @Test
    void studentWithPrerequisiteIsEnrolled() {
        system.addCourse(new Course("CS201", 5, Set.of("CS101")));
        system.addStudent(new Student("111111111", StudentStatus.ACTIVE, Set.of("CS101")));
        assertEquals(EnrollmentResult.ENROLLED, system.enroll("111111111", "CS201"));
    }

    // A student who did not complete the prerequisite is rejected.
    @Test
    void studentWithoutPrerequisiteIsRejected() {
        system.addCourse(new Course("CS201", 5, Set.of("CS101")));
        addStudent("111111111");
        assertEquals(EnrollmentResult.REJECTED_PREREQUISITES, system.enroll("111111111", "CS201"));
        assertEquals(0, system.getEnrolledCount("CS201"));
    }

    // ---------------- Member 3 (Rayan): course capacity and duplicate enrollment ----------------

    // A free seat means the student is enrolled and the seat count goes down.
    @Test
    void freeSeatEnrollsStudent() {
        addCourse("CS101", 2);
        addStudent("111111111");
        assertEquals(EnrollmentResult.ENROLLED, system.enroll("111111111", "CS101"));
        assertEquals(1, system.getAvailableSeats("CS101"));
    }

    // Boundary: with capacity 1, the second student finds the course full and goes to the waitlist.
    @Test
    void fullCourseSendsStudentToWaitlist() {
        addCourse("CS101", 1);
        addStudent("111111111");
        addStudent("222222222");
        system.enroll("111111111", "CS101");
        assertEquals(EnrollmentResult.WAITLISTED, system.enroll("222222222", "CS101"));
        assertEquals(1, system.getEnrolledCount("CS101"));
        assertEquals(List.of("222222222"), system.getWaitlist("CS101"));
    }

    // A student who is already enrolled cannot enroll again, and no second seat is used.
    @Test
    void duplicateEnrollmentIsRefused() {
        addCourse("CS101", 5);
        addStudent("111111111");
        system.enroll("111111111", "CS101");
        assertEquals(EnrollmentResult.REJECTED_DUPLICATE, system.enroll("111111111", "CS101"));
        assertEquals(1, system.getEnrolledCount("CS101"));
    }

    // A student with no registration yet has no status, and after enrolling the status is ENROLLED.
    @Test
    void firstEnrollmentGoesThrough() {
        addCourse("CS101", 5);
        addStudent("111111111");
        assertEquals(Optional.empty(), system.getEnrollmentStatus("111111111", "CS101"));
        system.enroll("111111111", "CS101");
        assertEquals(Optional.of(EnrollmentStatus.ENROLLED), system.getEnrollmentStatus("111111111", "CS101"));
    }

    // ---------------- Member 4 (Tabarak): course withdrawal ----------------

    // An enrolled student can withdraw, and their status becomes DROPPED.
    @Test
    void enrolledStudentCanWithdraw() {
        addCourse("CS101", 5);
        addStudent("111111111");
        system.enroll("111111111", "CS101");
        system.withdraw("111111111", "CS101");
        assertEquals(Optional.of(EnrollmentStatus.DROPPED), system.getEnrollmentStatus("111111111", "CS101"));
    }

    // A student who never enrolled cannot withdraw.
    @Test
    void studentWhoNeverEnrolledIsRefused() {
        addCourse("CS101", 5);
        addStudent("111111111");
        assertThrows(NotEnrolledException.class, () -> system.withdraw("111111111", "CS101"));
    }

    // Withdrawing frees exactly one seat: the enrolled count goes down by one.
    @Test
    void withdrawalFreesOneSeat() {
        addCourse("CS101", 5);
        addStudent("111111111");
        system.enroll("111111111", "CS101");
        system.withdraw("111111111", "CS101");
        assertEquals(0, system.getEnrolledCount("CS101"));
        assertEquals(5, system.getAvailableSeats("CS101"));
    }

    // A second withdrawal fails, and the count does not go below zero.
    @Test
    void secondWithdrawalFails() {
        addCourse("CS101", 5);
        addStudent("111111111");
        system.enroll("111111111", "CS101");
        system.withdraw("111111111", "CS101");
        assertThrows(NotEnrolledException.class, () -> system.withdraw("111111111", "CS101"));
        assertEquals(0, system.getEnrolledCount("CS101"));
    }

    // ---------------- Member 5 (Najwa): waitlist and promotion ----------------

    // Capacity 1: student 1 is enrolled, students 2 and 3 are waiting (2 first, then 3).
    private void fillCourseAndQueueTwo() {
        addCourse("CS101", 1);
        addStudent("111111111");
        addStudent("222222222");
        addStudent("333333333");
        system.enroll("111111111", "CS101");
        system.enroll("222222222", "CS101");
        system.enroll("333333333", "CS101");
    }

    // When student 1 withdraws, student 2 (the first in the queue) leaves the waitlist.
    @Test
    void firstWaitingStudentLeavesTheQueue() {
        fillCourseAndQueueTwo();
        system.withdraw("111111111", "CS101");
        assertFalse(system.getWaitlist("CS101").contains("222222222"));
    }

    // Same situation: after student 2 is promoted, student 3 moves up to first place (first in, first out).
    @Test
    void nextStudentMovesUpToFirstPlace() {
        fillCourseAndQueueTwo();
        system.withdraw("111111111", "CS101");
        assertEquals(List.of("333333333"), system.getWaitlist("CS101"));
    }

    // The promoted student becomes ENROLLED and the freed seat is filled again (count back to capacity).
    @Test
    void promotedStudentIsEnrolledAndSeatIsFilled() {
        fillCourseAndQueueTwo();
        system.withdraw("111111111", "CS101");
        assertEquals(Optional.of(EnrollmentStatus.ENROLLED), system.getEnrollmentStatus("222222222", "CS101"));
        assertEquals(1, system.getEnrolledCount("CS101"));
        assertEquals(0, system.getAvailableSeats("CS101"));
    }

    // Nobody is waiting, so the freed seat stays open and nobody is promoted.
    @Test
    void emptyWaitlistLeavesSeatOpen() {
        addCourse("CS101", 1);
        addStudent("111111111");
        system.enroll("111111111", "CS101");
        system.withdraw("111111111", "CS101");
        assertEquals(Optional.empty(), system.promoteNext("CS101"));
        assertEquals(1, system.getAvailableSeats("CS101"));
    }
}
