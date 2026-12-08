package com.swe431.registration;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Rayan: course capacity and duplicate enrollment.
class CapacityTest {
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

    // Boundary: the last free seat (capacity 1) still enrolls the student, and no seat is left.
    @Test
    void lastFreeSeatEnrollsStudent() {
        addCourse("CS101", 1);
        addStudent("220513681");
        assertEquals(EnrollmentResult.ENROLLED, system.enroll("220513681", "CS101"));
        assertEquals(0, system.getAvailableSeats("CS101"));
    }

    // Boundary: one more than the capacity. With capacity 1, the second student finds the course full and goes to the waitlist.
    @Test
    void fullCourseSendsStudentToWaitlist() {
        addCourse("CS101", 1);
        addStudent("220513681");
        addStudent("230513303");
        system.enroll("220513681", "CS101");
        assertEquals(EnrollmentResult.WAITLISTED, system.enroll("230513303", "CS101"));
        assertEquals(1, system.getEnrolledCount("CS101"));
        assertEquals(List.of("230513303"), system.getWaitlist("CS101"));
    }

    // A student who is already enrolled cannot enroll again, and no second seat is used.
    @Test
    void duplicateEnrollmentIsRefused() {
        addCourse("CS101", 5);
        addStudent("220513681");
        system.enroll("220513681", "CS101");
        assertEquals(EnrollmentResult.REJECTED_DUPLICATE, system.enroll("220513681", "CS101"));
        assertEquals(1, system.getEnrolledCount("CS101"));
    }

    // A student with no registration yet has no status, and after enrolling the status is ENROLLED.
    @Test
    void firstEnrollmentGoesThrough() {
        addCourse("CS101", 5);
        addStudent("220513681");
        assertEquals(Optional.empty(), system.getEnrollmentStatus("220513681", "CS101"));
        system.enroll("220513681", "CS101");
        assertEquals(Optional.of(EnrollmentStatus.ENROLLED), system.getEnrollmentStatus("220513681", "CS101"));
    }
}
