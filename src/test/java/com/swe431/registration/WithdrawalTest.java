package com.swe431.registration;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Tabarak: course withdrawal.
class WithdrawalTest {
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

    // An enrolled student can withdraw, and their status becomes DROPPED.
    @Test
    void enrolledStudentCanWithdraw() {
        addCourse("CS101", 5);
        addStudent("220513681");
        system.enroll("220513681", "CS101");
        system.withdraw("220513681", "CS101");
        assertEquals(Optional.of(EnrollmentStatus.DROPPED), system.getEnrollmentStatus("220513681", "CS101"));
    }

    // A student who never enrolled cannot withdraw.
    @Test
    void studentWhoNeverEnrolledIsRefused() {
        addCourse("CS101", 5);
        addStudent("220513681");
        assertThrows(NotEnrolledException.class, () -> system.withdraw("220513681", "CS101"));
    }

    // Withdrawing frees exactly one seat: the enrolled count goes down by one.
    @Test
    void withdrawalFreesOneSeat() {
        addCourse("CS101", 5);
        addStudent("220513681");
        system.enroll("220513681", "CS101");
        system.withdraw("220513681", "CS101");
        assertEquals(0, system.getEnrolledCount("CS101"));
        assertEquals(5, system.getAvailableSeats("CS101"));
    }

    // A second withdrawal fails, and the count does not go below zero.
    @Test
    void secondWithdrawalFails() {
        addCourse("CS101", 5);
        addStudent("220513681");
        system.enroll("220513681", "CS101");
        system.withdraw("220513681", "CS101");
        assertThrows(NotEnrolledException.class, () -> system.withdraw("220513681", "CS101"));
        assertEquals(0, system.getEnrolledCount("CS101"));
    }
}
