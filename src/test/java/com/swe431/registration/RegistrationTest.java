package com.swe431.registration;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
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

    // Adding the same student ID or the same course code a second time is refused.
    @Test
    void duplicateStudentOrCourseIsRefused() {
        addStudent("111111111");
        addCourse("CS101", 5);
        assertThrows(InvalidInputException.class, () -> addStudent("111111111"));
        assertThrows(InvalidInputException.class, () -> addCourse("CS101", 5));
    }

    // ---------------- Member 2 (Elif): enrollment eligibility, prerequisites and credit limit ----------------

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

    // Boundary: with two prerequisites, completing exactly both is enough.
    @Test
    void studentWithAllPrerequisitesIsEnrolled() {
        system.addCourse(new Course("CS201", 5, Set.of("CS101", "MATH101")));
        system.addStudent(new Student("111111111", StudentStatus.ACTIVE, Set.of("CS101", "MATH101")));
        assertEquals(EnrollmentResult.ENROLLED, system.enroll("111111111", "CS201"));
    }

    // Boundary: completing one of the two prerequisites is one short of all, so the student is rejected.
    @Test
    void studentMissingOnePrerequisiteIsRejected() {
        system.addCourse(new Course("CS201", 5, Set.of("CS101", "MATH101")));
        system.addStudent(new Student("111111111", StudentStatus.ACTIVE, Set.of("CS101")));
        assertEquals(EnrollmentResult.REJECTED_PREREQUISITES, system.enroll("111111111", "CS201"));
        assertEquals(0, system.getEnrolledCount("CS201"));
    }

    // Credit limit: a student may be enrolled in at most 18 credits. Here 15 + 3 = 18, exactly the limit, so it is accepted.
    @Test
    void studentReachingExactlyTheCreditLimitIsEnrolled() {
        addStudent("111111111");
        system.addCourse(new Course("CS101", 5, 15, Set.of()));
        system.addCourse(new Course("CS102", 5, 3, Set.of()));
        system.enroll("111111111", "CS101");
        assertEquals(EnrollmentResult.ENROLLED, system.enroll("111111111", "CS102"));
        assertEquals(18, system.getEnrolledCredits("111111111"));
    }

    // Boundary: 15 + 4 = 19 is one credit over the limit, so the student is rejected and nothing changes.
    @Test
    void studentOneCreditOverTheLimitIsRejected() {
        addStudent("111111111");
        system.addCourse(new Course("CS101", 5, 15, Set.of()));
        system.addCourse(new Course("CS103", 5, 4, Set.of()));
        system.enroll("111111111", "CS101");
        assertEquals(EnrollmentResult.REJECTED_CREDIT_LIMIT, system.enroll("111111111", "CS103"));
        assertEquals(Optional.empty(), system.getEnrollmentStatus("111111111", "CS103"));
        assertEquals(15, system.getEnrolledCredits("111111111"));
    }

    // Withdrawing gives the credits back: after dropping the 15-credit course, an 18-credit course fits.
    @Test
    void withdrawingGivesCreditsBack() {
        addStudent("111111111");
        system.addCourse(new Course("CS101", 5, 15, Set.of()));
        system.addCourse(new Course("CS104", 5, 18, Set.of()));
        system.enroll("111111111", "CS101");
        system.withdraw("111111111", "CS101");
        assertEquals(0, system.getEnrolledCredits("111111111"));
        assertEquals(EnrollmentResult.ENROLLED, system.enroll("111111111", "CS104"));
    }

    // ---------------- Member 3 (Rayan): course capacity and duplicate enrollment ----------------

    // Boundary: the last free seat (capacity 1) still enrolls the student, and no seat is left.
    @Test
    void lastFreeSeatEnrollsStudent() {
        addCourse("CS101", 1);
        addStudent("111111111");
        assertEquals(EnrollmentResult.ENROLLED, system.enroll("111111111", "CS101"));
        assertEquals(0, system.getAvailableSeats("CS101"));
    }

    // Boundary: one more than the capacity. With capacity 1, the second student finds the course full and goes to the waitlist.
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

    // The course is still full, so promoting does nothing: nobody moves up and the queue is unchanged.
    @Test
    void fullCourseDoesNotPromoteAnyone() {
        fillCourseAndQueueTwo();
        assertEquals(Optional.empty(), system.promoteNext("CS101"));
        assertEquals(List.of("222222222", "333333333"), system.getWaitlist("CS101"));
    }
}
