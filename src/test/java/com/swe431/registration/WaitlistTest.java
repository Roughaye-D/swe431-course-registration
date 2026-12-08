package com.swe431.registration;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Najva: waitlist and promotion.
class WaitlistTest {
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

    // Capacity 1: student 1 is enrolled, students 2 and 3 are waiting (2 first, then 3).
    private void fillCourseAndQueueTwo() {
        addCourse("CS101", 1);
        addStudent("220513681");
        addStudent("230513303");
        addStudent("230513090");
        system.enroll("220513681", "CS101");
        system.enroll("230513303", "CS101");
        system.enroll("230513090", "CS101");
    }

    // When student 1 withdraws, student 2 (the first in the queue) leaves the waitlist.
    @Test
    void firstWaitingStudentLeavesTheQueue() {
        fillCourseAndQueueTwo();
        system.withdraw("220513681", "CS101");
        assertFalse(system.getWaitlist("CS101").contains("230513303"));
    }

    // Same situation: after student 2 is promoted, student 3 moves up to first place (first in, first out).
    @Test
    void nextStudentMovesUpToFirstPlace() {
        fillCourseAndQueueTwo();
        system.withdraw("220513681", "CS101");
        assertEquals(List.of("230513090"), system.getWaitlist("CS101"));
    }

    // The promoted student becomes ENROLLED and the freed seat is filled again (count back to capacity).
    @Test
    void promotedStudentIsEnrolledAndSeatIsFilled() {
        fillCourseAndQueueTwo();
        system.withdraw("220513681", "CS101");
        assertEquals(Optional.of(EnrollmentStatus.ENROLLED), system.getEnrollmentStatus("230513303", "CS101"));
        assertEquals(1, system.getEnrolledCount("CS101"));
        assertEquals(0, system.getAvailableSeats("CS101"));
    }

    // Nobody is waiting, so the freed seat stays open and nobody is promoted.
    @Test
    void emptyWaitlistLeavesSeatOpen() {
        addCourse("CS101", 1);
        addStudent("220513681");
        system.enroll("220513681", "CS101");
        system.withdraw("220513681", "CS101");
        assertEquals(Optional.empty(), system.promoteNext("CS101"));
        assertEquals(1, system.getAvailableSeats("CS101"));
    }

    // The course is still full, so promoting does nothing: nobody moves up and the queue is unchanged.
    @Test
    void fullCourseDoesNotPromoteAnyone() {
        fillCourseAndQueueTwo();
        assertEquals(Optional.empty(), system.promoteNext("CS101"));
        assertEquals(List.of("230513303", "230513090"), system.getWaitlist("CS101"));
    }
}
