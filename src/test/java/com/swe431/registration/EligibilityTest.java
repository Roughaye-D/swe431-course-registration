package com.swe431.registration;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Elif: enrollment eligibility, prerequisites and credit limit.
class EligibilityTest {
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

    // An active student enrolling in a course without prerequisites is accepted.
    @Test
    void eligibleStudentIsEnrolled() {
        addCourse("CS101", 5);
        addStudent("220513681");
        assertEquals(EnrollmentResult.ENROLLED, system.enroll("220513681", "CS101"));
    }

    // An inactive student is rejected and nothing is recorded.
    @Test
    void inactiveStudentIsRejected() {
        addCourse("CS101", 5);
        system.addStudent(new Student("220513357", StudentStatus.INACTIVE, Set.of()));
        assertEquals(EnrollmentResult.REJECTED_INACTIVE, system.enroll("220513357", "CS101"));
        assertEquals(Optional.empty(), system.getEnrollmentStatus("220513357", "CS101"));
    }

    // Boundary: with two prerequisites, completing exactly both is enough.
    @Test
    void studentWithAllPrerequisitesIsEnrolled() {
        system.addCourse(new Course("CS201", 5, Set.of("CS101", "MATH101")));
        system.addStudent(new Student("220513681", StudentStatus.ACTIVE, Set.of("CS101", "MATH101")));
        assertEquals(EnrollmentResult.ENROLLED, system.enroll("220513681", "CS201"));
    }

    // Boundary: completing one of the two prerequisites is one short of all, so the student is rejected.
    @Test
    void studentMissingOnePrerequisiteIsRejected() {
        system.addCourse(new Course("CS201", 5, Set.of("CS101", "MATH101")));
        system.addStudent(new Student("220513681", StudentStatus.ACTIVE, Set.of("CS101")));
        assertEquals(EnrollmentResult.REJECTED_PREREQUISITES, system.enroll("220513681", "CS201"));
        assertEquals(0, system.getEnrolledCount("CS201"));
    }

    // Credit limit: a student may be enrolled in at most 18 credits. Here 15 + 3 = 18, exactly the limit, so it is accepted.
    @Test
    void studentReachingExactlyTheCreditLimitIsEnrolled() {
        addStudent("220513681");
        system.addCourse(new Course("CS101", 5, 15, Set.of()));
        system.addCourse(new Course("CS102", 5, 3, Set.of()));
        system.enroll("220513681", "CS101");
        assertEquals(EnrollmentResult.ENROLLED, system.enroll("220513681", "CS102"));
        assertEquals(18, system.getEnrolledCredits("220513681"));
    }

    // Boundary: 15 + 4 = 19 is one credit over the limit, so the student is rejected and nothing changes.
    @Test
    void studentOneCreditOverTheLimitIsRejected() {
        addStudent("220513681");
        system.addCourse(new Course("CS101", 5, 15, Set.of()));
        system.addCourse(new Course("CS103", 5, 4, Set.of()));
        system.enroll("220513681", "CS101");
        assertEquals(EnrollmentResult.REJECTED_CREDIT_LIMIT, system.enroll("220513681", "CS103"));
        assertEquals(Optional.empty(), system.getEnrollmentStatus("220513681", "CS103"));
        assertEquals(15, system.getEnrolledCredits("220513681"));
    }

    // Withdrawing gives the credits back: after dropping the 15-credit course, an 18-credit course fits.
    @Test
    void withdrawingGivesCreditsBack() {
        addStudent("220513681");
        system.addCourse(new Course("CS101", 5, 15, Set.of()));
        system.addCourse(new Course("CS104", 5, 18, Set.of()));
        system.enroll("220513681", "CS101");
        system.withdraw("220513681", "CS101");
        assertEquals(0, system.getEnrolledCredits("220513681"));
        assertEquals(EnrollmentResult.ENROLLED, system.enroll("220513681", "CS104"));
    }
}
